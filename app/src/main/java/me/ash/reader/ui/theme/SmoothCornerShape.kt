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
import kotlin.math.tan

// The full squircle, as the designs have it.
private const val Smoothing = 1f

// Small elements give up some radius rather than lose the smoothing altogether.
private const val MinSmoothing = 0.6f

/**
 * Rounded rectangle with continuous curvature: each corner eases from the straight edge into the
 * arc with a cubic Bezier. A radius too large to leave room for that is made smaller, unless
 * [keepRadius]: then the corner stays as round as asked, for the ends of pills, and each of its two
 * sides is eased only as far as that side has room, which on a wide element is the long one.
 */
class SmoothCornerShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    private val keepRadius: Boolean = false,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ) = SmoothCornerShape(topStart, topEnd, bottomEnd, bottomStart, keepRadius)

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
        // How far a corner may reach along the sides that lie across and down.
        val across = if (keepRadius) size.width / 2f else size.minDimension / 2f
        val down = if (keepRadius) size.height / 2f else size.minDimension / 2f
        val largest =
            size.minDimension / 2f / if (keepRadius) 1f else 1f + MinSmoothing
        val right = Offset(1f, 0f)
        val below = Offset(0f, 1f)
        fun radius(asked: Float) = asked.coerceAtMost(largest)
        val path = Path()
        path.corner(
            Offset(size.width, 0f),
            right,
            below,
            radius(if (ltr) topEnd else topStart),
            across,
            down,
            true,
        )
        path.corner(
            Offset(size.width, size.height),
            below,
            -right,
            radius(if (ltr) bottomEnd else bottomStart),
            down,
            across,
        )
        path.corner(
            Offset(0f, size.height),
            -right,
            -below,
            radius(if (ltr) bottomStart else bottomEnd),
            across,
            down,
        )
        path.corner(
            Offset.Zero,
            -below,
            right,
            radius(if (ltr) topStart else topEnd),
            down,
            across,
        )
        path.close()
        return Outline.Generic(path)
    }

    /** One side of a corner: the Bezier easing the edge into the arc, measured from the corner. */
    private class Ease(radius: Float, budget: Float) {
        private val smoothing = Smoothing.coerceAtMost(budget / radius - 1f).coerceAtLeast(0f)
        /** How much of the quarter turn the easing takes. */
        val angle = 45f * smoothing
        private val beta = Math.toRadians(angle.toDouble()).toFloat()
        private val tangent = radius * tan(beta / 2f)
        /** Where the arc takes over: back along the edge, and in from it. */
        val arcBack = radius - radius * sin(beta)
        val arcIn = radius - radius * cos(beta)
        /** The second control point, on the edge. */
        val control = arcBack + tangent * cos(beta)
        /**
         * The first one. Its distance from the second makes the curve's end curvature equal the
         * arc's 1/r, so curvature is continuous (G2) across the join.
         */
        val lead =
            control + if (smoothing < 0.001f) 0f else 1.5f * tangent * tangent / (radius * sin(beta))
        val start = (1f + smoothing) * radius
    }

    private fun Path.corner(
        corner: Offset,
        incoming: Offset,
        outgoing: Offset,
        radius: Float,
        incomingBudget: Float,
        outgoingBudget: Float,
        first: Boolean = false,
    ) {
        fun begin(point: Offset) =
            if (first) moveTo(point.x, point.y) else lineTo(point.x, point.y)

        if (radius <= 0f) {
            begin(corner)
            return
        }
        val into = Ease(radius, incomingBudget)
        val out = Ease(radius, outgoingBudget)
        fun cubic(p1: Offset, p2: Offset, p3: Offset) = cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)

        begin(corner - incoming * into.start)
        val arcStart = corner - incoming * into.arcBack + outgoing * into.arcIn
        cubic(corner - incoming * into.lead, corner - incoming * into.control, arcStart)
        val sweep = 90f - into.angle - out.angle
        if (sweep > 0f) {
            val center = corner - incoming * radius + outgoing * radius
            val startDegrees =
                Math.toDegrees(atan2(arcStart.y - center.y, arcStart.x - center.x).toDouble())
                    .toFloat()
            arcTo(Rect(center, radius), startDegrees, sweep, false)
        }
        cubic(
            corner + outgoing * out.control,
            corner + outgoing * out.lead,
            corner + outgoing * out.start,
        )
    }

    override fun equals(other: Any?) =
        other is SmoothCornerShape &&
            topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            keepRadius == other.keepRadius

    override fun hashCode() =
        31 *
            (31 *
                (31 * (31 * topStart.hashCode() + topEnd.hashCode()) + bottomEnd.hashCode()) +
                bottomStart.hashCode()) + keepRadius.hashCode()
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

/** The corners of pills and of what is grouped like them, see [SmoothCornerShape.keepRadius]. */
fun SmoothPillShape(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp) =
    SmoothCornerShape(
        CornerSize(topStart),
        CornerSize(topEnd),
        CornerSize(bottomEnd),
        CornerSize(bottomStart),
        keepRadius = true,
    )
