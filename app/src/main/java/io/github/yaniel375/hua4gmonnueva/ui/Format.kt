package io.github.yaniel375.hua4gmonnueva.ui

import androidx.compose.ui.graphics.Color
import io.github.yaniel375.hua4gmonnueva.data.ConnectionStatus
import io.github.yaniel375.hua4gmonnueva.data.Snapshot
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityBad
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityExcellent
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityFair
import io.github.yaniel375.hua4gmonnueva.ui.theme.QualityGood
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import java.util.Locale
import kotlin.math.min

/**
 * Formato de números y texto de la app, igual que en Python.
 *
 * Decimales con coma («-79», «-7,0», «—»): las capturas DEMO
 * mostraron «-79» en vez de «-79,0» y «-7,0» en vez de «-7.0»
 * (Fase 2 de la auditoría, H-02).
 */

/** Un número con decimales, o «—» sin dato. */
fun fmtNum(value: Double?, decimals: Int = 0): String {
    if (value == null || !value.isFinite()) return "—"
    return String.format(Locale.US, "%.${decimals}f", value).replace(".", ",")
}

/** Como f"{v:g}" de Python: sin ceros a la derecha, con coma decimal. */
fun fmtG(value: Double?): String {
    if (value == null || !value.isFinite()) return "—"
    val s = if (value == kotlin.math.floor(value)) value.toLong().toString() else value.toString()
    return s.replace(".", ",")
}

/** Velocidad en B/s → «1,5 KB/s», «12,3 MB/s» (core/format.py). */
fun fmtRate(bytesPerSec: Int?): String {
    if (bytesPerSec == null || bytesPerSec < 0) return "—"
    val b = bytesPerSec.toDouble()
    val (value, unit) = when {
        b < 1_024.0 -> b to "B/s"
        b < 1_024.0 * 1_024.0 -> (b / 1_024.0) to "KB/s"
        b < 1_024.0 * 1_024.0 * 1_024.0 -> (b / 1_048_576.0) to "MB/s"
        else -> (b / 1_073_741_824.0) to "GB/s"
    }
    return String.format(Locale.US, "%.1f %s", value, unit).replace(".", ",")
}

/** Volumen en bytes → «512 B», «1,5 KB», «12,3 MB» (core/format.py). */
fun fmtBytes(value: Long?): String {
    if (value == null || value < 0) return "—"
    val b = value.toDouble()
    val (v, unit) = when {
        b < 1_024.0 -> b to "B"
        b < 1_024.0 * 1_024.0 -> (b / 1_024.0) to "KB"
        b < 1_024.0 * 1_024.0 * 1_024.0 -> (b / 1_048_576.0) to "MB"
        else -> (b / 1_073_741_824.0) to "GB"
    }
    return String.format(Locale.US, "%.1f %s", v, unit).replace(".", ",")
}

/** Fecha de SMS del módem («2026-11-30 15:04:20») → «30/11/2026 15:04». */
fun fmtSmsDate(value: String?): String {
    if (value.isNullOrBlank()) return "—"
    val parts = value.trim().split(" ")
    if (parts.size < 2) return value
    val date = parts[0].split("-")
    if (date.size != 3) return value
    val time = parts[1].split(":")
    if (time.size < 2) return value
    return "${date[2]}/${date[1]}/${date[0]} ${time[0]}:${time[1]}"
}

/** Segundos → «3 s», «1 min 30 s» (core/format.py). */
fun fmtSeconds(value: Int?): String {
    if (value == null || value < 0) return "—"
    return if (value < 60) "$value s" else "${value / 60} min ${value % 60} s"
}

/** Un valor cualquiera → su texto, o «—» si está vacío. */
fun fmtVal(value: Any?): String {
    val s = value?.toString()?.trim() ?: ""
    return if (s.isEmpty()) "—" else s
}

/**
 * Color de calidad del núcleo («gray» o «#rrggbb») → Color.
 * El núcleo (data/Constants.kt, SignalAnalysis.kt, Whitelist.kt)
 * sigue emitiendo los hex históricos #00b894/#2ecc71/#fdcb6e/#d63031
 * (no se toca data/): se traducen aquí a los tokens de calidad del
 * tema (Fase 2). Cualquier otro hex se interpreta tal cual.
 */
fun qualityColor(value: String): Color {
    return when (val key = value.trim().lowercase(Locale.US)) {
        "gray" -> SecondaryText
        "#00b894" -> QualityExcellent
        "#2ecc71" -> QualityGood
        "#fdcb6e" -> QualityFair
        "#d63031" -> QualityBad
        else -> try {
            val h = key.removePrefix("#")
            val full = if (h.length == 3) h.map { "$it$it" }.joinToString("") else h
            Color(
                red = full.substring(0, 2).toInt(16) / 255f,
                green = full.substring(2, 4).toInt(16) / 255f,
                blue = full.substring(4, 6).toInt(16) / 255f
            )
        } catch (_: Exception) {
            SecondaryText
        }
    }
}

/** (palabra, color) de calidad de una métrica, con los umbrales de la vista.
 * Antes era privada de Señal; la usa también el control de cobertura
 * del hero de Inicio (tanda 2), que tiñe las barras con el color de
 * la calidad del RSRP vivo. */
fun metricQuality(param: String, value: Double?): Pair<String, Color> {
    if (value == null || !value.isFinite()) return "Sin datos" to SecondaryText
    return when (param) {
        "sinr" -> when {
            value >= 20 -> "Excelente" to QualityExcellent
            value >= 13 -> "Buena" to QualityGood
            value >= 0 -> "Regular" to QualityFair
            else -> "Mala" to QualityBad
        }
        "rsrp" -> when {
            value >= -80 -> "Excelente" to QualityExcellent
            value >= -90 -> "Buena" to QualityGood
            value >= -100 -> "Regular" to QualityFair
            else -> "Mala" to QualityBad
        }
        "rsrq" -> when {
            value >= -10 -> "Excelente" to QualityExcellent
            value >= -15 -> "Buena" to QualityGood
            value >= -20 -> "Regular" to QualityFair
            else -> "Mala" to QualityBad
        }
        "rssi" -> when {
            value >= -65 -> "Fuerte" to QualityExcellent
            value >= -75 -> "Buena" to QualityGood
            value >= -85 -> "Regular" to QualityFair
            else -> "Débil" to QualityBad
        }
        else -> "Sin datos" to SecondaryText
    }
}

/** Barras de cobertura del hero (vista §9, mismos umbrales que el
 * RSRP de Señal): 4 Excelente, 3 Buena, 2 Regular, 1 Mala. Sin dato,
 * 0 barras. */
fun coverageBars(rsrp: Double?): Int {
    if (rsrp == null || !rsrp.isFinite()) return 0
    return when {
        rsrp >= -80 -> 4
        rsrp >= -90 -> 3
        rsrp >= -100 -> 2
        else -> 1
    }
}

/** Texto y color del estado de conexión (hero de Inicio, Conexión). */
fun connectionStatusText(status: ConnectionStatus): Pair<String, Color> = when (status) {
    ConnectionStatus.Idle -> "Sin conexión" to SecondaryText
    ConnectionStatus.Connecting -> "Conectando…" to Amber
    ConnectionStatus.Connected -> "Conectado" to Emerald
    is ConnectionStatus.Reconnecting -> "Reconectando…" to Amber
    is ConnectionStatus.Fatal -> "Error: ${humanizeError(status.error)}" to Red
}

/** RAT del núcleo → etiqueta en español («lte» → «4G LTE»). */
fun ratLabelEs(rat: String): String = when (rat) {
    "lte" -> "4G LTE"
    "nr_nsa" -> "5G NSA"
    "nr_sa" -> "5G SA"
    "" -> "—"
    else -> rat.uppercase(Locale.US)
}

/**
 * Ancho total de banda (carrier aggregation) y fracción sobre 20 MHz.
 * De la lista de portadoras, o del campo dlBandwidth («20 MHz»).
 */
fun totalBandwidth(snap: Snapshot): Pair<String, Float> {
    val carriers = snap.lteCarriers
    if (carriers.isNotEmpty()) {
        val total = carriers.sumOf { it.bandwidth }
        return "${fmtG(total)} MHz" to min(1f, (total / 20.0).toFloat())
    }
    val bw = snap.dlBandwidth.trim()
    if (bw.isNotEmpty()) {
        val text = bw.replace("MHz", " MHz")
        val value = bw.lowercase(Locale.US).replace("mhz", "").trim().toDoubleOrNull()
        return text to if (value != null) min(1f, (value / 20.0).toFloat()) else 0f
    }
    return "—" to 0f
}
