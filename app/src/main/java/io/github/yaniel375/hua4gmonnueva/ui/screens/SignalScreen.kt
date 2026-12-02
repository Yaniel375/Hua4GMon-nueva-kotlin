package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.CellStats
import io.github.yaniel375.hua4gmonnueva.data.ConnectionStatus
import io.github.yaniel375.hua4gmonnueva.data.LteBandTable
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.earfcnToBand
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.MetricCard
import io.github.yaniel375.hua4gmonnueva.ui.components.Pill
import io.github.yaniel375.hua4gmonnueva.ui.components.PillAccent
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.fmtVal
import io.github.yaniel375.hua4gmonnueva.ui.metricQuality
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.ratLabelEs
import io.github.yaniel375.hua4gmonnueva.ui.theme.ArcMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ColorMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.CountMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Cyan
import io.github.yaniel375.hua4gmonnueva.ui.theme.CyanDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.DividerHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseOutCubic
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontCaption
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChipSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSectionTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.GridLineAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.HealthArcStart
import io.github.yaniel375.hua4gmonnueva.ui.theme.HealthGaugeSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileBackground
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityBad
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityBadDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityExcellent
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityFair
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityFairDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityGood
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityPoor
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityPoorDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingTrackAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceM
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.TertiaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec
import kotlin.math.roundToInt

/**
 * Señal (vista viva v32, `#scr-senal`): cabecera con el operador y el
 * PLMN + píldora de tecnología, aviso DEMO, tarjeta de salud con el
 * instrumento de 140 px, cuadrícula 2×2 compacta (SINR/RSRP/RSRQ/
 * RSSI), Mejores celdas y Velocidades (solo Descarga y Subida).
 *
 * Sin Banda, agregación de portadoras, Celda, gráfico de señal ni
 * Desconectar: la vista viva no los tiene (el MD §10 mencionaba el
 * gráfico y Desconectar y quedó corregido). Desconectar vive en Menú.
 *
 * Los datos son los de la sesión viva del router; nada se inventa
 * (sin dato → «—»). La fórmula de salud, los umbrales, las palabras
 * de calidad y las fórmulas de las barras son los de la vista (capa
 * de presentación de esta pantalla); el núcleo (data/) no se toca.
 */

/** Salud 5–99 de la vista: media de SINR/RSRP/RSRQ normalizados × 1,065. */
private fun healthOfView(sinr: Double?, rsrp: Double?, rsrq: Double?): Int? {
    if (sinr == null || rsrp == null || rsrq == null) return null
    fun norm(value: Double, low: Double, span: Double): Double =
        ((value - low) / span).coerceIn(0.0, 1.0) * 100.0
    val avg = (norm(sinr, -8.0, 30.0) + norm(rsrp, -115.0, 38.0) + norm(rsrq, -17.0, 11.0)) / 3.0
    return (avg * 1.065).roundToInt().coerceIn(5, 99)
}

/** (palabra, color) de salud: ≥90 Excelente, ≥70 Buena, ≥45 Regular, ≥25 Débil, resto Muy débil. */
private fun healthWord(health: Int?): Pair<String, Color> = when {
    health == null -> "Sin datos" to SecondaryText
    health >= 90 -> "Excelente" to QualityExcellent
    health >= 70 -> "Buena" to QualityGood
    health >= 45 -> "Regular" to QualityFair
    health >= 25 -> "Débil" to QualityPoor
    else -> "Muy débil" to QualityBad
}

/** Línea de apoyo de la tarjeta de salud, según la salud y la tecnología viva (4G LTE en el E8372h-153; nunca 5G si el módem no la reporta). */
private fun healthLine(health: Int?, ratLabel: String): String = when {
    health == null -> "Sin datos"
    health >= 90 -> "Conexión $ratLabel con calidad de señal excelente."
    health >= 70 -> "Conexión estable, con buen margen de señal."
    health >= 45 -> "Conexión funcional, con margen de señal moderado."
    health >= 25 -> "Señal limitada, posible inestabilidad."
    else -> "Señal crítica, conexión susceptible a interrupciones."
}

/** «B1 | 2100» de la vista para una celda de Mejores celdas: banda por
 * EARFCN + frecuencia nominal de la tabla. Sin banda derivable (p. ej.
 * celda 5G), la etiqueta tal cual viene del núcleo. */
private fun cellBandLine(cell: CellStats): String {
    val band = earfcnToBand(cell.key.earfcn)
    val freq = band?.let { LteBandTable[it]?.name }
    return if (band != null && freq != null) "B$band | $freq" else fmtVal(cell.bandLabel)
}

/** Fracción 0,04–1 de la barra de una métrica, con la fórmula de la vista. */
private fun metricBarFraction(param: String, value: Double?): Float {
    if (value == null || !value.isFinite()) return 0f
    return when (param) {
        "sinr" -> (value + 10.0) / 40.0
        "rsrp" -> (value + 120.0) / 50.0
        "rsrq" -> (value + 20.0) / 17.0
        "rssi" -> (value + 90.0) / 40.0
        else -> 0.0
    }.toFloat().coerceIn(0.04f, 1f)
}

/** Degradado de la barra de RSRP según su clase de calidad (vista v32). */
private fun rsrpBarGradient(word: String): List<Color> = when (word) {
    "Excelente" -> listOf(EmeraldDark, Emerald)
    "Buena" -> listOf(CyanDark, Cyan)
    "Regular" -> listOf(QualityFairDark, QualityFair)
    "Débil" -> listOf(QualityPoorDark, QualityPoor)
    else -> listOf(QualityBadDark, QualityBad)
}

/** B/s → «42,6» (Mbps, como la vista; sin dato → «—»). */
private fun fmtMbps(bytesPerSec: Int?): String {
    if (bytesPerSec == null || bytesPerSec < 0) return "—"
    return fmtNum(bytesPerSec * 8.0 / 1_000_000.0, 1)
}

@Composable
fun SignalScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean
) {
    val snap by viewModel.snapshot.collectAsState()
    // G-R01 (auditoría integral): Señal no observaba el estado de
    // conexión y mostraba datos obsoletos sin avisar mientras el
    // router estaba caído (solo Información y Conexión lo hacían).
    val status by viewModel.status.collectAsState()
    val signalState = viewModel.signalState
    val topCells = signalState.topCells(3)

    val health = healthOfView(snap?.sinr, snap?.rsrp, snap?.rsrq)
    val (healthWordText, healthWordColor) = healthWord(health)
    val ratLabel = snap?.let { ratLabelEs(it.rat) } ?: "—"
    val healthSupport = healthLine(health, ratLabel)

    val sinrQ = metricQuality("sinr", snap?.sinr)
    val rsrpQ = metricQuality("rsrp", snap?.rsrp)
    val rsrqQ = metricQuality("rsrq", snap?.rsrq)
    val rssiQ = metricQuality("rssi", snap?.rssi)

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    ScreenTitle(text = fmtVal(snap?.operator))
                    Text(
                        text = "PLMN ${fmtVal(snap?.plmn)}",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = FontHeaderSubtitle
                    )
                }
                Pill(
                    text = ratLabel,
                    accent = PillAccent.Mint,
                    solid = true,
                    height = 40.dp,
                    fontSize = FontBody
                )
            }
        }
    ) {
        // G-R01 (auditoría integral): si la sesión murió o está
        // reconectando DESPUÉS del primer dato, el snapshot
        // conserva el último valor y las tarjetas seguirían
        // mostrando datos obsoletos sin avisar. Mismo patrón
        // visual que Información (tarjeta compacta, rojo +
        // explicación) y sin inventar textos nuevos: el título de
        // Fatal y su explicación son los de Información, y
        // «Reconectando…» ya existe en Dial-Up. Solo cuando hay
        // snapshot que avisar (sin dato aún, la pantalla ya
        // muestra sus estados de carga).
        val staleStatus = status
        if (snap != null && (staleStatus is ConnectionStatus.Reconnecting ||
                staleStatus is ConnectionStatus.Fatal)) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = if (staleStatus is ConnectionStatus.Fatal) {
                            "Error: ${humanizeError(staleStatus.error)}"
                        } else {
                            "Reconectando…"
                        },
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (staleStatus is ConnectionStatus.Fatal) {
                            "La sesión se cerró: los datos de abajo pueden estar desactualizados. Vuelve a conectar para actualizarlos."
                        } else {
                            "Los datos de abajo pueden estar desactualizados."
                        },
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
        }
        // Tarjeta de salud con el instrumento.
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(0)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HealthGauge(percent = health, word = healthWordText, color = healthWordColor)
                Column(modifier = Modifier.padding(start = SpaceM)) {
                    FieldLabel(text = "Salud de señal")
                    Text(
                        text = healthSupport,
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
        // Cuadrícula 2×2.
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpaceCardGap),
            modifier = Modifier.fillMaxWidth().staggeredEnter(1)
        ) {
            MetricCard(
                title = "SINR",
                value = fmtNum(snap?.sinr),
                unit = "dB",
                valueColor = sinrQ.second,
                status = sinrQ.first,
                statusColor = sinrQ.second,
                barFraction = metricBarFraction("sinr", snap?.sinr),
                compact = true,
                icon = AppIcons.Signal,
                numericValue = snap?.sinr?.toFloat(),
                numericFormat = { v -> fmtNum(v.toDouble()) },
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "RSRP",
                value = fmtNum(snap?.rsrp),
                unit = "dBm",
                valueColor = rsrpQ.second,
                status = rsrpQ.first,
                statusColor = rsrpQ.second,
                barFraction = metricBarFraction("rsrp", snap?.rsrp),
                compact = true,
                icon = AppIcons.Target,
                barGradient = rsrpBarGradient(rsrpQ.first),
                numericValue = snap?.rsrp?.toFloat(),
                numericFormat = { v -> fmtNum(v.toDouble()) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpaceCardGap),
            modifier = Modifier.fillMaxWidth().staggeredEnter(2)
        ) {
            MetricCard(
                title = "RSRQ",
                value = fmtNum(snap?.rsrq, 1),
                unit = "dB",
                valueColor = rsrqQ.second,
                status = rsrqQ.first,
                statusColor = rsrqQ.second,
                barFraction = metricBarFraction("rsrq", snap?.rsrq),
                compact = true,
                icon = AppIcons.Waves,
                iconTint = Cyan,
                numericValue = snap?.rsrq?.toFloat(),
                numericFormat = { v -> fmtNum(v.toDouble(), 1) },
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "RSSI",
                value = fmtNum(snap?.rssi),
                unit = "dBm",
                valueColor = rssiQ.second,
                status = rssiQ.first,
                statusColor = rssiQ.second,
                barFraction = metricBarFraction("rssi", snap?.rssi),
                compact = true,
                icon = AppIcons.CellTower,
                numericValue = snap?.rssi?.toFloat(),
                numericFormat = { v -> fmtNum(v.toDouble()) },
                modifier = Modifier.weight(1f)
            )
        }
        // Mejores celdas (desde Información).
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(3)) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
                CardHeader(icon = ViewIcons.BarWifi, title = "Mejores celdas")
                if (topCells.isEmpty()) {
                    Text(
                        text = "Sin datos todavía",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                } else {
                    Column {
                        topCells.forEachIndexed { index, cell ->
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(DividerHeight)
                                        .background(Color.White.copy(alpha = GridLineAlpha))
                                )
                            }
                            // Vista viva: una sola línea en
                            // mono 12,5 sp — «B1 | 2100 · eNb 4821 : 105 · −98 dBm»,
                            // banda en negrita (esmeralda solo la primera fila),
                            // eNb atenuado al 65 % y nivel VIVO a la derecha en su
                            // color de calidad, con el mejor de la sesión como
                            // dato secundario («· mejor −78») solo si lo supera.
                            // Sin PCI ni EARFCN en la tarjeta.
                            val cellRsrpQ = metricQuality("rsrp", cell.lastRsrp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = if (index == 0) 2.dp else 7.dp,
                                        bottom = if (index == topCells.lastIndex) 0.dp else 7.dp
                                    )
                            ) {
                                Text(
                                    text = cellBandLine(cell),
                                    color = if (index == 0) Emerald else White,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = FontCaption,
                                    maxLines = 1
                                )
                                Text(
                                    text = "·",
                                    color = TertiaryText,
                                    fontFamily = JetBrainsMono,
                                    fontSize = FontCaption,
                                    maxLines = 1
                                )
                                Text(
                                    text = "eNb ${fmtVal(cell.enodeb)} : ${fmtVal(cell.sector)}",
                                    color = SecondaryText,
                                    fontFamily = JetBrainsMono,
                                    fontSize = FontCaption,
                                    maxLines = 1
                                )
                                Text(
                                    text = "·",
                                    color = TertiaryText,
                                    fontFamily = JetBrainsMono,
                                    fontSize = FontCaption,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "${fmtNum(cell.lastRsrp)} dBm",
                                    color = cellRsrpQ.second,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = FontCaption,
                                    maxLines = 1
                                )
                                val peak = cell.bestRsrp
                                val live = cell.lastRsrp
                                if (peak != null && live != null && peak - live >= 1.0) {
                                    Text(
                                        text = "· mejor ${fmtNum(peak)}",
                                        // A-V03 (auditoría integral):
                                        // `TertiaryText` (4,43:1, bajo
                                        // AA) → `SecondaryText` (8,63:1,
                                        // el de los datos vecinos): el
                                        // «· mejor» es un dato, no
                                        // decoración. Los separadores
                                        // «·» siguen en `TertiaryText`.
                                        color = SecondaryText,
                                        fontFamily = JetBrainsMono,
                                        fontSize = FontCaption,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        // Velocidades (desde Información; solo Descarga y Subida).
        // Compacta (tanda 2, vista §10): relleno 12×14 px, cifras a
        // 17 px, sin las dos cajas interiores: cada velocidad va junto
        // a un icono circular (flecha abajo en esmeralda para la
        // descarga, flecha arriba en rojo para la subida), separadas
        // por una línea fina vertical.
        CrystalCard(
            modifier = Modifier.fillMaxWidth().staggeredEnter(4),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column {
                CardHeader(icon = AppIcons.Speed, title = "Velocidades")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpeedSide(
                        label = "Descarga",
                        bytesPerSec = snap?.dlRate,
                        icon = ViewIcons.Download,
                        tint = Emerald,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(White.copy(alpha = 0.08f))
                    )
                    SpeedSide(
                        label = "Subida",
                        bytesPerSec = snap?.ulRate,
                        icon = ViewIcons.Upload,
                        tint = Red,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Cabecera interior de tarjeta (vista v32): baldosa de icono de
 * 36 dp + título de 15 sp en negrita.
 */
@Composable
private fun CardHeader(
    icon: ImageVector,
    title: String
) {
    // Vista viva (build c3e6d443): toda la cabecera (baldosa + título)
    // queda centrada como grupo.
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(IconTileSize)
                .clip(RoundedCornerShape(12.dp))
                .background(IconTileBackground, RoundedCornerShape(12.dp))
                .border(BorderWidth, GlassBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(IconTileIconSize),
                tint = Emerald
            )
        }
        Text(
            text = title,
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = FontSectionTitle,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

/** Un lado de Velocidades (tanda 2, vista §10): icono circular de
 * 34 px con la flecha (18 px) + etiqueta en mayúsculas + valor en
 * Mbps a 17 px (unidad a 11 px). El grupo va centrado en su mitad. */
@Composable
private fun SpeedSide(
    label: String,
    bytesPerSec: Int?,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.10f), CircleShape)
                .border(BorderWidth, tint.copy(alpha = 0.30f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = tint
            )
        }
        Column(modifier = Modifier.padding(start = 10.dp)) {
            Text(
                text = label.uppercase(),
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = FontLabel,
                letterSpacing = LabelTracking
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = fmtMbps(bytesPerSec),
                    color = White,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(top = 1.dp)
                )
                if (bytesPerSec != null && bytesPerSec >= 0) {
                    Text(
                        text = " Mbps",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontChipSmall,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * Instrumento de salud de Señal (vista v32, SVG 140×140): escala
 * graduada, aro metálico, arco segmentado esmeralda→cian y, en el
 * centro, el porcentaje y la palabra de calidad.
 *
 * Animaciones (Etapa 3, vista viva): el arco NO barre desde 0 al
 * entrar en Señal (el HTML ya trae el valor final); solo anima en
 * .9s con la curva del token cuando el valor cambia. El número
 * central se cuenta en 650 ms con easeOutCubic (tweenNum de la
 * vista) desde el valor mostrado hasta el nuevo; al cargar aparece
 * directo. La palabra de calidad cambia de color en .5s.
 */
@Composable
private fun HealthGauge(percent: Int?, word: String, color: Color) {
    val reduced = LocalReducedMotion.current
    val arcFraction by animateFloatAsState(
        targetValue = (percent ?: 0) / 100f,
        animationSpec = motionSpec(ArcMs, EaseToken, reduced),
        label = "arc"
    )
    val countedPercent by animateFloatAsState(
        targetValue = (percent ?: 0).toFloat(),
        animationSpec = motionSpec(CountMs, EaseOutCubic, reduced),
        label = "countedPercent"
    )
    val animatedWordColor by animateColorAsState(
        targetValue = color,
        animationSpec = motionSpec(ColorMs, CssEase, reduced),
        label = "wordColor"
    )
    // 2026-12-01 (M-03): el guion del arco segmentado solo depende
    // de la densidad: se crea una vez, no en cada frame de la
    // animación del arco (900 ms, ~54 frames por tick).
    val density = LocalDensity.current
    val arcDashEffect = remember(density) {
        with(density) {
            PathEffect.dashPathEffect(
                floatArrayOf(10.6f.dp.toPx(), 1.84f.dp.toPx()), 0f
            )
        }
    }
    Box(
        modifier = Modifier
            .size(HealthGaugeSize)
            .drawWithCache {
                // Parte ESTÁTICA del instrumento (M-03): escala
                // graduada, aro metálico, filete interior y pista no
                // cambian nunca entre ticks. El bloque de caché solo
                // se re-ejecuta si cambia el tamaño; el onDrawBehind
                // no lee ningún estado animado, así que la animación
                // del arco (Canvas de abajo) no lo invalida: cada
                // frame solo redibuja el arco, no los guiones.
                val d = size.minDimension
                val cx = size.width / 2f
                val cy = size.height / 2f
                val center = Offset(cx, cy)
                // Escala graduada (vista v32, HTML :1311-1312): dos
                // círculos discontinuos en r=65 — menores (trazo 5,
                // guion 1,3/5,51) y mayores (trazo 9, guion 2,2/31,83).
                // Los valores del guion van en dp: a 140 dp de
                // instrumento, 1 dp equivale a 1 unidad SVG, así que
                // la escala coincide con la vista.
                val tickR = d * 65f / 140f
                val minorTicks = PathEffect.dashPathEffect(
                    floatArrayOf(1.3f.dp.toPx(), 5.51f.dp.toPx()), 0f
                )
                val majorTicks = PathEffect.dashPathEffect(
                    floatArrayOf(2.2f.dp.toPx(), 31.83f.dp.toPx()), 0f
                )
                // Aro metálico (r=57,5) + filete interior (r=54,4).
                // metalGrad de la vista: degradado LINEAL en diagonal
                // (0,0)→(1,1) con 5 paradas, no de barrido.
                val metal = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to Color(0xFF7D8798),
                        0.28f to Color(0xFFDDE5EF),
                        0.52f to Color(0xFF4A5462),
                        0.76f to Color(0xFFA7B2C2),
                        1f to Color(0xFF39424E)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
                // Pista (r=47,5).
                val arcR = d * 47.5f / 140f
                onDrawBehind {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.20f),
                        radius = tickR,
                        center = center,
                        style = Stroke(
                            width = 5.dp.toPx(),
                            pathEffect = minorTicks
                        )
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = tickR,
                        center = center,
                        style = Stroke(
                            width = 9.dp.toPx(),
                            pathEffect = majorTicks
                        )
                    )
                    drawCircle(
                        brush = metal,
                        radius = d * 57.5f / 140f,
                        center = center,
                        style = Stroke(width = 5.dp.toPx())
                    )
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.55f),
                        radius = d * 54.4f / 140f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = RingTrackAlpha),
                        radius = arcR,
                        center = center,
                        style = Stroke(width = 9.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Solo el arco animado: lo único que depende de arcFraction.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = size.minDimension
            val cx = size.width / 2f
            val cy = size.height / 2f
            val arcR = d * 47.5f / 140f
            if (percent != null && percent > 0) {
                val sweep = 360f * arcFraction
                val arcBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to HealthArcStart,
                        0.55f to Emerald,
                        1f to Cyan
                    ),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, 0f)
                )
                val arcStyle = Stroke(
                    width = 9.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = arcDashEffect
                )
                // Halo suave detrás del arco.
                drawArc(
                    color = Emerald.copy(alpha = 0.35f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                    size = Size(arcR * 2, arcR * 2),
                    topLeft = Offset(cx - arcR, cy - arcR)
                )
                drawArc(
                    brush = arcBrush,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = arcStyle,
                    size = Size(arcR * 2, arcR * 2),
                    topLeft = Offset(cx - arcR, cy - arcR)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (percent == null) "—" else countedPercent.roundToInt().toString(),
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 31.sp
                )
                if (percent != null) {
                    Text(
                        text = "%",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = word.uppercase(),
                color = animatedWordColor,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontChipSmall,
                letterSpacing = 1.sp
            )
        }
    }
}
