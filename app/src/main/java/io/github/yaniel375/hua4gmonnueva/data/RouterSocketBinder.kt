package io.github.yaniel375.hua4gmonnueva.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.net.InetAddress
import java.net.Socket
import javax.net.SocketFactory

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
 */
class RouterSocketBinder(context: Context) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    /** Red local que alcanza al router, por su dirección (no por un destino externo). */
    fun networkForHost(host: String): Network? {
        val candidates = mutableListOf<Pair<Network, List<String>>>()
        for (network in connectivityManager.allNetworks) {
            val caps = connectivityManager.getNetworkCapabilities(network) ?: continue
            val links = connectivityManager.getLinkProperties(network) ?: continue
            if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                !caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            ) continue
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
            candidates.add(network to subnets)
        }
        return selectLocalNetwork(host, candidates)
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
     * null si no hay red local para el host (OkHttp usa su fábrica por defecto). */
    fun socketFactory(host: String): SocketFactory? {
        val network = networkForHost(host) ?: return null
        return object : SocketFactory() {
            override fun createSocket(): Socket {
                val socket = Socket()
                try {
                    network.bindSocket(socket)
                } catch (_: Exception) {
                    // Degradación segura: el socket sigue sin amarrar.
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
    }

    /** Crea un socket TCP ya amarrado (para los sondeos de descubrimiento). */
    fun createBoundSocket(host: String, port: Int, timeoutMs: Int): Socket? {
        return try {
            val socket = Socket()
            socket.soTimeout = timeoutMs
            val bound = bindSocket(socket, host)
            if (!bound) return null
            socket.connect(java.net.InetSocketAddress(host, port), timeoutMs)
            socket
        } catch (_: Exception) {
            null
        }
    }
}
