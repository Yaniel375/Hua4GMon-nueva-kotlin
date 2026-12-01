package io.github.yaniel375.hua4gmonnueva.data

/**
 * Tecnología de conexión (RAT) y agregación de portadoras,
 * portado de core/signal_analysis.py.
 *
 * Solo quedan las dos funciones que usa el núcleo vivo
 * (`SnapshotBuilder`): el resto de la capa — evaluación de señal
 * (`evaluateSignal`, `curveScore`, `calculateOverallHealth`),
 * MIMO, uplink, consejos y gráficos (`GraphViewport`,
 * `GestureViewport`) — no tenía ningún llamador en todo el
 * proyecto y se borró en la auditoría 360° (coordinador,
 * 2026-12-01). La salud que muestra Señal la calcula
 * `SignalState`, no esta capa; la segunda fórmula de salud que
 * había aquí divergía de la de `SignalState`. El original íntegro
 * queda en el backup
 * `Hua4GMon-nueva-kotlin-backup-auditoria-360-2026-12-01`.
 * En `Constants.kt` se borraron con ella `SignalThreshold`,
 * `SignalThresholds`, `HealthCurves`, `ParamRanges` y
 * `GraphMinSpan`, que solo usaba esta capa.
 */

// =========================================================
// Tecnología (RAT) y CA
// =========================================================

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
