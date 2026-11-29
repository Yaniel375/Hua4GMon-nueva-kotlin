package io.github.yaniel375.hua4gmonnueva.data

/** Portadoras LTE explícitas de la descripción de banda de Huawei,
 * no celdas vecinas (core/carriers.py). */
fun parseLteCarriers(raw: String): List<LteCarrier> {
    // Formato observado: 20MHz@2850(B7) + 20MHz@3048(B7).
    // Un «B7+B7» simple no identifica dos portadoras distintas.
    if (raw.split("+").size > 16) return emptyList()
    val result = mutableListOf<LteCarrier>()
    val pattern = Regex("""\s*(\d+(?:\.\d+)?)MHz@(\d+)\(B(\d+)\)\s*""", RegexOption.IGNORE_CASE)
    for (part in raw.split("+").take(16)) {
        val match = pattern.matchEntire(part) ?: return emptyList()
        val width = match.groupValues[1].toDouble()
        val channel = match.groupValues[2].toInt()
        val band = match.groupValues[3].toInt()
        if (width !in setOf(1.4, 3.0, 5.0, 10.0, 15.0, 20.0) ||
            earfcnToBand(channel) != band
        ) return emptyList()
        if (result.any { it.earfcn == channel }) return emptyList()
        result.add(LteCarrier(band, channel, width))
    }
    return result
}
