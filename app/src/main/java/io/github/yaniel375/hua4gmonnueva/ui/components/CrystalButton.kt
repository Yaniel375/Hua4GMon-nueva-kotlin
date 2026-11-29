package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BackButtonWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.Black
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * El ÚNICO botón de la app. Todos son píldora (radio = alto/2), 48 dp
 * de alto: Primario esmeralda sólido (texto negro), Secundario de
 * cristal (texto blanco) y Peligro (tinte rojo, texto #FFD7D7).
 * Deshabilitado → alfa 0,45.
 *
 * `Lavender` está DEPRECADO: era lavanda sólido y hoy es un alias del
 * acento esmeralda (la referencia no tiene lavanda). Se elimina en la
 * Etapa 2, cuando se rehaga Red (su único uso, en NetworkScreen).
 */
enum class ButtonStyle { Primary, Secondary, Lavender, Danger }

@Composable
fun CrystalButton(
    text: String,
    onClick: () -> Unit,
    style: ButtonStyle = ButtonStyle.Secondary,
    height: Dp = ButtonHeight,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    // Tinte rojo de peligro de la referencia (fondo rojo .13, borde .45,
    // texto #FFD7D7).
    val dangerFill = Red.copy(alpha = 0.13f)
    val dangerBorder = Red.copy(alpha = 0.45f)
    val dangerText = DangerText
    val (solidColor, contentColor) = when (style) {
        ButtonStyle.Primary -> Emerald to Black
        // Alias deprecado: Lavender pinta como Primary (esmeralda).
        ButtonStyle.Lavender -> Emerald to Black
        ButtonStyle.Secondary -> null to White
        ButtonStyle.Danger -> null to dangerText
    }
    Box(
        modifier = modifier
            .height(height)
            .clip(PillShape)
            .then(
                when {
                    solidColor != null -> Modifier.background(solidColor, PillShape)
                    style == ButtonStyle.Danger ->
                        Modifier.background(dangerFill, PillShape)
                            .border(BorderWidth, dangerBorder, PillShape)
                    else -> Modifier.glassSurface(PillShape)
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.45f),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    // TODO(Fase 2, Etapa 1): token de icono de botón (18 dp).
                    modifier = Modifier.size(18.dp),
                    tint = contentColor
                )
                Spacer(Modifier.width(8.dp))
            }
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
        height = ButtonHeight,
        modifier = modifier.width(BackButtonWidth)
    )
}
