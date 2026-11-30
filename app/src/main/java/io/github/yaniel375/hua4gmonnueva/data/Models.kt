package io.github.yaniel375.hua4gmonnueva.data

/**
 * Modelos de datos, portados de core/models.py, core/band_lock.py y
 * core/router.py. Todo inmutable (data class); solo español en las
 * etiquetas visibles.
 */

// =========================================================
// Celda y portadoras
// =========================================================

/** Identidad de la celda servidora: DL EARFCN + PCI. La identidad
 * puede ser ECI (28 bits) o NCI (36 bits): por eso es Long. */
data class CellKey(
    val earfcn: Int? = null,
    val pci: Int? = null,
    val identity: Long? = null,
    val nr: Boolean = false
) {
    val known: Boolean
        get() = identity != null || (earfcn != null && pci != null)
}

/** Una portadora LTE explícita del campo «band» del router. */
data class LteCarrier(
    val band: Int,
    val earfcn: Int,
    val bandwidth: Double
)

// =========================================================
// Snapshot
// =========================================================

val Metrics: List<String> = listOf("rsrp", "rssi", "sinr", "rsrq")
val NrMetrics: List<String> = listOf("nr_rsrp", "nr_sinr", "nr_rsrq")

// Variantes de nombres de campos NR según el firmware.
val NrKeys: Map<String, List<String>> = mapOf(
    "nr_rsrp" to listOf("nrrsrp", "nr_rsrp", "NrRsrp"),
    "nr_sinr" to listOf("nrsinr", "nr_sinr", "NrSinr"),
    "nr_rsrq" to listOf("nrrsrq", "nr_rsrq", "NrRsrq"),
    "nr_arfcn" to listOf("nrearfcn", "nrarfcn", "nr_arfcn"),
    "nr_pci" to listOf("nrpci", "nr_pci"),
    "nr_band" to listOf("nrband", "nr_band"),
    "nr_bandwidth" to listOf("nrdlbandwidth", "nrbandwidth"),
    "nr_cell_id" to listOf("nrcellid", "nr_cell_id", "nci")
)

/** Instantánea tipada del estado del módem (ver core/models.py). */
data class Snapshot(
    val registration: String = "unknown",
    val connection: Int? = null,
    val rsrp: Double? = null,
    val rssi: Double? = null,
    val sinr: Double? = null,
    val rsrq: Double? = null,
    val nrRsrp: Double? = null,
    val nrSinr: Double? = null,
    val nrRsrq: Double? = null,
    val nrArfcn: Int? = null,
    val nrPci: Int? = null,
    val nrBand: String = "",
    val nrBandwidth: String = "",
    val nci: Long? = null,
    val earfcnRaw: String = "",
    val earfcn: Int? = null,
    val freqMhz: Double? = null,
    val pci: Int? = null,
    val cellId: Int? = null,
    val enodeb: Int? = null,
    val sector: Int? = null,
    val tac: String = "",
    val bandRaw: String = "",
    val bands: List<Int> = emptyList(),
    val lteCarriers: List<LteCarrier> = emptyList(),
    val bandLabel: String = "-",
    val plmn: String = "",
    val operator: String = "",
    val networkTypeEx: Int? = null,
    val rat: String = "",
    val ca: Boolean? = null,
    val dlBandwidth: String = "",
    val ulBandwidth: String = "",
    val dlMcs: String = "",
    val ulMcs: String = "",
    val cqi0: Int? = null,
    val cqi1: Int? = null,
    val tm: Int? = null,
    val transmode: String = "",
    val mimoMatrix: String = "",
    val nrRank: Int? = null,
    val txpower: String = "",
    val puschDbm: Double? = null,
    val rrc: String = "",
    val temperature: String = "",
    val dlRate: Int? = null,
    val ulRate: Int? = null,
    /** Bytes acumulados (Long: superan 2 GB con facilidad). */
    val totalDl: Long? = null,
    val totalUl: Long? = null,
    val connectTime: Int? = null,
    val monthDl: Long? = null,
    val monthUl: Long? = null,
    val dataEnabled: Boolean? = null,
    val raw: Map<String, Any?> = emptyMap()
) {
    val registered: Boolean
        get() = registration == "registered"

    /** Nunca presentar observaciones de radio no confirmadas como red servidora. */
    fun display(): Snapshot {
        if (registered) return this
        return Snapshot(
            registration = registration,
            connection = connection,
            dataEnabled = dataEnabled,
            temperature = temperature,
            raw = raw
        )
    }

    val networkMessage: String
        get() = when {
            registration == "unregistered" -> "Sin registro en la red móvil"
            !registered -> "Registro en la red no confirmado"
            dataEnabled == false -> "En red · datos móviles desactivados"
            connection == 901 -> "En red · conexión móvil establecida"
            connection == 900 -> "En red · conectando datos móviles…"
            connection == 902 || connection == 903 -> "En red · sin conexión a internet móvil"
            else -> "En red · estado de los datos móviles desconocido"
        }

    val cell: CellKey
        get() {
            if (cellId == null && earfcn == null && (nci != null || nrArfcn != null)) {
                return CellKey(nrArfcn, nrPci, nci, nr = true)
            }
            return CellKey(earfcn, pci, cellId?.toLong())
        }

    val hasNr: Boolean
        get() = nrRsrp != null || nrSinr != null

    fun metric(name: String): Double? = when (name) {
        "rsrp" -> rsrp
        "rssi" -> rssi
        "sinr" -> sinr
        "rsrq" -> rsrq
        "nr_rsrp" -> nrRsrp
        "nr_sinr" -> nrSinr
        "nr_rsrq" -> nrRsrq
        else -> null
    }

    /** 'n78' — banda NR en la notación habitual ('' si el router no la dio). */
    val nrBandLabel: String
        get() {
            val band = nrBand.trim()
            return if (band.all { it.isDigit() } && band.isNotEmpty()) "n$band" else band
        }

    fun nrSummary(): String {
        fun num(v: Number?): String = if (v == null) "-" else "${v.toDouble().toString().trimEnd('0').trimEnd('.')}"
        val parts = mutableListOf<String>()
        if (nrBandLabel.isNotEmpty()) parts.add(nrBandLabel)
        if (nrBandwidth.isNotEmpty()) parts.add(nrBandwidth)
        parts.add("RSRP ${num(nrRsrp)} / SINR ${num(nrSinr)}")
        if (nrArfcn != null && nrArfcn != 0) parts.add("ARFCN $nrArfcn")
        if (nrPci != null) parts.add("PCI $nrPci")
        return parts.joinToString(" · ")
    }

    /** 'B3+B1' — compacto, sin cirílico (para CSV y registros). */
    val bandsCompact: String
        get() = bands.joinToString("+") { "B$it" }
}

// =========================================================
// Información del dispositivo y ajustes de red
// =========================================================

/** Campos de device/information que usa la app. */
data class DeviceInfo(
    val deviceName: String = "",
    val serialNumber: String = "",
    val imei: String = "",
    val imsi: String = "",
    val iccid: String = "",
    val msisdn: String = "",
    val softwareVersion: String = "",
    val hardwareVersion: String = "",
    val productFamily: String = "",
    val classify: String = "",
    val workmode: String = ""
) {
    companion object {
        fun fromMap(data: Map<String, Any?>): DeviceInfo {
            fun s(key: String): String = (data[key] as? String)?.trim() ?: ""
            return DeviceInfo(
                deviceName = s("DeviceName"),
                serialNumber = s("SerialNumber"),
                imei = s("Imei"),
                imsi = s("Imsi"),
                iccid = s("Iccid"),
                msisdn = s("Msisdn"),
                softwareVersion = s("SoftwareVersion"),
                hardwareVersion = s("HardwareVersion"),
                productFamily = s("ProductFamily"),
                classify = s("Classify"),
                workmode = s("workmode")
            )
        }
    }
}

/** Ajustes actuales de net/net-mode. */
data class NetModeSettings(
    val lteBand: String,
    val networkBand: String,
    val networkMode: String
) {
    companion object {
        fun fromResponse(data: Map<String, Any?>?): NetModeSettings? {
            if (data == null) return null
            val lte = (data["LTEBand"] as? String)?.trim() ?: ""
            val settings = NetModeSettings(
                lte,
                (data["NetworkBand"] as? String)?.trim() ?: "",
                (data["NetworkMode"] as? String)?.trim() ?: ""
            )
            return if (settings.complete) settings else null
        }
    }

    val complete: Boolean
        get() = parseHexMask(lteBand) != null &&
            parseHexMask(networkBand) != null &&
            networkMode.all { it.code in 0..127 } &&
            networkMode.all { it.isDigit() } &&
            networkMode.isNotEmpty()

    val lteMask: Long
        get() = parseHexMask(lteBand) ?: 0L
}

/** Qué se escribirá exactamente en net/net-mode. */
data class BandLockPlan(
    val lteband: String,
    val networkband: String,
    val networkmode: String,
    val expected: NetModeSettings? = null
)

/** Ajustes del módem leídos para la pantalla Red. */
data class RouterConfig(
    val netMode: NetModeSettings?,
    /** [] = AUTO, null = no leído */
    val locked: List<Int>?,
    val antenna: Int?
)
