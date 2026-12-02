package io.github.yaniel375.hua4gmonnueva.data

/**
 * Ajustes DHCP del módem (Fase 1 del proyecto WebUI: Settings ›
 * WLAN › DHCP). huawei-lte-api 2.0.1, api/Dhcp.py (`settings`,
 * `set_settings`).
 *
 * - Lectura: GET `dhcp/settings`. Escritura: POST `dhcp/settings`
 *   en TEXTO PLANO (sin cifrar, como Dial-Up y distinto de
 *   APN/PIN). El POST envía SIEMPRE los diez campos, en este
 *   orden (Dhcp.py:68-132): DhcpIPAddress, DhcpLanNetmask,
 *   DhcpStatus, DhcpStartIPAddress, DhcpEndIPAddress,
 *   DhcpLeaseTime, DnsStatus, PrimaryDns, SecondaryDns,
 *   ShowDnsSetting. Los 0/1 van como Int, nunca Boolean.
 * - La librería construye inicio/fin solo con el último octeto
 *   y su defecto de IP es 192.168.0.1 (NO del E8372): el modelo
 *   Kotlin guarda IPs COMPLETAS, como las devuelve el GET.
 * - La WebUI real envía además `<accessipaddress>` (vacío) y
 *   `<homeurl>hi.link</homeurl>`, que la librería NO manda. Se
 *   desconoce si el firmware los exige: v1 envía solo los 10
 *   campos de la librería; si en vivo falla, la sonda probará
 *   con los 2 campos extra.
 * - Respuesta REAL de un HiLink (VBForums, otro equipo, NO
 *   verificado en el E8372): DhcpIPAddress 192.168.8.1,
 *   DhcpLanNetmask 255.255.255.0, DhcpStatus 1,
 *   DhcpStartIPAddress 192.168.8.100, DhcpEndIPAddress
 *   192.168.8.200, DhcpLeaseTime 86400, DnsStatus 1, PrimaryDns
 *   192.168.8.1, SecondaryDns 192.168.8.1, ShowDnsSetting 0.
 *
 * HIPÓTESIS sin verificar en vivo (H-DH-1…H-DH-10): los valores
 * reales del GET en el E8372 de Yaniel; si el POST acepta los 10
 * campos o exige accessipaddress/homeurl; el formato exacto (IP
 * completa vs último octeto; máscara distinta de /24); el rango
 * válido de DhcpLeaseTime (no se valida máximo inventado); el
 * comportamiento con DhcpStatus=0; la semántica de DnsStatus
 * (probablemente «usar DNS manual»); si con ShowDnsSetting=0 el
 * POST con DNS personalizado se aplica; si `dhcp-host-info`,
 * `dhcp/static-addr-info` y `dhcp/feature-switch` responden o
 * dan 100002.
 *
 * Alcance v1: SOLO `dhcp/settings` GET/POST. NO hay UI para
 * dhcp-host-info, static-addr-info ni feature-switch (origen
 * B310s-22, uso desconocido, sin parser fiable). La página
 * WebUI tampoco muestra lista de clientes ni reservas
 * estáticas.
 *
 * `showDnsSetting` controla si la WebUI muestra el ajuste DNS:
 * se preserva sin tocar, no se muestra en la UI.
 */

/** Ajustes de `dhcp/settings` (todos nullables: el GET puede no traerlos). */
data class DhcpSettings(
    /** IP LAN del router. */
    val ipAddress: String?,
    /** Máscara de la red local. */
    val lanNetmask: String?,
    /** Servidor DHCP encendido (1) o apagado (0). */
    val status: Int?,
    /** Primera IP del rango DHCP (completa). */
    val startIpAddress: String?,
    /** Última IP del rango DHCP (completa). */
    val endIpAddress: String?,
    /** Concesión en segundos; 86400 = 24 h. */
    val leaseTime: Int?,
    /** DNS manual (1/0). Semántica HIPÓTESIS: probablemente «usar DNS manual». */
    val dnsStatus: Int?,
    /** DNS primario manual; vacío = sin DNS manual. */
    val primaryDns: String?,
    /** DNS secundario manual; vacío = sin DNS manual. */
    val secondaryDns: String?,
    /** Controla si la WebUI muestra el ajuste DNS: se preserva, no se muestra. */
    val showDnsSetting: Int?,
    val raw: Map<String, Any?>
) {
    /** Servidor DHCP encendido, o null si no se leyó. */
    val enabled: Boolean? get() = status?.let { it != 0 }

    /** DNS personalizado activo, o null si no se leyó (semántica HIPÓTESIS). */
    val dnsCustom: Boolean? get() = dnsStatus?.let { it != 0 }

    /**
     * POST `dhcp/settings`: los diez campos siempre, en el orden
     * de la librería. Los valores por defecto son los de fábrica
     * del E8372 (NO los de la librería: su defecto de IP es
     * 192.168.0.1). Un DNS null se envía vacío (= sin DNS manual).
     */
    fun toPostMap(): Map<String, Any?> = linkedMapOf<String, Any?>(
        "DhcpIPAddress" to (ipAddress ?: "192.168.8.1"),
        "DhcpLanNetmask" to (lanNetmask ?: "255.255.255.0"),
        "DhcpStatus" to (status ?: 1),
        "DhcpStartIPAddress" to (startIpAddress ?: "192.168.8.100"),
        "DhcpEndIPAddress" to (endIpAddress ?: "192.168.8.200"),
        "DhcpLeaseTime" to (leaseTime ?: 86400),
        "DnsStatus" to (dnsStatus ?: 1),
        "PrimaryDns" to (primaryDns ?: ""),
        "SecondaryDns" to (secondaryDns ?: ""),
        "ShowDnsSetting" to (showDnsSetting ?: 1)
    )
}

/** GET `dhcp/settings` → [DhcpSettings] (tolerante: faltan campos = null). */
fun parseDhcpSettings(response: Map<String, Any?>): DhcpSettings {
    fun s(key: String): String? {
        val value = response[key]?.toString()?.trim().orEmpty()
        return value.ifEmpty { null }
    }
    return DhcpSettings(
        ipAddress = s("DhcpIPAddress"),
        lanNetmask = s("DhcpLanNetmask"),
        status = toInt(response["DhcpStatus"]),
        startIpAddress = s("DhcpStartIPAddress"),
        endIpAddress = s("DhcpEndIPAddress"),
        leaseTime = toInt(response["DhcpLeaseTime"]),
        dnsStatus = toInt(response["DnsStatus"]),
        primaryDns = s("PrimaryDns"),
        secondaryDns = s("SecondaryDns"),
        showDnsSetting = toInt(response["ShowDnsSetting"]),
        raw = response
    )
}
