package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleThumbInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleThumbSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleTravel
import io.github.yaniel375.hua4gmonnueva.ui.theme.BlockToggleWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SwitchMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/** Icono/spinner dentro del pomo (12 dp sobre pomo de 18 dp). */
private val BlockToggleIconSize = 12.dp

/**
 * Toggle cápsula premium Bloquear/Desbloquear (2026-12-02,
 * sustituye al `BlockButton` de tinte de 108 dp). Forma de la
 * imagen de referencia (cápsula verde con candado cerrado y
 * círculo a la izquierda; cápsula roja con candado abierto y
 * círculo a la derecha), con los colores UNIFICADOS con la
 * interfaz de la app (2026-12-02): los mismos tokens `Red` y
 * `Emerald` del resto de la interfaz, no colores muestreados
 * aparte.
 *
 * El color muestra el ESTADO actual, no la acción:
 * - DESBLOQUEADO → cápsula VERDE (`Emerald` #34F5A5, el verde
 *   de la interfaz), candado CERRADO negro sobre círculo
 *   blanco, pomo a la IZQUIERDA. Tocar = bloquear.
 * - BLOQUEADO → cápsula ROJA (`Red` #FF6B6B, el rojo de la
 *   interfaz, el mismo de la meta «Bloqueado · sin conexión»
 *   y de Desconectar/Restaurar en el Menú), candado ABIERTO
 *   negro sobre círculo blanco, pomo a la DERECHA.
 *   Tocar = desbloquear.
 *
 * Medidas (tokens en `Dimens.kt`): 42×24 dp, el mismo tamaño
 * que el interruptor pequeño de las filas de banda
 * (`SmallToggleSwitch`: 42×24, pomo 18 dp, inset 2 dp,
 * recorrido 18 dp), para unificación visual (2026-12-02).
 * Antes 80×30 dp (compacto) y 96×36 dp (original). La
 * cápsula es color sólido: funciona igual en tema oscuro.
 *
 * Animaciones: el pomo desliza en 300 ms (`SwitchMs`, curva
 * `EaseToken`, como `ToggleSwitch`) y el candado cambia con
 * `Crossfade` en la misma especificación, en fase con el
 * deslizamiento. La pista cambia de color en 280 ms (`UiMs`,
 * `CssEase`), igual que la pista de `ToggleSwitch` (F-U12: antes
 * era 300 ms/`EaseToken`); el deslizamiento del pomo no se tocó
 * (los 300 ms ya aprobados). La atenuación en `busy` y el cambio
 * candado↔spinner también van en 280 ms/`CssEase`, como el resto
 * de la app. Al pulsar, escala .97 con el `pressEffect` existente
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
 * `busy` (operación en curso): el candado funde al spinner negro
 * dentro del pomo (`Crossfade` 280 ms) y vuelve con fundido al
 * terminar, los toques quedan bloqueados
 * (`pressEffect(enabled = false)`) y el control se atenúa a
 * alfa 0,45 con fundido de 280 ms (`CssEase`), como
 * `ToggleSwitch` (antes el salto a 0,45 era instantáneo).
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
    // Posición del pomo: igual que `ToggleSwitch` (offset ON =
    // inset + recorrido = 20 dp), no ancho − pomo − inset (que
    // daba 2 dp de más); así el pomo descansa exactamente donde
    // el del interruptor de banda.
    val thumbOffset by animateDpAsState(
        targetValue = if (blocked) {
            BlockToggleThumbInset + BlockToggleTravel
        } else {
            BlockToggleThumbInset
        },
        animationSpec = motionSpec(SwitchMs, EaseToken, reduced),
        label = "blockThumb"
    )
    val trackColor by animateColorAsState(
        targetValue = if (blocked) Red else Emerald,
        // F-U12 (auditoría integral): la pista animaba en 300 ms
        // con `EaseToken`; ahora va en 280 ms con `CssEase`, igual
        // que la pista de `ToggleSwitch`. El pomo sigue en
        // 300 ms/`EaseToken` (también igual que `ToggleSwitch`).
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "blockTrack"
    )
    // C-A02 (auditoría integral): la atenuación en `busy` era
    // instantánea (`.alpha(if (busy) 0.45f …)`); ahora anima
    // como `ToggleSwitch.disabledAlpha` (mismo valor 0,45, misma
    // especificación 280 ms/`CssEase`).
    val busyAlpha by animateFloatAsState(
        targetValue = if (busy) 0.45f else 1f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "busyAlpha"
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
            .alpha(busyAlpha),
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
            // C-A03 (auditoría integral): el cambio candado↔spinner
            // era una rama `if (busy)` sin fundido (el `Crossfade`
            // solo suavizaba bloqueado↔desbloqueado en reposo).
            // Ahora el cambio de `busy` también pasa por `Crossfade`
            // (280 ms/`CssEase`, como la atenuación): al pulsar, el
            // candado funde al spinner y al terminar vuelve con
            // fundido, sin parpadeo.
            Crossfade(
                targetState = busy,
                animationSpec = motionSpec(UiMs, CssEase, reduced),
                label = "blockBusy"
            ) { isBusy ->
                if (isBusy) {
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
}
