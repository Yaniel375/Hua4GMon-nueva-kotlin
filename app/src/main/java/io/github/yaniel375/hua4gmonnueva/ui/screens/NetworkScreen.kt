package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.diagnosticsJson
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockPanel
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockUiState
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.InfoDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.StatusText
import io.github.yaniel375.hua4gmonnueva.ui.qualityColor
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Red (ui/network.py): bloqueo de bandas (mismo panel que Bandas),
 * antena, gestión del router (Reconectar, Reiniciar, Copiar
 * diagnóstico enmascarado) y listas blancas.
 */
@Composable
fun NetworkScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    bandLockState: BandLockUiState
) {
    val snap by viewModel.snapshot.collectAsState()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var antennaCode by remember { mutableStateOf<Int?>(null) }
    var antennaStatus by remember { mutableStateOf("Sin datos") }
    var antennaStatusColor by remember { mutableStateOf(SecondaryText) }
    var antennaBusy by remember { mutableStateOf(false) }
    var mgmtStatus by remember { mutableStateOf("") }
    var mgmtStatusColor by remember { mutableStateOf(SecondaryText) }
    var mgmtBusy by remember { mutableStateOf(false) }
    var showReattach by remember { mutableStateOf(false) }
    var showReboot by remember { mutableStateOf(false) }
    var whitelistText by remember { mutableStateOf<String?>(null) }
    var whitelistTitle by remember { mutableStateOf("") }

    // El panel necesita el snapshot para las advertencias de Band Lock.
    LaunchedEffect(snap) { bandLockState.lastSnapshot = snap }

    fun applyAntenna(code: Int) {
        if (antennaBusy) return
        antennaBusy = true
        antennaStatus = "Aplicando antena…"
        antennaStatusColor = SecondaryText
        scope.launch {
            try {
                val applied = viewModel.applyAntenna(code)
                if (applied != null) {
                    antennaCode = applied
                    antennaStatus = if (applied == 0) "Antena interna aplicada." else "Antena externa aplicada."
                    antennaStatusColor = Mint
                } else {
                    antennaStatus = "No se pudo aplicar la antena."
                    antennaStatusColor = Red
                }
            } catch (e: Exception) {
                antennaStatus = "Error: ${humanizeError(e)}"
                antennaStatusColor = Red
            } finally {
                antennaBusy = false
            }
        }
    }

    fun doReattach() {
        if (mgmtBusy) return
        mgmtBusy = true
        mgmtStatus = "Reconectando…"
        mgmtStatusColor = SecondaryText
        scope.launch {
            try {
                val ok = viewModel.reattach()
                mgmtStatus = if (ok) "Reconectado." else "Reconectar enviado, sin confirmar."
                mgmtStatusColor = if (ok) Mint else Amber
            } catch (e: Exception) {
                mgmtStatus = "Error: ${humanizeError(e)}"
                mgmtStatusColor = Red
            } finally {
                mgmtBusy = false
            }
        }
    }

    fun doReboot() {
        if (mgmtBusy) return
        mgmtBusy = true
        mgmtStatus = "Reiniciando el router…"
        mgmtStatusColor = SecondaryText
        scope.launch {
            try {
                viewModel.reboot()
                mgmtStatus = "Reinicio enviado."
                mgmtStatusColor = Mint
            } catch (e: Exception) {
                mgmtStatus = "Error: ${humanizeError(e)}"
                mgmtStatusColor = Red
            } finally {
                mgmtBusy = false
            }
        }
    }

    fun copyDiagnostics() {
        if (mgmtBusy) return
        mgmtBusy = true
        mgmtStatus = "Copiando diagnóstico…"
        mgmtStatusColor = SecondaryText
        scope.launch {
            try {
                val report = viewModel.collectDiagnosticsReport()
                clipboard.setText(AnnotatedString(diagnosticsJson(report)))
                mgmtStatus = "Diagnóstico copiado (identificadores enmascarados)."
                mgmtStatusColor = Mint
            } catch (e: Exception) {
                mgmtStatus = "Error: ${humanizeError(e)}"
                mgmtStatusColor = Red
            } finally {
                mgmtBusy = false
            }
        }
    }

    fun runWhitelist() {
        if (mgmtBusy) return
        mgmtBusy = true
        mgmtStatus = "Comprobando listas blancas…"
        mgmtStatusColor = SecondaryText
        scope.launch {
            try {
                val report = viewModel.checkWhitelist()
                val lines = mutableListOf(report.detail)
                for (entry in report.white) {
                    lines.add("${entry.host}: ${if (entry.ok) "OK" else entry.detail}")
                }
                for (entry in report.neutral) {
                    lines.add("${entry.host}: ${if (entry.ok) "OK" else entry.detail}")
                }
                whitelistTitle = report.title
                whitelistText = lines.joinToString("\n")
                mgmtStatus = report.title
                mgmtStatusColor = qualityColor(report.colorHex)
            } catch (e: Exception) {
                mgmtStatus = "Error: ${humanizeError(e)}"
                mgmtStatusColor = Red
            } finally {
                mgmtBusy = false
            }
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = { ScreenTitle(text = "Red") }
    ) {
        BandLockPanel(
            state = bandLockState,
            viewModel = viewModel,
            onConfig = { config -> antennaCode = config.antenna }
        )
        // Antena.
        SectionHeader("Antena")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Text(
                    text = when (antennaCode) {
                        0 -> "Antena interna"
                        1 -> "Antena externa"
                        else -> "Sin datos de antena"
                    },
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = FontBody
                )
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    CrystalButton(
                        text = "Interna",
                        onClick = { applyAntenna(0) },
                        style = if (antennaCode == 0) ButtonStyle.Primary else ButtonStyle.Secondary,
                        enabled = !antennaBusy,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = "Externa",
                        onClick = { applyAntenna(1) },
                        style = if (antennaCode == 1) ButtonStyle.Primary else ButtonStyle.Secondary,
                        enabled = !antennaBusy,
                        modifier = Modifier.weight(1f)
                    )
                }
                StatusText(text = antennaStatus, color = antennaStatusColor)
            }
        }
        // Gestión del router.
        SectionHeader("Gestión del router")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                CrystalButton(
                    text = "Reconectar",
                    onClick = { showReattach = true },
                    enabled = !mgmtBusy,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Reiniciar",
                    onClick = { showReboot = true },
                    enabled = !mgmtBusy,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Copiar diagnóstico",
                    onClick = { copyDiagnostics() },
                    enabled = !mgmtBusy,
                    modifier = Modifier.fillMaxWidth()
                )
                if (mgmtStatus.isNotEmpty()) {
                    StatusText(text = mgmtStatus, color = mgmtStatusColor)
                }
            }
        }
        // Listas blancas.
        SectionHeader("Listas blancas")
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Text(
                    text = "Comprueba si el router alcanza los servicios de la lista blanca.",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
                CrystalButton(
                    text = "Comprobar listas blancas",
                    onClick = { runWhitelist() },
                    style = ButtonStyle.Lavender,
                    enabled = !mgmtBusy,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
    if (showReattach) {
        ConfirmDialog(
            title = "Reconectar",
            message = "Apagar los datos móviles 3 segundos y volver a conectar. " +
                "Si la app se cierra en esos 3 segundos, los datos se restauran solos al abrirla.",
            confirmText = "Reconectar",
            onConfirm = {
                showReattach = false
                doReattach()
            },
            onDismiss = { showReattach = false }
        )
    }
    if (showReboot) {
        ConfirmDialog(
            title = "Reiniciar",
            message = "Reiniciar el router. La conexión se perderá unos minutos.",
            confirmText = "Reiniciar",
            onConfirm = {
                showReboot = false
                doReboot()
            },
            onDismiss = { showReboot = false }
        )
    }
    whitelistText?.let { text ->
        InfoDialog(
            title = whitelistTitle,
            message = text,
            onDismiss = { whitelistText = null }
        )
    }
}
