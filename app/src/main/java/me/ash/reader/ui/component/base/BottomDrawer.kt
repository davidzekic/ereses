package me.ash.reader.ui.component.base

import me.ash.reader.ui.theme.LocalGroupItemColor
import androidx.compose.runtime.CompositionLocalProvider
import me.ash.reader.ui.theme.SheetShape
import androidx.compose.ui.graphics.graphicsLayer
import me.ash.reader.ui.motion.backProgress
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import me.ash.reader.ui.component.reader.isPhoneLandscape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetDefaults
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun BottomDrawer(
    modifier: Modifier = Modifier,
    drawerState: ModalBottomSheetState = androidx.compose.material.rememberModalBottomSheetState(
        ModalBottomSheetValue.Hidden
    ),
    sheetContent: @Composable ColumnScope.() -> Unit = {},
    horizontalPadding: Dp = 28.dp,
    content: @Composable () -> Unit = {},
) {
    // Cards on a sheet need a color of their own.
    val itemColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val drawerContent: @Composable ColumnScope.() -> Unit = {
        CompositionLocalProvider(LocalGroupItemColor provides itemColor) { sheetContent() }
    }
    if (isPhoneLandscape()) {
        val scope = rememberCoroutineScope()
        // The layout stays, empty and unseen, for the state to open and close as it always does.
        androidx.compose.material.ModalBottomSheetLayout(
            modifier = modifier,
            sheetState = drawerState,
            sheetElevation = 0.dp,
            sheetBackgroundColor = Color.Transparent,
            scrimColor = Color.Transparent,
            sheetContent = { Spacer(Modifier.height(1.dp)) },
            content = content,
        )
        if (drawerState.targetValue != ModalBottomSheetValue.Hidden) {
            PanelDialog(
                onDismiss = { scope.launch { drawerState.hide() } },
                color = SheetColor,
            ) {
                Column(Modifier.padding(horizontal = horizontalPadding).padding(top = 16.dp)) {
                    drawerContent()
                }
            }
        }
        return
    }
    val scope = rememberCoroutineScope()
    val back = backProgress(drawerState.isVisible) { scope.launch { drawerState.hide() } }
    val shape = SheetShape
    androidx.compose.material.ModalBottomSheetLayout(
        modifier = modifier,
        sheetShape = shape,
        sheetState = drawerState,
        // The sheet paints itself, so that all of it gives way to the back gesture.
        sheetBackgroundColor = Color.Transparent,
        sheetElevation = 0.dp,
        sheetContent = {
            Surface(
                modifier = modifier.graphicsLayer { translationY = back() * size.height * 0.3f },
                shape = shape,
                color = SheetColor,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                ) {
                    Box {
                        Row(
                            modifier = modifier
                                .padding(top = 8.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = modifier
                                    .size(30.dp, 4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                    .zIndex(1f)
                            ) {}
                        }
                        Column {
                            Spacer(modifier = Modifier.height(40.dp))
                            drawerContent()
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }
                }
            }
        },
        content = content,
    )
}