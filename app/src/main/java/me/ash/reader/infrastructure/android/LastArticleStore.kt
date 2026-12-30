package me.ash.reader.infrastructure.android

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Remembers the article opened last, so the home screen can lead back to it. */
@Singleton
class LastArticleStore @Inject constructor(@ApplicationContext context: Context) {

    // Reading history rather than a setting, so it stays out of the exported preferences.
    private val prefs = context.getSharedPreferences("last_article", Context.MODE_PRIVATE)

    private val _articleId = MutableStateFlow(prefs.getString(KEY, null))
    val articleId = _articleId.asStateFlow()

    fun remember(articleId: String) {
        prefs.edit { putString(KEY, articleId) }
        _articleId.value = articleId
    }

    /** Until another article is opened, there is none to go back to. */
    fun forget() {
        prefs.edit { remove(KEY) }
        _articleId.value = null
    }

    private companion object {
        const val KEY = "articleId"
    }
}
