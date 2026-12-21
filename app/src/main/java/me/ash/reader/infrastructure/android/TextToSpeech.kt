package me.ash.reader.infrastructure.android

import android.content.Context
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.Html
import android.view.textclassifier.TextClassificationManager
import android.view.textclassifier.TextLanguage
import androidx.annotation.RequiresApi
import androidx.core.content.getSystemService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.ash.reader.infrastructure.di.ApplicationScope
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TextToSpeechManager @Inject constructor(
    @ApplicationContext
    private val context: Context,
    @ApplicationScope
    private val coroutineScope: CoroutineScope
) {


    private val _stateFlow = MutableStateFlow<State>(State.Idle)
    val stateFlow = _stateFlow.asStateFlow()

    var state
        get() = stateFlow.value
        private set(value) {
            _stateFlow.value = value
        }

    private val tts: TextToSpeech = initTts()

    private fun initTts(): TextToSpeech {
        return TextToSpeech(context, TextToSpeech.OnInitListener {
            when (it) {
                TextToSpeech.SUCCESS -> {}
                else -> {
                    state = State.Error
                    Timber.e("TextToSpeech initialization failed $it")
                }
            }
        })
    }

    sealed interface State {
        object Idle : State
        object Preparing : State
        class Reading(val current: Int, val total: Int) : State {
            val progress: Float
                get() = current.toFloat() / total
        }

        class Paused(val current: Int, val total: Int) : State

        object Error : State
    }

    private val _articleIdFlow = MutableStateFlow<String?>(null)

    /** The article being read aloud, or paused. */
    val articleIdFlow = _articleIdFlow.asStateFlow()

    private var segments = emptyList<String>()

    // Paragraph being spoken (0-based); where pause, resume and skip pick up.
    private var position = 0

    // Tells callbacks of a run that has since been stopped apart from the current one.
    private var run = 0

    fun readHtml(htmlContent: String, articleId: String? = null) {
        coroutineScope.launch {
            val plainText = Html.fromHtml(htmlContent, Html.FROM_HTML_MODE_LEGACY).toString()
            readText(plainText, articleId)
        }
    }

    private fun readText(text: String, articleId: String?) {
        stop()

        if (state != State.Idle) return

        state = State.Preparing

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tts.language =
                context.detectLocaleFromText(text.take(text.lastIndex.coerceAtMost(500)))
                    .firstOrNull()?.locale
        }

        segments = text.split("\n").filterNot { it.isBlank() }.flatMap { it.toSentenceChunks() }
        if (segments.isEmpty()) {
            state = State.Idle
            return
        }
        _articleIdFlow.value = articleId
        speakFrom(0)
    }

    private fun speakFrom(start: Int) {
        val total = segments.size
        val thisRun = ++run
        position = start
        state = State.Reading(start + 1, total)

        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val index = utteranceId.segmentOf(thisRun) ?: return
                position = index - 1
                state = State.Reading(index, total)
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId.segmentOf(thisRun) == total) {
                    state = State.Idle
                    _articleIdFlow.value = null
                }
            }

            override fun onError(utteranceId: String?) {
                if (utteranceId.segmentOf(thisRun) != null) state = State.Error
            }
        })

        for (index in start until total) {
            tts.speak(segments[index], TextToSpeech.QUEUE_ADD, null, "$thisRun:${index + 1}")
        }
    }

    private fun String?.segmentOf(expectedRun: Int): Int? {
        val (id, index) = this?.split(":")?.takeIf { it.size == 2 } ?: return null
        return index.toIntOrNull().takeIf { id.toIntOrNull() == expectedRun && expectedRun == run }
    }

    fun pause() {
        val reading = state as? State.Reading ?: return
        run++
        tts.stop()
        state = State.Paused(position + 1, reading.total)
    }

    /** Picks up from the start of the paragraph that was interrupted. */
    fun resume() {
        if (state !is State.Paused) return
        speakFrom(position.coerceIn(0, segments.lastIndex))
    }

    /** Jumps a paragraph forward or back; keeps a paused read paused. */
    fun skip(by: Int) {
        val wasPaused = state is State.Paused
        if (state !is State.Reading && !wasPaused) return
        val target = (position + by).coerceIn(0, segments.lastIndex)
        if (wasPaused) {
            position = target
            state = State.Paused(target + 1, segments.size)
        } else {
            tts.stop()
            speakFrom(target)
        }
    }

    fun stop() {
        run++
        tts.stop()
        state = State.Idle
        _articleIdFlow.value = null
    }
}

/**
 * Cuts a paragraph into sentences, merged up to [max] characters. Pause, resume and skip work on
 * these, so a long paragraph (or a whole article in one block) is not restarted from its top.
 */
private fun String.toSentenceChunks(max: Int = 300): List<String> {
    val iterator = java.text.BreakIterator.getSentenceInstance()
    iterator.setText(this)
    val chunks = mutableListOf<String>()
    val current = StringBuilder()
    var start = iterator.first()
    var end = iterator.next()
    while (end != java.text.BreakIterator.DONE) {
        val sentence = substring(start, end)
        if (current.isNotEmpty() && current.length + sentence.length > max) {
            chunks += current.toString().trim()
            current.clear()
        }
        current.append(sentence)
        start = end
        end = iterator.next()
    }
    if (current.isNotBlank()) chunks += current.toString().trim()
    return chunks.filter { it.isNotBlank() }.flatMap { it.chunked(3000) }
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun Context.detectLocaleFromText(
    text: CharSequence,
    minConfidence: Float = 80.0f,
): Sequence<LocaleWithConfidence> {
    val textClassificationManager =
        getSystemService<TextClassificationManager>() ?: return emptySequence()
    val textClassifier = textClassificationManager.textClassifier

    val textRequest = TextLanguage.Request.Builder(text).build()
    val detectedLanguage = textClassifier.detectLanguage(textRequest)

    return sequence {
        for (i in 0 until detectedLanguage.localeHypothesisCount) {
            val localeDetected = detectedLanguage.getLocale(i)
            val confidence = detectedLanguage.getConfidenceScore(localeDetected) * 100.0f
            if (confidence >= minConfidence) {
                yield(
                    LocaleWithConfidence(
                        locale = localeDetected.toLocale(),
                        confidence = confidence,
                    ),
                )
            }
        }
    }
}

data class LocaleWithConfidence(
    val locale: Locale,
    val confidence: Float,
)