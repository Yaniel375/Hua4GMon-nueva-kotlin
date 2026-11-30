package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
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
 * tarjeta sube 14 px desde escala .985 con fundido, .3s con la
 * curva del token, retardo de 40 ms por índice (0 a 8, hasta
 * 320 ms). Se repite en cada entrada a la pantalla (`enterKey`).
 *
 * Con «reducir movimiento» la tarjeta aparece directa, sin
 * animación (la vista acorta las transiciones a .01 ms).
 */
@Composable
fun Modifier.staggeredEnter(index: Int): Modifier {
    val enterKey = LocalEnterKey.current
    val reduced = LocalReducedMotion.current
    val density = LocalDensity.current
    val risePx = with(density) { 14.dp.toPx() }
    val alpha = remember { Animatable(if (reduced) 1f else 0f) }
    val offsetY = remember { Animatable(if (reduced) 0f else risePx) }
    val scale = remember { Animatable(if (reduced) 1f else 0.985f) }
    LaunchedEffect(enterKey) {
        if (reduced) {
            alpha.snapTo(1f)
            offsetY.snapTo(0f)
            scale.snapTo(1f)
        } else {
            alpha.snapTo(0f)
            offsetY.snapTo(risePx)
            scale.snapTo(0.985f)
            val delay = index * StaggerStepMs
            launch { alpha.animateTo(1f, tween(StaggerMs, delay, EaseToken)) }
            launch { offsetY.animateTo(0f, tween(StaggerMs, delay, EaseToken)) }
            launch { scale.animateTo(1f, tween(StaggerMs, delay, EaseToken)) }
        }
    }
    return graphicsLayer {
        this.alpha = alpha.value
        translationY = offsetY.value
        scaleX = scale.value
        scaleY = scale.value
    }
}
