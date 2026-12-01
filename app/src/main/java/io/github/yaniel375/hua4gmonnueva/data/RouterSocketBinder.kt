package io.github.yaniel375.hua4gmonnueva.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.net.InetAddress
import java.net.Socket
import javax.net.SocketFactory
import kotlin.coroutines.resume

/**
 * Enrutado por socket hacia el router local, portado de
 * core/local_transport.py. Sin cambios en la red del proceso.
 *
 * En Python se hacía con pyjnius + ctypes (android_setsocknetwork).
 * En Kotlin se usa la API pública de Android: Network.bindSocket(),
 * que ata un socket a una red sin tocar el resto del tráfico.
 * Si el amarre falla, se degrada de forma segura (sin amarre).
 */

private data class Subnet(val networkAddress: Int, val prefixLength: Int) {
    fun contains(address: Int): Boolean {
        if (prefixLength == 0) return true
        val mask = if (prefixLength >= 32) -1 else (-1 shl (32 - prefixLength))
        return (address and mask) == (networkAddress and mask)
    }
}

private fun parseIpv4(s: String): Int? {
    val parts = s.split(".")
    if (parts.size != 4) return null
    var value = 0
    for (part in parts) {
        val n = part.toIntOrNull() ?: return null
        if (n !in 0..255) return null
        value = (value shl 8) or n
    }
    return value
}

private fun parseSubnet(s: String): Subnet? {
    val slash = s.indexOf('/')
    if (slash < 0) return null
    val address = parseIpv4(s.substring(0, slash)) ?: return null
    val prefix = s.substring(slash + 1).toIntOrNull() ?: return null
    if (prefix !in 0..32) return null
    return Subnet(address, prefix)
}

/** Prefiere la ruta más larga; rechaza interfaces igual de específicas. */
private fun selectLocalNetwork(
    host: String,
    candidates: List<Pair<Network, List<String>>>
): Network? {
    val address = parseIpv4(host) ?: return null
    var best = -1
    val matches = mutableListOf<Network>()
    for ((network, subnets) in candidates) {
        val prefix = subnets.mapNotNull { parseSubnet(it) }
            .filter { it.contains(address) }
            .maxOfOrNull { it.prefixLength } ?: -1
        if (prefix > best) {
            best = prefix
            matches.clear()
            matches.add(network)
        } else if (prefix == best && prefix >= 0) {
            matches.add(network)
        }
    }
    return if (matches.size == 1) matches[0] else null
}

/**
 * Amarre de sockets a la red Wi-Fi del router.
 * Hardware validation required: Android con datos móviles + Wi-Fi
 * del router sin salida (igual que en el original).
 *
 * El amarre se hace por socket con Network.getSocketFactory() (lo que
 * prefiere la documentación oficial frente a bindProcessToNetwork):
 * solo el tráfico hacia el router va por la Wi-Fi; el resto del
 * teléfono sigue usando los datos móviles. Si el amarre falla, queda
 * registrado en lastBindError y la conexión no se intenta a ciegas:
 * el usuario ve el motivo en vez de «El router no responde».
 */
class RouterSocketBinder(context: Context) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    /** Red Wi-Fi a la que van atados los sockets (la del router). */
    @Volatile
    private var boundNetwork: Network? = null

    /** Callback de red activo (petición o seguimiento Wi-Fi). */
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    /** Por qué falló el último intento de amarre, en español. */
    var lastBindError: String? = null
        private set

    /** Red local que alcanza al router, por su dirección (no por un destino externo). */
    fun networkForHost(host: String): Network? {
        val candidates = mutableListOf<Pair<Network, List<String>>>()
        for (network in connectivityManager.allNetworks) {
            val caps = connectivityManager.getNetworkCapabilities(network) ?: continue
            if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                !caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            ) continue
            candidates.add(network to subnetsOf(network))
        }
        return selectLocalNetwork(host, candidates)
    }

    /** Subredes IPv4 de una red (direcciones propias + rutas). */
    private fun subnetsOf(network: Network): List<String> {
        val links = connectivityManager.getLinkProperties(network) ?: return emptyList()
        val subnets = mutableListOf<String>()
        for (link in links.linkAddresses) {
            val addr = link.address.hostAddress ?: continue
            if (':' in addr) continue // Solo IPv4.
            subnets.add("$addr/${link.prefixLength}")
        }
        for (route in links.routes) {
            val dest = route.destination ?: continue
            val addr = dest.address.hostAddress ?: continue
            if (':' in addr) continue
            subnets.add("$addr/${dest.prefixLength}")
        }
        return subnets
    }

    /** Ata un socket a la red del router. false si no se pudo (degradación segura). */
    fun bindSocket(socket: Socket, host: String): Boolean {
        return try {
            val network = networkForHost(host) ?: return false
            network.bindSocket(socket)
            true
        } catch (_: Exception) {
            false
        }
    }

    /** SocketFactory para OkHttp: crea sockets ya amarrados a la red del router.
     * null si no hay red local para el host (ver lastBindError). */
    fun socketFactory(host: String): SocketFactory? {
        val network = networkForHost(host)
        if (network == null) {
            lastBindError = "No hay ninguna red Wi-Fi o Ethernet con la subred del router ($host). " +
                "Conéctate a la Wi-Fi del router y vuelve a intentarlo."
            return null
        }
        boundNetwork = network
        startTracking()
        return boundSocketFactory()
    }

    /**
     * Pide la red Wi-Fi al sistema y espera a que esté disponible.
     * Sin exigir internet ni validación: un Wi-Fi sin internet nunca
     * las tiene y onAvailable no llegaría nunca. La petición se
     * mantiene mientras dure la sesión (liberarla con
     * releaseWifiRequest). Null si no llegó a tiempo o no hay Wi-Fi.
     */
    suspend fun requestWifiNetwork(timeoutMs: Long = REQUEST_TIMEOUT_MS): Network? {
        boundNetwork?.let { return it }
        return withTimeoutOrNull(timeoutMs) {
            if (networkCallback != null) {
                // Ya hay una petición activa: esperar a que llegue la red.
                while (boundNetwork == null) delay(100)
                return@withTimeoutOrNull boundNetwork
            }
            try {
                suspendCancellableCoroutine { cont ->
                    val request = NetworkRequest.Builder()
                        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                        .build()
                    val callback = object : ConnectivityManager.NetworkCallback() {
                        override fun onAvailable(network: Network) {
                            boundNetwork = network
                            if (cont.isActive) cont.resume(network)
                        }

                        override fun onUnavailable() {
                            lastBindError = "No hay ninguna red Wi-Fi disponible " +
                                "para alcanzar el router."
                            if (cont.isActive) cont.resume(null)
                        }

                        override fun onLost(network: Network) {
                            if (boundNetwork == network) boundNetwork = null
                        }
                    }
                    networkCallback = callback
                    connectivityManager.requestNetwork(request, callback)
                    cont.invokeOnCancellation { unregisterQuietly() }
                }
            } catch (e: SecurityException) {
                lastBindError = "Falta el permiso para pedir la red Wi-Fi " +
                    "(CHANGE_NETWORK_STATE)."
                unregisterQuietly()
                null
            }
        }
    }

    /**
     * SocketFactory para OkHttp con amarre a la Wi-Fi del router:
     * primero la red ya conectada; si no hay, se pide al sistema.
     * null si no se pudo amarrar (ver lastBindError).
     */
    suspend fun socketFactoryForHost(host: String): SocketFactory? {
        socketFactory(host)?.let { return it }
        val network = requestWifiNetwork()
        if (network == null) {
            if (lastBindError == null) {
                lastBindError = "No se encontró la red Wi-Fi del router a tiempo. " +
                    "Conéctate a su Wi-Fi y vuelve a intentarlo."
            }
            return null
        }
        // La Wi-Fi que devolvió el sistema debe ser la del router:
        // su subred tiene que contener al host.
        val hostInt = parseIpv4(host)
        val isRouterWifi = hostInt != null &&
            subnetsOf(network).any { parseSubnet(it)?.contains(hostInt) == true }
        if (!isRouterWifi) {
            lastBindError = "La Wi-Fi conectada no es la del router. " +
                "Conéctate a la Wi-Fi del router y vuelve a intentarlo."
            return null
        }
        boundNetwork = network
        return boundSocketFactory()
    }

    /** Libera la petición o el seguimiento de red Wi-Fi (al cerrar la sesión). */
    fun releaseWifiRequest() = unregisterQuietly()

    private fun unregisterQuietly() {
        val callback = networkCallback ?: return
        networkCallback = null
        boundNetwork = null
        try {
            connectivityManager.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
            // Ya liberada o nunca registrada.
        }
    }

    /** Sigue los cambios de la Wi-Fi para que el amarre no se quede obsoleto. */
    private fun startTracking() {
        if (networkCallback != null) return
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                boundNetwork = network
            }

            override fun onLost(network: Network) {
                if (boundNetwork == network) boundNetwork = null
            }
        }
        networkCallback = callback
        try {
            connectivityManager.registerNetworkCallback(request, callback)
        } catch (_: Exception) {
            networkCallback = null
        }
    }

    /** SocketFactory que ata cada socket a la red Wi-Fi actual del router. */
    private fun boundSocketFactory(): SocketFactory = object : SocketFactory() {
        override fun createSocket(): Socket {
            val socket = Socket()
            val network = boundNetwork
            if (network != null) {
                try {
                    network.bindSocket(socket)
                } catch (_: Exception) {
                    // Degradación segura: el socket sigue sin amarrar.
                }
            }
            return socket
        }

        override fun createSocket(host: String?, port: Int): Socket {
            val socket = createSocket()
            socket.connect(java.net.InetSocketAddress(host, port))
            return socket
        }

        override fun createSocket(host: String?, port: Int, localHost: InetAddress?, localPort: Int): Socket {
            val socket = createSocket()
            if (localHost != null) socket.bind(java.net.InetSocketAddress(localHost, localPort))
            socket.connect(java.net.InetSocketAddress(host, port))
            return socket
        }

        override fun createSocket(host: InetAddress?, port: Int): Socket {
            val socket = createSocket()
            socket.connect(java.net.InetSocketAddress(host, port))
            return socket
        }

        override fun createSocket(address: InetAddress?, port: Int, localAddress: InetAddress?, localPort: Int): Socket {
            val socket = createSocket()
            if (localAddress != null) socket.bind(java.net.InetSocketAddress(localAddress, localPort))
            socket.connect(java.net.InetSocketAddress(address, port))
            return socket
        }
    }

    /** Crea un socket TCP ya amarrado (para los sondeos de descubrimiento). */
    fun createBoundSocket(host: String, port: Int, timeoutMs: Int): Socket? {
        val socket = Socket()
        return try {
            socket.soTimeout = timeoutMs
            val bound = bindSocket(socket, host)
            if (!bound) {
                socket.close()
                return null
            }
            socket.connect(java.net.InetSocketAddress(host, port), timeoutMs)
            socket
        } catch (_: Exception) {
            runCatching { socket.close() }
            null
        }
    }

    companion object {
        /** Tiempo máximo esperando a que el sistema traiga la Wi-Fi. */
        private const val REQUEST_TIMEOUT_MS = 5000L
    }
}
