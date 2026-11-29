package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Radios del diseño: un solo radio para todas las tarjetas (32 dp)
 * y uno para los campos de texto (16 dp). Botones y chips son
 * píldora (radio = alto / 2).
 */
val CardRadius = 32.dp
val HeroRadius = 32.dp
val SectionRadius = 32.dp
val FieldRadius = 16.dp
val PopupRadius = 24.dp

/** Botones y chips son píldora. */
val PillShape = CircleShape
val CardShape = RoundedCornerShape(CardRadius)
val FieldShape = RoundedCornerShape(FieldRadius)
val PopupShape = RoundedCornerShape(PopupRadius)

val Hua4GMonShapes = Shapes(
    extraSmall = RoundedCornerShape(FieldRadius),
    small = RoundedCornerShape(FieldRadius),
    medium = RoundedCornerShape(CardRadius),
    large = RoundedCornerShape(CardRadius),
    extraLarge = RoundedCornerShape(CardRadius)
)
