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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.SwitchOff
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleKnobInset
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleKnobSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.ToggleWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Interruptor estilo iOS de las filas de Band Lock: deslizamiento
 * de 0,2 s, pista gris → verde menta (ui/bandlock.py en Python).
 */
@Composable
fun ToggleSwitch(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val knobOffset: Dp by animateDpAsState(
        targetValue = if (active) ToggleWidth - ToggleKnobSize - ToggleKnobInset else ToggleKnobInset,
        animationSpec = tween(200),
        label = "knob"
    )
    val trackColor: Color by animateColorAsState(
        targetValue = if (active) Mint else SwitchOff,
        animationSpec = tween(200),
        label = "track"
    )
    Box(
        modifier = modifier
            .size(ToggleWidth, ToggleHeight)
            .clip(PillShape)
            .background(trackColor, PillShape)
            .clickable { onToggle() },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = knobOffset)
                .size(ToggleKnobSize)
                .clip(CircleShape)
                .background(White)
        )
    }
}
