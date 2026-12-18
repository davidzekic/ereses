package me.ash.reader.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sign

/** A springy pop when the element becomes selected. Nothing moves when it first appears. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun Modifier.popOnSelect(selected: Boolean): Modifier = composed {
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val scale = remember { Animatable(1f) }
    var was by remember { mutableStateOf(selected) }
    LaunchedEffect(selected) {
        if (selected != was) {
            was = selected
            if (selected) scale.snapTo(0.6f)
            scale.animateTo(1f, spec)
        }
    }
    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

/**
 * Slides and fades the element in whenever [position] changes, from the side the new choice is on.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun Modifier.enterOnChange(position: Int): Modifier = composed {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val offset = remember { Animatable(0f) }
    // Saved, so coming back from another page after a change does not replay it.
    var last by rememberSaveable { mutableStateOf(position) }
    LaunchedEffect(position) {
        if (position != last) {
            offset.snapTo((position - last).sign.toFloat())
            last = position
        }
        offset.animateTo(0f, spec)
    }
    graphicsLayer {
        translationX = offset.value * 96.dp.toPx()
        alpha = 1f - abs(offset.value).coerceIn(0f, 1f)
    }
}
