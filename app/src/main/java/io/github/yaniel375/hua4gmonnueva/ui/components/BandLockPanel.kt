package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.BandFreqMap
import io.github.yaniel375.hua4gmonnueva.data.BandLockPlan
import io.github.yaniel375.hua4gmonnueva.data.RouterConfig
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.Snapshot
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.lockWarnings
import io.github.yaniel375.hua4gmonnueva.data.lockableBands
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.BandRowHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.BandRowHeightCompact
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardPaddingCompact
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.DividerHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBandName
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBandNameCompact
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSectionTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GridLineAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.InfoTileRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.RowHighlightRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec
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

/**
 * «B‹n› | ‹frecuencia nominal›» como la vista (hero de Inicio, H-I1):
 * la misma forma que las filas de banda («B1 | 2100», sin « MHz»).
 */
fun bandShortLabel(band: Int): String? =
    BandInfoTable[band]?.let { "B$band | ${it.freq.removeSuffix(" MHz")}" }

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
 * Línea «Etiqueta: valor» de la vista viva: la etiqueta hereda el
 * gris del `Text` que la muestra y el valor va en blanco negrita
 * (`setCurrentBands`/`updateLockState`, HTML :2342-2358). El valor
 * inicial «sin datos» es transitorio (hasta completar la lectura
 * real) y se mantiene tal cual, sin destacar.
 */
private fun lockLine(label: String, value: String, emphasizeValue: Boolean = true): AnnotatedString =
    buildAnnotatedString {
        append(label)
        if (emphasizeValue) {
            withStyle(SpanStyle(color = White, fontWeight = FontWeight.Bold)) {
                append(value)
            }
        } else {
            append(value)
        }
    }

/**
 * Estado del panel de Band Lock, COMPARTIDO entre la pantalla Red
 * y la pantalla Bandas: es el mismo estado y el mismo panel
 * (ui/bandlock.py). Se crea una sola vez en MainActivity.
 */
class BandLockUiState {
    var bands by mutableStateOf<List<Int>>(emptyList()); private set
    var selected by mutableStateOf<Set<Int>>(emptySet()); private set
    var locked by mutableStateOf<List<Int>?>(null); private set
    var lockStatus by mutableStateOf(lockLine("Bandas actuales: ", "sin datos", emphasizeValue = false)); private set
    /** Línea «Estado:» de la vista viva: qué se fijaría al aplicar. */
    var counterText by mutableStateOf(lockLine("Estado: ", "automático (todas)")); private set
    var status by mutableStateOf("Sin datos"); private set
    var statusColor by mutableStateOf(SecondaryText); private set
    var busy by mutableStateOf(false); private set
    var lastSnapshot by mutableStateOf<Snapshot?>(null)
    var confirmRequest by mutableStateOf<ConfirmRequest?>(null); private set
    /**
     * Aviso (toast) de un solo disparo por operación terminada; el panel
     * lo muestra y lo consume. La vista viva avisa con toast cada
     * operación de Red («Band Lock aplicado: B1 + B3», «Bandas en
     * automático», «Configuración de red restaurada», «Configuración
     * actualizada.», «Elige al menos una banda.»).
     */
    var toastText by mutableStateOf<String?>(null); private set

    fun clearToast() {
        toastText = null
    }

    fun reset() {
        bands = emptyList()
        selected = emptySet()
        locked = null
        lockStatus = lockLine("Bandas actuales: ", "sin datos", emphasizeValue = false)
        counterText = lockLine("Estado: ", "automático (todas)")
        status = "Sin datos"
        statusColor = SecondaryText
        busy = false
        lastSnapshot = null
        confirmRequest = null
        toastText = null
    }

    fun toggle(band: Int) {
        selected = if (band in selected) selected - band else selected + band
        refreshCounter()
    }

    private fun refreshCounter() {
        val chosen = selected.sorted()
        counterText = when {
            chosen.isEmpty() -> lockLine("Estado: ", "automático (todas)")
            chosen.size == 1 -> lockLine("Estado: ", "solo B${chosen[0]}")
            else -> lockLine("Estado: ", "solo " + chosen.joinToString(" + ") { "B$it" })
        }
    }

    /**
     * Lee la configuración real del router y refresca la lista.
     * Con `announce = false` (relectura tras aplicar un plan) actualiza
     * bandas y «Bandas actuales» sin tocar el estado: el resultado de
     * la operación («Band Lock B1 + B3 aplicado (confirmado).») queda
     * visible en la línea de estado de la pantalla.
     */
    fun refreshConfig(
        viewModel: RouterViewModel,
        scope: CoroutineScope,
        onConfig: ((RouterConfig) -> Unit)? = null,
        announce: Boolean = true
    ) {
        if (busy) return
        busy = true
        if (announce) {
            status = "Leyendo configuración del router…"
            statusColor = SecondaryText
        }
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
                    locked == null -> lockLine("Bandas actuales: ", "sin datos", emphasizeValue = false)
                    locked!!.isEmpty() -> lockLine("Bandas actuales: ", "AUTO (todas)")
                    else -> lockLine("Bandas actuales: ", locked!!.joinToString(" + ") { "B$it" })
                }
                if (announce) {
                    status = "Configuración actualizada."
                    statusColor = Emerald
                    toastText = "Configuración actualizada."
                }
                onConfig?.invoke(config)
            } catch (e: Exception) {
                if (announce) {
                    status = "Error: ${humanizeError(e)}"
                    statusColor = Red
                }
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
            toastText = "Elige al menos una banda."
            return
        }
        val warnings = lockWarnings(chosen, lastSnapshot)
        val label = chosen.joinToString(" + ") { "B$it" }
        var message = "Fijar solo las bandas $label."
        if (warnings.isNotEmpty()) {
            message += "\n\n" + warnings.joinToString("\n") { "• $it" }
        }
        confirmRequest = ConfirmRequest(
            title = "Aplicar Band Lock",
            message = message,
            confirmText = "Aplicar",
            onConfirm = {
                runPlan(
                    viewModel, scope,
                    { vm -> vm.planBandLock(chosen) },
                    "Band Lock $label",
                    successStatus = "Band Lock $label aplicado (confirmado).",
                    successToast = "Band Lock aplicado: $label"
                )
            }
        )
    }

    fun requestAuto(viewModel: RouterViewModel, scope: CoroutineScope) {
        confirmRequest = ConfirmRequest(
            title = "Todas (AUTO)",
            message = "Volver a todas las bandas LTE (modo automático).",
            confirmText = "Aplicar",
            onConfirm = {
                runPlan(
                    viewModel, scope,
                    { vm -> vm.planAllBands() },
                    "AUTO",
                    successStatus = "AUTO aplicado (confirmado).",
                    successToast = "Bandas en automático"
                )
            }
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
                    "Restaurar",
                    successStatus = "Configuración restaurada (confirmado).",
                    successToast = "Configuración de red restaurada"
                )
            }
        )
    }

    /**
     * Ejecuta un plan de Band Lock y re-lee la configuración en
     * silencio. `onDone` recibe si el router lo confirmó (true) o
     * no (false: enviado sin confirmar o error); la pantalla que
     * aplica sin hoja de confirmación (Bandas) lo usa para navegar
     * o mostrar el error. El toast de éxito lo pone el panel.
     */
    private fun runPlan(
        viewModel: RouterViewModel,
        scope: CoroutineScope,
        planFn: suspend (RouterViewModel) -> BandLockPlan,
        label: String,
        successStatus: String,
        successToast: String,
        onDone: ((Boolean) -> Unit)? = null
    ) {
        if (busy) return
        busy = true
        status = "Aplicando $label…"
        statusColor = SecondaryText
        scope.launch {
            var confirmed = false
            try {
                val plan = planFn(viewModel)
                confirmed = viewModel.applyPlan(plan)
                if (confirmed) {
                    status = successStatus
                    statusColor = Emerald
                    toastText = successToast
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
            refreshConfig(viewModel, scope, announce = false)
            onDone?.invoke(confirmed)
        }
    }

    /**
     * Aplica las bandas elegidas SIN hoja de confirmación (pantalla
     * Bandas, como la vista viva: sin confirmación, sin estado
     * ocupado visible). Sin ninguna marcada, vuelve a AUTO: es lo
     * que hace real la «fijación» vacía de la vista (hero «Libre»)
     * en vez de dejar el bloqueo anterior aplicado. Los avisos de
     * `lockWarnings` solo se muestran en la hoja de Red.
     */
    fun applyDirect(
        viewModel: RouterViewModel,
        scope: CoroutineScope,
        onDone: ((Boolean) -> Unit)? = null
    ) {
        val chosen = selected.sorted()
        if (chosen.isEmpty()) {
            autoDirect(viewModel, scope, "Sin fijación de bandas", onDone)
            return
        }
        val label = chosen.joinToString(" + ") { "B$it" }
        runPlan(
            viewModel, scope,
            { vm -> vm.planBandLock(chosen) },
            "Band Lock $label",
            successStatus = "Band Lock $label aplicado (confirmado).",
            successToast = "Bandas fijadas: $label",
            onDone = onDone
        )
    }

    /**
     * Vuelve a AUTO sin hoja de confirmación (pantalla Bandas:
     * «Quitar fijación»). El toast es el de la vista.
     */
    fun autoDirect(
        viewModel: RouterViewModel,
        scope: CoroutineScope,
        successToast: String,
        onDone: ((Boolean) -> Unit)? = null
    ) {
        runPlan(
            viewModel, scope,
            { vm -> vm.planAllBands() },
            "AUTO",
            successStatus = "AUTO aplicado (confirmado).",
            successToast = successToast,
            onDone = onDone
        )
    }

    fun dismissConfirm() {
        confirmRequest = null
    }
}

/** Fila de banda estilo Apple: nombre, EARFCN y ancho, con interruptor. */
/**
 * Fila de banda (vista viva): solo «B1 | 2100», sin EARFCN ni ancho.
 * La variante compacta de Red (tanda 2, vista §12) usa filas de
 * 34 px, nombre a 13 px, relleno lateral de 10 px e interruptor
 * diminuto de 38×22 px; Bandas conserva sus medidas (40 px, 14 px,
 * 42×24 px) y NO pasa `compact`.
 */
@Composable
private fun BandRow(
    band: Int,
    selected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val info = BandInfoTable[band]
    // Vista viva (build c3e6d443): la fila lleva SOLO «B1 | 2100»,
    // sin EARFCN ni ancho (ese detalle ya no se ve en la fila).
    val title = if (info != null) {
        "B$band | ${info.freq.removeSuffix(" MHz")}"
    } else {
        val freq = BandFreqMap[band]
        "B$band" + if (freq != null && freq.all { it.isDigit() }) " | $freq" else ""
    }
    // Fila marcada de la vista viva: fondo esmeralda 7 % + borde
    // interior 16 %, con transición de .28s; la fila se presiona
    // (.99 + brillo 1.25) como las filas de banda de la vista.
    val reduced = LocalReducedMotion.current
    val selectedBg by animateColorAsState(
        targetValue = if (selected) Emerald.copy(alpha = 0.07f) else Color.Transparent,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "rowBg"
    )
    val selectedBorder by animateColorAsState(
        targetValue = if (selected) Emerald.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "rowBorder"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (compact) BandRowHeightCompact else BandRowHeight)
            .background(selectedBg, RoundedCornerShape(RowHighlightRadius))
            .border(
                BorderWidth,
                selectedBorder,
                RoundedCornerShape(RowHighlightRadius)
            )
            .pressEffect(
                scale = 0.99f,
                brighten = 0.10f,
                enabled = enabled,
                shape = RoundedCornerShape(RowHighlightRadius),
                onClick = onToggle
            )
            .padding(horizontal = if (compact) 10.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (compact) FontBandNameCompact else FontBandName,
            modifier = Modifier.weight(1f)
        )
        if (compact) {
            TinyToggleSwitch(active = selected, onToggle = onToggle, enabled = enabled)
        } else {
            SmallToggleSwitch(active = selected, onToggle = onToggle, enabled = enabled)
        }
    }
}

/**
 * El panel de Band Lock de la vista viva v32: cabecera dentro de la
 * tarjeta, «Bandas actuales» + instrucción, filas de 40 dp con
 * solo «B1 | 2100» (sin EARFCN ni ancho) e interruptor pequeño
 * (42×24 dp), línea «Estado:» y tarjeta interior «Acciones» 2×2. Lo usan Red y Bandas con el mismo BandLockUiState.
 *
 * La variante compacta de Red (tanda 2, vista §12, `compact = true`):
 * tarjeta con relleno 12×14 px, cabecera con baldosa de 32 px y
 * título de 14 px, textos de apoyo a 13 px, filas de 34 px con
 * nombre a 13 px e interruptor diminuto de 38×22 px, y «Acciones»
 * integrada en la misma tarjeta tras la línea «Estado» (separada por
 * una línea fina), sin tarjeta interior. Bandas NO pasa `compact` y
 * conserva sus medidas.
 *
 * El estado de la última operación lo muestra la pantalla en su línea
 * de estado (bajo la cabecera en Red, que pasa `showStatus = false`);
 * con `showStatus = true` (valor por defecto) el panel mantiene la
 * línea bajo la tarjeta. Con `rowsOnly` (pantalla Bandas, como la
 * vista viva) la tarjeta lleva SOLO las filas: sin cabecera, sin
 * «Bandas actuales», sin instrucción, sin línea «Estado:», sin
 * tarjeta «Acciones» ni línea de estado — la pantalla pone su
 * propio subtítulo, su línea de conteo y sus botones
 * «Aplicar fijación» / «Quitar fijación».
 */
@Composable
fun BandLockPanel(
    state: BandLockUiState,
    viewModel: RouterViewModel,
    onConfig: ((RouterConfig) -> Unit)? = null,
    showStatus: Boolean = true,
    rowsOnly: Boolean = false,
    compact: Boolean = false,
    /**
     * Ocupado ajeno al panel (p. ej. el cambio de antena de Red,
     * R-M5): durante esa operación las 4 Acciones también quedan
     * deshabilitadas, como los 8 botones de la vista viva.
     */
    externalBusy: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    LaunchedEffect(state.toastText) {
        state.toastText?.let {
            toastHost.show(it)
            state.clearToast()
        }
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        CrystalCard(
            contentPadding = when {
                // Pantalla Bandas (B-M3): `#fix-band-list` lleva
                // 12 px arriba/abajo y 16 px a los lados (HTML :1688).
                rowsOnly -> PaddingValues(horizontal = SpaceS, vertical = CardPaddingCompact)
                compact -> PaddingValues(horizontal = 14.dp, vertical = CardPaddingCompact)
                else -> null
            }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                if (!rowsOnly) {
                    CardHeader(
                        icon = AppIcons.Tune,
                        title = "Bloqueo de bandas",
                        tileSize = if (compact) 32.dp else IconTileSize,
                        iconSize = if (compact) 16.dp else IconTileIconSize,
                        titleSize = if (compact) FontBody else FontSectionTitle
                    )
                    Text(
                        text = state.lockStatus,
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = if (compact) FontSubtitle else FontBody
                    )
                    Text(
                        text = "Toca las bandas para elegirlas y pulsa «Aplicar Band Lock». " +
                            "Sin ninguna marcada, la red elige automáticamente.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = if (compact) FontSubtitle else FontBody
                    )
                }
                if (state.bands.isEmpty()) {
                    Text(
                        // Durante la lectura inicial no afirmar que no
                        // hay bandas: la lista aún no se conoce.
                        text = if (state.busy) "Leyendo la configuración del router…"
                        else "Sin bandas para mostrar",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                } else {
                    // Filas pegadas, separadas solo por la línea fina
                    // (vista viva `.band-row` + `border-top`): sin hueco
                    // entre filas (auditoría B-I2). La columna interior
                    // no lleva `spacedBy`; el hueco de 8 dp del resto
                    // de la tarjeta se conserva.
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                                onToggle = { state.toggle(band) },
                                compact = compact
                            )
                        }
                    }
                }
                if (!rowsOnly) {
                    Text(
                        text = state.counterText,
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = if (compact) FontSubtitle else FontBody
                    )
                    if (compact) {
                        // Acciones integrada en la misma tarjeta (tanda 2,
                        // vista §12): tras la línea Estado, separada por
                        // una línea fina. Estado→Acciones son 24 dp en
                        // total (vista: margin 12 + padding 12, HTML
                        // :664): 8 del hueco exterior + 3 aquí + divisor
                        // 1 + 12 bajo el divisor.
                        Column {
                            Spacer(Modifier.height(3.dp))
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.07f),
                                thickness = DividerHeight
                            )
                            Spacer(Modifier.height(12.dp))
                            ActionsContent(state, viewModel, scope, onConfig, externalBusy)
                        }
                    } else {
                        // Tarjeta interior «Acciones» (radio 16 dp, relleno 12 dp).
                        CrystalCard(compact = true) {
                            ActionsContent(state, viewModel, scope, onConfig, externalBusy)
                        }
                    }
                }
            }
        }
        if (showStatus && !rowsOnly) {
            StatusText(text = state.status, color = state.statusColor)
        }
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

/** Cabecera «Acciones» + cuadrícula 2×2 (vista §12): la misma en
 * la tarjeta interior de siempre y en la variante compacta de Red,
 * donde va integrada en la tarjeta tras la línea Estado. */
@Composable
private fun ActionsContent(
    state: BandLockUiState,
    viewModel: RouterViewModel,
    scope: CoroutineScope,
    onConfig: ((RouterConfig) -> Unit)?,
    externalBusy: Boolean = false
) {
    // Las 4 Acciones se deshabilitan con el ocupado del panel y con
    // el ocupado externo (p. ej. el cambio de antena, R-M5).
    val actionsBusy = state.busy || externalBusy
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        // Cabecera de «Acciones»: baldosa 28 dp + título en
        // esmeralda, centrados como grupo (vista, build c3e6d443).
        // Bajo la cabecera van 10 dp (vista, HTML :665): 8 del
        // hueco de la columna + 2 de relleno inferior.
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .glassSurface(RoundedCornerShape(8.dp))
                    .border(BorderWidth, GlassBorder, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = Emerald
                )
            }
            Text(
                text = "Acciones",
                color = Emerald,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontSectionTitle,
                modifier = Modifier.padding(start = SpaceXS)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
            CrystalButton(
                text = "Aplicar Band Lock",
                onClick = { state.requestApply(viewModel, scope) },
                style = ButtonStyle.Primary,
                enabled = !actionsBusy,
                icon = AppIcons.Lock,
                fontSize = FontChip,
                iconSize = 16.dp,
                modifier = Modifier.weight(1f)
            )
            CrystalButton(
                text = "Todas (AUTO)",
                onClick = { state.requestAuto(viewModel, scope) },
                enabled = !actionsBusy,
                icon = AppIcons.Network,
                fontSize = FontChip,
                iconSize = 16.dp,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
            CrystalButton(
                text = "Restaurar",
                onClick = { state.requestRestore(viewModel, scope) },
                enabled = !actionsBusy,
                icon = AppIcons.Restore,
                fontSize = FontChip,
                iconSize = 16.dp,
                modifier = Modifier.weight(1f)
            )
            CrystalButton(
                text = "Actualizar",
                onClick = { state.refreshConfig(viewModel, scope, onConfig) },
                enabled = !actionsBusy,
                icon = AppIcons.Refresh,
                fontSize = FontChip,
                iconSize = 16.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Cabecera interior de tarjeta: baldosa 36 dp + título 15 px negrita.
 * La variante compacta de Red (tanda 2, vista §12) usa baldosa de
 * 32 dp y título de 14 px.
 */
@Composable
private fun CardHeader(
    icon: ImageVector,
    title: String,
    tileSize: Dp = IconTileSize,
    iconSize: Dp = IconTileIconSize,
    titleSize: TextUnit = FontSectionTitle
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
                .size(tileSize)
                .clip(RoundedCornerShape(InfoTileRadius))
                .glassSurface(RoundedCornerShape(InfoTileRadius))
                .border(BorderWidth, GlassBorder, RoundedCornerShape(InfoTileRadius)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = Emerald
            )
        }
        Text(
            text = title,
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = titleSize,
            modifier = Modifier.padding(start = SpaceXS)
        )
    }
}
