package io.github.yaniel375.hua4gmonnueva.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Comprobación del modo «listas blancas», portada de core/whitelist.py.
 *
 * Enfoque:
 *  1. Por cada destino: conexión TCP al 443 y handshake TLS con SNI.
 *     El filtrado puede ser por IP (no pasa el TCP) o por SNI (el TCP
 *     pasa y se corta el ClientHello). «Disponible» = handshake TLS
 *     completo.
 *  2. Se comparan dos grupos: WHITELIST_HOSTS_RU (siempre en listas
 *     blancas) y CONTROL_HOSTS_NEUTRAL (ni bloqueados ni en listas).
 *  3. Tabla de verdad (ver analyzeWhitelistResults).
 *
 * El certificado NO se comprueba a propósito: no se transmiten datos,
 * solo importa si el operador deja pasar el ClientHello con ese nombre.
 * Los destinos se sondean en paralelo.
 */

data class ProbeResult(
    val host: String,
    val port: Int,
    val tcpOk: Boolean,
    val tlsOk: Boolean,
    val detail: String
) {
    val ok: Boolean get() = tlsOk
}

private fun describeOsError(e: Exception): String = when (e) {
    is SocketTimeoutException -> "tiempo agotado"
    is UnknownHostException -> "El DNS no responde"
    is java.net.ConnectException -> "conexión rechazada"
    is java.net.SocketException -> if ("reset" in (e.message ?: "").lowercase()) {
        "conexión restablecida"
    } else "error (?)"
    else -> "error (?)"
}

private val TrustAllManager = object : X509TrustManager {
    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}

private fun trustAllSslContext(): SSLContext {
    val ctx = SSLContext.getInstance("TLS")
    ctx.init(null, arrayOf<TrustManager>(TrustAllManager), SecureRandom())
    return ctx
}

/** TCP + TLS con SNI. Distingue el bloqueo por IP del bloqueo por SNI. */
suspend fun probeHost(
    host: String,
    port: Int = 443,
    timeoutSeconds: Double = WlCheckTimeoutSeconds
): ProbeResult = withContext(Dispatchers.IO) {
    val timeoutMs = (timeoutSeconds * 1000).toInt()
    val raw: Socket = try {
        Socket().apply {
            soTimeout = timeoutMs
            connect(InetSocketAddress(host, port), timeoutMs)
        }
    } catch (e: IOException) {
        return@withContext ProbeResult(host, port, false, false, describeOsError(e))
    }
    try {
        val sslContext = trustAllSslContext()
        val ssl = sslContext.socketFactory.createSocket(raw, host, port, true) as SSLSocket
        ssl.soTimeout = timeoutMs
        ssl.sslParameters = ssl.sslParameters.apply {
            serverNames = listOf(SNIHostName(host))
        }
        ssl.startHandshake()
        ProbeResult(host, port, true, true, "OK")
    } catch (e: IOException) {
        val reason = if (e is javax.net.ssl.SSLException) "TLS" else describeOsError(e)
        ProbeResult(host, port, true, false, "TCP correcto, TLS cortado ($reason)")
    } finally {
        try {
            raw.close()
        } catch (_: IOException) {
            // Cierre best-effort.
        }
    }
}

data class WhitelistReport(
    val white: List<ProbeResult>,
    val neutral: List<ProbeResult>,
    val title: String,
    val detail: String,
    val colorHex: String
)

/** Sondea todos los destinos en paralelo y emite el veredicto. */
suspend fun runWhitelistCheck(
    white: List<Pair<String, Int>> = WhitelistHostsRu,
    neutral: List<Pair<String, Int>> = ControlHostsNeutral,
    timeoutSeconds: Double = WlCheckTimeoutSeconds
): WhitelistReport = coroutineScope {
    val targets = white + neutral
    val results = targets.map { (host, port) ->
        async { probeHost(host, port, timeoutSeconds) }
    }.awaitAll()
    val whiteRes = results.take(white.size)
    val neutralRes = results.drop(white.size)
    val (title, detail, color) = analyzeWhitelistResults(
        whiteRes.map { it.host to it.ok },
        neutralRes.map { it.host to it.ok }
    )
    var fullDetail = detail
    val sniBlocked = neutralRes.filter { it.tcpOk && !it.tlsOk }.map { it.host }
    // Pista solo cuando los neutrales no abren en absoluto.
    if (sniBlocked.isNotEmpty() && whiteRes.any { it.ok } && neutralRes.none { it.ok }) {
        fullDetail += " Parece filtrado por SNI: TCP pasa, TLS no."
    }
    WhitelistReport(whiteRes, neutralRes, title, fullDetail, color)
}

/** Por la tabla de verdad devuelve (título, descripción, color). */
fun analyzeWhitelistResults(
    whiteResults: List<Pair<String, Boolean>>,
    neutralResults: List<Pair<String, Boolean>>
): Triple<String, String, String> {
    val whiteOk = whiteResults.count { it.second }
    val neutralOk = neutralResults.count { it.second }
    val wt = whiteResults.size
    val nt = neutralResults.size
    val whiteAny = whiteOk > 0
    val neutralAny = neutralOk > 0

    if (whiteAny && neutralAny) {
        return Triple(
            "Responden destinos de ambos grupos",
            "TLS por la ruta elegida por el sistema o la aplicación " +
                "(lista blanca: $whiteOk/$wt, neutrales: $neutralOk/$nt).",
            "#00b894"
        )
    }
    if (whiteAny && !neutralAny) {
        return Triple(
            "⚠ Probable filtrado (listas blancas)",
            "Los sitios permitidos responden, pero los neutrales no " +
                "(lista blanca: $whiteOk/$wt, neutrales: 0/$nt). Parece el modo " +
                "de listas blancas del operador. Para confirmarlo, abra un " +
                "sitio normal en el navegador.",
            "#d63031"
        )
    }
    if (!whiteAny && neutralAny) {
        return Triple(
            "Anomalía",
            "Los sitios neutrales responden, pero los de la lista blanca no. " +
                "Probablemente no está conectado a internet por 4G (otra Wi-Fi, " +
                "cable, VPN). Conéctese a la Wi-Fi del router y vuelva a intentarlo.",
            "#fdcb6e"
        )
    }
    return Triple(
        "Sin internet",
        "Ningún destino responde. O el router no tiene enlace con la " +
            "estación base, o hay un problema de DNS/ruta. Revise el RSRP y el tráfico.",
        "#636e72"
    )
}
