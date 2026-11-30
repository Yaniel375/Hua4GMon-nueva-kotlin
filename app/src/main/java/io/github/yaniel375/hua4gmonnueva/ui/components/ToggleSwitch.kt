package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.PressMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.SwitchMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.SwitchOff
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
 * (`tiny = true`).
 */
@Composable
fun ToggleSwitch(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    tiny: Boolean = false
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
    val knobOffset: Dp by animateDpAsState(
        targetValue = if (active) width - knobSize - knobInset else knobInset,
        animationSpec = motionSpec(SwitchMs, EaseToken, reduced),
        label = "knob"
    )
    val trackColor: Color by animateColorAsState(
        targetValue = if (active) Emerald else SwitchOff,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "track"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val knobScaleX by animateFloatAsState(
        targetValue = if (pressed) 1.14f else 1f,
        animationSpec = motionSpec(PressMs, CssEase, reduced),
        label = "knobPress"
    )
    Box(
        modifier = modifier
            .size(width, height)
            .clip(PillShape)
            .background(trackColor, PillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onToggle() },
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
    modifier: Modifier = Modifier
) {
    ToggleSwitch(active = active, onToggle = onToggle, modifier = modifier, small = true)
}

/** Variante diminuta (38 × 22 dp) para las filas compactas de Red. */
@Composable
fun TinyToggleSwitch(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    ToggleSwitch(active = active, onToggle = onToggle, modifier = modifier, tiny = true)
}
