package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceM
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToastEnterMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToastExitMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToastVisibleMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.delay

/**
 * Toast de la vista viva v32 (Etapa 3): sube 16 px en .3 s con
 * EaseToken + fundido de entrada en .25 s, visible 2600 ms, sale
 * en .25 s, a 104 px del borde inferior (justo encima de la barra
 * flotante). La vista (`.toast`): `transition: transform .3s
 * cubic-bezier(.22,.9,.3,1), opacity .25s ease`.
 *
 * El Toast de Android no permite ni esa posición ni esa duración
 * ni la animación, así que el aviso es un composable propio
 * (ToastHost) que vive en MainActivity, encima del NavHost. Las
 * pantallas lo usan con `LocalToastHost.current.show(texto)` en
 * vez de `Toast.makeText(...)`.
 *
 * Estilo: la vista no especifica el aspecto del toast, así que es
 * la píldora de cristal de la app (mismo acabado que las tarjetas
 * y los botones), texto blanco 14 sp/600.
 */
class ToastHostState {
    var message by mutableStateOf<String?>(null)
        private set
    var nonce by mutableStateOf(0)
        private set

    fun show(text: String) {
        message = text
        nonce++
    }

    internal fun clear() {
        message = null
    }
}

val LocalToastHost = staticCompositionLocalOf { ToastHostState() }

/** Fundido de entrada del toast: .25 s (la vista: opacidad .25 s;
 * el desplazamiento entra en .3 s, `ToastEnterMs`). */
private const val ToastFadeInMs = 250

@Composable
fun ToastHost(
    state: ToastHostState,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    var visible by remember { mutableStateOf(false) }
    val current = state.message
    LaunchedEffect(state.nonce) {
        val myNonce = state.nonce
        if (current != null) {
            visible = true
            delay(ToastVisibleMs.toLong())
            visible = false
            delay(ToastExitMs.toLong())
            if (state.nonce == myNonce) state.clear()
        }
    }
    AnimatedVisibility(
        visible = visible && current != null,
        enter = if (reduced) EnterTransition.None
        else slideInVertically(
            animationSpec = tween(ToastEnterMs, easing = EaseToken),
            initialOffsetY = { 16 }
        ) + fadeIn(
            animationSpec = tween(ToastFadeInMs)
        ),
        exit = if (reduced) ExitTransition.None
        else slideOutVertically(
            animationSpec = tween(ToastExitMs),
            targetOffsetY = { 16 }
        ) + fadeOut(
            animationSpec = tween(ToastExitMs)
        ),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .glassSurface(PillShape)
                    .padding(horizontal = SpaceM, vertical = SpaceCardGap)
            ) {
                Text(
                    text = current ?: "",
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody
                )
            }
        }
    }
}
