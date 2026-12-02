package io.github.yaniel375.hua4gmonnueva.data

/**
 * Dispositivos conectados a la Wi-Fi del módem y bloqueo por filtro
 * MAC (HiLink, huawei-lte-api 2.0.1: api/WLan.py).
 *
 * - Lista: GET `wlan/host-list` → Hosts.Host[] (nombre, MAC, IP).
 *   Los nombres de campo varían según el firmware, así que se
 *   prueban varias claves conocidas.
 * - Bloqueo: GET/POST `wlan/multi-macfilter-settings` (lista negra,
 *   WifiMacFilterStatus 2). Bloquear = añadir la MAC a la lista;
 *   desbloquear = quitarla. La escritura es read-modify-write para
 *   no perder los demás equipos de la lista.
 *
 * El módem NO entrega el consumo por dispositivo (host-list no trae
 * tráfico y traffic-statistics son totales del mes): en modo real el
 * consumo queda en null y la tarjeta muestra «No disponible», nunca
 * se inventa. En modo DEMO el simulador sí trae valores de muestra
 * (como el resto de los datos demo de la app).
 */

/** Un equipo conectado a la Wi-Fi del router. */
data class ConnectedDevice(
    /** Nombre que anuncia el equipo (o la MAC si no anuncia nombre). */
    val name: String,
    /** Dirección IP en la red del router. */
    val ip: String,
    /** Dirección MAC (normalizada, AA:BB:CC:DD:EE:FF). */
    val mac: String,
    /** true si el equipo está bloqueado por el filtro MAC: en la
     * lista negra (modo 2) o FUERA de la lista blanca (modo 1). */
    val blocked: Boolean = false,
    /** Consumo del mes en bytes; null si el módem no lo entrega. */
    val monthBytes: Long? = null
)

/** MAC a formato AA:BB:CC:DD:EE:FF (mayúsculas, con dos puntos). */
fun normalizeMac(mac: String): String {
    val hex = mac.filter { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }.uppercase()
    if (hex.length != 12) return mac.trim().uppercase()
    return hex.chunked(2).joinToString(":")
}

/** Respuesta de `wlan/host-list` → equipos conectados. */
fun parseHostList(response: Map<String, Any?>): List<ConnectedDevice> {
    val hosts = (response["Hosts"] as? Map<*, *>)?.get("Host") ?: return emptyList()
    val items: List<Any?> = when (hosts) {
        is List<*> -> hosts
        else -> listOf(hosts)
    }
    return items.mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        val mac = normalizeMac(
            firstPresent(m, listOf("WifiHostMac", "MacAddress", "MAC"))?.toString().orEmpty()
        )
        if (mac.isEmpty()) return@mapNotNull null
        ConnectedDevice(
            name = firstPresent(m, listOf("WifiHostName", "HostName", "Name"))
                ?.toString().orEmpty().ifEmpty { mac },
            ip = firstPresent(m, listOf("WifiHostIp", "IpAddress", "IP"))
                ?.toString().orEmpty(),
            mac = mac,
            // Solo el simulador DEMO envía MonthBytes; el módem real
            // no entrega consumo por dispositivo (queda en null).
            monthBytes = toLong(m["MonthBytes"])
        )
    }
}

/** Ajustes del filtro MAC del módem (lista negra = estado 2). */
data class MacFilterSettings(
    /** WifiMacFilterStatus: 0 = apagado, 1 = lista blanca, 2 = lista negra. */
    val status: String = "0",
    /** (MAC, nombre) de la lista, en el orden del módem. */
    val entries: List<Pair<String, String>> = emptyList()
)

/**
 * Respuesta de `wlan/multi-macfilter-settings` → ajustes. La
 * respuesta trae Ssids.Ssid[] (o un único mapa) con Index,
 * WifiMacFilterStatus y WifiMacFilterMac{i}/wifihostname{i}.
 */
fun parseMacFilterSettings(response: Map<String, Any?>): MacFilterSettings {
    val ssids = (response["Ssids"] as? Map<*, *>)?.get("Ssid") ?: return MacFilterSettings()
    val items: List<Any?> = when (ssids) {
        is List<*> -> ssids
        else -> listOf(ssids)
    }
    val ssid = items.firstOrNull() as? Map<*, *> ?: return MacFilterSettings()
    val status = ssid["WifiMacFilterStatus"]?.toString()?.trim().orEmpty().ifEmpty { "0" }
    val entries = mutableListOf<Pair<String, String>>()
    for (i in 0..31) {
        val mac = ssid["WifiMacFilterMac$i"]?.toString().orEmpty()
        if (mac.isBlank()) continue
        val name = ssid["wifihostname$i"]?.toString().orEmpty()
        entries.add(normalizeMac(mac) to name)
    }
    return MacFilterSettings(status = status, entries = entries)
}

/** Ajustes → mapa para POST `wlan/multi-macfilter-settings`. */
fun buildMacFilterSettings(status: String, entries: List<Pair<String, String>>): Map<String, Any?> {
    val ssid = linkedMapOf<String, Any?>(
        "Index" to "0",
        "WifiMacFilterStatus" to status
    )
    entries.forEachIndexed { i, (mac, name) ->
        ssid["WifiMacFilterMac$i"] = mac
        ssid["wifihostname$i"] = name
    }
    return mapOf("Ssids" to mapOf("Ssid" to listOf(ssid)))
}

/**
 * Marca como bloqueados los equipos que el filtro MAC deja sin
 * Wi-Fi útil (B-F01, residuo de M-01: antes solo se marcaba en
 * lista negra y un equipo fuera de la lista blanca se mostraba
 * como no bloqueado, con el toggle en rojo y sin atenuar):
 * - Lista negra (2): bloqueado = dentro de la lista.
 * - Lista blanca (1): bloqueado = FUERA de la lista (el router
 *   no le da Wi-Fi útil aunque esté conectado).
 * - Apagado (0) u otro modo: sin marcar (no hay bloqueo).
 * El toggle y el contador de bloqueados leen este mismo campo
 * (`device.blocked`, HomeScreen), así que quedan coherentes.
 */
fun markBlocked(
    devices: List<ConnectedDevice>,
    settings: MacFilterSettings
): List<ConnectedDevice> {
    if (settings.status != "2" && settings.status != "1") return devices
    val listedMacs = settings.entries.map { normalizeMac(it.first) }.toSet()
    return devices.map { device ->
        val listed = normalizeMac(device.mac) in listedMacs
        val blocked = if (settings.status == "1") !listed else listed
        if (blocked) device.copy(blocked = true) else device
    }
}
