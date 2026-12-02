package io.github.yaniel375.hua4gmonnueva.data

/**
 * Configuración rápida (Quick Setup, SETTINGS › Quick Setup,
 * huawei-lte-api 2.0.1: api/WLan.py `wlan_guide_settings()` /
 * `set_wlan_guide_settings()` y api/OnlineUpdate.py
 * `autoupdate_config()` / `set_autoupdate_config()`).
 *
 * El asistente original tiene 3 pasos: (1) descarga automática de
 * actualizaciones, (2) SSID y clave Wi-Fi, (3) contraseña de acceso
 * al menú. La app lo compone en 3 pantallas (Wi-Fi, contraseña,
 * resumen) y el paso de actualizaciones vive como sección dentro
 * del paso Wi-Fi: es un interruptor real, no una pantalla
 * informativa (GET/POST `online-update/autoupdate-config` con
 * `auto_update` 0/1; el POST envía además `ui_download: 0`, como
 * la librería, sin saber qué hace ese campo).
 *
 * La guía rápida aplica SSID + clave Wi-Fi (+ ocultar SSID) y la
 * contraseña de acceso EN UNA SOLA LLAMADA: POST
 * `wlan/wlan-guide-settings`, cifrado y con refresh CSRF, como la
 * librería. La carga es la entrada `Ssid` leída tal cual (solo
 * cambian `WifiSsid`, `WifiWpapsk` y `WifiBroadcast`) + `rebootInfo`
 * (`isReboot: 0`) + `accountInfo` (`currentpassword`,
 * `newpassword`, `confirmpwd`).
 *
 * OJO: la contraseña de este POST NO es la del cambio normal
 * (POST `user/password` con SHA256andB64, variante A + B): aquí
 * las contraseñas van EN TEXTO PLANO dentro del cuerpo cifrado de
 * la petición, como las envía la librería. Y la librería SIEMPRE
 * envía `accountInfo`: si el usuario salta el paso de la
 * contraseña, la app envía la contraseña actual en los tres
 * campos (sin cambiarla), porque no existe variante del endpoint
 * sin `accountInfo`.
 *
 * La contraseña vive solo en memoria (nunca se escribe en logs).
 */

/** Resultado de aplicar la guía rápida. */
data class GuideApplyResult(
    /** Wi-Fi releída tras aplicar, o null si no llegó la relectura. */
    val wifi: WifiSettings?,
    /** La sesión se reabrió con la contraseña nueva; false si la
     * contraseña no cambió (no se reentró, O-06) o si la
     * reentrada falló. */
    val passwordReconnected: Boolean,
    /** Se pidió cambio de contraseña (paso no saltado). */
    val passwordChanged: Boolean
)

/** Respuesta de `online-update/autoupdate-config` → true/false, o null sin dato. */
fun parseAutoupdateConfig(response: Map<String, Any?>): Boolean? {
    val raw = response["auto_update"] ?: return null
    return (toInt(raw) ?: return null) != 0
}

/**
 * Primera entrada `Ssid` de `wlan/wlan-guide-settings`, tal como
 * la devuelve el módem (para reenviarla con los cambios). Si no
 * hay ninguna, null (la librería usa entonces `{"Index": "0"}`).
 */
fun parseGuideSsid(response: Map<String, Any?>): Map<String, Any?>? {
    val ssids = (response["Ssids"] as? Map<*, *>)?.get("Ssid") ?: return null
    val items: List<Any?> = when (ssids) {
        is List<*> -> ssids
        else -> listOf(ssids)
    }
    val first = items.firstOrNull() as? Map<*, *> ?: return null
    return linkedMapOf<String, Any?>().apply {
        for ((k, v) in first) put(k.toString(), v)
    }
}

/**
 * Entrada `Ssid` leída + cambios → cuerpo POST de
 * `wlan/wlan-guide-settings` (misma carga que
 * `WLan.set_wlan_guide_settings`): `WifiBroadcast` es "0" con la
 * red oculta y "1" anunciándola. Si no se cambia la contraseña,
 * los tres campos de `accountInfo` llevan la actual.
 */
fun buildGuideSettings(
    entry: Map<String, Any?>?,
    ssid: String,
    psk: String,
    hide: Boolean,
    currentPassword: String,
    newPassword: String
): Map<String, Any?> {
    val ssidEntry = linkedMapOf<String, Any?>()
    if (entry != null) ssidEntry.putAll(entry) else ssidEntry["Index"] = "0"
    ssidEntry["WifiSsid"] = ssid
    ssidEntry["WifiWpapsk"] = psk
    ssidEntry["WifiBroadcast"] = if (hide) "0" else "1"
    return linkedMapOf<String, Any?>(
        "Ssids" to mapOf("Ssid" to listOf(ssidEntry)),
        "rebootInfo" to mapOf("isReboot" to 0),
        "accountInfo" to mapOf(
            "currentpassword" to currentPassword,
            "newpassword" to newPassword,
            "confirmpwd" to newPassword
        )
    )
}
