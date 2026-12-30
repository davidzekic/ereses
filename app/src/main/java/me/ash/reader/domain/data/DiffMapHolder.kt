package me.ash.reader.domain.data

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshotFlow
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.ash.reader.domain.model.account.Account
import me.ash.reader.domain.model.account.AccountType
import me.ash.reader.domain.model.article.ArticleWithFeed
import me.ash.reader.domain.service.AccountService
import me.ash.reader.domain.service.RssService
import me.ash.reader.infrastructure.di.ApplicationScope
import me.ash.reader.infrastructure.di.IODispatcher
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import timber.log.Timber

private const val TAG = "DiffMapHolder"
private const val CACHE_FILE_NAME = "diff_map.json"

@OptIn(FlowPreview::class)
class DiffMapHolder @Inject constructor(
    @ApplicationContext private val context: Context,
    @ApplicationScope private val applicationScope: CoroutineScope,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
    private val accountService: AccountService,
    private val rssService: RssService,
) {
    val diffMap = mutableStateMapOf<String, Diff>()

    private val pendingSyncDiffs = mutableStateMapOf<String, Diff>()

    val diffMapSnapshotFlow = snapshotFlow { diffMap.toMap() }.stateIn(
        applicationScope, SharingStarted.Eagerly, emptyMap()
    )

    private val pendingSyncDiffsSnapshotFlow = snapshotFlow { pendingSyncDiffs.toMap() }.stateIn(
        applicationScope, SharingStarted.Eagerly, emptyMap()
    )

    // Compared by id: `AccountType` has no `equals`, and accounts from the database hold new ones.
    val shouldSyncWithRemote get() = currentAccount?.type?.id != AccountType.Local.id

    private val gson = Gson()

    private val cacheDir = context.cacheDir.resolve("diff")
    @Volatile
    private var userCacheDir = cacheDir

    /** Guards the cache file, so that it never gets another account's diffs. */
    private val cacheLock = Any()

    /** Ids of the marks that are being written to the database right now. */
    private val committingIds: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /** One commit at a time, so that each one owns [committingIds]. */
    private val commitMutex = Mutex()

    private var currentAccount: Account? = null

    var dbJob: Job? = null
    var remoteJob: Job? = null

    init {
        applicationScope.launch {
            accountService.currentAccountFlow.mapNotNull { it }.collect { account ->
                val previousAccount = currentAccount
                currentAccount = account
                // The account row changes on every sync (`updateAt`), only a switch to another
                // account may drop what is held here.
                if (previousAccount?.id != account.id) {
                    if (previousAccount != null) {
                        cleanup()
                    }
                    init(account)
                }
            }
        }
    }

    private fun init(account: Account) {
        val dir = cacheDir.resolve(account.id.toString())
        synchronized(cacheLock) { userCacheDir = dir }
        dbJob = applicationScope.launch(ioDispatcher) {
            // Restore first: writing the still empty map would delete the cache.
            restoreDiffsFromCache(dir)
            commitDiffsToDb()
            diffMapSnapshotFlow.collect { writeDiffsToCache(dir) }
        }
        if (shouldSyncWithRemote) {
            syncOnChange()
        }
    }

    private fun cleanup() {
        dbJob?.cancel()
        remoteJob?.cancel()
        synchronized(cacheLock) {
            writeDiffsToCache(userCacheDir)
            userCacheDir = cacheDir
            diffMap.clear()
        }
        pendingSyncDiffs.clear()
    }

    private fun syncOnChange() {
        remoteJob = applicationScope.launch(ioDispatcher) {
            pendingSyncDiffsSnapshotFlow.debounce(2_000).collect {
                withContext(ioDispatcher) {
                    syncDiffsWithRemote(it)
                }
            }
        }
    }

    fun checkIfUnread(articleWithFeed: ArticleWithFeed): Boolean {
        return diffMap[articleWithFeed.article.id]?.isUnread ?: articleWithFeed.article.isUnread
    }

    /**
     * Updates the diff map with changes to an article's read/unread status.
     *
     * This function manages a map (`diffMap`) that tracks pending changes (diffs) to the
     * read/unread status of articles. These changes are not immediately applied to the
     * underlying data store but are held in `diffMap` until a later commit operation.
     *
     * The function supports three modes of updating:
     *
     * 1. **Toggle:** If `isUnread` is `null`, the function toggles the current read/unread
     *    status of the article.  If the article is currently unread, it will be marked as read,
     *    and vice-versa.
     * 2. **Mark as Unread:** If `isUnread` is `true`, the article will be marked as unread,
     *    regardless of its current status.
     * 3. **Mark as Read:** If `isUnread` is `false`, the article will be marked as read,
     *    regardless of its current status.
     *
     * The function determines if a change needs to be tracked based on the current status and desired status:
     *  - If the requested change matches the article's current status, the diff is removed from the map, if it exists. (No change is needed.)
     *  - Otherwise, the diff is added to or updated in the map.
     *
     * @param articleWithFeed The article and its associated feed data. This is used to identify the article
     *                        and access its current read/unread state.
     * @param isUnread An optional boolean indicating the desired read/unread status of the article.
     *                 - `null`: Toggles the current read/unread status.
     *                 - `true`: Marks the article as unread.
     *                 - `false`: Marks the article as read.
     *
     * @return A [Diff] object representing the changes made to the article.
     *
     * @see Diff
     */
    private fun updateDiffInternal(
        articleWithFeed: ArticleWithFeed, isUnread: Boolean? = null
    ): Diff? {
        val articleId = articleWithFeed.article.id

        val diff = diffMap[articleId]

        if (diff == null) {
            val isUnread = isUnread ?: !articleWithFeed.article.isUnread
            val diff = Diff(
                isUnread = isUnread, articleWithFeed = articleWithFeed
            )
            diffMap[articleId] = diff
            return diff
        } else {
            if (isUnread == null || diff.isUnread != isUnread) {
                val flipped = diff.copy(isUnread = !diff.isUnread)
                // The database is about to get the old mark, so the new one has to stay here.
                if (articleId in committingIds) diffMap[articleId] = flipped
                else diffMap.remove(articleId)
                return flipped
            }
        }
        return null
    }

    fun updateDiff(
        vararg articleWithFeed: ArticleWithFeed, isUnread: Boolean? = null
    ) {
        val appliedDiffs = articleWithFeed.mapNotNull {
            updateDiffInternal(it, isUnread)
        }
        if (shouldSyncWithRemote) {
            appliedDiffs.forEach {
                appendDiffToSync(it)
            }
        }
    }

    private fun appendDiffToSync(diff: Diff) {
        pendingSyncDiffs[diff.articleId] = diff
    }

    fun commitDiffsToDb() {
        applicationScope.launch(ioDispatcher) {
            commitMutex.withLock {
                val diffs = diffMap.toMap()
                if (diffs.isEmpty()) return@withLock
                val dir = userCacheDir
                val (unread, read) = diffs.values.partition { it.isUnread }
                val repository = rssService.get()
                committingIds.addAll(diffs.keys)
                try {
                    repository.batchMarkAsRead(read.map { it.articleId }.toSet(), isUnread = false)
                    repository.batchMarkAsRead(unread.map { it.articleId }.toSet(), isUnread = true)
                    // Dropped only once they are in the database, and only if not changed meanwhile.
                    diffs.forEach { (id, diff) -> if (diffMap[id] == diff) diffMap.remove(id) }
                } finally {
                    committingIds.clear()
                }
                writeDiffsToCache(dir)
            }
        }
    }

    private fun writeDiffsToCache(dir: File) {
        synchronized(cacheLock) {
            if (dir != userCacheDir) return
            try {
                val file = dir.resolve(CACHE_FILE_NAME)
                val diffs = diffMap.toMap()
                if (diffs.isEmpty()) {
                    // A leftover file would bring back what the user has since undone.
                    file.delete()
                } else {
                    dir.mkdirs()
                    val tmp = dir.resolve("$CACHE_FILE_NAME.tmp")
                    tmp.writeText(gson.toJson(diffs))
                    if (!tmp.renameTo(file)) Timber.tag(TAG).e("Failed to replace %s", file)
                }
            } catch (e: Exception) {
                Timber.tag(TAG).e(e, "Failed to write diffs")
            }
        }
    }

    private suspend fun syncDiffsWithRemote(diffs: Map<String, Diff>) {
        if (!shouldSyncWithRemote) return
        if (diffs.isEmpty()) return
        val toBeSync = diffs
        val markAsReadArticles =
            toBeSync.filter { !it.value.isUnread }.map { it.key }.toSet()
        val markAsUnreadArticles =
            toBeSync.filter { it.value.isUnread }.map { it.key }.toSet()

        val rssService = rssService.get()

        val synced = supervisorScope {
            val read = async {
                rssService.syncReadStatus(
                    articleIds = markAsReadArticles,
                    isUnread = false
                )
            }
            val unread = async {
                rssService.syncReadStatus(
                    articleIds = markAsUnreadArticles,
                    isUnread = true
                )
            }
            runCatching { read.await() }.getOrElse { emptySet() } +
                    runCatching { unread.await() }.getOrElse { emptySet() }
        }

        synced.forEach { if (pendingSyncDiffs[it] == diffs[it]) pendingSyncDiffs.remove(it) }
    }

    private fun restoreDiffsFromCache(dir: File) {
        try {
            val file = dir.resolve(CACHE_FILE_NAME)
            if (!file.exists()) return
            val mapType = object : TypeToken<Map<String, Diff>>() {}.type
            val cached = gson.fromJson<Map<String, Diff>>(file.readText(), mapType) ?: return
            synchronized(cacheLock) {
                // The account may have been switched while the file was being read.
                if (dir != userCacheDir) return
                // Anything marked while the file was being read is newer than the file.
                cached.forEach { (id, diff) -> if (id !in diffMap) diffMap[id] = diff }
            }
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Failed to read diffs")
        }
    }
}

data class Diff(
    val isUnread: Boolean, val articleId: String, val feedId: String
) {
    constructor(isUnread: Boolean, articleWithFeed: ArticleWithFeed) : this(
        isUnread = isUnread,
        articleId = articleWithFeed.article.id,
        feedId = articleWithFeed.feed.id,
    )
}
