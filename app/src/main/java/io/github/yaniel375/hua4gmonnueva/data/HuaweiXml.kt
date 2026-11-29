package io.github.yaniel375.hua4gmonnueva.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/**
 * XML del API Huawei, con el parser del framework (XmlPullParser).
 * Sin dependencias nuevas: sustituye a xmltodict de huawei-lte-api.
 *
 * Respuestas típicas: <response><Clave>valor</Clave>…</response> o
 * <error><code>100002</code><message>…</message></error>.
 * Los elementos repetidos con el mismo nombre se convierten en lista
 * (p. ej. LTEBandList/LTEBand). Los valores son String.
 */

sealed interface HuaweiResponse {
    data class Ok(val data: Map<String, Any?>) : HuaweiResponse
    data class ApiError(val code: Int, val message: String) : HuaweiResponse
}

private class Frame(val name: String) {
    val children: MutableMap<String, Any?> = LinkedHashMap()
    val text = StringBuilder()
}

private fun attachChild(parent: MutableMap<String, Any?>, name: String, value: Any?) {
    val existing = parent[name]
    when {
        existing == null -> parent[name] = value
        existing is MutableList<*> -> @Suppress("UNCHECKED_CAST")
        (existing as MutableList<Any?>).add(value)
        else -> parent[name] = mutableListOf(existing, value)
    }
}

/** Parsea el cuerpo XML de una respuesta del router. */
fun parseHuaweiXml(bytes: ByteArray): HuaweiResponse {
    val text = bytes.toString(Charsets.UTF_8)
    // El router redirige a la página principal cuando el método no es
    // compatible: eso es HTML, no XML (la librería Python lo convierte
    // en un error 100002 «No support»).
    val trimmed = text.trimStart()
    if (trimmed.startsWith("<!DOCTYPE", ignoreCase = true) ||
        trimmed.startsWith("<html", ignoreCase = true)
    ) {
        return HuaweiResponse.ApiError(100002, "No support")
    }
    val parser: XmlPullParser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
    parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
    val stack = ArrayDeque<Frame>()
    var root: Map<String, Any?>? = null
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        when (event) {
            XmlPullParser.START_TAG -> stack.addLast(Frame(parser.name))
            XmlPullParser.TEXT -> stack.lastOrNull()?.text?.append(parser.text)
            XmlPullParser.END_TAG -> {
                val frame = stack.removeLast()
                val value: Any? = if (frame.children.isEmpty()) {
                    frame.text.toString()
                } else {
                    // Texto mezclado con hijos: se conserva como "text" si no está vacío.
                    if (frame.text.toString().trim().isNotEmpty()) {
                        frame.children["text"] = frame.text.toString()
                    }
                    frame.children
                }
                if (stack.isEmpty()) {
                    root = mapOf(frame.name to value)
                } else {
                    attachChild(stack.last().children, frame.name, value)
                }
            }
        }
        event = parser.next()
    }
    val doc = root ?: return HuaweiResponse.ApiError(100005, "Request format error")
    val error = doc["error"] as? Map<*, *>
    if (error != null) {
        val code = (error["code"] as? String)?.trim()?.toIntOrNull() ?: 100001
        val message = (error["message"] as? String) ?: ""
        return HuaweiResponse.ApiError(code, message)
    }
    @Suppress("UNCHECKED_CAST")
    val response = (doc["response"] as? Map<String, Any?>) ?: doc
    return HuaweiResponse.Ok(response)
}

private fun escapeXml(s: String): String = s
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")
    .replace("'", "&apos;")

private fun appendValue(out: StringBuilder, name: String, value: Any?) {
    when (value) {
        is Map<*, *> -> {
            out.append("<").append(name).append(">")
            for ((k, v) in value) appendValue(out, k.toString(), v)
            out.append("</").append(name).append(">")
        }
        is List<*> -> for (item in value) appendValue(out, name, item)
        null -> out.append("<").append(name).append("/>")
        else -> out.append("<").append(name).append(">")
            .append(escapeXml(value.toString()))
            .append("</").append(name).append(">")
    }
}

/** Construye el cuerpo <request>…</request> de un POST, como xmltodict. */
fun buildRequestXml(data: Map<String, Any?>?): ByteArray {
    val out = StringBuilder()
    out.append("<request>")
    if (data != null) {
        for ((k, v) in data) appendValue(out, k, v)
    }
    out.append("</request>")
    return cesu8Encode(out.toString())
}

/**
 * Codificación CESU-8: como UTF-8, salvo que los caracteres astrales
 * se codifican como el par sustituto en dos secuencias UTF-8 de 3
 * bytes (es lo que hace la librería Python; solo importa en
 * contraseñas con emojis u otros caracteres fuera del BMP).
 */
fun cesu8Encode(text: String): ByteArray {
    val out = ByteArrayOutputStream()
    var i = 0
    while (i < text.length) {
        val c = text[i]
        if (c.isHighSurrogate() && i + 1 < text.length && text[i + 1].isLowSurrogate()) {
            out.write(c.toString().toByteArray(Charsets.UTF_8))
            out.write(text[i + 1].toString().toByteArray(Charsets.UTF_8))
            i += 2
        } else {
            out.write(c.toString().toByteArray(Charsets.UTF_8))
            i += 1
        }
    }
    return out.toByteArray()
}
