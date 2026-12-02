package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import io.github.yaniel375.hua4gmonnueva.data.DhcpSettings
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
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
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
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

/** IPv4 válida: 4 octetos 0-255 (sin resolver DNS, a diferencia de InetAddress). */
private fun isValidIpv4(value: String): Boolean {
    val parts = value.trim().split(".")
    if (parts.size != 4) return false
    return parts.all {
        it.isNotEmpty() && it.all { c -> c.isDigit() } && (it.toIntOrNull() ?: -1) in 0..255
    }
}

/** IPv4 → Long para comparar numéricamente por octeto (no lexicográfica). */
private fun ipv4ToLong(value: String): Long? {
    if (!isValidIpv4(value)) return null
    var result = 0L
    for (part in value.trim().split(".")) {
        result = result * 256 + (part.toIntOrNull() ?: return null)
    }
    return result
}

/** Máscara contigua: 32 bits con los unos seguidos de los ceros (p. ej. 255.255.255.0). */
private fun isValidNetmask(value: String): Boolean {
    val n = ipv4ToLong(value) ?: return false
    if (n == 0L) return false
    val inverted = n.inv() and 0xFFFFFFFFL
    return inverted and (inverted + 1) == 0L
}

/** Misma red /24: los tres primeros octetos coinciden (HIPÓTESIS, ver KDoc). */
private fun samePrefix24(ip: String, other: String): Boolean {
    val a = ip.trim().split(".")
    val b = other.trim().split(".")
    return a.size == 4 && b.size == 4 && a.take(3) == b.take(3)
}

/** Concesión en segundos → «24 h», «1 h 30 min», «90 s» (fmtSeconds no hace horas). */
private fun fmtLease(seconds: Int?): String {
    if (seconds == null || seconds < 0) return "—"
    return when {
        seconds < 60 -> "$seconds s"
        seconds < 3600 -> "${seconds / 60} min ${seconds % 60} s"
        seconds % 3600 == 0 -> "${seconds / 3600} h"
        else -> "${seconds / 3600} h ${seconds % 3600 / 60} min"
    }
}

/**
 * DHCP (Fase 1 del proyecto WebUI: Settings › WLAN › DHCP):
 * IP del router, máscara, servidor on/off, rango, concesión y
 * DNS (`dhcp/settings` GET/POST, texto plano).
 *
 * Los ajustes se leen al entrar y se muestran tal cual (sin
 * valores inventados): si el router no trae un campo, se muestra
 * «Sin datos». Cada cambio se confirma por relectura (5 intentos
 * × 2 s, patrón Wi-Fi): si la relectura no llega, NO se finge
 * éxito («Cambio enviado, sin confirmar»).
 *
 * Cambiar la IP del router desconecta la sesión: la relectura
 * contra la IP vieja fallará casi seguro y ese null es esperado,
 * no un error. Al aplicar con la IP cambiada, la app vuelve a
 * Conexión con la IP nueva prellenada ([onIpChanged], patrón
 * Quick Setup). Apagar el DHCP también puede dejar sin acceso:
 * los equipos nuevos no recibirán IP automática.
 *
 * HIPÓTESIS sin verificar en vivo: la semántica de `DnsStatus`
 * (probablemente «usar DNS manual»); si el rango debe estar en
 * la misma red que la IP con máscara /24; si el POST acepta los
 * 10 campos o exige `<accessipaddress>` y `<homeurl>`; el rango
 * válido de la concesión. `ShowDnsSetting` se preserva sin
 * mostrar. La WebUI no muestra lista de clientes ni reservas
 * estáticas, y esta pantalla tampoco.
 *
 * En DEMO los valores son del simulador (IP 192.168.8.1,
 * máscara /24, DHCP encendido, rango .100–.200, concesión
 * 86400 s, DNS sin manual): no son del módem real. En DEMO
 * cambiar la IP no desconecta (no hay sesión real).
 */
@Composable
fun DhcpScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit,
    onIpChanged: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    var settings by remember { mutableStateOf<DhcpSettings?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    // B-F03: el estado del servidor es null hasta leerlo: si el
    // GET no trae `DhcpStatus`, el interruptor queda bloqueado y
    // no se aplica nada (nunca se asume encendido).
    var dhcpEnabled by remember { mutableStateOf<Boolean?>(null) }
    var ipText by remember { mutableStateOf("") }
    var netmaskText by remember { mutableStateOf("") }
    var startIpText by remember { mutableStateOf("") }
    var endIpText by remember { mutableStateOf("") }
    var leaseText by remember { mutableStateOf("") }
    var dnsCustom by remember { mutableStateOf(false) }
    var primaryDnsText by remember { mutableStateOf("") }
    var secondaryDnsText by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    var confirmApply by remember { mutableStateOf(false) }
    var confirmDisable by remember { mutableStateOf(false) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Copia los ajustes leídos a los campos del formulario. */
    fun syncForm(next: DhcpSettings) {
        // B-F03: sin estado leído, null (desconocido), no `true`:
        // asumir encendido re-encendería un DHCP apagado al aplicar.
        dhcpEnabled = next.enabled
        ipText = next.ipAddress ?: ""
        netmaskText = next.lanNetmask ?: ""
        startIpText = next.startIpAddress ?: ""
        endIpText = next.endIpAddress ?: ""
        leaseText = next.leaseTime?.toString() ?: ""
        dnsCustom = next.dnsCustom ?: false
        primaryDnsText = next.primaryDns ?: ""
        secondaryDnsText = next.secondaryDns ?: ""
    }

    fun load() {
        loading = true
        loadError = null
        statusText = "Leyendo los ajustes DHCP…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val read = viewModel.dhcpSettings()
                settings = read
                syncForm(read)
                statusText = "Ajustes DHCP leídos del router."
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
    fun applyLoaded(next: DhcpSettings?) {
        if (next != null) {
            settings = next
            syncForm(next)
        } else {
            statusText = "Cambio enviado, sin confirmar: pulsa «Actualizar» para verlo."
            statusColor = Amber
            toast("Cambio enviado · pulsa Actualizar para confirmarlo")
        }
    }

    /** Apagar pide confirmación explícita; encender va directo. */
    fun toggleDhcp() {
        // B-F03: sin estado leído el interruptor está bloqueado
        // y este toque no llega; si llegara, no se hace nada.
        if (dhcpEnabled == true) {
            confirmDisable = true
        } else if (dhcpEnabled == false) {
            dhcpEnabled = true
            formError = null
        }
    }

    /** Valida y aplica la IP, la máscara, el rango, la concesión y el DNS. */
    fun doApply() {
        if (busy) return
        val base = settings
        // B-F03: el estado es el de la pantalla (null = sin leer).
        val enabled = dhcpEnabled
        val ip = ipText.trim()
        val netmask = netmaskText.trim()
        val startIp = startIpText.trim()
        val endIp = endIpText.trim()
        val lease = leaseText.trim().toIntOrNull()
        val primaryDns = primaryDnsText.trim()
        val secondaryDns = secondaryDnsText.trim()
        val startLast = startIp.split(".").lastOrNull()?.toIntOrNull()
        val endLast = endIp.split(".").lastOrNull()?.toIntOrNull()
        val error = when {
            base == null -> "Primero hay que leer los ajustes DHCP del router."
            // B-F03: sin estado leído no se aplica: el POST
            // llevaría un estado inventado.
            enabled == null -> "El estado del servidor DHCP no se pudo leer: " +
                "pulsa «Actualizar» antes de aplicar."
            !isValidIpv4(ip) -> "La IP del router no es una IPv4 válida (p. ej. 192.168.8.1)."
            !isValidNetmask(netmask) ->
                "La máscara no es válida: usa una máscara contigua (p. ej. 255.255.255.0)."
            !isValidIpv4(startIp) -> "La IP inicial del rango no es una IPv4 válida."
            !isValidIpv4(endIp) -> "La IP final del rango no es una IPv4 válida."
            startIp == ip || endIp == ip -> "El rango no puede incluir la IP del router."
            startLast !in 1..254 -> "La IP inicial debe terminar en un octeto entre 1 y 254."
            endLast !in 1..254 -> "La IP final debe terminar en un octeto entre 1 y 254."
            (ipv4ToLong(startIp) ?: 0L) >= (ipv4ToLong(endIp) ?: 0L) ->
                "La IP inicial debe ser menor que la final."
            netmask == "255.255.255.0" &&
                (!samePrefix24(ip, startIp) || !samePrefix24(ip, endIp)) ->
                "Con máscara 255.255.255.0, el rango debe estar en la misma red " +
                    "que la IP del router (hipótesis sin verificar)."
            lease == null || lease < 0 ->
                "La concesión debe ser un número de segundos (0 o más)."
            dnsCustom && primaryDns.isEmpty() && base?.dnsCustom != true ->
                "Con DNS personalizado, escribe al menos el DNS primario."
            dnsCustom && primaryDns.isNotEmpty() && !isValidIpv4(primaryDns) ->
                "El DNS primario no es una IPv4 válida."
            dnsCustom && secondaryDns.isNotEmpty() && !isValidIpv4(secondaryDns) ->
                "El DNS secundario no es una IPv4 válida."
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
        val ipChanged = ip != base!!.ipAddress
        val next = base!!.copy(
            ipAddress = ip,
            lanNetmask = netmask,
            status = if (enabled == true) 1 else 0,
            startIpAddress = startIp,
            endIpAddress = endIp,
            leaseTime = lease!!,
            dnsStatus = if (dnsCustom) 1 else 0,
            primaryDns = primaryDns.ifEmpty { null },
            secondaryDns = secondaryDns.ifEmpty { null }
        )
        scope.launch {
            try {
                val result = viewModel.setDhcpSettings(next)
                if (ipChanged) {
                    // La IP cambió: la relectura contra la IP vieja
                    // fallará casi seguro y ese null es esperado.
                    if (result != null) {
                        applyLoaded(result)
                    } else {
                        statusText = "Cambio enviado: la IP del router cambió a $ip y " +
                            "la sesión actual se perdió (esperado)."
                        statusColor = Amber
                    }
                    if (!isDemo) {
                        onIpChanged(ip)
                        return@launch
                    }
                    if (result != null) {
                        statusText = "Ajustes DHCP aplicados (IP $ip)."
                        statusColor = Emerald
                        toast("Ajustes DHCP aplicados")
                    }
                } else {
                    applyLoaded(result)
                    if (result != null) {
                        statusText = "Ajustes DHCP aplicados."
                        statusColor = Emerald
                        toast("Ajustes DHCP aplicados")
                    }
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

    // Qué cambia respecto a lo leído: decide el diálogo de confirmación.
    val loaded = settings
    val ipChanged = loaded != null && ipText.trim().isNotEmpty() &&
        ipText.trim() != loaded.ipAddress
    val rangeChanged = loaded != null &&
        (startIpText.trim() != loaded.startIpAddress ||
            endIpText.trim() != loaded.endIpAddress)
    val disabling = loaded?.enabled == true && dhcpEnabled == false
    val applyDanger = ipChanged || rangeChanged || disabling

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = { if (!busy) onBack() })
                ScreenTitle(
                    text = "DHCP",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "IP del router, rango y DNS",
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
                    text = "Leyendo los ajustes DHCP…",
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
                    text = "Sin verificar en vivo: el significado de «DNS " +
                        "personalizado» y si el rango debe estar en la misma " +
                        "red que la IP son hipótesis. Cambiar la IP del router " +
                        "o apagar el DHCP puede dejarte sin acceso: habrá que " +
                        "volver a conectarse a la nueva dirección o poner una " +
                        "IP manual en el teléfono.",
                    color = Amber,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
            SectionHeader(text = "Servidor DHCP")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Servidor DHCP",
                                color = White,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontBody
                            )
                            Text(
                                text = when (dhcpEnabled) {
                                    true -> "Encendido · reparte IPs automáticamente"
                                    false -> "Apagado · sin IPs automáticas"
                                    null -> "Sin datos · no se pudo leer el estado"
                                },
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontHeaderSubtitle
                            )
                        }
                        ToggleSwitch(
                            active = dhcpEnabled == true,
                            onToggle = ::toggleDhcp,
                            // B-F03: sin estado leído, bloqueado.
                            enabled = !busy && dhcpEnabled != null
                        )
                    }
                    KvRow(
                        label = "Estado",
                        value = when (settings?.enabled) {
                            true -> "Encendido"
                            false -> "Apagado"
                            null -> "Sin datos"
                        }
                    )
                    if (dhcpEnabled == false) {
                        Text(
                            text = "Apagado: los equipos nuevos no recibirán IP " +
                                "automática; los que ya están conectados seguirán " +
                                "hasta que caduque su concesión.",
                            color = Amber,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                }
            }
            SectionHeader(text = "Red local")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(2)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    FieldLabel("IP del router")
                    CrystalTextField(
                        value = ipText,
                        onValueChange = { ipText = it; formError = null },
                        hint = "192.168.8.1",
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("Máscara de red")
                    CrystalTextField(
                        value = netmaskText,
                        onValueChange = { netmaskText = it; formError = null },
                        hint = "255.255.255.0",
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "La IP del router es la puerta de enlace de la " +
                            "red: cambiarla desconecta la sesión actual.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
            SectionHeader(text = "Rango de direcciones")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    FieldLabel("IP inicial")
                    CrystalTextField(
                        value = startIpText,
                        onValueChange = { startIpText = it; formError = null },
                        hint = "192.168.8.100",
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("IP final")
                    CrystalTextField(
                        value = endIpText,
                        onValueChange = { endIpText = it; formError = null },
                        hint = "192.168.8.200",
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "La WebUI solo deja cambiar el último octeto; " +
                            "aquí van las IPs completas.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
            SectionHeader(text = "Concesión y DNS")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(4)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    FieldLabel("Concesión (segundos)")
                    CrystalTextField(
                        value = leaseText,
                        onValueChange = { leaseText = it; formError = null },
                        hint = "86400",
                        keyboardType = KeyboardType.Number,
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    leaseText.trim().toIntOrNull()?.takeIf { it >= 0 }?.let { lease ->
                        Text(
                            text = "Concesión actual: ${fmtLease(lease)}.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DNS personalizado",
                                color = White,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontBody
                            )
                            Text(
                                text = "Usar DNS manual en vez de los del router " +
                                    "(hipótesis sin verificar)",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontHeaderSubtitle
                            )
                        }
                        ToggleSwitch(
                            active = dnsCustom,
                            onToggle = { dnsCustom = !dnsCustom; formError = null },
                            enabled = !busy
                        )
                    }
                    FieldLabel("DNS primario (opcional)")
                    CrystalTextField(
                        value = primaryDnsText,
                        onValueChange = { primaryDnsText = it; formError = null },
                        hint = "192.168.8.1",
                        fontFamily = JetBrainsMono,
                        enabled = !busy && dnsCustom,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("DNS secundario (opcional)")
                    CrystalTextField(
                        value = secondaryDnsText,
                        onValueChange = { secondaryDnsText = it; formError = null },
                        hint = "192.168.8.1",
                        fontFamily = JetBrainsMono,
                        enabled = !busy && dnsCustom,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (formError != null) {
                Text(
                    text = formError!!,
                    color = Red,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(5)
                )
            }
            CrystalButton(
                text = "Aplicar",
                onClick = { confirmApply = true },
                style = ButtonStyle.Primary,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(5)
            )
            CrystalButton(
                text = "Actualizar",
                onClick = ::load,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(6)
            )
        }
    }

    if (confirmDisable) {
        ConfirmDialog(
            title = "Apagar el servidor DHCP",
            message = "Los equipos nuevos no recibirán IP automática; los " +
                "que ya están conectados seguirán hasta que caduque su " +
                "concesión. Sin DHCP, un equipo sin IP fija no podrá " +
                "entrar al router.",
            confirmText = "Apagar",
            onConfirm = { confirmDisable = false; dhcpEnabled = false; formError = null },
            onDismiss = { confirmDisable = false },
            confirmDanger = true
        )
    }
    if (confirmApply) {
        ConfirmDialog(
            title = "Aplicar los ajustes DHCP",
            message = when {
                ipChanged -> "La IP del router cambiará a ${ipText.trim()}: se " +
                    "desconectarán todos los equipos y habrá que volver a " +
                    "conectarse a la nueva dirección; los equipos recibirán " +
                    "IPs nuevas."
                disabling -> "El servidor DHCP se apagará: los equipos nuevos " +
                    "no recibirán IP automática; los que ya están conectados " +
                    "seguirán hasta que caduque su concesión."
                rangeChanged -> "El rango DHCP cambiará: los equipos recibirán " +
                    "IPs nuevas al renovar su concesión."
                else -> "Se enviarán al router la concesión y los ajustes DNS."
            },
            confirmText = "Aplicar",
            onConfirm = { confirmApply = false; doApply() },
            onDismiss = { confirmApply = false },
            confirmDanger = applyDanger
        )
    }
}
