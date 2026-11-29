package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.data.DeviceInfo
import io.github.yaniel375.hua4gmonnueva.data.MimoLabels
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.UplinkLabels
import io.github.yaniel375.hua4gmonnueva.data.mimoStatus
import io.github.yaniel375.hua4gmonnueva.data.uplinkStatus
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.fmtBytes
import io.github.yaniel375.hua4gmonnueva.ui.fmtG
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.fmtRate
import io.github.yaniel375.hua4gmonnueva.ui.fmtSeconds
import io.github.yaniel375.hua4gmonnueva.ui.fmtVal
import io.github.yaniel375.hua4gmonnueva.ui.ratLabelEs
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Información (ui/info.py): estación, 5G NR, mejores celdas de la
 * sesión, SIM y dispositivo, velocidades, modulación/MIMO/RRC.
 * Sin datos → «—». «MHz», nunca «МГц».
 */
@Composable
fun InfoScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean
) {
    val snap by viewModel.snapshot.collectAsState()
    val infoMap by viewModel.deviceInfo.collectAsState()
    val signalState = viewModel.signalState
    val device = infoMap?.let { DeviceInfo.fromMap(it) }
    val topCells = signalState.topCells()
    val mimo = snap?.let { mimoStatus(it.cqi0, it.cqi1) }
    val uplink = snap?.let { uplinkStatus(it.puschDbm) }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = { ScreenTitle(text = "Información") }
    ) {
        // Estación.
        SectionHeader("Estación")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                KvRow("eNb", fmtVal(snap?.enodeb))
                KvRow("CI", fmtVal(snap?.cellId))
                KvRow("Sector", fmtVal(snap?.sector))
                KvRow("TAC", fmtVal(snap?.tac))
                KvRow("PCI", fmtVal(snap?.pci))
                KvRow("EARFCN", fmtVal(snap?.earfcn))
                KvRow("Frecuencia", snap?.freqMhz?.let { "${fmtG(it)} MHz" } ?: "—")
                KvRow("PLMN", fmtVal(snap?.plmn))
                KvRow("Operador", fmtVal(snap?.operator))
                KvRow("Tecnología", snap?.let { ratLabelEs(it.rat) } ?: "—")
                KvRow("Registro", fmtVal(snap?.networkMessage))
            }
        }
        // 5G NR.
        SectionHeader("5G NR")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                if (snap?.hasNr == true) {
                    KvRow("Banda NR", fmtVal(snap?.nrBandLabel))
                    KvRow("Ancho NR", fmtVal(snap?.nrBandwidth))
                    KvRow("RSRP NR", fmtNum(snap?.nrRsrp))
                    KvRow("SINR NR", fmtNum(snap?.nrSinr))
                    KvRow("RSRQ NR", fmtNum(snap?.nrRsrq, 1))
                    KvRow("NR-ARFCN", fmtVal(snap?.nrArfcn))
                    KvRow("PCI NR", fmtVal(snap?.nrPci))
                    KvRow("NCI", fmtVal(snap?.nci))
                } else {
                    Text(
                        text = "Sin datos de 5G",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
        }
        // Mejores celdas.
        SectionHeader("Mejores celdas")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                if (topCells.isEmpty()) {
                    Text(
                        text = "Sin datos todavía",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                } else {
                    for (cell in topCells) {
                        val key = cell.key
                        val label = buildString {
                            append(cell.operatorLabel)
                            append(" · ")
                            append(if (key.nr) "NR" else cell.bandLabel.ifEmpty { "—" })
                            append(" · PCI ${key.pci ?: "—"}")
                            if (key.identity != null) append(" · CI ${key.identity}")
                        }
                        Text(
                            text = label,
                            color = White,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = FontBody
                        )
                        Text(
                            text = "SINR ${fmtNum(cell.bestSinr)} dB · RSRP ${fmtNum(cell.bestRsrp)} dBm · " +
                                "${cell.samples} muestras" +
                                if (cell.isCurrent(snap)) " · actual" else "",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                }
            }
        }
        // SIM y dispositivo.
        SectionHeader("SIM y dispositivo")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                KvRow("Modelo", fmtVal(device?.deviceName))
                KvRow("N.º de serie", fmtVal(device?.serialNumber))
                KvRow("IMEI", fmtVal(device?.imei))
                KvRow("IMSI (SIM)", fmtVal(device?.imsi))
                KvRow("ICCID (SIM)", fmtVal(device?.iccid))
                KvRow("N.º de teléfono", fmtVal(device?.msisdn))
                KvRow("Firmware", fmtVal(device?.softwareVersion))
                KvRow("Hardware", fmtVal(device?.hardwareVersion))
            }
        }
        // Velocidades.
        SectionHeader("Velocidades")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                KvRow("Bajada", fmtRate(snap?.dlRate))
                KvRow("Subida", fmtRate(snap?.ulRate))
                KvRow("Total bajada", fmtBytes(snap?.totalDl))
                KvRow("Total subida", fmtBytes(snap?.totalUl))
                KvRow("Mes bajada", fmtBytes(snap?.monthDl))
                KvRow("Mes subida", fmtBytes(snap?.monthUl))
                KvRow("Tiempo conectado", fmtSeconds(snap?.connectTime))
            }
        }
        // Modulación y MIMO.
        SectionHeader("Modulación y MIMO")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                KvRow("MCS bajada", fmtVal(snap?.dlMcs))
                KvRow("MCS subida", fmtVal(snap?.ulMcs))
                KvRow("CQI0", fmtVal(snap?.cqi0))
                KvRow("CQI1", fmtVal(snap?.cqi1))
                KvRow("Modo transmisión", fmtVal(snap?.transmode))
                KvRow(
                    "MIMO",
                    mimo?.let { MimoLabels[it] ?: it } ?: "—"
                )
                KvRow("RRC", fmtVal(snap?.rrc))
                KvRow("Potencia TX", fmtVal(snap?.txpower))
                KvRow(
                    "Subida",
                    uplink?.let { UplinkLabels[it] ?: it } ?: "—"
                )
                KvRow("Temperatura", fmtVal(snap?.temperature))
            }
        }
    }
}
