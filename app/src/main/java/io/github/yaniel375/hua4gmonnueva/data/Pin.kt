package io.github.yaniel375.hua4gmonnueva.data

/**
 * PIN de la SIM (Fase 1 del proyecto WebUI: Settings › Dial-Up ›
 * PIN). huawei-lte-api 2.0.1, api/Pin.py: GET `pin/status`, POST
 * `pin/operate` (cifrado) y GET `pin/save-pin` (solo lectura).
 *
 * `pin/status` devuelve (campos habituales, sin confirmar en vivo
 * en el E8372h-153): SimState, PinState, PukState, SimLockEnable,
 * RemainTimes. Semántica documentada en la WebUI clásica y en la
 * librería: SimState 1 = SIM presente; PinState 1 = pide el PIN;
 * PukState 1 = pide el PUK; SimLockEnable 1 = verificación
 * activada; RemainTimes = intentos que quedan del código que se
 * pide (3 para el PIN, 10 para el PUK). Los valores que no se
 * reconocen se muestran en crudo: no se adivina su significado.
 *
 * La autovalidación (PIN que el módem introduce solo al arrancar)
 * NO se puede escribir: la librería solo trae el GET de
 * `pin/save-pin` y no se encontró el POST en Huawei-Router-Tool
 * ni en ninguna otra fuente. La app solo lee su estado, nunca lo
 * cambia.
 */

/** Operación de `pin/operate` (api/Pin.py `operate`). */
enum class PinOperateType(val apiValue: String) {
    /** 0: verificar el PIN (la SIM pide el PIN). */
    Verify("0"),
    /** 1: activar la verificación del PIN. */
    Enable("1"),
    /** 2: desactivar la verificación del PIN. */
    Disable("2"),
    /** 3: cambiar el PIN. */
    Change("3"),
    /** 4: desbloquear con el PUK y fijar un PIN nuevo. */
    Puk("4")
}

/** Estado del PIN de la SIM (`pin/status`). */
data class PinStatus(
    val simState: String?,
    val pinState: String?,
    val pukState: String?,
    val simLockEnable: String?,
    val remainTimes: Int?,
    val raw: Map<String, Any?>
) {
    /** SIM insertada y válida. */
    val simPresent: Boolean get() = simState?.trim() == "1"

    /** La verificación del PIN está activada. */
    val pinVerificationEnabled: Boolean get() = simLockEnable?.trim() == "1"

    /** La SIM pide el PIN. */
    val pinRequired: Boolean get() = pinState?.trim() == "1"

    /** La SIM pide el PUK (el PIN se bloqueó). */
    val pukRequired: Boolean get() = pukState?.trim() == "1"

    /** Estado resumido para la pantalla. */
    val stateLabel: String
        get() = when (simState?.trim()) {
            "0" -> "Sin SIM"
            "1" -> when {
                pukRequired -> "Bloqueada: pide el PUK"
                pinRequired -> "Pide el PIN"
                // Sin PinState/PukState no se puede afirmar que no
                // pide nada: estado desconocido, no «Lista».
                pinState == null || pukState == null -> "Sin datos"
                else -> "Lista"
            }
            null -> "Sin datos"
            else -> "SIM: $simState"
        }

    /** De qué código son los intentos restantes (PIN o PUK). */
    val remainLabel: String get() = if (pukRequired) "del PUK" else "del PIN"
}

private fun rawString(map: Map<String, Any?>, key: String): String? {
    val value = map[key] ?: return null
    return value.toString().trim().ifEmpty { null }
}

/** `pin/status` → [PinStatus] (los valores son cadenas). */
fun parsePinStatus(map: Map<String, Any?>): PinStatus = PinStatus(
    simState = rawString(map, "SimState"),
    pinState = rawString(map, "PinState"),
    pukState = rawString(map, "PukState"),
    simLockEnable = rawString(map, "SimLockEnable"),
    remainTimes = toInt(map["RemainTimes"]),
    raw = map
)

/**
 * Autovalidación (GET `pin/save-pin`, solo lectura): los campos
 * exactos de la respuesta no están confirmados en vivo, así que se
 * aceptan `SavePin` y `SavePinEnable` (1 = activada) y cualquier
 * otro contenido devuelve null («desconocido»). Nunca se devuelve
 * el PIN guardado, si la respuesta lo trajera: no se muestra ni se
 * guarda.
 */
fun parseSavePinEnabled(map: Map<String, Any?>): Boolean? {
    val raw = map["SavePin"] ?: map["SavePinEnable"] ?: return null
    return when (raw.toString().trim()) {
        "1", "true" -> true
        "0", "false" -> false
        else -> null
    }
}
