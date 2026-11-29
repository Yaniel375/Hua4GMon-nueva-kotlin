package io.github.yaniel375.hua4gmonnueva.data

/**
 * Tablas y constantes de referencia, portadas de core/constants.py.
 *
 * Solo datos, sin funciones con efectos. Las decisiones de la
 * purificación ya están aplicadas aquí: REGION_BANDS no incluye B28
 * (decidido: no adaptar el núcleo a Cuba) y los hosts de las listas
 * blancas son los rusos del núcleo original (decidido: no cambiarlos).
 */

// =========================================================
// Operadores (PLMN)
// =========================================================
// Referencia de reserva: el nombre viene primero del router
// (net/current-plmn → FullName/ShortName). Sin 36801 (CUBACEL),
// como en el núcleo original.
val PlmnMap: Map<String, String> = mapOf(
    // Rusia (MCC=250)
    "25001" to "МТС", "25002" to "МегаФон", "25011" to "Yota",
    "25020" to "Tele2", "25027" to "Летай", "25035" to "Мотив",
    "25039" to "Ростелеком", "25099" to "Билайн",
    // Bielorrusia (MCC=257)
    "25701" to "A1 BY", "25702" to "MTS BY", "25704" to "life:)",
    // Kazajistán (MCC=401)
    "40101" to "Beeline KZ", "40102" to "Kcell", "40177" to "Tele2 KZ",
    // Ucrania (MCC=255)
    "25501" to "Vodafone UA", "25502" to "Kyivstar", "25503" to "Kyivstar",
    "25506" to "lifecell"
)

// =========================================================
// Bandas LTE (3GPP TS 36.101, tabla 5.7.3-1)
// =========================================================
// banda → (nombre nominal, dúplex, F_DL_low MHz, N_Offs-DL, N_DL_max)
data class LteBandInfo(
    val name: String,
    val duplex: String,
    val fLowMhz: Double,
    val offsDl: Int,
    val nDlMax: Int
)

val LteBandTable: Map<Int, LteBandInfo> = mapOf(
    1 to LteBandInfo("2100", "FDD", 2110.0, 0, 599),
    2 to LteBandInfo("1900 PCS", "FDD", 1930.0, 600, 1199),
    3 to LteBandInfo("1800", "FDD", 1805.0, 1200, 1949),
    4 to LteBandInfo("AWS-1", "FDD", 2110.0, 1950, 2399),
    5 to LteBandInfo("850", "FDD", 869.0, 2400, 2649),
    6 to LteBandInfo("850 JP", "FDD", 875.0, 2650, 2749),
    7 to LteBandInfo("2600", "FDD", 2620.0, 2750, 3449),
    8 to LteBandInfo("900", "FDD", 925.0, 3450, 3799),
    9 to LteBandInfo("1800 JP", "FDD", 1844.9, 3800, 4149),
    10 to LteBandInfo("AWS-1+", "FDD", 2110.0, 4150, 4749),
    11 to LteBandInfo("1500 L", "FDD", 1475.9, 4750, 4949),
    12 to LteBandInfo("700 a", "FDD", 729.0, 5010, 5179),
    13 to LteBandInfo("700 c", "FDD", 746.0, 5180, 5279),
    14 to LteBandInfo("700 PS", "FDD", 758.0, 5280, 5379),
    17 to LteBandInfo("700 b", "FDD", 734.0, 5730, 5849),
    18 to LteBandInfo("850 L", "FDD", 860.0, 5850, 5999),
    19 to LteBandInfo("850 U", "FDD", 875.0, 6000, 6149),
    20 to LteBandInfo("800", "FDD", 791.0, 6150, 6449),
    21 to LteBandInfo("1500 U", "FDD", 1495.9, 6450, 6599),
    22 to LteBandInfo("3500", "FDD", 3510.0, 6600, 7399),
    23 to LteBandInfo("2000 S", "FDD", 2180.0, 7500, 7699),
    24 to LteBandInfo("1600 L", "FDD", 1525.0, 7700, 8039),
    25 to LteBandInfo("1900+", "FDD", 1930.0, 8040, 8689),
    26 to LteBandInfo("850+", "FDD", 859.0, 8690, 9039),
    27 to LteBandInfo("800 SMR", "FDD", 852.0, 9040, 9209),
    28 to LteBandInfo("700 APT", "FDD", 758.0, 9210, 9659),
    29 to LteBandInfo("700 d", "SDL", 717.0, 9660, 9769),
    30 to LteBandInfo("2300 WCS", "FDD", 2350.0, 9770, 9869),
    31 to LteBandInfo("450", "FDD", 462.5, 9870, 9919),
    32 to LteBandInfo("1500 L", "SDL", 1452.0, 9920, 10359),
    33 to LteBandInfo("1900", "TDD", 1900.0, 36000, 36199),
    34 to LteBandInfo("2000", "TDD", 2010.0, 36200, 36349),
    35 to LteBandInfo("1900 PCS", "TDD", 1850.0, 36350, 36949),
    36 to LteBandInfo("1900 PCS", "TDD", 1930.0, 36950, 37549),
    37 to LteBandInfo("1900 PCS", "TDD", 1910.0, 37550, 37749),
    38 to LteBandInfo("2600", "TDD", 2570.0, 37750, 38249),
    39 to LteBandInfo("1900+", "TDD", 1880.0, 38250, 38649),
    40 to LteBandInfo("2300", "TDD", 2300.0, 38650, 39649),
    41 to LteBandInfo("2500", "TDD", 2496.0, 39650, 41589),
    42 to LteBandInfo("3500", "TDD", 3400.0, 41590, 43589),
    43 to LteBandInfo("3700", "TDD", 3600.0, 43590, 45589),
    44 to LteBandInfo("700 APT", "TDD", 703.0, 45590, 46589),
    45 to LteBandInfo("1500", "TDD", 1447.0, 46590, 46789),
    46 to LteBandInfo("5200", "TDD", 5150.0, 46790, 54539),
    47 to LteBandInfo("5900", "TDD", 5855.0, 54540, 55239),
    48 to LteBandInfo("3600", "TDD", 3550.0, 55240, 56739),
    49 to LteBandInfo("3600", "TDD", 3550.0, 56740, 58239),
    50 to LteBandInfo("1500 L", "TDD", 1432.0, 58240, 59089),
    51 to LteBandInfo("1500 L", "TDD", 1427.0, 59090, 59139),
    52 to LteBandInfo("3300", "TDD", 3300.0, 59140, 60139),
    53 to LteBandInfo("2400 S", "TDD", 2483.5, 60140, 60254),
    54 to LteBandInfo("1670", "TDD", 1670.0, 60255, 60304),
    65 to LteBandInfo("2100+", "FDD", 2110.0, 65536, 66435),
    66 to LteBandInfo("AWS-3", "FDD", 2110.0, 66436, 67335),
    67 to LteBandInfo("700 EU", "SDL", 738.0, 67336, 67535),
    68 to LteBandInfo("700 ME", "FDD", 753.0, 67536, 67835),
    69 to LteBandInfo("2600", "SDL", 2570.0, 67836, 68335),
    70 to LteBandInfo("AWS-4", "FDD", 1995.0, 68336, 68585),
    71 to LteBandInfo("600", "FDD", 617.0, 68586, 68935),
    72 to LteBandInfo("450 PMR", "FDD", 461.0, 68936, 68985),
    73 to LteBandInfo("450 APAC", "FDD", 460.0, 68986, 69035),
    74 to LteBandInfo("1500 L", "FDD", 1475.0, 69036, 69465),
    75 to LteBandInfo("1500 L+", "SDL", 1432.0, 69466, 70315),
    76 to LteBandInfo("1500 L", "SDL", 1427.0, 70316, 70365),
    85 to LteBandInfo("700 a+", "FDD", 728.0, 70366, 70545),
    87 to LteBandInfo("410", "FDD", 420.0, 70546, 70595),
    88 to LteBandInfo("410+", "FDD", 422.0, 70596, 70645)
)

// Rangos EARFCN (downlink) → banda, derivados de la tabla.
val EarfcnRanges: List<Triple<Int, Int, Int>> = LteBandTable.entries
    .map { (band, info) -> Triple(info.offsDl, info.nDlMax, band) }
    .sortedBy { it.first }

// Bandas usadas en la región del núcleo original. Sin B28: la banda
// cubana quedaría filtrada cuando el módem no reporta las soportadas
// (decisión tomada: no adaptar el núcleo a Cuba).
val RegionBands: List<Int> = listOf(1, 3, 5, 7, 8, 20, 38, 40, 41)

// Abreviatura de frecuencia para la forma compacta «CA: B3/1800+ + B1/2100».
val BandFreqMap: Map<Int, String> = mapOf(
    1 to "2100", 2 to "1900PCS", 3 to "1800+", 4 to "AWS-1", 5 to "850",
    7 to "2600", 8 to "900", 12 to "700a", 13 to "700c", 17 to "700b",
    18 to "850Lower", 19 to "850Upper", 20 to "800", 25 to "1900+",
    26 to "850+", 28 to "700APT", 31 to "450", 32 to "L-band",
    38 to "TDD2600", 39 to "TDD1900+", 40 to "TDD2300", 41 to "TDD2500",
    42 to "TDD3500", 43 to "TDD3700", 66 to "AWS-3", 71 to "600"
)

// Códigos de modo de antena — enum oficial huawei-lte-api
// (AntennaTypeEnum): 0 interna, 1 externa (ambos puertos),
// 2 externa solo puerto 1 («mixta»), 3 auto.
enum class AntennaMode(val code: Int, val labelEs: String) {
    INTERNAL(0, "Interna"),
    EXTERNAL_BOTH(1, "Externa"),
    EXTERNAL_1(2, "Mixta"),
    AUTO(3, "Auto");

    companion object {
        fun fromCode(code: Int?): AntennaMode? = entries.firstOrNull { it.code == code }
    }
}

// =========================================================
// Modos de red y máscaras para net/net-mode
// =========================================================

const val NetModeLteOnly: String = "03"
const val NetModeAuto: String = "00"
const val LteBandAutoAll: String = "7FFFFFFFFFFFFFFF" // todos los LTE (63 bits)
const val LteAllMask: Long = 0x7FFFFFFFFFFFFFFFL
const val NetBandAutoMask: String = "3FFFFFFF" // 2G/3G: todo

// Tipo de red de monitoring/status → CurrentNetworkTypeEx.
val NetworkTypeExRat: Map<Int, String> = mapOf(
    0 to "none",
    1 to "2g", 2 to "2g", 3 to "2g",
    41 to "3g", 42 to "3g", 43 to "3g", 44 to "3g", 45 to "3g", 46 to "3g",
    61 to "3g", 62 to "3g", 63 to "3g", 64 to "3g", 65 to "3g",
    101 to "lte",
    1011 to "lte_ca"
)

// =========================================================
// Comprobación de «listas blancas»
// =========================================================
// Sitios que SIEMPRE están en las listas blancas de los operadores
// (decidido: se mantienen los del núcleo original).
val WhitelistHostsRu: List<Pair<String, Int>> = listOf(
    "gosuslugi.ru" to 443,
    "sber.ru" to 443,
    "mos.ru" to 443
)
// Sitios neutrales: ni bloqueados ni en listas blancas.
val ControlHostsNeutral: List<Pair<String, Int>> = listOf(
    "example.com" to 443,
    "duckduckgo.com" to 443,
    "httpbin.org" to 443
)
const val WlCheckTimeoutSeconds: Double = 2.5

// =========================================================
// Umbrales para evaluar la calidad de la señal
// =========================================================
// (valor mínimo, etiqueta, color, porcentaje). La última entrada con
// minValue == null es el fallback.
data class SignalThreshold(
    val minValue: Double?,
    val labelEs: String,
    val colorHex: String,
    val percent: Int
)

val SignalThresholds: Map<String, List<SignalThreshold>> = mapOf(
    "rsrp" to listOf(
        SignalThreshold(-80.0, "Excelente", "#00b894", 100),
        SignalThreshold(-90.0, "Buena", "#2ecc71", 80),
        SignalThreshold(-100.0, "Media", "#fdcb6e", 50),
        SignalThreshold(null, "Mala", "#d63031", 15)
    ),
    "sinr" to listOf(
        SignalThreshold(20.0, "Ideal", "#00b894", 100),
        SignalThreshold(13.0, "Buena", "#2ecc71", 75),
        SignalThreshold(0.0, "Ruidosa", "#fdcb6e", 40),
        SignalThreshold(null, "Crítico", "#d63031", 5)
    ),
    "rssi" to listOf(
        SignalThreshold(-65.0, "Fuerte", "#00b894", 100),
        SignalThreshold(-75.0, "Normal", "#2ecc71", 75),
        SignalThreshold(-85.0, "Débil", "#fdcb6e", 45),
        SignalThreshold(null, "Muy débil", "#d63031", 10)
    ),
    // RSRQ refleja carga de la celda e interferencia, no «pérdidas».
    "rsrq" to listOf(
        SignalThreshold(-10.0, "Excelente", "#00b894", 100),
        SignalThreshold(-15.0, "Buena", "#2ecc71", 70),
        SignalThreshold(-20.0, "Carga/interferencia", "#fdcb6e", 40),
        SignalThreshold(null, "Mala", "#d63031", 10)
    )
)

// Puntos de referencia de la evaluación continua (valor → porcentaje).
val HealthCurves: Map<String, List<Pair<Double, Double>>> = mapOf(
    "rsrp" to listOf(-125.0 to 0.0, -100.0 to 50.0, -90.0 to 80.0, -80.0 to 100.0),
    "sinr" to listOf(-10.0 to 0.0, 0.0 to 40.0, 13.0 to 75.0, 20.0 to 100.0)
)

// Límites físicos de los ejes de los gráficos (rango 3GPP con margen).
val ParamRanges: Map<String, Pair<Int, Int>> = mapOf(
    "rsrp" to (-140 to -44),
    "rssi" to (-120 to -20),
    "rsrq" to (-25 to -3),
    "sinr" to (-20 to 40)
)
// Mínimo rango del eje en autoescala (dB).
val GraphMinSpan: Map<String, Double> = mapOf(
    "rsrp" to 10.0, "rssi" to 10.0, "rsrq" to 6.0, "sinr" to 10.0
)

// =========================================================
// Tiempos y tamaños de búfer
// =========================================================

const val GraphHistory: Int = 120
const val JitterWindow: Int = 5
const val SessionLogMax: Int = 10800 // ~3 horas a 1 tick/s
const val ReconnectDelayInitialSeconds: Double = 1.0
const val ReconnectDelayMaxSeconds: Double = 8.0
const val ReconnectReopenAfter: Int = 2 // errores seguidos → nuevo login
const val DirectionLookback: Int = 3
const val TrendEmaAlpha: Double = 0.4
const val TrendEnterDb: Double = 1.0
const val TrendExitDb: Double = 0.5
const val StaleFactor: Double = 2.5
const val StaleMinSeconds: Double = 3.0
const val CellEventsMax: Int = 20
const val BestCellsShown: Int = 5

// Cada cuántos ticks se piden los endpoints opcionales
// (device/signal se pide en cada tick).
val PollEvery: Map<String, Int> = mapOf(
    "traffic" to 2,
    "month" to 60
)

// Direcciones típicas de routers Huawei para la búsqueda automática.
val DiscoveryCandidates: List<String> = listOf(
    "192.168.8.1", "192.168.1.1", "192.168.3.1", "192.168.0.1",
    "192.168.100.1"
)
const val DiscoveryTimeoutSeconds: Double = 1.2

// =========================================================
// Sesión y red
// =========================================================

const val DefaultUsername: String = "admin"
const val DefaultTimeoutSeconds: Double = 4.0
const val MinPollIntervalSeconds: Double = 0.2 // protege al router de sondeos sin pausa
const val PollIntervalSeconds: Double = 2.0 // intervalo de sondeo de la app
const val AppVersion: String = "1.5.0"
