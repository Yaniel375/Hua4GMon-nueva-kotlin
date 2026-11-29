package io.github.yaniel375.hua4gmonnueva.data

/**
 * Band Lock: planificación segura de la escritura en net/net-mode,
 * portado de core/band_lock.py.
 *
 * Principio «primero leer»: NetworkBand (2G/3G) y el modo de red se
 * toman de los ajustes actuales del router — solo cambia lo que pidió
 * el usuario. Al conectar se guarda una foto de los ajustes originales
 * para «Volver como estaba». «AUTO» activa todas las bandas LTE sin
 * tocar el modo de red. Tras escribir, los ajustes se releen y se
 * comparan.
 */

fun modemSupports5g(accessModes: Iterable<String>): Boolean =
    accessModes.any { "08" in it }

/** Bandas fijadas en el módem: [] = AUTO, null = desconocido. */
fun lockedBands(settings: NetModeSettings?, supported: Iterable<Int> = emptyList()): List<Int>? {
    if (settings == null) return null
    val sup = supported.toList()
    return bandsFromMask(settings.lteBand, if (sup.isNotEmpty()) bandsToMask(sup) else null)
}

/** Plan para fijar bandas LTE. forceLteOnly = modo «solo 4G»
 * (comportamiento anterior, para módems LTE). Para módems 5G se pasa
 * false: el modo de red no cambia y el 5G no se apaga. */
fun planLock(
    current: NetModeSettings?,
    bands: Iterable<Int>,
    forceLteOnly: Boolean
): BandLockPlan {
    val mask = bandsToMask(bands)
    if (mask == 0L) throw IllegalArgumentException("No se eligió ninguna banda")
    if (current == null || !current.complete) throw NetModeUnavailableException()
    val mode = if (forceLteOnly) NetModeLteOnly else current.networkMode
    return BandLockPlan(mask.toString(16).uppercase(), current.networkBand, mode, current)
}

/** Todas las bandas LTE. El modo de red es el de antes del programa (o el actual). */
fun planAuto(current: NetModeSettings?, original: NetModeSettings?): BandLockPlan {
    if (current == null || !current.complete) throw NetModeUnavailableException()
    val mode = if (original != null && original.complete) original.networkMode else current.networkMode
    return BandLockPlan(LteBandAutoAll, current.networkBand, mode, current)
}

/** Restauración exacta de los ajustes leídos al conectar. */
fun planRestore(original: NetModeSettings): BandLockPlan {
    if (!original.complete) throw NetModeUnavailableException()
    return BandLockPlan(original.lteBand, original.networkBand, original.networkMode)
}

/** ¿Coincide lo escrito con lo que devolvió el router al releer? */
fun verify(
    plan: BandLockPlan,
    readBack: NetModeSettings?,
    supported: Iterable<Int> = emptyList()
): Boolean {
    if (readBack == null) return false
    if (readBack.networkMode != plan.networkmode ||
        parseHexMask(readBack.networkBand) != parseHexMask(plan.networkband) ||
        parseHexMask(plan.networkband) == null
    ) return false
    val want = parseHexMask(plan.lteband) ?: 0L
    val got = readBack.lteMask
    if ((want and LteAllMask) == LteAllMask) {
        // «Todas las bandas»: parte del firmware guarda la máscara de las soportadas.
        val supportedMask = bandsToMask(supported.filter { it in 1..63 })
        return (got and LteAllMask) == LteAllMask ||
            (supportedMask != 0L && (got and supportedMask) == supportedMask)
    }
    return got == want
}

/** Bandas para la lista de Band Lock: las vistas en el aire, primero.
 * Si el módem no informó de las soportadas: las típicas de la región
 * más las vistas en el aire. */
fun lockableBands(
    supported: Iterable<Int>,
    observed: Iterable<Int>,
    fallback: Iterable<Int> = RegionBands
): List<Int> {
    val sup = supported.toSortedSet()
    val seen = observed.toSortedSet().filter { it in 1..63 }
    val base = if (sup.isNotEmpty()) sup.toList() else (fallback.toSet() + seen).sorted()
    val first = seen.filter { it in base }
    return first + base.filter { it !in first }
}

/** Advertencias antes de aplicar (ya en español). */
fun lockWarnings(bands: Iterable<Int>, snap: Snapshot?): List<String> {
    val chosen = bands.toSet()
    val warnings = mutableListOf<String>()
    if (snap == null || snap.bands.isEmpty()) return warnings
    val primary = snap.bands[0]
    val secondary = snap.bands.drop(1)
    if (primary !in chosen) {
        warnings.add(
            "La banda actual B$primary queda excluida — la conexión se " +
                "perderá hasta que el módem se vuelva a registrar."
        )
    }
    val lost = secondary.filter { it !in chosen }
    if (lost.isNotEmpty() && primary in chosen) {
        warnings.add(
            "La agregación de portadoras se perderá: no se seleccionaron " +
                lost.joinToString(", ") { "B$it" } + "."
        )
    }
    return warnings
}
