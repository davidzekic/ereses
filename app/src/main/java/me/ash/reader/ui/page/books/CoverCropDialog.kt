package me.ash.reader.ui.page.books

import me.ash.reader.ui.theme.PillShape
import me.ash.reader.ui.theme.NestedShape
import me.ash.reader.ui.component.base.ScreenTitleStyle
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import me.ash.reader.R
import me.ash.reader.ui.theme.SmoothCornerShape

/** Covers in the library are this wide for their height. */
private const val CoverRatio = 0.7f

/** Lets the reader drag and pinch a picture behind a cover-shaped window, and keeps that part. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CoverCropDialog(
    uri: Uri,
    onCrop: (Bitmap) -> Unit,
    onFailed: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var picture by remember(uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(uri) {
        val request =
            ImageRequest.Builder(context).data(uri).size(2048).allowHardware(false).build()
        val result = context.imageLoader.execute(request)
        if (result is SuccessResult) picture = result.drawable.toBitmap() else onFailed()
    }

    // How far in, on top of just filling the window, and how far off its middle.
    var zoom by remember(uri) { mutableFloatStateOf(1f) }
    var offset by remember(uri) { mutableStateOf(Offset.Zero) }
    var crop by remember(uri) { mutableStateOf<(() -> Bitmap)?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .systemBarsPadding()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.crop_cover),
                style = ScreenTitleStyle.copy(fontSize = ScreenTitleStyle.fontSize * 0.8f),
                color = MaterialTheme.colorScheme.onSurface,
            )
            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds(),
                contentAlignment = Alignment.Center,
            ) {
                val bitmap = picture
                if (bitmap == null) {
                    LoadingIndicator()
                } else {
                    val image = remember(bitmap) { bitmap.asImageBitmap() }
                    val width = constraints.maxWidth.toFloat()
                    val height = constraints.maxHeight.toFloat()
                    val frameWidth = min(width * 0.82f, height * 0.94f * CoverRatio)
                    val frame = Size(frameWidth, frameWidth / CoverRatio)
                    val fill = max(frame.width / bitmap.width, frame.height / bitmap.height)

                    // The picture never leaves a part of the window empty.
                    fun within(position: Offset, scale: Float): Offset {
                        val x = ((bitmap.width * scale - frame.width) / 2f).coerceAtLeast(0f)
                        val y = ((bitmap.height * scale - frame.height) / 2f).coerceAtLeast(0f)
                        return Offset(position.x.coerceIn(-x, x), position.y.coerceIn(-y, y))
                    }

                    crop = {
                        val scale = fill * zoom
                        val w = (frame.width / scale).roundToInt().coerceIn(1, bitmap.width)
                        val h = (frame.height / scale).roundToInt().coerceIn(1, bitmap.height)
                        val left = ((bitmap.width - w) / 2f - offset.x / scale).roundToInt()
                        val top = ((bitmap.height - h) / 2f - offset.y / scale).roundToInt()
                        Bitmap.createBitmap(
                            bitmap,
                            left.coerceIn(0, bitmap.width - w),
                            top.coerceIn(0, bitmap.height - h),
                            w,
                            h,
                        )
                    }

                    val shade = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                    val rim = MaterialTheme.colorScheme.primary
                    Canvas(
                        modifier =
                            Modifier.fillMaxSize().pointerInput(bitmap, frame) {
                                detectTransformGestures { centroid, pan, change, _ ->
                                    val next = (zoom * change).coerceIn(1f, 6f)
                                    // What is under the fingers stays under them.
                                    val from = centroid - Offset(size.width / 2f, size.height / 2f)
                                    offset =
                                        within(
                                            from + (offset - from) * (next / zoom) + pan,
                                            fill * next,
                                        )
                                    zoom = next
                                }
                            }
                    ) {
                        val scale = fill * zoom
                        val drawn = Size(bitmap.width * scale, bitmap.height * scale)
                        drawImage(
                            image = image,
                            dstOffset =
                                IntOffset(
                                    (center.x - drawn.width / 2f + offset.x).roundToInt(),
                                    (center.y - drawn.height / 2f + offset.y).roundToInt(),
                                ),
                            dstSize = IntSize(drawn.width.roundToInt(), drawn.height.roundToInt()),
                        )
                        val corner = Offset(center.x - frame.width / 2f, center.y - frame.height / 2f)
                        val window = Path()
                        window.addOutline(
                            NestedShape.createOutline(frame, layoutDirection, this)
                        )
                        window.translate(corner)
                        val all = Path().apply { addRect(androidx.compose.ui.geometry.Rect(Offset.Zero, size)) }
                        drawPath(Path.combine(PathOperation.Difference, all, window), shade)
                        drawPath(window, Color.White.copy(alpha = 0.9f), style = Stroke(4.dp.toPx()))
                        drawPath(window, rim, style = Stroke(2.dp.toPx()))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                    shape = PillShape,
                ) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = { crop?.let { onCrop(it()) } },
                    enabled = picture != null,
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                    shape = PillShape,
                ) {
                    Text(stringResource(R.string.use_picture))
                }
            }
        }
    }
}
