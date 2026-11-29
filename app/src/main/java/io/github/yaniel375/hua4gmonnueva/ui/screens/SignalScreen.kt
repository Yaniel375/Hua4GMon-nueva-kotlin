package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.data.GestureViewport
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.advice
import io.github.yaniel375.hua4gmonnueva.data.calculateOverallHealth
import io.github.yaniel375.hua4gmonnueva.data.comparisonParam
import io.github.yaniel375.hua4gmonnueva.data.evaluateSignal
import io.github.yaniel375.hua4gmonnueva.data.mimoStatus
import io.github.yaniel375.hua4gmonnueva.data.uplinkStatus
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.MetricCard
import io.github.yaniel375.hua4gmonnueva.ui.components.Pill
import io.github.yaniel375.hua4gmonnueva.ui.components.PillAccent
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.fmtG
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.fmtVal
import io.github.yaniel375.hua4gmonnueva.ui.qualityColor
import io.github.yaniel375.hua4gmonnueva.ui.ratLabelEs
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBandValue
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHealthPct
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GraphHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.GraphLineWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.GridLineAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.HealthRingSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.HealthRingStroke
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Lavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingHaloAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingTrackAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.TechPillHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.TechPillWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Señal (ui/signal.py): anillo de salud, cuadrícula 2×2
 * (SINR/RSRP/RSRQ/RSSI), banda, CA, celda, gráfico y Desconectar.
 */
@Composable
fun SignalScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onDisconnect: () -> Unit
) {
    val snap by viewModel.snapshot.collectAsState()
    val signalState = viewModel.signalState
    var showDisconnect by remember { mutableStateOf(false) }

    val (healthPct, healthText, healthColorHex) = snap?.let {
        calculateOverallHealth(it.rsrp, it.sinr)
    } ?: Triple(0, "Sin datos", "gray")
    val healthColor = qualityColor(healthColorHex)
    val tips = snap?.let {
        advice(
            it.rsrp, it.sinr, it.rsrq,
            signalState.jitter(),
            mimoStatus(it.cqi0, it.cqi1),
            uplinkStatus(it.puschDbm)
        )
    } ?: emptyList()
    val supportText = tips.firstOrNull() ?: if (snap == null) "Sin datos" else "Sin consejos por ahora"
    val rat = snap?.let { ratLabelEs(it.rat) } ?: "—"
    val caText = when (snap?.ca) {
        true -> "Activa"
        false -> "Inactiva"
        null -> "Sin datos"
    }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScreenTitle(text = "Señal", modifier = Modifier.weight(1f))
                Pill(
                    text = rat,
                    accent = if (snap?.hasNr == true) PillAccent.Lavender else PillAccent.Mint,
                    modifier = Modifier.size(TechPillWidth, TechPillHeight)
                )
            }
        }
    ) {
        // Tarjeta de salud con anillo.
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HealthRing(percent = healthPct, color = healthColor)
                Column(modifier = Modifier.padding(start = SpaceXS)) {
                    Text(
                        text = healthText,
                        color = healthColor,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = FontTitle
                    )
                    Text(
                        text = supportText,
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
        }
        // Cuadrícula 2×2.
        Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
            MetricCard(
                title = "SINR",
                value = fmtNum(snap?.sinr),
                unit = "dB",
                valueColor = snap?.sinr?.let { qualityColor(evaluateSignal("sinr", it).second) } ?: White,
                status = snap?.sinr?.let { evaluateSignal("sinr", it).first },
                statusColor = snap?.sinr?.let { qualityColor(evaluateSignal("sinr", it).second) } ?: SecondaryText,
                barFraction = snap?.sinr?.let { evaluateSignal("sinr", it).third / 100f },
                barColor = snap?.sinr?.let { qualityColor(evaluateSignal("sinr", it).second) } ?: SecondaryText,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "RSRP",
                value = fmtNum(snap?.rsrp),
                unit = "dBm",
                valueColor = snap?.rsrp?.let { qualityColor(evaluateSignal("rsrp", it).second) } ?: White,
                status = snap?.rsrp?.let { evaluateSignal("rsrp", it).first },
                statusColor = snap?.rsrp?.let { qualityColor(evaluateSignal("rsrp", it).second) } ?: SecondaryText,
                barFraction = snap?.rsrp?.let { evaluateSignal("rsrp", it).third / 100f },
                barColor = snap?.rsrp?.let { qualityColor(evaluateSignal("rsrp", it).second) } ?: SecondaryText,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
            MetricCard(
                title = "RSRQ",
                value = fmtNum(snap?.rsrq, 1),
                unit = "dB",
                valueColor = snap?.rsrq?.let { qualityColor(evaluateSignal("rsrq", it).second) } ?: White,
                status = snap?.rsrq?.let { evaluateSignal("rsrq", it).first },
                statusColor = snap?.rsrq?.let { qualityColor(evaluateSignal("rsrq", it).second) } ?: SecondaryText,
                barFraction = snap?.rsrq?.let { evaluateSignal("rsrq", it).third / 100f },
                barColor = snap?.rsrq?.let { qualityColor(evaluateSignal("rsrq", it).second) } ?: SecondaryText,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "RSSI",
                value = fmtNum(snap?.rssi),
                unit = "dBm",
                valueColor = snap?.rssi?.let { qualityColor(evaluateSignal("rssi", it).second) } ?: White,
                status = snap?.rssi?.let { evaluateSignal("rssi", it).first },
                statusColor = snap?.rssi?.let { qualityColor(evaluateSignal("rssi", it).second) } ?: SecondaryText,
                barFraction = snap?.rssi?.let { evaluateSignal("rssi", it).third / 100f },
                barColor = snap?.rssi?.let { qualityColor(evaluateSignal("rssi", it).second) } ?: SecondaryText,
                modifier = Modifier.weight(1f)
            )
        }
        // Banda.
        SectionHeader("Banda")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Text(
                    text = fmtVal(snap?.bandLabel),
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = FontBandValue
                )
                Text(
                    text = snap?.let {
                        if (it.lteCarriers.isNotEmpty()) {
                            it.lteCarriers.joinToString(" + ") { c -> "B${c.band} · EARFCN ${c.earfcn} · ${fmtG(c.bandwidth)} MHz" }
                        } else {
                            "EARFCN ${it.earfcn ?: "—"} · ${it.dlBandwidth.ifEmpty { "—" }}"
                        }
                    } ?: "—",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
        }
        // Agregación de portadoras.
        SectionHeader("Agregación de portadoras")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Text(
                    text = caText,
                    color = if (snap?.ca == true) Mint else SecondaryText,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = FontBody
                )
                Text(
                    text = snap?.bandsCompact?.ifEmpty { "Sin portadoras" } ?: "—",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
        }
        // Celda.
        SectionHeader("Celda")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                KvRow("eNb", fmtVal(snap?.enodeb))
                KvRow("CI", fmtVal(snap?.cellId))
                KvRow("PCI", fmtVal(snap?.pci))
                KvRow("EARFCN", fmtVal(snap?.earfcn))
                KvRow("TAC", fmtVal(snap?.tac))
            }
        }
        // Gráfico de señal.
        SectionHeader("Gráfico de señal")
        SignalGraph(viewModel = viewModel)
        // Desconectar.
        CrystalButton(
            text = "Desconectar",
            onClick = { showDisconnect = true },
            style = ButtonStyle.Danger,
            modifier = Modifier.fillMaxWidth()
        )
    }
    if (showDisconnect) {
        ConfirmDialog(
            title = "Desconectar",
            message = "¿Desconectar del router y volver a la pantalla de conexión?",
            confirmText = "Desconectar",
            onConfirm = {
                showDisconnect = false
                onDisconnect()
            },
            onDismiss = { showDisconnect = false }
        )
    }
}

/** Anillo de salud: pista gris, arco de color y % en el centro. */
@Composable
private fun HealthRing(percent: Int, color: Color) {
    Box(
        modifier = Modifier.size(HealthRingSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = HealthRingStroke.toPx()
            drawArc(
                color = Color.White.copy(alpha = RingTrackAlpha),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (percent > 0) {
                drawArc(
                    color = color.copy(alpha = RingHaloAlpha),
                    startAngle = -90f,
                    sweepAngle = 360f * percent / 100f,
                    useCenter = false,
                    style = Stroke(width = stroke * 1.6f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * percent / 100f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = "$percent%",
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = FontHealthPct
        )
    }
}

/** Gráfico de señal con selector de parámetro y zoom. */
@Composable
private fun SignalGraph(viewModel: RouterViewModel) {
    val snap by viewModel.snapshot.collectAsState()
    val signalState = viewModel.signalState
    var param by remember { mutableStateOf("sinr") }
    var graphTick by remember { mutableStateOf(0) }
    val viewport = remember { GestureViewport() }

    LaunchedEffect(snap, param) {
        val values = signalState.historyOf(param)
        val times = signalState.historyTimesOf(param)
        val compParam = comparisonParam(param)
        val compValues = if (compParam.isNotEmpty()) signalState.historyOf(compParam) else emptyList()
        val compTimes = if (compParam.isNotEmpty()) signalState.historyTimesOf(compParam) else emptyList()
        viewport.update(values, times, param, values.maxOrNull(), compValues, compTimes)
    }

    val params = listOf("sinr", "rsrp", "rsrq", "rssi")
    CrystalCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
            Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                for (p in params) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { param = p }
                    ) {
                        Pill(
                            text = p.uppercase(),
                            accent = if (p == param) PillAccent.Mint else PillAccent.None,
                            solid = p == param,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            // El gráfico: líneas LTE (menta) y NR (lavanda) si hay comparación.
            // graphTick fuerza el redibujado al hacer zoom o restablecer.
            val (ymin, ymax) = viewport.yRange()
            key(graphTick) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(GraphHeight)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        for (f in listOf(0.25f, 0.5f, 0.75f)) {
                            drawLine(
                                color = Color.White.copy(alpha = GridLineAlpha),
                                start = Offset(0f, size.height * f),
                                end = Offset(size.width, size.height * f),
                                strokeWidth = 1f
                            )
                        }
                        fun drawSeries(segments: List<List<Double>>, color: Color) {
                            for (seg in segments) {
                                drawLine(
                                    color = color,
                                    start = Offset(
                                        (seg[0] * size.width).toFloat(),
                                        ((1 - seg[1]) * size.height).toFloat()
                                    ),
                                    end = Offset(
                                        (seg[2] * size.width).toFloat(),
                                        ((1 - seg[3]) * size.height).toFloat()
                                    ),
                                    strokeWidth = GraphLineWidth.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        drawSeries(viewport.segments(false), Mint)
                        if (viewport.hasComparison) {
                            drawSeries(viewport.segments(true), Lavender)
                        }
                    }
                    Text(
                        text = fmtG(ymax),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = SpaceXS),
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    Text(
                        text = fmtG(ymin),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = SpaceXS),
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                CrystalButton(
                    text = "−",
                    onClick = {
                        viewport.zoom("level", 0.5)
                        graphTick++
                    },
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = "+",
                    onClick = {
                        viewport.zoom("level", 2.0)
                        graphTick++
                    },
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = "Restablecer",
                    onClick = {
                        viewport.reset()
                        graphTick++
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
