package me.ash.reader.ui.page.settings.color.flow

import me.ash.reader.ui.theme.SmoothCornerShape
import me.ash.reader.ui.theme.CardRadius
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.*
import me.ash.reader.ui.component.base.*
import me.ash.reader.ui.page.settings.SettingItem
import me.ash.reader.ui.page.settings.SettingsGroup
import me.ash.reader.ui.theme.palette.onLight

@Composable
fun FlowPageStylePage(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val articleListFeedIcon = LocalFlowArticleListFeedIcon.current
    val articleListFeedName = LocalFlowArticleListFeedName.current
    val articleListImage = LocalFlowArticleListImage.current
    val articleListDesc = LocalFlowArticleListDesc.current
    val articleListTime = LocalFlowArticleListTime.current
    val articleListStickyDate = LocalFlowArticleListDateStickyHeader.current
    val articleListReadIndicator = LocalFlowArticleListReadIndicator.current
    val sortUnreadArticles = LocalSortUnreadArticles.current

    val settings = LocalSettings.current
    val pullToSwitchFeed = settings.pullToSwitchFeed

    val scope = rememberCoroutineScope()

    var articleListReadIndicatorDialogVisible by remember { mutableStateOf(false) }
    var showArticleListDescDialog by remember { mutableStateOf(false) }
    var showPullToLoadDialog by remember { mutableStateOf(false) }

    var showSortUnreadArticlesDialog by remember { mutableStateOf(false) }

    RYScaffold(
        navigationIcon = {
            FeedbackIconButton(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onSurface,
                onClick = onBack
            )
        },
        content = {
            LazyColumn {
                item {
                    DisplayText(text = stringResource(R.string.flow_page), desc = "")
                }

                // Article List
                item {
                    Subtitle(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        text = stringResource(R.string.article_list)
                    )
                    SettingsGroup {
                        SettingItem(
                            title = stringResource(R.string.feed_favicons),
                            onClick = {
                                (!articleListFeedIcon).put(context, scope)
                            },
                        ) {
                            RYSwitch(activated = articleListFeedIcon.value) {
                                (!articleListFeedIcon).put(context, scope)
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.feed_names),
                            onClick = {
                                (!articleListFeedName).put(context, scope)
                            },
                        ) {
                            RYSwitch(activated = articleListFeedName.value) {
                                (!articleListFeedName).put(context, scope)
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.article_images),
                            onClick = {
                                (!articleListImage).put(context, scope)
                            },
                        ) {
                            RYSwitch(activated = articleListImage.value) {
                                (!articleListImage).put(context, scope)
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.article_desc),
                            desc = articleListDesc.description(),
                            onClick = {
                                showArticleListDescDialog = true
                            },
                        )
                        SettingItem(
                            title = stringResource(R.string.article_date),
                            onClick = {
                                (!articleListTime).put(context, scope)
                            },
                        ) {
                            RYSwitch(activated = articleListTime.value) {
                                (!articleListTime).put(context, scope)
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.article_date_sticky_header),
                            onClick = {
                                (!articleListStickyDate).put(context, scope)
                            },
                        ) {
                            RYSwitch(activated = articleListStickyDate.value) {
                                (!articleListStickyDate).put(context, scope)
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.grey_out_articles),
                            desc = articleListReadIndicator.description,
                            onClick = {
                                articleListReadIndicatorDialogVisible = true
                            }
                        )
                        SettingItem(
                            title = stringResource(R.string.sort_unread_articles),
                            onClick = {
                                showSortUnreadArticlesDialog = true
                            },
                            desc = sortUnreadArticles.description()
                        ) {
                        }

                        SettingItem(
                            title = stringResource(R.string.pull_from_bottom),
                            desc = pullToSwitchFeed.description(),
                            onClick = {
                                showPullToLoadDialog = true
                            },
                        )

                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        }
    )

    RadioDialog(
        visible = showArticleListDescDialog,
        title = stringResource(R.string.article_desc),
        options = FlowArticleListDescPreference.values.map {
            RadioDialogOption(
                text = it.description(),
                selected = it == articleListDesc,
            ) {
                it.put(context, scope)
            }
        },
        onDismissRequest = {
            showArticleListDescDialog = false
        }
    )

    RadioDialog(
        visible = articleListReadIndicatorDialogVisible,
        title = stringResource(id = R.string.grey_out_articles),
        options = FlowArticleReadIndicatorPreference.values.map {
            RadioDialogOption(
                text = it.description,
                selected = it == articleListReadIndicator
            ) {
                it.put(context, scope)
            }
        }
    ) {
        articleListReadIndicatorDialogVisible = false
    }

    RadioDialog(
        visible = showSortUnreadArticlesDialog,
        title = stringResource(R.string.sort_unread_articles),
        options = SortUnreadArticlesPreference.values.map {
            RadioDialogOption(
                text = it.description(),
                selected = it == sortUnreadArticles,
            ) {
                it.put(context, scope)
            }
        },
        onDismissRequest = {
            showSortUnreadArticlesDialog = false
        }
    )

    RadioDialog(
        visible = showPullToLoadDialog,
        title = stringResource(R.string.pull_from_bottom),
        options = PullToLoadNextFeedPreference.values.map {
            RadioDialogOption(
                text = it.description(),
                selected = it == pullToSwitchFeed,
            ) {
                it.put(context, scope)
            }
        },
        onDismissRequest = {
            showPullToLoadDialog = false
        }
    )
}
