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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Black
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassTopAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Lavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.LavenderBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.LavenderGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Acento de una píldora. La ÚNICA píldora de la app: chips de estado,
 * pastillas de tecnología, contador de bandas, «Conectado»…
 */
enum class PillAccent { None, Mint, Lavender, Amber }

/**
 * Píldora de texto. `solid = true` es la variante rellena
 * (texto negro sobre menta, como el botón primario).
 */
@Composable
fun Pill(
    text: String,
    accent: PillAccent = PillAccent.None,
    solid: Boolean = false,
    height: Dp = PillHeight,
    fontSize: TextUnit = FontChip,
    textColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val (fill, border, color) = when {
        solid && accent == PillAccent.Mint ->
            Triple(Mint, Mint.copy(alpha = MintBorderAlpha), Black)
        accent == PillAccent.Mint ->
            Triple(Mint.copy(alpha = MintGlassAlpha), Mint.copy(alpha = MintBorderAlpha), White)
        accent == PillAccent.Lavender ->
            Triple(Lavender.copy(alpha = LavenderGlassAlpha), Lavender.copy(alpha = LavenderBorderAlpha), White)
        accent == PillAccent.Amber ->
            Triple(Amber.copy(alpha = AmberGlassAlpha), Amber.copy(alpha = AmberBorderAlpha), White)
        else ->
            Triple(Color.White.copy(alpha = GlassTopAlpha), Color.White.copy(alpha = GlassBorderAlpha), White)
    }
    Box(
        modifier = modifier
            .height(height)
            .clip(PillShape)
            .background(fill, PillShape)
            .border(BorderWidth, border, PillShape)
            .padding(horizontal = PillPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor ?: color,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            maxLines = 1
        )
    }
}
