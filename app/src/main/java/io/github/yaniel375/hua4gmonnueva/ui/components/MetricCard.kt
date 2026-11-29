package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarHeightSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontUnit
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontValue
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingTrackAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Barra de progreso fina (2×2 de Señal, ancho de banda de Inicio).
 */
@Composable
fun ProgressBar(
    fraction: Float,
    color: Color,
    height: Dp = BarHeightSmall,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(PillShape)
            .background(Color.White.copy(alpha = RingTrackAlpha))
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(PillShape)
                .background(color)
        )
    }
}

/**
 * Contenido de una tarjeta de métrica: etiqueta en mayúsculas con
 * espaciado de letra, valor grande, unidad, estado y barra.
 * Es la ÚNICA tarjeta de métrica de la app (Señal e Inicio).
 *
 * La variante compacta (`compact = true`, con `icon`) es la de las
 * tarjetas de intensidad de Señal del MD §3: etiqueta 11 sp, valor
 * 21 sp, unidad y estado 11 sp, barra 5 dp, icono 22 dp en esmeralda.
 */
@Composable
fun MetricContent(
    title: String,
    value: String,
    unit: String = "",
    valueFontSize: TextUnit = FontValue,
    valueColor: Color = White,
    status: String? = null,
    statusColor: Color = SecondaryText,
    barFraction: Float? = null,
    barColor: Color = SecondaryText,
    compact: Boolean = false,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    // TODO(Fase 2, Etapa 1): unificar los tamaños compactos (11 sp,
    // barra 5 dp, icono 22 dp) con tokens cuando el tema los defina.
    val labelSize = if (compact) 11.sp else FontLabel
    val smallSize = if (compact) 11.sp else FontUnit
    val barHeight = if (compact) 5.dp else BarHeightSmall
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpaceXXS)
    ) {
        if (icon != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = Emerald
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title.uppercase(),
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = labelSize,
                    letterSpacing = LabelTracking
                )
            }
        } else {
            Text(
                text = title.uppercase(),
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = labelSize,
                letterSpacing = LabelTracking
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                color = valueColor,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = valueFontSize
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = unit,
                    modifier = Modifier.padding(start = SpaceXXS),
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = smallSize
                )
            }
        }
        if (status != null) {
            Text(
                text = status,
                color = statusColor,
                fontFamily = Inter,
                fontSize = smallSize
            )
        }
        if (barFraction != null) {
            ProgressBar(fraction = barFraction, color = barColor, height = barHeight)
        }
    }
}

/**
 * Tarjeta de cristal con una métrica (grid 2×2 de Señal).
 *
 * La variante compacta (`compact = true`) aplica los valores del MD §3
 * para las tarjetas de intensidad de Señal: relleno vertical 9 /
 * horizontal 10 dp, radio 20 dp, icono 22 dp, valor 21 sp, barra 5 dp.
 *
 * Discrepancia MD vs Fase 1 §1.7: el chat anunciaba relleno 9×10, radio
 * 20 y cuadrícula a 8, pero el código del artefacto tiene relleno 12,
 * radio 24 y cuadrícula a 12. Manda el MD: se aplican 9×10 y radio 20.
 *
 * Los valores por defecto (no compactos) no cambian: las pantallas
 * actuales los usan y se rehacen en la Etapa 2.
 */
@Composable
fun MetricCard(
    title: String,
    value: String,
    unit: String = "",
    valueColor: Color = White,
    status: String? = null,
    statusColor: Color = SecondaryText,
    barFraction: Float? = null,
    barColor: Color = SecondaryText,
    compact: Boolean = false,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    if (compact) {
        CrystalCard(
            modifier = modifier,
            radius = 20.dp,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp)
        ) {
            MetricContent(
                title = title,
                value = value,
                unit = unit,
                // TODO(Fase 2, Etapa 1): token de valor compacto (21 sp).
                valueFontSize = 21.sp,
                valueColor = valueColor,
                status = status,
                statusColor = statusColor,
                barFraction = barFraction,
                barColor = barColor,
                compact = true,
                icon = icon
            )
        }
    } else {
        CrystalCard(modifier = modifier) {
            MetricContent(
                title = title,
                value = value,
                unit = unit,
                valueColor = valueColor,
                status = status,
                statusColor = statusColor,
                barFraction = barFraction,
                barColor = barColor
            )
        }
    }
}
