package io.github.yaniel375.hua4gmonnueva.data

/**
 * Datos crudos del router → Snapshot, portado de core/models.py.
 * Los nombres de campo varían entre firmwares: todas las variantes
 * se resuelven aquí, en un solo sitio; la UI solo usa Snapshot.
 */

private fun strValue(data: Map<String, Any?>, keys: Iterable<String>): String {
    val v = firstPresent(data, keys)
    return if (v != null) v.toString().trim() else ""
}

private fun flagValue(value: Any?): Boolean? {
    val n = toInt(value) ?: return null
    return n != 0
}

fun operatorName(plmn: String, fullName: String = ""): String {
    if (fullName.isNotEmpty()) return fullName
    return PlmnMap[plmn] ?: ""
}

/** Datos crudos → Snapshot.
 * knownBands: bandas soportadas por el módem (de net/net-mode-list);
 * filtro de plausibilidad para el campo band. */
fun buildSnapshot(raw: Map<String, Any?>, knownBands: Iterable<Int>? = null): Snapshot {
    val data = raw.toMap()
    val metrics = Metrics.associateWith { extractNumber(data[it]) }
    val nr = NrMetrics.associateWith { extractNumber(firstPresent(data, NrKeys[it] ?: emptyList())) }
    val hasLte = metrics["rsrp"] != null || metrics["sinr"] != null
    val hasNr = nr["nr_rsrp"] != null || nr["nr_sinr"] != null

    val earfcnRaw = strValue(data, listOf("earfcn", "Earfcn"))
    val earfcn = dlEarfcn(earfcnRaw)

    var enodeb: Int?
    var sector: Int?
    parseCellId(data["cell_id"]).let { (e, s) ->
        enodeb = e
        sector = s
    }
    if (enodeb == null) {
        enodeb = toInt(firstPresent(data, listOf("enodeb_id", "eNodeB")))
    }
    var nci = parseNci(firstPresent(data, NrKeys["nr_cell_id"] ?: emptyList()))
    if (nci == null && enodeb == null) {
        // El campo cell_id es más ancho de 28 bits: es un NCI 5G SA.
        nci = parseNci(data["cell_id"])
    }

    val bandRaw = strValue(data, listOf("band"))
    val netEx = toInt(data["CurrentNetworkTypeEx"])
    var bands = if (hasLte) activeBands(bandRaw, earfcnRaw, knownBands) else emptyList()
    var carriers = if (hasLte) parseLteCarriers(bandRaw) else emptyList()
    if (carriers.isNotEmpty() && earfcn != null && carriers[0].earfcn != earfcn) {
        carriers = emptyList() // Lecturas inconsistentes: no se afirma la agregación.
    }
    var ca = detectCa(netEx, maxOf(bands.size, carriers.size))
    if (ca == false) {
        // La fuente autorizada dice «sin CA»: no se emiten bandas de más.
        bands = bands.take(1)
        carriers = carriers.take(1)
    }

    var plmn = strValue(data, listOf("Numeric", "plmn"))
    var fullName = strValue(data, listOf("FullName", "ShortName"))

    // Estado de servicio HiLink: 0=sin servicio, 1=limitado, 2=normal,
    // 3=limitado regional. Un código desconocido nunca significa registrado.
    val service = toInt(data["ServiceStatus"])
    val connection = toInt(data["ConnectionStatus"])
    val sim = toInt(data["SimStatus"])
    var registration = "unknown"
    if (service in listOf(0, 1, 3) || sim in listOf(0, 3, 4, 255)) {
        registration = "unregistered"
    } else if (service == 2 || (service == null && connection == 901)) {
        registration = "registered"
    }
    // E-L04: la incertidumbre anula el registro, SALVO cuando el
    // endpoint `monitoring/status` no existe en este firmware
    // (`_network_status_unsupported`): entonces «unknown» es falta
    // de datos, no «sin servicio», y no se pisa un registro que
    // haya llegado por otra fuente (p. ej. `device/signal`).
    if (data["_network_uncertain"] == true && data["_network_status_unsupported"] != true) {
        registration = "unknown"
        if ("_observed_plmn" in data) {
            plmn = data["_observed_plmn"].toString()
            fullName = ""
        }
    }

    var matrix = (data["mimo"] as? String ?: "").trim().lowercase()
        .replace("×", "x").replace(" ", "")
    val dims = matrix.split("x")
    if (dims.size != 2 || dims.any { it !in setOf("1", "2", "4", "8") }) {
        matrix = ""
    }
    val nrRankRaw = (data["nrrank"] as? String ?: "").trim()
    val nrRank = if (nrRankRaw in (1..8).map { it.toString() }) nrRankRaw.toInt() else null

    return Snapshot(
        registration = registration,
        connection = connection,
        rsrp = metrics["rsrp"],
        rssi = metrics["rssi"],
        sinr = metrics["sinr"],
        rsrq = metrics["rsrq"],
        nrRsrp = nr["nr_rsrp"],
        nrSinr = nr["nr_sinr"],
        nrRsrq = nr["nr_rsrq"],
        nrArfcn = toInt(firstPresent(data, NrKeys["nr_arfcn"] ?: emptyList())),
        nrPci = toInt(firstPresent(data, NrKeys["nr_pci"] ?: emptyList())),
        nrBand = strValue(data, NrKeys["nr_band"] ?: emptyList()),
        nrBandwidth = strValue(data, NrKeys["nr_bandwidth"] ?: emptyList()),
        nci = nci,
        earfcnRaw = earfcnRaw,
        earfcn = earfcn,
        freqMhz = earfcnToFreqMhz(earfcn),
        pci = toInt(data["pci"]),
        cellId = if (enodeb != null && sector != null) enodeb!! * 256 + sector!! else null,
        enodeb = enodeb,
        sector = sector,
        tac = strValue(data, listOf("tac", "TAC")),
        bandRaw = bandRaw,
        bands = bands,
        lteCarriers = carriers,
        bandLabel = when {
            carriers.size > 1 -> "CA: " + carriers.joinToString("+") { "B${it.band}" }
            bands.isNotEmpty() -> formatBandList(bands)
            else -> bandRaw.ifEmpty { "-" }
        },
        plmn = plmn,
        operator = operatorName(plmn, fullName),
        networkTypeEx = netEx,
        rat = classifyRat(netEx, hasLte, hasNr),
        ca = ca,
        dlBandwidth = strValue(data, listOf("dlbandwidth")),
        ulBandwidth = strValue(data, listOf("ulbandwidth")),
        dlMcs = strValue(data, listOf("dl_mcs", "dlmcs", "dlMcs")),
        ulMcs = strValue(data, listOf("ul_mcs", "ulmcs", "ulMcs")),
        cqi0 = toInt(data["cqi0"]),
        cqi1 = toInt(data["cqi1"]),
        tm = parseTm(firstPresent(data, listOf("transmode", "TransMode"))),
        transmode = strValue(data, listOf("transmode", "TransMode")),
        mimoMatrix = matrix,
        nrRank = nrRank,
        txpower = strValue(data, listOf("txpower", "TxPower", "tx_power")),
        puschDbm = parsePuschPower(firstPresent(data, listOf("txpower", "TxPower", "tx_power"))),
        rrc = strValue(data, listOf("rrc_status")),
        temperature = strValue(data, listOf("Temperature")),
        dlRate = toInt(data["CurrentDownloadRate"]),
        ulRate = toInt(data["CurrentUploadRate"]),
        totalDl = toLong(data["TotalDownload"]),
        totalUl = toLong(data["TotalUpload"]),
        connectTime = toInt(firstPresent(data, listOf("CurrentConnectTime", "ConnectionTime"))),
        monthDl = toLong(data["CurrentMonthDownload"]),
        monthUl = toLong(data["CurrentMonthUpload"]),
        dataEnabled = flagValue(data["dataswitch"]),
        raw = data
    )
}
