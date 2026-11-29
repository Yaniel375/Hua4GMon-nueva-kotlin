package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BackButtonWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.Black
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeightSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Lavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * El ÚNICO botón de la app. Todos son píldora (radio = alto/2):
 * Primario menta (fondo sólido, texto negro), Secundario de cristal,
 * Lavanda sólido (acciones principales secundarias) y Peligro
 * (texto rojo sobre cristal, para Desconectar).
 */
enum class ButtonStyle { Primary, Secondary, Lavender, Danger }

@Composable
fun CrystalButton(
    text: String,
    onClick: () -> Unit,
    style: ButtonStyle = ButtonStyle.Secondary,
    height: Dp = ButtonHeight,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val (solidColor, contentColor) = when (style) {
        ButtonStyle.Primary -> Mint to Black
        ButtonStyle.Lavender -> Lavender to Black
        ButtonStyle.Secondary -> null to White
        ButtonStyle.Danger -> null to Red
    }
    Box(
        modifier = modifier
            .height(height)
            .clip(PillShape)
            .then(
                if (solidColor != null) Modifier.background(solidColor, PillShape)
                else Modifier.glassSurface(PillShape)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = FontBody,
            maxLines = 1
        )
    }
}

/** Botón «Atrás» de ancho fijo, igual en todas las pantallas. */
@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CrystalButton(
        text = "Atrás",
        onClick = onClick,
        height = ButtonHeightSmall,
        modifier = modifier.width(BackButtonWidth)
    )
}
