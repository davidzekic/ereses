package me.ash.reader.infrastructure.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.Html
import android.view.textclassifier.TextClassificationManager
import android.view.textclassifier.TextLanguage
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.ash.reader.infrastructure.di.ApplicationScope
import timber.log.Timber
import java.text.BreakIterator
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

    private val preferences = context.getSharedPreferences("tts", Context.MODE_PRIVATE)

    private val _rateFlow = MutableStateFlow(preferences.getFloat(RATE_KEY, 1f))

    /** Speech speed, 1 being the engine's normal pace. */
    val rateFlow = _rateFlow.asStateFlow()

    private val _homePlayerShownFlow =
        MutableStateFlow(preferences.getBoolean(HOME_PLAYER_KEY, true))

    /** Whether the bar on home is opened up into the full player. */
    val homePlayerShownFlow = _homePlayerShownFlow.asStateFlow()

    fun setHomePlayerShown(shown: Boolean) {
        _homePlayerShownFlow.value = shown
        preferences.edit().putBoolean(HOME_PLAYER_KEY, shown).apply()
    }

    private val mainHandler = Handler(Looper.getMainLooper())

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

        /** [progress] runs 0..1 over the whole article. */
        class Reading(val progress: Float, val remainingSeconds: Int) : State
        class Paused(val progress: Float, val remainingSeconds: Int) : State

        object Error : State
    }

    private val _articleIdFlow = MutableStateFlow<String?>(null)

    /** The article being read aloud, or paused. */
    val articleIdFlow = _articleIdFlow.asStateFlow()

    /** A sentence, with the paragraph it belongs to and where it starts in the whole text. */
    private class Segment(val text: String, val paragraph: Int, val start: Int)

    private var segments = emptyList<Segment>()
    private var length = 0

    // Sentence being spoken and the word reached in it; where pause and resume pick up.
    private var position = 0
    private var offset = 0

    // Tells callbacks of a run that has since been stopped apart from the current one.
    private var run = 0

    // Counts read and stop requests, so one still being prepared can be called off.
    private var request = 0

    private val audioManager = context.getSystemService<AudioManager>()

    private val audioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

    // A call or a navigation prompt interrupted the reading, so it carries on afterwards.
    private var resumeOnFocusGain = false

    private val focusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audioAttributes)
            .setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener(
                { change ->
                    when (change) {
                        AudioManager.AUDIOFOCUS_GAIN -> if (resumeOnFocusGain) resume()
                        AudioManager.AUDIOFOCUS_LOSS -> pause()
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK ->
                            if (state is State.Reading) {
                                pause()
                                resumeOnFocusGain = true
                            }
                    }
                },
                mainHandler,
            )
            .build()

    // Unplugged headphones must not carry the reading over to the speaker.
    private val noisyReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) = pause()
        }

    init {
        ContextCompat.registerReceiver(
            context,
            noisyReceiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    // Told when a reading gets to its end, as opposed to being stopped.
    private var onFinished: (() -> Unit)? = null

    fun readHtml(htmlContent: String, articleId: String? = null, onFinished: (() -> Unit)? = null) {
        stop()
        this.onFinished = onFinished
        state = State.Preparing
        _articleIdFlow.value = articleId
        val thisRequest = request
        coroutineScope.launch {
            val text = Html.fromHtml(htmlContent, Html.FROM_HTML_MODE_LEGACY).toString()
            val locale =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    context.detectLocaleFromText(text.take(500)).firstOrNull()?.locale
                } else null
            val prepared = text.toSegments()
            withContext(Dispatchers.Main) {
                if (thisRequest != request) return@withContext
                locale?.let { tts.language = it }
                tts.setAudioAttributes(audioAttributes)
                segments = prepared
                length = prepared.lastOrNull()?.let { it.start + it.text.length } ?: 0
                if (prepared.isEmpty()) stop() else speakFrom(0)
            }
        }
    }

    private fun String.toSegments(): List<Segment> {
        var start = 0
        return split("\n").filterNot { it.isBlank() }.flatMapIndexed { paragraph, line ->
            line.toSentences().map { sentence ->
                Segment(sentence, paragraph, start).also { start += sentence.length }
            }
        }
    }

    private fun speakFrom(start: Int, fromOffset: Int = 0) {
        val thisRun = ++run
        position = start
        offset = fromOffset.coerceIn(0, segments[start].text.lastIndex)
        resumeOnFocusGain = false
        audioManager?.requestAudioFocus(focusRequest)
        // On top of the speed chosen in the system settings, not instead of it.
        val systemRate =
            Settings.Secure.getInt(context.contentResolver, Settings.Secure.TTS_DEFAULT_RATE, 100)
        tts.setSpeechRate(rateFlow.value * systemRate / 100f)
        state = reading()

        // The first sentence may be picked up half way, so its ranges are counted from there.
        val base = offset

        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = onSegment(utteranceId) { index ->
                position = index
                offset = if (index == start) base else 0
                state = reading()
            }

            override fun onRangeStart(utteranceId: String?, from: Int, to: Int, frame: Int) =
                onSegment(utteranceId) { index ->
                    position = index
                    offset = from + if (index == start) base else 0
                    state = reading()
                }

            override fun onDone(utteranceId: String?) = onSegment(utteranceId) { index ->
                if (index == segments.lastIndex) {
                    val finished = this@TextToSpeechManager.onFinished
                    stop()
                    finished?.invoke()
                }
            }

            override fun onError(utteranceId: String?) = onSegment(utteranceId) {
                run++
                state = State.Error
            }

            private fun onSegment(utteranceId: String?, block: (index: Int) -> Unit) {
                mainHandler.post {
                    val (id, index) =
                        utteranceId?.split(":")?.map { it.toIntOrNull() }?.takeIf { it.size == 2 }
                            ?: return@post
                    if (id == thisRun && thisRun == run && index != null) block(index)
                }
            }
        })

        for (index in start..segments.lastIndex) {
            val text = segments[index].text.substring(if (index == start) base else 0)
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, "$thisRun:$index")
        }
    }

    private fun progress(): Float =
        if (length == 0) 0f else (segments[position].start + offset).toFloat() / length

    private fun remainingSeconds(): Int =
        ((length - segments[position].start - offset) / (CHARS_PER_SECOND * rateFlow.value)).toInt()

    private fun reading() = State.Reading(progress(), remainingSeconds())

    private fun paused() = State.Paused(progress(), remainingSeconds())

    fun pause() {
        resumeOnFocusGain = false
        if (state !is State.Reading) return
        run++
        tts.stop()
        state = paused()
    }

    /** Picks up at the word that was interrupted, if the engine reports words; else its sentence. */
    fun resume() {
        if (state !is State.Paused) return
        speakFrom(position, offset)
    }

    /** Jumps a paragraph forward or back; keeps a paused read paused. */
    fun skip(by: Int) {
        if (state !is State.Reading && state !is State.Paused) return
        val current = segments[position].paragraph
        val currentStart = segments.indexOfFirst { it.paragraph == current }
        // Going back from the middle of a paragraph returns to its start first.
        val paragraph =
            if (by < 0 && position > currentStart) current + by + 1 else current + by
        val target =
            segments
                .indexOfFirst { it.paragraph == paragraph.coerceAtLeast(0) }
                .takeIf { it >= 0 } ?: return
        moveTo(target, 0)
    }

    /** Jumps to a point of the article, [progress] running 0..1. */
    fun seekTo(progress: Float) {
        if (state !is State.Reading && state !is State.Paused) return
        val char = (progress.coerceIn(0f, 1f) * length).toInt().coerceAtMost(length - 1)
        val target = segments.indexOfLast { it.start <= char }.coerceAtLeast(0)
        // Never starts in the middle of a word.
        val within = segments[target].text.lastIndexOf(' ', char - segments[target].start) + 1
        moveTo(target, within)
    }

    fun setRate(rate: Float) {
        _rateFlow.value = rate
        preferences.edit().putFloat(RATE_KEY, rate).apply()
        // Queued sentences keep their old speed, so they are queued again.
        if (state is State.Reading) moveTo(position, offset)
        else if (state is State.Paused) state = paused()
    }

    private fun moveTo(segment: Int, within: Int) {
        if (state is State.Paused) {
            position = segment
            offset = within
            resumeOnFocusGain = false
            state = paused()
        } else {
            run++
            tts.stop()
            speakFrom(segment, within)
        }
    }

    fun stop() {
        run++
        request++
        onFinished = null
        tts.stop()
        resumeOnFocusGain = false
        audioManager?.abandonAudioFocusRequest(focusRequest)
        state = State.Idle
        _articleIdFlow.value = null
    }

    private companion object {
        const val RATE_KEY = "rate"
        const val HOME_PLAYER_KEY = "home_player"

        // Rough pace of speech at normal speed, for the time left.
        const val CHARS_PER_SECOND = 15f
    }
}

/**
 * Cuts a paragraph into sentences. Each is spoken on its own, so an engine that does not report
 * words still resumes no further back than the sentence it was in.
 */
private fun String.toSentences(max: Int = 3000): List<String> {
    val iterator = BreakIterator.getSentenceInstance()
    iterator.setText(this)
    val sentences = mutableListOf<String>()
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        sentences += substring(start, end)
        start = end
        end = iterator.next()
    }
    return sentences.filter { it.isNotBlank() }.flatMap { it.chunked(max) }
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