package io.github.yaniel375.hua4gmonnueva.data

import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Estado acumulado de la sesión de monitoreo, portado de core/state.py.
 * Recibe snapshots y calcula lo necesario para orientar la antena:
 * picos y «Δ hasta el pico», historia para gráficos, flecha de
 * tendencia con suavizado e histéresis, jitter, eventos de cambio de
 * celda, tabla de mejores celdas, registro de sesión y obsolescencia.
 *
 * No es seguro para hilos a propósito: lo llama solo el bucle de
 * sondeo (un hilo/corutina).
 */

val TrackedParams: List<String> = Metrics + NrMetrics

// Estados de la flecha de tendencia.
const val TrendCollecting: String = "collecting"
const val TrendUp: String = "up"
const val TrendDown: String = "down"
const val TrendFlat: String = "flat"

fun median(values: List<Double>): Double? {
    if (values.isEmpty()) return null
    val sorted = values.sorted()
    val n = sorted.size
    return if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
}

/** Tendencia de una métrica con supresión de ruido.
 * Mediana de los 3 últimos → suavizado exponencial → diferencia con
 * el valor de DIRECTION_LOOKBACK ticks atrás. Histéresis: ↑/↓ aparece
 * con |Δ| ≥ enter y desaparece solo con |Δ| < exit. */
class TrendTracker(
    private val lookback: Int = DirectionLookback,
    private val alpha: Double = TrendEmaAlpha,
    private val enter: Double = TrendEnterDb,
    private val exit: Double = TrendExitDb
) {
    private val raw = ArrayDeque<Double>()
    private val smooth = ArrayDeque<Double>()
    private var ema: Double? = null
    var state: String = TrendCollecting
        private set
    var delta: Double? = null
        private set

    fun reset() {
        raw.clear()
        smooth.clear()
        ema = null
        state = TrendCollecting
        delta = null
    }

    fun push(value: Double): String {
        if (raw.size >= 3) raw.removeFirst()
        raw.addLast(value)
        val med = median(raw.toList())!!
        ema = if (ema == null) med else alpha * med + (1 - alpha) * ema!!
        if (smooth.size >= lookback + 1) smooth.removeFirst()
        smooth.addLast(ema!!)
        if (smooth.size <= lookback) {
            state = TrendCollecting
            delta = null
            return state
        }
        val d = smooth.last() - smooth.first()
        delta = d
        state = when (state) {
            TrendUp -> if (d < exit) {
                if (d <= -enter) TrendDown else TrendFlat
            } else TrendUp
            TrendDown -> if (d > -exit) {
                if (d >= enter) TrendUp else TrendFlat
            } else TrendDown
            else -> when {
                d >= enter -> TrendUp
                d <= -enter -> TrendDown
                else -> TrendFlat
            }
        }
        return state
    }
}

/** Cambio de la celda servidora. */
data class CellChange(
    val at: String, // hora HH:MM:SS
    val old: CellKey,
    val new: CellKey,
    val oldLabel: String,
    val newLabel: String
)

/** Mejores valores vistos en una celda de un operador durante la sesión. */
class CellStats(
    var key: CellKey,
    var bandLabel: String,
    var enodeb: Int?,
    var sector: Int?,
    val plmn: String = "",
    var operator: String = ""
) {
    var bestSinr: Double? = null
        private set
    var bestRsrp: Double? = null
        private set
    /** Nivel vivo del último avistamiento (ordena y se muestra). */
    var lastSinr: Double? = null
        private set
    var lastRsrp: Double? = null
        private set
    /** Segundos monótonos del último avistamiento (para caducar). */
    var lastSeen: Double = Double.NEGATIVE_INFINITY
        private set
    var samples: Int = 0
        private set
    var cellId: Long? = null
        private set

    fun update(snap: Snapshot, now: Double) {
        samples += 1
        lastSeen = now
        if (key.identity != null) cellId = key.identity
        val sinr = if (key.nr) snap.nrSinr else snap.sinr
        if (sinr != null) {
            lastSinr = sinr
            if (bestSinr == null || sinr > bestSinr!!) bestSinr = sinr
        }
        val rsrp = if (key.nr) snap.nrRsrp else snap.rsrp
        if (rsrp != null) {
            lastRsrp = rsrp
            if (bestRsrp == null || rsrp > bestRsrp!!) bestRsrp = rsrp
        }
        if (snap.enodeb != null) {
            enodeb = snap.enodeb
            sector = snap.sector
        }
        if (snap.operator.isNotEmpty()) operator = snap.operator
        if (key.nr && snap.nrBand.isNotEmpty()) {
            bandLabel = snap.nrBand
        } else if (snap.bandLabel.isNotEmpty() && snap.bandLabel != "-") {
            bandLabel = snap.bandLabel
        }
    }

    /** 'MegaFon (25002)', '25002' o '-', si el router no dio PLMN. */
    val operatorLabel: String
        get() = when {
            operator.isNotEmpty() && plmn.isNotEmpty() -> "$operator ($plmn)"
            else -> operator.ifEmpty { plmn.ifEmpty { "-" } }
        }

    /** Fusiona las muestras de otra estadística de la misma celda
     * (al aparecer la identidad de una celda que antes no la tenía). */
    fun absorb(other: CellStats) {
        samples += other.samples
        if (other.lastSeen > lastSeen) {
            lastSeen = other.lastSeen
            lastRsrp = other.lastRsrp
            lastSinr = other.lastSinr
        }
        if (other.bestRsrp != null && (bestRsrp == null || other.bestRsrp!! > bestRsrp!!)) {
            bestRsrp = other.bestRsrp
        }
        if (other.bestSinr != null && (bestSinr == null || other.bestSinr!! > bestSinr!!)) {
            bestSinr = other.bestSinr
        }
    }

    fun isCurrent(snap: Snapshot?): Boolean =
        snap != null && snap.registered && snap.cell == key && snap.plmn == plmn
}

/** 'B3 · PCI 287' — etiqueta corta de la celda.
 * El PLMN va separado por «·»: pegado al ECI con un espacio, la línea
 * de eventos lo partía entre los dos números. */
fun cellLabel(snap: Snapshot): String {
    val band = if (snap.bands.isNotEmpty()) "B${snap.bands[0]}" else "?"
    val pci = snap.pci ?: "?"
    val key = snap.cell
    val identity = if (key.identity != null) " · ${if (key.nr) "NCI" else "ECI"} ${key.identity}" else ""
    val label = "${if (key.nr) snap.nrBand else band} · PCI ${if (key.nr) key.pci else pci}$identity"
    return if (snap.plmn.isNotEmpty()) "$label · ${snap.plmn}" else label
}

private fun <T> ArrayDeque<T>.addBounded(value: T, maxSize: Int) {
    if (size >= maxSize) removeFirst()
    addLast(value)
}

class SignalState(
    private val historyLen: Int = GraphHistory,
    private val logMax: Int = SessionLogMax,
    trendParam: String = "sinr",
    private val trackTrend: Boolean = true
) {
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)

    var trendParam: String = trendParam
        private set

    private lateinit var history: MutableMap<String, ArrayDeque<Double>>
    private lateinit var historyTimes: MutableMap<String, ArrayDeque<Double>>
    private lateinit var peaks: MutableMap<String, Double?>
    private lateinit var sessionMin: MutableMap<String, Double?>
    private lateinit var sessionMax: MutableMap<String, Double?>
    private lateinit var log: ArrayDeque<Map<String, Any?>>
    private lateinit var events: ArrayDeque<CellChange>
    private lateinit var cells: MutableMap<Pair<String, CellKey>, CellStats>
    private lateinit var observedBands: MutableSet<Int>
    private lateinit var tracker: TrendTracker

    var last: Snapshot? = null
        private set
    var lastOk: Double? = null
        private set
    private var cell: CellKey? = null
    private var cellPlmn: String = ""
    private var cellLabelText: String = ""
    private var rsrpInCell: Int = 0

    init {
        clear()
    }

    private fun clear() {
        history = TrackedParams.associateWith { ArrayDeque<Double>() }.toMutableMap()
        historyTimes = TrackedParams.associateWith { ArrayDeque<Double>() }.toMutableMap()
        peaks = TrackedParams.associateWith { null as Double? }.toMutableMap()
        sessionMin = TrackedParams.associateWith { null as Double? }.toMutableMap()
        sessionMax = TrackedParams.associateWith { null as Double? }.toMutableMap()
        log = ArrayDeque()
        events = ArrayDeque()
        cells = mutableMapOf()
        observedBands = mutableSetOf()
        tracker = TrendTracker()
        last = null
        lastOk = null
        cell = null
        cellPlmn = ""
        cellLabelText = ""
        rsrpInCell = 0
    }

    fun setTrendParam(param: String) {
        if (param != trendParam) {
            trendParam = param
            tracker.reset()
        }
    }

    fun resetPeaks() {
        peaks = TrackedParams.associateWith { null as Double? }.toMutableMap()
    }

    /** Reinicio completo (nueva conexión). La métrica de tendencia se conserva. */
    fun reset() = clear()

    // ---- recepción de datos ----

    /** Recibe un snapshot. Devuelve el evento de cambio de celda, si lo hubo. */
    fun ingest(snap: Snapshot, now: Double, wall: Date? = null, preserveCell: Boolean = false): CellChange? {
        val wallDate = wall ?: Date()
        last = snap
        lastOk = now
        pruneCells(now)

        if (!snap.registered) {
            // Un hueco no es un cero ni una línea entre dos redes distintas.
            for (p in TrackedParams) {
                history[p]!!.addBounded(Double.NaN, historyLen)
                historyTimes[p]!!.addBounded(now, historyLen)
            }
            tracker.reset()
            if (!preserveCell) cell = null
            rsrpInCell = 0
            appendLog(snap.display(), wallDate)
            return null
        }

        for (p in TrackedParams) {
            val v = snap.metric(p)
            if (v == null) {
                history[p]!!.addBounded(Double.NaN, historyLen)
                historyTimes[p]!!.addBounded(now, historyLen)
                continue
            }
            history[p]!!.addBounded(v, historyLen)
            historyTimes[p]!!.addBounded(now, historyLen)
            val peak = peaks[p]
            if (peak == null || v > peak) peaks[p] = v
            val lo = sessionMin[p]
            if (lo == null || v < lo) sessionMin[p] = v
            val hi = sessionMax[p]
            if (hi == null || v > hi) sessionMax[p] = v
        }

        val change = trackCell(snap, wallDate, now)
        if (change != null) rsrpInCell = 0
        if (snap.metric("rsrp") != null) rsrpInCell += 1

        if (trackTrend) {
            val value = snap.metric(trendParam)
            if (value != null) tracker.push(value) else tracker.reset()
        }

        observedBands.addAll(snap.bands)
        appendLog(snap, wallDate)
        return change
    }

    private fun trackCell(snap: Snapshot, wall: Date, now: Double): CellChange? {
        val key = snap.cell
        if (!key.known) return null
        val previous = cell
        val sameRadio = previous != null && cellPlmn == snap.plmn &&
            Triple(key.earfcn, key.pci, key.nr) == Triple(previous.earfcn, previous.pci, previous.nr)
        var effectiveKey = key
        if (previous != null && sameRadio) {
            if (key.identity == null) {
                effectiveKey = previous
            } else if (previous.identity == null) {
                val old = cells.remove(snap.plmn to previous)
                val target = cells[snap.plmn to key]
                if (old != null) {
                    if (target == null) {
                        old.key = key
                        cells[snap.plmn to key] = old
                    } else {
                        target.absorb(old)
                    }
                }
                cell = key
            }
        }
        var stats = cells[snap.plmn to effectiveKey]
        if (stats == null) {
            stats = CellStats(effectiveKey, snap.bandLabel, snap.enodeb, snap.sector, snap.plmn, snap.operator)
            cells[snap.plmn to effectiveKey] = stats
        }
        stats.update(snap, now)

        val label = cellLabel(snap)
        var change: CellChange? = null
        if (cell != null && (effectiveKey != cell || snap.plmn != cellPlmn)) {
            change = CellChange(timeFormat.format(wall), cell!!, effectiveKey, cellLabelText, label)
            events.addBounded(change, CellEventsMax)
            // Comparar el nivel de dos celdas distintas no tiene sentido: tendencia de nuevo.
            tracker.reset()
        }
        cell = effectiveKey
        cellPlmn = snap.plmn
        cellLabelText = label
        return change
    }

    /** Ingiere las vecinas de `net/cell-info` (y de
     * `device/nbrcellinfo` / `device/seccellinfo`): observaciones vivas
     * que nunca tocan el estado de la celda servidora (ni eventos, ni
     * tendencia, ni historia). Sin vecinas, la tarjeta muestra solo la
     * servidora, sin inventar filas. */
    fun ingestNeighbors(data: Any?, now: Double, knownBands: Iterable<Int>? = null) {
        if (data == null) return
        for (item in records(data)) {
            if (item !is Map<*, *>) continue
            // Solo campos explícitos con la semántica de device/signal.
            if (!item.keys.any { it in setOf("rsrp", "nrrsrp", "earfcn", "nrearfcn") }) continue
            @Suppress("UNCHECKED_CAST")
            val snap = buildSnapshot((item as Map<String, Any?>) + ("_network_uncertain" to true), knownBands)
            if (snap.earfcn != null || snap.nrArfcn != null) ingestNeighbor(snap, now)
        }
    }

    private fun ingestNeighbor(snap: Snapshot, now: Double) {
        val key = snap.cell
        if (!key.known) return
        // La misma celda puede llegar sin PLMN o sin identidad según
        // el endpoint: se reutiliza la fila que ya coincide en
        // (EARFCN, PCI, NR) para no duplicar la servidora.
        val stats = cells[snap.plmn to key]
            ?: cells.values.firstOrNull {
                it.key.earfcn == key.earfcn && it.key.pci == key.pci && it.key.nr == key.nr
            }
            ?: CellStats(key, snap.bandLabel, snap.enodeb, snap.sector, snap.plmn, snap.operator)
                .also { cells[snap.plmn to key] = it }
        stats.update(snap, now)
    }

    /** Expulsa las celdas sin avistamiento reciente (salvo la servidora actual). */
    private fun pruneCells(now: Double) {
        val current = cell
        val it = cells.entries.iterator()
        while (it.hasNext()) {
            val entry = it.next()
            val stats = entry.value
            if (current != null && stats.key == current && stats.plmn == cellPlmn) continue
            if (now - stats.lastSeen > BestCellsMaxAgeSeconds) it.remove()
        }
    }

    fun isCurrentCell(stats: CellStats): Boolean =
        last != null && last!!.registered && last!!.cell.known &&
            stats.key == cell && stats.plmn == cellPlmn

    private fun appendLog(snap: Snapshot, wall: Date) {
        log.addBounded(
            mapOf<String, Any?>(
                "ts" to isoFormat.format(wall),
                "registration" to snap.registration,
                "connection" to snap.connection,
                "rsrp" to snap.rsrp, "rssi" to snap.rssi,
                "sinr" to snap.sinr, "rsrq" to snap.rsrq,
                "nr_rsrp" to snap.nrRsrp, "nr_sinr" to snap.nrSinr, "nr_rsrq" to snap.nrRsrq,
                "nci" to snap.nci, "nr_pci" to snap.nrPci, "nr_arfcn" to snap.nrArfcn,
                "plmn" to snap.plmn,
                "cell_id" to snap.cellId,
                "enodeb" to snap.enodeb, "sector" to snap.sector,
                "pci" to snap.pci, "earfcn" to snap.earfcn,
                "bands" to snap.bandsCompact, "rat" to snap.rat
            ),
            logMax
        )
    }

    // ---- valores calculados ----

    fun historyOf(param: String): List<Double> = history[param]?.toList() ?: emptyList()
    fun historyTimesOf(param: String): List<Double> = historyTimes[param]?.toList() ?: emptyList()
    fun logRows(): List<Map<String, Any?>> = log.toList()
    fun cellEvents(): List<CellChange> = events.toList()
    fun observedBands(): Set<Int> = observedBands.toSet()

    fun current(param: String): Double? =
        if (last != null && last!!.registered) last!!.metric(param) else null

    /** Cuántos dB faltan hasta el mejor valor de la sesión (≤ 0). */
    fun deltaToPeak(param: String): Double? {
        val cur = current(param) ?: return null
        val peak = peaks[param] ?: return null
        return ((cur - peak) * 10).let { kotlin.math.round(it) / 10.0 }
    }

    /** Recorrido del RSRP en los últimos JITTER_WINDOW ticks en la celda actual. */
    fun jitter(): Double? {
        val hist = history["rsrp"] ?: return null
        if (minOf(hist.size, rsrpInCell) < JitterWindow) return null
        val recent = hist.toList().takeLast(JitterWindow)
        if (!recent.all { it.isFinite() }) return null
        return recent.max() - recent.min()
    }

    val trend: String
        get() = tracker.state

    fun age(now: Double): Double? = lastOk?.let { now - it }

    fun isStale(now: Double, interval: Double): Boolean {
        val ok = lastOk ?: return true
        return now - ok > maxOf(StaleMinSeconds, StaleFactor * interval)
    }

    /** Mejores celdas por nivel VIVO (RSRP, luego SINR); el pico de
     * sesión ya no ordena ni se muestra como nivel actual. */
    fun topCells(n: Int = BestCellsShown): List<CellStats> =
        cells.values.sortedWith(
            compareByDescending<CellStats> { it.lastRsrp ?: -999.0 }
                .thenByDescending { it.lastSinr ?: -999.0 }
        ).take(n)
}
