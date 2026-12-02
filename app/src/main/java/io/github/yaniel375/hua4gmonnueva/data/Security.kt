package io.github.yaniel375.hua4gmonnueva.data

/**
 * Seguridad del módem (Fase 1 del proyecto WebUI: Settings ›
 * Security). huawei-lte-api 2.0.1, api/Security.py
 * (`get_firewall_switch`, `set_firewall_switch`, `dmz`,
 * `set_dmz`, `upnp`, `set_upnp`, `sip`, `set_sip`,
 * `url_filter`, `set_url_filter`, `lan_ip_filter`,
 * `virtual_servers`, `special_applications`, `nat`).
 *
 * - Todos los POST van en TEXTO PLANO (sin cifrar): la
 *   librería usa `post_set` sin `is_encrypted` para todo
 *   `Security`, a diferencia de APN/PIN (cifrado).
 * - Los 0/1 van como Int, nunca Boolean (`buildRequestXml`
 *   serializa con `toString()`).
 * - El POST del cortafuegos envía SIEMPRE los 5 campos, en
 *   este orden (Security.py:26-30): FirewallMainSwitch,
 *   FirewallIPFilterSwitch, FirewallWanPortPingSwitch,
 *   firewallurlfilterswitch, firewallmacfilterswitch (ojo: los
 *   dos últimos van en minúsculas). No existe endpoint de un
 *   solo interruptor: la pantalla hace read-modify-write
 *   (lee el GET y reenvía los 5 valores leídos cambiando solo
 *   el tocado; jamás los defaults de la librería).
 *
 * HIPÓTESIS sin verificar en vivo (H-SEG-1…H-SEG-10, informe
 * `hidden_files/investigacion-seguridad-endpoints.md`):
 * - H-SEG-1: el GET de `security/firewall-switch` devuelve los
 *   mismos 5 nombres de campo que el POST, incluidas las
 *   minúsculas `firewallurlfilterswitch` y
 *   `firewallmacfilterswitch`.
 * - H-SEG-2: `FirewallWanPortPingSwitch = 1` significa ping WAN
 *   DESACTIVADO (bloqueado): la casilla de la WebUI se llama
 *   «Disable WAN port ping» y el default de la librería es 1.
 * - H-SEG-3: al desactivar la DMZ (`DmzStatus = 0`) hay que
 *   seguir enviando `DmzIPAddress` (con la última IP conocida,
 *   nunca vacía sin probar): la firma `set_dmz` exige ambos.
 * - H-SEG-4: no hay puerto SIP por defecto verificable; el
 *   valor a mostrar/editar es el que devuelva el GET. 5060 es
 *   el puerto estándar SIP, pero NO consta para el E8372h-153
 *   y no se asume: si el GET no trae puerto, la pantalla pide
 *   escribirlo al aplicar.
 * - H-SEG-5: el POST de `security/url-filter` y
 *   `security/white-url-filter` es el GET reenviado íntegro
 *   con los cambios (round-trip: «same structure as
 *   `url_filter` return value»), pero los nombres de etiquetas
 *   XML se desconocen (envoltorio de lista, campo de dominio,
 *   campo de estado). POR ESO EL FILTRO URL ES SOLO LECTURA
 *   EN v1: no se implementa su POST hasta la sonda en vivo.
 * - H-SEG-6: el menú Security del E8372h-153 contiene las
 *   mismas subpáginas que la ayuda del B618 (Firewall, LAN IP
 *   Filter, Virtual Server, Special Applications, DMZ, SIP
 *   ALG, UPnP, NAT, Domain Name Filter, MAC Filter).
 * - H-SEG-7: `ntwk/lan_upnp_portmapping` devuelve la tabla de
 *   mapeos UPnP activos (fuera de v1: solo sonda).
 * - H-SEG-8: la página NAT existe con la elección
 *   Cone/Symmetric (fuera de v1: solo lectura del valor crudo).
 * - H-SEG-9: cambiar un solo interruptor del cortafuegos
 *   exige reenviar los 5 con sus valores actuales (lectura
 *   previa obligatoria).
 * - H-SEG-10: con el cortafuegos maestro apagado, los filtros
 *   IP/URL/MAC dejan de aplicarse aunque sus listas sigan
 *   guardadas (ayuda B618: «Other parameters are available
 *   only if you select Enable firewall»).
 *
 * Alcance v1: CON ESCRITURA cortafuegos, DMZ, UPnP y SIP ALG;
 * SOLO LECTURA filtro URL (lista si el GET se puede parsear;
 * si no, sección oculta), filtro IP LAN, servidores virtuales,
 * aplicaciones especiales y NAT (conteos visibles; fila oculta
 * si el firmware da 100002). FUERA: Filtro MAC (ya existe, no
 * se duplica), `bridgemode`, `feature-switch`, `acl(s)`,
 * `ntwk/lan_upnp_portmapping`, DDNS y el filtro URL blanco
 * (v2).
 */

/** Los 5 interruptores de `security/firewall-switch` (todos nullables: el GET puede no traerlos). */
data class FirewallSwitchSettings(
    /** Interruptor maestro del cortafuegos (1 = encendido). */
    val firewallMainSwitch: Int?,
    /** Habilita la función de filtro IP (página LAN IP Filter). */
    val firewallIpFilterSwitch: Int?,
    /**
     * 1 = ping WAN bloqueado (HIPÓTESIS H-SEG-2: la casilla se
     * llama «Disable WAN port ping»).
     */
    val firewallWanPortPingSwitch: Int?,
    /** Habilita el filtro URL (lista de `security/url-filter`). */
    val firewallUrlFilterSwitch: Int?,
    /** Habilita la aplicación del filtro MAC (la lista vive en `wlan/multi-macfilter-settings`). */
    val firewallMacFilterSwitch: Int?,
    val raw: Map<String, Any?>
) {
    /** Cortafuegos maestro encendido, o null si no se leyó. */
    val mainEnabled: Boolean? get() = firewallMainSwitch?.let { it != 0 }

    /** Filtro IP habilitado, o null si no se leyó. */
    val ipFilterEnabled: Boolean? get() = firewallIpFilterSwitch?.let { it != 0 }

    /** Ping WAN bloqueado, o null si no se leyó (hipótesis H-SEG-2). */
    val wanPortPingBlocked: Boolean? get() = firewallWanPortPingSwitch?.let { it != 0 }

    /** Filtro URL habilitado, o null si no se leyó. */
    val urlFilterEnabled: Boolean? get() = firewallUrlFilterSwitch?.let { it != 0 }

    /** Filtro MAC aplicado, o null si no se leyó. */
    val macFilterEnabled: Boolean? get() = firewallMacFilterSwitch?.let { it != 0 }

    /**
     * Los 5 interruptores se leyeron: sin esto no se puede
     * aplicar (read-modify-write, H-SEG-9).
     */
    val allKnown: Boolean
        get() = firewallMainSwitch != null && firewallIpFilterSwitch != null &&
            firewallWanPortPingSwitch != null && firewallUrlFilterSwitch != null &&
            firewallMacFilterSwitch != null

    /**
     * POST `security/firewall-switch`: los 5 campos siempre, en
     * el orden de la librería (los dos últimos en minúscula).
     * Los valores por defecto son los DE LA LIBRERÍA, no del
     * router: la pantalla solo aplica cuando los 5 se leyeron
     * ([allKnown]), así que estos valores nunca se postean.
     */
    fun toPostMap(): Map<String, Any?> = linkedMapOf<String, Any?>(
        "FirewallMainSwitch" to (firewallMainSwitch ?: 1),
        "FirewallIPFilterSwitch" to (firewallIpFilterSwitch ?: 0),
        "FirewallWanPortPingSwitch" to (firewallWanPortPingSwitch ?: 1),
        "firewallurlfilterswitch" to (firewallUrlFilterSwitch ?: 0),
        "firewallmacfilterswitch" to (firewallMacFilterSwitch ?: 0)
    )
}

/** GET `security/firewall-switch` → [FirewallSwitchSettings] (tolerante: faltan campos = null). */
fun parseFirewallSwitch(response: Map<String, Any?>): FirewallSwitchSettings {
    // H-SEG-1: el GET podría devolver las variantes PascalCase
    // (`FirewallUrlFilterSwitch`) en vez de las minúsculas del
    // POST: se aceptan ambas y manda la minúscula (la que usa el
    // POST de la librería).
    return FirewallSwitchSettings(
        firewallMainSwitch = toInt(response["FirewallMainSwitch"]),
        firewallIpFilterSwitch = toInt(response["FirewallIPFilterSwitch"]),
        firewallWanPortPingSwitch = toInt(response["FirewallWanPortPingSwitch"]),
        firewallUrlFilterSwitch = toInt(
            response["firewallurlfilterswitch"] ?: response["FirewallUrlFilterSwitch"]
        ),
        firewallMacFilterSwitch = toInt(
            response["firewallmacfilterswitch"] ?: response["FirewallMacFilterSwitch"]
        ),
        raw = response
    )
}

/** DMZ de `security/dmz` (todos nullables: el GET puede no traerlos). */
data class DmzSettings(
    /** DMZ activada (1) o desactivada (0). */
    val status: Int?,
    /** IP del único host DMZ (IPv4 LAN, p. ej. 192.168.8.101). */
    val ipAddress: String?,
    val raw: Map<String, Any?>
) {
    /** DMZ activada, o null si no se leyó. */
    val enabled: Boolean? get() = status?.let { it != 0 }

    /**
     * POST `security/dmz`: `DmzStatus` + `DmzIPAddress`, en
     * este orden (misma carga que `Security.set_dmz`). Al
     * desactivar se sigue enviando la última IP conocida
     * (hipótesis H-SEG-3): la pantalla nunca envía vacío sin
     * haber leído antes una IP.
     */
    fun toPostMap(): Map<String, Any?> = linkedMapOf<String, Any?>(
        "DmzStatus" to (status ?: 0),
        "DmzIPAddress" to (ipAddress ?: "")
    )
}

/** GET `security/dmz` → [DmzSettings] (tolerante: faltan campos = null). */
fun parseDmz(response: Map<String, Any?>): DmzSettings {
    fun s(key: String): String? {
        val value = response[key]?.toString()?.trim().orEmpty()
        return value.ifEmpty { null }
    }
    return DmzSettings(
        status = toInt(response["DmzStatus"]),
        ipAddress = s("DmzIPAddress"),
        raw = response
    )
}

/** UPnP de `security/upnp` (todos nullables: el GET puede no traerlo). */
data class UpnpSettings(
    /** UPnP activado (1) o desactivado (0). */
    val status: Int?,
    val raw: Map<String, Any?>
) {
    /** UPnP activado, o null si no se leyó. */
    val enabled: Boolean? get() = status?.let { it != 0 }

    /** POST `security/upnp`: `UpnpStatus`, único campo (misma carga que `Security.set_upnp`). */
    fun toPostMap(): Map<String, Any?> = linkedMapOf<String, Any?>(
        "UpnpStatus" to (status ?: 0)
    )
}

/** GET `security/upnp` → [UpnpSettings] (tolerante: falta el campo = null). */
fun parseUpnp(response: Map<String, Any?>): UpnpSettings =
    UpnpSettings(
        status = toInt(response["UpnpStatus"]),
        raw = response
    )

/** SIP ALG de `security/sip` (todos nullables: el GET puede no traerlos). */
data class SipSettings(
    /** SIP ALG activado (1) o desactivado (0). */
    val status: Int?,
    /**
     * Puerto SIP. Sin valor por defecto verificado (hipótesis
     * H-SEG-4): es el que devuelva el GET; si no trae ninguno,
     * la pantalla pide escribirlo al aplicar.
     */
    val port: Int?,
    val raw: Map<String, Any?>
) {
    /** SIP ALG activado, o null si no se leyó. */
    val enabled: Boolean? get() = status?.let { it != 0 }

    /**
     * POST `security/sip`: `SipStatus` + `SipPort`, en este
     * orden (misma carga que `Security.set_sip`). El 0 de
     * reserva NO es un puerto válido: la pantalla exige un
     * puerto 1..65535 antes de aplicar, así que nunca se postea.
     */
    fun toPostMap(): Map<String, Any?> = linkedMapOf<String, Any?>(
        "SipStatus" to (status ?: 0),
        "SipPort" to (port ?: 0)
    )
}

/** GET `security/sip` → [SipSettings] (tolerante: faltan campos = null). */
fun parseSip(response: Map<String, Any?>): SipSettings =
    SipSettings(
        status = toInt(response["SipStatus"]),
        port = toInt(response["SipPort"]),
        raw = response
    )

/** Una entrada de la lista negra de filtro URL (`security/url-filter`). */
data class UrlFilterRule(
    /** Nombre de dominio (texto libre, tal como lo trae el GET). */
    val url: String,
    /** Estado On/Off de la entrada, o null si el GET no lo trae. */
    val enabled: Boolean?
)

/**
 * Lista negra de filtro URL (`security/url-filter`, SOLO
 * LECTURA en v1). La estructura del GET no está documentada en
 * ninguna fuente (hipótesis H-SEG-5): el parser busca cualquier
 * lista de cadenas o de mapas con una clave que contenga «url»
 * y, si la hay, el estado en una clave con «status» o
 * «enable». `parseable = false` significa que el GET no trajo
 * ninguna lista reconocible: la sección se oculta y la
 * escritura queda pendiente de la sonda en vivo.
 */
data class UrlFilterSettings(
    val rules: List<UrlFilterRule>,
    val parseable: Boolean,
    val raw: Map<String, Any?>
)

/** GET `security/url-filter` → [UrlFilterSettings] (tolerante: sin lista reconocible = no parseable). */
fun parseUrlFilter(response: Map<String, Any?>): UrlFilterSettings {
    val rules = mutableListOf<UrlFilterRule>()
    var foundList = false
    fun walk(value: Any?) {
        when (value) {
            is List<*> -> {
                foundList = true
                for (item in value) {
                    when (item) {
                        is String -> {
                            val url = item.trim()
                            if (url.isNotEmpty()) {
                                val rule = UrlFilterRule(url, null)
                                if (rule !in rules) rules.add(rule)
                            }
                        }
                        is Map<*, *> -> {
                            val url = item.entries.firstOrNull { (key, _) ->
                                key.toString().contains("url", ignoreCase = true)
                            }?.value?.toString()?.trim().orEmpty()
                            if (url.isNotEmpty()) {
                                val enabled = item.entries.firstOrNull { (key, _) ->
                                    val k = key.toString()
                                    k.contains("status", ignoreCase = true) ||
                                        k.contains("enable", ignoreCase = true)
                                }?.value?.let { toInt(it)?.let { n -> n != 0 } }
                                val rule = UrlFilterRule(url, enabled)
                                if (rule !in rules) rules.add(rule)
                            }
                        }
                    }
                }
            }
            is Map<*, *> -> value.values.forEach(::walk)
        }
    }
    response.values.forEach(::walk)
    return UrlFilterSettings(rules = rules, parseable = foundList, raw = response)
}

/**
 * Conteo tolerante de reglas de una respuesta de solo lectura
 * (filtro IP LAN, servidores virtuales, aplicaciones
 * especiales): el tamaño de la primera lista de mapas o
 * cadenas que aparezca en la respuesta, o null si no hay
 * ninguna lista (estructura no reconocida: la fila se oculta,
 * nunca se inventa un conteo).
 */
fun countRules(response: Map<String, Any?>): Int? {
    var count: Int? = null
    fun walk(value: Any?) {
        if (count != null) return
        when (value) {
            is List<*> -> {
                val items = value.filter { it is Map<*, *> || it is String }
                if (items.isNotEmpty()) count = items.size
                else if (value.isEmpty()) count = 0
            }
            is Map<*, *> -> value.values.forEach(::walk)
        }
    }
    response.values.forEach(::walk)
    return count
}

/**
 * GET `security/nat` → valor crudo de `NATType`, o null si no
 * se reconoce la estructura. Qué número es Cone y cuál
 * Symmetric no está verificado (discrepancia D-SEG-2: DeepWiki
 * dice 0=disabled/1=enabled, la ayuda Huawei ofrece
 * Cone/Symmetric sin «disabled»): se muestra el valor tal
 * cual, sin traducirlo.
 */
fun parseNatType(response: Map<String, Any?>): String? {
    for ((key, value) in response) {
        if (key.contains("nat", ignoreCase = true)) {
            val text = value?.toString()?.trim().orEmpty()
            if (text.isNotEmpty()) return text
        }
    }
    return null
}

/**
 * Ajustes de seguridad agregados (como `WifiSettings`): los 4
 * con escritura + el filtro URL y los 4 de solo lectura. Los
 * conteos en null significan «el GET falló (100002 u otro)»:
 * la fila se oculta. El filtro URL en null significa «el GET
 * falló»: la sección se oculta.
 */
data class SecuritySettings(
    val firewall: FirewallSwitchSettings?,
    val dmz: DmzSettings?,
    val upnp: UpnpSettings?,
    val sip: SipSettings?,
    val urlFilter: UrlFilterSettings?,
    val lanIpFilterCount: Int?,
    val virtualServersCount: Int?,
    val specialApplicationsCount: Int?,
    val natType: String?
) {
    /** Al menos una fila de solo lectura tiene algo que mostrar. */
    val hasReadOnly: Boolean
        get() = lanIpFilterCount != null || virtualServersCount != null ||
            specialApplicationsCount != null || natType != null
}
