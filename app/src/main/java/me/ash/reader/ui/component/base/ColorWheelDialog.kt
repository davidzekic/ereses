package me.ash.reader.ui.component.base

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import me.ash.reader.R

/** Picks a color on a hue/saturation wheel, with a slider for brightness. */
@Composable
fun ColorWheelDialog(
    title: String,
    initial: Color,
    onDismissRequest: () -> Unit,
    onConfirm: (Color) -> Unit,
) {
    val start = remember {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initial.toArgb(), it) }
    }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var saturation by remember { mutableFloatStateOf(start[1]) }
    var brightness by remember { mutableFloatStateOf(start[2]) }
    val color = Color.hsv(hue, saturation, brightness)

    RYDialog(
        visible = true,
        onDismissRequest = onDismissRequest,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ColorWheel(hue, saturation, brightness, title) { h, s ->
                    hue = h
                    saturation = s
                    // A black wheel would make every pick look the same.
                    if (brightness < .15f) brightness = 1f
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.brightness),
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(value = brightness, onValueChange = { brightness = it })
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(40.dp).clip(CircleShape).background(color))
            }
        },
        confirmButton = {
            DialogButton(onClick = { onConfirm(color) }) { Text(stringResource(R.string.confirm)) }
        },
        dismissButton = {
            DialogButton(onClick = onDismissRequest) { Text(stringResource(R.string.cancel)) }
        },
    )
}

private val hueColors = (0..6).map { Color.hsv(it * 60f, 1f, 1f) }

@Composable
private fun ColorWheel(
    hue: Float,
    saturation: Float,
    brightness: Float,
    description: String,
    onPick: (hue: Float, saturation: Float) -> Unit,
) {
    val outline = MaterialTheme.colorScheme.outlineVariant
    Canvas(
        modifier =
            Modifier.size(232.dp)
                .semantics { contentDescription = description }
                .pointerInput(Unit) {
                    fun pick(position: Offset) {
                        val x = position.x - size.width / 2f
                        val y = position.y - size.height / 2f
                        val radius = min(size.width, size.height) / 2f
                        val angle = (atan2(y, x) * 180 / PI).toFloat()
                        onPick((angle + 360) % 360, (hypot(x, y) / radius).coerceAtMost(1f))
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        pick(down.position)
                        drag(down.id) {
                            it.consume()
                            pick(it.position)
                        }
                    }
                }
    ) {
        val radius = size.minDimension / 2
        drawCircle(Brush.sweepGradient(hueColors))
        drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent), radius = radius))
        drawCircle(Color.Black.copy(alpha = 1f - brightness))
        drawCircle(outline, style = Stroke(1.dp.toPx()))

        val angle = hue * PI.toFloat() / 180
        val thumb = center + Offset(cos(angle), sin(angle)) * (saturation * radius)
        drawCircle(Color.hsv(hue, saturation, brightness), 14.dp.toPx(), thumb)
        drawCircle(Color.White, 14.dp.toPx(), thumb, style = Stroke(3.dp.toPx()))
        drawCircle(Color.Black, 16.dp.toPx(), thumb, style = Stroke(1.dp.toPx()))
    }
}
