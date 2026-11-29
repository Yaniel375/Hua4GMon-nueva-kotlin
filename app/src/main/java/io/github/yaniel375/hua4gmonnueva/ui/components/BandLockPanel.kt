package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.data.BandFreqMap
import io.github.yaniel375.hua4gmonnueva.data.BandLockPlan
import io.github.yaniel375.hua4gmonnueva.data.RouterConfig
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.Snapshot
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.lockWarnings
import io.github.yaniel375.hua4gmonnueva.data.lockableBands
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.BandRowHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.DividerHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBandName
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.GridLineAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.RowHighlightRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Datos por banda de la captura del usuario (ui/bandlock.py):
 * B1 2100 MHz EARFCN 500 hasta 20 MHz, B3 1800/1300/20,
 * B7 2600/2850/20, B8 900/3500/10, B20 800/6150/10,
 * B28 700/9210/10, B38 2600/37750/20. B28 aparece cuando el
 * router la reporte; las demás bandas usan BandFreqMap.
 */
data class BandInfo(val freq: String, val earfcn: Int, val maxBw: Int)

private val BandInfoTable: Map<Int, BandInfo> = mapOf(
    1 to BandInfo("2100 MHz", 500, 20),
    3 to BandInfo("1800 MHz", 1300, 20),
    7 to BandInfo("2600 MHz", 2850, 20),
    8 to BandInfo("900 MHz", 3500, 10),
    20 to BandInfo("800 MHz", 6150, 10),
    28 to BandInfo("700 MHz", 9210, 10),
    38 to BandInfo("2600 MHz", 37750, 20)
)

data class ConfirmRequest(
    val title: String,
    val message: String,
    val confirmText: String,
    val onConfirm: () -> Unit
)

/**
 * Estado del panel de Band Lock, COMPARTIDO entre la pantalla Red
 * y la pantalla Bandas: es el mismo estado y el mismo panel
 * (ui/bandlock.py). Se crea una sola vez en MainActivity.
 */
class BandLockUiState {
    var bands by mutableStateOf<List<Int>>(emptyList()); private set
    var selected by mutableStateOf<Set<Int>>(emptySet()); private set
    var locked by mutableStateOf<List<Int>?>(null); private set
    var lockStatus by mutableStateOf("Bandas actuales: sin datos"); private set
    var counterText by mutableStateOf("Ninguna banda elegida"); private set
    var status by mutableStateOf("Sin datos"); private set
    var statusColor by mutableStateOf(SecondaryText); private set
    var busy by mutableStateOf(false); private set
    var lastSnapshot by mutableStateOf<Snapshot?>(null)
    var confirmRequest by mutableStateOf<ConfirmRequest?>(null); private set

    fun reset() {
        bands = emptyList()
        selected = emptySet()
        locked = null
        lockStatus = "Bandas actuales: sin datos"
        counterText = "Ninguna banda elegida"
        status = "Sin datos"
        statusColor = SecondaryText
        busy = false
        lastSnapshot = null
        confirmRequest = null
    }

    fun toggle(band: Int) {
        selected = if (band in selected) selected - band else selected + band
        refreshCounter()
    }

    private fun refreshCounter() {
        val chosen = selected.sorted()
        counterText = when {
            chosen.isEmpty() -> "Ninguna banda elegida"
            chosen.size == 1 -> "1 elegida: B${chosen[0]}"
            else -> "${chosen.size} elegidas: " + chosen.joinToString("+") { "B$it" }
        }
    }

    /** Lee la configuración real del router y refresca la lista. */
    fun refreshConfig(
        viewModel: RouterViewModel,
        scope: CoroutineScope,
        onConfig: ((RouterConfig) -> Unit)? = null
    ) {
        if (busy) return
        busy = true
        status = "Leyendo configuración del router…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val config = viewModel.readConfig()
                locked = config.locked
                val supported = viewModel.supportedBands
                val observed = viewModel.signalState.observedBands()
                bands = lockableBands(supported, observed)
                selected = if (!locked.isNullOrEmpty()) locked!!.toSet() else emptySet()
                refreshCounter()
                lockStatus = when {
                    locked == null -> "Bandas actuales: sin datos"
                    locked!!.isEmpty() -> "Bandas actuales: AUTO (todas)"
                    else -> "Bandas actuales: " + locked!!.joinToString("+") { "B$it" }
                }
                status = "Configuración actualizada."
                statusColor = Mint
                onConfig?.invoke(config)
            } catch (e: Exception) {
                status = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    fun requestApply(viewModel: RouterViewModel, scope: CoroutineScope) {
        val chosen = selected.sorted()
        if (chosen.isEmpty()) {
            status = "Elige al menos una banda."
            statusColor = Red
            return
        }
        val warnings = lockWarnings(chosen, lastSnapshot)
        val label = chosen.joinToString("+") { "B$it" }
        var message = "Fijar solo las bandas $label."
        if (warnings.isNotEmpty()) {
            message += "\n\n" + warnings.joinToString("\n") { "• $it" }
        }
        confirmRequest = ConfirmRequest(
            title = "Aplicar Band Lock",
            message = message,
            confirmText = "Aplicar",
            onConfirm = { runPlan(viewModel, scope, { vm -> vm.planBandLock(chosen) }, "Band Lock $label") }
        )
    }

    fun requestAuto(viewModel: RouterViewModel, scope: CoroutineScope) {
        confirmRequest = ConfirmRequest(
            title = "Todas (AUTO)",
            message = "Volver a todas las bandas LTE (modo automático).",
            confirmText = "Aplicar",
            onConfirm = { runPlan(viewModel, scope, { vm -> vm.planAllBands() }, "AUTO") }
        )
    }

    fun requestRestore(viewModel: RouterViewModel, scope: CoroutineScope) {
        if (!viewModel.hasOriginalNetMode) {
            status = "No hay configuración original guardada en esta sesión."
            statusColor = Red
            return
        }
        confirmRequest = ConfirmRequest(
            title = "Restaurar",
            message = "Devolver la configuración de red a como estaba al conectar.",
            confirmText = "Restaurar",
            onConfirm = {
                runPlan(
                    viewModel, scope,
                    { vm -> vm.planRestoreOriginal() ?: throw IllegalStateException("No se pudo planificar el cambio.") },
                    "Restaurar"
                )
            }
        )
    }

    private fun runPlan(
        viewModel: RouterViewModel,
        scope: CoroutineScope,
        planFn: suspend (RouterViewModel) -> BandLockPlan,
        label: String
    ) {
        if (busy) return
        busy = true
        status = "Aplicando $label…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val plan = planFn(viewModel)
                val confirmed = viewModel.applyPlan(plan)
                if (confirmed) {
                    status = "$label aplicado (confirmado)."
                    statusColor = Mint
                } else {
                    status = "$label enviado, sin confirmar por el router."
                    statusColor = Amber
                }
            } catch (e: Exception) {
                status = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
            refreshConfig(viewModel, scope)
        }
    }

    fun dismissConfirm() {
        confirmRequest = null
    }
}

/** Fila de banda estilo Apple: nombre, EARFCN y ancho, con interruptor. */
@Composable
private fun BandRow(
    band: Int,
    selected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val info = BandInfoTable[band]
    val (title, sub) = if (info != null) {
        "B$band · ${info.freq}" to "EARFCN ${info.earfcn} · hasta ${info.maxBw} MHz"
    } else {
        val freq = BandFreqMap[band]
        val t = "B$band" + if (freq != null && freq.all { it.isDigit() }) " · $freq MHz" else ""
        t to "EARFCN —"
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BandRowHeight)
            .clip(RoundedCornerShape(RowHighlightRadius))
            .clickable(enabled = enabled) { onToggle() }
            .padding(horizontal = SpaceXXS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpaceXXS)
        ) {
            Text(
                text = title,
                color = White,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontBandName
            )
            Text(
                text = sub,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontBody
            )
        }
        ToggleSwitch(active = selected, onToggle = onToggle)
    }
}

/**
 * El panel de Band Lock: lista de bandas con interruptores, contador,
 * botones Aplicar / Todas (AUTO) / Restaurar / Actualizar y estado.
 * Lo usan Red y Bandas con el mismo BandLockUiState.
 */
@Composable
fun BandLockPanel(
    state: BandLockUiState,
    viewModel: RouterViewModel,
    onConfig: ((RouterConfig) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        SectionHeader("Bloqueo de bandas")
        CrystalCard {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Text(
                    text = state.lockStatus,
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
                if (state.bands.isEmpty()) {
                    Text(
                        text = "Sin bandas para mostrar",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                } else {
                    state.bands.forEachIndexed { index, band ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = Color.White.copy(alpha = GridLineAlpha),
                                thickness = DividerHeight
                            )
                        }
                        BandRow(
                            band = band,
                            selected = band in state.selected,
                            enabled = !state.busy,
                            onToggle = { state.toggle(band) }
                        )
                    }
                }
                Text(
                    text = state.counterText,
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
                Text(
                    text = "Toca el interruptor de cada banda y pulsa Aplicar.",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    CrystalButton(
                        text = "Aplicar Band Lock",
                        onClick = { state.requestApply(viewModel, scope) },
                        style = ButtonStyle.Primary,
                        enabled = !state.busy,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = "Todas (AUTO)",
                        onClick = { state.requestAuto(viewModel, scope) },
                        enabled = !state.busy,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    CrystalButton(
                        text = "Restaurar",
                        onClick = { state.requestRestore(viewModel, scope) },
                        enabled = !state.busy,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = "Actualizar",
                        onClick = { state.refreshConfig(viewModel, scope, onConfig) },
                        enabled = !state.busy,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        StatusText(text = state.status, color = state.statusColor)
    }
    state.confirmRequest?.let { req ->
        ConfirmDialog(
            title = req.title,
            message = req.message,
            confirmText = req.confirmText,
            onConfirm = {
                val action = req.onConfirm
                state.dismissConfirm()
                action()
            },
            onDismiss = { state.dismissConfirm() }
        )
    }
}
