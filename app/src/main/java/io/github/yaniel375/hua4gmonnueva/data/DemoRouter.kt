package io.github.yaniel375.hua4gmonnueva.data

import android.os.SystemClock
import java.io.IOException
import java.util.Locale
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Simulador del módem Huawei para el modo DEMO (sin router),
 * portado de core/demo.py.
 *
 * Responde a las mismas llamadas que el cliente real, así que el modo
 * DEMO pasa por RouterSession y el repositorio exactamente igual que
 * el router real. El simulador:
 *  * «gira la antena» (3°/s) — el nivel de cada celda depende del ángulo;
 *  * elige la mejor celda permitida por el Band Lock (cambio de celda,
 *    CA, 5G NSA);
 *  * reacciona al Band Lock (re-registro), al cambio de antena, al
 *    reinicio (el router desaparece, la sesión vieja caduca) y al
 *    apagado de los datos móviles.
 *
 * Los valores son dinámicos por diseño (la antena gira): RSRP/SINR
 * oscilan alrededor de los valores de referencia de la app Python
 * (SINR 19, RSRP −79, RSRQ −7,0, RSSI −53, salud 98 %).
 */

val DemoSupportedBands: List<Int> = listOf(1, 3, 7, 8, 20, 38)
const val DemoRebootSeconds: Double = 12.0
const val DemoReregisterSeconds: Double = 3.0

data class DemoCell(
    val pci: Int,
    val earfcn: Int,
    val band: Int,
    val enodeb: Int,
    val sector: Int,
    val azimuth: Double,
    val peakRsrp: Double,
    val peakSinr: Double,
    val caBand: Int? = null,
    val nr: Boolean = false
)

val DemoCells: List<DemoCell> = listOf(
    DemoCell(287, 1300, 3, 180123, 12, 40.0, -78.0, 19.0, caBand = 1, nr = true),
    DemoCell(112, 6300, 20, 180456, 1, 210.0, -84.0, 13.0),
    DemoCell(45, 3000, 7, 181002, 23, 125.0, -92.0, 8.0)
)

private val UlOffset: Map<Int, Int> = mapOf(
    1 to 18000, 3 to 18000, 7 to 18000, 8 to 18000, 20 to 18000, 38 to 0
)

private fun angleGain(angle: Double, azimuth: Double, cap: Double): Double {
    var diff = Math.abs(angle - azimuth) % 360.0
    diff = min(diff, 360.0 - diff)
    return max(cap, -14.0 * (diff / 60.0).pow(2.0))
}

/** Estado del módem simulado (compartido por todas las «sesiones»). */
class DemoModem(
    private val clock: () -> Long = { SystemClock.elapsedRealtime() },
    seed: Int = 7
) {
    private val t0 = clock()
    private val rng = java.util.Random(seed.toLong())
    var lteMask: Long = LteAllMask
    var networkBand: String = "3FFFFFFF"
    var networkMode: String = "00"
    var antenna: Int = AntennaMode.AUTO.code
    var dataOn: Boolean = true
    /** Contraseña de administración del módem simulado («admin» de fábrica). */
    var password: String = "admin"
    /**
     * PIN de la SIM del simulador: verificación desactivada de
     * fábrica, PIN «1234» y PUK «12345678» (valores fijos del
     * simulador, como la contraseña «admin»). La pantalla DEMO los
     * muestra para poder probar las operaciones.
     */
    var pinEnabled: Boolean = false
    var pinRequired: Boolean = false
    var pukRequired: Boolean = false
    var remainTimes: Int = 3
    var demoPin: String = "1234"
    var demoPuk: String = "12345678"
    /** Ajustes Wi-Fi del simulador (como los de la WebUI del E8372). */
    var wifiSsid: String = "HUAWEI-E8372"
    var wifiHide: Boolean = false
    var wifiEnabled: Boolean = true
    var wifiAuthMode: String = "WPA2-PSK"
    var wifiWpaEncryption: String = "MIX"
    var wifiWepEncryption: String = "WEP128"
    var wifiPsk: String = "demo1234"
    /** Handover: 2 = preferir Wi-Fi (como el valor de fábrica). */
    var wifiHandover: Int = 2
    var bootId: Int = 0
    var offlineUntil: Double = 0.0
    var reregisterUntil: Double = 0.0
    var totalDl: Long = 0
    var totalUl: Long = 0

    fun now(): Double = (clock() - t0) / 1000.0

    fun angle(): Double = (now() * 3.0) % 360.0

    fun angleHint(): String = "${floor(angle()).toInt()}°"

    fun checkOnline() {
        if (now() < offlineUntil) throw IOException("Demo router is rebooting")
    }

    private fun allowed(band: Int): Boolean = (lteMask and (1L shl (band - 1))) != 0L

    private fun levels(cell: DemoCell): Pair<Double, Double> {
        val angle = angle()
        val ext = antenna != AntennaMode.INTERNAL.code // Antena interna: 12 dB peor.
        var rsrp = cell.peakRsrp + angleGain(angle, cell.azimuth, -30.0)
        var sinr = cell.peakSinr + angleGain(angle, cell.azimuth, -22.0) * 0.8
        if (!ext) {
            rsrp -= 12.0
            sinr -= 6.0
        }
        return rsrp to sinr
    }

    fun serving(): DemoCell? {
        if (now() < reregisterUntil) return null
        var best: DemoCell? = null
        var bestRsrp = -999.0
        for (cell in DemoCells) {
            if (!allowed(cell.band)) continue
            val (rsrp, _) = levels(cell)
            if (rsrp > bestRsrp) {
                best = cell
                bestRsrp = rsrp
            }
        }
        return best
    }

    private fun caActive(cell: DemoCell): Boolean =
        cell.caBand != null && allowed(cell.caBand) &&
            Math.abs(levels(cell).first - cell.peakRsrp) < 10.0

    private fun nrActive(cell: DemoCell): Boolean =
        cell.nr && levels(cell).second >= 6.0 && networkMode != NetModeLteOnly

    fun signal(): Map<String, Any?> {
        val cell = serving()
        if (cell == null) {
            return mapOf(
                "rsrp" to "", "sinr" to "", "rsrq" to "", "rssi" to "",
                "pci" to "", "cell_id" to "", "earfcn" to "", "band" to ""
            )
        }
        var (rsrp, sinr) = levels(cell)
        rsrp += rng.nextGaussian() * 0.8
        sinr += rng.nextGaussian() * 1.0
        val rsrq = max(-19.5, min(-3.0, -10.0 + (sinr - 10.0) * 0.35))
        val rssi = rsrp + 25.0 + (-1.0 + rng.nextDouble() * 2.0)
        val ca = caActive(cell)
        val cqi0 = max(1, min(15, Math.round(sinr / 2 + 5).toInt()))
        val cqi1 = if (antenna in listOf(1, 3)) max(0, cqi0 - 1) else 0
        val pusch = max(-10.0, min(23.0, 10.0 + (-80.0 - rsrp) * 0.6))
        val data = mutableMapOf<String, Any?>(
            "rsrp" to "${Math.round(rsrp)}dBm",
            "rsrq" to String.format(Locale.US, "%.1f", rsrq) + "dB",
            "rssi" to "${Math.round(rssi)}dBm",
            "sinr" to "${Math.round(sinr)}dB",
            "pci" to cell.pci.toString(),
            "cell_id" to (cell.enodeb * 256 + cell.sector).toString(),
            "earfcn" to "DL:${cell.earfcn} UL:${cell.earfcn + (UlOffset[cell.band] ?: 18000)}",
            "band" to if (ca) "B${cell.band}+B${cell.caBand}" else cell.band.toString(),
            "dlbandwidth" to "20MHz",
            "ulbandwidth" to "20MHz",
            "tac" to "12345",
            "transmode" to "TM[3]",
            "cqi0" to cqi0.toString(),
            "cqi1" to cqi1.toString(),
            "dl_mcs" to "mcsDownCarrier1Code0:${min(27, cqi0 * 2)}@256QAM " +
                "mcsDownCarrier1Code1:${min(27, cqi1 * 2)}@256QAM",
            "ul_mcs" to "mcsUpCarrier1:${min(28, cqi0 + 8)}@64QAM",
            "txpower" to "PPusch:${String.format(Locale.US, "%.0f", pusch)}dBm PPucch:6dBm",
            "rrc_status" to "1"
        )
        if (nrActive(cell)) {
            data.putAll(
                mapOf(
                    "nrrsrp" to "${Math.round(rsrp - 7)}dBm",
                    "nrsinr" to "${Math.round(sinr - 3)}dB",
                    "nrrsrq" to "-11dB",
                    "nrearfcn" to "627264",
                    "nrpci" to "501",
                    "nrband" to "78",
                    "nrdlbandwidth" to "100MHz"
                )
            )
        }
        return data
    }

    fun status(): Map<String, Any?> {
        val cell = serving()
        val ex = if (cell == null) "0" else if (caActive(cell)) "1011" else "101"
        return mapOf(
            "CurrentNetworkTypeEx" to ex,
            "CurrentNetworkType" to if (cell != null) "19" else "0",
            "ConnectionStatus" to if (dataOn && cell != null) "901" else "902",
            "SimStatus" to "1",
            "ServiceStatus" to if (cell != null) "2" else "0",
            "SignalIcon" to "4"
        )
    }

    fun traffic(): Map<String, Any?> {
        val dl = if (dataOn) rng.nextInt(9_000_000 - 1_000_000 + 1) + 1_000_000 else 0
        val ul = if (dataOn) rng.nextInt(2_000_000 - 100_000 + 1) + 100_000 else 0
        totalDl += dl
        totalUl += ul
        return mapOf(
            "CurrentDownloadRate" to dl.toString(),
            "CurrentUploadRate" to ul.toString(),
            "TotalDownload" to totalDl.toString(),
            "TotalUpload" to totalUl.toString(),
            "CurrentConnectTime" to now().toInt().toString()
        )
    }

    /** Mes demo fijo de la vista (H-M19): bajada 8,4 + subida 1,1
     * = 9,5 GB, sin crecer con el tráfico simulado. */
    fun monthStatistics(): Map<String, Any?> = mapOf(
        "CurrentMonthDownload" to (8.4 * 1024 * 1024 * 1024).toLong().toString(),
        "CurrentMonthUpload" to (1.1 * 1024 * 1024 * 1024).toLong().toString()
    )

    /** Plan mensual del simulador: sin límite hasta que se configure uno. */
    var planStartDay: Int = 1
    var planDataLimit: String = "0"
    var planThreshold: Int = 90

    fun startDate(): Map<String, Any?> = mapOf(
        "StartDay" to planStartDay.toString(),
        "DataLimit" to planDataLimit,
        "MonthThreshold" to planThreshold.toString()
    )

    fun setStartDate(startDay: Int, dataLimit: String, monthThreshold: Int) {
        planStartDay = startDay
        planDataLimit = dataLimit
        planThreshold = monthThreshold
    }

    /**
     * SMS demo inyectables (sistema de notificaciones, 2026-12-02):
     * la bandeja demo NO tiene SIM con mensajes, así que sin
     * inyección está vacía, sin inventar nada. La lista es
     * COMPARTIDA por todas las sesiones DEMO (companion): cada
     * `createDemoSession()` crea su propio `DemoModem`, así que una
     * lista por instancia sería invisible para la sesión del
     * servicio de supervisión, que es justo la que hay que probar.
     * SIN generación automática: solo se añade lo que `addDemoSms`
     * recibe por una acción explícita de prueba (el botón del centro
     * de notificaciones en DEMO); nunca un temporizador.
     */
    companion object {
        val demoSms = mutableListOf<SmsMessage>()

        /**
         * Inyecta un SMS demo fijo en la bandeja (acción explícita
         * de prueba). El índice es el siguiente libre y la fecha es
         * la actual en UTC, como la entrega el módem.
         */
        fun addDemoSms(phone: String, content: String) {
            val nextIndex = (demoSms.maxOfOrNull { it.index } ?: 0) + 1
            demoSms.add(
                SmsMessage(
                    index = nextIndex,
                    phone = phone,
                    content = content,
                    date = utcNowString(),
                    isRead = false
                )
            )
        }

        /** Borra los SMS demo inyectados (vuelve a la bandeja vacía). */
        fun clearDemoSms() {
            demoSms.clear()
        }
    }

    /** Bandeja demo: solo los SMS inyectados con `addDemoSms`. */
    fun smsCount(): Map<String, Any?> = mapOf(
        "LocalInbox" to demoSms.size.toString(),
        "LocalUnread" to demoSms.count { !it.isRead }.toString()
    )

    /** Buzón demo: los inyectados, más recientes primero (como el módem). */
    fun smsList(): Map<String, Any?> = mapOf(
        "Count" to demoSms.size.toString(),
        "Messages" to mapOf(
            "Message" to demoSms
                .sortedByDescending { it.index }
                .map { sms ->
                    mapOf<String, Any?>(
                        "Index" to sms.index.toString(),
                        "Smstat" to if (sms.isRead) "1" else "0",
                        "Phone" to sms.phone,
                        "Content" to sms.content,
                        "Date" to sms.date
                    )
                }
        )
    )

    /** Buzón de enviados demo: vacío (los SMS inyectados son recibidos). */
    fun smsListSent(): Map<String, Any?> = mapOf(
        "Count" to "0",
        "Messages" to mapOf("Message" to emptyList<Any?>())
    )

    /**
     * Equipos de muestra del simulador, como los de la vista: 4
     * equipos con su consumo del mes (4,1 + 2,8 + 1,9 GB y 717 MB
     * suman los 9,5 GB del mes demo). El módem real no entrega
     * consumo por dispositivo; estos valores solo existen en DEMO.
     */
    private val demoDevices = listOf(
        Triple("Galaxy S21+", "192.168.8.102", "AA:BB:CC:DD:EE:01") to 4_402_342_478L,
        Triple("Portátil", "192.168.8.103", "AA:BB:CC:DD:EE:02") to 3_006_477_107L,
        Triple("Smart TV", "192.168.8.105", "AA:BB:CC:DD:EE:03") to 2_040_109_466L,
        Triple("Tablet", "192.168.8.104", "AA:BB:CC:DD:EE:04") to 751_828_992L
    )
    var blockedMacs = mutableSetOf<String>()
    /** Modo del filtro MAC del simulador: "2" lista negra, como el E8372. */
    var macFilterStatus: String = "2"

    fun hostList(): Map<String, Any?> = mapOf(
        "Hosts" to mapOf(
            "Host" to demoDevices.map { (info, monthBytes) ->
                mapOf(
                    "WifiHostName" to info.first,
                    "WifiHostIp" to info.second,
                    "WifiHostMac" to info.third,
                    "MonthBytes" to monthBytes.toString()
                )
            }
        )
    )

    fun macFilterSettings(): Map<String, Any?> {
        val ssid = linkedMapOf<String, Any?>(
            "Index" to "0",
            "WifiMacFilterStatus" to macFilterStatus
        )
        blockedMacs.toList().forEachIndexed { i, mac ->
            val name = demoDevices.firstOrNull { it.first.third == mac }?.first?.first.orEmpty()
            ssid["WifiMacFilterMac$i"] = mac
            ssid["wifihostname$i"] = name
        }
        return mapOf("Ssids" to mapOf("Ssid" to listOf(ssid)))
    }

    fun setMacFilterSettings(data: Map<String, Any?>) {
        val ssids = (data["Ssids"] as? Map<*, *>)?.get("Ssid")
        val items: List<Any?> = when (ssids) {
            is List<*> -> ssids
            else -> listOfNotNull(ssids)
        }
        val next = mutableSetOf<String>()
        (items.firstOrNull() as? Map<*, *>)?.let { ssid ->
            // El modo también se guarda: la pantalla lo cambia y la
            // relectura debe devolverlo, como en el módem real.
            val status = ssid["WifiMacFilterStatus"]?.toString()?.trim().orEmpty()
            if (status in listOf("0", "1", "2")) macFilterStatus = status
            for (i in 0..31) {
                val mac = ssid["WifiMacFilterMac$i"]?.toString().orEmpty()
                if (mac.isNotBlank()) next.add(mac)
            }
        }
        blockedMacs = next
    }

    /**
     * Perfiles APN del simulador (SOLO demo, no son del módem real):
     * «CUBACEL» preconfigurado y predeterminado, como lo trae el
     * E8372, y un segundo perfil «Internet». El de CUBACEL es de
     * solo lectura, como el perfil del operador en el router real.
     */
    var apnProfiles: MutableList<ApnProfile> = mutableListOf(
        ApnProfile(
            index = 0, name = "CUBACEL", apn = "nauta",
            username = "", password = "",
            authMode = ApnAuthMode.AUTO, ipType = ApnIpType.IPV4_IPV6,
            dialupNumber = "*99#", isDefault = true, readOnly = true
        ),
        ApnProfile(
            index = 1, name = "Internet", apn = "internet",
            username = "", password = "",
            authMode = ApnAuthMode.AUTO, ipType = ApnIpType.IPV4_IPV6,
            dialupNumber = "*99#", isDefault = false, readOnly = false
        )
    )

    fun apnProfiles(): Map<String, Any?> = mapOf(
        "Profiles" to mapOf("Profile" to apnProfiles.map { it.toResponseMap() })
    )

    fun setDefaultApnProfile(index: Int) {
        apnProfiles.replaceAll { it.copy(isDefault = it.index == index) }
    }

    fun deleteApnProfile(index: Int) {
        apnProfiles.removeAll { it.index == index }
    }

    fun createApnProfile(profile: ApnProfile) {
        val nextIndex = (apnProfiles.maxOfOrNull { it.index } ?: -1) + 1
        if (profile.isDefault) apnProfiles.replaceAll { it.copy(isDefault = false) }
        apnProfiles.add(profile.copy(index = nextIndex))
    }

    fun updateApnProfile(profile: ApnProfile) {
        val i = apnProfiles.indexOfFirst { it.index == profile.index }
        if (i < 0) return
        if (profile.isDefault) apnProfiles.replaceAll { it.copy(isDefault = false) }
        apnProfiles[i] = profile
    }

    /** Ajustes Wi-Fi del simulador (sin red de invitados, como el E8372). */
    fun basicSettings(): Map<String, Any?> = mapOf(
        "WifiSsid" to wifiSsid,
        "WifiHide" to if (wifiHide) "1" else "0"
    )

    fun setBasicSettings(ssid: String, hide: Boolean) {
        wifiSsid = ssid
        wifiHide = hide
    }

    fun securitySettings(): Map<String, Any?> = mapOf(
        "WifiAuthmode" to wifiAuthMode,
        "WifiWpaencryptionmodes" to wifiWpaEncryption,
        "WifiBasicencryptionmodes" to wifiWepEncryption,
        "WifiWepKey1" to "",
        "WifiWpapsk" to wifiPsk
    )

    fun setSecuritySettings(
        authMode: String,
        wpaEncryption: String,
        wepEncryption: String,
        psk: String
    ) {
        wifiAuthMode = authMode
        wifiWpaEncryption = wpaEncryption
        wifiWepEncryption = wepEncryption
        wifiPsk = psk
    }

    fun multiBasicSettings(): Map<String, Any?> = mapOf(
        "Ssids" to mapOf(
            "Ssid" to listOf(
                mapOf(
                    "Index" to "0",
                    "WifiEnable" to if (wifiEnabled) "1" else "0",
                    "WifiSsid" to wifiSsid,
                    "WifiMac" to "AA:BB:CC:DD:EE:FF",
                    "WifiBroadcast" to if (wifiHide) "0" else "1",
                    "WifiAuthmode" to wifiAuthMode,
                    "WifiWpaencryptionmodes" to wifiWpaEncryption,
                    "WifiWepKeyIndex" to "0",
                    "wifiguestofftime" to "0",
                    "wifiisguestnetwork" to "0"
                )
            )
        )
    )

    fun setMultiBasicSettings(data: Map<String, Any?>) {
        val ssids = (data["Ssids"] as? Map<*, *>)?.get("Ssid")
        val items: List<Any?> = when (ssids) {
            is List<*> -> ssids
            else -> listOfNotNull(ssids)
        }
        (items.firstOrNull() as? Map<*, *>)?.let { ssid ->
            ssid["WifiEnable"]?.toString()?.let { wifiEnabled = it == "1" }
            ssid["WifiSsid"]?.toString()?.let { wifiSsid = it }
        }
    }

    fun handoverSetting(): Map<String, Any?> = mapOf("Handover" to wifiHandover.toString())

    fun setHandoverSetting(value: Int) {
        wifiHandover = value
    }

    /**
     * Guía rápida del simulador (SOLO demo): la entrada `Ssid`
     * principal con su clave, como la devuelve
     * `wlan/wlan-guide-settings` en el módem real.
     */
    var autoUpdate: Boolean = true

    fun guideSettings(): Map<String, Any?> = mapOf(
        "Ssids" to mapOf(
            "Ssid" to listOf(
                mapOf(
                    "Index" to "0",
                    "WifiEnable" to if (wifiEnabled) "1" else "0",
                    "WifiSsid" to wifiSsid,
                    "WifiMac" to "AA:BB:CC:DD:EE:FF",
                    "WifiBroadcast" to if (wifiHide) "0" else "1",
                    "WifiAuthmode" to wifiAuthMode,
                    "WifiWpaencryptionmodes" to wifiWpaEncryption,
                    "WifiWepKeyIndex" to "0",
                    "wifiguestofftime" to "0",
                    "wifiisguestnetwork" to "0",
                    "WifiWpapsk" to wifiPsk
                )
            )
        )
    )

    /**
     * Aplica la guía rápida en el simulador: SSID, clave y ocultar
     * de la entrada `Ssid`, y la contraseña de `accountInfo` (como
     * el cambio normal en DEMO: la actual debe coincidir y la
     * nueva se guarda; si no cambia, no se toca nada).
     */
    fun setGuideSettings(data: Map<String, Any?>) {
        val ssids = (data["Ssids"] as? Map<*, *>)?.get("Ssid")
        val items: List<Any?> = when (ssids) {
            is List<*> -> ssids
            else -> listOfNotNull(ssids)
        }
        (items.firstOrNull() as? Map<*, *>)?.let { ssid ->
            ssid["WifiSsid"]?.toString()?.let { wifiSsid = it }
            ssid["WifiWpapsk"]?.toString()?.let { wifiPsk = it }
            ssid["WifiBroadcast"]?.toString()?.let { wifiHide = it == "0" }
        }
        val account = data["accountInfo"] as? Map<*, *>
        val current = account?.get("currentpassword")?.toString().orEmpty()
        val new = account?.get("newpassword")?.toString().orEmpty()
        if (current != password) {
            throw RouterApiException(108002, "Contraseña actual incorrecta.")
        }
        if (new.isNotEmpty() && new != password) password = new
    }

    fun autoupdateConfig(): Map<String, Any?> =
        mapOf("auto_update" to if (autoUpdate) "1" else "0")

    fun setAutoupdateConfig(enabled: Boolean) {
        autoUpdate = enabled
    }

    /**
     * Conexión móvil del simulador (SOLO demo): roaming
     * desactivado, siempre conectado (MaxIdelTime 0), modo
     * automático, MTU 1500. `auto_dial_switch` y
     * `pdp_always_on` a 1, como vienen de fábrica.
     */
    var dialUpRoamAutoConnect: Int = 0
    var dialUpMaxIdleTime: Int = 0
    var dialUpConnectMode: Int = 0
    var dialUpMtu: Int = 1500
    var dialUpAutoDialSwitch: Int = 1
    var dialUpPdpAlwaysOn: Int = 1

    fun dialUpConnection(): Map<String, Any?> = mapOf(
        "RoamAutoConnectEnable" to dialUpRoamAutoConnect.toString(),
        "MaxIdelTime" to dialUpMaxIdleTime.toString(),
        "ConnectMode" to dialUpConnectMode.toString(),
        "MTU" to dialUpMtu.toString(),
        "auto_dial_switch" to dialUpAutoDialSwitch.toString(),
        "pdp_always_on" to dialUpPdpAlwaysOn.toString()
    )

    fun setDialUpConnection(settings: DialUpConnectionSettings) {
        dialUpRoamAutoConnect = settings.roamAutoConnectEnable ?: 0
        dialUpMaxIdleTime = settings.maxIdleTime ?: 0
        dialUpConnectMode = settings.connectMode ?: 0
        dialUpMtu = settings.mtu ?: 1500
        dialUpAutoDialSwitch = settings.autoDialSwitch ?: 0
        dialUpPdpAlwaysOn = settings.pdpAlwaysOn ?: 0
    }

    /**
     * Ajustes DHCP del simulador (SOLO demo): IP 192.168.8.1,
     * máscara /24, DHCP encendido, rango .100–.200, concesión
     * 86400 s (24 h) y DNS sin manual (primario/secundario
     * vacíos: NO se inventa un 8.8.8.8).
     */
    var dhcpIpAddress: String = "192.168.8.1"
    var dhcpLanNetmask: String = "255.255.255.0"
    var dhcpStatus: Int = 1
    var dhcpStartIp: String = "192.168.8.100"
    var dhcpEndIp: String = "192.168.8.200"
    var dhcpLeaseTime: Int = 86400
    var dhcpDnsStatus: Int = 1
    var dhcpPrimaryDns: String = ""
    var dhcpSecondaryDns: String = ""
    var dhcpShowDnsSetting: Int = 1

    fun dhcpSettings(): Map<String, Any?> = mapOf(
        "DhcpIPAddress" to dhcpIpAddress,
        "DhcpLanNetmask" to dhcpLanNetmask,
        "DhcpStatus" to dhcpStatus.toString(),
        "DhcpStartIPAddress" to dhcpStartIp,
        "DhcpEndIPAddress" to dhcpEndIp,
        "DhcpLeaseTime" to dhcpLeaseTime.toString(),
        "DnsStatus" to dhcpDnsStatus.toString(),
        "PrimaryDns" to dhcpPrimaryDns,
        "SecondaryDns" to dhcpSecondaryDns,
        "ShowDnsSetting" to dhcpShowDnsSetting.toString()
    )

    fun setDhcpSettings(settings: DhcpSettings) {
        dhcpIpAddress = settings.ipAddress ?: "192.168.8.1"
        dhcpLanNetmask = settings.lanNetmask ?: "255.255.255.0"
        dhcpStatus = settings.status ?: 1
        dhcpStartIp = settings.startIpAddress ?: "192.168.8.100"
        dhcpEndIp = settings.endIpAddress ?: "192.168.8.200"
        dhcpLeaseTime = settings.leaseTime ?: 86400
        dhcpDnsStatus = settings.dnsStatus ?: 1
        dhcpPrimaryDns = settings.primaryDns ?: ""
        dhcpSecondaryDns = settings.secondaryDns ?: ""
        dhcpShowDnsSetting = settings.showDnsSetting ?: 1
    }

    /**
     * Seguridad del simulador (SOLO demo): cortafuegos con los
     * valores por defecto DE LA LIBRERÍA (1/0/1/0/0, NO del
     * módem real), DMZ apagada, UPnP encendido, SIP ALG
     * encendido con puerto 5060 (HIPÓTESIS H-SEG-4: 5060 es el
     * puerto estándar SIP, no un valor leído del E8372h-153) y
     * una URL de ejemplo en el filtro URL (marcada demo).
     */
    var firewallMainSwitch: Int = 1
    var firewallIpFilterSwitch: Int = 0
    var firewallWanPortPingSwitch: Int = 1
    var firewallUrlFilterSwitch: Int = 0
    var firewallMacFilterSwitch: Int = 0
    var dmzStatus: Int = 0
    var dmzIpAddress: String = ""
    var upnpStatus: Int = 1
    var sipStatus: Int = 1
    var sipPort: Int = 5060
    var urlFilterRules: List<String> = listOf("ejemplo.com")

    fun firewallSwitch(): Map<String, Any?> = mapOf(
        "FirewallMainSwitch" to firewallMainSwitch.toString(),
        "FirewallIPFilterSwitch" to firewallIpFilterSwitch.toString(),
        "FirewallWanPortPingSwitch" to firewallWanPortPingSwitch.toString(),
        "firewallurlfilterswitch" to firewallUrlFilterSwitch.toString(),
        "firewallmacfilterswitch" to firewallMacFilterSwitch.toString()
    )

    fun setFirewallSwitch(settings: FirewallSwitchSettings) {
        firewallMainSwitch = settings.firewallMainSwitch ?: 1
        firewallIpFilterSwitch = settings.firewallIpFilterSwitch ?: 0
        firewallWanPortPingSwitch = settings.firewallWanPortPingSwitch ?: 1
        firewallUrlFilterSwitch = settings.firewallUrlFilterSwitch ?: 0
        firewallMacFilterSwitch = settings.firewallMacFilterSwitch ?: 0
    }

    fun dmzSettings(): Map<String, Any?> = mapOf(
        "DmzStatus" to dmzStatus.toString(),
        "DmzIPAddress" to dmzIpAddress
    )

    fun setDmzSettings(settings: DmzSettings) {
        dmzStatus = settings.status ?: 0
        dmzIpAddress = settings.ipAddress ?: ""
    }

    fun upnpSettings(): Map<String, Any?> = mapOf(
        "UpnpStatus" to upnpStatus.toString()
    )

    fun setUpnpSettings(settings: UpnpSettings) {
        upnpStatus = settings.status ?: 0
    }

    fun sipSettings(): Map<String, Any?> = mapOf(
        "SipStatus" to sipStatus.toString(),
        "SipPort" to sipPort.toString()
    )

    fun setSipSettings(settings: SipSettings) {
        sipStatus = settings.status ?: 0
        sipPort = settings.port ?: 5060
    }

    /** Filtro URL del simulador: una URL de ejemplo (demo) con estado On. */
    fun urlFilter(): Map<String, Any?> = mapOf(
        "UrlFilterList" to urlFilterRules.map { url ->
            mapOf<String, Any?>("Url" to url, "Status" to "1")
        }
    )

    /** Solo lectura del simulador: sin reglas en filtro IP, servidores ni aplicaciones. */
    fun lanIpFilter(): Map<String, Any?> = mapOf("LanIPFilterList" to emptyList<Any>())

    fun virtualServers(): Map<String, Any?> = mapOf("VirtualServerList" to emptyList<Any>())

    fun specialApplications(): Map<String, Any?> =
        mapOf("SpecialApplicationList" to emptyList<Any>())

    /** NAT del simulador: valor crudo «1» (qué modo es, sin verificar, D-SEG-2). */
    fun natSettings(): Map<String, Any?> = mapOf("NATType" to "1")

    /**
     * Diagnóstico del simulador (valores FIJOS, no del módem
     * real; los campos reales son desconocidos, H-DG-3/H-DG-4).
     * El GET posterior a un set devuelve el resultado fijo
     * (terminado desde el primer sondeo); sin set previo, mapa
     * vacío (sin resultado: H-DG-13).
     */
    var lastPingHost: String? = null
    var lastTraceHost: String? = null
    var lastTraceMaxHops: Int = 30

    fun setDiagnosePing(host: String, timeoutMs: Int) {
        lastPingHost = host
    }

    /** Ping del simulador: 4 paquetes, tiempos 24/26/23/25 ms, pérdida 0 %. */
    fun diagnosePing(): Map<String, Any?> {
        val host = lastPingHost ?: return emptyMap()
        return mapOf(
            "Host" to host,
            "PacketsSent" to "4",
            "PacketsReceived" to "4",
            "PacketLoss" to "0",
            "MinTime" to "23",
            "AvgTime" to "24",
            "MaxTime" to "26",
            "Times" to listOf("24", "26", "23", "25")
        )
    }

    fun setDiagnoseTraceroute(host: String, maxHopCount: Int, timeoutMs: Int) {
        lastTraceHost = host
        lastTraceMaxHops = maxHopCount
    }

    /** Traceroute del simulador: 3 saltos fijos (terminado desde el primer sondeo). */
    fun diagnoseTraceroute(): Map<String, Any?> {
        val host = lastTraceHost ?: return emptyMap()
        return mapOf(
            "Host" to host,
            "Finished" to "1",
            "TraceHop" to listOf(
                mapOf<String, Any?>(
                    "Hop" to "1", "Host" to "192.168.8.1",
                    "Ip" to "192.168.8.1", "Time" to "1"
                ),
                mapOf<String, Any?>(
                    "Hop" to "2", "Host" to "10.20.30.1",
                    "Ip" to "10.20.30.1", "Time" to "12"
                ),
                mapOf<String, Any?>(
                    "Hop" to "3", "Host" to "8.8.8.8",
                    "Ip" to "8.8.8.8", "Time" to "24"
                )
            )
        )
    }

    /** `tracerouteresult` del simulador: mismo resultado fijo (duplicado, H-DG-4). */
    fun traceRouteResult(): Map<String, Any?> = diagnoseTraceroute()

    /** Reinicio programado del simulador: desactivado (hora 03:00 sin usar). */
    fun timeReboot(): Map<String, Any?> = mapOf(
        "RebootEnable" to "0",
        "RebootTime" to "03:00"
    )

    /** Servicio WAN del simulador: «Internet». */
    fun wanServiceName(): Map<String, Any?> = mapOf("WanServiceName" to "Internet")

    /** Diagnóstico de un toque del simulador: 3 entradas fijas. */
    fun onekeyDiag(): Map<String, Any?> = mapOf(
        "OneKeyDiag" to listOf(
            mapOf<String, Any?>("Name" to "Tarjeta SIM", "Status" to "Correcta"),
            mapOf<String, Any?>("Name" to "Red móvil", "Status" to "Conectada"),
            mapOf<String, Any?>("Name" to "Datos", "Status" to "Activados")
        )
    )

    /** Conectar ahora en DEMO: enciende los datos, como el módem real. */
    fun dialUpDial() {
        checkOnline()
        dataOn = true
    }

    /** Operador actual del simulador (el mismo de currentPlmn). */
    var currentPlmnNumeric: String = "25002"
    var currentPlmnFullName: String = "MegaFon"
    var currentPlmnRat: String = "7"

    /** Registro del simulador: automático de fábrica. */
    var registerMode: String = "0"
    var registerPlmn: String = ""
    var registerRat: String = ""

    fun register(): Map<String, Any?> = mapOf(
        "Mode" to registerMode,
        "Plmn" to registerPlmn,
        "Rat" to registerRat
    )

    /**
     * Cambia el operador en DEMO: en manual, el operador actual
     * pasa a ser el elegido (nombre de la lista demo si se
     * conoce); en automático, vuelve a MegaFon (25002).
     */
    fun setRegister(mode: String, plmn: String, rat: String) {
        checkOnline()
        registerMode = mode
        registerPlmn = plmn
        registerRat = rat
        if (mode == "1") {
            currentPlmnNumeric = plmn
            currentPlmnRat = rat
            currentPlmnFullName = demoOperators
                .firstOrNull { it.numeric == plmn }?.fullName ?: ""
        } else {
            currentPlmnNumeric = "25002"
            currentPlmnFullName = "MegaFon"
            currentPlmnRat = "7"
        }
    }

    /** Reconectar en DEMO: no hay red que soltar; se acepta sin tocar nada. */
    fun reconnect() {
        checkOnline()
    }

    /** Operadores de la lista demo (el escaneo en DEMO los devuelve). */
    val demoOperators: List<PlmnOperator> = listOf(
        PlmnOperator("25002", "MegaFon", "MegaFon", "7", "2"),
        PlmnOperator("25001", "MTS", "MTS", "7", "1"),
        PlmnOperator("25099", "Beeline", "Beeline", "2", "1")
    )

    fun plmnList(): Map<String, Any?> = mapOf(
        "Networks" to mapOf(
            "Network" to demoOperators.map {
                mapOf(
                    "Numeric" to it.numeric,
                    "FullName" to it.fullName,
                    "ShortName" to it.shortName,
                    "Rat" to it.rat,
                    "State" to it.state
                )
            }
        )
    )

    /** GET pin/status del simulador. */
    fun pinStatus(): Map<String, Any?> = mapOf(
        "SimState" to "1",
        "PinState" to if (pinRequired) "1" else "0",
        "PukState" to if (pukRequired) "1" else "0",
        "SimLockEnable" to if (pinEnabled) "1" else "0",
        "RemainTimes" to remainTimes.toString()
    )

    /** GET pin/save-pin del simulador (autovalidación desactivada). */
    fun pinSavePin(): Map<String, Any?> = mapOf("SavePin" to "0")

    /** Un intento fallido gasta un intento; agotar el PIN pide el PUK. */
    private fun consumePinAttempt() {
        remainTimes -= 1
        if (remainTimes <= 0) {
            pukRequired = true
            pinRequired = false
            remainTimes = 10
        }
    }

    /**
     * POST pin/operate del simulador: misma máquina de estados que
     * la SIM real (3 intentos del PIN, 10 del PUK; agotar el PUK
     * la bloquea para siempre). Un PIN/PUK incorrecto lanza una
     * excepción con el mensaje en español, como el error del router.
     */
    fun pinOperate(
        type: PinOperateType,
        currentPin: String?,
        newPin: String?,
        pukCode: String?
    ) {
        checkOnline()
        when (type) {
            PinOperateType.Verify -> {
                if (!pinRequired) return
                if (currentPin != demoPin) {
                    consumePinAttempt()
                    throw Exception("PIN incorrecto.")
                }
                pinRequired = false
                remainTimes = 3
            }
            PinOperateType.Enable -> {
                if (currentPin != demoPin) {
                    consumePinAttempt()
                    throw Exception("PIN incorrecto.")
                }
                pinEnabled = true
                pinRequired = true
            }
            PinOperateType.Disable -> {
                if (currentPin != demoPin) {
                    consumePinAttempt()
                    throw Exception("PIN incorrecto.")
                }
                pinEnabled = false
                pinRequired = false
            }
            PinOperateType.Change -> {
                if (currentPin != demoPin) {
                    consumePinAttempt()
                    throw Exception("PIN actual incorrecto.")
                }
                demoPin = newPin ?: demoPin
            }
            PinOperateType.Puk -> {
                if (!pukRequired) return
                if (remainTimes <= 0) {
                    throw Exception("La SIM está bloqueada permanentemente: pide una SIM nueva.")
                }
                if (pukCode != demoPuk) {
                    remainTimes -= 1
                    if (remainTimes <= 0) {
                        throw Exception("PUK incorrecto. La SIM está bloqueada permanentemente: pide una SIM nueva.")
                    }
                    throw Exception("PUK incorrecto.")
                }
                pukRequired = false
                pinRequired = false
                remainTimes = 3
                demoPin = newPin ?: demoPin
            }
        }
    }

    fun setNetMode(lteband: Any?, networkband: Any?, networkmode: Any?) {
        lteMask = lteband.toString().toLong(16)
        networkBand = networkband.toString()
        networkMode = networkmode.toString()
        reregisterUntil = now() + DemoReregisterSeconds
    }

    fun reboot() {
        bootId += 1
        offlineUntil = now() + DemoRebootSeconds
        dataOn = true
    }
}

/** Cliente DEMO con la misma estructura que el cliente real. */
class DemoRouterClient(val modem: DemoModem) : RouterClient {
    private var clientBootId: Int = modem.bootId
    private var closed: Boolean = false

    private fun check(): DemoModem {
        modem.checkOnline()
        if (clientBootId != modem.bootId || closed) {
            throw RouterApiException(100003, "No rights (needs login)")
        }
        return modem
    }

    override suspend fun deviceInformation(): Map<String, Any?> {
        check()
        return mapOf(
            "DeviceName" to "B636-336 (demo)",
            "SerialNumber" to "DEMO1234567890",
            "Imei" to "860000000000001",
            "Imsi" to "250020000000001",
            "Iccid" to "8970102000000000001",
            "Msisdn" to "+79000000000",
            "SoftwareVersion" to "11.0.1.1(DEMO)",
            "HardwareVersion" to "WL1B636M",
            "ProductFamily" to "LTE",
            "Classify" to "cpe",
            "workmode" to "LTE"
        )
    }

    override suspend fun deviceSignal(): Map<String, Any?> = check().signal()

    override suspend fun antennaSettings(): Map<String, Any?> =
        mapOf("antenna_type" to check().antenna.toString())

    override suspend fun antennaType(): Map<String, Any?> = antennaSettings()

    override suspend fun antennaStatus(): Map<String, Any?> = antennaSettings()

    override suspend fun antennaSetType(): Map<String, Any?> = antennaSettings()

    override suspend fun setAntennaSettings(code: Int) {
        check().antenna = code
    }

    override suspend fun setControl(control: Int) {
        val modem = check()
        if (control == 1) {
            modem.reboot()
        } else if (control == 2) {
            // Restaurar valores de fábrica en DEMO: no hay nada que
            // restaurar en el simulador; se acepta sin tocar nada.
        } else if (control == 3) {
            // Copia de seguridad en DEMO: se acepta el POST, pero
            // no hay nvram.bak que descargar (downloadRaw lanza).
        } else {
            throw RouterApiException(100002, "No support")
        }
    }

    override suspend fun currentPlmn(): Map<String, Any?> {
        val modem = check()
        return mapOf(
            "State" to "0", "FullName" to modem.currentPlmnFullName,
            "ShortName" to modem.currentPlmnFullName,
            "Numeric" to modem.currentPlmnNumeric, "Rat" to modem.currentPlmnRat
        )
    }

    override suspend fun netMode(): Map<String, Any?> {
        val modem = check()
        return mapOf(
            "NetworkMode" to modem.networkMode,
            "NetworkBand" to modem.networkBand,
            "LTEBand" to modem.lteMask.toString(16).uppercase()
        )
    }

    override suspend fun netModeList(): Map<String, Any?> {
        check()
        val bands = DemoSupportedBands.map {
            mapOf<String, Any?>(
                "Name" to "LTE BC$it",
                "Value" to (1L shl (it - 1)).toString(16).uppercase()
            )
        } + mapOf<String, Any?>("Name" to "LTE ALL", "Value" to "7FFFFFFFFFFFFFFF")
        return mapOf(
            "AccessList" to mapOf("Access" to listOf("00", "01", "02", "03")),
            "LTEBandList" to mapOf("LTEBand" to bands)
        )
    }

    override suspend fun setNetMode(lteBand: String, networkBand: String, networkMode: String) {
        check().setNetMode(lteBand, networkBand, networkMode)
    }

    override suspend fun cellInfo(timeoutSeconds: Double?): Map<String, Any?> {
        check()
        throw RouterApiException(100002, "No support")
    }

    override suspend fun plmnList(timeoutSeconds: Double?): Map<String, Any?> =
        check().plmnList()

    override suspend fun monitoringStatus(): Map<String, Any?> = check().status()

    override suspend fun trafficStatistics(): Map<String, Any?> = check().traffic()

    override suspend fun monthStatistics(): Map<String, Any?> = check().monthStatistics()

    override suspend fun startDate(): Map<String, Any?> = check().startDate()
    override suspend fun setStartDate(startDay: Int, dataLimit: String, monthThreshold: Int) {
        check().setStartDate(startDay, dataLimit, monthThreshold)
    }

    override suspend fun smsCount(): Map<String, Any?> = check().smsCount()
    override suspend fun smsList(page: Int, readCount: Int): Map<String, Any?> =
        check().smsList()

    override suspend fun setSmsRead(index: Int) {
        check()
        // Marcar leído en DEMO: el SMS inyectado deja de contar
        // como sin leer (si no, `LocalUnread` no bajaría nunca al
        // abrirlo en la pantalla de SMS).
        DemoModem.demoSms.replaceAll {
            if (it.index == index) it.copy(isRead = true) else it
        }
    }

    override suspend fun deleteSms(index: Int) {
        check()
        DemoModem.demoSms.removeAll { it.index == index }
    }

    override suspend fun sendSms(phone: String, message: String) {
        // La bandeja demo está vacía (sin SIM con mensajes), así que
        // nunca hay un mensaje al que responder; sin operación.
        check()
    }

    override suspend fun smsListSent(page: Int, readCount: Int): Map<String, Any?> =
        check().smsListSent()

    override suspend fun sendStatus(): Map<String, Any?> {
        check()
        return emptyMap()
    }

    override suspend fun hostList(): Map<String, Any?> = check().hostList()
    override suspend fun macFilterSettings(): Map<String, Any?> =
        check().macFilterSettings()

    override suspend fun setMacFilterSettings(data: Map<String, Any?>) {
        check().setMacFilterSettings(data)
    }

    override suspend fun basicSettings(): Map<String, Any?> = check().basicSettings()
    override suspend fun setBasicSettings(ssid: String, hide: Boolean, restart: Boolean) {
        check().setBasicSettings(ssid, hide)
    }

    override suspend fun securitySettings(): Map<String, Any?> = check().securitySettings()
    override suspend fun setSecuritySettings(
        authMode: String,
        wpaEncryption: String,
        wepEncryption: String,
        wepKey: String,
        psk: String,
        restart: Boolean
    ) {
        check().setSecuritySettings(authMode, wpaEncryption, wepEncryption, psk)
    }

    override suspend fun multiBasicSettings(): Map<String, Any?> =
        check().multiBasicSettings()

    override suspend fun setMultiBasicSettings(data: Map<String, Any?>) {
        check().setMultiBasicSettings(data)
    }

    override suspend fun handoverSetting(): Map<String, Any?> = check().handoverSetting()
    override suspend fun setHandoverSetting(value: Int) {
        check().setHandoverSetting(value)
    }

    override suspend fun guideSettings(): Map<String, Any?> = check().guideSettings()
    override suspend fun setGuideSettings(data: Map<String, Any?>) {
        check().setGuideSettings(data)
    }

    override suspend fun autoupdateConfig(): Map<String, Any?> =
        check().autoupdateConfig()
    override suspend fun setAutoupdateConfig(enabled: Boolean) {
        check().setAutoupdateConfig(enabled)
    }

    override suspend fun mobileDataswitch(): Map<String, Any?> =
        mapOf("dataswitch" to if (check().dataOn) "1" else "0")

    override suspend fun setMobileDataswitch(value: Int) {
        check().dataOn = value != 0
    }

    override suspend fun apnProfiles(): Map<String, Any?> = check().apnProfiles()

    override suspend fun setDefaultApnProfile(index: Int) {
        check().setDefaultApnProfile(index)
    }

    override suspend fun deleteApnProfile(index: Int) {
        check().deleteApnProfile(index)
    }

    override suspend fun createApnProfile(profile: ApnProfile) {
        check().createApnProfile(profile)
    }

    override suspend fun updateApnProfile(profile: ApnProfile) {
        check().updateApnProfile(profile)
    }

    override suspend fun changeRouterPassword(current: String, new: String): Boolean {
        val modem = check()
        if (current != modem.password) {
            throw RouterApiException(108002, "Contraseña actual incorrecta.")
        }
        modem.password = new
        return true
    }

    override suspend fun pinStatus(): Map<String, Any?> = check().pinStatus()

    override suspend fun pinSavePin(): Map<String, Any?> = check().pinSavePin()

    override suspend fun pinOperate(
        type: PinOperateType,
        currentPin: String?,
        newPin: String?,
        pukCode: String?
    ) {
        check().pinOperate(type, currentPin, newPin, pukCode)
    }

    override suspend fun dialUpConnection(): Map<String, Any?> =
        check().dialUpConnection()

    override suspend fun setDialUpConnection(settings: DialUpConnectionSettings) {
        check().setDialUpConnection(settings)
    }

    override suspend fun dhcpSettings(): Map<String, Any?> =
        check().dhcpSettings()

    override suspend fun setDhcpSettings(settings: DhcpSettings) {
        check().setDhcpSettings(settings)
    }

    override suspend fun firewallSwitch(): Map<String, Any?> =
        check().firewallSwitch()

    override suspend fun setFirewallSwitch(settings: FirewallSwitchSettings) {
        check().setFirewallSwitch(settings)
    }

    override suspend fun dmzSettings(): Map<String, Any?> =
        check().dmzSettings()

    override suspend fun setDmzSettings(settings: DmzSettings) {
        check().setDmzSettings(settings)
    }

    override suspend fun upnpSettings(): Map<String, Any?> =
        check().upnpSettings()

    override suspend fun setUpnpSettings(settings: UpnpSettings) {
        check().setUpnpSettings(settings)
    }

    override suspend fun sipSettings(): Map<String, Any?> =
        check().sipSettings()

    override suspend fun setSipSettings(settings: SipSettings) {
        check().setSipSettings(settings)
    }

    override suspend fun urlFilter(): Map<String, Any?> = check().urlFilter()

    override suspend fun lanIpFilter(): Map<String, Any?> = check().lanIpFilter()

    override suspend fun virtualServers(): Map<String, Any?> =
        check().virtualServers()

    override suspend fun specialApplications(): Map<String, Any?> =
        check().specialApplications()

    override suspend fun natSettings(): Map<String, Any?> = check().natSettings()

    override suspend fun diagnosePing(): Map<String, Any?> = check().diagnosePing()

    override suspend fun setDiagnosePing(host: String, timeoutMs: Int) {
        check().setDiagnosePing(host, timeoutMs)
    }

    override suspend fun diagnoseTraceroute(): Map<String, Any?> =
        check().diagnoseTraceroute()

    override suspend fun setDiagnoseTraceroute(host: String, maxHopCount: Int, timeoutMs: Int) {
        check().setDiagnoseTraceroute(host, maxHopCount, timeoutMs)
    }

    override suspend fun traceRouteResult(): Map<String, Any?> = check().traceRouteResult()

    override suspend fun timeReboot(): Map<String, Any?> = check().timeReboot()

    override suspend fun wanServiceName(): Map<String, Any?> = check().wanServiceName()

    override suspend fun onekeyDiag(): Map<String, Any?> = check().onekeyDiag()

    override suspend fun downloadRaw(path: String): ByteArray {
        check()
        // La copia real solo existe en el router: en DEMO no hay
        // nvram.bak que descargar (la pantalla nunca lo llama).
        throw UnsupportedOperationException("No disponible en DEMO")
    }

    override suspend fun dialUpDial() {
        check().dialUpDial()
    }

    override suspend fun register(): Map<String, Any?> = check().register()

    override suspend fun setRegister(mode: String, plmn: String, rat: String) {
        check().setRegister(mode, plmn, rat)
    }

    override suspend fun reconnect() {
        check().reconnect()
    }

    override suspend fun getEndpoint(endpoint: String): Map<String, Any?> {
        check()
        // El cliente DEMO no tiene GET crudo (como en Python):
        // las fuentes extra del escáner no existen en DEMO.
        throw RouterApiException(100002, "No support")
    }

    override suspend fun close() {
        closed = true
    }
}

/** Fábrica de clientes DEMO para RouterSession(factory = ...). */
fun demoClientFactory(modem: DemoModem = DemoModem()): RouterClientFactory =
    { _, _, _, _, _ -> DemoRouterClient(modem) }

/** Azimut actual del simulador, para la firma del modo DEMO. */
fun demoAngleHint(modem: DemoModem): String = modem.angleHint()
