package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Black
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowTopOffset
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.ScreenBottomPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceL
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceScreenMargin
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Título de pantalla (24 sp, blanco, negrita).
 */
@Composable
fun ScreenTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = White,
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = FontTitle
    )
}

/** Etiqueta pequeña en mayúsculas (etiquetas de campo, leyendas). */
@Composable
fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = SecondaryText,
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = FontChip,
        letterSpacing = LabelTracking
    )
}

/** Texto de estado de una pantalla (líneas de error / aviso). */
@Composable
fun StatusText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontFamily = Inter,
        fontSize = FontBody
    )
}

/**
 * Estructura común de las 8 pantallas: fondo negro, halo con
 * desenfoque real arriba, contenido con scroll vertical y
 * centrado cuando el contenido es corto (ui/common.py).
 * La pastilla DEMO va tras la cabecera, salvo en las pantallas que
 * no la llevan en la vista (Información: `showDemoPill = false`).
 */
@Composable
fun ScreenScaffold(
    isDemo: Boolean,
    showDemoPill: Boolean = true,
    glowColor: Color? = null,
    glowAlpha: Float = 0f,
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Black)
    ) {
        if (glowColor != null) {
            BlurGlow(
                color = glowColor,
                alpha = glowAlpha,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = GlowTopOffset)
                    .size(GlowSize)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = SpaceScreenMargin,
                    end = SpaceScreenMargin,
                    top = SpaceL,
                    bottom = ScreenBottomPadding
                ),
            verticalArrangement = Arrangement.spacedBy(SpaceCardGap, Alignment.CenterVertically)
        ) {
            header()
            if (isDemo && showDemoPill) {
                DemoPill(visible = true, modifier = Modifier.staggeredEnter(0))
            }
            content()
        }
    }
}
