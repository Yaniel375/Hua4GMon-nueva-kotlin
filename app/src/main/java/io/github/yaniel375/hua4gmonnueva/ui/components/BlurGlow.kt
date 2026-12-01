package io.github.yaniel375.hua4gmonnueva.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlurRadius

/**
 * Resplandor radial (halo) detrás de las tarjetas, con desenfoque
 * real en API 31+ (RenderEffect, como el FBO gaussiano de ui/blur.py).
 *
 * Si el desenfoque falla o la API es menor, el degradado radial
 * sigue siendo suave por sí mismo: ese es el respaldo, igual que
 * el degradado de la app Python.
 */
@Composable
fun BlurGlow(
    color: Color,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    val blurPx = with(LocalDensity.current) { BlurRadius.toPx() }
    // 2026-12-01 (M-02): el RenderEffect se creaba DENTRO del
    // graphicsLayer en cada recomposición (cada tick de 2 s del
    // sondeo), invalidando el RenderNode y obligando a re-calcular
    // el desenfoque en GPU. Recordado por blurPx (solo cambia con
    // la densidad): el efecto visual es idéntico, se calcula una vez.
    val blurRenderEffect = remember(blurPx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                RenderEffect.createBlurEffect(
                    blurPx, blurPx, Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            }.getOrNull()
        } else {
            null
        }
    }
    Box(
        modifier = modifier
            .graphicsLayer {
                renderEffect = blurRenderEffect
            }
            .drawBehind {
                val radius = size.minDimension / 2f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                        center = center,
                        radius = radius
                    )
                )
            }
    )
}
