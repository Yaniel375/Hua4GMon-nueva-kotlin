package io.github.yaniel375.hua4gmonnueva.data

/**
 * Clasificación y mensajes comprensibles para errores de comunicación
 * con el router, portado de core/errors.py. Solo español.
 *
 * Los códigos vienen del API Huawei (huawei-lte-api 2.0.1):
 * login fatal 108001/108002/108003/108006/108007/115002,
 * sesión 100003/125001/125002/125003, no soportado 100002,
 * ocupado 100004, parámetro no válido 100006, error de
 * escritura 100009.
 */

/** La relectura tras una escritura APN falló: el POST se envió,
 * pero la lista no se pudo releer para confirmarlo. No es un
 * fallo del cambio en sí: la UI lo distingue del «sin confirmar»
 * (perfil ausente en lo leído) y ofrece releer la lista. */
class ApnRereadFailedException(cause: Throwable?) : Exception(
    "No se pudo confirmar la lectura.",
    cause
)

class NetModeUnavailableException : Exception(
    "No se pudo leer la configuración del módem — no se escribió nada, " +
        "el módem no cambió. Inténtelo de nuevo en unos segundos."
)

/** Reattach no debe activar datos que el usuario apagó a propósito. */
class MobileDataDisabledException : Exception(
    "Los datos móviles están desactivados. Actívelos en la interfaz " +
        "web del router antes de reconectar."
)

/** No se pudo amarrar el tráfico a la Wi-Fi del router. */
class WifiBindException(message: String) : Exception(message)

/** Error del API Huawei con su código numérico (como ResponseErrorException.code). */
class RouterApiException(message: String, val code: Int) : Exception(message) {
    constructor(code: Int, message: String = "") : this(
        if (message.isNotEmpty()) "$code: $message" else "$code",
        code
    )
}

enum class ErrorKind {
    NETWORK, SESSION, LOGIN_FATAL, NOT_SUPPORTED, BUSY, OTHER
}

private val LoginFatalCodes = setOf(108001, 108002, 108003, 108006, 108007, 115002)
private val SessionCodes = setOf(100003, 125001, 125002, 125003)
private val NotSupportedCodes = setOf(100002)
private val BusyCodes = setOf(100004)

private val MessagesByCode: Map<Int, String> = mapOf(
    108001 to "Usuario incorrecto.",
    108002 to "Contraseña incorrecta.",
    108006 to "Usuario o contraseña incorrectos. La contraseña está en la etiqueta del router.",
    108007 to "Demasiados intentos de inicio de sesión fallidos — el router bloqueó el acceso temporalmente. Espere unos minutos y revise la contraseña.",
    108003 to "Ya hay una sesión iniciada desde otro dispositivo — cierre la interfaz web del router y vuelva a intentarlo.",
    115002 to "El router exige cambiar la contraseña — hágalo en la interfaz web.",
    100002 to "No compatible con este modelo o firmware.",
    100006 to "Parámetro no válido: el router rechazó los datos enviados.",
    100008 to "El router no pudo procesar el cambio.",
    100009 to "Error de escritura: el router no pudo guardar el cambio.",
    108004 to "No se pudo modificar la contraseña.",
    100003 to "La sesión caducó — hay que iniciar sesión de nuevo.",
    100004 to "El router está ocupado — inténtelo de nuevo en unos segundos.",
    125001 to "La sesión está obsoleta — hay que iniciar sesión de nuevo.",
    125002 to "La sesión está obsoleta — hay que iniciar sesión de nuevo.",
    125003 to "La sesión está obsoleta — hay que iniciar sesión de nuevo."
)

/** Solo para lecturas opcionales; nunca oculta fallos de escritura ni de login. */
fun isUnsupportedEndpoint(exc: Throwable): Boolean {
    if (classifyError(exc) == ErrorKind.NOT_SUPPORTED) return true
    val status = (exc as? HttpStatusException)?.statusCode
    return status in listOf(404, 405, 501)
}

/** Error HTTP con su código de estado (el hook de Python hace raise_for_status). */
class HttpStatusException(val statusCode: Int, message: String) : Exception(message)

fun classifyError(exc: Throwable): ErrorKind {
    val code = (exc as? RouterApiException)?.code
    if (code in LoginFatalCodes) return ErrorKind.LOGIN_FATAL
    if (code in SessionCodes) return ErrorKind.SESSION
    if (code in NotSupportedCodes) return ErrorKind.NOT_SUPPORTED
    if (code in BusyCodes) return ErrorKind.BUSY
    if (exc is java.io.IOException) return ErrorKind.NETWORK
    return ErrorKind.OTHER
}

/** Mensaje corto y comprensible, en español. */
fun humanizeError(exc: Throwable): String {
    if (exc is MobileDataDisabledException) return exc.message ?: ""
    if (exc is WifiBindException) return exc.message ?: ""
    if (exc is ApnRereadFailedException) {
        // El POST se envió: no es un fallo del cambio, sino de
        // la relectura que lo confirmaba. Se dice así, con el
        // motivo de fondo si lo hay, en vez del ámbar genérico.
        val cause = exc.cause
        val detail = if (cause != null) humanizeError(cause) else ""
        val base = "No se pudo confirmar la lectura: el cambio se " +
            "envió, pero no se pudo releer la lista. Pulsa " +
            "«Actualizar» para verlo."
        return if (detail.isNotEmpty() && detail != base) "$base ($detail)" else base
    }
    val code = (exc as? RouterApiException)?.code
    // El código SIEMPRE se muestra (antes la rama genérica lo
    // borraba): es el único diagnóstico que da el módem. El
    // formato es «código: mensaje» porque los llamadores ya
    // anteponen «Error: » («Error: 100006: …»); poner «Error»
    // aquí duplicaría la palabra en toda la app.
    if (code != null && code in MessagesByCode) return "$code: ${MessagesByCode[code]!!}"
    if (exc is RouterApiException) {
        // Código no mapeado: SE MUESTRA el número (antes se
        // borraba y el fallo llegaba sin diagnóstico: el módem
        // devolvía 100006/100009 y nadie lo veía). El mensaje
        // del router ya trae el «código: texto» del constructor,
        // así que se quita el prefijo para no duplicarlo.
        val detail = (exc.message ?: "")
            .removePrefix("$code: ").removePrefix("$code").trim()
        return if (detail.isNotEmpty()) "$code: $detail"
        else "$code: el router devolvió un error no reconocido."
    }
    if (exc is NetModeUnavailableException) return exc.message ?: ""
    val status = (exc as? HttpStatusException)?.statusCode
    if (status != null && status >= 400) {
        return "El router respondió HTTP $status. Es un error del API local, " +
            "no de la comprobación de internet."
    }
    if (exc is java.io.IOException) {
        return "El router no responde: revise la conexión Wi-Fi/USB y la dirección IP."
    }
    val text = exc.message?.trim().orEmpty().ifEmpty { exc.javaClass.simpleName }
    return if (text.length <= 200) text else text.take(200) + "…"
}
