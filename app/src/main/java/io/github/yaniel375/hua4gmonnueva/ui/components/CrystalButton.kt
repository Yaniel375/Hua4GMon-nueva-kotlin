package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BackButtonWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontButton
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintActiveAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/**
 * El ÚNICO botón de la app. Todos son píldora (radio = alto/2), 48 dp
 * de alto mínimo: Primario tinte esmeralda sobre cristal con texto blanco
 * (`.btn.accent` de la vista: «Conectar», «Aplicar fijación», «Fijar
 * celda», «Responder» y los confirmar de las hojas), Tinte esmeralda
 * igual que Primario (`.btn.lav`: el botón «Bandas» del hero y
 * «Desbloquear» de dispositivos), Secundario de cristal (texto
 * blanco) y Peligro (degradado rojo .16/.10/.13 sobre el cristal,
 * borde rojo 45 %, texto #FFD7D7). La vista no tiene
 * ningún botón sólido: el sólido desapareció (auditoría G1).
 *
 * Medidas de la vista (`.btn`): texto 14,5 sp, relleno horizontal
 * 18 dp, sombra exterior `0 10px 24px rgba(0,0,0,.35)` (elevación
 * 10 dp, misma forma del botón). La altura es mínima, no fija: los
 * botones de rejilla permiten 2 líneas (vista: `min-height: 48px`).
 *
 * Presión de la vista viva (Etapa 3): escala .97 + brillo 1.28 en
 * .16s con la `ease` de CSS. Deshabilitado → alfa 0,45 con
 * transición de .28s (la vista: `btn:disabled` opacidad .45 en .28s).
 *
 * `fontSize`/`iconSize` permiten las medidas exactas de cada vista:
 * las cuadrículas de Red usan texto 13 sp e icono 16 dp; el resto
 * usa los valores por defecto (14,5 sp / 18 dp).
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
    fontSize: TextUnit = FontButton,
    iconSize: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    // Peligro de la vista (`.btn.danger`): degradado rojo .16/.10/.13
    // SOBRE el cristal + borde rojo 45 %, texto #FFD7D7.
    val dangerBorder = Red.copy(alpha = 0.45f)
    val dangerText = DangerText
    val contentColor = when (style) {
        ButtonStyle.Primary -> White
        ButtonStyle.Secondary -> White
        ButtonStyle.Danger -> dangerText
        ButtonStyle.Tint -> White
    }
    val reduced = LocalReducedMotion.current
    val disabledAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.45f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "disabledAlpha"
    )
    Box(
        modifier = modifier
            .heightIn(min = height)
            .shadow(
                elevation = 10.dp,
                shape = PillShape,
                spotColor = Color.Black.copy(alpha = 0.35f),
                ambientColor = Color.Black.copy(alpha = 0.35f)
            )
            .then(
                when {
                    style == ButtonStyle.Danger ->
                        // Degradado rojo sobre el mismo cristal
                        // (`.btn.danger` de la vista).
                        Modifier.glassSurface(PillShape)
                            .background(
                                Brush.linearGradient(
                                    colorStops = arrayOf(
                                        0.0f to Red.copy(alpha = 0.16f),
                                        0.6f to Red.copy(alpha = 0.10f),
                                        1.0f to Red.copy(alpha = 0.13f)
                                    )
                                ),
                                PillShape
                            )
                            .border(BorderWidth, dangerBorder, PillShape)
                    style == ButtonStyle.Tint || style == ButtonStyle.Primary ->
                        // Tinte esmeralda sobre el mismo cristal
                        // (`.btn.accent` / `.btn.lav` de la vista):
                        // degradado esmeralda .30 → .20 → .24 sobre el
                        // cristal, borde esmeralda al 50 %, texto blanco.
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
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
