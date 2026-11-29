package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Radios del diseño (Fase 2, Etapa 1): 24 dp para todas las
 * tarjetas y 16 dp para los campos de texto y tarjetas interiores.
 * Botones y chips son píldora (radio = alto / 2).
 */
val CardRadius = 24.dp
val HeroRadius = 24.dp
val SectionRadius = 24.dp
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
