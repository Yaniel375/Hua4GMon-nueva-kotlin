package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.data.CurrentPlmn
import io.github.yaniel375.hua4gmonnueva.data.DialUpConnectMode
import io.github.yaniel375.hua4gmonnueva.data.DialUpConnectionSettings
import io.github.yaniel375.hua4gmonnueva.data.PlmnOperator
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.parsePlmnOperators
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.RadioRow
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.ToggleSwitch
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Fila de navegación a otra pantalla (APN, PIN de la SIM): título
 * + subtítulo + chevron, como las filas del Menú.
 */
@Composable
private fun DialUpNavRow(
    title: String,
    sub: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CrystalCard(
        compact = true,
        modifier = modifier.pressEffect(
            shape = FieldShape,
            onClick = onClick
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceXS),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = sub,
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontHeaderSubtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = SecondaryText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Conexión móvil (Fase 1 del proyecto WebUI: Settings › Dial-Up ›
 * Mobile Connection / Operator): datos móviles, modo de conexión
 * (`dialup/connection`), conexión y reconexión (`dialup/dial`,
 * `net/reconnect`) y operador (`net/register` + `net/plmn-list`).
 *
 * Los ajustes se leen al entrar y se muestran tal cual (sin
 * valores inventados): si el router no trae un campo, se muestra
 * «Sin datos». Cada cambio se confirma por relectura: si la
 * relectura no llega, NO se finge éxito («Cambio enviado, sin
 * confirmar»). «Conectar ahora» y «Reconectar a la red» no tienen
 * estado que releer: el «OK» del POST solo dice que la petición
 * se aceptó y la pantalla lo dice así; el sondeo de 2 s actualiza
 * el estado en Inicio.
 *
 * `ConnectMode` 0 = automático, 1 = manual: HIPÓTESIS sin
 * verificar en vivo (la librería dice «Unknown usage»). Si el
 * GET devuelve un valor fuera de {0, 1}, el modo se muestra como
 * «Sin datos» y hay que elegirlo para aplicar. `auto_dial_switch`
 * y `pdp_always_on` no se muestran: se preservan sin tocar.
 *
 * En DEMO los valores son del simulador (modo automático, siempre
 * conectado, MTU 1500, operadores MegaFon/MTS/Beeline): no son del
 * módem real.
 */
@Composable
fun DialUpScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit,
    onNavigateToApn: () -> Unit,
    onNavigateToPin: () -> Unit,
    onNavigateToDhcp: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    val snap by viewModel.snapshot.collectAsState()
    val dataEnabled = snap?.dataEnabled

    var settings by remember { mutableStateOf<DialUpConnectionSettings?>(null) }
    var current by remember { mutableStateOf<CurrentPlmn?>(null) }
    var operators by remember { mutableStateOf<List<PlmnOperator>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(false) }
    var scanJob by remember { mutableStateOf<Job?>(null) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    var selectedMode by remember { mutableStateOf<DialUpConnectMode?>(null) }
    var roamEnabled by remember { mutableStateOf(false) }
    var maxIdleText by remember { mutableStateOf("") }
    var mtuText by remember { mutableStateOf("1500") }
    var formError by remember { mutableStateOf<String?>(null) }

    var confirmDataOff by remember { mutableStateOf(false) }
    var confirmReconnect by remember { mutableStateOf(false) }
    var confirmApply by remember { mutableStateOf(false) }
    var confirmOperator by remember { mutableStateOf<PlmnOperator?>(null) }
    var confirmAuto by remember { mutableStateOf(false) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Copia los ajustes leídos a los campos del formulario. */
    fun syncForm(next: DialUpConnectionSettings) {
        selectedMode = next.connectModeEnum
        roamEnabled = next.roamAutoConnect ?: false
        maxIdleText = next.maxIdleTime?.toString().orEmpty()
        mtuText = next.mtu?.toString() ?: "1500"
    }

    fun load() {
        loading = true
        loadError = null
        statusText = "Leyendo los ajustes de conexión…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val read = viewModel.dialUpConnection()
                settings = read
                syncForm(read)
                current = viewModel.currentPlmn()
                statusText = "Ajustes de conexión leídos del router."
                statusColor = SecondaryText
            } catch (e: Exception) {
                loadError = humanizeError(e)
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                loading = false
            }
        }
    }

    /** Aplica los ajustes releídos, o el ámbar «sin confirmar» si es null. */
    fun applyLoaded(next: DialUpConnectionSettings?) {
        if (next != null) {
            settings = next
            syncForm(next)
        } else {
            statusText = "Cambio enviado, sin confirmar: pulsa «Actualizar» para verlo."
            statusColor = Amber
            toast("Cambio enviado · pulsa Actualizar para confirmarlo")
        }
    }

    /** Aplica el operador releído, o el ámbar «sin confirmar» si es null. */
    fun applyCurrent(next: CurrentPlmn?) {
        if (next != null) {
            current = next
        } else {
            statusText = "Cambio enviado, sin confirmar: pulsa «Actualizar» para verlo."
            statusColor = Amber
            toast("Cambio enviado · pulsa Actualizar para confirmarlo")
        }
    }

    /** Enciende o apaga los datos móviles (el interruptor EXISTENTE, sin duplicarlo). */
    fun doSetData(enabled: Boolean) {
        if (busy) return
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val confirmed = viewModel.setMobileData(enabled)
                if (confirmed) {
                    statusText = if (enabled) {
                        "Datos móviles activados."
                    } else {
                        "Datos móviles desactivados."
                    }
                    statusColor = Emerald
                    toast(statusText)
                } else {
                    statusText = "Cambio enviado, sin confirmar: " +
                        "el sondeo actualizará el estado."
                    statusColor = Amber
                    toast("Cambio enviado, sin confirmar")
                }
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Apagar pide confirmación explícita; encender va directo. */
    fun toggleData() {
        if (dataEnabled == true) {
            confirmDataOff = true
        } else {
            // Sin datos o apagados: se enciende (sin datos no se
            // puede afirmar que estén encendidos, así que no se
            // ofrece apagar a ciegas).
            doSetData(true)
        }
    }

    /** Conectar ahora (`dialup/dial`): el «OK» solo dice que se aceptó. */
    fun doDial() {
        if (busy) return
        busy = true
        statusText = "Conectando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                viewModel.dialUpDial()
                statusText = "Conexión solicitada: el módem está conectando…"
                statusColor = SecondaryText
                toast("Conexión solicitada al módem")
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Reconectar a la red (`net/reconnect`): la conexión se corta unos segundos. */
    fun doReconnect() {
        if (busy) return
        busy = true
        statusText = "Reconectando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                viewModel.reconnect()
                statusText = "Reconectando a la red: la conexión se cortará unos segundos."
                statusColor = SecondaryText
                toast("Reconectando a la red…")
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Aplica el modo, el roaming, el tiempo de inactividad y la MTU. */
    fun doApply() {
        if (busy) return
        val mode = selectedMode
        val maxIdle = maxIdleText.trim().toIntOrNull()
        val mtu = mtuText.trim().toIntOrNull()
        val base = settings
        val error = when {
            base == null -> "Primero hay que leer los ajustes del router."
            mode == null -> "Elige el modo de conexión (automático o manual)."
            maxIdle == null || maxIdle < 0 ->
                "El tiempo de inactividad debe ser un número de segundos (0 o más)."
            mtu == null || mtu !in 1..65535 ->
                "La MTU debe ser un número entre 1 y 65535."
            else -> null
        }
        if (error != null) {
            formError = error
            return
        }
        formError = null
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        val next = base!!.copy(
            roamAutoConnectEnable = if (roamEnabled) 1 else 0,
            maxIdleTime = maxIdle!!,
            connectMode = mode!!.apiValue,
            mtu = mtu!!
        )
        scope.launch {
            try {
                val result = viewModel.setDialUpConnection(next)
                // B-F04: éxito solo si lo leído coincide con lo
                // pedido (la relectura no espera: el primer GET
                // puede traer los valores viejos). Si llegó con
                // los valores viejos, se aplica lo leído (la
                // pantalla muestra lo real) sin afirmar éxito.
                val confirmed = result != null &&
                    result.connectMode == next.connectMode &&
                    result.roamAutoConnectEnable == next.roamAutoConnectEnable &&
                    result.maxIdleTime == next.maxIdleTime &&
                    result.mtu == next.mtu
                if (result == null) {
                    applyLoaded(null)
                } else if (confirmed) {
                    applyLoaded(result)
                    statusText = "Ajustes de conexión aplicados."
                    statusColor = Emerald
                    toast("Ajustes de conexión aplicados")
                } else {
                    applyLoaded(result)
                    statusText = "Cambio enviado, sin confirmar: lo leído aún no " +
                        "refleja el cambio. Pulsa «Actualizar» para verlo."
                    statusColor = Amber
                    toast("Cambio enviado · pulsa Actualizar para confirmarlo")
                }
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Busca operadores (`net/plmn-list`): puede tardar decenas de segundos. */
    fun searchOperators() {
        if (scanning) return
        scanning = true
        operators = emptyList()
        statusText = "Buscando operadores…"
        statusColor = SecondaryText
        scanJob = scope.launch {
            try {
                val (dumps, errors) = viewModel.discoverNetworks()
                @Suppress("UNCHECKED_CAST")
                val found = parsePlmnOperators(dumps["plmn_list"] as? Map<String, Any?>)
                operators = found
                if (found.isEmpty()) {
                    val detail = errors["plmn_list"]
                    statusText = if (detail != null) {
                        "La búsqueda no devolvió operadores: $detail"
                    } else {
                        "La búsqueda no devolvió operadores."
                    }
                    statusColor = Amber
                } else {
                    statusText = "Operadores encontrados: ${found.size}."
                    statusColor = SecondaryText
                }
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                scanning = false
            }
        }
    }

    /** Cancela la búsqueda de operadores en curso. */
    fun cancelSearch() {
        scanJob?.cancel()
        scanJob = null
        scanning = false
        statusText = "Búsqueda de operadores cancelada."
        statusColor = SecondaryText
    }

    /** Cambia a un operador concreto (manual, con el Rat del escaneo tal cual). */
    fun doRegisterOperator(operator: PlmnOperator) {
        if (busy) return
        busy = true
        statusText = "Cambiando de operador…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val result = viewModel.setRegister("1", operator.numeric, operator.rat)
                applyCurrent(result)
                if (result != null) {
                    statusText = "Operador cambiado a «${operator.displayName}»."
                    statusColor = Emerald
                    toast("Operador cambiado")
                }
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Vuelve a la selección automática de operador. */
    fun doRegisterAuto() {
        if (busy) return
        busy = true
        statusText = "Cambiando a automático…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val result = viewModel.setRegister("0", "", "")
                applyCurrent(result)
                if (result != null) {
                    statusText = "Selección automática de operador activada."
                    statusColor = Emerald
                    toast("Operador automático")
                }
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    // M-D-02 / NAV-01: mientras `busy`, el atrás se consume: salir
    // de la pantalla cancelaría la operación a mitad.
    BackHandler(enabled = busy) { /* Aplicando…: el atrás se consume. */ }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = { if (!busy) onBack() })
                ScreenTitle(
                    text = "Conexión móvil",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Datos móviles, modo de conexión y operador",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = FontHeaderSubtitle
            )
            Spacer(Modifier.height(SpaceXS))
            Text(
                text = statusText,
                color = statusColor,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontHeaderSubtitle,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    ) {
        if (loading) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Text(
                    text = "Leyendo los ajustes de conexión…",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else if (loadError != null) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = loadError!!,
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    CrystalButton(
                        text = "Reintentar",
                        onClick = ::load,
                        style = ButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            SectionHeader(text = "Datos móviles")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Datos móviles",
                                color = White,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontBody
                            )
                            Text(
                                text = when (dataEnabled) {
                                    true -> "Activados · en red"
                                    false -> "Desactivados"
                                    null -> "Sin datos"
                                },
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontHeaderSubtitle
                            )
                        }
                        ToggleSwitch(
                            active = dataEnabled ?: false,
                            onToggle = ::toggleData,
                            enabled = !busy
                        )
                    }
                    KvRow(
                        label = "Estado",
                        value = snap?.networkMessage ?: "Sin datos"
                    )
                    if (dataEnabled == false) {
                        Text(
                            text = "Los datos están desactivados: «Conectar ahora» " +
                                "no funcionará hasta activarlos.",
                            color = Amber,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                    CrystalButton(
                        text = "Conectar ahora",
                        onClick = ::doDial,
                        style = ButtonStyle.Primary,
                        icon = AppIcons.Bolt,
                        enabled = !busy && dataEnabled == true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CrystalButton(
                        text = "Reconectar a la red",
                        onClick = { confirmReconnect = true },
                        icon = AppIcons.Autorenew,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            SectionHeader(text = "Modo de conexión")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    if (settings?.connectModeEnum == null) {
                        Text(
                            text = "Modo leído del router: Sin datos " +
                                "(valor no reconocido, elige uno para aplicar).",
                            color = Amber,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                    DialUpConnectMode.entries.forEach { mode ->
                        RadioRow(
                            label = mode.labelEs,
                            sub = when (mode) {
                                DialUpConnectMode.AUTO -> "El módem elige cuándo conectar"
                                DialUpConnectMode.MANUAL -> "Conectas tú con «Conectar ahora»"
                            },
                            selected = selectedMode == mode,
                            enabled = !busy,
                            onClick = { selectedMode = mode; formError = null }
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Conectar automáticamente en roaming",
                                color = White,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontBody
                            )
                            Text(
                                text = "Al usar otra red fuera de Cuba",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontHeaderSubtitle
                            )
                        }
                        ToggleSwitch(
                            active = roamEnabled,
                            onToggle = { roamEnabled = !roamEnabled; formError = null },
                            enabled = !busy
                        )
                    }
                    FieldLabel("Tiempo de inactividad (segundos, 0 = siempre conectado)")
                    CrystalTextField(
                        value = maxIdleText,
                        onValueChange = { maxIdleText = it; formError = null },
                        hint = "0",
                        keyboardType = KeyboardType.Number,
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("MTU")
                    CrystalTextField(
                        value = mtuText,
                        onValueChange = { mtuText = it; formError = null },
                        hint = "1500",
                        keyboardType = KeyboardType.Number,
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (formError != null) {
                        Text(
                            text = formError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    CrystalButton(
                        text = "Aplicar",
                        onClick = { confirmApply = true },
                        style = ButtonStyle.Primary,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            SectionHeader(text = "Operador")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(2)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    KvRow(
                        label = "Operador",
                        value = snap?.operator?.takeIf { it.isNotBlank() }
                            ?: current?.displayName ?: "Sin datos"
                    )
                    KvRow(
                        label = "Código",
                        value = snap?.plmn?.takeIf { it.isNotBlank() }
                            ?: current?.numeric ?: "Sin datos",
                        mono = true
                    )
                    KvRow(
                        label = "Tecnología",
                        value = current?.ratLabel ?: "Sin datos"
                    )
                    CrystalButton(
                        text = if (scanning) "Buscando operadores…" else "Buscar operadores",
                        onClick = ::searchOperators,
                        icon = AppIcons.Search,
                        enabled = !busy && !scanning,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (scanning) {
                        Text(
                            text = "La búsqueda puede tardar decenas de segundos " +
                                "y puede interrumpir internet.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                        CrystalButton(
                            text = "Cancelar búsqueda",
                            onClick = ::cancelSearch,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    CrystalButton(
                        text = "Automático",
                        onClick = { confirmAuto = true },
                        enabled = !busy && !scanning,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (operators.isNotEmpty()) {
                operators.forEachIndexed { i, operator ->
                    CrystalCard(
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                            .staggeredEnter(3 + i)
                            .pressEffect(
                                enabled = !busy && !scanning,
                                shape = FieldShape,
                                onClick = { confirmOperator = operator }
                            )
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                            Text(
                                text = operator.displayName,
                                color = White,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontBody,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${operator.numeric} · ${operator.ratLabel}",
                                color = SecondaryText,
                                fontFamily = JetBrainsMono,
                                fontSize = FontBody,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            SectionHeader(text = "Ajustes del router")
            DialUpNavRow(
                title = "APN",
                sub = "Perfiles de datos móviles del operador",
                onClick = onNavigateToApn,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3 + operators.size)
            )
            DialUpNavRow(
                title = "PIN de la SIM",
                sub = "Verificación, cambio y desbloqueo con PUK",
                onClick = onNavigateToPin,
                modifier = Modifier.fillMaxWidth().staggeredEnter(4 + operators.size)
            )
            DialUpNavRow(
                title = "DHCP",
                sub = "IP del router, rango y DNS",
                onClick = onNavigateToDhcp,
                modifier = Modifier.fillMaxWidth().staggeredEnter(5 + operators.size)
            )
            CrystalButton(
                text = "Actualizar",
                onClick = ::load,
                enabled = !busy && !scanning,
                modifier = Modifier.fillMaxWidth().staggeredEnter(6 + operators.size)
            )
        }
    }

    if (confirmDataOff) {
        ConfirmDialog(
            title = "Desactivar los datos móviles",
            message = "El router dejará de tener internet móvil hasta " +
                "que vuelvas a activarlos. La Wi-Fi del router seguirá " +
                "funcionando, pero sin internet.",
            confirmText = "Desactivar",
            onConfirm = { confirmDataOff = false; doSetData(false) },
            onDismiss = { confirmDataOff = false },
            confirmDanger = true
        )
    }
    if (confirmReconnect) {
        ConfirmDialog(
            title = "Reconectar a la red",
            message = "Se cortará la conexión unos segundos mientras " +
                "el módem vuelve a registrarse en la red.",
            confirmText = "Reconectar",
            onConfirm = { confirmReconnect = false; doReconnect() },
            onDismiss = { confirmReconnect = false }
        )
    }
    if (confirmApply) {
        ConfirmDialog(
            title = "Aplicar los ajustes de conexión",
            message = "Se enviarán al router el modo de conexión, el " +
                "roaming automático, el tiempo de inactividad y la MTU.",
            confirmText = "Aplicar",
            onConfirm = { confirmApply = false; doApply() },
            onDismiss = { confirmApply = false }
        )
    }
    confirmOperator?.let { operator ->
        ConfirmDialog(
            title = "Cambiar a «${operator.displayName}»",
            message = "Cambiar de operador puede dejarte sin red: el " +
                "módem se registrará en «${operator.displayName}» " +
                "(${operator.numeric} · ${operator.ratLabel}).",
            confirmText = "Cambiar de operador",
            onConfirm = { confirmOperator = null; doRegisterOperator(operator) },
            onDismiss = { confirmOperator = null }
        )
    }
    if (confirmAuto) {
        ConfirmDialog(
            title = "Operador automático",
            message = "El módem elegirá solo el operador al registrarse " +
                "en la red.",
            confirmText = "Usar automático",
            onConfirm = { confirmAuto = false; doRegisterAuto() },
            onDismiss = { confirmAuto = false }
        )
    }
}
