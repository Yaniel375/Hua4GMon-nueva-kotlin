package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarHeightSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardPaddingCompact
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.ColorMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.CountMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Cyan
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseOutCubic
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDeep
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChipSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontUnit
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontValue
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingTrackAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/**
 * Barra de progreso fina (2×2 de Señal, ancho de banda de Inicio).
 * El ancho anima en .8s con la curva del token (vista viva).
 */
@Composable
fun ProgressBar(
    fraction: Float,
    color: Color,
    height: Dp = BarHeightSmall,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = motionSpec(BarMs, EaseToken, reduced),
        label = "barFraction"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(PillShape)
            .background(Color.White.copy(alpha = RingTrackAlpha))
    ) {
        Box(
            Modifier
                .fillMaxWidth(animatedFraction)
                .fillMaxHeight()
                .clip(PillShape)
                .background(color)
        )
    }
}

/** Degradado de las barras de métricas de Señal (vista v32). */
val MetricBarGradient: List<Color> =
    listOf(EmeraldDeep, Emerald, Cyan)

/** Color de un degradado lineal en la posición 0..1. */
private fun sampleGradient(stops: List<Color>, fraction: Float): Color {
    if (stops.isEmpty()) return Color.Transparent
    if (stops.size == 1) return stops.first()
    val f = fraction.coerceIn(0f, 1f) * (stops.size - 1)
    val i = minOf(f.toInt(), stops.size - 2)
    return lerp(stops[i], stops[i + 1], f - i)
}

/**
 * Barra segmentada con degradado (vista v32, `.bar.seg`): 10 tramos
 * de 5 dp con 3 dp de separación y relleno continuo — el último
 * tramo se llena solo en parte, así la fracción se ve exacta
 * (72/82/76/92 % en la demo) en vez de redondear a tramos enteros.
 * Los tramos llenos muestrean el degradado, los vacíos quedan en el
 * color de pista. La fracción anima en .8s con la curva del token
 * (vista viva). La vista usa una máscara de segmentos fijos de
 * 22 px; aquí los tramos son iguales con relleno parcial.
 */
@Composable
private fun SegmentedGradientBar(
    fraction: Float,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = motionSpec(BarMs, EaseToken, reduced),
        label = "barFraction"
    )
    // Relleno continuo (vista v32, `.bar.seg`): la fracción llena los
    // tramos de izquierda a derecha y el último tramo queda con
    // relleno parcial, así los valores demo salen 72/82/76/92 % en
    // vez de 70/80/80/90 %. Aproximación documentada: la vista usa
    // una máscara de segmentos fijos de 22 px; aquí los 10 tramos
    // son iguales (ancho de tarjeta dinámico) con relleno parcial.
    val segments = 10
    val filledFloat = animatedFraction * segments
    val fullSegments = filledFloat.toInt()
    val partial = filledFloat - fullSegments
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        repeat(segments) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(PillShape)
                    .background(Color.White.copy(alpha = RingTrackAlpha))
            ) {
                if (index < fullSegments) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .background(sampleGradient(gradient, (index + 0.5f) / segments))
                    )
                } else if (index == fullSegments && partial > 0f) {
                    Box(
                        Modifier
                            .fillMaxWidth(partial)
                            .fillMaxHeight()
                            .background(sampleGradient(gradient, (index + partial / 2f) / segments))
                    )
                }
            }
        }
    }
}

/**
 * Contenido de una tarjeta de métrica: etiqueta en mayúsculas con
 * espaciado de letra, valor grande, unidad, estado y barra.
 * Es la ÚNICA tarjeta de métrica de la app (Señal e Inicio).
 *
 * Animaciones de la vista viva (Etapa 3): el color del valor y de
 * la palabra de calidad cambia en .5s; con `numericValue` el valor
 * se cuenta en 650 ms con easeOutCubic al cambiar (tweenNum de la
 * vista: al cargar aparece directo, porque animateFloatAsState
 * arranca en el valor objetivo en la primera composición).
 *
 * La variante compacta (`compact = true`, con `icon`) es la de las
 * tarjetas de intensidad de Señal de la vista viva v32: etiqueta
 * 11 sp, valor 21 sp en JetBrains Mono, unidad y calidad 11,5 sp,
 * barra segmentada de 5 dp, baldosa de icono 22 dp con glifo de
 * 13 dp. Relleno 12 dp y radio 24 dp, como el código del artefacto
 * (el MD §3 decía 9×10 y radio 20; manda la vista viva).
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
    iconTint: Color = Emerald,
    barGradient: List<Color>? = null,
    /** Valor numérico para el conteo animado (null → sin conteo). */
    numericValue: Float? = null,
    /** Formato del valor contado (p. ej. `{ fmtNum(it.toDouble()) }`). */
    numericFormat: ((Float) -> String)? = null,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val animatedValueColor by animateColorAsState(
        targetValue = valueColor,
        animationSpec = motionSpec(ColorMs, CssEase, reduced),
        label = "valueColor"
    )
    val animatedStatusColor by animateColorAsState(
        targetValue = statusColor,
        animationSpec = motionSpec(ColorMs, CssEase, reduced),
        label = "statusColor"
    )
    val animatedNumber by animateFloatAsState(
        targetValue = numericValue ?: 0f,
        animationSpec = motionSpec(CountMs, EaseOutCubic, reduced),
        label = "countedValue"
    )
    val shownValue = if (numericValue != null && numericFormat != null) {
        numericFormat(animatedNumber)
    } else {
        value
    }
    val labelSize = if (compact) FontChipSmall else FontLabel
    val smallSize = if (compact) 11.5.sp else FontUnit
    Column(
        modifier = modifier,
        // Compacta (Señal): sin spacedBy; los huecos los fijan los
        // márgenes del CSS de la vista, que colapsan entre bloques:
        // 4 px etiqueta→valor, 6 px valor→calidad (max(6, 5)) y
        // 0 px calidad→barra. No compacta: 4 dp uniforme como antes.
        verticalArrangement = if (compact) Arrangement.Top
        else Arrangement.spacedBy(SpaceXXS)
    ) {
        if (icon != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconTint.copy(alpha = 0.08f))
                        .border(BorderWidth, iconTint.copy(alpha = 0.24f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = iconTint
                    )
                }
                Spacer(Modifier.width(6.dp))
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            // Compacta: .m-value{margin: 4px 0 6px} de la vista (Señal).
            modifier = if (compact) Modifier.padding(top = 4.dp, bottom = 6.dp)
            else Modifier
        ) {
            Text(
                text = shownValue,
                color = animatedValueColor,
                fontFamily = if (compact) JetBrainsMono else Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = valueFontSize
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = unit,
                    modifier = Modifier.padding(start = SpaceXXS),
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = if (compact) FontChipSmall else smallSize
                )
            }
        }
        if (status != null) {
            Text(
                text = status,
                color = animatedStatusColor,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = smallSize
                // Sin padding superior: el margin-top 5 px de .m-qual
                // colapsa en CSS con el margin-bottom 6 px de .m-value
                // y el hueco visible es 6 px, que ya da el padding
                // inferior del valor.
            )
        }
        if (barFraction != null) {
            if (compact) {
                SegmentedGradientBar(
                    fraction = barFraction,
                    gradient = barGradient ?: MetricBarGradient
                )
            } else {
                ProgressBar(fraction = barFraction, color = barColor)
            }
        }
    }
}

/**
 * Tarjeta de cristal con una métrica (grid 2×2 de Señal).
 *
 * La variante compacta (`compact = true`) aplica los valores de la
 * vista viva v32 para las tarjetas de intensidad de Señal: relleno
 * 12 dp, radio 24 dp, baldosa de icono 22 dp, valor 21 sp en mono,
 * barra segmentada de 5 dp y cuadrícula a 12 dp.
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
    iconTint: Color = Emerald,
    barGradient: List<Color>? = null,
    numericValue: Float? = null,
    numericFormat: ((Float) -> String)? = null,
    modifier: Modifier = Modifier
) {
    if (compact) {
        CrystalCard(
            modifier = modifier,
            radius = CardRadius,
            contentPadding = PaddingValues(CardPaddingCompact)
        ) {
            MetricContent(
                title = title,
                value = value,
                unit = unit,
                valueFontSize = 21.sp,
                valueColor = valueColor,
                status = status,
                statusColor = statusColor,
                barFraction = barFraction,
                barColor = barColor,
                compact = true,
                icon = icon,
                iconTint = iconTint,
                barGradient = barGradient,
                numericValue = numericValue,
                numericFormat = numericFormat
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
                barColor = barColor,
                numericValue = numericValue,
                numericFormat = numericFormat
            )
        }
    }
}
