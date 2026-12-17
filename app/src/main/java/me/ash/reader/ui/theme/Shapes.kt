package me.ash.reader.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.dp

/** Every card and container uses this radius. */
val CardRadius = 28.dp

/** Content inset inside a card; nested corners use [CardRadius] minus this, so they stay concentric. */
val CardInset = 16.dp

// Material components animate between these on press and cast them to RoundedCornerShape, so the
// theme shapes must stay that type. Our own containers use the smooth shapes below.
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(CardRadius)
)

@Stable
val InnerShape = SmoothCornerShape(CardRadius - CardInset)

@Stable
val Shape20 = SmoothCornerShape(20.dp)

@Stable
val Shape24 = SmoothCornerShape(CardRadius)

@Stable
val Shape32 = SmoothCornerShape(CardRadius)

@Stable
val ShapeTop32 = SmoothCornerShape(CardRadius, CardRadius, 0.dp, 0.dp)

@Stable
val ShapeBottom32 = SmoothCornerShape(0.dp, 0.dp, CardRadius, CardRadius)
