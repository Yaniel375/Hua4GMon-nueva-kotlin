package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SwitchOff
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleKnobInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleKnobSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallKnobInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallKnobSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleSmallWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Interruptor estilo iOS de las filas de Band Lock: deslizamiento
 * de 0,2 s, pista gris → verde esmeralda (ui/bandlock.py en Python).
 *
 * Medidas de la referencia: genérico 52 × 32 dp, pulgar 24 dp,
 * inset 3 dp; variante pequeña para filas de banda 42 × 24 dp,
 * pulgar 18 dp, inset 2 dp (`small = true`).
 */
@Composable
fun ToggleSwitch(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false
) {
    val width = if (small) ToggleSmallWidth else ToggleWidth
    val height = if (small) ToggleSmallHeight else ToggleHeight
    val knobSize = if (small) ToggleSmallKnobSize else ToggleKnobSize
    val knobInset = if (small) ToggleSmallKnobInset else ToggleKnobInset
    val knobOffset: Dp by animateDpAsState(
        targetValue = if (active) width - knobSize - knobInset else knobInset,
        animationSpec = tween(200),
        label = "knob"
    )
    val trackColor: Color by animateColorAsState(
        targetValue = if (active) Emerald else SwitchOff,
        animationSpec = tween(200),
        label = "track"
    )
    Box(
        modifier = modifier
            .size(width, height)
            .clip(PillShape)
            .background(trackColor, PillShape)
            .clickable { onToggle() },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = knobOffset)
                .size(knobSize)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(White)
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
