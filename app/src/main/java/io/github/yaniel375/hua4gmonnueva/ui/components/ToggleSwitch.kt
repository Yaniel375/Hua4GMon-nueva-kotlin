package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.PressMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.SwitchMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleKnobInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleKnobSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallKnobInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallKnobSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleTinyHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleTinyKnobInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleTinyKnobSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleTinyWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/**
 * Interruptor estilo iOS de las filas de Band Lock (vista viva
 * v32, Etapa 3): el pulgar desliza en 0,3 s con la curva del token
 * (el MD decía 0,2 s y quedó corregido) y la pista cambia de
 * color en .28s; al pulsar, el pulgar se ensancha ×1,14. El
 * interruptor NO escala como los botones (la vista no lo escala).
 *
 * Medidas de la referencia: genérico 52 × 32 dp, pulgar 24 dp,
 * inset 3 dp, recorrido 20 dp; variante pequeña para filas de
 * banda 42 × 24 dp, pulgar 18 dp, inset 2 dp, recorrido 18 dp
 * (`small = true`); variante diminuta para Red compacta (tanda 2)
 * 38 × 22 dp, pulgar 16 dp, inset 2 dp, recorrido 16 dp
 * (`tiny = true`). El offset ON es `inset + recorrido` (23/20/18 dp),
 * no `ancho − pomo − inset` (que daba 2 dp de más en las 3 variantes).
 *
 * Pistas de la vista: ON esmeralda 45 % + borde esmeralda 55 %,
 * OFF blanco 14 % + borde blanco 18 % (1 dp, PillShape); el color
 * de pista y el de borde animan con la misma curva (CssEase, .28 s).
 * Limitación: la sombra interior (inset) de la pista OFF de la vista
 * (`inset 0 1px 0 rgba(255,255,255,.10)`) no se puede hacer en
 * Compose y no se implementa.
 */
@Composable
fun ToggleSwitch(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    tiny: Boolean = false,
    enabled: Boolean = true
) {
    val reduced = LocalReducedMotion.current
    val width = when {
        tiny -> ToggleTinyWidth
        small -> ToggleSmallWidth
        else -> ToggleWidth
    }
    val height = when {
        tiny -> ToggleTinyHeight
        small -> ToggleSmallHeight
        else -> ToggleHeight
    }
    val knobSize = when {
        tiny -> ToggleTinyKnobSize
        small -> ToggleSmallKnobSize
        else -> ToggleKnobSize
    }
    val knobInset = when {
        tiny -> ToggleTinyKnobInset
        small -> ToggleSmallKnobInset
        else -> ToggleKnobInset
    }
    // Recorrido del pulgar (vista: translateX 20/18/16 px).
    val travel = when {
        tiny -> 16.dp
        small -> 18.dp
        else -> 20.dp
    }
    val knobOffset: Dp by animateDpAsState(
        targetValue = if (active) knobInset + travel else knobInset,
        animationSpec = motionSpec(SwitchMs, EaseToken, reduced),
        label = "knob"
    )
    val trackColor: Color by animateColorAsState(
        targetValue = if (active) Emerald.copy(alpha = 0.45f) else White.copy(alpha = 0.14f),
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "track"
    )
    val trackBorderColor: Color by animateColorAsState(
        targetValue = if (active) Emerald.copy(alpha = 0.55f) else White.copy(alpha = 0.18f),
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "trackBorder"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val knobScaleX by animateFloatAsState(
        targetValue = if (pressed) 1.14f else 1f,
        animationSpec = motionSpec(PressMs, CssEase, reduced),
        label = "knobPress"
    )
    // F-02 (360-F): deshabilitado se veía igual que habilitado (el
    // `clickable(enabled = ...)` bloquea el toque pero nada lo
    // mostraba). Misma atenuación que CrystalButton (alfa 0,45).
    val disabledAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.45f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "disabledAlpha"
    )
    Box(
        modifier = modifier
            .size(width, height)
            .clip(PillShape)
            .background(trackColor, PillShape)
            .border(BorderWidth, trackBorderColor, PillShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) { onToggle() }
            .alpha(disabledAlpha),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = knobOffset)
                .size(knobSize)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(White)
                .graphicsLayer { scaleX = knobScaleX }
        )
    }
}

/** Variante pequeña (42 × 24 dp) para las filas de banda. */
@Composable
fun SmallToggleSwitch(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    // F-01 (360-F): sin `enabled` la variante pequeña ignoraba el
    // `enabled = !state.busy` de la fila (BandLockPanel.kt:593): la
    // fila bloqueaba su `pressEffect` pero el interruptor seguía
    // cambiando la selección durante la aplicación. Cableado en
    // BandLockPanel (:475/:477) por el coordinador (P-F1).
    enabled: Boolean = true
) {
    ToggleSwitch(active = active, onToggle = onToggle, modifier = modifier, small = true, enabled = enabled)
}

/** Variante diminuta (38 × 22 dp) para las filas compactas de Red. */
@Composable
fun TinyToggleSwitch(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    // F-01 (360-F): igual que SmallToggleSwitch.
    enabled: Boolean = true
) {
    ToggleSwitch(active = active, onToggle = onToggle, modifier = modifier, tiny = true, enabled = enabled)
}
