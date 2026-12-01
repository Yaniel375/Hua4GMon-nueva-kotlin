package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.StaggerMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.StaggerStepMs
import kotlinx.coroutines.launch

/**
 * Contador de entradas a pantalla: MainActivity lo incrementa en
 * cada cambio de destino. La entrada escalonada se repite en cada
 * entrada a la pantalla, como en la vista viva (el cambio de
 * destino es el momento exacto; volver del segundo plano NO
 * re-anima, porque el destino no cambia).
 */
val LocalEnterKey = staticCompositionLocalOf { 0 }

/**
 * Entrada escalonada de la vista viva (`.anim`, Etapa 3): cada
 * tarjeta entra con fundido + escala .985→1, .3s con la curva del
 * token, retardo de 40 ms por índice (tope global en 6, hasta
 * 240 ms). Se repite en cada entrada a la pantalla (`enterKey`).
 *
 * 2026-12-01 (B-ANIM-01): SIN desplazamiento vertical. Antes cada
 * tarjeta subía 14 dp y el `verticalScroll` del ScreenScaffold
 * recortaba ese dibujo en el borde inferior del viewport (14 dp de
 * subida > 12 dp de respiro final), en todas las pantallas y en
 * cada navegación. El fundido del NavHost manda como única
 * transición de pantalla; el escalonado es solo opacidad + escala,
 * que no desplazan nada y ningún contenedor puede recortar.
 *
 * Con «reducir movimiento» la tarjeta aparece directa, sin
 * animación (la vista acorta las transiciones a .01 ms).
 */
@Composable
fun Modifier.staggeredEnter(index: Int): Modifier {
    val enterKey = LocalEnterKey.current
    val reduced = LocalReducedMotion.current
    val alpha = remember { Animatable(if (reduced) 1f else 0f) }
    val scale = remember { Animatable(if (reduced) 1f else 0.985f) }
    LaunchedEffect(enterKey) {
        if (reduced) {
            alpha.snapTo(1f)
            scale.snapTo(1f)
        } else {
            alpha.snapTo(0f)
            scale.snapTo(0.985f)
            // Tope global (B-ANIM-02 / M-ANIM-04): sin tope, en APN
            // con N perfiles los botones animaban a 300 + 40·(N+2) ms
            // (780 ms con 10 perfiles). A partir del 7º elemento
            // todos entran juntos: retardo máximo 240 ms, entrada
            // total máxima 540 ms. Los índices por pantalla NO se
            // tocan; el tope vive solo aquí.
            val delay = minOf(index, 6) * StaggerStepMs
            launch { alpha.animateTo(1f, tween(StaggerMs, delay, EaseToken)) }
            launch { scale.animateTo(1f, tween(StaggerMs, delay, EaseToken)) }
        }
    }
    return graphicsLayer {
        this.alpha = alpha.value
        scaleX = scale.value
        scaleY = scale.value
    }
}
