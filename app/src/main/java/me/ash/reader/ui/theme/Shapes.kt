package me.ash.reader.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.dp

// The app has three shapes: containers (cards, sheets, panels, dialogs, menus), what is nested
// inside them, and controls, which are pills and circles.

/** Every card and container uses this radius. */
val CardRadius = 28.dp

/** Content inset inside a card; nested corners use [CardRadius] minus this, so they stay concentric. */
val CardInset = 16.dp

/** What sits inside a container. */
val NestedRadius = CardRadius - CardInset

/** What a pill or a circle tightens to while it is pressed. */
val PressedRadius = 16.dp

// Material components animate between these on press and cast them to RoundedCornerShape, so the
// theme shapes must stay that type. Our own containers use the smooth shapes below.
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(NestedRadius),
    small = RoundedCornerShape(NestedRadius),
    medium = RoundedCornerShape(CardRadius),
    large = RoundedCornerShape(CardRadius),
    extraLarge = RoundedCornerShape(CardRadius)
)

@Stable
val CardShape = SmoothCornerShape(CardRadius)

@Stable
val NestedShape = SmoothCornerShape(NestedRadius)

/** Buttons, chips, fields and the floating toolbars. */
@Stable
val PillShape = CircleShape

@Stable
val SheetShape = SmoothCornerShape(CardRadius, CardRadius, 0.dp, 0.dp)

@Stable
val CardBottomShape = SmoothCornerShape(0.dp, 0.dp, CardRadius, CardRadius)

/** The panel that comes in from the right of a wide screen. */
@Stable
val SidePanelShape = SmoothCornerShape(CardRadius, 0.dp, 0.dp, CardRadius)
