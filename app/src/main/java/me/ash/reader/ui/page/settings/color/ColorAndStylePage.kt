package me.ash.reader.ui.page.settings.color

import me.ash.reader.ui.theme.palette.isDarkShade
import me.ash.reader.ui.theme.palette.SHADE_THEME_INDEX
import me.ash.reader.ui.theme.NestedShape
import me.ash.reader.ui.theme.CardShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.*
import me.ash.reader.ui.component.base.ColorWheelDialog
import me.ash.reader.ui.component.base.ConnectedChoice
import me.ash.reader.ui.component.base.DisplayText
import me.ash.reader.ui.component.base.FeedbackIconButton
import me.ash.reader.ui.component.base.RYScaffold
import me.ash.reader.ui.component.base.RYSwitch
import me.ash.reader.ui.component.base.RadioDialog
import me.ash.reader.ui.component.base.RadioDialogOption
import me.ash.reader.ui.component.base.Subtitle
import me.ash.reader.ui.ext.ExternalFonts
import me.ash.reader.ui.ext.MimeType
import me.ash.reader.ui.ext.showToast
import me.ash.reader.ui.page.settings.SettingItem
import me.ash.reader.ui.page.settings.SettingsGroup
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.SmoothCornerShape
import me.ash.reader.ui.theme.palette.GREY_THEME_INDEX
import me.ash.reader.ui.theme.palette.PURE_THEME_INDEX
import me.ash.reader.ui.theme.palette.checkColorHex
import me.ash.reader.ui.theme.palette.isNeutralTheme
import me.ash.reader.ui.theme.palette.dynamic.EXTRA_THEME_OFFSET
import me.ash.reader.ui.theme.palette.dynamic.extraTonalPalettes
import me.ash.reader.ui.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper
import me.ash.reader.ui.theme.palette.safeHexToColor

@Composable
fun ColorAndStylePage(
    onBack: () -> Unit,
    navigateToFlowPageStyle: () -> Unit,
    navigateToReadingPageStyle: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val darkTheme = LocalDarkTheme.current
    val isDark = darkTheme.isDarkTheme()
    val amoled = LocalAmoledDarkTheme.current
    val colorfulBackground = LocalColorfulBackground.current
    val bouncyMotion = LocalBouncyMotion.current
    val fonts = LocalBasicFonts.current
    var fontsDialogVisible by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            ExternalFonts(context, it, ExternalFonts.FontType.BasicFont).copyToInternalStorage()
            BasicFontsPreference.External.put(context, scope)
        } ?: context.showToast("Cannot get activity result with launcher")
    }

    val themeModes =
        listOf(DarkThemePreference.UseDeviceTheme, DarkThemePreference.OFF, DarkThemePreference.ON)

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
                    DisplayText(text = stringResource(R.string.color_and_style), desc = "")
                }
                item {
                    AppPreview()
                    Spacer(modifier = Modifier.height(24.dp))
                }
                item {
                    SectionTitle(R.string.colors)
                    val style = LocalPaletteStyle.current
                    val mono = style == PaletteStylePreference.mono
                    // Swatches keep their hues in mono, so there is still something to choose from.
                    CompositionLocalProvider(
                        LocalPaletteStyle provides
                            if (mono) PaletteStylePreference.default else style
                    ) {
                        ThemeColorPicker {
                            if (mono) {
                                PaletteStylePreference.put(
                                    context, scope, PaletteStylePreference.default)
                            }
                        }
                    }
                    // White, grey and black have no hue for a style to act on.
                    val neutral = isNeutralTheme(LocalThemeIndex.current)
                    if (!neutral) {
                        Spacer(modifier = Modifier.height(16.dp))
                        ConnectedChoice(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            options =
                                listOf(
                                    stringResource(R.string.style_calm),
                                    stringResource(R.string.style_vibrant),
                                    stringResource(R.string.style_expressive),
                                    stringResource(R.string.style_mono),
                                ),
                            selected = LocalPaletteStyle.current,
                        ) {
                            PaletteStylePreference.put(context, scope, it)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
                item {
                    SectionTitle(R.string.theme)
                    ConnectedChoice(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        options =
                            listOf(
                                stringResource(R.string.theme_system),
                                stringResource(R.string.theme_light),
                                stringResource(R.string.theme_dark),
                            ),
                        selected = themeModes.indexOf(darkTheme),
                    ) {
                        themeModes[it].put(context, scope)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val neutral = isNeutralTheme(LocalThemeIndex.current)
                    SettingsGroup {
                        SettingItem(
                            title = stringResource(R.string.colorful_background),
                            enabled = !neutral,
                            onClick = {
                                ColorfulBackgroundPreference.put(context, scope, !colorfulBackground)
                            },
                        ) {
                            RYSwitch(
                                activated = colorfulBackground && !neutral,
                                enable = !neutral,
                            ) {
                                ColorfulBackgroundPreference.put(context, scope, !colorfulBackground)
                            }
                        }
                        SettingItem(
                            title = stringResource(R.string.amoled_dark_theme),
                            enabled = isDark && !neutral,
                            onClick = { (!amoled).put(context, scope) },
                        ) {
                            RYSwitch(activated = amoled.value, enable = isDark && !neutral) {
                                (!amoled).put(context, scope)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
                item {
                    SectionTitle(R.string.type_and_motion)
                    SettingsGroup {
                        SettingItem(
                            title = stringResource(R.string.basic_fonts),
                            desc = fonts.toDesc(context),
                            onClick = { fontsDialogVisible = true },
                        ) {}
                        SettingItem(
                            title = stringResource(R.string.bouncy_animations),
                            onClick = {
                                BouncyMotionPreference.put(context, scope, !bouncyMotion)
                            },
                        ) {
                            RYSwitch(activated = bouncyMotion) {
                                BouncyMotionPreference.put(context, scope, !bouncyMotion)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
                item {
                    SectionTitle(R.string.pages)
                    SettingsGroup {
                        SettingItem(
                            title = stringResource(R.string.flow_page),
                            icon = Icons.AutoMirrored.Rounded.ViewList,
                            onClick = navigateToFlowPageStyle,
                        ) {}
                        SettingItem(
                            title = stringResource(R.string.reading_page),
                            icon = Icons.AutoMirrored.Rounded.Article,
                            onClick = navigateToReadingPageStyle,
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
        visible = fontsDialogVisible,
        title = stringResource(R.string.basic_fonts),
        options = BasicFontsPreference.values.map {
            RadioDialogOption(
                text = it.toDesc(context),
                style = TextStyle(fontFamily = it.headingFamily() ?: it.asFontFamily(context)),
                selected = it == fonts,
            ) {
                if (it.value == BasicFontsPreference.External.value) {
                    launcher.launch(arrayOf(MimeType.FONT))
                } else {
                    it.put(context, scope)
                }
            }
        }
    ) {
        fontsDialogVisible = false
    }
}

@Composable
private fun SectionTitle(text: Int) {
    Subtitle(modifier = Modifier.padding(horizontal = 24.dp), text = stringResource(text))
}

/** A miniature home screen, so color and theme changes can be judged at a glance. */
@Composable
private fun AppPreview() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(CardShape)
                .background(colors.surfaceContainerLow)
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .clip(SmoothCornerShape(CardRadius - 8.dp))
                    .background(colors.primaryContainer)
                    .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.preview),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onPrimaryContainer,
            )
            Spacer(Modifier.height(8.dp))
            PreviewLine(colors.onPrimaryContainer, 180)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                    colors.secondaryContainer to colors.onSecondaryContainer,
                    colors.tertiary to colors.onTertiary,
                )
                .forEach { (container, content) ->
                    Column(
                        modifier =
                            Modifier.weight(1f)
                                .clip(SmoothCornerShape(CardRadius - 8.dp))
                                .background(container)
                                .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(content))
                        PreviewLine(content, 72)
                    }
                }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier =
                    Modifier.clip(CircleShape).background(colors.surfaceContainerHigh).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                repeat(3) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(colors.onSurfaceVariant))
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(40.dp).clip(NestedShape).background(colors.primary))
        }
    }
}

@Composable
private fun PreviewLine(color: Color, width: Int) {
    Box(Modifier.size(width.dp, 8.dp).clip(CircleShape).background(color.copy(alpha = .6f)))
}

/** Every seed color in one grid: presets, wallpaper colors and the user's own. */
@Composable
private fun ThemeColorPicker(onColorChosen: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeIndex = LocalThemeIndex.current
    val custom = LocalCustomPrimaryColor.current
    val palettes = extractTonalPalettesFromUserWallpaper()
    val extras = extraTonalPalettes()
    var wheelVisible by remember { mutableStateOf(false) }
    val isDark = LocalDarkTheme.current.isDarkTheme()

    fun chooseWhite() {
        ThemeIndexPreference.put(context, scope, PURE_THEME_INDEX)
        DarkThemePreference.OFF.put(context, scope)
    }

    fun chooseGrey() = ThemeIndexPreference.put(context, scope, GREY_THEME_INDEX)

    fun chooseBlack() {
        ThemeIndexPreference.put(context, scope, PURE_THEME_INDEX)
        DarkThemePreference.ON.put(context, scope)
    }

    // Mirrors AppTheme's fallback for an index the wallpaper no longer provides.
    val selected =
        when {
            themeIndex == SHADE_THEME_INDEX -> CUSTOM_INDEX
            isNeutralTheme(themeIndex) -> themeIndex
            themeIndex - EXTRA_THEME_OFFSET in extras.indices -> themeIndex
            themeIndex < palettes.size -> themeIndex
            palettes.size > CUSTOM_INDEX + 1 -> CUSTOM_INDEX + 1
            else -> 0
        }
    val options =
        palettes.mapIndexed { index, palette -> index to palette }.filter { it.first != CUSTOM_INDEX } +
            extras.mapIndexed { index, palette -> EXTRA_THEME_OFFSET + index to palette }

    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        maxItemsInEachRow = 6,
    ) {
        ColorDot(
            selected = selected == CUSTOM_INDEX,
            brush = Brush.sweepGradient((0..6).map { Color.hsv(it * 60f, .7f, 1f) }),
            icon = Icons.Outlined.Palette,
            description = stringResource(R.string.custom_color),
        ) {
            wheelVisible = true
        }
        options.forEach { (index, palette) ->
            ColorDot(
                selected = index == selected,
                brush =
                    Brush.verticalGradient(
                        0f to (palette primary 70),
                        .5f to (palette primary 70),
                        .5f to (palette tertiary 80),
                        1f to (palette tertiary 80),
                    ),
            ) {
                ThemeIndexPreference.put(context, scope, index)
                onColorChosen()
            }
        }
        ColorDot(
            selected = selected == PURE_THEME_INDEX && !isDark,
            brush = SolidColor(Color.White),
            description = stringResource(R.string.color_white),
            onClick = ::chooseWhite,
        )
        ColorDot(
            selected = selected == GREY_THEME_INDEX,
            brush = SolidColor(Color.Gray),
            description = stringResource(R.string.color_grey),
            onClick = ::chooseGrey,
        )
        ColorDot(
            selected = selected == PURE_THEME_INDEX && isDark,
            brush = SolidColor(Color.Black),
            description = stringResource(R.string.color_black),
            onClick = ::chooseBlack,
        )
        // Keeps a short last row aligned with the columns above.
        repeat((6 - (options.size + 4) % 6) % 6) { Spacer(Modifier.size(52.dp)) }
    }

    if (wheelVisible) {
        ColorWheelDialog(
            title = stringResource(R.string.custom_color),
            initial = custom.checkColorHex()?.safeHexToColor()?.copy(alpha = 1f) ?: Color(0xFF6750FF),
            onDismissRequest = { wheelVisible = false },
        ) {
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(it.toArgb(), hsv)
            val (_, saturation, brightness) = hsv
            CustomPrimaryColorPreference.put(context, scope, "%06X".format(0xFFFFFF and it.toArgb()))
            // A palette would give a colorless pick an arbitrary hue, and lose a very dark one's
            // darkness, so those are used as they are.
            if (saturation < .08f || brightness < .15f) {
                ThemeIndexPreference.put(context, scope, SHADE_THEME_INDEX)
                if (isDarkShade(it)) DarkThemePreference.ON.put(context, scope)
                else DarkThemePreference.OFF.put(context, scope)
            } else {
                ThemeIndexPreference.put(context, scope, CUSTOM_INDEX)
                onColorChosen()
            }
            wheelVisible = false
        }
    }
}

/** Position of the user's own color among the wallpaper palettes. */
private const val CUSTOM_INDEX = 4

@Composable
private fun ColorDot(
    selected: Boolean,
    brush: Brush,
    icon: ImageVector? = null,
    description: String? = null,
    onClick: () -> Unit,
) {
    val shape = if (selected) SmoothCornerShape(18.dp) else CircleShape
    Box(
        modifier =
            Modifier.size(52.dp)
                .clip(shape)
                .background(brush)
                .border(
                    width = if (selected) 4.dp else 1.dp,
                    color =
                        if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.outlineVariant,
                    shape = shape,
                )
                .selectable(selected = selected, onClick = onClick)
                .semantics { description?.let { contentDescription = it } },
        contentAlignment = Alignment.Center,
    ) {
        val shown = if (selected) Icons.Outlined.Check else icon
        if (shown != null) {
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = shown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
