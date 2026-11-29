package io.github.yaniel375.hua4gmonnueva.data

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import okhttp3.JavaNetCookieJar
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.CookieManager
import java.net.CookiePolicy
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory

/**
 * Búsqueda automática del router Huawei en la red local,
 * portada de core/discovery.py.
 *
 * Se prueban las direcciones típicas en paralelo. El router Huawei
 * HiLink responde a GET /api/webserver/SesTokInfo (o /api/webserver/token)
 * sin autenticación con XML <response>…</response> o
 * <error><code>…</code>.
 */

data class FoundRouter(val ip: String, val model: String = "")

private val ProbePaths = listOf("/api/webserver/SesTokInfo", "/api/webserver/token")
private val HuaweiMarkers = listOf("<SesInfo>", "<TokInfo>", "<token>")
private val ErrorRegex = Regex("""<error>\s*<code>\d+</code>""", RegexOption.IGNORE_CASE)
private val DeviceNameRegex = Regex("""<devicename>([^<]{1,64})</devicename>""", RegexOption.IGNORE_CASE)

private fun buildProbeClient(timeoutSeconds: Double, socketFactory: SocketFactory?): OkHttpClient =
    OkHttpClient.Builder()
        .connectTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
        .readTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
        // Igual que HuaweiSession: la cookie SessionID del router.
        .cookieJar(JavaNetCookieJar(CookieManager(null, CookiePolicy.ACCEPT_ALL)))
        .apply { if (socketFactory != null) socketFactory(socketFactory) }
        .build()

private fun probeGet(client: OkHttpClient, ip: String, port: Int, path: String): ByteArray? {
    return try {
        val request = Request.Builder()
            .url("http://$ip:$port$path")
            .header("Accept", "application/xml")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            // Como en Python: se lee el cuerpo aunque el estado no sea 200
            // (un XML de error también identifica al router).
            val bytes = response.body?.bytes() ?: return null
            if (bytes.size > 8192) bytes.copyOf(8192) else bytes
        }
    } catch (_: Exception) {
        null
    }
}

/** ¿Responde un Huawei por esta dirección? Devuelve FoundRouter o null. */
suspend fun probeHuawei(
    ip: String,
    port: Int = 80,
    timeoutSeconds: Double = DiscoveryTimeoutSeconds,
    socketFactory: SocketFactory? = null
): FoundRouter? {
    val client = buildProbeClient(timeoutSeconds, socketFactory)
    for (path in ProbePaths) {
        val body = probeGet(client, ip, port, path) ?: return null // Sin respuesta: el segundo path no ayuda.
        val text = body.toString(Charsets.UTF_8)
        val isHuawei = HuaweiMarkers.any { it in text } || ErrorRegex.containsMatchIn(text)
        if (isHuawei) {
            var model = ""
            val info = probeGet(client, ip, port, "/api/device/basic_information")
            if (info != null) {
                val m = DeviceNameRegex.find(info.toString(Charsets.UTF_8))
                if (m != null) model = m.groupValues[1].trim()
            }
            return FoundRouter(ip, model)
        }
    }
    return null
}

/** Primer router encontrado, en el orden de los candidatos (sondeo paralelo). */
suspend fun discoverRouter(
    candidates: Iterable<String> = DiscoveryCandidates,
    port: Int = 80,
    timeoutSeconds: Double = DiscoveryTimeoutSeconds,
    socketFactory: SocketFactory? = null
): FoundRouter? = coroutineScope {
    val ordered = candidates.filter { it.isNotEmpty() }.distinct()
    if (ordered.isEmpty()) return@coroutineScope null
    val results = ordered.map { ip ->
        async { probeHuawei(ip, port, timeoutSeconds, socketFactory) }
    }.awaitAll()
    results.firstOrNull { it != null }
}
