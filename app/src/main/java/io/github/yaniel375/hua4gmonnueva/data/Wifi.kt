package io.github.yaniel375.hua4gmonnueva.data

/**
 * Ajustes Wi-Fi del módem (HiLink, huawei-lte-api 2.0.1: api/WLan.py,
 * enums/wlan.py).
 *
 * - Red: GET/POST `wlan/basic-settings` (WifiSsid, WifiHide) y
 *   GET/POST `wlan/multi-basic-settings` (Ssids/Ssid[] con
 *   WifiEnable: encender/apagar la red es read-modify-write sobre
 *   esa lista, como hace la librería en `wifi_network_switch`).
 * - Seguridad: GET/POST `wlan/security-settings` (WifiAuthmode,
 *   WifiWpaencryptionmodes, WifiBasicencryptionmodes, WifiWepKey1,
 *   WifiWpapsk). La escritura es read-modify-write: solo cambian
 *   el modo, el cifrado y la clave; la clave WEP y el modo básico
 *   se reenvían tal como se leyeron.
 * - Avanzado: GET/POST `wlan/handover-setting` (Handover 0 =
 *   preferir 3G, 2 = preferir Wi-Fi). La red de invitados sale de
 *   multi-basic (`wifiisguestnetwork`): solo se muestra si el
 *   router trae una.
 *
 * Lo que NO se ofrece: el canal Wi-Fi. `wlan/wififrequence` solo
 * existe por ingeniería inversa del firmware B310s-22 y la propia
 * librería dice «probably not implemented by Huawei»; basic-settings
 * tampoco trae ningún campo de canal. Y `wlan/wifi-dataswitch`
 * solo consta en la lista de Huawei-Router-Tool sin ejemplo de
 * llamada: no se usa.
 *
 * Los POST de basic/security/multi-basic llevan WifiRestart = 1
 * (la librería lo usa así en security y en multi-basic): al
 * aplicar, la Wi-Fi se reinicia y el teléfono se desconecta; la
 * confirmación por relectura lo tiene en cuenta (ver
 * [RouterSession.setWifiBasic]).
 */

/** Modos de autenticación Wi-Fi (enums/wlan.py: AuthModeEnum). */
enum class WifiAuthMode(val apiValue: String, val labelEs: String) {
    AUTO("AUTO", "Automático"),
    OPEN("OPEN", "Abierta (sin clave)"),
    WPA_PSK("WPA-PSK", "WPA-PSK"),
    WPA2_PSK("WPA2-PSK", "WPA2-PSK"),
    WPA_WPA2_PSK("WPA/WPA2-PSK", "WPA/WPA2-PSK");

    /** La clave solo aplica a los modos WPA; OPEN no lleva clave. */
    val needsKey: Boolean get() = this != OPEN

    companion object {
        fun fromApi(value: String?): WifiAuthMode? =
            entries.firstOrNull { it.apiValue.equals(value?.trim(), ignoreCase = true) }
    }
}

/** Cifrado WPA (enums/wlan.py: WpaEncryptModeEnum). */
enum class WifiWpaEncryption(val apiValue: String) {
    AES("AES"),
    TKIP("TKIP"),
    MIX("MIX");

    companion object {
        fun fromApi(value: String?): WifiWpaEncryption? =
            entries.firstOrNull { it.apiValue.equals(value?.trim(), ignoreCase = true) }
    }
}

/**
 * Una SSID de `wlan/multi-basic-settings`, con solo los campos que
 * la librería reenvía al escribir (WLanSettings.to_dict): Index,
 * WifiEnable, WifiSsid, WifiMac, WifiBroadcast, WifiAuthmode,
 * WifiWpaencryptionmodes, WifiWepKeyIndex y wifiguestofftime.
 */
data class WifiSsidEntry(
    val index: String,
    val enabled: Boolean,
    val ssid: String,
    val mac: String?,
    val broadcast: Boolean,
    val authMode: String,
    val wpaEncryption: String,
    val wepKeyIndex: Int,
    val guestOffTime: Int,
    /** `wifiisguestnetwork` == "1": es la red de invitados. */
    val isGuest: Boolean
) {
    /** Entrada → mapa para POST `wlan/multi-basic-settings`. */
    fun toPostMap(): Map<String, Any?> = linkedMapOf(
        "Index" to index,
        "WifiEnable" to if (enabled) "1" else "0",
        "WifiSsid" to ssid,
        "WifiMac" to mac,
        "WifiBroadcast" to if (broadcast) "1" else "0",
        "WifiAuthmode" to authMode,
        "WifiWpaencryptionmodes" to wpaEncryption,
        "WifiWepKeyIndex" to wepKeyIndex.toString(),
        "wifiguestofftime" to guestOffTime.toString()
    )
}

/** Ajustes Wi-Fi leídos del módem (las cuatro lecturas juntas). */
data class WifiSettings(
    /** WifiEnable de la SSID principal. */
    val enabled: Boolean,
    /** WifiSsid de `wlan/basic-settings`. */
    val ssid: String,
    /** WifiHide == "1": la red no se anuncia. */
    val hide: Boolean,
    /** WifiAuthmode de `wlan/security-settings` (tal como lo devuelve el router). */
    val authMode: String,
    /** WifiWpaencryptionmodes de `wlan/security-settings`. */
    val wpaEncryption: String,
    /** WifiBasicencryptionmodes de `wlan/security-settings` (se reenvía tal cual). */
    val wepEncryption: String,
    /** WifiWpapsk de `wlan/security-settings` (vacía si el router no la devuelve). */
    val psk: String,
    /** Handover de `wlan/handover-setting`; null si el endpoint no existe en el firmware. */
    val handover: Int?,
    /** WifiEnable de la red de invitados; null si el router no trae una. */
    val guestEnabled: Boolean?,
    /** Entradas de multi-basic, para el read-modify-write de WifiEnable. */
    val entries: List<WifiSsidEntry>
)

private fun strOf(value: Any?): String? {
    val s = value?.toString()?.trim() ?: return null
    return if (s.isEmpty()) null else s
}

/** Respuesta de `wlan/multi-basic-settings` → entradas de SSID. */
fun parseMultiBasicEntries(response: Map<String, Any?>): List<WifiSsidEntry> {
    val ssids = (response["Ssids"] as? Map<*, *>)?.get("Ssid") ?: return emptyList()
    val items: List<Any?> = when (ssids) {
        is List<*> -> ssids
        else -> listOf(ssids)
    }
    return items.mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        WifiSsidEntry(
            index = strOf(m["Index"]) ?: "0",
            enabled = strOf(m["WifiEnable"]) == "1",
            ssid = strOf(m["WifiSsid"]).orEmpty(),
            mac = strOf(m["WifiMac"]),
            broadcast = strOf(m["WifiBroadcast"]) == "1",
            authMode = strOf(m["WifiAuthmode"]).orEmpty(),
            wpaEncryption = strOf(m["WifiWpaencryptionmodes"]).orEmpty(),
            wepKeyIndex = toInt(m["WifiWepKeyIndex"]) ?: 0,
            guestOffTime = toInt(m["wifiguestofftime"]) ?: 0,
            isGuest = strOf(m["wifiisguestnetwork"]) == "1"
        )
    }
}

/** Las cuatro lecturas → [WifiSettings]. */
fun parseWifiSettings(
    basic: Map<String, Any?>,
    security: Map<String, Any?>,
    multiBasic: Map<String, Any?>,
    handover: Int?
): WifiSettings {
    val entries = parseMultiBasicEntries(multiBasic)
    val main = entries.firstOrNull { !it.isGuest } ?: entries.firstOrNull()
    return WifiSettings(
        enabled = main?.enabled ?: true,
        ssid = strOf(basic["WifiSsid"]) ?: main?.ssid.orEmpty(),
        hide = strOf(basic["WifiHide"]) == "1",
        authMode = strOf(security["WifiAuthmode"]) ?: main?.authMode.orEmpty(),
        wpaEncryption = strOf(security["WifiWpaencryptionmodes"])
            ?: main?.wpaEncryption.orEmpty(),
        wepEncryption = strOf(security["WifiBasicencryptionmodes"]) ?: "WEP128",
        psk = strOf(security["WifiWpapsk"]).orEmpty(),
        handover = handover,
        guestEnabled = entries.firstOrNull { it.isGuest }?.enabled,
        entries = entries
    )
}

/** Entradas → cuerpo POST de `wlan/multi-basic-settings` (WifiRestart: 1). */
fun buildMultiBasicSettings(entries: List<WifiSsidEntry>): Map<String, Any?> =
    mapOf(
        "Ssids" to mapOf("Ssid" to entries.map { it.toPostMap() }),
        "WifiRestart" to 1
    )
