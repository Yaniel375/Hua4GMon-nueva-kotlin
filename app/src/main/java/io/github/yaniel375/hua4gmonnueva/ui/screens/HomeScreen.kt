package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.data.ConnectionStatus
import io.github.yaniel375.hua4gmonnueva.data.RouterConfig
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.evaluateSignal
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.MetricContent
import io.github.yaniel375.hua4gmonnueva.ui.components.Pill
import io.github.yaniel375.hua4gmonnueva.ui.components.PillAccent
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.connectionStatusText
import io.github.yaniel375.hua4gmonnueva.ui.fmtBytes
import io.github.yaniel375.hua4gmonnueva.ui.fmtG
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.fmtRate
import io.github.yaniel375.hua4gmonnueva.ui.fmtSeconds
import io.github.yaniel375.hua4gmonnueva.ui.fmtVal
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.qualityColor
import io.github.yaniel375.hua4gmonnueva.ui.totalBandwidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontMetricHome
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Lavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Inicio (ui/home.py): tarjeta hero con candado y estado del
 * bloqueo de bandas, métricas, tarjeta Banda (con acceso a Bandas
 * y Celda), conexión y velocidades.
 */
@Composable
fun HomeScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onNavigateToBands: () -> Unit,
    onNavigateToCell: () -> Unit
) {
    val snap by viewModel.snapshot.collectAsState()
    val status by viewModel.status.collectAsState()
    val scope = rememberCoroutineScope()
    var config by remember { mutableStateOf<RouterConfig?>(null) }

    fun loadConfig() {
        scope.launch {
            runCatching { config = viewModel.readConfig() }
        }
    }
    LaunchedEffect(Unit) { loadConfig() }

    val (connText, connColor) = connectionStatusText(status)
    val lockText = when (val locked = config?.locked) {
        null -> "Sin datos del bloqueo"
        emptyList<Int>() -> "Automático (todas las bandas)"
        else -> "Band Lock activo: " + locked.joinToString("+") { "B$it" }
    }
    val (bwText, bwFraction) = snap?.let { totalBandwidth(it) } ?: ("—" to 0f)
    val sinrEval = snap?.let { evaluateSignal("sinr", it.sinr) }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = { ScreenTitle(text = "Inicio") }
    ) {
        // Hero: candado + estado del bloqueo + estado de conexión.
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = AppIcons.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(HeroIconSize),
                        tint = Lavender
                    )
                    Column(modifier = Modifier.padding(start = SpaceXS)) {
                        Text(
                            text = "Bloqueo de bandas",
                            color = White,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = FontBody
                        )
                        Text(
                            text = lockText,
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Pill(
                        text = connText,
                        accent = if (status is ConnectionStatus.Connected) PillAccent.Mint else PillAccent.Amber
                    )
                    if (isDemo) {
                        Pill(text = "Simulado", accent = PillAccent.Amber)
                    }
                }
                CrystalButton(
                    text = "Actualizar",
                    onClick = { loadConfig() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        // Métricas 2×2.
        Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
            CrystalCard(modifier = Modifier.weight(1f)) {
                MetricContent(
                    title = "Señal",
                    value = fmtNum(snap?.sinr),
                    unit = "dB",
                    valueFontSize = FontMetricHome,
                    status = sinrEval?.first,
                    statusColor = sinrEval?.let { qualityColor(it.second) } ?: SecondaryText
                )
            }
            CrystalCard(modifier = Modifier.weight(1f)) {
                MetricContent(
                    title = "RSRP",
                    value = fmtNum(snap?.rsrp),
                    unit = "dBm",
                    valueFontSize = FontMetricHome
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
            CrystalCard(modifier = Modifier.weight(1f)) {
                MetricContent(
                    title = "Banda",
                    value = fmtVal(snap?.bandLabel),
                    valueFontSize = FontMetricHome,
                    status = snap?.let { "EARFCN ${it.earfcn ?: "—"}" }
                )
            }
            CrystalCard(modifier = Modifier.weight(1f)) {
                MetricContent(
                    title = "Celda",
                    value = snap?.enodeb?.let { "eNb $it" } ?: "—",
                    valueFontSize = FontMetricHome,
                    status = snap?.let { "CI ${it.cellId ?: "—"}" }
                )
            }
        }
        // Tarjeta Banda con acceso a Bandas y Celda.
        SectionHeader("Banda")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                MetricContent(
                    title = "Ancho de banda",
                    value = bwText,
                    valueFontSize = FontMetricHome,
                    barFraction = bwFraction,
                    barColor = Mint,
                    status = snap?.let {
                        if (it.lteCarriers.isNotEmpty()) {
                            it.lteCarriers.joinToString(" + ") { c -> "B${c.band} ${fmtG(c.bandwidth)} MHz" }
                        } else {
                            it.bandsCompact.ifEmpty { "Sin portadoras" }
                        }
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    CrystalButton(
                        text = "Bandas",
                        onClick = onNavigateToBands,
                        style = ButtonStyle.Primary,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = "Celda",
                        onClick = onNavigateToCell,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        // Conexión.
        SectionHeader("Conexión")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                KvRow("Operador", fmtVal(snap?.operator))
                KvRow("PLMN", fmtVal(snap?.plmn))
                KvRow("eNb", fmtVal(snap?.enodeb))
                KvRow("CI", fmtVal(snap?.cellId))
                KvRow("TAC", fmtVal(snap?.tac))
                KvRow("Registro", fmtVal(snap?.networkMessage))
            }
        }
        // Velocidades.
        SectionHeader("Velocidad")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                KvRow("Bajada", fmtRate(snap?.dlRate))
                KvRow("Subida", fmtRate(snap?.ulRate))
                KvRow("Total bajada", fmtBytes(snap?.totalDl))
                KvRow("Total subida", fmtBytes(snap?.totalUl))
                KvRow("Tiempo conectado", fmtSeconds(snap?.connectTime))
            }
        }
    }
}
