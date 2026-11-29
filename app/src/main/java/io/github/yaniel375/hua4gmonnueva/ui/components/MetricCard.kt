package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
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
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarHeightSmall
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpaceXXS)
    ) {
        Text(
            text = title.uppercase(),
            color = SecondaryText,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = FontLabel,
            letterSpacing = LabelTracking
        )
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
                    fontSize = FontUnit
                )
            }
        }
        if (status != null) {
            Text(
                text = status,
                color = statusColor,
                fontFamily = Inter,
                fontSize = FontUnit
            )
        }
        if (barFraction != null) {
            ProgressBar(fraction = barFraction, color = barColor)
        }
    }
}

/** Tarjeta de cristal con una métrica (grid 2×2 de Señal). */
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
    modifier: Modifier = Modifier
) {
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
