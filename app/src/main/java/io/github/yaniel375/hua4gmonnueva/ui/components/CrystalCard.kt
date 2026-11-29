package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBottomAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassTopAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS

/**
 * Tarjeta de cristal del diseño «negro cristalino»: degradado blanco
 * 9 % → 3,5 % en diagonal, borde blanco 15 %, radio 32 dp.
 *
 * El desenfoque real del fondo (Fase 2, RenderEffect en API 31+)
 * se añade sobre esta misma tarjeta; sin él, el degradado es el
 * aspecto final, igual que el respaldo de la app Python.
 */
@Composable
fun CrystalCard(
    modifier: Modifier = Modifier,
    radius: Dp = CardRadius,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier.glassBackground(shape),
        content = content
    )
}

/** El fondo de cristal, reutilizable por botones y píldoras. */
fun Modifier.glassSurface(shape: Shape): Modifier {
    val glass = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = GlassTopAlpha),
            Color.White.copy(alpha = GlassBottomAlpha)
        ),
        start = Offset.Zero,
        end = Offset.Infinite
    )
    return this
        .clip(shape)
        .background(glass, shape)
        .border(
            BorderStroke(BorderWidth, Color.White.copy(alpha = GlassBorderAlpha)),
            shape
        )
}

/** Cristal con el padding interior de las tarjetas (16 dp). */
fun Modifier.glassBackground(shape: Shape): Modifier =
    glassSurface(shape).padding(SpaceS)
