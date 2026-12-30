package me.ash.reader.ui.component.base

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.pow
import kotlin.math.roundToInt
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
                Spacer(Modifier.height(12.dp))
                ColorValueFields(color, listOf(hue, saturation, brightness)) { h, s, b ->
                    // Keep the wheel position stable for grays and black, where hue is undefined.
                    if (s > 0f && b > 0f) hue = h
                    saturation = s
                    brightness = b
                }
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

private enum class ColorModel(val label: String, val fields: List<String>, val hex: Boolean = false) {
    Hex("HEX", listOf("HEX"), hex = true),
    Rgb("RGB", listOf("R", "G", "B")),
    Hsb("HSB", listOf("H", "S", "B")),
    Lab("Lab", listOf("L", "a", "b")),
}

/** Sliders and text fields that show and edit the current color as HEX, RGB, HSB or Lab. */
@Composable
private fun ColorValueFields(
    color: Color,
    hsb: List<Float>,
    onChange: (h: Float, s: Float, b: Float) -> Unit,
) {
    var model by remember { mutableStateOf(ColorModel.Hex) }
    val texts = remember { mutableStateOf(format(model, color)) }
    // The color last produced by typing, so the fields are not rewritten under the cursor.
    var typed by remember { mutableStateOf<Int?>(null) }

    fun emitColor(c: Color) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(c.toArgb(), hsv)
        onChange(hsv[0], hsv[1], hsv[2])
    }

    // Rewrite the fields only when the color changed from somewhere else (wheel, slider, tab).
    LaunchedEffect(color, model) {
        if (typed == color.toArgb()) return@LaunchedEffect
        val parsed = parse(model, texts.value)
        if (parsed == null || parsed.toArgb() != color.toArgb()) texts.value = format(model, color)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ColorModel.entries.forEach {
            FilterChip(
                selected = model == it,
                onClick = {
                    model = it
                    typed = null
                    texts.value = format(it, color)
                },
                label = { Text(it.label) },
            )
        }
    }
    Spacer(Modifier.height(4.dp))

    val argb = color.toArgb()
    val values: List<Float> =
        when (model) {
            ColorModel.Hex -> emptyList()
            ColorModel.Rgb ->
                listOf(
                    android.graphics.Color.red(argb).toFloat(),
                    android.graphics.Color.green(argb).toFloat(),
                    android.graphics.Color.blue(argb).toFloat(),
                )
            ColorModel.Hsb -> listOf(hsb[0], hsb[1] * 100, hsb[2] * 100)
            ColorModel.Lab ->
                rgbToLab(
                    android.graphics.Color.red(argb),
                    android.graphics.Color.green(argb),
                    android.graphics.Color.blue(argb),
                )
        }

    fun onSlider(i: Int, v: Float) {
        typed = null
        when (model) {
            ColorModel.Hex -> {}
            ColorModel.Rgb -> {
                val n = values.toMutableList().also { it[i] = v.roundToInt().toFloat() }
                emitColor(Color(n[0].toInt(), n[1].toInt(), n[2].toInt()))
            }
            ColorModel.Hsb -> {
                val n = values.toMutableList().also { it[i] = v }
                onChange(n[0], n[1] / 100f, n[2] / 100f)
            }
            ColorModel.Lab -> {
                val n = values.toMutableList().also { it[i] = v }
                emitColor(labToColor(n[0], n[1], n[2]))
            }
        }
    }

    fun onText(i: Int, input: String) {
        val next = texts.value.toMutableList().also { it[i] = input }
        texts.value = next
        val c = parse(model, next) ?: return
        if (model == ColorModel.Hsb) {
            val v = next.map { it.toFloat() }
            val h = v[0].coerceIn(0f, 360f)
            val s = (v[1] / 100f).coerceIn(0f, 1f)
            val b = (v[2] / 100f).coerceIn(0f, 1f)
            typed = Color.hsv(h.coerceAtMost(359.999f), s, b).toArgb()
            onChange(h, s, b)
        } else {
            typed = c.toArgb()
            emitColor(c)
        }
    }

    @Composable
    fun Field(i: Int, modifier: Modifier) {
        OutlinedTextField(
            shape = RYFieldShape,
            value = texts.value[i],
            onValueChange = { onText(i, it) },
            label = { Text(model.fields[i]) },
            singleLine = true,
            prefix = if (model.hex) ({ Text("#") }) else null,
            keyboardOptions =
                KeyboardOptions(
                    keyboardType =
                        if (model == ColorModel.Rgb || model == ColorModel.Hsb) KeyboardType.Decimal
                        else KeyboardType.Ascii
                ),
            modifier = modifier,
        )
    }

    if (model.hex) {
        Field(0, Modifier.fillMaxWidth())
    } else {
        model.fields.indices.forEach { i ->
            val r = range(model, i)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Field(i, Modifier.width(96.dp))
                Slider(
                    value = values[i].coerceIn(r),
                    onValueChange = { onSlider(i, it) },
                    valueRange = r,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                )
            }
        }
    }
}

private fun range(model: ColorModel, i: Int): ClosedFloatingPointRange<Float> =
    when (model) {
        ColorModel.Rgb -> 0f..255f
        ColorModel.Hsb -> if (i == 0) 0f..360f else 0f..100f
        ColorModel.Lab -> if (i == 0) 0f..100f else -128f..127f
        ColorModel.Hex -> 0f..1f
    }

private fun format(model: ColorModel, color: Color): List<String> {
    val argb = color.toArgb()
    val r = android.graphics.Color.red(argb)
    val g = android.graphics.Color.green(argb)
    val b = android.graphics.Color.blue(argb)
    return when (model) {
        ColorModel.Hex -> listOf("%02X%02X%02X".format(r, g, b))
        ColorModel.Rgb -> listOf(r, g, b).map { it.toString() }
        ColorModel.Hsb -> {
            val hsv = FloatArray(3).also { android.graphics.Color.colorToHSV(argb, it) }
            listOf(hsv[0], hsv[1] * 100, hsv[2] * 100).map { it.roundToInt().toString() }
        }
        ColorModel.Lab -> rgbToLab(r, g, b).map { it.roundToInt().toString() }
    }
}

private fun parse(model: ColorModel, t: List<String>): Color? =
    when (model) {
        ColorModel.Hex -> {
            val h = t[0].trim().removePrefix("#")
            val full = if (h.length == 3) h.map { "$it$it" }.joinToString("") else h
            if (full.length == 6 && full.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' })
                Color(0xFF000000.toInt() or full.toInt(16))
            else null
        }
        ColorModel.Rgb -> {
            val v = t.map { it.toIntOrNull() }
            if (v.all { it != null && it in 0..255 }) Color(v[0]!!, v[1]!!, v[2]!!) else null
        }
        ColorModel.Hsb -> {
            val v = t.map { it.toFloatOrNull() }
            if (
                v.all { it != null } &&
                    v[0]!! in 0f..360f &&
                    v[1]!! in 0f..100f &&
                    v[2]!! in 0f..100f
            )
                Color.hsv(v[0]!!.coerceAtMost(359.999f), v[1]!! / 100f, v[2]!! / 100f)
            else null
        }
        ColorModel.Lab -> {
            val v = t.map { it.toFloatOrNull() }
            if (v.all { it != null } && v[0]!! in 0f..100f && v[1]!! in -128f..127f && v[2]!! in -128f..127f)
                labToColor(v[0]!!, v[1]!!, v[2]!!)
            else null
        }
    }

// sRGB <-> CIE L*a*b* (D65).
private val whiteX = 0.95047
private val whiteZ = 1.08883

private fun rgbToLab(r: Int, g: Int, b: Int): List<Float> {
    fun lin(c: Int): Double {
        val v = c / 255.0
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
    val lr = lin(r)
    val lg = lin(g)
    val lb = lin(b)
    val x = (0.4124564 * lr + 0.3575761 * lg + 0.1804375 * lb) / whiteX
    val y = 0.2126729 * lr + 0.7151522 * lg + 0.0721750 * lb
    val z = (0.0193339 * lr + 0.1191920 * lg + 0.9503041 * lb) / whiteZ
    fun f(t: Double) = if (t > 216.0 / 24389) Math.cbrt(t) else (24389.0 / 27 * t + 16) / 116
    val fx = f(x)
    val fy = f(y)
    val fz = f(z)
    return listOf((116 * fy - 16).toFloat(), (500 * (fx - fy)).toFloat(), (200 * (fy - fz)).toFloat())
}

private fun labToColor(l: Float, a: Float, b: Float): Color {
    val fy = (l + 16) / 116.0
    val fx = fy + a / 500.0
    val fz = fy - b / 200.0
    fun inv(t: Double) = if (t * t * t > 216.0 / 24389) t * t * t else (116 * t - 16) / (24389.0 / 27)
    val x = inv(fx) * whiteX
    val y = if (l > 8) fy * fy * fy else l / (24389.0 / 27)
    val z = inv(fz) * whiteZ
    val lr = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z
    val lg = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z
    val lb = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z
    fun gamma(c: Double): Float {
        val v = c.coerceIn(0.0, 1.0)
        return (if (v <= 0.0031308) v * 12.92 else 1.055 * v.pow(1 / 2.4) - 0.055).toFloat()
    }
    return Color(gamma(lr), gamma(lg), gamma(lb))
}
