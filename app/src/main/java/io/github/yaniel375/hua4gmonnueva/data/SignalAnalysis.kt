package io.github.yaniel375.hua4gmonnueva.data

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Evaluación de la calidad de la señal LTE y analítica RF,
 * portado de core/signal_analysis.py, core/rf.py y core/graph.py.
 * Lógica pura; los textos ya están en español.
 */

// =========================================================
// Evaluación de señal
// =========================================================

/** (etiqueta, color hex, porcentaje de calidad). */
fun evaluateSignal(param: String, value: Double?): Triple<String, String, Int> {
    if (value == null) return Triple("Sin datos", "gray", 0)
    val rules = SignalThresholds[param] ?: return Triple("N/D", "gray", 0)
    for (rule in rules) {
        if (rule.minValue == null || value >= rule.minValue) {
            return Triple(rule.labelEs, rule.colorHex, rule.percent)
        }
    }
    return Triple("N/D", "gray", 0)
}

/** Evaluación continua 0..100 por los puntos de HealthCurves. */
fun curveScore(param: String, value: Double?): Double {
    val points = HealthCurves[param] ?: return 0.0
    if (value == null || points.isEmpty()) return 0.0
    if (value <= points.first().first) return points.first().second
    for (i in 0 until points.size - 1) {
        val (x0, y0) = points[i]
        val (x1, y1) = points[i + 1]
        if (value <= x1) return y0 + (y1 - y0) * (value - x0) / (x1 - x0)
    }
    return points.last().second
}

/** Evaluación general por RSRP y SINR: 70% del peor, 30% del mejor.
 * Devuelve (porcentaje 0..100, descripción, color). */
fun calculateOverallHealth(rsrp: Double?, sinr: Double?): Triple<Int, String, String> {
    if (rsrp == null || sinr == null) return Triple(0, "Sin datos", "gray")
    val rPct = curveScore("rsrp", rsrp)
    val sPct = curveScore("sinr", sinr)
    val overall = (min(rPct, sPct) * 0.7 + max(rPct, sPct) * 0.3)
        .let { kotlin.math.round(it).toInt() }
        .coerceIn(0, 100)
    return when {
        overall >= 85 -> Triple(overall, "Señal excelente ($overall%)", "#00b894")
        overall >= 65 -> Triple(overall, "Señal buena ($overall%)", "#2ecc71")
        overall >= 35 -> Triple(overall, "Señal media — ajuste la antena ($overall%)", "#fdcb6e")
        else -> Triple(overall, "Señal débil — busque un lugar mejor ($overall%)", "#d63031")
    }
}

// =========================================================
// Tecnología (RAT), CA, MIMO, uplink
// =========================================================

val RatLabels: Map<String, String> = mapOf(
    "none" to "Sin red",
    "2g" to "2G",
    "3g" to "3G",
    "lte" to "LTE",
    "lte_ca" to "LTE+ (CA)",
    "nr_nsa" to "5G NSA",
    "nr_sa" to "5G SA",
    "" to "—"
)

/** Tecnología de conexión. El 5G se determina por las métricas NR:
 * LTE + NR → NSA; solo NR → SA. */
fun classifyRat(networkTypeEx: Int?, hasLte: Boolean, hasNr: Boolean): String {
    if (hasNr) return if (hasLte) "nr_nsa" else "nr_sa"
    if (networkTypeEx != null && networkTypeEx in NetworkTypeExRat) {
        return NetworkTypeExRat[networkTypeEx]!!
    }
    return if (hasLte) "lte" else ""
}

/** ¿Está activa la agregación de portadoras?
 * CurrentNetworkTypeEx manda: 1011 = LTE+ (CA), 101 = LTE sin CA.
 * Sin él, por el número de bandas reconocidas. */
fun detectCa(networkTypeEx: Int?, bandCount: Int): Boolean? {
    if (networkTypeEx == 1011) return true
    if (networkTypeEx == 101) return false
    if (bandCount <= 0) return null
    return bandCount > 1
}

/** Solo observaciones CQI: ni el rango ni un fallo de cable se deducen. */
fun mimoStatus(cqi0: Int?, cqi1: Int?): String? {
    if (cqi0 == null || cqi1 == null || cqi0 !in 0..15 || cqi1 !in 0..15) return null
    if (cqi1 == 0) return if (cqi0 >= 7) "single" else null
    if (kotlin.math.abs(cqi0 - cqi1) >= 4) return "imbalance"
    return "ok"
}

val MimoLabels: Map<String, String> = mapOf(
    "single" to "CQI1 es cero",
    "imbalance" to "Los CQI difieren",
    "ok" to "Los CQI son comparables"
)

// Máxima potencia del equipo de usuario clase 3: 23 dBm.
const val UplinkLimitDbm: Double = 20.0
const val UplinkHighDbm: Double = 15.0

/** Cómo «grita» el módem en subida: 'limit' / 'high' / 'ok'. */
fun uplinkStatus(puschDbm: Double?): String? {
    if (puschDbm == null) return null
    return when {
        puschDbm >= UplinkLimitDbm -> "limit"
        puschDbm >= UplinkHighDbm -> "high"
        else -> "ok"
    }
}

val UplinkLabels: Map<String, String> = mapOf(
    "limit" to "al límite",
    "high" to "elevada",
    "ok" to "normal"
)

/** Consejos prácticos para orientar la antena, por importancia. */
fun advice(
    rsrp: Double?,
    sinr: Double?,
    rsrq: Double?,
    jitter: Double?,
    mimo: String?,
    uplink: String?
): List<String> {
    val tips = mutableListOf<String>()
    if (rsrp != null && sinr != null) {
        if (rsrp >= -95 && sinr < 5) {
            tips.add(
                "Hay nivel, pero mucha interferencia: cambie el azimut, " +
                    "pruebe otro sector o revise la polarización."
            )
        } else if (rsrp < -110 && sinr >= 10) {
            tips.add(
                "Señal limpia pero débil: suba la antena, use una antena " +
                    "de mayor ganancia o un cable más corto."
            )
        }
    }
    if (rsrq != null && sinr != null && rsrq < -15 && sinr >= 13) {
        tips.add("La celda está cargada: compare con una celda vecina u otra banda.")
    }
    if (uplink == "limit") {
        tips.add(
            "El módem transmite casi a potencia máxima: la subida está " +
                "limitada — oriente mejor la antena o colóquela más alto."
        )
    }
    if (jitter != null && jitter >= 7) {
        tips.add("La señal fluctúa: revise la sujeción de la antena y los rebotes.")
    }
    return tips
}

// =========================================================
// Gráficos (core/graph.py)
// =========================================================

/** Empareja solo métricas LTE/NR equivalentes; RSSI no tiene par NR. */
fun comparisonParam(param: String): String {
    val base = param.removePrefix("nr_")
    if (base !in setOf("rsrp", "rsrq", "sinr")) return ""
    return if (param.startsWith("nr_")) base else "nr_$base"
}

fun radioLabel(param: String): String = if (param.startsWith("nr_")) "NR" else "LTE"

/** Ventana temporal y niveles del gráfico; los límites manuales
 * sobreviven a las muestras nuevas. */
open class GraphViewport {
    var param: String = "sinr"
    var times: List<Double> = emptyList()
    var values: List<Double> = emptyList()
    var comparisonValues: List<Double> = emptyList()
    var comparisonTimes: List<Double> = emptyList()
    var peak: Double? = null
    var seconds: Double? = null
    var levels: Pair<Double, Double>? = null

    open fun reset() {
        seconds = null
        levels = null
    }

    fun update(
        values: List<Double>,
        times: List<Double>,
        param: String,
        peak: Double?,
        comparisonValues: List<Double>? = null,
        comparisonTimes: List<Double>? = null
    ) {
        if (param != this.param) reset()
        this.param = param
        this.peak = peak
        this.values = values.toList()
        this.times = if (times.size == values.size) times.toList()
        else values.indices.map { it.toDouble() }
        this.comparisonValues =
            if (comparisonParam(param).isNotEmpty()) (comparisonValues ?: emptyList()).toList() else emptyList()
        this.comparisonTimes = (comparisonTimes ?: emptyList()).toList()
        if (this.comparisonTimes.size != this.comparisonValues.size) {
            this.comparisonValues = emptyList()
            this.comparisonTimes = emptyList()
        }
    }

    val hasComparison: Boolean
        get() = comparisonValues.any { it.isFinite() }

    fun series(comparison: Boolean = false): Pair<List<Double>, List<Double>> =
        if (comparison) comparisonTimes to comparisonValues else times to values

    fun latestValue(comparison: Boolean = false): Double? {
        val (t, v) = series(comparison)
        val latest = maxOf(times.lastOrNull() ?: 0.0, comparisonTimes.lastOrNull() ?: 0.0)
        if (v.isEmpty() || t.last() != latest || !v.last().isFinite()) return null
        return v.last()
    }

    fun lastPoint(comparison: Boolean = false): Pair<Double, Double>? {
        val (t, _) = series(comparison)
        val value = latestValue(comparison) ?: return null
        val (xmin, xmax) = xRange()
        val (ymin, ymax) = yRange()
        if (t.isEmpty() || t.last() !in xmin..xmax || value !in ymin..ymax) return null
        return (t.last() - xmin) / (xmax - xmin) to (value - ymin) / (ymax - ymin)
    }

    fun timeBounds(): Pair<Double, Double> {
        val end = maxOf(times.lastOrNull() ?: 0.0, comparisonTimes.lastOrNull() ?: 0.0)
        val first = minOf(times.firstOrNull() ?: end, comparisonTimes.firstOrNull() ?: end)
        return first to end
    }

    open fun xRange(): Pair<Double, Double> {
        val (first, end) = timeBounds()
        val available = maxOf(end - first, 1.0)
        return end - minOf(seconds ?: available, available) to end
    }

    fun yRange(): Pair<Double, Double> {
        levels?.let { return it }
        val base = param.removePrefix("nr_")
        val (low, high) = ParamRanges[base] ?: (-140 to 40)
        val (start, end) = xRange()
        val points = mutableListOf<Double>()
        for (comparison in listOf(false, true)) {
            val (xs, vs) = series(comparison)
            for ((x, v) in xs.zip(vs)) {
                if (x in start..end && v.isFinite()) points.add(v)
            }
        }
        peak?.let { points.add(it) }
        if (points.isEmpty()) return low.toDouble() to high.toDouble()
        var lo = points.min()
        var hi = points.max()
        val span = GraphMinSpan[base] ?: 10.0
        if (hi - lo < span) {
            val mid = (hi + lo) / 2
            lo = mid - span / 2
            hi = mid + span / 2
        }
        lo = maxOf(low.toDouble(), 5 * floor((lo - 1) / 5))
        hi = minOf(high.toDouble(), 5 * ceil((hi + 1) / 5))
        return lo to maxOf(hi, lo + 1)
    }

    fun zoom(axis: String, factor: Double) {
        require(factor > 0) { "Zoom factor must be positive" }
        when (axis) {
            "time" -> {
                val (lo, hi) = xRange()
                val (first, last) = timeBounds()
                val available = maxOf(last - first, 1.0)
                seconds = minOf(available, maxOf(1.0, (hi - lo) * factor))
            }
            "level" -> {
                val (lo, hi) = yRange()
                val (low, high) = ParamRanges[param.removePrefix("nr_")] ?: (-140 to 40)
                val span = minOf((high - low).toDouble(), maxOf(1.0, (hi - lo) * factor))
                val newLo = minOf(maxOf(low.toDouble(), (hi + lo - span) / 2), high - span)
                levels = newLo to newLo + span
            }
            else -> throw IllegalArgumentException("Unknown axis")
        }
    }

    /** Recorta los segmentos de línea a los límites; coordenadas normalizadas. */
    fun segments(comparison: Boolean = false): List<List<Double>> {
        val (xmin, xmax) = xRange()
        val (ymin, ymax) = yRange()
        val (xs, vs) = series(comparison)
        val points = xs.zip(vs).map { (x, y) ->
            (x - xmin) / (xmax - xmin) to (y - ymin) / (ymax - ymin)
        }
        val result = mutableListOf<List<Double>>()
        for (i in 0 until points.size - 1) {
            val (x, y) = points[i]
            val (xx, yy) = points[i + 1]
            if (!listOf(x, y, xx, yy).all { it.isFinite() }) continue
            val dx = xx - x
            val dy = yy - y
            var enter = 0.0
            var leave = 1.0
            var clipped = false
            for ((p, q) in listOf(-dx to x, dx to 1 - x, -dy to y, dy to 1 - y)) {
                if (p == 0.0) {
                    if (q < 0) {
                        clipped = true
                        break
                    }
                } else if (p < 0) {
                    enter = maxOf(enter, q / p)
                } else {
                    leave = minOf(leave, q / p)
                }
                if (enter > leave) {
                    clipped = true
                    break
                }
            }
            if (!clipped) {
                result.add(
                    listOf(
                        x + enter * dx, y + enter * dy,
                        x + leave * dx, y + leave * dy
                    )
                )
            }
        }
        return result
    }
}

/** Ventana con gestos táctiles (desplazamiento horizontal). */
class GestureViewport : GraphViewport() {
    var offset: Double = 0.0

    override fun reset() {
        super.reset()
        offset = 0.0
    }

    override fun xRange(): Pair<Double, Double> {
        val (lo, hi) = super.xRange()
        val (first, last) = timeBounds()
        val start = if (first == last) lo else first
        val off = minOf(offset, maxOf(0.0, lo - start))
        return lo - off to hi - off
    }

    fun transform(
        factor: Double,
        anchor: Pair<Double, Double>,
        translation: Pair<Double, Double> = 0.0 to 0.0
    ) {
        require(factor > 0) { "Zoom factor must be positive" }
        if (times.size < 2) return
        val (xlo, xhi) = xRange()
        val (ylo, yhi) = yRange()
        val (first, last) = timeBounds()
        val available = maxOf(last - first, 1.0)
        val width = minOf(available, maxOf(1.0, (xhi - xlo) * factor))
        var end = xlo + anchor.first * (xhi - xlo) + (1 - anchor.first) * width
        end -= translation.first * width
        end = minOf(last, maxOf(last - available + width, end))
        seconds = width
        offset = last - end
        val (low, high) = ParamRanges[param.removePrefix("nr_")] ?: (-140 to 40)
        val height = minOf((high - low).toDouble(), maxOf(1.0, (yhi - ylo) * factor))
        var bottom = ylo + anchor.second * (yhi - ylo) - anchor.second * height
        bottom -= translation.second * height
        bottom = minOf(high - height, maxOf(low.toDouble(), bottom))
        levels = bottom to bottom + height
    }
}
