package io.github.yaniel375.hua4gmonnueva.data

/**
 * Conexión móvil (Dial-Up) del módem (Fase 1 del proyecto WebUI:
 * Settings › Dial-Up › Mobile Connection / Operator).
 * huawei-lte-api 2.0.1, api/DialUp.py (`set_connection_settings`,
 * `dial`) y api/Net.py (`register`, `reconnect`).
 *
 * - Lectura: GET `dialup/connection` y GET `net/register`. Los
 *   campos de respuesta NO están fijados en ninguna fuente (la
 *   librería devuelve el XML parseado sin lista de campos): el
 *   parser busca los mismos nombres que el POST y acepta que
 *   falten (null = sin datos, nunca se inventa un valor).
 * - Escrituras (TODAS en TEXTO PLANO, sin cifrar, a diferencia
 *   de los perfiles APN): POST `dialup/connection` con los seis
 *   campos siempre y en este orden, POST `dialup/dial` con
 *   `<Action>1</Action>` (conectar ahora), POST `net/register`
 *   con `Mode`/`Plmn`/`Rat` y POST `net/reconnect` con
 *   `<ReconnectAction>1</ReconnectAction>`.
 *
 * `ConnectMode`: los valores NO están verificados en ninguna
 * fuente (la librería dice «Unknown usage»). Hipótesis de
 * trabajo: 0 = automático, 1 = manual. Si el GET devuelve un
 * valor fuera de {0, 1}, la pantalla muestra «Sin datos» para
 * el modo en vez de inventar.
 *
 * `auto_dial_switch` y `pdp_always_on`: uso sin verificar. NO
 * se exponen en la UI: se leen del GET y se devuelven tal cual
 * en el POST (preservar sin tocar).
 *
 * Los 0/1 van como Int, nunca Boolean: `buildRequestXml`
 * serializa con `toString()` y un Boolean saldría
 * «true»/«false».
 */

/** Modo de conexión (`ConnectMode` de `dialup/connection`). */
enum class DialUpConnectMode(val apiValue: Int, val labelEs: String) {
    /** 0 = automático (hipótesis sin verificar en vivo). */
    AUTO(0, "Automático"),
    /** 1 = manual (hipótesis sin verificar en vivo). */
    MANUAL(1, "Manual");

    companion object {
        /** null si el valor no es 0 ni 1: «Sin datos», no inventar. */
        fun fromApi(value: Int?): DialUpConnectMode? =
            entries.firstOrNull { it.apiValue == value }
    }
}

/** Ajustes de `dialup/connection` (todos nullables: el GET puede no traerlos). */
data class DialUpConnectionSettings(
    /** Conectar automáticamente en roaming (0/1). */
    val roamAutoConnectEnable: Int?,
    /** Segundos de inactividad; 0 = siempre conectado. OJO: el nombre lleva la errata `Idel`. */
    val maxIdleTime: Int?,
    /** 0 = automático, 1 = manual (hipótesis sin verificar). */
    val connectMode: Int?,
    /** MTU, por defecto 1500. */
    val mtu: Int?,
    /** Uso sin verificar: se preserva sin tocar, no se muestra. */
    val autoDialSwitch: Int?,
    /** Uso sin verificar: se preserva sin tocar, no se muestra. */
    val pdpAlwaysOn: Int?,
    val raw: Map<String, Any?>
) {
    /** Modo como enum, o null si el valor no es 0 ni 1. */
    val connectModeEnum: DialUpConnectMode? get() = DialUpConnectMode.fromApi(connectMode)

    /** Etiqueta del modo, o «Sin datos» si el valor no es 0 ni 1. */
    val modeLabel: String get() = connectModeEnum?.labelEs ?: "Sin datos"

    /** Roaming automático como Boolean, o null si no se leyó. */
    val roamAutoConnect: Boolean? get() = roamAutoConnectEnable?.let { it != 0 }

    /** POST `dialup/connection`: los seis campos siempre, en este orden. */
    fun toPostMap(): Map<String, Any?> = linkedMapOf<String, Any?>(
        "RoamAutoConnectEnable" to (roamAutoConnectEnable ?: 0),
        "MaxIdelTime" to (maxIdleTime ?: 0),
        "ConnectMode" to (connectMode ?: 0),
        "MTU" to (mtu ?: 1500),
        "auto_dial_switch" to (autoDialSwitch ?: 0),
        "pdp_always_on" to (pdpAlwaysOn ?: 0)
    )
}

/** GET `dialup/connection` → [DialUpConnectionSettings] (tolerante: faltan campos = null). */
fun parseDialUpConnection(response: Map<String, Any?>): DialUpConnectionSettings =
    DialUpConnectionSettings(
        roamAutoConnectEnable = toInt(response["RoamAutoConnectEnable"]),
        maxIdleTime = toInt(response["MaxIdelTime"]),
        connectMode = toInt(response["ConnectMode"]),
        mtu = toInt(response["MTU"]),
        autoDialSwitch = toInt(response["auto_dial_switch"]),
        pdpAlwaysOn = toInt(response["pdp_always_on"]),
        raw = response
    )

/** Operador actual (GET `net/current-plmn`, que ya lee el sondeo). */
data class CurrentPlmn(
    val numeric: String?,
    val fullName: String?,
    val shortName: String?,
    val rat: String?,
    val state: String?
) {
    /** Nombre para mostrar, o «Sin datos» si no hay nombre ni código. */
    val displayName: String
        get() = fullName?.takeIf { it.isNotBlank() }
            ?: shortName?.takeIf { it.isNotBlank() }
            ?: numeric?.takeIf { it.isNotBlank() } ?: "Sin datos"

    /** Etiqueta de la tecnología («2G»/«3G»/«4G»), o «Sin datos». */
    val ratLabel: String get() = ratLabel(rat)
}

/** GET `net/current-plmn` → [CurrentPlmn] (tolerante: faltan campos = null). */
fun parseCurrentPlmn(response: Map<String, Any?>): CurrentPlmn {
    fun s(key: String): String? {
        val value = response[key]?.toString()?.trim().orEmpty()
        return value.ifEmpty { null }
    }
    return CurrentPlmn(
        numeric = s("Numeric"),
        fullName = s("FullName"),
        shortName = s("ShortName"),
        rat = s("Rat"),
        state = s("State")
    )
}

/** `Rat` de `net/register` / `net/current-plmn` → etiqueta («0» 2G, «2» 3G, «7» 4G). */
fun ratLabel(rat: String?): String = when (rat?.trim()) {
    "0" -> "2G"
    "2" -> "3G"
    "7" -> "4G"
    else -> "Sin datos"
}

/** Un operador de la lista de `net/plmn-list` (escaneo de redes). */
data class PlmnOperator(
    /** Código Numeric del operador (5-6 dígitos). */
    val numeric: String,
    val fullName: String,
    val shortName: String,
    /** «0» 2G, «2» 3G, «7» 4G; «» si el escaneo no lo dio. */
    val rat: String,
    val state: String
) {
    /** Nombre para mostrar, o «Operador desconocido» si no hay nombre. */
    val displayName: String
        get() = fullName.ifBlank { shortName }.ifBlank { "Operador desconocido" }

    /** Etiqueta de la tecnología, o «Sin datos». */
    val ratLabel: String get() = ratLabel(rat.ifEmpty { null })
}

/**
 * Respuesta de `net/plmn-list` → lista de operadores. Misma
 * regla que `Survey.acceptDiscovery`: solo entran mapas con un
 * `Numeric` de 5-6 dígitos; el resto se ignora (nunca se inventa
 * un operador). Sin duplicados.
 */
fun parsePlmnOperators(plmnListResponse: Map<String, Any?>?): List<PlmnOperator> {
    if (plmnListResponse == null) return emptyList()
    val found = mutableListOf<PlmnOperator>()
    for (item in records(plmnListResponse)) {
        val numeric = (item["Numeric"] as? String) ?: continue
        if (!numeric.all { it.isDigit() } || numeric.length !in 5..6) continue
        val row = PlmnOperator(
            numeric = numeric,
            fullName = (item["FullName"] as? String) ?: "",
            shortName = (item["ShortName"] as? String) ?: "",
            rat = (item["Rat"] as? String) ?: "",
            state = (item["State"] as? String) ?: ""
        )
        if (row !in found) found.add(row)
    }
    return found
}

/**
 * Estado de registro (GET `net/register`, solo lectura): los
 * campos de respuesta no están fijados en ninguna fuente, así
 * que se aceptan `Mode`, `Plmn` y `Rat` tal como los envía el
 * POST y cualquier otro contenido devuelve null en cada campo.
 */
data class RegisterState(
    /** «1» manual, «0» automático. */
    val mode: String?,
    /** Código Numeric del operador; «» en automático. */
    val plmn: String?,
    /** «0» 2G, «2» 3G, «7» 4G; «» en automático. */
    val rat: String?
)

/** GET `net/register` → [RegisterState] (tolerante: faltan campos = null). */
fun parseRegisterState(response: Map<String, Any?>): RegisterState {
    fun s(key: String): String? {
        val value = response[key]?.toString()?.trim().orEmpty()
        return value.ifEmpty { null }
    }
    return RegisterState(mode = s("Mode"), plmn = s("Plmn"), rat = s("Rat"))
}
