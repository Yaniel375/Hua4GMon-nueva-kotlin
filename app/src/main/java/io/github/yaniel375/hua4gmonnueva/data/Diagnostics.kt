package io.github.yaniel375.hua4gmonnueva.data

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Diagnóstico: respuestas crudas del API con los identificadores
 * enmascarados, portado de core/export.py.
 *
 * Identificadores (IMEI, IMSI, ICCID, teléfono, serie): se conservan
 * los últimos 4 caracteres. Direcciones de red (MAC, IP, DNS):
 * se enmascaran por completo. La celda y el operador quedan: sin
 * ellos el diagnóstico no sirve.
 */

// Partes de nombres de clave (sin mayúsculas) cuyos valores se enmascaran.
val IdKeyParts: List<String> = listOf("imei", "imsi", "iccid", "msisdn", "phone", "serialnumber")
val AddressKeyParts: List<String> = listOf(
    "mac", "dns", "ipaddr", "ipv4", "ipv6address",
    "ip_address", "wan_ip", "bssid", "gateway"
)

/** Deja los últimos `keep` caracteres: '860000000000001' → '***********0001'. */
fun maskValue(value: Any?, keep: Int = 4): String {
    val s = value.toString()
    if (s.length <= keep) return "*".repeat(s.length)
    return "*".repeat(s.length - keep) + if (keep > 0) s.takeLast(keep) else ""
}

private fun keptChars(key: String): Int? {
    val k = key.lowercase()
    if (AddressKeyParts.any { it in k }) return 0
    if (IdKeyParts.any { it in k }) return 4
    return null
}

/** Enmascara recursivamente identificadores y direcciones de red. */
fun maskSensitive(data: Any?, keep: Int? = null): Any? {
    return when (data) {
        is Map<*, *> -> data.entries.associate { (k, v) ->
            val key = k.toString()
            key to maskSensitive(v, keep ?: keptChars(key))
        }
        is List<*> -> data.map { maskSensitive(it, keep) }
        else -> if (keep != null && data != null && data != "") maskValue(data, keep) else data
    }
}

private val UrlRegex = Regex("""https?://[^\s'\"<>]+""", RegexOption.IGNORE_CASE)
private val HostRegex = Regex(
    """(\b(?:host|hostname|server)\s*[=:]\s*)['"]?[^\s,'")]+['"]?""",
    RegexOption.IGNORE_CASE
)
private val Ipv4Regex = Regex("""(?<![\w.])(?:\d{1,3}\.){3}\d{1,3}(?![\w.])""")
private val Ipv6Regex = Regex(
    """(?<!\w)(?:[0-9a-f]{0,4}:){2,}[0-9a-f:.]*(?:%[\w.-]+)?""",
    RegexOption.IGNORE_CASE
)
private val HostnameRegex = Regex("""\b(?:[a-z0-9-]+\.)+[a-z]{2,63}\b""", RegexOption.IGNORE_CASE)
private val HexAddressRegex = Regex(""" at 0x[0-9a-f]+""", RegexOption.IGNORE_CASE)

/** Los mensajes de excepción no tienen estructura: quita URLs, hosts y direcciones. */
fun redactError(text: String): String {
    var result = UrlRegex.replace(text, "[URL]")
    result = HostRegex.replace(result, "$1[HOST]")
    result = Ipv4Regex.replace(result, "[IP]")
    result = Ipv6Regex.replace(result, "[IP]")
    result = HostnameRegex.replace(result, "[HOST]")
    result = HexAddressRegex.replace(result, "")
    return result
}

fun buildDiagnostics(
    appVersion: String,
    libraryVersion: String,
    platform: String,
    dumps: Map<String, Any?>,
    errors: Map<String, String>,
    now: Date? = null
): Map<String, Any?> {
    val date = now ?: Date()
    val generated = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(date)
    return mapOf(
        "generated" to generated,
        "app" to "Hua4GMon",
        "app_version" to appVersion,
        "huawei_lte_api" to libraryVersion,
        "platform" to platform,
        "dumps" to (maskSensitive(dumps) ?: emptyMap<String, Any?>()),
        "errors" to errors.mapValues { redactError(it.value) }
    )
}

fun diagnosticsJson(report: Map<String, Any?>): String =
    JSONObject(report as Map<*, *>).toString(2)
