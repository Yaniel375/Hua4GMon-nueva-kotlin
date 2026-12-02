package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Black
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockRed
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleThumbInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleThumbSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SwitchMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/** Icono/spinner dentro del pomo (16 dp sobre pomo de 28 dp). */
private val BlockToggleIconSize = 16.dp

/**
 * Toggle cápsula premium Bloquear/Desbloquear (2026-12-02,
 * sustituye al `BlockButton` de tinte de 108 dp). Referencia
 * visual: imagen del usuario (cápsula verde con candado cerrado
 * y círculo a la izquierda; cápsula roja con candado abierto y
 * círculo a la derecha).
 *
 * El botón se nombra por su ACCIÓN, como antes (muestra lo que
 * va a hacer al tocarlo), no por el estado actual:
 * - SIN bloquear → cápsula ROJA intensa (`BlockRed`, muestreado
 *   de la referencia), candado CERRADO negro sobre círculo
 *   blanco, pomo a la IZQUIERDA. Tocar = bloquear.
 * - BLOQUEADO → cápsula VERDE esmeralda (`Emerald`), candado
 *   ABIERTO negro sobre círculo blanco, pomo a la DERECHA.
 *   Tocar = desbloquear.
 *
 * Medidas (tokens en `Dimens.kt`): 96×36 dp (misma altura que
 * el botón anterior; 12 dp más estrecho, así la columna de
 * nombre/IP gana aire), pomo 28 dp con inset 4 dp, recorrido
 * 60 dp, proporción 2,67:1 (la referencia mide ~2,57:1).
 * La cápsula es color sólido: funciona igual en tema oscuro.
 *
 * Animaciones (todo en 300 ms, `SwitchMs`, con la curva del
 * token `EaseToken`, igual que `ToggleSwitch`): el pomo desliza
 * (`animateDpAsState`), la pista cambia de color
 * (`animateColorAsState`, en fase con el deslizamiento, sin
 * retraso) y el candado cambia con `Crossfade` sin salto.
 * Al pulsar, escala .97 con el `pressEffect` existente
 * (brillo .12). Con «reducir movimiento» todo es instantáneo
 * (`motionSpec`).
 *
 * SIN cambio optimista: el estado visual lo gobierna el
 * parámetro `blocked`, que viene del módem (`device.blocked`,
 * pertenencia a la lista negra del filtro MAC). El toggle solo
 * cambia cuando la relectura de confirmación de
 * `setDeviceBlocked` lo confirma y la pantalla recarga los
 * equipos; la confirmación visual es el propio cambio de
 * estado (deslizamiento + color + candado) más el toast que ya
 * existe. Si la operación falla, `blocked` no cambia y el
 * toggle conserva el estado real anterior.
 *
 * `busy` (operación en curso): el candado se sustituye por un
 * spinner negro dentro del pomo, los toques quedan bloqueados
 * (`pressEffect(enabled = false)`) y el control se atenúa a
 * alfa 0,45, como el resto de botones de la app.
 *
 * UNIFICACIÓN: este es el ÚNICO control de bloqueo/desbloqueo
 * por dispositivo de la app (verificado 2026-12-02). La
 * pantalla Filtro MAC no tiene control propio por entrada
 * (solo gestiona modo + lista); el «Desbloquear con el PUK»
 * del PIN y el «Bloquear ping WAN» de Seguridad son funciones
 * distintas y no se tocan.
 */
@Composable
fun BlockToggle(
    blocked: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val thumbOffset by animateDpAsState(
        targetValue = if (blocked) {
            BlockToggleWidth - BlockToggleThumbSize - BlockToggleThumbInset
        } else {
            BlockToggleThumbInset
        },
        animationSpec = motionSpec(SwitchMs, EaseToken, reduced),
        label = "blockThumb"
    )
    val trackColor by animateColorAsState(
        targetValue = if (blocked) Emerald else BlockRed,
        animationSpec = motionSpec(SwitchMs, EaseToken, reduced),
        label = "blockTrack"
    )
    Box(
        modifier = modifier
            .size(BlockToggleWidth, BlockToggleHeight)
            .shadow(4.dp, PillShape)
            .background(trackColor, PillShape)
            .pressEffect(
                scale = 0.97f,
                brighten = 0.12f,
                shape = PillShape,
                enabled = !busy,
                onClick = onClick
            )
            .alpha(if (busy) 0.45f else 1f),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(BlockToggleThumbSize)
                .shadow(2.dp, CircleShape)
                .background(White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (busy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(BlockToggleIconSize),
                    color = Black,
                    strokeWidth = 2.dp
                )
            } else {
                Crossfade(
                    targetState = blocked,
                    animationSpec = motionSpec(SwitchMs, EaseToken, reduced),
                    label = "blockLock"
                ) { isBlocked ->
                    Icon(
                        imageVector = if (isBlocked) ViewIcons.LockOpen else ViewIcons.Lock,
                        contentDescription = if (isBlocked) "Desbloquear" else "Bloquear",
                        modifier = Modifier.size(BlockToggleIconSize),
                        tint = Black
                    )
                }
            }
        }
    }
}
