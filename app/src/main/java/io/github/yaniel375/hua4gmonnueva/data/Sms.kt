package io.github.yaniel375.hua4gmonnueva.data

/**
 * Mensajes SMS y plan de datos del módem (HiLink, huawei-lte-api
 * 2.0.1: api/Sms.py y api/Monitoring.py). Solo datos reales del
 * router: si el módem no entrega un campo, queda en null o en «—»;
 * nada se inventa. En modo DEMO la bandeja está vacía (el simulador
 * no tiene SIM con mensajes).
 */

/** Un SMS de la bandeja de entrada local del módem. */
data class SmsMessage(
    /** Índice del mensaje en el API (para leerlo y borrarlo). */
    val index: Int,
    /** Remitente (número de teléfono). */
    val phone: String,
    /** Texto completo del mensaje. */
    val content: String,
    /** Fecha y hora de recepción, tal como la entrega el módem. */
    val date: String,
    /** Smstat 1 = leído, 0 = nuevo. */
    val isRead: Boolean
)

/**
 * Respuesta de `sms/sms-list` → lista de mensajes, en el orden del
 * módem (más recientes primero). La respuesta trae
 * <Messages><Message>…</Message></Messages>; con un solo mensaje el
 * XML no forma lista y llega un único mapa.
 */
fun parseSmsList(response: Map<String, Any?>): List<SmsMessage> {
    val messages = (response["Messages"] as? Map<*, *>)?.get("Message") ?: return emptyList()
    val items: List<Any?> = when (messages) {
        is List<*> -> messages
        else -> listOf(messages)
    }
    return items.mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        val index = toInt(m["Index"]) ?: return@mapNotNull null
        SmsMessage(
            index = index,
            phone = m["Phone"]?.toString().orEmpty(),
            content = m["Content"]?.toString().orEmpty(),
            date = m["Date"]?.toString().orEmpty(),
            isRead = m["Smstat"]?.toString()?.trim() == "1"
        )
    }
}

/** Respuesta de `sms/sms-count` → (mensajes en la bandeja, sin leer). */
fun parseSmsCount(response: Map<String, Any?>): Pair<Int, Int> {
    val inbox = toInt(firstPresent(response, listOf("LocalInbox"))) ?: 0
    val unread = toInt(firstPresent(response, listOf("LocalUnread"))) ?: 0
    return inbox to unread
}

/**
 * Respuesta de `sms/send-status` → números a los que el envío
 * FALLÓ (`FailPhone`). Vacío = el módem entregó el mensaje. El campo
 * puede ser un valor único o una lista (el parser XML agrupa los
 * elementos repetidos).
 */
fun parseSendStatus(response: Map<String, Any?>): Set<String> {
    val raw = response["FailPhone"] ?: return emptySet()
    val values = if (raw is List<*>) raw else listOf(raw)
    return values.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }.toSet()
}

/** Fecha y hora UTC actual en el formato del módem («yyyy-MM-dd HH:mm:ss»). */
fun utcNowString(): String {
    val format = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
    format.timeZone = java.util.TimeZone.getTimeZone("UTC")
    return format.format(java.util.Date())
}

/**
 * Alfabeto GSM 7 bits (tabla por defecto de GSM 03.38, sin la tabla
 * de extensión): si el texto cabe entero aquí, el SMS se envía en
 * 7 bits (`Reserved` = 1, como huawei-lte-api); con acentos, «ñ»,
 * «¡», «¿» o emoji, va en UCS2 (`Reserved` = 0).
 */
private const val GSM7_ALPHABET =
    "@£\$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?¡" +
        "ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà"

fun isGsm7Bit(text: String): Boolean = text.all { it in GSM7_ALPHABET }

/** Longitud de un SMS como la cuenta huawei-lte-api: puntos de código, no UTF-16. */
fun smsLength(text: String): Int = text.codePointCount(0, text.length)

/**
 * Plan mensual de datos del módem (`monitoring/start_date`):
 * día del mes en que empieza el ciclo, límite en bytes (null si el
 * módem no tiene límite configurado) y umbral de aviso en %.
 */
data class DataPlan(
    val startDay: Int = 1,
    val limitBytes: Long? = null,
    val threshold: Int = 90
)

/** «1GB», «1000MB», «0» o vacío → bytes, o null sin límite. */
fun parseDataLimit(text: String?): Long? {
    val s = text?.trim().orEmpty()
    if (s.isEmpty() || s == "0") return null
    val m = Regex("""^(\d+(?:\.\d+)?)\s*(B|KB|MB|GB|TB)?$""", RegexOption.IGNORE_CASE)
        .matchEntire(s) ?: return null
    val value = m.groupValues[1].toDoubleOrNull() ?: return null
    val factor = when (m.groupValues[2].uppercase()) {
        "KB" -> 1_024L
        "MB" -> 1_024L * 1_024L
        "GB" -> 1_024L * 1_024L * 1_024L
        "TB" -> 1_024L * 1_024L * 1_024L * 1_024L
        else -> 1L
    }
    val bytes = (value * factor).toLong()
    return if (bytes > 0) bytes else null
}

/** Respuesta de `monitoring/start_date` → plan mensual. */
fun parseDataPlan(response: Map<String, Any?>): DataPlan {
    val startDay = toInt(response["StartDay"]) ?: 1
    val threshold = toInt(response["MonthThreshold"]) ?: 90
    return DataPlan(
        startDay = startDay.coerceIn(1, 31),
        limitBytes = parseDataLimit(response["DataLimit"]?.toString()),
        threshold = threshold.coerceIn(1, 100)
    )
}

/** Bytes → texto que acepta `monitoring/start_date` («5GB», «500MB»). */
fun formatDataLimit(bytes: Long): String {
    val gb = 1_024L * 1_024L * 1_024L
    val mb = 1_024L * 1_024L
    return when {
        bytes % gb == 0L -> "${bytes / gb}GB"
        bytes % mb == 0L -> "${bytes / mb}MB"
        bytes >= gb -> "${bytes / gb}GB"
        else -> "${bytes / mb}MB"
    }
}
