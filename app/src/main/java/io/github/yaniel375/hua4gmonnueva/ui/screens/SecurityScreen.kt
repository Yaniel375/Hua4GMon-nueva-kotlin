package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.SecuritySettings
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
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
import kotlinx.coroutines.launch

/** IP del router por defecto (E8372h-153): se usa en las validaciones de la DMZ. */
private const val DefaultRouterIp = "192.168.8.1"

/** IPv4 válida: 4 octetos 0-255 (sin resolver DNS, a diferencia de InetAddress). */
private fun isValidIpv4(value: String): Boolean {
    val parts = value.trim().split(".")
    if (parts.size != 4) return false
    return parts.all {
        it.isNotEmpty() && it.all { c -> c.isDigit() } && (it.toIntOrNull() ?: -1) in 0..255
    }
}

/** Misma red /24: los tres primeros octetos coinciden (HIPÓTESIS, ver KDoc). */
private fun samePrefix24(ip: String, other: String): Boolean {
    val a = ip.trim().split(".")
    val b = other.trim().split(".")
    return a.size == 4 && b.size == 4 && a.take(3) == b.take(3)
}

/**
 * Fila de interruptor de una sección (título + subtítulo +
 * ToggleSwitch), como las filas de `DhcpScreen`. Si el valor
 * no se pudo leer (`enabled = false`), el interruptor queda
 * bloqueado: no se inventa un estado.
 */
@Composable
private fun SecurityToggleRow(
    title: String,
    sub: String,
    active: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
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
                fontSize = FontBody
            )
            Text(
                text = sub,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontHeaderSubtitle
            )
        }
        ToggleSwitch(
            active = active,
            onToggle = onToggle,
            enabled = enabled
        )
    }
}

/**
 * Fila de navegación a otra pantalla (Filtro MAC): título +
 * subtítulo + chevron, clon de `DialUpNavRow`.
 */
@Composable
private fun SecurityNavRow(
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
                tint = SecondaryText
            )
        }
    }
}

/**
 * Seguridad (Fase 1 del proyecto WebUI: Settings › Security):
 * cortafuegos (5 interruptores), DMZ, UPnP, SIP ALG, filtro
 * URL (solo lectura) y 4 apartados de solo lectura (filtro IP
 * LAN, servidores virtuales, aplicaciones especiales, NAT).
 *
 * Los ajustes se leen al entrar y se muestran tal cual (sin
 * valores inventados): si el router no trae un campo, se muestra
 * «Sin datos» y su interruptor queda bloqueado. Cada cambio se
 * aplica POR SECCIÓN, con su propio diálogo de confirmación, y
 * se confirma por relectura (cortafuegos y DMZ 5 intentos × 2 s,
 * UPnP y SIP 3 intentos × 1 s): si la relectura no llega, NO se
 * finge éxito («Cambio enviado, sin confirmar»).
 *
 * El cortafuegos es read-modify-write obligatorio: al aplicar se
 * envían los 5 valores LEÍDOS cambiando solo el tocado, jamás
 * los defaults de la librería (H-SEG-9). Apagar el cortafuegos
 * principal, activar/cambiar la DMZ y apagar UPnP piden
 * confirmación explícita.
 *
 * HIPÓTESIS sin verificar en vivo (H-SEG-1…H-SEG-10, informe
 * `hidden_files/investigacion-seguridad-endpoints.md`): el
 * significado de «Bloquear ping WAN» (1 = bloqueado), el puerto
 * SIP (sin default: se usa el leído o se pide escribirlo), si al
 * desactivar la DMZ hay que reenviar su IP, y la estructura del
 * filtro URL (por eso es SOLO LECTURA en v1: su POST no está
 * documentado en ninguna fuente). Apagar el cortafuegos o
 * activar la DMZ con la IP del propio teléfono o del router
 * puede dejar sin acceso a 192.168.8.1: la salida es la misma
 * que con el Wi-Fi apagado (USB a un ordenador y 192.168.8.1).
 *
 * En DEMO los valores son del simulador (cortafuegos 1/0/1/0/0,
 * DMZ apagada, UPnP encendido, SIP ALG encendido con puerto
 * 5060 como hipótesis, una URL de ejemplo): no son del módem
 * real.
 */
@Composable
fun SecurityScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit,
    onNavigateToMacFilter: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    var settings by remember { mutableStateOf<SecuritySettings?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    var fwMain by remember { mutableStateOf(false) }
    var fwIpFilter by remember { mutableStateOf(false) }
    var fwWanPingBlocked by remember { mutableStateOf(false) }
    var fwUrlFilter by remember { mutableStateOf(false) }
    var fwMacFilter by remember { mutableStateOf(false) }
    var dmzEnabled by remember { mutableStateOf(false) }
    var dmzIpText by remember { mutableStateOf("") }
    var upnpEnabled by remember { mutableStateOf(false) }
    var sipEnabled by remember { mutableStateOf(false) }
    var sipPortText by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    var confirmApplyFirewall by remember { mutableStateOf(false) }
    var confirmApplyDmz by remember { mutableStateOf(false) }
    var confirmApplyUpnp by remember { mutableStateOf(false) }
    var confirmApplySip by remember { mutableStateOf(false) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Copia los ajustes leídos a los campos del formulario. */
    fun syncForm(next: SecuritySettings) {
        fwMain = next.firewall?.mainEnabled ?: false
        fwIpFilter = next.firewall?.ipFilterEnabled ?: false
        fwWanPingBlocked = next.firewall?.wanPortPingBlocked ?: false
        fwUrlFilter = next.firewall?.urlFilterEnabled ?: false
        fwMacFilter = next.firewall?.macFilterEnabled ?: false
        dmzEnabled = next.dmz?.enabled ?: false
        dmzIpText = next.dmz?.ipAddress ?: ""
        upnpEnabled = next.upnp?.enabled ?: false
        sipEnabled = next.sip?.enabled ?: false
        sipPortText = next.sip?.port?.toString() ?: ""
    }

    fun load() {
        loading = true
        loadError = null
        statusText = "Leyendo los ajustes de seguridad…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val read = viewModel.securitySettings()
                settings = read
                syncForm(read)
                statusText = "Ajustes de seguridad leídos del router."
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

    /**
     * Aplica lo releído de una sección, o el ámbar «sin
     * confirmar» si es null. `onRead` actualiza el estado con
     * lo releído (y resincroniza el formulario). `confirmed`
     * compara lo leído con lo pedido (B-F04): sin ella, cualquier
     * relectura que llegue —también con el valor viejo— se daría
     * por éxito. Cortafuegos y DMZ no la pasan (su relectura
     * espera 2 s antes del primer intento).
     */
    fun <T> applyResult(
        result: T?,
        onRead: (T) -> Unit,
        okText: String,
        confirmed: (T) -> Boolean = { true }
    ) {
        if (result != null && confirmed(result)) {
            onRead(result)
            statusText = okText
            statusColor = Emerald
            toast(okText)
        } else if (result != null) {
            // Llegó con el valor viejo: se aplica lo leído (la
            // pantalla muestra el estado real) sin afirmar éxito.
            onRead(result)
            statusText = "Cambio enviado, sin confirmar: lo leído aún no " +
                "refleja el cambio. Pulsa «Actualizar» para verlo."
            statusColor = Amber
            toast("Cambio enviado · pulsa Actualizar para confirmarlo")
        } else {
            statusText = "Cambio enviado, sin confirmar: pulsa «Actualizar» para verlo."
            statusColor = Amber
            toast("Cambio enviado · pulsa Actualizar para confirmarlo")
        }
    }

    /** Valida y aplica los 5 interruptores del cortafuegos (read-modify-write). */
    fun doApplyFirewall() {
        if (busy) return
        val base = settings?.firewall
        val error = when {
            base == null -> "Primero hay que leer los ajustes de seguridad del router."
            !base.allKnown ->
                "No se pudieron leer los 5 interruptores del cortafuegos: " +
                    "pulsa «Actualizar»."
            else -> null
        }
        if (error != null) {
            formError = error
            statusText = error
            statusColor = Red
            return
        }
        formError = null
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        val next = base!!.copy(
            firewallMainSwitch = if (fwMain) 1 else 0,
            firewallIpFilterSwitch = if (fwIpFilter) 1 else 0,
            firewallWanPortPingSwitch = if (fwWanPingBlocked) 1 else 0,
            firewallUrlFilterSwitch = if (fwUrlFilter) 1 else 0,
            firewallMacFilterSwitch = if (fwMacFilter) 1 else 0
        )
        scope.launch {
            try {
                val result = viewModel.setFirewallSwitch(next)
                applyResult(result, { read ->
                    settings?.let { current ->
                        val updated = current.copy(firewall = read)
                        settings = updated
                        syncForm(updated)
                    }
                }, "Cortafuegos aplicado.")
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Valida y aplica la DMZ (interruptor + IP). */
    fun doApplyDmz() {
        if (busy) return
        val base = settings?.dmz
        val ip = dmzIpText.trim()
        // Al desactivar se reenvía la última IP conocida
        // (H-SEG-3): nunca vacía sin probar.
        val ipToSend = when {
            dmzEnabled -> ip
            ip.isNotEmpty() -> ip
            else -> base?.ipAddress ?: ""
        }
        val lastOctet = ipToSend.split(".").lastOrNull()?.toIntOrNull()
        val error = when {
            base == null -> "Primero hay que leer los ajustes de seguridad del router."
            base.status == null -> "No se pudo leer el estado de la DMZ: pulsa «Actualizar»."
            dmzEnabled && !isValidIpv4(ip) ->
                "La IP de la DMZ no es una IPv4 válida (p. ej. 192.168.8.101)."
            dmzEnabled && lastOctet !in 1..254 ->
                "La IP de la DMZ debe terminar en un octeto entre 1 y 254."
            dmzEnabled && ip == DefaultRouterIp ->
                "La IP de la DMZ no puede ser la del router ($DefaultRouterIp)."
            dmzEnabled && !samePrefix24(DefaultRouterIp, ip) ->
                "La IP de la DMZ debe estar en la misma red que el router " +
                    "(192.168.8.x): hipótesis sin verificar."
            !dmzEnabled && ipToSend.isEmpty() ->
                "No hay una IP de DMZ conocida que reenviar: escribe una IP " +
                    "o pulsa «Actualizar»."
            !dmzEnabled && !isValidIpv4(ipToSend) ->
                "La IP de DMZ guardada no es válida: escribe una IP válida."
            else -> null
        }
        if (error != null) {
            formError = error
            statusText = error
            statusColor = Red
            return
        }
        formError = null
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        val next = base!!.copy(status = if (dmzEnabled) 1 else 0, ipAddress = ipToSend)
        scope.launch {
            try {
                val result = viewModel.setDmzSettings(next)
                applyResult(result, { read ->
                    settings?.let { current ->
                        val updated = current.copy(dmz = read)
                        settings = updated
                        syncForm(updated)
                    }
                }, "DMZ aplicada.")
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Valida y aplica UPnP (interruptor). */
    fun doApplyUpnp() {
        if (busy) return
        val base = settings?.upnp
        val error = when {
            base == null -> "Primero hay que leer los ajustes de seguridad del router."
            base.status == null -> "No se pudo leer el estado de UPnP: pulsa «Actualizar»."
            else -> null
        }
        if (error != null) {
            formError = error
            statusText = error
            statusColor = Red
            return
        }
        formError = null
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        val next = base!!.copy(status = if (upnpEnabled) 1 else 0)
        scope.launch {
            try {
                val result = viewModel.setUpnpSettings(next)
                // B-F04: confirmado solo si el estado leído es el pedido.
                applyResult(result, { read ->
                    settings?.let { current ->
                        val updated = current.copy(upnp = read)
                        settings = updated
                        syncForm(updated)
                    }
                }, "UPnP aplicado.", confirmed = { it.status == next.status })
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /** Valida y aplica SIP ALG (interruptor + puerto). */
    fun doApplySip() {
        if (busy) return
        val base = settings?.sip
        val port = sipPortText.trim().toIntOrNull()
        val error = when {
            base == null -> "Primero hay que leer los ajustes de seguridad del router."
            base.status == null -> "No se pudo leer el estado de SIP ALG: pulsa «Actualizar»."
            port == null || port !in 1..65535 ->
                "El puerto SIP debe ser un número entre 1 y 65535 (sin valor " +
                    "por defecto verificado: usa el que te dé tu operador)."
            else -> null
        }
        if (error != null) {
            formError = error
            statusText = error
            statusColor = Red
            return
        }
        formError = null
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        val next = base!!.copy(status = if (sipEnabled) 1 else 0, port = port!!)
        scope.launch {
            try {
                val result = viewModel.setSipSettings(next)
                // B-F04: confirmado solo si el estado y el puerto
                // leídos son los pedidos.
                applyResult(result, { read ->
                    settings?.let { current ->
                        val updated = current.copy(sip = read)
                        settings = updated
                        syncForm(updated)
                    }
                }, "SIP ALG aplicado.",
                    confirmed = { it.status == next.status && it.port == next.port })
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

    // Qué cambia respecto a lo leído: decide los diálogos de confirmación.
    val loaded = settings
    val firewallTurningOff = loaded?.firewall?.mainEnabled == true && !fwMain
    val dmzWasOn = loaded?.dmz?.enabled == true
    val dmzIpChanged = dmzIpText.trim().isNotEmpty() &&
        dmzIpText.trim() != loaded?.dmz?.ipAddress
    val dmzDanger = dmzEnabled && (!dmzWasOn || dmzIpChanged)
    val upnpTurningOff = loaded?.upnp?.enabled == true && !upnpEnabled

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = { if (!busy) onBack() })
                ScreenTitle(
                    text = "Seguridad",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Cortafuegos, DMZ, UPnP y filtro URL",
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
                    text = "Leyendo los ajustes de seguridad…",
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
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Text(
                    text = "Sin verificar en vivo: el significado de «Bloquear " +
                        "ping WAN», el puerto SIP y si al desactivar la DMZ " +
                        "hay que reenviar su IP son hipótesis. El filtro URL " +
                        "es solo lectura en esta versión: su escritura queda " +
                        "pendiente de la sonda en vivo. Apagar el cortafuegos " +
                        "o activar la DMZ puede dejarte sin acceso al router.",
                    color = Amber,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
            SectionHeader(text = "Cortafuegos")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    SecurityToggleRow(
                        title = "Cortafuegos",
                        sub = "Protección general del router",
                        active = fwMain,
                        enabled = !busy && settings?.firewall?.mainEnabled != null,
                        onToggle = { fwMain = !fwMain; formError = null }
                    )
                    SecurityToggleRow(
                        title = "Filtro de direcciones IP",
                        sub = "Activa la página Filtro IP LAN",
                        active = fwIpFilter,
                        enabled = !busy && settings?.firewall?.ipFilterEnabled != null,
                        onToggle = { fwIpFilter = !fwIpFilter; formError = null }
                    )
                    SecurityToggleRow(
                        title = "Bloquear ping WAN",
                        sub = "El router no responde a ping desde internet " +
                            "(hipótesis sin verificar)",
                        active = fwWanPingBlocked,
                        enabled = !busy && settings?.firewall?.wanPortPingBlocked != null,
                        onToggle = { fwWanPingBlocked = !fwWanPingBlocked; formError = null }
                    )
                    SecurityToggleRow(
                        title = "Filtro de nombres de dominio",
                        sub = "Activa la lista de filtro URL",
                        active = fwUrlFilter,
                        enabled = !busy && settings?.firewall?.urlFilterEnabled != null,
                        onToggle = { fwUrlFilter = !fwUrlFilter; formError = null }
                    )
                    SecurityToggleRow(
                        title = "Filtro MAC",
                        sub = "Aplica la lista del Filtro MAC (la lista no se cambia aquí)",
                        active = fwMacFilter,
                        enabled = !busy && settings?.firewall?.macFilterEnabled != null,
                        onToggle = { fwMacFilter = !fwMacFilter; formError = null }
                    )
                    KvRow(
                        label = "Estado leído",
                        value = when (settings?.firewall?.mainEnabled) {
                            true -> "Encendido"
                            false -> "Apagado"
                            null -> "Sin datos"
                        }
                    )
                    Text(
                        text = "Al aplicar se envían los 5 interruptores con los " +
                            "valores leídos, cambiando solo el tocado: nunca se " +
                            "envían valores por defecto. Con el cortafuegos " +
                            "apagado, los filtros IP, URL y MAC dejan de " +
                            "aplicarse aunque sus listas sigan guardadas.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    CrystalButton(
                        text = "Aplicar cortafuegos",
                        onClick = { confirmApplyFirewall = true },
                        style = ButtonStyle.Primary,
                        // B-F10: sin los 5 interruptores leídos no se
                        // aplica (el diálogo prometería lo que luego
                        // se niega).
                        enabled = !busy && settings?.firewall?.allKnown == true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            SectionHeader(text = "DMZ")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(2)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    SecurityToggleRow(
                        title = "DMZ",
                        sub = "Un equipo expuesto por completo a internet",
                        active = dmzEnabled,
                        enabled = !busy && settings?.dmz?.enabled != null,
                        onToggle = { dmzEnabled = !dmzEnabled; formError = null }
                    )
                    // B-F11: como el cortafuegos y UPnP: sin lectura,
                    // «Sin datos» en vez de parecer apagada.
                    KvRow(
                        label = "Estado leído",
                        value = when (settings?.dmz?.enabled) {
                            true -> "Encendido"
                            false -> "Apagado"
                            null -> "Sin datos"
                        }
                    )
                    FieldLabel("IP del equipo DMZ")
                    CrystalTextField(
                        value = dmzIpText,
                        onValueChange = { dmzIpText = it; formError = null },
                        hint = "192.168.8.101",
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "El equipo DMZ no está protegido por el " +
                            "cortafuegos: todos sus puertos quedan abiertos. " +
                            "Solo para un equipo que lo necesite (p. ej. una " +
                            "consola).",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    CrystalButton(
                        text = "Aplicar DMZ",
                        onClick = { confirmApplyDmz = true },
                        style = ButtonStyle.Primary,
                        // B-F10: sin el estado de la DMZ leído no se aplica.
                        enabled = !busy && settings?.dmz?.status != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            SectionHeader(text = "UPnP")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    SecurityToggleRow(
                        title = "UPnP",
                        sub = "Las aplicaciones abren puertos automáticamente",
                        active = upnpEnabled,
                        enabled = !busy && settings?.upnp?.enabled != null,
                        onToggle = { upnpEnabled = !upnpEnabled; formError = null }
                    )
                    KvRow(
                        label = "Estado leído",
                        value = when (settings?.upnp?.enabled) {
                            true -> "Encendido"
                            false -> "Apagado"
                            null -> "Sin datos"
                        }
                    )
                    CrystalButton(
                        text = "Aplicar UPnP",
                        onClick = { confirmApplyUpnp = true },
                        style = ButtonStyle.Primary,
                        // B-F10: sin el estado de UPnP leído no se aplica.
                        enabled = !busy && settings?.upnp?.status != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            SectionHeader(text = "SIP ALG")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(4)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    SecurityToggleRow(
                        title = "SIP ALG",
                        sub = "Ayuda a las llamadas VoIP detrás del router",
                        active = sipEnabled,
                        enabled = !busy && settings?.sip?.enabled != null,
                        onToggle = { sipEnabled = !sipEnabled; formError = null }
                    )
                    // B-F11: como el cortafuegos y UPnP: sin lectura,
                    // «Sin datos» en vez de parecer apagado.
                    KvRow(
                        label = "Estado leído",
                        value = when (settings?.sip?.enabled) {
                            true -> "Encendido"
                            false -> "Apagado"
                            null -> "Sin datos"
                        }
                    )
                    FieldLabel("Puerto SIP")
                    CrystalTextField(
                        value = sipPortText,
                        onValueChange = { sipPortText = it; formError = null },
                        hint = "5060",
                        keyboardType = KeyboardType.Number,
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "El puerto lo da el proveedor del servicio VoIP. " +
                            "Sin valor por defecto verificado: si el router no " +
                            "trae uno, hay que escribirlo.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    CrystalButton(
                        text = "Aplicar SIP ALG",
                        onClick = { confirmApplySip = true },
                        style = ButtonStyle.Primary,
                        // B-F10: sin el estado de SIP ALG leído no se aplica.
                        enabled = !busy && settings?.sip?.status != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            val urlFilter = settings?.urlFilter
            if (urlFilter != null && urlFilter.parseable) {
                SectionHeader(text = "Filtro URL")
                CrystalCard(
                    compact = true,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(5)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                        if (urlFilter.rules.isEmpty()) {
                            Text(
                                text = "Sin reglas: ninguna URL bloqueada.",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontBody
                            )
                        } else {
                            for (rule in urlFilter.rules) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = rule.url,
                                        color = White,
                                        fontFamily = JetBrainsMono,
                                        fontSize = FontBody,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = when (rule.enabled) {
                                            true -> "On"
                                            false -> "Off"
                                            null -> "—"
                                        },
                                        color = SecondaryText,
                                        fontFamily = Inter,
                                        fontSize = FontBody
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Solo lectura en esta versión: la lista solo " +
                                "actúa si el interruptor «Filtro de nombres de " +
                                "dominio» del cortafuegos está encendido, y su " +
                                "escritura queda pendiente de la sonda en vivo.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                }
            }
            if (settings?.hasReadOnly == true) {
                SectionHeader(text = "Solo lectura")
                CrystalCard(
                    compact = true,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(6)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                        settings?.lanIpFilterCount?.let { count ->
                            KvRow(
                                label = "Filtro IP LAN",
                                value = if (count == 0) "Sin reglas" else "$count reglas"
                            )
                        }
                        settings?.virtualServersCount?.let { count ->
                            KvRow(
                                label = "Servidores virtuales",
                                value = if (count == 0) "Sin reglas" else "$count reglas"
                            )
                        }
                        settings?.specialApplicationsCount?.let { count ->
                            KvRow(
                                label = "Aplicaciones especiales",
                                value = if (count == 0) "Sin reglas" else "$count reglas"
                            )
                        }
                        settings?.natType?.let { nat ->
                            KvRow(label = "NAT", value = nat)
                            Text(
                                text = "El tipo de NAT se muestra tal cual lo devuelve " +
                                    "el router: qué número es Cone y cuál Symmetric " +
                                    "no está verificado.",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontBody
                            )
                        }
                        Text(
                            text = "Estos apartados solo se leen: su escritura no " +
                                "está verificada en ninguna fuente.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                }
            }
            SectionHeader(text = "Relacionado")
            SecurityNavRow(
                title = "Filtro MAC",
                sub = "Quién puede conectarse a la Wi-Fi",
                onClick = onNavigateToMacFilter,
                modifier = Modifier.fillMaxWidth().staggeredEnter(7)
            )
            if (formError != null) {
                Text(
                    text = formError!!,
                    color = Red,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(8)
                )
            }
            CrystalButton(
                text = "Actualizar",
                onClick = ::load,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(8)
            )
        }
    }

    if (confirmApplyFirewall) {
        ConfirmDialog(
            title = "Aplicar el cortafuegos",
            message = when {
                firewallTurningOff -> "El router quedará sin cortafuegos: " +
                    "cualquier equipo de internet podrá intentar entrar a " +
                    "la red local. Los filtros IP, URL y MAC dejarán de " +
                    "aplicarse aunque sus listas sigan guardadas."
                else -> "Se enviarán los 5 interruptores del cortafuegos " +
                    "con los valores elegidos."
            },
            confirmText = "Aplicar",
            onConfirm = { confirmApplyFirewall = false; doApplyFirewall() },
            onDismiss = { confirmApplyFirewall = false },
            confirmDanger = firewallTurningOff
        )
    }
    if (confirmApplyDmz) {
        ConfirmDialog(
            title = "Aplicar la DMZ",
            message = when {
                dmzEnabled && !dmzWasOn -> "El equipo ${dmzIpText.trim()} quedará " +
                    "expuesto por completo a internet: todos los puertos " +
                    "abiertos. Solo para un equipo que lo necesite (p. ej. " +
                    "una consola)."
                dmzEnabled && dmzIpChanged -> "La DMZ pasará al equipo " +
                    "${dmzIpText.trim()}, que quedará expuesto por completo " +
                    "a internet: todos los puertos abiertos."
                dmzEnabled -> "Se volverá a enviar la DMZ con el equipo " +
                    "${dmzIpText.trim()}."
                else -> "La DMZ se apagará: el equipo volverá a estar " +
                    "protegido por el cortafuegos."
            },
            confirmText = "Aplicar",
            onConfirm = { confirmApplyDmz = false; doApplyDmz() },
            onDismiss = { confirmApplyDmz = false },
            confirmDanger = dmzDanger
        )
    }
    if (confirmApplyUpnp) {
        ConfirmDialog(
            title = "Aplicar UPnP",
            message = when {
                upnpTurningOff -> "Las aplicaciones y juegos ya no podrán " +
                    "abrir puertos automáticamente; algunos servicios " +
                    "pueden dejar de funcionar hasta abrir el puerto a mano."
                else -> "Se activará UPnP: las aplicaciones podrán abrir " +
                    "puertos automáticamente."
            },
            confirmText = "Aplicar",
            onConfirm = { confirmApplyUpnp = false; doApplyUpnp() },
            onDismiss = { confirmApplyUpnp = false },
            confirmDanger = false
        )
    }
    if (confirmApplySip) {
        ConfirmDialog(
            title = "Aplicar SIP ALG",
            message = "Se enviarán el estado de SIP ALG y el puerto " +
                "${sipPortText.trim()}. Cambiar el puerto puede cortar las " +
                "llamadas VoIP hasta poner el puerto que usa el operador.",
            confirmText = "Aplicar",
            onConfirm = { confirmApplySip = false; doApplySip() },
            onDismiss = { confirmApplySip = false },
            confirmDanger = false
        )
    }
}
