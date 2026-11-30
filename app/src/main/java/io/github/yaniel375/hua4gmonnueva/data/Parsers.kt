package io.github.yaniel375.hua4gmonnueva.data

/**
 * Análisis y formato de las cadenas crudas del router Huawei,
 * portado de core/parsers.py. Funciones puras, sin efectos.
 *
 * Unidad de frecuencia: «MHz» (decisión: nunca «МГц», H-10).
 */

// Validación básica IPv4. La comprobación completa de rango está en isValidIp.
private val IpRegex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
// Número con signo de comparación opcional («>=-51dBm», «<-140dBm») y sufijo de unidades.
private val NumberRegex = Regex("""(?:[<>]=?)?\s*(-?\d+(?:\.\d+)?)\s*[a-zA-Z%/]*""")
private val BandwidthRegex = Regex("""\d+(?:\.\d+)?\s*MHz""", RegexOption.IGNORE_CASE)

fun isValidIp(s: String): Boolean {
    if (s.isEmpty() || !IpRegex.matches(s)) return false
    return try {
        val parts = s.split(".").map { it.toInt() }
        parts.size == 4 && parts.all { it in 0..255 }
    } catch (_: NumberFormatException) {
        false
    }
}

/** Extracción estricta de un número. Entiende valores límite («>=-51dBm»). */
fun extractNumber(value: Any?): Double? {
    if (value == null || value is Boolean) return null
    if (value is Number) return value.toDouble()
    val s = value.toString().trim()
    if (s.isEmpty() || s in setOf("-", "--", "None", "N/A", "NA")) return null
    val m = NumberRegex.matchEntire(s) ?: return null
    return m.groupValues[1].toDoubleOrNull()
}

/** Entero a partir de un valor crudo del API (con unidades o sin ellas). */
fun toInt(value: Any?): Int? {
    val n = extractNumber(value) ?: return null
    return if (n == kotlin.math.floor(n) && n >= Int.MIN_VALUE && n <= Int.MAX_VALUE) n.toInt() else null
}

/**
 * Entero largo a partir de un valor crudo del API. Los contadores
 * de tráfico (TotalDownload, CurrentMonthDownload…) superan 2 GB
 * con facilidad y no caben en un Int: `toInt` devolvería null.
 */
fun toLong(value: Any?): Long? {
    val n = extractNumber(value) ?: return null
    return if (n == kotlin.math.floor(n) && n >= Long.MIN_VALUE && n <= Long.MAX_VALUE) n.toLong() else null
}

/** cell_id (ECI) → (eNodeB, sector). */
fun parseCellId(raw: Any?): Pair<Int?, Int?> {
    if (raw == null || raw == "") return null to null
    val s = raw.toString().trim()
    val cid = try {
        if (s.startsWith("0x", ignoreCase = true) || s.any { it in "abcdefABCDEF" }) {
            s.toLong(16)
        } else {
            s.toLong()
        }
    } catch (_: NumberFormatException) {
        return null to null
    }
    // Se descartan valores «malos» y todo lo más ancho de 28 bits (no es ECI LTE).
    if (cid <= 0 || cid > 0x0FFFFFFFL) return null to null
    return (cid / 256).toInt() to (cid % 256).toInt()
}

/** NR Cell Identity (36 bits) o null. */
fun parseNci(raw: Any?): Long? {
    if (raw == null || raw == "") return null
    val s = raw.toString().trim()
    val nci = try {
        if (s.startsWith("0x", ignoreCase = true) || s.any { it in "abcdefABCDEF" }) {
            s.toLong(16)
        } else {
            s.toLong()
        }
    } catch (_: NumberFormatException) {
        return null
    }
    if (nci <= 0 || nci >= (1L shl 36)) return null
    return nci
}

fun parseAntennaValue(label: String): Int? {
    val base = label.substringBefore("(").trim()
    AntennaMode.entries.firstOrNull { it.labelEs == base }?.let { return it.code }
    // Compatibilidad con las etiquetas rusas del núcleo original.
    mapOf("Авто" to 3, "Внутренняя" to 0, "Внешняя" to 1, "Смешанная" to 2)[base]?.let { return it }
    val m = Regex("""\((\d+)\)""").find(label)
    return m?.groupValues?.get(1)?.toIntOrNull()
}

/** EARFCN (canal DL) → número de banda LTE, o null si no está definido. */
fun earfcnToBand(earfcn: Any?): Int? {
    val e = try {
        earfcn.toString().toInt()
    } catch (_: Exception) {
        return null
    }
    for ((lo, hi, band) in EarfcnRanges) {
        if (e in lo..hi) return band
    }
    return null
}

/** Extrae el DL-EARFCN. El router puede dar un número (200) o una
 * cadena 'DL:200 UL:18200' — se toma el DL. */
fun dlEarfcn(earfcn: Any?): Int? {
    if (earfcn == null || earfcn == "" || earfcn == "-") return null
    val s = earfcn.toString()
    val m = Regex("""DL[:\s]*(\d+)""", RegexOption.IGNORE_CASE).find(s)
    if (m != null) return m.groupValues[1].toInt()
    val plain = Regex("""\s*\d+\s*""").matchEntire(s)
    return plain?.value?.trim()?.toIntOrNull()
}

/** Frecuencia central DL, MHz: F = F_DL_low + 0.1·(N_DL − N_Offs-DL). */
fun earfcnToFreqMhz(earfcn: Any?): Double? {
    val n = dlEarfcn(earfcn) ?: return null
    val band = earfcnToBand(n) ?: return null
    val info = LteBandTable[band] ?: return null
    return ((info.fLowMhz + 0.1 * (n - info.offsDl)) * 10).let {
        kotlin.math.round(it) / 10.0
    }
}

/** Etiqueta de banda para listas: 'B3 (1800 MHz)', 'B38 (TDD 2600)'. */
fun lteBandLabel(band: Int, mhz: String = "MHz"): String {
    val info = LteBandTable[band] ?: return "B$band"
    return when (info.duplex) {
        "TDD" -> "B$band (TDD ${info.name})"
        "SDL" -> "B$band (SDL ${info.name})"
        else -> if (info.name.all { it.isDigit() }) "B$band (${info.name} $mhz)" else "B$band (${info.name})"
    }
}

/** Bandas LTE activas: la primaria (por EARFCN) primero, luego el resto.
 * Del campo «band» solo se toman bandas plausibles: las soportadas por
 * el módem (known, de net/net-mode-list) o, si no se conocen, las
 * típicas de la región. Entiende "LTE BAND 7", "7", "B7", "B7+B20", "0x40". */
fun activeBands(bandRaw: Any?, earfcn: Any? = null, known: Iterable<Int>? = null): List<Int> {
    val allowed = if (known != null) known.toSet() else RegionBands.toSet()
    val primary = earfcnToBand(dlEarfcn(earfcn))

    val fromBand = mutableListOf<Int>()
    if (bandRaw != null && bandRaw != "" && bandRaw != "-") {
        val s = bandRaw.toString().trim()
        if (s.startsWith("0x", ignoreCase = true)) {
            val mask = s.substring(2).toLongOrNull(16) ?: 0L
            for (b in 1..63) {
                if (b in allowed && mask and (1L shl (b - 1)) != 0L) fromBand.add(b)
            }
        } else {
            // Se quita el ancho de canal («20MHz») para que 20 no sea la banda B20.
            val cleaned = BandwidthRegex.replace(s, " ")
            var found = Regex("""B(\d+)""").findAll(cleaned)
                .map { it.groupValues[1].toInt() }
                .filter { it in allowed }
                .toList()
            if (found.isEmpty()) {
                // Formatos sin 'B': "7", "7+20", "LTE BAND 20".
                found = Regex("""\d+""").findAll(cleaned)
                    .map { it.value.toInt() }
                    .filter { it in allowed }
                    .toList()
            }
            fromBand.addAll(found)
        }
    }

    val active = mutableListOf<Int>()
    if (primary != null) active.add(primary)
    for (n in fromBand) {
        if (n !in active) active.add(n)
    }
    return active
}

/** Lista de números de banda → 'B3 (1800+ MHz)' o 'CA: B3/1800+ + B1/2100'.
 * Nota heredada del núcleo (hallazgo B1 de la auditoría): la frecuencia
 * de B3 ya es "1800+", así que la forma CA muestra un doble «+»
 * («B3/1800+ + B1/2100»). Se porta tal cual; no es un error de este port. */
fun formatBandList(bands: Iterable<Int>): String {
    val dedup = bands.distinct()
    if (dedup.isEmpty()) return "-"
    if (dedup.size == 1) {
        val b = dedup[0]
        val freq = BandFreqMap[b] ?: ""
        if (freq.isEmpty()) return "B$b"
        val info = LteBandTable[b]
        return if (freq.all { it.isDigit() } && info != null) {
            "B$b ($freq MHz · ${info.duplex})"
        } else {
            "B$b ($freq MHz)"
        }
    }
    val parts = dedup.map { b ->
        val freq = BandFreqMap[b] ?: ""
        "B$b" + if (freq.isNotEmpty()) "/$freq" else ""
    }
    return "CA: " + parts.joinToString(" + ")
}

/** Etiqueta legible de la banda o bandas activas (ver activeBands). */
fun formatBandLabel(bandRaw: Any?, earfcn: Any? = null, known: Iterable<Int>? = null): String {
    val active = activeBands(bandRaw, earfcn, known)
    if (active.isNotEmpty()) return formatBandList(active)
    if (bandRaw != null && bandRaw != "" && bandRaw != "-") return bandRaw.toString().trim()
    return "-"
}

/** Primer valor no vacío de la lista de claves posibles. */
fun firstPresent(data: Any?, keys: Iterable<String>): Any? {
    if (data !is Map<*, *>) return null
    for (k in keys) {
        val v = data[k]
        if (v != null && v != "") return v
    }
    return null
}

// Límites superiores MCS para QPSK / 16QAM / 64QAM (3GPP TS 36.213).
private val McsBounds = mapOf(false to Triple(9, 16, 28), true to Triple(10, 20, 28))

/** Índice MCS → modulación según la tabla 64QAM (DL o UL). */
fun mcsToModulation(mcs: Any?, uplink: Boolean = false): String? {
    val n = extractNumber(mcs)?.toInt() ?: return null
    if (n < 0) return null
    val (qpsk, qam16, qam64) = McsBounds[uplink] ?: return null
    return when {
        n <= qpsk -> "QPSK"
        n <= qam16 -> "16QAM"
        n <= qam64 -> "64QAM"
        else -> null
    }
}

/** Modulación → forma compacta ('256QAM (MCS 27)', 'MCS 26/27'). */
fun formatModulation(raw: Any?, uplink: Boolean = false): String? {
    if (raw == null || raw == "") return null
    val s = raw.toString()
    val pairs = Regex("""(\d+)@(QPSK|\w*QAM)""", RegexOption.IGNORE_CASE).findAll(s).toList()
    if (pairs.isNotEmpty()) {
        val mcs = pairs.map { it.groupValues[1].toInt() }.toSortedSet()
        val qam = pairs.map { it.groupValues[2].uppercase() }.distinct()
        return "${qam.joinToString(" + ")} (MCS ${mcs.joinToString("/")})"
    }
    val codes = Regex(""":\s*(\d+)""").findAll(s).map { it.groupValues[1].toInt() }.toSortedSet()
    if (codes.isNotEmpty()) return "MCS ${codes.joinToString("/")}"
    val mod = mcsToModulation(raw, uplink)
    val number = extractNumber(raw)
    if (mod != null && number != null) return "$mod (MCS ${number.toInt()})"
    return null
}

// TM (Transmission Mode, 3GPP TS 36.213) — esquema de transmisión,
// NO número de antenas.
private val TmLabels: Map<Int, String> = mapOf(
    1 to "SISO",
    2 to "Tx diversity",
    3 to "MIMO open-loop",
    4 to "MIMO closed-loop",
    5 to "MU-MIMO",
    6 to "closed-loop rank 1",
    7 to "beamforming 1-layer",
    8 to "beamforming 2-layer",
    9 to "MIMO up to 8 layers",
    10 to "CoMP up to 8 layers"
)

/** 'TM[4]' / '4' / 'TM4' → 4. */
fun parseTm(value: Any?): Int? {
    if (value == null || value == "") return null
    val m = Regex("""(?:TM\[(\d+)\]|(?:TM)?(\d+))""", RegexOption.IGNORE_CASE)
        .matchEntire(value.toString().trim()) ?: return null
    val g = m.groupValues[1].ifEmpty { m.groupValues[2] }
    return g.toIntOrNull()
}

fun formatRank(rank: Int?): String {
    if (rank == null || rank !in 1..8) return "Sin datos confirmados"
    return when (rank) {
        1 -> "1 flujo"
        in 2..4 -> "$rank flujos"
        else -> "$rank flujos"
    }
}

/** 'TM[4]' / '4' → 'MIMO closed-loop [TM4]'. Lo desconocido, tal cual. */
fun formatMimo(value: Any?): String {
    if (value == null || value == "") return "-"
    val tm = parseTm(value) ?: return value.toString()
    if (tm == 3) return "TM3 — sin realimentación"
    if (tm == 4) return "TM4 — con realimentación"
    val label = TmLabels[tm]
    return if (label != null) "$label [TM$tm]" else "TM$tm"
}

/** Potencia PUSCH, dBm, de txpower ('PPusch:21dBm PPucch:9dBm' o '21dBm'). */
fun parsePuschPower(txpower: Any?): Double? {
    if (txpower == null || txpower == "") return null
    val s = txpower.toString()
    val m = Regex("""PPusch\s*:\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE).find(s)
    if (m != null) return m.groupValues[1].toDouble()
    return extractNumber(s)
}

/** Cadena hex de máscara sin '0x' ('80045') → Long. */
fun parseHexMask(value: Any?): Long? {
    if (value == null || value == "") return null
    var s = value.toString().trim()
    if (s.startsWith("0x", ignoreCase = true)) s = s.substring(2)
    return try {
        val v = s.toLong(16)
        if (v >= 0) v else null
    } catch (_: NumberFormatException) {
        null
    }
}

/** Máscara de bits LTEBand → números de banda (bit N−1 = banda N). */
fun maskToBands(mask: Long): List<Int> =
    (1..63).filter { mask and (1L shl (it - 1)) != 0L }

/** Números de banda → máscara LTEBand. */
fun bandsToMask(bands: Iterable<Int>): Long {
    var mask = 0L
    for (b in bands) {
        val band = b.toInt()
        require(band in 1..63) { "Banda LTE $band fuera del rango de la máscara 1..63" }
        mask = mask or (1L shl (band - 1))
    }
    return mask
}

/** Máscara LTE del router → bandas fijadas.
 * Devuelve lista de números; [] = AUTO (todas las bandas);
 * null = no se pudo interpretar la máscara. */
fun bandsFromMask(mask: Any?, supportedMask: Long? = null): List<Int>? {
    val value = parseHexMask(mask) ?: return null
    if (value <= 0) return null
    if (supportedMask != null && supportedMask != 0L &&
        (value and supportedMask) == supportedMask
    ) return emptyList()
    if ((value and LteAllMask) == LteAllMask) return emptyList()
    return maskToBands(value)
}

private fun asList(value: Any?): List<Any?> = when (value) {
    null -> emptyList()
    is List<*> -> value
    else -> listOf(value)
}

/** Bandas que soporta el módem, de net/net-mode-list. */
fun parseSupportedBands(netModeList: Any?): List<Int> {
    if (netModeList !is Map<*, *>) return emptyList()
    val container = netModeList["LTEBandList"] as? Map<*, *> ?: return emptyList()
    val found = mutableSetOf<Int>()
    for (item in asList(container["LTEBand"])) {
        if (item !is Map<*, *>) continue
        val name = (item["Name"] as? String) ?: ""
        if ("ALL" in name.uppercase()) continue // «LTE ALL» no es una banda del módem
        val value = parseHexMask(item["Value"])
        if (value != null && value > 0 && value < LteAllMask) {
            found.addAll(maskToBands(value))
        }
        found.addAll(
            Regex("""BC\s*(\d+)""", RegexOption.IGNORE_CASE).findAll(name)
                .map { it.groupValues[1].toInt() }
                .filter { it in 1..63 }
        )
    }
    return found.sorted()
}

/** Códigos de modo de red que soporta el módem (AccessList → Access). */
fun parseAccessModes(netModeList: Any?): List<String> {
    if (netModeList !is Map<*, *>) return emptyList()
    val container = netModeList["AccessList"] as? Map<*, *> ?: return emptyList()
    return asList(container["Access"])
        .map { it.toString().trim() }
        .filter { it.isNotEmpty() }
}

/** Extrae el código de modo de antena (0..3) de la respuesta Huawei API. */
fun parseAntennaResponse(res: Any?): Int? {
    if (res == null) return null
    if (res !is Map<*, *>) {
        val n = extractNumber(res)
        return if (n != null && n >= 0 && n <= 3) n.toInt() else null
    }
    val known = listOf(
        "antennatype", "antenna_type", "antennaType", "AntennaType",
        "curtype", "type", "Type", "mode", "Mode", "antennamode"
    )
    for (k in known) {
        if (k in res) {
            val n = extractNumber(res[k])
            if (n != null && n >= 0 && n <= 3) return n.toInt()
        }
    }
    for ((k, v) in res) {
        val kl = k.toString().lowercase()
        if ("antenna" in kl || "type" in kl || "mode" in kl) {
            val n = extractNumber(v)
            if (n != null && n >= 0 && n <= 3) return n.toInt()
        }
    }
    return null
}
