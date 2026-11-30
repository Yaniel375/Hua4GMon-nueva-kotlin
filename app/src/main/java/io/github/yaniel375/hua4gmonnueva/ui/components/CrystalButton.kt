package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BackButtonWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.Black
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintActiveAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintText
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/**
 * El ÚNICO botón de la app. Todos son píldora (radio = alto/2), 48 dp
 * de alto: Primario esmeralda sólido (texto negro), Tinte esmeralda
 * sobre cristal (texto #C9FFE7, como `.btn.lav` de la vista: el botón
 * «Bandas» del hero y «Desbloquear» de dispositivos), Secundario de
 * cristal (texto blanco) y Peligro (tinte rojo, texto #FFD7D7).
 *
 * Presión de la vista viva (Etapa 3): escala .97 + brillo 1.28 en
 * .16s con la `ease` de CSS. Deshabilitado → alfa 0,45 con
 * transición de .28s (la vista: `btn:disabled` opacidad .45 en .28s).
 *
 * `fontSize`/`iconSize` permiten las medidas exactas de cada vista:
 * las cuadrículas de Red usan texto 13 sp e icono 16 dp; el resto
 * usa los valores por defecto (14 sp / 18 dp).
 */
enum class ButtonStyle { Primary, Secondary, Danger, Tint }

@Composable
fun CrystalButton(
    text: String,
    onClick: () -> Unit,
    style: ButtonStyle = ButtonStyle.Secondary,
    height: Dp = ButtonHeight,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    fontSize: TextUnit = FontBody,
    iconSize: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    // Tinte rojo de peligro de la referencia (fondo rojo .13, borde .45,
    // texto #FFD7D7).
    val dangerFill = Red.copy(alpha = 0.13f)
    val dangerBorder = Red.copy(alpha = 0.45f)
    val dangerText = DangerText
    val (solidColor, contentColor) = when (style) {
        ButtonStyle.Primary -> Emerald to Black
        ButtonStyle.Secondary -> null to White
        ButtonStyle.Danger -> null to dangerText
        ButtonStyle.Tint -> null to MintText
    }
    val reduced = LocalReducedMotion.current
    val disabledAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.45f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "disabledAlpha"
    )
    Box(
        modifier = modifier
            .height(height)
            .then(
                when {
                    solidColor != null -> Modifier.background(solidColor, PillShape)
                    style == ButtonStyle.Danger ->
                        Modifier.background(dangerFill, PillShape)
                            .border(BorderWidth, dangerBorder, PillShape)
                    style == ButtonStyle.Tint ->
                        // Tinte esmeralda sobre el mismo cristal
                        // (`.btn.lav` de la vista): degradado esmeralda
                        // .30 → .20 → .24 sobre el cristal, borde
                        // esmeralda al 50 %, texto #C9FFE7.
                        Modifier.glassSurface(PillShape)
                            .background(
                                Brush.linearGradient(
                                    colorStops = arrayOf(
                                        0.0f to Emerald.copy(alpha = MintGlassAlpha),
                                        0.6f to EmeraldDark.copy(alpha = 0.20f),
                                        1.0f to Emerald.copy(alpha = MintActiveAlpha)
                                    )
                                ),
                                PillShape
                            )
                            .border(
                                BorderWidth,
                                Emerald.copy(alpha = MintBorderAlpha),
                                PillShape
                            )
                    else -> Modifier.glassSurface(PillShape)
                }
            )
            .pressEffect(
                scale = 0.97f,
                brighten = 0.12f,
                enabled = enabled,
                shape = PillShape,
                onClick = onClick
            )
            .alpha(disabledAlpha),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = contentColor
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = fontSize,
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

/**
 * Botón circular «Atrás» de 48 dp con chevron (cabeceras de Bandas
 * y Celda, como la vista viva: «Volver a Inicio»). Mismo cristal
 * que el botón circular de actualizar de Inicio.
 */
@Composable
fun CircleBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(ButtonHeight)
            .glassSurface(CircleShape)
            .border(BorderWidth, GlassBorder, CircleShape)
            .pressEffect(
                scale = 0.97f,
                brighten = 0.12f,
                shape = CircleShape,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.ChevronLeft,
            contentDescription = "Volver a Inicio",
            modifier = Modifier.size(IconSize),
            tint = White
        )
    }
}
