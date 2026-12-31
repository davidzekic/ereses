package me.ash.reader.ui.component.base

import androidx.compose.runtime.compositionLocalOf

/** Whether the page shares the screen with a list, and so has less room for its title. */
val LocalInPane = compositionLocalOf { false }

/** Whether that list is the way out, leaving the page's own back button with nothing to do. */
val LocalPaneRoot = compositionLocalOf { false }
