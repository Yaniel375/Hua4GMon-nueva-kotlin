package io.github.yaniel375.hua4gmonnueva.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Escaneo acotado de observaciones que entrega realmente el módem,
 * portado de core/scanner.py.
 *
 * Sin cambio de banda ni de operador. Sin PLMN inferido para las
 * observaciones vecinas. Solo español.
 */

const val SurveyHelpEs: String =
    "Inicio → gire la antena despacio, con paradas → Parar. Solo se " +
        "guardan las observaciones que entrega el módem, no todas las " +
        "estaciones base cercanas. La búsqueda de operadores puede " +
        "interrumpir internet temporalmente. La lista de operadores no " +
        "incluye los niveles de señal de cada estación."

private fun formatG(value: Double): String =
    if (value == kotlin.math.floor(value) && value.isFinite()) {
        value.toLong().toString()
    } else {
        value.toString()
    }

class Observation(
    var snap: Snapshot,
    val source: String,
    val first: String,
    var last: String,
    var samples: Int = 0,
    var registeredSamples: Int = 0
) {
    val levels: MutableMap<String, MutableList<Double>> = mutableMapOf()
    val minima: MutableMap<String, Double> = mutableMapOf()
    val maxima: MutableMap<String, Double> = mutableMapOf()

    fun add(snap: Snapshot, at: String) {
        this.snap = snap
        last = at
        samples += 1
        if (snap.registered) registeredSamples += 1
        for (key in listOf("sinr", "rsrp", "rsrq", "rssi", "nr_sinr", "nr_rsrp", "nr_rsrq")) {
            val value = snap.metric(key) ?: continue
            val values = levels.getOrPut(key) { mutableListOf() }
            minima[key] = minOf(minima[key] ?: value, value)
            maxima[key] = maxOf(maxima[key] ?: value, value)
            values.add(value)
            while (values.size > 600) values.removeAt(0)
        }
    }

    fun median(metric: String): Double? {
        val values = levels[metric] ?: return null
        return median(values)
    }
}

private data class SurveyKey(
    val source: String,
    val plmn: String,
    val cellId: Long?,
    val nci: Long?,
    val earfcn: Int?,
    val pci: Int?,
    val nrArfcn: Int?,
    val nrPci: Int?,
    val registration: String
)

class Survey {
    var running: Boolean = false
        private set
    var generation: Int = 0
        private set
    private val rows = LinkedHashMap<SurveyKey, Observation>()
    var operators: List<Map<String, String>> = emptyList()
        private set
    var messages: List<String> = emptyList()
        private set
    var limitReached: Boolean = false
        private set

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)

    fun start() {
        generation += 1
        rows.clear()
        operators = emptyList()
        messages = emptyList()
        limitReached = false
        running = true
    }

    fun stop() {
        running = false
    }

    fun observe(snap: Snapshot, source: String = "device/signal") {
        if (!running) return
        // Las observaciones parciales quedan explícitamente sin identificar:
        // nunca se inventa un Cell ID.
        if (snap.earfcn == null && snap.nrArfcn == null &&
            snap.cellId == null && snap.nci == null
        ) return
        val key = SurveyKey(
            source, snap.plmn, snap.cellId?.toLong(), snap.nci,
            snap.earfcn, snap.pci, snap.nrArfcn, snap.nrPci, snap.registration
        )
        val at = isoFormat.format(Date())
        val row = rows[key]
        if (row == null) {
            if (rows.size >= 1000) {
                limitReached = true
                return
            }
            rows[key] = Observation(snap, source, at, at)
            rows[key]!!.add(snap, at)
        } else {
            row.add(snap, at)
        }
    }

    fun acceptDiscovery(dumps: Map<String, Any?>, errors: Map<String, String>) {
        messages = errors.map { (k, v) -> "No se pudo leer: $k ($v)" }
        val foundOperators = mutableListOf<Map<String, String>>()
        for (item in records(dumps["plmn_list"])) {
            if (item !is Map<*, *>) continue
            val numeric = (item["Numeric"] as? String) ?: ""
            if (numeric.all { it.isDigit() } && numeric.length in 5..6) {
                val row = mapOf(
                    "Numeric" to numeric,
                    "FullName" to ((item["FullName"] as? String) ?: ""),
                    "ShortName" to ((item["ShortName"] as? String) ?: ""),
                    "Rat" to ((item["Rat"] as? String) ?: ""),
                    "State" to ((item["State"] as? String) ?: "")
                )
                if (row !in foundOperators) foundOperators.add(row)
            }
        }
        operators = foundOperators
        acceptCells(dumps["cell_info"])
        if (operators.isEmpty()) {
            messages = messages + "No se recibió la lista de operadores. La recogida de señal sigue disponible."
        }
    }

    fun acceptCells(data: Any?, source: String = "net/cell-info") {
        var count = 0
        for (item in records(data)) {
            if (item !is Map<*, *>) continue
            // Solo campos explícitos con la semántica de device/signal.
            if (!item.keys.any { it in setOf("rsrp", "nrrsrp", "earfcn", "nrearfcn") }) continue
            @Suppress("UNCHECKED_CAST")
            val snap = buildSnapshot((item as Map<String, Any?>) + ("_network_uncertain" to true))
            if (snap.earfcn != null || snap.nrArfcn != null) {
                observe(snap, source)
                count += 1
            }
        }
        val message = "No se recibieron celdas adicionales con parámetros reconocibles."
        if (count == 0 && message !in messages) {
            messages = messages + message
        } else if (count > 0 && message in messages) {
            messages = messages - message
        }
    }

    fun ranked(): List<Observation> {
        fun medianOf(row: Observation, metric: String): Double = row.median(metric) ?: -999.0
        // Orden: primero registradas; luego por mediana SINR, RSRQ, RSRP.
        return rows.values.sortedWith(
            compareByDescending<Observation> { it.registeredSamples > 0 }
                .thenByDescending { medianOf(it, if (it.snap.hasNr) "nr_sinr" else "sinr") }
                .thenByDescending { medianOf(it, if (it.snap.hasNr) "nr_rsrq" else "rsrq") }
                .thenByDescending { medianOf(it, if (it.snap.hasNr) "nr_rsrp" else "rsrp") }
        )
    }

    fun report(): String {
        fun value(v: Any?): String = if (v == null || v == "") "Sin datos" else v.toString()
        val lines = mutableListOf(
            if (running) "Escaneo en curso" else "Escaneo detenido",
            SurveyHelpEs,
            "Mediana de los últimos 600 valores; mínimo y máximo de todo el escaneo.",
            "Primero las redes registradas; luego por mediana de SINR, RSRQ, RSRP. La velocidad no se mide."
        )
        if (limitReached) {
            lines.add("Se alcanzó el límite de 1000 observaciones. Detenga el escaneo y guarde el resultado.")
        }
        for ((index, row) in ranked().withIndex()) {
            val s = row.snap
            lines.add("")
            lines.add(
                "${index + 1}. ${s.operator.ifEmpty { s.plmn.ifEmpty { "Operador desconocido" } }} " +
                    "(${s.plmn.ifEmpty { "—" }})"
            )
            lines.add(s.networkMessage)
            lines.add(
                "Cell ID: ${value(s.cellId ?: s.nci)} · PCI: " +
                    value(s.pci ?: s.nrPci)
            )
            lines.add(
                "${s.bandLabel} · EARFCN: ${value(s.earfcn)} · NR-ARFCN: ${value(s.nrArfcn)}"
            )
            lines.add(
                "DL MHz: ${value(s.freqMhz)} · TAC: ${value(s.tac)} · " +
                    "BW: ${value(s.dlBandwidth.ifEmpty { s.nrBandwidth })}"
            )
            lines.add(
                "Fuente: ${row.source}; mediciones: ${row.samples}; ${row.first} — ${row.last}"
            )
            if (s.cellId == null && s.nci == null) {
                lines.add("Cell ID desconocido: esta observación no identifica una estación base concreta.")
            }
            for ((metric, values) in row.levels) {
                lines.add(
                    "${metric.uppercase()}: ${formatG(median(values) ?: 0.0)} " +
                        "[${formatG(row.minima[metric] ?: 0.0)} … ${formatG(row.maxima[metric] ?: 0.0)}]"
                )
            }
        }
        if (operators.isNotEmpty()) {
            lines.add("")
            lines.add("Operadores detectados (sin métricas de radio):")
            for (op in operators) {
                lines.add(
                    "${op["Numeric"]} ${op["FullName"].orEmpty().ifEmpty { op["ShortName"].orEmpty() }} " +
                        "· RAT ${op["Rat"]} · State ${op["State"]}"
                )
            }
        }
        lines.addAll(messages)
        return lines.joinToString("\n")
    }
}

/** Recorrido con recursión acotada para respuestas inesperadas del firmware. */
fun records(data: Any?, depth: Int = 0): Sequence<Map<*, *>> = sequence {
    if (depth > 12) return@sequence
    when (data) {
        is Map<*, *> -> {
            yield(data)
            for (value in data.values) {
                if (value is Map<*, *> || value is List<*>) yieldAll(records(value, depth + 1))
            }
        }
        is List<*> -> {
            for (value in data.take(1000)) {
                if (value is Map<*, *> || value is List<*>) yieldAll(records(value, depth + 1))
            }
        }
    }
}
