package me.ash.reader.ui.component

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * A progressive blur along the top edge. The content is drawn sharp, then a Gaussian-blurred copy
 * of its top [height] is drawn over it, fully opaque at the very top and fading out towards the
 * bottom of that band.
 *
 * Needs Android 12+; on older versions it does nothing and only the gradient scrim drawn over the
 * content is visible.
 */
@Composable
fun Modifier.topProgressiveBlur(height: Dp, radius: Dp = 20.dp): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this
    val background = MaterialTheme.colorScheme.surface
    val source = rememberGraphicsLayer()
    val blurred = rememberGraphicsLayer()
    return drawWithContent {
        val bandHeight = height.toPx().coerceAtMost(size.height)
        val blurRadius = radius.toPx()

        // The background lives inside the layer so the blurred copy has no transparent halo.
        source.record {
            drawRect(background)
            this@drawWithContent.drawContent()
        }
        drawLayer(source)

        blurred.renderEffect = BlurEffect(blurRadius, blurRadius, TileMode.Clamp)
        blurred.record(size = IntSize(size.width.toInt(), bandHeight.toInt())) {
            drawLayer(source)
        }
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(0f, 0f, size.width, bandHeight), Paint())
            drawLayer(blurred)
            // Keep the blur at the top and fade it out downwards.
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Black, Color.Transparent), 0f, bandHeight),
                size = Size(size.width, bandHeight),
                blendMode = BlendMode.DstIn,
            )
            canvas.restore()
        }
    }
}
