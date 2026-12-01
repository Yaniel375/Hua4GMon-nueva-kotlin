package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassTop
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillDarkText
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Acento de una píldora. La ÚNICA píldora de la app: chips de estado,
 * pastillas de tecnología, contador de bandas, «Conectado»…
 *
 * `Lavender` está DEPRECADO: era lavanda y hoy es un alias del acento
 * esmeralda (la referencia no tiene lavanda). Se elimina en la Etapa 2,
 * cuando se rehagan las pantallas (Señal lo usa para la píldora de
 * tecnología cuando hay NR; ahora pinta en esmeralda como el resto).
 */
enum class PillAccent { None, Mint, Lavender, Amber }

/**
 * Píldora de texto. `solid = true` es la variante rellena, la
 * píldora técnica (`.tech-pill`) de la vista: degradado 135°
 * esmeralda → esmeralda oscuro, texto #06281A, sombra
 * `0 6px 18px rgba(52,245,165,.35)` y relleno horizontal 16 dp.
 * La variante no sólida no cambia.
 */
@Composable
fun Pill(
    text: String,
    accent: PillAccent = PillAccent.None,
    solid: Boolean = false,
    height: Dp = PillHeight,
    fontSize: TextUnit = FontChip,
    textColor: Color? = null,
    fontFamily: FontFamily = Inter,
    modifier: Modifier = Modifier
) {
    // Degradado 135° (de arriba-izquierda a abajo-derecha) de la
    // píldora técnica; la vista no le pone borde.
    val solidGradient: Brush? = if (solid && accent == PillAccent.Mint) {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Emerald,
                1.0f to EmeraldDark
            )
        )
    } else {
        null
    }
    val (fill, border, color) = when {
        solid && accent == PillAccent.Mint ->
            Triple(Emerald, Color.Transparent, PillDarkText)
        accent == PillAccent.Mint ->
            Triple(Emerald.copy(alpha = MintGlassAlpha), Emerald.copy(alpha = MintBorderAlpha), White)
        accent == PillAccent.Lavender ->
            // Alias deprecado: Lavender pinta como Emerald (esmeralda).
            Triple(Emerald.copy(alpha = MintGlassAlpha), Emerald.copy(alpha = MintBorderAlpha), White)
        accent == PillAccent.Amber ->
            Triple(Amber.copy(alpha = AmberGlassAlpha), Amber.copy(alpha = AmberBorderAlpha), White)
        else ->
            Triple(GlassTop, GlassBorder, White)
    }
    Box(
        modifier = modifier
            .height(height)
            .then(
                if (solidGradient != null) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = PillShape,
                        spotColor = Emerald.copy(alpha = 0.35f),
                        ambientColor = Emerald.copy(alpha = 0.35f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(PillShape)
            .then(
                if (solidGradient != null) Modifier.background(solidGradient, PillShape)
                else Modifier.background(fill, PillShape)
            )
            .border(BorderWidth, border, PillShape)
            // Relleno horizontal 16 dp solo en la variante sólida
            // (la vista: `padding: 8px 16px`); PillPadding (12 dp)
            // NO cambia: también lo usa la barra inferior.
            .padding(horizontal = if (solidGradient != null) 16.dp else PillPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor ?: color,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
