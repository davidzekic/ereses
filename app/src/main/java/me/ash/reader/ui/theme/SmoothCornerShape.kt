package me.ash.reader.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

// The full squircle, as the designs have it.
private const val Smoothing = 1f

// Small elements give up some radius rather than lose the smoothing altogether.
private const val MinSmoothing = 0.6f

/**
 * Rounded rectangle with continuous curvature: each corner eases from the straight edge into the
 * arc with a cubic Bezier. A radius too large to leave room for that is made smaller.
 */
class SmoothCornerShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ) = SmoothCornerShape(topStart, topEnd, bottomEnd, bottomStart)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        if (topStart + topEnd + bottomEnd + bottomStart == 0f) {
            return Outline.Rectangle(size.toRect())
        }
        val ltr = layoutDirection == LayoutDirection.Ltr
        val budget = size.minDimension / 2f
        val right = Offset(1f, 0f)
        val down = Offset(0f, 1f)
        val path = Path()
        path.corner(Offset(size.width, 0f), right, down, if (ltr) topEnd else topStart, budget, true)
        path.corner(
            Offset(size.width, size.height),
            down,
            -right,
            if (ltr) bottomEnd else bottomStart,
            budget,
        )
        path.corner(
            Offset(0f, size.height),
            -right,
            -down,
            if (ltr) bottomStart else bottomEnd,
            budget,
        )
        path.corner(Offset.Zero, -down, right, if (ltr) topStart else topEnd, budget)
        path.close()
        return Outline.Generic(path)
    }

    private fun Path.corner(
        corner: Offset,
        incoming: Offset,
        outgoing: Offset,
        radius: Float,
        budget: Float,
        first: Boolean = false,
    ) {
        fun begin(point: Offset) =
            if (first) moveTo(point.x, point.y) else lineTo(point.x, point.y)

        val r = radius.coerceAtMost(budget / (1f + MinSmoothing))
        if (r <= 0f) {
            begin(corner)
            return
        }
        val smoothing = Smoothing.coerceAtMost(budget / r - 1f).coerceAtLeast(0f)
        val length = (1f + smoothing) * r
        val arcDegrees = 90f * (1f - smoothing)
        val arc = sin(radians(arcDegrees / 2f)) * r * sqrt(2f)
        val tangent = r * tan(radians((90f - arcDegrees) / 4f))
        val beta = radians(45f * smoothing)
        val c = tangent * cos(beta)
        val d = c * tan(beta)
        // Length of the second control segment that makes the curve's end curvature equal the
        // arc's 1/r, so curvature is continuous (G2) across the join.
        val bz = if (smoothing < 0.001f) 0f else 1.5f * tangent * tangent / (r * sin(beta))
        val a = length - arc - c - d - bz
        val start = corner - incoming * length
        fun at(x: Float, y: Float) = start + incoming * x + outgoing * y
        fun cubic(p1: Offset, p2: Offset, p3: Offset) = cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)

        begin(start)
        val arcStart = at(a + bz + c, d)
        cubic(at(a, 0f), at(a + bz, 0f), arcStart)
        val center = corner - incoming * r + outgoing * r
        val startDegrees =
            Math.toDegrees(atan2(arcStart.y - center.y, arcStart.x - center.x).toDouble()).toFloat()
        arcTo(Rect(center, r), startDegrees, arcDegrees, false)
        val x = a + bz + c + arc
        val y = d + arc
        cubic(at(x + d, y + c), at(x + d, y + c + bz), at(x + d, y + c + bz + a))
    }

    private fun radians(degrees: Float) = Math.toRadians(degrees.toDouble()).toFloat()

    override fun equals(other: Any?) =
        other is SmoothCornerShape &&
            topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart

    override fun hashCode() =
        31 * (31 * (31 * topStart.hashCode() + topEnd.hashCode()) + bottomEnd.hashCode()) +
            bottomStart.hashCode()
}

fun SmoothCornerShape(all: Dp): SmoothCornerShape {
    val size = CornerSize(all)
    return SmoothCornerShape(size, size, size, size)
}

fun SmoothCornerShape(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp) =
    SmoothCornerShape(
        CornerSize(topStart),
        CornerSize(topEnd),
        CornerSize(bottomEnd),
        CornerSize(bottomStart),
    )
