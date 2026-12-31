package me.ash.reader.ui.page.settings.color.reading

import me.ash.reader.ui.theme.CardShape
import me.ash.reader.ui.component.reader.isLandscape
import me.ash.reader.infrastructure.preference.ReadingRendererPreference
import me.ash.reader.infrastructure.preference.ReadingFontsPreference
import androidx.compose.foundation.border
import me.ash.reader.ui.component.base.ColorWheelDialog
import me.ash.reader.ui.component.reader.toHex
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Segment
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.*
import me.ash.reader.ui.component.base.DisplayText
import me.ash.reader.ui.component.base.drawWindowCorners
import me.ash.reader.ui.component.base.FeedbackIconButton
import me.ash.reader.ui.component.base.RYScaffold
import me.ash.reader.ui.component.base.RYSwitch
import me.ash.reader.ui.component.base.RadioDialog
import me.ash.reader.ui.component.base.RadioDialogOption
import me.ash.reader.ui.component.base.Subtitle
import me.ash.reader.ui.component.reader.ReaderPalette
import me.ash.reader.ui.component.reader.ReaderPaletteTheme
import me.ash.reader.ui.component.reader.bodyStyle
import me.ash.reader.ui.component.reader.contrast
import me.ash.reader.ui.component.reader.parseHexColor
import me.ash.reader.ui.component.reader.textHorizontalPadding
import me.ash.reader.ui.ext.ExternalFonts
import me.ash.reader.ui.ext.MimeType
import me.ash.reader.ui.ext.showToast
import me.ash.reader.ui.page.settings.SettingItem
import me.ash.reader.ui.page.settings.SettingsGroup
import me.ash.reader.ui.page.settings.SettingsGroupInnerRadius
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.SmoothCornerShape

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ReadingStylePage(
    // Null in a sheet, which is swiped down instead.
    onBack: (() -> Unit)?,
    navigateToReadingBoldCharacters: () -> Unit,
    navigateToReadingPageTitle: () -> Unit,
    navigateToReadingPageImage: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val landscape = isLandscape()

    val readingTheme = LocalReadingTheme.current
    val fonts = LocalReadingFonts.current
    val autoHideToolbar = LocalReadingAutoHideToolbar.current
    val pullToSwitchArticle = LocalPullToSwitchArticle.current
    val renderer = LocalReadingRenderer.current
    val boldCharacters = LocalReadingBoldCharacters.current
    val fontSize = LocalReadingTextFontSize.current
    val lineHeight = LocalReadingTextLineHeight.current
    val letterSpacing = LocalReadingTextLetterSpacing.current
    val margin = LocalReadingTextHorizontalPadding.current
    val landscapeMargin = LocalReadingTextLandscapePadding.current
    val roundness = LocalReadingTextRoundness.current
    val align = LocalReadingTextAlign.current
    val bold = LocalReadingTextBold.current
    val keepScreenOn = LocalReadingKeepScreenOn.current
    val palette = LocalReadingPalette.current
    val customBackground = LocalReadingCustomBackground.current
    val customText = LocalReadingCustomText.current
    val customBackgroundColor = parseHexColor(customBackground) ?: Color.White
    val customTextColor = parseHexColor(customText) ?: Color.Black
    fun markCustom() = ReadingThemePreference.Custom.put(context, scope)

    var rendererDialogVisible by remember { mutableStateOf(false) }
    var fontsDialogVisible by remember { mutableStateOf(false) }
    var styleDialogVisible by remember { mutableStateOf(false) }
    var alignDialogVisible by remember { mutableStateOf(false) }
    var backgroundDialogVisible by remember { mutableStateOf(false) }
    var textColorDialogVisible by remember { mutableStateOf(false) }

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                ExternalFonts(
                    context,
                    it,
                    ExternalFonts.FontType.ReadingFont
                ).copyToInternalStorage()
                ReadingFontsPreference.External.put(context, scope)
            } ?: context.showToast("Cannot get activity result with launcher")
        }

    RYScaffold(
        navigationIcon =
            onBack?.let { back ->
                {
                    FeedbackIconButton(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = back,
                    )
                }
            },
        content = {
            LazyColumn {
                // In a panel the settings start at once, as in the other panels.
                if (onBack != null || !landscape) {
                    item {
                        DisplayText(text = stringResource(R.string.reading_page), desc = "")
                    }
                }

                // Stays on screen so every change below can be seen as it is made. In a panel
                // beside the text there is the text itself to look at.
                if (onBack != null || !landscape) {
                    stickyHeader { ArticlePreview() }
                }

                item {
                    SectionTitle(stringResource(R.string.reading_colors))
                    PaletteRow(
                        selected = palette,
                        customBackground = customBackgroundColor,
                        customText = customTextColor,
                    ) {
                        ReadingPalettePreference.put(context, scope, it)
                    }
                    if (palette == ReaderPalette.CUSTOM) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsGroup {
                            SettingItem(
                                title = stringResource(R.string.palette_background),
                                onClick = { backgroundDialogVisible = true },
                            ) {
                                ColorDot(customBackgroundColor)
                            }
                            SettingItem(
                                title = stringResource(R.string.palette_text_color),
                                desc =
                                    if (contrast(customBackgroundColor, customTextColor) < 4.5f)
                                        stringResource(R.string.palette_low_contrast)
                                    else null,
                                onClick = { textColorDialogVisible = true },
                            ) {
                                ColorDot(customTextColor)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    SectionTitle(stringResource(R.string.text))
                    SettingsGroup {
                        SettingItem(
                            title = stringResource(R.string.reading_fonts),
                            desc = fonts.toDesc(context),
                            onClick = { fontsDialogVisible = true },
                        ) {}
                        SliderItem(
                            title = stringResource(R.string.font_size),
                            value = fontSize.toFloat(),
                            range = 14f..36f,
                            step = 1f,
                            label = { "${it.roundToInt()}pt" },
                        ) {
                            ReadingTextFontSizePreference.put(context, scope, it.roundToInt())
                            markCustom()
                        }
                        SliderItem(
                            title = stringResource(R.string.roundness),
                            value = roundness.toFloat(),
                            range = 0f..100f,
                            step = 10f,
                            enabled = fonts == ReadingFontsPreference.GoogleSans,
                            label = {
                                if (fonts == ReadingFontsPreference.GoogleSans) "${it.roundToInt()}%"
                                else context.getString(R.string.roundness_google_sans_only)
                            },
                        ) {
                            ReadingTextRoundnessPreference.put(context, scope, it.roundToInt())
                        }
                        SliderItem(
                            title = stringResource(R.string.line_height_multiple),
                            value = lineHeight,
                            range = 0.8f..2f,
                            step = 0.1f,
                            label = { "%.1f".format(it) },
                        ) {
                            ReadingTextLineHeightPreference.put(context, scope, it)
                            markCustom()
                        }
                        SliderItem(
                            title = stringResource(R.string.letter_spacing),
                            value = letterSpacing,
                            range = -0.5f..2f,
                            step = 0.1f,
                            label = { "%.1fsp".format(it) },
                        ) {
                            ReadingTextLetterSpacingPreference.put(context, scope, it)
                            markCustom()
                        }
                        SliderItem(
                            title =
                                stringResource(R.string.horizontal_padding) +
                                    " · " +
                                    stringResource(R.string.orientation_portrait),
                            value = margin.toFloat(),
                            range = 0f..48f,
                            step = 4f,
                            label = { "${it.roundToInt()}dp" },
                        ) {
                            ReadingTextHorizontalPaddingPreference.put(context, scope, it.roundToInt())
                            markCustom()
                        }
                        SliderItem(
                            title =
                                stringResource(R.string.horizontal_padding) +
                                    " · " +
                                    stringResource(R.string.orientation_landscape),
                            value = landscapeMargin.toFloat(),
                            range = 0f..160f,
                            step = 8f,
                            label = { "${it.roundToInt()}dp" },
                        ) {
                            ReadingTextLandscapePaddingPreference.put(context, scope, it.roundToInt())
                            markCustom()
                        }
                        SettingItem(
                            title = stringResource(R.string.alignment),
                            desc = align.toDesc(context),
                            onClick = { alignDialogVisible = true },
                        ) {}
                        SettingItem(
                            title = stringResource(R.string.bold),
                            onClick = {
                                (!bold).put(context, scope)
                                markCustom()
                            },
                        ) {
                            RYSwitch(activated = bold.value) {
                                (!bold).put(context, scope)
                                markCustom()
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    SectionTitle(stringResource(R.string.behavior))
                    SettingsGroup {
                        SettingItem(
                            title = stringResource(R.string.keep_screen_on),
                            onClick = {
                                ReadingKeepScreenOnPreference.put(context, scope, !keepScreenOn)
                            },
                        ) {
                            RYSwitch(activated = keepScreenOn) {
                                ReadingKeepScreenOnPreference.put(context, scope, !keepScreenOn)
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.auto_hide_toolbars),
                            onClick = { (!autoHideToolbar).put(context, scope) },
                        ) {
                            RYSwitch(activated = autoHideToolbar.value) {
                                (!autoHideToolbar).put(context, scope)
                            }
                        }
                        SettingItem(
                            title = stringResource(id = R.string.pull_to_switch_article),
                            onClick = { pullToSwitchArticle.toggle(context, scope) }) {
                            RYSwitch(activated = pullToSwitchArticle.value, onClick = {
                                pullToSwitchArticle.toggle(context, scope)
                            })
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    SectionTitle(stringResource(R.string.advanced))
                    SettingsGroup {
                        SettingItem(
                            title = stringResource(R.string.layout_style),
                            desc = readingTheme.toDesc(context),
                            onClick = { styleDialogVisible = true },
                        ) {}
                        SettingItem(
                            title = stringResource(R.string.title),
                            desc = stringResource(R.string.title_desc),
                            icon = Icons.Rounded.Title,
                            onClick = navigateToReadingPageTitle,
                        ) {}
                        SettingItem(
                            title = stringResource(R.string.images),
                            desc = stringResource(R.string.images_desc),
                            icon = Icons.Outlined.Image,
                            onClick = navigateToReadingPageImage,
                        ) {}
                        SettingItem(
                            title = stringResource(R.string.content_renderer),
                            desc = renderer.toDesc(context),
                            onClick = { rendererDialogVisible = true },
                        ) {}
                        SettingItem(
                            title = stringResource(R.string.bold_characters),
                            separatedActions = renderer == ReadingRendererPreference.WebView,
                            enabled = renderer == ReadingRendererPreference.WebView,
                            desc = if (renderer == ReadingRendererPreference.WebView) null
                            else stringResource(R.string.only_available_on_webview),
                            onClick = navigateToReadingBoldCharacters,
                        ) {
                            if (renderer == ReadingRendererPreference.WebView) {
                                RYSwitch(activated = boldCharacters.value) {
                                    (!boldCharacters).put(context, scope)
                                }
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.reset_text),
                            onClick = {
                                ReadingThemePreference.MaterialYou.put(context, scope)
                                ReadingThemePreference.MaterialYou.applyTheme(context, scope)
                                ReadingTextRoundnessPreference.put(
                                    context, scope, ReadingTextRoundnessPreference.default)
                                ReadingPalettePreference.put(context, scope, ReaderPalette.THEME)
                            },
                        ) {}
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        }
    )

    RadioDialog(
        visible = styleDialogVisible,
        title = stringResource(R.string.layout_style),
        options = ReadingThemePreference.values.map {
            RadioDialogOption(
                text = it.toDesc(context),
                selected = it == readingTheme,
            ) {
                it.put(context, scope)
                it.applyTheme(context, scope)
            }
        }
    ) {
        styleDialogVisible = false
    }

    RadioDialog(
        visible = alignDialogVisible,
        title = stringResource(R.string.alignment),
        options = ReadingTextAlignPreference.values.map {
            RadioDialogOption(
                text = it.toDesc(context),
                selected = it == align,
            ) {
                it.put(context, scope)
                markCustom()
            }
        }
    ) {
        alignDialogVisible = false
    }

    RadioDialog(
        visible = fontsDialogVisible,
        title = stringResource(R.string.reading_fonts),
        options =
            ReadingFontsPreference.values.map {
                RadioDialogOption(
                    text = it.toDesc(context),
                    style = TextStyle(fontFamily = it.asFontFamily(context)),
                    selected = it == fonts,
                ) {
                    if (it == ReadingFontsPreference.External) {
                        launcher.launch(arrayOf(MimeType.FONT))
                    } else {
                        it.put(context, scope)
                    }
                }
            },
    ) {
        fontsDialogVisible = false
    }

    RadioDialog(
        visible = rendererDialogVisible,
        title = stringResource(R.string.content_renderer),
        options =
            ReadingRendererPreference.values.map {
                RadioDialogOption(text = it.toDesc(context), selected = it == renderer) {
                    it.put(context, scope)
                }
            },
    ) {
        rendererDialogVisible = false
    }

    if (backgroundDialogVisible) {
        ColorWheelDialog(
            title = stringResource(R.string.palette_background),
            initial = customBackgroundColor,
            onDismissRequest = { backgroundDialogVisible = false },
        ) {
            ReadingCustomBackgroundPreference.put(context, scope, it.toHex())
            backgroundDialogVisible = false
        }
    }

    if (textColorDialogVisible) {
        ColorWheelDialog(
            title = stringResource(R.string.palette_text_color),
            initial = customTextColor,
            onDismissRequest = { textColorDialogVisible = false },
        ) {
            ReadingCustomTextPreference.put(context, scope, it.toHex())
            textColorDialogVisible = false
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Subtitle(modifier = Modifier.padding(horizontal = 24.dp), text = text)
}

/** A small article drawn with the current colors and text settings. */
@Composable
private fun ArticlePreview() {
    val context = LocalContext.current
    val font = LocalReadingFonts.current.asFontFamily(context, LocalReadingTextRoundness.current)
    val lineHeight = LocalReadingTextLineHeight.current

    val surface = MaterialTheme.colorScheme.surface
    Box(
        modifier =
            Modifier.fillMaxWidth()
                // The rest of the page scrolls under the preview, so it gets rounded corners too.
                .drawWithContent {
                    drawContent()
                    drawWindowCorners(surface, size.height)
                }
                .background(surface)
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp)
    ) {
        ReaderPaletteTheme {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        // Pinned, so it must leave room for the settings on a low screen.
                    .height(if (isLandscape()) 112.dp else 200.dp)
                        .clip(CardShape)
                        // The very background of the reader, told apart from the page by a rim.
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = CardShape,
                        )
                        .padding(vertical = if (isLandscape()) 8.dp else 20.dp, horizontal = 8.dp)
            ) {
                val padding = Modifier.padding(horizontal = textHorizontalPadding().dp)
                Text(
                    modifier = padding.fillMaxWidth(),
                    text = stringResource(R.string.title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = font),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = LocalReadingTitleAlign.current.toTextAlign(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                CompositionLocalProvider(
                    LocalTextStyle provides
                        LocalTextStyle.current.merge(
                            lineHeight = (LocalReadingTextFontSize.current * 1.5f * lineHeight).sp
                        )
                ) {
                    Text(
                        modifier = padding.fillMaxWidth(),
                        text = stringResource(R.string.preview_article_desc),
                        style = bodyStyle(),
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorDot(color: Color) {
    Box(
        Modifier.size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outline)
            .padding(1.dp)
            .clip(CircleShape)
            .background(color)
    )
}

/** A settings row with a slider; the value is saved when the finger lifts. */
@Composable
private fun SliderItem(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    label: (Float) -> String,
    enabled: Boolean = true,
    onChange: (Float) -> Unit,
) {
    var current by remember(value) { mutableFloatStateOf(value) }
    fun snap(raw: Float) =
        ((raw / step).roundToInt() * step * 100).roundToInt() / 100f

    Surface(
        modifier = Modifier.clip(SmoothCornerShape(SettingsGroupInnerRadius)),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = label(current),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Slider(
                value = current.coerceIn(range),
                onValueChange = { current = snap(it) },
                onValueChangeFinished = { onChange(current) },
                valueRange = range,
                enabled = enabled,
            )
        }
    }
}
