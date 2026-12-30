package me.ash.reader.domain.data

import android.content.Context
import androidx.compose.runtime.snapshots.Snapshot
import java.io.File
import java.util.Date
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import me.ash.reader.domain.model.account.Account
import me.ash.reader.domain.model.account.AccountType
import me.ash.reader.domain.service.AbstractRssRepository
import me.ash.reader.domain.service.AccountService
import me.ash.reader.domain.service.RssService
import org.junit.After
import org.mockito.kotlin.whenever
import org.mockito.kotlin.stub
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.Answers
import me.ash.reader.domain.model.article.ArticleWithFeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verifyBlocking

class DiffMapHolderTest {

    @get:Rule val folder = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val account = Account(id = 1, name = "a", type = AccountType.Local)
    private val accountFlow = MutableStateFlow<Account?>(account)
    private val repository = mock<AbstractRssRepository>()
    private val diff = Diff(isUnread = false, articleId = "1\$a", feedId = "1\$f")

    private val cacheFile: File
        get() = folder.root.resolve("diff/1/diff_map.json")

    @After fun tearDown() = scope.cancel()

    private fun holder(): DiffMapHolder {
        val context = mock<Context> { on { cacheDir }.thenReturn(folder.root) }
        val accountService =
            mock<AccountService> { on { currentAccountFlow }.thenReturn(accountFlow) }
        val rssService = mock<RssService> { on { get() }.thenReturn(repository) }
        return DiffMapHolder(context, scope, Dispatchers.IO, accountService, rssService)
    }

    /** Snapshot changes are only published by hand outside of a running composition. */
    private fun settle() {
        repeat(20) {
            Snapshot.sendApplyNotifications()
            Thread.sleep(20)
        }
    }

    @Test
    fun `a sync does not drop read marks that are not yet in the database`() {
        val holder = holder()
        settle()
        holder.diffMap[diff.articleId] = diff
        settle()

        accountFlow.value = account.copy(updateAt = Date())
        settle()

        assertEquals(diff, holder.diffMap[diff.articleId])
        verifyBlocking(repository, never()) { batchMarkAsRead(any(), any()) }
    }

    @Test
    fun `cached marks reach the database before the cache is dropped`() {
        cacheFile.parentFile!!.mkdirs()
        cacheFile.writeText("""{"1${'$'}a":{"isUnread":false,"articleId":"1${'$'}a","feedId":"1${'$'}f"}}""")

        holder()
        settle()

        verifyBlocking(repository) { batchMarkAsRead(setOf(diff.articleId), false) }
        assertFalse(cacheFile.exists())
    }

    @Test
    fun `an undone mark does not stay in the cache`() {
        val holder = holder()
        settle()
        holder.diffMap[diff.articleId] = diff
        settle()
        assertTrue(cacheFile.exists())

        holder.diffMap.remove(diff.articleId)
        settle()

        assertFalse(cacheFile.exists())
    }

    @Test
    fun `an undo made while the mark is being written is kept`() {
        val holder = holder()
        settle()
        val article =
            mock<ArticleWithFeed>(defaultAnswer = Answers.RETURNS_DEEP_STUBS).also {
                whenever(it.article.id).thenReturn(diff.articleId)
                whenever(it.feed.id).thenReturn(diff.feedId)
            }
        holder.diffMap[diff.articleId] = diff
        repository.stub {
            onBlocking { batchMarkAsRead(setOf(diff.articleId), false) }
                .doSuspendableAnswer { holder.updateDiff(article, isUnread = true) }
        }

        holder.commitDiffsToDb()
        settle()

        assertEquals(diff.copy(isUnread = true), holder.diffMap[diff.articleId])
    }
}
