package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.PressMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/**
 * Presión de la vista viva v32 (Etapa 3): escala + brillo en .16s
 * con la `ease` de CSS (NO con la curva del token).
 *
 * El brillo de CSS (`filter: brightness()`) no existe en Compose:
 * se aproxima con un velo blanco encima del contenido mientras se
 * pulsa (1.28 → .12, 1.25 → .10, 1.22 → .08). En fondos oscuros
 * el efecto es el mismo: un aclarado suave.
 *
 * Valores de la vista:
 * - Botones, icon-btn, picks y nav-items: escala .97 + brillo 1.28.
 * - Filas de Menú y radio-rows: escala .98 + brillo 1.22.
 * - Filas de banda: escala .99 + brillo 1.25.
 * - Nav-item: escala .97 + brillo 1.25.
 *
 * NO aplica a chips informativos, filas clave-valor de Información
 * ni texto del hero (no son botones); el interruptor no escala (su
 * pulgar se ensancha al pulsar, ver ToggleSwitch).
 */
@Composable
fun Modifier.pressEffect(
    scale: Float = 0.97f,
    brighten: Float = 0.12f,
    enabled: Boolean = true,
    shape: Shape = PillShape,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduced = LocalReducedMotion.current
    val animatedScale by animateFloatAsState(
        targetValue = if (pressed) scale else 1f,
        animationSpec = motionSpec(PressMs, CssEase, reduced),
        label = "pressScale"
    )
    val overlayAlpha by animateFloatAsState(
        targetValue = if (pressed) brighten else 0f,
        animationSpec = motionSpec(PressMs, CssEase, reduced),
        label = "pressBright"
    )
    return this
        .clip(shape)
        .graphicsLayer {
            scaleX = animatedScale
            scaleY = animatedScale
        }
        .drawWithContent {
            drawContent()
            if (overlayAlpha > 0f) {
                drawRect(Color.White, alpha = overlayAlpha)
            }
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}
