package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.DemoDotSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.DemoPillHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.DemoPulseMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape

/**
 * Pastilla «DEMO · datos simulados» (Fase 2 de la auditoría).
 * Visible en las 8 pantallas cuando el modo DEMO está activo;
 * al conectar al router real se quita de todas.
 *
 * Medidas de la referencia (banner DEMO): 44 dp de alto mínimo,
 * padding 10 × 16 dp, punto ámbar de 9 dp, fondo ámbar .14 + borde
 * ámbar .45. El punto SOLO cambia de opacidad (1 → .35 → 1) en
 * ciclo de 1,6 s ease-in-out infinito, SIN escala ni cambio de
 * tamaño, con un brillo ámbar fijo detrás; el texto no anima
 * (Etapa 3, verificado contra la fuente viva).
 */
@Composable
fun DemoPill(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val pulse = rememberInfiniteTransition(label = "demoPulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(DemoPulseMs / 2, easing = CssEase),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )
    // F-07 (360-F): el retorno va DESPUÉS de los `remember`: antes
    // estaba antes y la transición infinita se creaba de forma
    // condicional (si `visible` cambiaba, los slots no coincidían).
    // El único llamador pasa siempre `visible = true`, así que el
    // comportamiento no cambia; solo se ordena el ciclo de vida.
    if (!visible) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(DemoPillHeight)
            .clip(PillShape)
            .background(Amber.copy(alpha = AmberGlassAlpha), PillShape)
            .border(BorderWidth, Amber.copy(alpha = AmberBorderAlpha), PillShape),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Brillo ámbar fijo detrás del punto.
                Box(
                    Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(Amber.copy(alpha = 0.20f))
                )
                Box(
                    Modifier
                        .size(DemoDotSize)
                        .clip(CircleShape)
                        .background(Amber)
                        .graphicsLayer {
                            alpha = if (reduced) 1f else dotAlpha
                        }
                )
            }
            Text(
                text = "DEMO · datos simulados",
                color = Amber,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontHeaderSubtitle,
                letterSpacing = 0.27.sp
            )
        }
    }
}
