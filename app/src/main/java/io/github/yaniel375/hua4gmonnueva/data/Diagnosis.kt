package io.github.yaniel375.hua4gmonnueva.data

/**
 * Diagnóstico del módem (Fase 1 del proyecto WebUI: Diagnosis).
 * huawei-lte-api 2.0.1, api/Diagnosis.py (`diagnose_ping`,
 * `set_diagnose_ping`, `diagnose_traceroute`,
 * `set_diagnose_traceroute`, `tracerouteresult`,
 * `time_reboot`, `get_wan_service_name`) y
 * api/Monitoring.py (`onekey_diag`).
 *
 * - Los POST de ping/traceroute devuelven solo «OK»: el
 *   resultado se lee DESPUÉS con el GET de la misma URL. El
 *   diagnóstico es ASÍNCRONO en el router (hipótesis H-DG-2):
 *   el sondeo vive en el ViewModel (2 s entre GETs) y sobrevive
 *   a salir de la pantalla.
 * - TODOS los POST van en TEXTO PLANO (sin cifrar): la librería
 *   usa `post_set` sin `is_encrypted` para todo `Diagnosis`.
 * - Los campos de respuesta de TODOS los GET son
 *   DESCONOCIDOS: la librería devuelve el XML parseado sin
 *   lista de campos. Los parsers buscan claves probables
 *   (insensibles a mayúsculas) y lo que no se reconoce queda en
 *   `raw`: la pantalla muestra el mapa crudo como filas
 *   clave:valor en mono, nunca inventa un valor.
 * - NO EXISTE endpoint de cancel/stop (H-DG-13): cancelar solo
 *   detiene el sondeo local; el router puede seguir el
 *   diagnóstico hasta terminarlo.
 * - Copia de configuración: POST `device/control` Control 3
 *   (BACKUP_CONFIGURATION) y después GET
 *   http://192.168.8.1/nvram.bak (fuera de /api/, con la misma
 *   sesión). Esto último se apoya SOLO en un comentario de
 *   enums/device.py:17-18 de la librería, sin verificar en
 *   vivo (H-DG-10). Restauración desde archivo: SIN endpoint
 *   confirmado (FileManager.upload solo acepta .bin/.zip y es
 *   flujo de firmware; no se usa).
 *
 * HIPÓTESIS sin verificar en vivo (H-DG-1…H-DG-13, informe del
 * investigador):
 * - H-DG-1: los defaults reales en el E8372h-153 (Timeout 4000,
 *   MaxHopCount 30) son los de la librería.
 * - H-DG-2: semántica async (POST «OK» = aceptado; el GET trae
 *   el resultado cuando termina).
 * - H-DG-3: formato del resultado del ping (claves de paquetes,
 *   pérdida y tiempos).
 * - H-DG-4: formato del traceroute y duplicidad de los dos GET
 *   (`diagnose_traceroute` y `tracerouteresult`: puede que uno
 *   traiga el estado y otro los saltos, o sean duplicados).
 * - H-DG-5: hosts permitidos (IP, dominio, ¿localhost?).
 * - H-DG-6: concurrencia (¿un segundo diagnóstico devuelve
 *   100004 «sistema ocupado»?).
 * - H-DG-7: `time_reboot` (¿solo lectura? ¿campos?).
 * - H-DG-8: `get-wan-service-name` (¿existe? ¿valores?).
 * - H-DG-9: `onekey_diag` (¿solo lee o dispara el chequeo?
 *   ¿campos?).
 * - H-DG-10: descarga de nvram.bak (¿funciona? ¿contenido?
 *   ¿tiempo?).
 * - H-DG-11: restauración por vía no documentada.
 * - H-DG-12: semántica de Timeout (¿por paquete? ¿total?).
 * - H-DG-13: cancelación y lectura obsoleta (¿el GET antes de
 *   lanzar devuelve vacío, error o resultado viejo?).
 *
 * Alcance v1: ping, traceroute, diagnóstico de un toque
 * (lectura), sistema (solo lectura: servicio WAN y reinicio
 * programado, SIN UI para programarlo) y copia de
 * configuración (descarga nvram.bak con SAF). FUERA: restaurar
 * desde archivo y programar el reinicio.
 */

/** La copia se creó en el router (POST Control 3 OK) pero la descarga de nvram.bak falló. */
class BackupDownloadException(cause: Throwable) : Exception(cause.message, cause)

/** Resultado del ping (todos nullables: los campos reales son desconocidos, H-DG-3). */
data class PingResult(
    /** Host tal como lo devolvió el router (puede ser null). */
    val host: String?,
    /** Paquetes enviados. */
    val packetsSent: Int?,
    /** Paquetes recibidos. */
    val packetsReceived: Int?,
    /** Pérdida en % (0..100). */
    val lossPercent: Double?,
    /** Tiempos de ida y vuelta por paquete, en ms. */
    val timesMs: List<Double>,
    /** Tiempo mínimo en ms. */
    val minMs: Double?,
    /** Tiempo medio en ms. */
    val avgMs: Double?,
    /** Tiempo máximo en ms. */
    val maxMs: Double?,
    /**
     * Inferido, no leído: hay datos completos (paquetes,
     * pérdida o tiempos) = terminado; si no se reconoce nada,
     * false y la pantalla muestra el mapa crudo (H-DG-3).
     */
    val finished: Boolean,
    val raw: Map<String, Any?>
)

/** Un salto del traceroute (todos nullables salvo el índice). */
data class TraceHop(
    /** Número de salto (1 = el router). */
    val index: Int,
    /** Nombre del salto, si el GET lo trae. */
    val host: String?,
    /** IP del salto, si el GET la trae. */
    val ip: String?,
    /** Tiempos de ida y vuelta, en ms (varios intentos por salto). */
    val timesMs: List<Double>,
    /** Sin respuesta en este salto («*»). */
    val timedOut: Boolean
)

/** Resultado del traceroute (todos nullables salvo los saltos). */
data class TracerouteResult(
    /** Host destino tal como lo devolvió el router. */
    val host: String?,
    /** Saltos obtenidos hasta ahora (vacíos si aún no hay). */
    val hops: List<TraceHop>,
    /**
     * Inferido, no leído: el GET trae un indicador de fin, o
     * algún salto llegó al destino (su IP/host coincide con el
     * host pedido). Sin eso, false = aún en curso (H-DG-4).
     */
    val finished: Boolean,
    val raw: Map<String, Any?>
)

/** Una entrada del diagnóstico de un toque. */
data class OneKeyDiagEntry(
    /** Nombre del chequeo, tal como viene («Tarjeta SIM»). */
    val name: String,
    /** Estado tal como viene («Correcta»); null si no lo trae. */
    val status: String?,
    /** Detalle, si el GET lo trae. */
    val detail: String?
)

/** Resultado del diagnóstico de un toque (`monitoring/onekey_diag`). */
data class OneKeyDiagResult(
    val entries: List<OneKeyDiagEntry>,
    /**
     * El GET trajo una lista reconocible de entradas. false =
     * estructura desconocida: la pantalla muestra el mapa crudo
     * en mono (H-DG-9).
     */
    val parseable: Boolean,
    val raw: Map<String, Any?>
)

/** Reinicio programado (`diagnosis/time_reboot`, solo lectura). */
data class TimeRebootSettings(
    /** Reinicio programado activado, o null si no se leyó (H-DG-7). */
    val enabled: Boolean?,
    /** Hora del reinicio («03:00»), tal como viene, o null. */
    val time: String?,
    val raw: Map<String, Any?>
)

/** Nombre del servicio WAN (`diagnosis/get-wan-service-name`, solo lectura). */
data class WanServiceName(
    /** Nombre tal como viene («Internet»), o null si no se reconoce (H-DG-8). */
    val name: String?,
    val raw: Map<String, Any?>
)

/**
 * Lecturas de solo lectura de Diagnóstico (las 3 que lee la
 * pantalla al entrar): cada una en null si su GET falló
 * (100002 u otro); si las 3 fallan, la lectura entera lanza.
 */
data class DiagnosisReadOnly(
    val timeReboot: TimeRebootSettings?,
    val wanServiceName: WanServiceName?,
    val onekeyDiag: OneKeyDiagResult?
)

// ---- búsqueda tolerante por clave (insensible a mayúsculas) ----

/**
 * Entradas hoja (clave, valor) de una respuesta, recorriendo
 * mapas y listas anidados; las listas conservan la clave del
 * campo que las contiene (para buscar tiempos por salto).
 */
private fun flattenEntries(value: Any?): List<Pair<String, Any?>> {
    val out = mutableListOf<Pair<String, Any?>>()
    fun walk(v: Any?, key: String) {
        when (v) {
            is Map<*, *> -> v.forEach { (k, item) -> walk(item, k.toString()) }
            is List<*> -> v.forEach { walk(it, key) }
            else -> out.add(key to v)
        }
    }
    walk(value, "")
    return out
}

/** Primera hoja no vacía cuya clave cumple el predicado, o null. */
private fun findLeaf(response: Map<String, Any?>, match: (String) -> Boolean): Any? {
    for ((key, value) in flattenEntries(response)) {
        if (value == null) continue
        val text = value.toString().trim()
        if (text.isEmpty()) continue
        if (match(key)) return value
    }
    return null
}

/** Primera hoja de texto no vacía cuya clave contiene alguna aguja (en orden). */
private fun findString(response: Map<String, Any?>, vararg needles: String): String? {
    for (needle in needles) {
        val value = findLeaf(response) { it.contains(needle, ignoreCase = true) }
            ?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        if (value != null) return value
    }
    return null
}

/** Primer número cuya clave contiene alguna aguja (en orden). */
private fun findNumber(response: Map<String, Any?>, vararg needles: String): Double? {
    for (needle in needles) {
        val value = findLeaf(response) { it.contains(needle, ignoreCase = true) }
        val number = extractNumber(value)
        if (number != null) return number
    }
    return null
}

/** Primer entero cuya clave contiene alguna aguja (en orden). */
private fun findInt(response: Map<String, Any?>, vararg needles: String): Int? {
    for (needle in needles) {
        val value = findLeaf(response) { it.contains(needle, ignoreCase = true) }
        val number = toInt(value)
        if (number != null) return number
    }
    return null
}

/**
 * Listas de números de una respuesta (p. ej. los tiempos de un
 * ping): se excluyen las que cuelgan de claves de paquetes,
 * pérdida o saltos (no son tiempos).
 */
private fun findNumberLists(value: Any?, key: String = ""): List<List<Double>> {
    val out = mutableListOf<List<Double>>()
    fun walk(v: Any?, k: String) {
        when (v) {
            is List<*> -> {
                val kl = k.lowercase()
                val excluded = kl.contains("packet") || kl.contains("sent") ||
                    kl.contains("receiv") || kl.contains("loss") || kl.contains("hop")
                if (!excluded) {
                    val nums = v.mapNotNull { extractNumber(it) }
                    if (nums.isNotEmpty() && nums.size == v.size) out.add(nums)
                }
                v.forEach { walk(it, k) }
            }
            is Map<*, *> -> v.forEach { (mk, item) -> walk(item, mk.toString()) }
        }
    }
    walk(value, key)
    return out
}

/** Listas de mapas de una respuesta (saltos, entradas de chequeo). */
private fun findListsOfMaps(value: Any?): List<List<Map<*, *>>> {
    val out = mutableListOf<List<Map<*, *>>>()
    fun walk(v: Any?) {
        when (v) {
            is List<*> -> {
                val maps = v.filterIsInstance<Map<*, *>>()
                if (maps.isNotEmpty() && maps.size == v.size) out.add(maps)
                v.forEach(::walk)
            }
            is Map<*, *> -> v.values.forEach(::walk)
        }
    }
    walk(value)
    return out
}

/** Texto no vacío de una hoja de un mapa, cuya clave contiene alguna aguja (en orden). */
private fun leafString(map: Map<*, *>, vararg needles: String): String? {
    for (needle in needles) {
        for ((key, value) in flattenEntries(map)) {
            if (value == null) continue
            val text = value.toString().trim()
            if (text.isNotEmpty() && key.contains(needle, ignoreCase = true)) return text
        }
    }
    return null
}

/** Valor «verdadero»: número distinto de 0, o «1»/«true»/«yes»/«complete»/«finished». */
private fun isTruthy(value: Any?): Boolean {
    if (value == null) return false
    if (value is Number) return value.toDouble() != 0.0
    if (value is Boolean) return value
    return value.toString().trim().lowercase() in
        setOf("1", "true", "yes", "complete", "completed", "finished", "done")
}

// ---- parsers (tolerantes: campo ausente = null, nunca inventado) ----

/** GET `diagnosis/diagnose_ping` → [PingResult] (claves probables, H-DG-3). */
fun parsePingResult(response: Map<String, Any?>): PingResult {
    val host = findString(response, "host")
    val sent = findInt(response, "sent", "transmit")
    val received = findInt(response, "receiv")
    val loss = findNumber(response, "loss")
    val min = findLeaf(response) { key ->
        val k = key.lowercase()
        k.contains("min") && (k.contains("time") || k.contains("ms") ||
            k == "min" || k.contains("minimum"))
    }?.let { extractNumber(it) }
    val avg = findLeaf(response) { key ->
        val k = key.lowercase()
        k.contains("avg") || k.contains("average")
    }?.let { extractNumber(it) }
    val max = findLeaf(response) { key ->
        val k = key.lowercase()
        k.contains("max") && (k.contains("time") || k.contains("ms") ||
            k == "max" || k.contains("maximum"))
    }?.let { extractNumber(it) }
    val times = findNumberLists(response).firstOrNull() ?: emptyList()
    // Datos completos = terminado; sin nada reconocible, en
    // curso (la pantalla muestra el mapa crudo).
    val finished = sent != null || received != null || loss != null ||
        times.isNotEmpty() || min != null || avg != null || max != null
    return PingResult(
        host = host,
        packetsSent = sent,
        packetsReceived = received,
        lossPercent = loss,
        timesMs = times,
        minMs = min,
        avgMs = avg,
        maxMs = max,
        finished = finished,
        raw = response
    )
}

/** GET `diagnosis/diagnose_traceroute` o `diagnosis/tracerouteresult` → [TracerouteResult]. */
fun parseTracerouteResult(response: Map<String, Any?>): TracerouteResult {
    val host = findString(response, "host")
    val hops = mutableListOf<TraceHop>()
    val lists = findListsOfMaps(response)
    if (lists.isNotEmpty()) {
        val items = lists.first()
        for ((position, item) in items.withIndex()) {
            val leaves = flattenEntries(item)
            fun leafText(vararg needles: String): String? {
                for (needle in needles) {
                    for ((key, value) in leaves) {
                        if (value == null) continue
                        val text = value.toString().trim()
                        if (text.isNotEmpty() &&
                            key.contains(needle, ignoreCase = true)
                        ) return text
                    }
                }
                return null
            }
            fun leafNumber(vararg needles: String): Double? {
                for (needle in needles) {
                    for ((key, value) in leaves) {
                        if (!key.contains(needle, ignoreCase = true)) continue
                        val number = extractNumber(value)
                        if (number != null) return number
                    }
                }
                return null
            }
            val index = leafNumber("hop", "index", "ttl", "seq")?.toInt()
                ?: (position + 1)
            val hopHost = leafText("host", "name")
            val hopIp = leafText("ip", "address")
            val times = leaves
                .filter { (key, _) ->
                    val k = key.lowercase()
                    k.contains("time") || k.contains("ms")
                }
                .mapNotNull { (_, value) -> extractNumber(value) }
            val timedOut = times.isEmpty() || leaves.any { (_, value) ->
                val text = value.toString().trim()
                text == "*" || text.contains("timeout", ignoreCase = true) ||
                    text.contains("timed out", ignoreCase = true)
            }
            hops.add(
                TraceHop(
                    index = index,
                    host = hopHost,
                    ip = hopIp,
                    timesMs = times,
                    timedOut = timedOut
                )
            )
        }
    }
    // Terminado: el GET trae un indicador de fin, o algún salto
    // llegó al destino (su IP/host coincide con el host pedido).
    // Sin eso, en curso (H-DG-4).
    val endFlag = findLeaf(response) { key ->
        val k = key.lowercase()
        k.contains("finish") || k.contains("complete") || k.contains("done")
    }
    val finished = hops.isNotEmpty() &&
        (isTruthy(endFlag) || (host != null && hops.any { it.ip == host || it.host == host }))
    return TracerouteResult(host = host, hops = hops, finished = finished, raw = response)
}

/**
 * GET `diagnosis/tracerouteresult` → [TracerouteResult]. Misma
 * lectura que [parseTracerouteResult]: la relación entre ambos
 * GET no está verificada (puede que uno traiga el estado y otro
 * los saltos, o sean duplicados, H-DG-4); el ViewModel lee
 * ambos y se queda con el que traiga saltos.
 */
fun parseTraceRouteResult(response: Map<String, Any?>): TracerouteResult =
    parseTracerouteResult(response)

/** GET `monitoring/onekey_diag` → [OneKeyDiagResult] (lista de entradas, H-DG-9). */
fun parseOneKeyDiag(response: Map<String, Any?>): OneKeyDiagResult {
    val entries = mutableListOf<OneKeyDiagEntry>()
    var foundList = false
    for (list in findListsOfMaps(response)) {
        foundList = true
        for (item in list) {
            val name = leafString(item, "name", "item", "check", "title", "key")
            if (name == null) continue
            val status = leafString(item, "status", "result", "state", "value")
            val detail = leafString(item, "detail", "description", "info", "message", "remark")
            val entry = OneKeyDiagEntry(name = name, status = status, detail = detail)
            if (entry !in entries) entries.add(entry)
        }
    }
    return OneKeyDiagResult(entries = entries, parseable = foundList, raw = response)
}

/** GET `diagnosis/time_reboot` → [TimeRebootSettings] (claves probables, H-DG-7). */
fun parseTimeReboot(response: Map<String, Any?>): TimeRebootSettings {
    val enabledLeaf = findLeaf(response) { key ->
        val k = key.lowercase()
        k.contains("enable") || k.contains("switch") || k.contains("status")
    }
    val enabled = enabledLeaf?.let { toInt(it)?.let { n -> n != 0 } }
    val time = findLeaf(response) { key ->
        val k = key.lowercase()
        k.contains("time") && !k.contains("timeout")
    }?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    return TimeRebootSettings(enabled = enabled, time = time, raw = response)
}

/** GET `diagnosis/get-wan-service-name` → [WanServiceName] (clave probable, H-DG-8). */
fun parseWanServiceName(response: Map<String, Any?>): WanServiceName {
    val name = findString(response, "wan", "service", "name")
    return WanServiceName(name = name, raw = response)
}
