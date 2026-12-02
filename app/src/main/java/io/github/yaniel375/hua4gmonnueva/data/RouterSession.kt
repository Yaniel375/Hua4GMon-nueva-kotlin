package io.github.yaniel375.hua4gmonnueva.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.net.SocketFactory

/**
 * Sesión con un router Huawei, portada de core/router.py.
 *
 * Es el único punto que conoce al cliente de bajo nivel (RouterClient):
 * la UI y el repositorio solo trabajan con RouterDataSource.
 * Todas las peticiones se serializan con un Mutex (en Python, un RLock).
 *
 * Seguridad del reattach (H-32): el estado «datos apagados» se guarda
 * en SharedPreferences ANTES de apagar los datos. Si el proceso muere
 * a mitad, el próximo open()/close() vuelve a encender los datos.
 */

/** Cliente de bajo nivel: un grupo de endpoints del router. */
interface RouterClient {
    suspend fun deviceInformation(): Map<String, Any?>
    suspend fun deviceSignal(): Map<String, Any?>
    suspend fun antennaSettings(): Map<String, Any?>
    suspend fun antennaType(): Map<String, Any?>
    suspend fun antennaStatus(): Map<String, Any?>
    suspend fun antennaSetType(): Map<String, Any?>
    suspend fun setAntennaSettings(code: Int)
    suspend fun setControl(control: Int)
    suspend fun currentPlmn(): Map<String, Any?>
    suspend fun netMode(): Map<String, Any?>
    suspend fun netModeList(): Map<String, Any?>
    suspend fun setNetMode(lteBand: String, networkBand: String, networkMode: String)
    suspend fun cellInfo(timeoutSeconds: Double? = null): Map<String, Any?>
    suspend fun plmnList(timeoutSeconds: Double? = null): Map<String, Any?>
    suspend fun monitoringStatus(): Map<String, Any?>
    suspend fun trafficStatistics(): Map<String, Any?>
    suspend fun monthStatistics(): Map<String, Any?>
    suspend fun startDate(): Map<String, Any?>
    suspend fun setStartDate(startDay: Int, dataLimit: String, monthThreshold: Int)
    suspend fun smsCount(): Map<String, Any?>
    suspend fun smsList(page: Int = 1, readCount: Int = 20): Map<String, Any?>
    suspend fun smsListSent(page: Int = 1, readCount: Int = 20): Map<String, Any?>
    suspend fun sendStatus(): Map<String, Any?>
    suspend fun setSmsRead(index: Int)
    suspend fun deleteSms(index: Int)
    suspend fun sendSms(phone: String, message: String)
    suspend fun hostList(): Map<String, Any?>
    suspend fun macFilterSettings(): Map<String, Any?>
    suspend fun setMacFilterSettings(data: Map<String, Any?>)
    suspend fun basicSettings(): Map<String, Any?>
    suspend fun setBasicSettings(ssid: String, hide: Boolean, restart: Boolean = true)
    suspend fun securitySettings(): Map<String, Any?>
    suspend fun setSecuritySettings(
        authMode: String,
        wpaEncryption: String,
        wepEncryption: String,
        wepKey: String,
        psk: String,
        restart: Boolean = true
    )
    suspend fun multiBasicSettings(): Map<String, Any?>
    suspend fun setMultiBasicSettings(data: Map<String, Any?>)
    suspend fun handoverSetting(): Map<String, Any?>
    suspend fun setHandoverSetting(value: Int)
    /** Guía rápida: GET/POST wlan/wlan-guide-settings. */
    suspend fun guideSettings(): Map<String, Any?>
    suspend fun setGuideSettings(data: Map<String, Any?>)
    /** Descarga automática de actualizaciones. */
    suspend fun autoupdateConfig(): Map<String, Any?>
    suspend fun setAutoupdateConfig(enabled: Boolean)
    suspend fun mobileDataswitch(): Map<String, Any?>
    suspend fun setMobileDataswitch(value: Int)
    /** Perfiles APN (`dialup/profiles`): lectura y escrituras. */
    suspend fun apnProfiles(): Map<String, Any?>
    suspend fun setDefaultApnProfile(index: Int)
    suspend fun deleteApnProfile(index: Int)
    suspend fun createApnProfile(profile: ApnProfile)
    suspend fun updateApnProfile(profile: ApnProfile)
    /** POST user/password: cambia la contraseña de administración. */
    suspend fun changeRouterPassword(current: String, new: String): Boolean
    /** GET pin/status (estado del PIN de la SIM). */
    suspend fun pinStatus(): Map<String, Any?>
    /** GET pin/save-pin (autovalidación, solo lectura). */
    suspend fun pinSavePin(): Map<String, Any?>
    /** POST pin/operate (cifrado): verificar/activar/desactivar/cambiar/PUK. */
    suspend fun pinOperate(
        type: PinOperateType,
        currentPin: String? = null,
        newPin: String? = null,
        pukCode: String? = null
    )
    /** GET dialup/connection (ajustes de conexión móvil). */
    suspend fun dialUpConnection(): Map<String, Any?>
    /** POST dialup/connection (texto plano): los seis campos siempre. */
    suspend fun setDialUpConnection(settings: DialUpConnectionSettings)
    /** GET dhcp/settings (ajustes DHCP). */
    suspend fun dhcpSettings(): Map<String, Any?>
    /** POST dhcp/settings (texto plano): los diez campos siempre. */
    suspend fun setDhcpSettings(settings: DhcpSettings)
    /** GET security/firewall-switch (los 5 interruptores del cortafuegos). */
    suspend fun firewallSwitch(): Map<String, Any?>
    /** POST security/firewall-switch (texto plano): los cinco campos siempre. */
    suspend fun setFirewallSwitch(settings: FirewallSwitchSettings)
    /** GET security/dmz (estado + IP del host DMZ). */
    suspend fun dmzSettings(): Map<String, Any?>
    /** POST security/dmz (texto plano): DmzStatus + DmzIPAddress. */
    suspend fun setDmzSettings(settings: DmzSettings)
    /** GET security/upnp (estado). */
    suspend fun upnpSettings(): Map<String, Any?>
    /** POST security/upnp (texto plano): UpnpStatus. */
    suspend fun setUpnpSettings(settings: UpnpSettings)
    /** GET security/sip (estado + puerto SIP ALG). */
    suspend fun sipSettings(): Map<String, Any?>
    /** POST security/sip (texto plano): SipStatus + SipPort. */
    suspend fun setSipSettings(settings: SipSettings)
    /** GET security/url-filter (SOLO LECTURA en v1: su POST no está documentado, H-SEG-5). */
    suspend fun urlFilter(): Map<String, Any?>
    /** GET security/lan-ip-filter (solo lectura). */
    suspend fun lanIpFilter(): Map<String, Any?>
    /** GET security/virtual-servers (solo lectura). */
    suspend fun virtualServers(): Map<String, Any?>
    /** GET security/special-applications (solo lectura). */
    suspend fun specialApplications(): Map<String, Any?>
    /** GET security/nat (solo lectura). */
    suspend fun natSettings(): Map<String, Any?>
    /** GET diagnosis/diagnose_ping (resultado del último ping). */
    suspend fun diagnosePing(): Map<String, Any?>
    /** POST diagnosis/diagnose_ping {Host, Timeout} (texto plano). */
    suspend fun setDiagnosePing(host: String, timeoutMs: Int = 4000)
    /** GET diagnosis/diagnose_traceroute (resultado del último traceroute). */
    suspend fun diagnoseTraceroute(): Map<String, Any?>
    /** POST diagnosis/diagnose_traceroute {Host, MaxHopCount, Timeout} (texto plano). */
    suspend fun setDiagnoseTraceroute(host: String, maxHopCount: Int = 30, timeoutMs: Int = 4000)
    /** GET diagnosis/tracerouteresult (detalle por saltos, o duplicado: H-DG-4). */
    suspend fun traceRouteResult(): Map<String, Any?>
    /** GET diagnosis/time_reboot (solo lectura: no hay setter, H-DG-7). */
    suspend fun timeReboot(): Map<String, Any?>
    /** GET diagnosis/get-wan-service-name (solo lectura). */
    suspend fun wanServiceName(): Map<String, Any?>
    /** GET monitoring/onekey_diag (diagnóstico de un toque, lectura). */
    suspend fun onekeyDiag(): Map<String, Any?>
    /** GET crudo fuera de /api/ (p. ej. nvram.bak), con la misma sesión. */
    suspend fun downloadRaw(path: String): ByteArray
    /** POST dialup/dial {Action: 1} (conectar ahora). */
    suspend fun dialUpDial()
    /** GET net/register (estado de registro del operador). */
    suspend fun register(): Map<String, Any?>
    /** POST net/register {Mode, Plmn, Rat} (texto plano). */
    suspend fun setRegister(mode: String, plmn: String, rat: String)
    /** POST net/reconnect {ReconnectAction: 1} (texto plano). */
    suspend fun reconnect()
    suspend fun getEndpoint(endpoint: String): Map<String, Any?>
    suspend fun close()
}

/** Cliente real sobre HuaweiSession + los grupos tipados del API. */
class HuaweiRouterClient(private val session: HuaweiSession) : RouterClient {
    private val device = DeviceApi(session)
    private val net = NetApi(session)
    private val monitoring = MonitoringApi(session)
    private val dialUp = DialUpApi(session)
    private val dhcp = DhcpApi(session)
    private val security = SecurityApi(session)
    private val diagnosis = DiagnosisApi(session)
    private val sms = SmsApi(session)
    private val wlan = WlanApi(session)
    private val onlineUpdate = OnlineUpdateApi(session)
    private val user = UserApi(session)
    private val pin = PinApi(session)

    override suspend fun deviceInformation(): Map<String, Any?> = device.information()
    override suspend fun deviceSignal(): Map<String, Any?> = device.signal()
    override suspend fun antennaSettings(): Map<String, Any?> = device.getAntennaSettings()
    override suspend fun antennaType(): Map<String, Any?> = device.antennaType()
    override suspend fun antennaStatus(): Map<String, Any?> = device.antennaStatus()
    override suspend fun antennaSetType(): Map<String, Any?> = device.antennaSetType()
    override suspend fun setAntennaSettings(code: Int) {
        device.setAntennaSettings(code)
    }

    override suspend fun setControl(control: Int) {
        device.setControl(control)
    }

    override suspend fun currentPlmn(): Map<String, Any?> = net.currentPlmn()
    override suspend fun netMode(): Map<String, Any?> = net.netMode()
    override suspend fun netModeList(): Map<String, Any?> = net.netModeList()
    override suspend fun setNetMode(lteBand: String, networkBand: String, networkMode: String) {
        net.setNetMode(lteBand, networkBand, networkMode)
    }

    override suspend fun cellInfo(timeoutSeconds: Double?): Map<String, Any?> =
        session.get("net/cell-info", timeoutSeconds)

    override suspend fun plmnList(timeoutSeconds: Double?): Map<String, Any?> =
        // La búsqueda de redes usa lectura larga (60 s); la conexión
        // también queda en 60 s (en Python era 4 s, más estricto).
        session.get("net/plmn-list", timeoutSeconds ?: 60.0)

    override suspend fun monitoringStatus(): Map<String, Any?> = monitoring.status()
    override suspend fun trafficStatistics(): Map<String, Any?> = monitoring.trafficStatistics()
    override suspend fun monthStatistics(): Map<String, Any?> = monitoring.monthStatistics()
    override suspend fun startDate(): Map<String, Any?> = monitoring.startDate()
    override suspend fun setStartDate(startDay: Int, dataLimit: String, monthThreshold: Int) {
        monitoring.setStartDate(startDay, dataLimit, monthThreshold)
    }

    override suspend fun smsCount(): Map<String, Any?> = sms.smsCount()
    override suspend fun smsList(page: Int, readCount: Int): Map<String, Any?> =
        sms.smsList(page, readCount)

    override suspend fun smsListSent(page: Int, readCount: Int): Map<String, Any?> =
        sms.smsListSent(page, readCount)

    override suspend fun sendStatus(): Map<String, Any?> = sms.sendStatus()

    override suspend fun setSmsRead(index: Int) {
        sms.setRead(index)
    }

    override suspend fun deleteSms(index: Int) {
        sms.deleteSms(index)
    }

    override suspend fun sendSms(phone: String, message: String) {
        sms.sendSms(phone, message)
    }

    override suspend fun hostList(): Map<String, Any?> = wlan.hostList()
    override suspend fun macFilterSettings(): Map<String, Any?> = wlan.macFilterSettings()
    override suspend fun setMacFilterSettings(data: Map<String, Any?>) {
        wlan.setMacFilterSettings(data)
    }

    override suspend fun basicSettings(): Map<String, Any?> = wlan.basicSettings()
    override suspend fun setBasicSettings(ssid: String, hide: Boolean, restart: Boolean) {
        wlan.setBasicSettings(ssid, hide, restart)
    }

    override suspend fun securitySettings(): Map<String, Any?> = wlan.securitySettings()
    override suspend fun setSecuritySettings(
        authMode: String,
        wpaEncryption: String,
        wepEncryption: String,
        wepKey: String,
        psk: String,
        restart: Boolean
    ) {
        wlan.setSecuritySettings(authMode, wpaEncryption, wepEncryption, wepKey, psk, restart)
    }

    override suspend fun multiBasicSettings(): Map<String, Any?> = wlan.multiBasicSettings()
    override suspend fun setMultiBasicSettings(data: Map<String, Any?>) {
        wlan.setMultiBasicSettings(data)
    }

    override suspend fun handoverSetting(): Map<String, Any?> = wlan.handoverSetting()
    override suspend fun setHandoverSetting(value: Int) {
        wlan.setHandoverSetting(value)
    }

    override suspend fun guideSettings(): Map<String, Any?> = wlan.guideSettings()
    override suspend fun setGuideSettings(data: Map<String, Any?>) {
        wlan.setGuideSettings(data)
    }

    override suspend fun autoupdateConfig(): Map<String, Any?> =
        onlineUpdate.autoupdateConfig()
    override suspend fun setAutoupdateConfig(enabled: Boolean) {
        onlineUpdate.setAutoupdateConfig(enabled)
    }

    override suspend fun mobileDataswitch(): Map<String, Any?> = dialUp.mobileDataswitch()
    override suspend fun setMobileDataswitch(value: Int) {
        dialUp.setMobileDataswitch(value)
    }

    override suspend fun apnProfiles(): Map<String, Any?> = dialUp.profiles()
    override suspend fun setDefaultApnProfile(index: Int) {
        dialUp.setDefaultProfile(index)
    }

    override suspend fun deleteApnProfile(index: Int) {
        dialUp.deleteProfile(index)
    }

    override suspend fun createApnProfile(profile: ApnProfile) {
        dialUp.createProfile(profile)
    }

    override suspend fun updateApnProfile(profile: ApnProfile) {
        dialUp.updateProfile(profile)
    }

    override suspend fun changeRouterPassword(current: String, new: String): Boolean =
        user.changePassword(current, new)

    override suspend fun pinStatus(): Map<String, Any?> = pin.status()

    override suspend fun pinSavePin(): Map<String, Any?> = pin.savePin()

    override suspend fun pinOperate(
        type: PinOperateType,
        currentPin: String?,
        newPin: String?,
        pukCode: String?
    ) {
        pin.operate(type, currentPin, newPin, pukCode)
    }

    override suspend fun dialUpConnection(): Map<String, Any?> = dialUp.connection()
    override suspend fun setDialUpConnection(settings: DialUpConnectionSettings) {
        dialUp.setConnectionSettings(settings)
    }

    override suspend fun dhcpSettings(): Map<String, Any?> = dhcp.settings()
    override suspend fun setDhcpSettings(settings: DhcpSettings) {
        dhcp.setSettings(settings)
    }

    override suspend fun firewallSwitch(): Map<String, Any?> = security.firewallSwitch()
    override suspend fun setFirewallSwitch(settings: FirewallSwitchSettings) {
        security.setFirewallSwitch(settings)
    }

    override suspend fun dmzSettings(): Map<String, Any?> = security.dmz()
    override suspend fun setDmzSettings(settings: DmzSettings) {
        security.setDmz(settings)
    }

    override suspend fun upnpSettings(): Map<String, Any?> = security.upnp()
    override suspend fun setUpnpSettings(settings: UpnpSettings) {
        security.setUpnp(settings)
    }

    override suspend fun sipSettings(): Map<String, Any?> = security.sip()
    override suspend fun setSipSettings(settings: SipSettings) {
        security.setSip(settings)
    }

    override suspend fun urlFilter(): Map<String, Any?> = security.urlFilter()
    override suspend fun lanIpFilter(): Map<String, Any?> = security.lanIpFilter()
    override suspend fun virtualServers(): Map<String, Any?> = security.virtualServers()
    override suspend fun specialApplications(): Map<String, Any?> =
        security.specialApplications()
    override suspend fun natSettings(): Map<String, Any?> = security.nat()

    override suspend fun diagnosePing(): Map<String, Any?> = diagnosis.diagnosePing()
    override suspend fun setDiagnosePing(host: String, timeoutMs: Int) {
        diagnosis.setDiagnosePing(host, timeoutMs)
    }

    override suspend fun diagnoseTraceroute(): Map<String, Any?> =
        diagnosis.diagnoseTraceroute()
    override suspend fun setDiagnoseTraceroute(host: String, maxHopCount: Int, timeoutMs: Int) {
        diagnosis.setDiagnoseTraceroute(host, maxHopCount, timeoutMs)
    }

    override suspend fun traceRouteResult(): Map<String, Any?> =
        diagnosis.traceRouteResult()
    override suspend fun timeReboot(): Map<String, Any?> = diagnosis.timeReboot()
    override suspend fun wanServiceName(): Map<String, Any?> = diagnosis.wanServiceName()
    override suspend fun onekeyDiag(): Map<String, Any?> = monitoring.onekeyDiag()
    override suspend fun downloadRaw(path: String): ByteArray = session.downloadRaw(path)

    override suspend fun dialUpDial() {
        dialUp.dial()
    }

    override suspend fun register(): Map<String, Any?> = net.register()
    override suspend fun setRegister(mode: String, plmn: String, rat: String) {
        net.setRegister(mode, plmn, rat)
    }

    override suspend fun reconnect() {
        net.reconnect()
    }

    override suspend fun getEndpoint(endpoint: String): Map<String, Any?> =
        session.getShortTimeout(endpoint)

    override suspend fun close() = session.close()
}

/** (url, usuario, contraseña, timeout, socketFactory) → cliente. */
typealias RouterClientFactory = suspend (
    url: String,
    username: String,
    password: String,
    timeoutSeconds: Double,
    socketFactory: SocketFactory?
) -> RouterClient

/** Fábrica real: inicializa la sesión y entra (como Connection en 2.x). */
suspend fun huaweiClientFactory(
    url: String,
    username: String,
    password: String,
    timeoutSeconds: Double,
    socketFactory: SocketFactory?
): RouterClient {
    val session = HuaweiSession(
        url, username, password, timeoutSeconds, socketFactory = socketFactory
    )
    try {
        session.initialize()
        // login() devuelve false solo si el POST no devolvió "OK"
        // (en la práctica, un fallo de login lanza RouterApiException
        // con el código del router: 108001/108002/108006/108007).
        if (!session.login()) {
            throw RouterApiException(108006, "Usuario o contraseña incorrectos.")
        }
    } catch (e: Exception) {
        runCatching { session.close() }
        throw e
    }
    return HuaweiRouterClient(session)
}

/**
 * Persistencia del estado «datos apagados» del reattach.
 * SharedPreferences con apply() (escritura asíncrona, pero el valor
 * queda en memoria de inmediato: un cierre justo después lo ve).
 */
interface DataOffPersistence {
    fun isDataOffPending(): Boolean
    fun setDataOffPending(value: Boolean)
}

class SharedPreferencesDataOffPersistence(context: Context) : DataOffPersistence {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("hua4gmonnueva", Context.MODE_PRIVATE)

    override fun isDataOffPending(): Boolean = prefs.getBoolean(KEY_DATA_OFF_PENDING, false)

    override fun setDataOffPending(value: Boolean) {
        prefs.edit().putBoolean(KEY_DATA_OFF_PENDING, value).apply()
    }

    companion object {
        private const val KEY_DATA_OFF_PENDING = "data_off_pending"
    }
}

/** Resultado del reattach (B-F05): un fallo al reencender deja
 * los datos móviles posiblemente apagados, y la pantalla debe
 * advertirlo en vez de decir solo «sin confirmar». */
data class ReattachResult(
    /** Los datos se apagaron y volvieron a encenderse. */
    val success: Boolean,
    /**
     * true si el reencendido falló: los datos pueden seguir
     * apagados (el flag persistido reintentará encenderlos en
     * el próximo open()/close(), pero hasta entonces no hay
     * garantía). Solo puede ser true con `success == false`.
     */
    val dataMayStillBeOff: Boolean
)

/** Contrato que consumen el repositorio y las pantallas. */
interface RouterDataSource {
    val supports5g: Boolean
    val locksLteOnly: Boolean
    val deviceInfo: Map<String, Any?>
    val supportedBands: List<Int>
    val accessModes: List<String>
    val capsKnown: Boolean
    val originalNetMode: NetModeSettings?
    var surveyEnabled: Boolean

    suspend fun open(): Map<String, Any?>
    suspend fun close()
    suspend fun fetch(): Map<String, Any?>
    suspend fun discoverNetworks(): Pair<Map<String, Any?>, Map<String, String>>
    suspend fun readNetMode(): NetModeSettings?
    suspend fun planBandLock(bands: Iterable<Int>): BandLockPlan
    suspend fun planAllBands(): BandLockPlan
    suspend fun planRestoreOriginal(): BandLockPlan?
    suspend fun applyPlan(plan: BandLockPlan): Boolean
    suspend fun readAntenna(): Int?
    suspend fun setAntenna(code: Int)
    suspend fun applyAntenna(code: Int): Int?
    suspend fun readConfig(): RouterConfig
    suspend fun reboot()
    /**
     * Restaura los valores de fábrica del router
     * (`device/control`, Control 2 = RESET). Borra el nombre y la
     * clave del Wi-Fi, la contraseña de administración y toda la
     * configuración; el router vuelve a arrancar de fábrica.
     */
    suspend fun restoreDefaults()
    /**
     * Reconectar los datos móviles sin reiniciar el router
     * (apaga y vuelve a encender los datos). Devuelve false si
     * no se pudo volver a encenderlos: B-F05 — un false NO es
     * solo «sin confirmar»: los datos pueden seguir apagados
     * (el flag persistido hace que el próximo open()/close()
     * lo reintente, pero hasta entonces el teléfono puede estar
     * sin datos). La pantalla debe advertirlo; [reattachDetailed]
     * lo dice explícito en [ReattachResult.dataMayStillBeOff].
     */
    suspend fun reattach(pauseSeconds: Double = 3.0): Boolean =
        reattachDetailed(pauseSeconds).success
    /**
     * Como [reattach], con el detalle del fallo: si el
     * reencendido falla, `dataMayStillBeOff = true` (los datos
     * pueden seguir apagados: comprobar Inicio o reintentar).
     */
    suspend fun reattachDetailed(pauseSeconds: Double = 3.0): ReattachResult
    /**
     * Interruptor real de datos móviles del ROUTER
     * (`dialup/mobile-dataswitch`): lo enciende o apaga y lo
     * CONFIRMA releyendo el estado del módem. Devuelve true solo si
     * la relectura coincide con lo pedido: un «OK» del POST no basta.
     * Es la acción del botón Cobertura del hero de Inicio. NO toca
     * `dataOffPending` (eso es solo del reattach): si el usuario
     * apaga los datos con el botón, apagados se quedan al cerrar.
     */
    suspend fun setMobileData(enabled: Boolean): Boolean
    suspend fun collectDiagnostics(): Pair<Map<String, Any?>, Map<String, String>>
    /** Plan mensual de datos del módem (límite y umbral de aviso). */
    suspend fun startDate(): DataPlan
    suspend fun setStartDate(plan: DataPlan)
    /** Bandeja de entrada SMS del módem (local, más recientes primero). */
    suspend fun smsCount(): Pair<Int, Int>
    suspend fun smsList(page: Int = 1, readCount: Int = 20): List<SmsMessage>
    /** Buzón de enviados del módem (BoxType 2), más recientes primero. */
    suspend fun smsListSent(page: Int = 1, readCount: Int = 20): List<SmsMessage>
    suspend fun setSmsRead(index: Int)
    suspend fun deleteSms(index: Int)
    /** Envía un SMS desde la SIM del módem (`sms/send-sms`). */
    suspend fun sendSms(phone: String, message: String)
    /** Equipos conectados a la Wi-Fi y bloqueo por filtro MAC. */
    suspend fun connectedDevices(): List<ConnectedDevice>
    suspend fun setDeviceBlocked(device: ConnectedDevice, blocked: Boolean): Boolean
    /**
     * Ajustes del filtro MAC (modo + lista). La escritura devuelve
     * la lista releída o null si el POST pasó pero la relectura no
     * llegó (null NO es un error, es «enviado sin confirmar»; la
     * pantalla lo dice así y no finge éxito).
     */
    suspend fun macFilterSettings(): MacFilterSettings
    suspend fun setMacFilterSettings(settings: MacFilterSettings): MacFilterSettings?
    /**
     * Ajustes Wi-Fi del módem (SSID, clave, modos, invitado,
     * handover). Las escrituras devuelven la configuración
     * releída o null si el POST pasó pero la relectura no llegó
     * (al aplicar, la Wi-Fi se reinicia y el teléfono se
     * desconecta: null NO es un error, es «enviado sin
     * confirmar»; la pantalla lo dice así y no finge éxito).
     */
    suspend fun wifiSettings(): WifiSettings
    suspend fun setWifiEnabled(enabled: Boolean): WifiSettings?
    suspend fun setWifiGuestEnabled(enabled: Boolean): WifiSettings?
    suspend fun setWifiBasic(ssid: String, hide: Boolean): WifiSettings?
    suspend fun setWifiSecurity(
        authMode: String,
        wpaEncryption: String,
        psk: String
    ): WifiSettings?
    suspend fun setWifiHandover(value: Int): WifiSettings?
    /**
     * Configuración rápida (Quick Setup): descarga automática de
     * actualizaciones (GET/POST `online-update/autoupdate-config`).
     * La escritura devuelve el valor releído o null si el POST
     * pasó pero la relectura no llegó (null NO es un error, es
     * «enviado sin confirmar»; la pantalla lo dice así y no finge
     * éxito). Si el firmware no trae el endpoint, la lectura
     * lanza y la pantalla esconde esa sección.
     */
    suspend fun autoupdateConfig(): Boolean?
    suspend fun setAutoupdateConfig(enabled: Boolean): Boolean?
    /**
     * Configuración rápida (Quick Setup): aplica SSID + clave
     * Wi-Fi (+ ocultar SSID) y la contraseña de acceso en UNA
     * sola llamada (POST `wlan/wlan-guide-settings`, cifrado).
     * `currentPassword`/`newPassword` son null si el usuario
     * saltó el paso de la contraseña: la llamada envía entonces
     * la contraseña actual en los tres campos de `accountInfo`
     * (la librería no tiene variante sin `accountInfo`) y la
     * contraseña no cambia. El router cierra la sesión al
     * cambiar la contraseña: se vuelve a entrar con la nueva
     * (como [changeRouterPassword]) y se relee la Wi-Fi;
     * `GuideApplyResult.wifi` es null si la relectura no llegó
     * (al aplicar, la Wi-Fi se reinicia y el teléfono se
     * desconecta: null NO es un error).
     */
    suspend fun applyGuideSettings(
        ssid: String,
        psk: String,
        hide: Boolean,
        currentPassword: String?,
        newPassword: String?
    ): GuideApplyResult
    /**
     * Perfiles APN del módem (`dialup/profiles`). Las escrituras
     * devuelven la lista releída o null si el POST pasó pero la
     * relectura no llegó (null NO es un error, es «enviado sin
     * confirmar»; la pantalla lo dice así y no finge éxito). Si
     * la relectura NO PUDO LEER la lista en ningún intento, se
     * lanza [ApnRereadFailedException] («no se pudo confirmar
     * la lectura»): distinto de null, que es «la lista se leyó
     * y el perfil (aún) no está». Cambiar el perfil
     * predeterminado corta los datos móviles hasta que el módem
     * vuelva a conectar con el perfil nuevo.
     */
    suspend fun apnProfiles(): List<ApnProfile>
    suspend fun setDefaultApnProfile(index: Int): List<ApnProfile>?
    suspend fun deleteApnProfile(index: Int): List<ApnProfile>?
    suspend fun createApnProfile(profile: ApnProfile): List<ApnProfile>?
    suspend fun updateApnProfile(profile: ApnProfile): List<ApnProfile>?
    /**
     * Contraseña de administración del router: la cambia en el
     * módem y vuelve a entrar con la nueva (el router cierra la
     * sesión al cambiarla). Devuelve false si la reentrada falla.
     */
    suspend fun changeRouterPassword(current: String, new: String): Boolean
    /**
     * PIN de la SIM (`pin/status` + `pin/operate`, cifrado). La
     * operación devuelve el estado releído o null si el POST pasó
     * pero la relectura no llegó (null NO es un error, es «enviado
     * sin confirmar»; la pantalla lo dice así y no finge éxito).
     * NUNCA se reintenta un PIN fallido: cada intento gasta un
     * intento en la SIM (3 el PIN, 10 el PUK; agotar el PUK la
     * bloquea para siempre).
     */
    suspend fun pinStatus(): PinStatus
    /** Autovalidación del PIN (`pin/save-pin`, solo lectura): null si no se pudo leer. */
    suspend fun pinSavePinEnabled(): Boolean?
    suspend fun pinOperate(
        type: PinOperateType,
        currentPin: String? = null,
        newPin: String? = null,
        pukCode: String? = null
    ): PinStatus?
    /**
     * Conexión móvil (Dial-Up: `dialup/connection`,
     * `dialup/dial`, `net/register`, `net/reconnect`).
     * Las escrituras con relectura devuelven el estado releído
     * o null si el POST pasó pero la relectura no llegó (null NO
     * es un error, es «enviado sin confirmar»; la pantalla lo
     * dice así y no finge éxito). `dialUpDial` y `reconnect`
     * no tienen estado que releer: el POST con «OK» solo dice
     * que la petición se aceptó y la pantalla lo dice así.
     * `ConnectMode` 0 = automático, 1 = manual: HIPÓTESIS sin
     * verificar en vivo; un valor fuera de {0, 1} se muestra
     * como «Sin datos». `auto_dial_switch` y `pdp_always_on`
     * se preservan sin tocar (uso sin verificar, no se muestran).
     */
    suspend fun dialUpConnection(): DialUpConnectionSettings
    suspend fun setDialUpConnection(settings: DialUpConnectionSettings): DialUpConnectionSettings?
    /**
     * Ajustes DHCP (`dhcp/settings`). La escritura devuelve los
     * ajustes releídos o null si el POST pasó pero la relectura
     * no llegó (null NO es un error, es «enviado sin confirmar»;
     * la pantalla lo dice así y no finge éxito). Cambiar la IP
     * del router desconecta la sesión: la relectura contra la IP
     * vieja fallará casi seguro y ese null es esperado.
     */
    suspend fun dhcpSettings(): DhcpSettings
    suspend fun setDhcpSettings(settings: DhcpSettings): DhcpSettings?
    /**
     * Seguridad (Settings › Security: `security/firewall-switch`,
     * `security/dmz`, `security/upnp`, `security/sip`,
     * `security/url-filter` + los 4 de solo lectura). La lectura
     * agregada lee los 4 con escritura; si uno de ellos falla, la
     * lectura entera falla. El filtro URL y los 4 de solo lectura
     * se leen con runCatching: si el firmware no los trae
     * (100002), quedan en null y la pantalla esconde esa sección.
     * Las escrituras devuelven lo releído o null si el POST pasó
     * pero la relectura no llegó (null NO es un error, es
     * «enviado sin confirmar»; la pantalla lo dice así y no finge
     * éxito). El filtro URL es SOLO LECTURA en v1: su POST no
     * está documentado en ninguna fuente (H-SEG-5) y escribirlo
     * a ciegas es peligroso. Cambiar el cortafuegos o la DMZ
     * puede dejar al teléfono sin entrar a 192.168.8.1: la
     * pantalla lo advierte y la relectura 5×2 s lo cubre.
     */
    suspend fun securitySettings(): SecuritySettings
    suspend fun setFirewallSwitch(settings: FirewallSwitchSettings): FirewallSwitchSettings?
    suspend fun setDmzSettings(settings: DmzSettings): DmzSettings?
    suspend fun setUpnpSettings(settings: UpnpSettings): UpnpSettings?
    suspend fun setSipSettings(settings: SipSettings): SipSettings?
    /**
     * Diagnóstico (Diagnosis: `diagnosis/diagnose_ping`,
     * `diagnosis/diagnose_traceroute`,
     * `diagnosis/tracerouteresult`, `diagnosis/time_reboot`,
     * `diagnosis/get-wan-service-name`,
     * `monitoring/onekey_diag`). La lectura agregada
     * [diagnosisReadOnly] lee los 3 GET de solo lectura por
     * separado (patrón [securitySettings]): el que falla
     * (100002 u otro) queda en null y la pantalla muestra «Sin
     * datos»; solo si no se leyó nada se lanza el primer error.
     * Los POST de ping/traceroute devuelven solo «OK» (aceptado):
     * el resultado se sondea con los GET (el sondeo vive en el
     * ViewModel, no aquí). NO EXISTE cancelación en el router:
     * cancelar solo detiene el sondeo local. [createConfigBackup]
     * hace POST `device/control` Control 3 y descarga
     * `nvram.bak` bajo un solo Mutex; si el POST pasa pero la
     * descarga falla, lanza [BackupDownloadException] (la copia
     * se creó en el router, pero no se descargó).
     */
    suspend fun diagnosisReadOnly(): DiagnosisReadOnly
    suspend fun onekeyDiag(): OneKeyDiagResult
    suspend fun diagnosePing(): PingResult
    suspend fun diagnoseTraceroute(): TracerouteResult
    suspend fun traceRouteResult(): TracerouteResult
    suspend fun setDiagnosePing(host: String, timeoutMs: Int = 4000)
    suspend fun setDiagnoseTraceroute(host: String, maxHopCount: Int = 30, timeoutMs: Int = 4000)
    suspend fun createConfigBackup(): ByteArray
    suspend fun dialUpDial()
    /** Estado de registro (`net/register`, solo lectura). */
    suspend fun registerState(): RegisterState
    /** Operador actual (`net/current-plmn`). */
    suspend fun currentPlmn(): CurrentPlmn
    /**
     * Cambia el operador: manual (`mode` "1", `plmn` Numeric,
     * `rat` tal cual lo dio el escaneo) o automático (`mode`
     * "0", `plmn` "", `rat` ""). Se confirma releyendo
     * `net/current-plmn`: en manual, éxito solo si el operador
     * actual coincide con el elegido; en automático, basta con
     * que la relectura llegue. null = «enviado sin confirmar».
     */
    suspend fun setRegister(mode: String, plmn: String, rat: String): CurrentPlmn?
    suspend fun reconnect()
}

class RouterSession(
    val ip: String,
    /** Contraseña actual de la sesión: cambia al cambiar la contraseña del router. */
    var password: String,
    val username: String = DefaultUsername,
    val timeoutSeconds: Double = DefaultTimeoutSeconds,
    private val factory: RouterClientFactory = ::huaweiClientFactory,
    private val socketFactory: SocketFactory? = null,
    dataOffPersistence: DataOffPersistence? = null,
    /** Amarre a la Wi-Fi del router: se libera al cerrar la sesión. */
    private val wifiBinder: RouterSocketBinder? = null
) : RouterDataSource {

    val url: String = "http://$ip"

    private val mutex = Mutex()
    private var client: RouterClient? = null
    private val persistence = dataOffPersistence
    private var dataOffPending: Boolean = dataOffPersistence?.isDataOffPending() ?: false
    /** La sesión llegó a abrirse (se resetea al cerrar, G-R03). */
    private var wasOpened = false

    override var surveyEnabled: Boolean = false
    private var nextSurveyReadMs: Long = 0L
    private val surveyUnsupported = mutableSetOf<String>()
    private var tick: Int = 0
    private val cache = mutableMapOf<String, Map<String, Any?>>()
    private val unsupported = mutableSetOf<String>()

    override var deviceInfo: Map<String, Any?> = emptyMap()
        private set
    override var supportedBands: List<Int> = emptyList()
        private set
    override var accessModes: List<String> = emptyList()
        private set
    override var capsKnown: Boolean = false
        private set
    override var originalNetMode: NetModeSettings? = null
        private set

    override val supports5g: Boolean get() = modemSupports5g(accessModes)

    /**
     * Band Lock pone el módem en «solo 4G». Solo si los modos del
     * módem se leyeron y entre ellos no hay 5G: mientras net-mode-list
     * no se haya leído, el modo de red no cambia — si no, un módem 5G
     * ocupado al conectar perdería el 5G.
     */
    override val locksLteOnly: Boolean
        get() = capsKnown && "03" in accessModes && !supports5g

    // ---- ciclo de vida ----

    /** Entrada al router (o reentrada). La sesión vieja se cierra. */
    override suspend fun open(): Map<String, Any?> = mutex.withLock {
        closeLocked()
        val newClient = factory(url, username, password, timeoutSeconds, socketFactory)
        val info: Map<String, Any?>
        try {
            info = newClient.deviceInformation()
        } catch (e: Exception) {
            try {
                newClient.close()
            } catch (_: Exception) {
                // Cierre best-effort.
            }
            throw e
        }
        client = newClient
        wasOpened = true
        deviceInfo = info
        tick = 0
        cache.clear()
        unsupported.clear()
        surveyUnsupported.clear()
        nextSurveyReadMs = 0L
        supportedBands = emptyList()
        accessModes = emptyList()
        capsKnown = false
        try {
            readCapabilitiesLocked()
        } catch (e: Exception) {
            val kind = classifyError(e)
            if (kind == ErrorKind.SESSION || kind == ErrorKind.LOGIN_FATAL) throw e
            // Capacidades no disponibles tras el login: se sigue sin ellas.
        }
        if (dataOffPending) {
            // reattach apagó los datos y la sesión vieja no los encendió.
            restoreMobileDataLocked()
        }
        deviceInfo
    }

    override suspend fun close() = mutex.withLock {
        closeLocked()
        // G-R03: el amarre se libera SIEMPRE al cerrar, no solo
        // si la sesión llegó a abrirse. Antes, una entrada
        // fallida (contraseña incorrecta, router apagado) dejaba
        // el NetworkCallback registrado en el ConnectivityManager
        // reteniendo su RouterSocketBinder, porque `wasOpened`
        // seguía en false. El binder es propio de ESTA sesión
        // (uno nuevo por createRealSession): liberarlo aquí no
        // toca el amarre de ninguna sesión nueva.
        wifiBinder?.releaseWifiRequest()
        wasOpened = false
    }

    /** No dejar los datos móviles apagados después de un reattach. */
    private suspend fun restoreMobileDataLocked() {
        try {
            requireClient().setMobileDataswitch(1)
            setDataOffPending(false)
        } catch (_: Exception) {
            // No se pudo re-encender: el próximo open()/close() lo reintenta.
        }
    }

    private suspend fun closeLocked() {
        if (dataOffPending && client != null) restoreMobileDataLocked()
        val connection = client
        client = null
        if (connection != null) {
            try {
                connection.close()
            } catch (_: Exception) {
                // Cierre best-effort.
            }
        }
    }

    private fun requireClient(): RouterClient =
        client ?: throw java.io.IOException("No hay sesión con el router")

    private fun setDataOffPending(value: Boolean) {
        dataOffPending = value
        persistence?.setDataOffPending(value)
    }

    private suspend fun readCapabilitiesLocked() {
        if (originalNetMode == null) originalNetMode = readNetModeLocked()
        val nml = try {
            requireClient().netModeList()
        } catch (e: Exception) {
            if (classifyError(e) == ErrorKind.NETWORK ||
                classifyError(e) == ErrorKind.SESSION
            ) throw e
            return
        }
        supportedBands = parseSupportedBands(nml)
        accessModes = parseAccessModes(nml)
        capsKnown = accessModes.isNotEmpty() && accessModes.all {
            it in setOf("00", "01", "02", "03") || "08" in it
        }
    }

    // ---- sondeo ----

    /** Señal, PLMN y estado de red frescos; estadística según POLL_EVERY. */
    override suspend fun fetch(): Map<String, Any?> = mutex.withLock {
        val c = requireClient()
        val tickNow = tick
        tick += 1
        val before = readNetworkStatusLocked(c)
        val signal = c.deviceSignal().toMutableMap()

        val optionalGetters: Map<String, suspend () -> Map<String, Any?>> = mapOf(
            "plmn" to { c.currentPlmn() },
            "traffic" to { c.trafficStatistics() },
            "month" to { c.monthStatistics() },
            "dataswitch" to { c.mobileDataswitch() }
        )
        for ((name, getter) in optionalGetters) {
            if (name in unsupported) continue
            val every = PollEvery[name] ?: 1
            val due = name in setOf("plmn", "dataswitch") ||
                tickNow % every == 0 || name !in cache
            if (!due) continue
            try {
                cache[name] = getter()
            } catch (e: Exception) {
                cache.remove(name)
                if (isUnsupportedEndpoint(e)) {
                    unsupported.add(name)
                    continue
                }
                val kind = classifyError(e)
                if (kind == ErrorKind.NETWORK || kind == ErrorKind.SESSION) throw e
                // Otro error del endpoint opcional: se ignora y se sigue.
            }
        }

        // `net/cell-info` se lee siempre (cada 5 s) para que la tarjeta
        // «Mejores celdas» vea las vecinas sin abrir el escáner; las
        // fuentes extra solo se leen con el escáner abierto. Nunca se
        // llama a la búsqueda PLMN por tick (puede interrumpir internet).
        val surveyData = mutableMapOf<String, Any?>()
        if (System.currentTimeMillis() >= nextSurveyReadMs) {
            nextSurveyReadMs = System.currentTimeMillis() + 5000
            if ("net/cell-info" !in surveyUnsupported) {
                try {
                    surveyData["_survey_cells"] = c.cellInfo(1.0)
                } catch (e: Exception) {
                    if (classifyError(e) == ErrorKind.SESSION) throw e
                    surveyData["_survey_error"] = humanizeError(e)
                    if (isUnsupportedEndpoint(e)) surveyUnsupported.add("net/cell-info")
                }
            }
            if (surveyEnabled) {
                val (sources, srcErrors) = extraCellSourcesLocked(c)
                surveyData["_extra_cells"] = sources
                surveyData["_extra_cell_errors"] = srcErrors
            }
        }
        val after = readNetworkStatusLocked(c)
        cache["status"] = after
        val fields = listOf(
            "ServiceStatus", "ConnectionStatus", "SimStatus", "CurrentNetworkTypeEx"
        )
        // E-L04: si `monitoring/status` no existe en este firmware
        // (100002 → en `unsupported`), sus mapas vacíos NO son
        // incertidumbre: no hay «sin servicio», hay «sin datos de
        // red». Sin este matiz, `uncertain` quedaba en true siempre
        // y el registro nunca podía salir de «unknown».
        val statusUnsupported = "status" in unsupported
        var uncertain = (!statusUnsupported && (before.isEmpty() || after.isEmpty())) ||
            fields.any { before[it] != after[it] }
        val radioPlmn = (signal["plmn"] as? String)?.trim().orEmpty()
        val networkPlmn = (cache["plmn"]?.get("Numeric") as? String)?.trim().orEmpty()
        if (radioPlmn.isNotEmpty() && networkPlmn.isNotEmpty() && radioPlmn != networkPlmn) {
            uncertain = true
        }
        val merged = mutableMapOf<String, Any?>()
        merged.putAll(signal)
        merged["_network_uncertain"] = uncertain
        // E-L04: el consumidor distingue «endpoint no soportado»
        // de «sin servicio»: con el flag, un registro «unknown»
        // es falta de datos, no falta de red.
        merged["_network_status_unsupported"] = statusUnsupported
        if (uncertain) merged["_observed_plmn"] = radioPlmn
        for (name in listOf("plmn", "status", "traffic", "month", "dataswitch")) {
            cache[name]?.let { merged.putAll(it) }
        }
        merged.putAll(surveyData)
        merged
    }

    /**
     * Endpoints CPE documentados de solo lectura; el firmware que no
     * los soporta no se reintenta.
     * Hardware validation required: device/nbrcellinfo y device/seccellinfo.
     */
    private suspend fun extraCellSourcesLocked(
        c: RouterClient
    ): Pair<Map<String, Any?>, Map<String, String>> {
        val data = mutableMapOf<String, Any?>()
        val errors = mutableMapOf<String, String>()
        for (endpoint in listOf("device/nbrcellinfo", "device/seccellinfo")) {
            if (endpoint in surveyUnsupported) continue
            try {
                data[endpoint] = c.getEndpoint(endpoint)
            } catch (e: Exception) {
                if (classifyError(e) == ErrorKind.SESSION) throw e
                errors[endpoint] = humanizeError(e)
                if (isUnsupportedEndpoint(e)) surveyUnsupported.add(endpoint)
            }
        }
        return data to errors
    }

    private suspend fun readNetworkStatusLocked(c: RouterClient): Map<String, Any?> {
        if ("status" in unsupported) return emptyMap()
        return try {
            c.monitoringStatus()
        } catch (e: Exception) {
            if (classifyError(e) == ErrorKind.SESSION) throw e
            if (isUnsupportedEndpoint(e)) unsupported.add("status")
            emptyMap()
        }
    }

    /**
     * Búsqueda explícita: algunos firmwares interrumpen los datos
     * durante la búsqueda de PLMN.
     */
    override suspend fun discoverNetworks(): Pair<Map<String, Any?>, Map<String, String>> =
        mutex.withLock {
            val c = requireClient()
            val dumps = mutableMapOf<String, Any?>()
            val errors = mutableMapOf<String, String>()
            try {
                try {
                    dumps["plmn_list"] = c.plmnList(60.0)
                } catch (e: Exception) {
                    errors["plmn_list"] = humanizeError(e)
                }
                try {
                    dumps["cell_info"] = c.cellInfo(60.0)
                } catch (e: Exception) {
                    errors["cell_info"] = humanizeError(e)
                }
            } finally {
                cache.clear()
            }
            dumps to errors
        }

    // ---- ajustes de red ----

    private suspend fun readNetModeLocked(): NetModeSettings? {
        return try {
            NetModeSettings.fromResponse(requireClient().netMode())
        } catch (e: Exception) {
            if (classifyError(e) == ErrorKind.NETWORK ||
                classifyError(e) == ErrorKind.SESSION
            ) throw e
            null
        }
    }

    override suspend fun readNetMode(): NetModeSettings? = mutex.withLock {
        readNetModeLocked()
    }

    /**
     * Ajustes actuales para read-modify-write antes de escribir.
     * Si el snapshot está incompleto o desactualizado, la escritura
     * se cancela.
     */
    private suspend fun netModeForWrite(): NetModeSettings {
        val current = mutex.withLock {
            val c = readNetModeLocked()
            if (c != null && originalNetMode == null) {
                // Los ajustes originales se fijan antes de la primera
                // escritura del programa.
                originalNetMode = c
            }
            c
        }
        return current ?: throw NetModeUnavailableException()
    }

    /** Plan de fijación. Para módems 5G el modo de red no cambia. */
    override suspend fun planBandLock(bands: Iterable<Int>): BandLockPlan {
        val current = netModeForWrite()
        if (!capsKnown) mutex.withLock { readCapabilitiesLocked() }
        return planLock(
            current, bands,
            forceLteOnly = locksLteOnly && "08" !in current.networkMode
        )
    }

    override suspend fun planAllBands(): BandLockPlan =
        planAuto(netModeForWrite(), originalNetMode)

    override suspend fun planRestoreOriginal(): BandLockPlan? =
        originalNetMode?.let { planRestore(it) }

    /** Escribe el plan y relee los ajustes. true = confirmado. */
    override suspend fun applyPlan(plan: BandLockPlan): Boolean = mutex.withLock {
        val c = requireClient()
        if (plan.expected != null && readNetModeLocked() != plan.expected) {
            throw NetModeUnavailableException()
        }
        c.setNetMode(plan.lteband, plan.networkband, plan.networkmode)
        val readBack = try {
            readNetModeLocked()
        } catch (_: Exception) {
            // La escritura pasó y la relectura falló: «no confirmado»,
            // no «el router rechazó el comando».
            null
        }
        verify(plan, readBack, supportedBands)
    }

    // ---- antena, reinicio, reconexión ----

    /**
     * Modo actual de antena: el primer getter que devolvió un código 0..3.
     * Hardware validation required: qué getter responde en B636/B535.
     */
    override suspend fun readAntenna(): Int? = mutex.withLock {
        val c = requireClient()
        val getters: List<suspend () -> Map<String, Any?>> = listOf(
            { c.antennaSettings() },
            { c.antennaType() },
            { c.antennaStatus() },
            { c.antennaSetType() }
        )
        for (getter in getters) {
            val res = try {
                getter()
            } catch (e: Exception) {
                if (classifyError(e) == ErrorKind.NETWORK ||
                    classifyError(e) == ErrorKind.SESSION
                ) throw e
                continue
            }
            val code = parseAntennaResponse(res)
            if (code != null) return code
        }
        null
    }

    override suspend fun setAntenna(code: Int) {
        mutex.withLock { requireClient().setAntennaSettings(code) }
    }

    override suspend fun applyAntenna(code: Int): Int? {
        setAntenna(code)
        return try {
            readAntenna()
        } catch (_: Exception) {
            // Relectura no disponible tras la escritura.
            null
        }
    }

    override suspend fun readConfig(): RouterConfig {
        val net = readNetMode()
        return RouterConfig(net, lockedBands(net, supportedBands), readAntenna())
    }

    override suspend fun reboot() {
        mutex.withLock { requireClient().setControl(1) }
    }

    /** Valores de fábrica: `device/control` con Control 2 (RESET). */
    override suspend fun restoreDefaults() {
        mutex.withLock { requireClient().setControl(2) }
    }

    // ---- plan de datos y SMS (solo lecturas/escrituras directas al módem) ----

    override suspend fun startDate(): DataPlan = mutex.withLock {
        parseDataPlan(requireClient().startDate())
    }

    override suspend fun setStartDate(plan: DataPlan) {
        val limit = plan.limitBytes?.let { formatDataLimit(it) } ?: "0"
        mutex.withLock {
            requireClient().setStartDate(plan.startDay, limit, plan.threshold)
        }
    }

    override suspend fun smsCount(): Pair<Int, Int> = mutex.withLock {
        parseSmsCount(requireClient().smsCount())
    }

    override suspend fun smsList(page: Int, readCount: Int): List<SmsMessage> =
        mutex.withLock {
            parseSmsList(requireClient().smsList(page, readCount))
        }

    override suspend fun smsListSent(page: Int, readCount: Int): List<SmsMessage> =
        mutex.withLock {
            parseSmsList(requireClient().smsListSent(page, readCount))
        }

    override suspend fun setSmsRead(index: Int) {
        mutex.withLock { requireClient().setSmsRead(index) }
    }

    override suspend fun deleteSms(index: Int) {
        mutex.withLock { requireClient().deleteSms(index) }
    }

    override suspend fun sendSms(phone: String, message: String) {
        mutex.withLock {
            requireClient().sendSms(phone, message)
            // Confirmación real: el «OK» del POST solo dice que la
            // petición se aceptó. `sms/send-status` dice si el módem
            // entregó el mensaje (FailPhone). Si el endpoint no existe
            // en este firmware, el «OK» sigue valiendo como confirmación.
            runCatching { parseSendStatus(requireClient().sendStatus()) }
                .onSuccess { failed ->
                    val norm: (String) -> String =
                        { it.trim().replace(" ", "").removePrefix("+") }
                    if (failed.any { norm(it) == norm(phone) }) {
                        throw Exception("El módem no pudo enviar el SMS a $phone.")
                    }
                }
        }
    }

    /**
     * Equipos conectados a la Wi-Fi, con el bloqueo marcado según
     * la lista negra del filtro MAC. Si la lista no se puede leer,
     * los equipos se devuelven sin marcar (el bloqueo se lee de
     * nuevo al pulsar Bloquear/Desbloquear).
     */
    override suspend fun connectedDevices(): List<ConnectedDevice> = mutex.withLock {
        val c = requireClient()
        val devices = parseHostList(c.hostList())
        val settings = runCatching { parseMacFilterSettings(c.macFilterSettings()) }
            .getOrDefault(MacFilterSettings())
        markBlocked(devices, settings)
    }

    /**
     * Bloquea o desbloquea un equipo por su MAC, sin cambiar el
     * modo del filtro MAC. Read-modify-write: se lee la lista
     * actual y se añade o se quita solo esa MAC.
     *
     * - Lista blanca (1): bloquear QUITA la MAC de la lista (el
     *   equipo queda fuera, sin poder conectarse) y desbloquear
     *   la AÑADE; el modo sigue siendo lista blanca.
     * - Apagado (0) o lista negra (2): se escribe la lista negra
     *   (modo 2) con la MAC añadida o quitada, como antes.
     *
     * Antes, bloquear con la lista blanca activa escribía siempre
     * el modo 2 con las mismas MAC dentro: la lista blanca se
     * convertía en negra y todos los equipos permitidos perdían
     * el Wi-Fi de golpe. La confirmación es una relectura de la
     * lista tras escribir; el valor devuelto dice si el estado
     * pedido quedó aplicado.
     */
    override suspend fun setDeviceBlocked(device: ConnectedDevice, blocked: Boolean): Boolean =
        mutex.withLock {
            val c = requireClient()
            val mac = normalizeMac(device.mac)
            val settings = parseMacFilterSettings(c.macFilterSettings())
            val entries = settings.entries
                .filter { normalizeMac(it.first) != mac }
                .toMutableList()
            val whitelist = settings.status == "1"
            if (whitelist) {
                // Lista blanca: bloquear es sacar de la lista.
                if (!blocked) entries.add(mac to device.name)
                c.setMacFilterSettings(buildMacFilterSettings("1", entries))
            } else {
                if (blocked) entries.add(mac to device.name)
                c.setMacFilterSettings(buildMacFilterSettings("2", entries))
            }
            val after = parseMacFilterSettings(c.macFilterSettings())
            val isListed = after.entries.any { normalizeMac(it.first) == mac }
            // En lista blanca, bloqueado = fuera de la lista; en
            // lista negra o apagado, bloqueado = dentro de la lista.
            if (whitelist) {
                if (blocked) !isListed else isListed
            } else {
                if (blocked) isListed else !isListed
            }
        }

    // ---- filtro MAC (modo + lista) ----

    override suspend fun macFilterSettings(): MacFilterSettings = mutex.withLock {
        parseMacFilterSettings(requireClient().macFilterSettings())
    }

    /**
     * Escribe el modo y la lista completa del filtro MAC. El modo
     * que se envía es el que trae `settings`: la pantalla lo
     * inicializa con el leído del módem y solo cambia si el usuario
     * lo cambia en el selector; no se toca el modo por otro lado.
     */
    override suspend fun setMacFilterSettings(settings: MacFilterSettings): MacFilterSettings? =
        mutex.withLock {
            val c = requireClient()
            c.setMacFilterSettings(buildMacFilterSettings(settings.status, settings.entries))
            runCatching { parseMacFilterSettings(c.macFilterSettings()) }.getOrNull()
        }

    // ---- Wi-Fi (SSID, clave, handover) ----

    /** Las cuatro lecturas juntas (bajo el Mutex del llamador). */
    private suspend fun wifiSettingsLocked(): WifiSettings {
        val c = requireClient()
        val basic = c.basicSettings()
        val security = c.securitySettings()
        val multi = c.multiBasicSettings()
        // Handover es opcional: si el firmware no lo trae (100002),
        // la pantalla esconde esa sección en vez de fallar.
        val handover = runCatching { toInt(c.handoverSetting()["Handover"]) }.getOrNull()
        return parseWifiSettings(basic, security, multi, handover)
    }

    /**
     * Relectura tras una escritura, con reintentos: al aplicar, la
     * Wi-Fi se reinicia (WifiRestart = 1) y el teléfono tarda unos
     * segundos en volver a conectarse. Si tras 5 intentos no llegó,
     * se devuelve null («enviado sin confirmar»), no un error.
     */
    private suspend fun rereadWifiLocked(): WifiSettings? {
        repeat(5) {
            delay(2000)
            runCatching { wifiSettingsLocked() }.onSuccess { return it }
        }
        return null
    }

    override suspend fun wifiSettings(): WifiSettings = mutex.withLock {
        wifiSettingsLocked()
    }

    /**
     * Enciende/apaga la Wi-Fi (read-modify-write de multi-basic,
     * como `wifi_network_switch` de la librería: se lee la lista,
     * se cambia WifiEnable de la SSID principal y se escribe la
     * lista completa). Apagar desconecta el teléfono del router:
     * la relectura fallará casi seguro y se devuelve null; la
     * pantalla avisa de que sin Wi-Fi no se puede volver a entrar
     * desde el teléfono.
     */
    override suspend fun setWifiEnabled(enabled: Boolean): WifiSettings? = mutex.withLock {
        val c = requireClient()
        val current = wifiSettingsLocked()
        val entries = current.entries.map {
            if (!it.isGuest) it.copy(enabled = enabled) else it
        }
        c.setMultiBasicSettings(buildMultiBasicSettings(entries))
        rereadWifiLocked()
    }

    /** Igual que [setWifiEnabled], sobre la red de invitados. */
    override suspend fun setWifiGuestEnabled(enabled: Boolean): WifiSettings? = mutex.withLock {
        val c = requireClient()
        val current = wifiSettingsLocked()
        if (current.entries.none { it.isGuest }) {
            throw IllegalStateException("El router no tiene red de invitados.")
        }
        val entries = current.entries.map {
            if (it.isGuest) it.copy(enabled = enabled) else it
        }
        c.setMultiBasicSettings(buildMultiBasicSettings(entries))
        rereadWifiLocked()
    }

    /** Cambia el nombre de la red y si se oculta (WifiRestart = 1). */
    override suspend fun setWifiBasic(ssid: String, hide: Boolean): WifiSettings? =
        mutex.withLock {
            val c = requireClient()
            c.setBasicSettings(ssid, hide, restart = true)
            rereadWifiLocked()
        }

    /**
     * Cambia el modo, el cifrado y la clave WPA (WifiRestart = 1).
     * Read-modify-write de security-settings: la clave WEP y el modo
     * básico se reenvían tal como se leyeron. Con OPEN la clave se
     * envía vacía (el router la ignora).
     */
    override suspend fun setWifiSecurity(
        authMode: String,
        wpaEncryption: String,
        psk: String
    ): WifiSettings? = mutex.withLock {
        val c = requireClient()
        val security = c.securitySettings()
        val wepKey = security["WifiWepKey1"]?.toString().orEmpty()
        val wepEncryption = security["WifiBasicencryptionmodes"]?.toString() ?: "WEP128"
        c.setSecuritySettings(authMode, wpaEncryption, wepEncryption, wepKey, psk, restart = true)
        rereadWifiLocked()
    }

    /** Handover: 0 = preferir 3G, 2 = preferir Wi-Fi (sin reinicio). */
    override suspend fun setWifiHandover(value: Int): WifiSettings? = mutex.withLock {
        val c = requireClient()
        c.setHandoverSetting(value)
        rereadWifiLocked()
    }

    override suspend fun autoupdateConfig(): Boolean? = mutex.withLock {
        parseAutoupdateConfig(requireClient().autoupdateConfig())
    }

    /**
     * Relectura de la descarga automática tras escribirla (hasta 3
     * intentos, 1 s entre ellos, con 1 s de espera ANTES del
     * primer intento): el POST no desconecta nada, así que si no
     * llega es que algo falló en la sesión; se devuelve null
     * («enviado sin confirmar»), no un error. B-F04: solo se
     * devuelve el valor si COINCIDE con lo pedido; la relectura
     * inmediata devolvía el valor ANTERIOR y se declaraba éxito.
     */
    override suspend fun setAutoupdateConfig(enabled: Boolean): Boolean? =
        mutex.withLock {
            requireClient().setAutoupdateConfig(enabled)
            delay(1000)
            repeat(3) {
                val read = runCatching {
                    parseAutoupdateConfig(requireClient().autoupdateConfig())
                }.getOrNull()
                if (read == enabled) return read
                delay(1000)
            }
            null
        }

    override suspend fun applyGuideSettings(
        ssid: String,
        psk: String,
        hide: Boolean,
        currentPassword: String?,
        newPassword: String?
    ): GuideApplyResult {
        val passwordChanged = newPassword != null
        mutex.withLock {
            val c = requireClient()
            val entry = parseGuideSsid(c.guideSettings())
            c.setGuideSettings(
                buildGuideSettings(
                    entry, ssid, psk, hide,
                    currentPassword ?: password,
                    newPassword ?: password
                )
            )
            if (passwordChanged) password = newPassword
        }
        // Como changeRouterPassword: la reentrada va fuera del
        // Mutex (open() lo toma). Si el SSID cambió, el teléfono
        // ya no está conectado y la reentrada falla: el llamador
        // desconecta a Conexión con la nueva prellenada.
        // O-06: sin cambio de contraseña NO se reentra, así que
        // `reconnected` es false (antes se afirmaba true sin
        // comprobar nada); el único consumidor solo lo usa si
        // cambió la contraseña (QuickSetupScreen).
        val reconnected = if (passwordChanged) {
            runCatching { open() }.isSuccess
        } else {
            false
        }
        val wifi = mutex.withLock { rereadWifiLocked() }
        return GuideApplyResult(wifi, reconnected, passwordChanged)
    }

    // ---- perfiles APN (Dial-Up) ----

    override suspend fun apnProfiles(): List<ApnProfile> = mutex.withLock {
        parseApnProfiles(requireClient().apnProfiles())
    }

    /**
     * Relectura tras una escritura de perfiles (hasta 5 intentos,
     * 2 s entre ellos, con 1 s de espera ANTES del primer
     * intento): el cambio de perfil puede tardar un momento en
     * aplicarse en el módem. B-F04: solo se devuelve la lista si
     * `expected` la confirma (el perfil pedido está —o ya no
     * está—); la relectura inmediata devolvía la lista ANTERIOR
     * y se declaraba éxito. Si no llega o no coincide, null
     * («enviado sin confirmar»), no un error.
     *
     * Distinto de «perfil ausente»: si NINGÚN intento pudo leer
     * la lista (todos los GET fallaron), se lanza
     * [ApnRereadFailedException] con el último fallo, en vez de
     * tragárselo como «aún no»: la UI puede decir «no se pudo
     * confirmar la lectura» en vez del ámbar «sin confirmar».
     * Un GET que falla y otro posterior que lee bien no es
     * fallo: solo cuenta si no hubo ninguna lectura buena. La
     * cancelación de la corrutina nunca se traga (antes el
     * `runCatching` también la tragaba).
     */
    private suspend fun rereadApnProfilesLocked(
        expected: (List<ApnProfile>) -> Boolean
    ): List<ApnProfile>? {
        delay(1000)
        var lastFailure: Exception? = null
        var readOk = false
        repeat(5) { attempt ->
            try {
                val read = parseApnProfiles(requireClient().apnProfiles())
                readOk = true
                lastFailure = null
                if (expected(read)) return read
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastFailure = e
            }
            if (attempt < 4) delay(2000)
        }
        if (!readOk) throw ApnRereadFailedException(lastFailure)
        return null
    }

    override suspend fun setDefaultApnProfile(index: Int): List<ApnProfile>? =
        mutex.withLock {
            requireClient().setDefaultApnProfile(index)
            rereadApnProfilesLocked { profiles ->
                profiles.any { it.index == index && it.isDefault }
            }
        }

    override suspend fun deleteApnProfile(index: Int): List<ApnProfile>? =
        mutex.withLock {
            requireClient().deleteApnProfile(index)
            rereadApnProfilesLocked { profiles ->
                profiles.none { it.index == index }
            }
        }

    override suspend fun createApnProfile(profile: ApnProfile): List<ApnProfile>? =
        mutex.withLock {
            requireClient().createApnProfile(profile)
            // El índice lo asigna el módem: se busca por nombre +
            // APN (el perfil nuevo puede quedar predeterminado
            // aunque no se pida; eso no invalida la confirmación).
            rereadApnProfilesLocked { profiles ->
                profiles.any { it.name == profile.name && it.apn == profile.apn }
            }
        }

    override suspend fun updateApnProfile(profile: ApnProfile): List<ApnProfile>? =
        mutex.withLock {
            requireClient().updateApnProfile(profile)
            rereadApnProfilesLocked { profiles ->
                profiles.any {
                    it.index == profile.index && it.name == profile.name &&
                        it.apn == profile.apn
                }
            }
        }

    /**
     * Cambia la contraseña de administración del router. El router
     * cierra la sesión al cambiarla (Huawei): se guarda la nueva y
     * se vuelve a entrar con ella para seguir conectado sin echar
     * al usuario a Conexión. Devuelve false si la reentrada falla
     * (la contraseña ya cambió: el llamador desconecta y Conexión
     * trae la nueva prellenada).
     */
    override suspend fun changeRouterPassword(current: String, new: String): Boolean {
        mutex.withLock {
            requireClient().changeRouterPassword(current, new)
            password = new
        }
        return runCatching { open() }.isSuccess
    }

    // ---- PIN de la SIM ----

    override suspend fun pinStatus(): PinStatus = mutex.withLock {
        parsePinStatus(requireClient().pinStatus())
    }

    /**
     * Autovalidación: solo lectura; si el firmware no trae el
     * endpoint o la respuesta no trae un campo reconocible, null
     * (la pantalla esconde el estado en vez de inventarlo).
     */
    override suspend fun pinSavePinEnabled(): Boolean? = mutex.withLock {
        runCatching { parseSavePinEnabled(requireClient().pinSavePin()) }.getOrNull()
    }

    /**
     * Una sola llamada al POST (un intento = un intento gastado en
     * la SIM; `PinApi.operate` además no reintenta ante 125002,
     * E-L02) y relectura del estado con 500 ms de espera ANTES
     * del primer intento y hasta 3 lecturas (500 ms entre ellas):
     * la relectura es un GET, así que reintentarla no gasta
     * intentos. B-F04: solo se devuelve el estado si COINCIDE
     * con lo que la operación debía dejar (verificar → ya no
     * pide PIN; activar/desactivar → verificación activada o
     * no; PUK → ya no pide PUK); la relectura inmediata
     * devolvía el estado ANTERIOR y la pantalla declaraba éxito
     * con el estado viejo. Cambiar el PIN no deja huella
     * observable en `pin/status`: ahí basta con que la lectura
     * llegue. Si no llega o no coincide, null («enviado sin
     * confirmar»).
     */
    override suspend fun pinOperate(
        type: PinOperateType,
        currentPin: String?,
        newPin: String?,
        pukCode: String?
    ): PinStatus? = mutex.withLock {
        val c = requireClient()
        c.pinOperate(type, currentPin, newPin, pukCode)
        delay(500)
        repeat(3) {
            val read = runCatching { parsePinStatus(c.pinStatus()) }.getOrNull()
            if (read != null && pinMatchesExpected(read, type)) return read
            delay(500)
        }
        null
    }

    /**
     * Estado esperado tras una operación PIN (B-F04). Los campos
     * en null no confirman nada: si `pin/status` no trae el
     * campo, la operación queda «sin confirmar» en vez de
     * declararse éxito con un estado desconocido.
     */
    private fun pinMatchesExpected(read: PinStatus, type: PinOperateType): Boolean =
        when (type) {
            PinOperateType.Verify -> read.pinState != null && !read.pinRequired
            PinOperateType.Enable ->
                read.simLockEnable != null && read.pinVerificationEnabled
            PinOperateType.Disable ->
                read.simLockEnable != null && !read.pinVerificationEnabled
            // Cambiar el PIN no cambia ningún campo de pin/status.
            PinOperateType.Change -> true
            PinOperateType.Puk -> read.pukState != null && !read.pukRequired
        }

    // ---- conexión móvil (Dial-Up) ----

    override suspend fun dialUpConnection(): DialUpConnectionSettings = mutex.withLock {
        parseDialUpConnection(requireClient().dialUpConnection())
    }

    /**
     * Relectura tras una escritura de `dialup/connection` (hasta
     * 3 intentos, 1 s entre ellos, con 1 s de espera ANTES del
     * primer intento, como los perfiles APN): el cambio puede
     * tardar un momento en aplicarse en el módem. B-F04: solo
     * se devuelve si TODOS los campos pedidos coinciden con lo
     * leído (los campos en null en lo pedido no se comparan:
     * son «sin datos», no un valor a confirmar). Si no llega o
     * difiere, null («enviado sin confirmar»), no un error.
     */
    private suspend fun rereadDialUpConnectionLocked(
        wanted: DialUpConnectionSettings
    ): DialUpConnectionSettings? {
        delay(1000)
        repeat(3) {
            val read = runCatching {
                parseDialUpConnection(requireClient().dialUpConnection())
            }.getOrNull()
            if (read != null && dialUpMatches(read, wanted)) return read
            delay(1000)
        }
        return null
    }

    /** Lo leído coincide con lo pedido en cada campo no null. */
    private fun dialUpMatches(
        read: DialUpConnectionSettings,
        wanted: DialUpConnectionSettings
    ): Boolean {
        if (wanted.roamAutoConnectEnable != null &&
            read.roamAutoConnectEnable != wanted.roamAutoConnectEnable
        ) return false
        if (wanted.maxIdleTime != null && read.maxIdleTime != wanted.maxIdleTime) return false
        if (wanted.connectMode != null && read.connectMode != wanted.connectMode) return false
        if (wanted.mtu != null && read.mtu != wanted.mtu) return false
        if (wanted.autoDialSwitch != null && read.autoDialSwitch != wanted.autoDialSwitch) return false
        if (wanted.pdpAlwaysOn != null && read.pdpAlwaysOn != wanted.pdpAlwaysOn) return false
        return true
    }

    override suspend fun setDialUpConnection(
        settings: DialUpConnectionSettings
    ): DialUpConnectionSettings? = mutex.withLock {
        requireClient().setDialUpConnection(settings)
        rereadDialUpConnectionLocked(settings)
    }

    // ---- ajustes DHCP ----

    override suspend fun dhcpSettings(): DhcpSettings = mutex.withLock {
        parseDhcpSettings(requireClient().dhcpSettings())
    }

    /**
     * Relectura tras una escritura de `dhcp/settings` (hasta 5
     * intentos, 2 s entre ellos, patrón Wi-Fi): cambiar la IP o
     * el rango puede desconectar al teléfono unos segundos. Si
     * cambió la IP del router, la relectura contra la IP vieja
     * fallará casi seguro: null es esperado, no un error.
     */
    private suspend fun rereadDhcpSettingsLocked(): DhcpSettings? {
        repeat(5) {
            delay(2000)
            runCatching { parseDhcpSettings(requireClient().dhcpSettings()) }
                .onSuccess { return it }
        }
        return null
    }

    override suspend fun setDhcpSettings(
        settings: DhcpSettings
    ): DhcpSettings? = mutex.withLock {
        requireClient().setDhcpSettings(settings)
        rereadDhcpSettingsLocked()
    }

    // ---- seguridad (cortafuegos, DMZ, UPnP, SIP ALG, filtro URL) ----

    /**
     * Carga parcial (corrección tras la verificación del
     * cortafuegos): cada GET se lee por separado y el que falla
     * (100002 u otro) queda en null — su sección muestra «Sin
     * datos» — sin tumbar las demás. Antes, un 100002 en
     * `firewall-switch` hacía fallar toda la pantalla aunque la
     * DMZ, UPnP y SIP existieran. Solo si NO se leyó nada se
     * lanza el primer error, para que la pantalla muestre el
     * error de carga como antes (sin conexión, sesión caída).
     */
    override suspend fun securitySettings(): SecuritySettings = mutex.withLock {
        val c = requireClient()
        var firstError: Throwable? = null
        suspend fun <T> read(block: suspend () -> T): T? = try {
            block()
        } catch (e: Throwable) {
            if (firstError == null) firstError = e
            null
        }
        val firewall = read { parseFirewallSwitch(c.firewallSwitch()) }
        val dmz = read { parseDmz(c.dmzSettings()) }
        val upnp = read { parseUpnp(c.upnpSettings()) }
        val sip = read { parseSip(c.sipSettings()) }
        val urlFilter = read { parseUrlFilter(c.urlFilter()) }
        val lanIpFilterCount = read { countRules(c.lanIpFilter()) }
        val virtualServersCount = read { countRules(c.virtualServers()) }
        val specialApplicationsCount =
            read { countRules(c.specialApplications()) }
        val natType = read { parseNatType(c.natSettings()) }
        val settings = SecuritySettings(
            firewall = firewall,
            dmz = dmz,
            upnp = upnp,
            sip = sip,
            urlFilter = urlFilter,
            lanIpFilterCount = lanIpFilterCount,
            virtualServersCount = virtualServersCount,
            specialApplicationsCount = specialApplicationsCount,
            natType = natType
        )
        if (firewall == null && dmz == null && upnp == null && sip == null &&
            urlFilter == null && lanIpFilterCount == null &&
            virtualServersCount == null && specialApplicationsCount == null &&
            natType == null
        ) {
            firstError?.let { throw it }
        }
        settings
    }

    /**
     * Relectura tras una escritura de `security/firewall-switch`
     * (hasta 5 intentos, 2 s entre ellos, patrón Wi-Fi/DHCP):
     * el cambio puede cortar el acceso unos segundos. Si no
     * llega, null («enviado sin confirmar»), no un error.
     */
    private suspend fun rereadFirewallSwitchLocked(): FirewallSwitchSettings? {
        repeat(5) {
            delay(2000)
            runCatching { parseFirewallSwitch(requireClient().firewallSwitch()) }
                .onSuccess { return it }
        }
        return null
    }

    override suspend fun setFirewallSwitch(
        settings: FirewallSwitchSettings
    ): FirewallSwitchSettings? = mutex.withLock {
        requireClient().setFirewallSwitch(settings)
        rereadFirewallSwitchLocked()
    }

    /**
     * Relectura tras una escritura de `security/dmz` (hasta 5
     * intentos, 2 s entre ellos, patrón Wi-Fi/DHCP). La IP LAN
     * no cambia, así que null aquí sí es «sin confirmar», no
     * «esperado» como en DHCP.
     */
    private suspend fun rereadDmzLocked(): DmzSettings? {
        repeat(5) {
            delay(2000)
            runCatching { parseDmz(requireClient().dmzSettings()) }
                .onSuccess { return it }
        }
        return null
    }

    override suspend fun setDmzSettings(
        settings: DmzSettings
    ): DmzSettings? = mutex.withLock {
        requireClient().setDmzSettings(settings)
        rereadDmzLocked()
    }

    /**
     * Relectura tras una escritura de `security/upnp` (hasta 3
     * intentos, 1 s entre ellos, con 1 s de espera ANTES del
     * primer intento, patrón Dial-Up): el cambio no corta el
     * acceso. B-F04: solo se devuelve si el estado leído
     * coincide con lo pedido. Si no llega o difiere, null
     * («enviado sin confirmar»), no un error.
     */
    private suspend fun rereadUpnpLocked(wanted: UpnpSettings): UpnpSettings? {
        delay(1000)
        repeat(3) {
            val read = runCatching { parseUpnp(requireClient().upnpSettings()) }.getOrNull()
            if (read != null && (wanted.status == null || read.status == wanted.status)) {
                return read
            }
            delay(1000)
        }
        return null
    }

    override suspend fun setUpnpSettings(
        settings: UpnpSettings
    ): UpnpSettings? = mutex.withLock {
        requireClient().setUpnpSettings(settings)
        rereadUpnpLocked(settings)
    }

    /**
     * Relectura tras una escritura de `security/sip` (hasta 3
     * intentos, 1 s entre ellos, con 1 s de espera ANTES del
     * primer intento, patrón Dial-Up): el cambio no corta el
     * acceso. B-F04: solo se devuelve si el estado y el puerto
     * leídos coinciden con lo pedido. Si no llega o difiere,
     * null («enviado sin confirmar»), no un error.
     */
    private suspend fun rereadSipLocked(wanted: SipSettings): SipSettings? {
        delay(1000)
        repeat(3) {
            val read = runCatching { parseSip(requireClient().sipSettings()) }.getOrNull()
            if (read != null &&
                (wanted.status == null || read.status == wanted.status) &&
                (wanted.port == null || read.port == wanted.port)
            ) {
                return read
            }
            delay(1000)
        }
        return null
    }

    override suspend fun setSipSettings(
        settings: SipSettings
    ): SipSettings? = mutex.withLock {
        requireClient().setSipSettings(settings)
        rereadSipLocked(settings)
    }

    // ---- diagnóstico (ping, traceroute, un toque, sistema, copia) ----

    /**
     * Carga parcial (patrón [securitySettings]): cada GET se lee
     * por separado y el que falla (100002 u otro) queda en null
     * — su fila muestra «Sin datos» — sin tumbar las demás.
     * Solo si NO se leyó nada se lanza el primer error, para
     * que la pantalla muestre el error de carga (sin conexión,
     * sesión caída).
     */
    override suspend fun diagnosisReadOnly(): DiagnosisReadOnly = mutex.withLock {
        val c = requireClient()
        var firstError: Throwable? = null
        suspend fun <T> read(block: suspend () -> T): T? = try {
            block()
        } catch (e: Throwable) {
            if (firstError == null) firstError = e
            null
        }
        val timeReboot = read { parseTimeReboot(c.timeReboot()) }
        val wanServiceName = read { parseWanServiceName(c.wanServiceName()) }
        val onekeyDiag = read { parseOneKeyDiag(c.onekeyDiag()) }
        if (timeReboot == null && wanServiceName == null && onekeyDiag == null) {
            firstError?.let { throw it }
        }
        DiagnosisReadOnly(
            timeReboot = timeReboot,
            wanServiceName = wanServiceName,
            onekeyDiag = onekeyDiag
        )
    }

    override suspend fun onekeyDiag(): OneKeyDiagResult = mutex.withLock {
        parseOneKeyDiag(requireClient().onekeyDiag())
    }

    override suspend fun diagnosePing(): PingResult = mutex.withLock {
        parsePingResult(requireClient().diagnosePing())
    }

    override suspend fun diagnoseTraceroute(): TracerouteResult = mutex.withLock {
        parseTracerouteResult(requireClient().diagnoseTraceroute())
    }

    override suspend fun traceRouteResult(): TracerouteResult = mutex.withLock {
        parseTraceRouteResult(requireClient().traceRouteResult())
    }

    override suspend fun setDiagnosePing(host: String, timeoutMs: Int) {
        mutex.withLock { requireClient().setDiagnosePing(host, timeoutMs) }
    }

    override suspend fun setDiagnoseTraceroute(host: String, maxHopCount: Int, timeoutMs: Int) {
        mutex.withLock { requireClient().setDiagnoseTraceroute(host, maxHopCount, timeoutMs) }
    }

    /**
     * Copia de seguridad de la configuración: POST
     * `device/control` Control 3 (BACKUP_CONFIGURATION, mismo
     * camino que el reinicio y la restauración: [setControl]) y
     * descarga `nvram.bak` fuera de /api/, con la misma sesión.
     * Bajo un solo Mutex: el POST y la descarga van juntos, sin
     * que otro sondeo se meta en medio. Si el POST pasa pero la
     * descarga falla, lanza [BackupDownloadException] (la copia
     * se creó en el router, pero no se descargó). H-DG-10: la
     * descarga se apoya solo en un comentario de la librería.
     */
    override suspend fun createConfigBackup(): ByteArray = mutex.withLock {
        val c = requireClient()
        c.setControl(3)
        try {
            c.downloadRaw("nvram.bak")
        } catch (e: Exception) {
            throw BackupDownloadException(e)
        }
    }

    /**
     * Conectar ahora (POST `dialup/dial`, Action 1): el «OK» del
     * POST solo dice que la petición se aceptó; no hay estado
     * que releer para confirmar la conexión (el sondeo de 2 s
     * actualizará el estado en Inicio). La pantalla lo dice así.
     */
    override suspend fun dialUpDial() {
        mutex.withLock { requireClient().dialUpDial() }
    }

    override suspend fun registerState(): RegisterState = mutex.withLock {
        parseRegisterState(requireClient().register())
    }

    override suspend fun currentPlmn(): CurrentPlmn = mutex.withLock {
        parseCurrentPlmn(requireClient().currentPlmn())
    }

    /**
     * Cambia el operador y lo confirma releyendo
     * `net/current-plmn` (hasta 5 intentos, 2 s entre ellos:
     * el registro en la red nueva tarda segundos). En manual,
     * éxito solo si el operador actual es el elegido; en
     * automático, basta con que la relectura llegue (el módem
     * elige). Si no llega, null («enviado sin confirmar»).
     */
    override suspend fun setRegister(mode: String, plmn: String, rat: String): CurrentPlmn? =
        mutex.withLock {
            val c = requireClient()
            c.setRegister(mode, plmn, rat)
            repeat(5) {
                val current = runCatching { parseCurrentPlmn(c.currentPlmn()) }.getOrNull()
                if (current != null) {
                    if (mode != "1") return current
                    if (current.numeric == plmn) return current
                }
                delay(2000)
            }
            null
        }

    /**
     * Reconexión a la red (POST `net/reconnect`,
     * ReconnectAction 1): el «OK» del POST solo dice que la
     * petición se aceptó; la conexión se corta unos segundos y
     * el sondeo de 2 s actualizará el estado en Inicio.
     */
    override suspend fun reconnect() {
        mutex.withLock { requireClient().reconnect() }
    }

    /**
     * Reconectar los datos móviles sin reiniciar el router.
     *
     * Apaga y vuelve a encender los datos: el módem suelta la conexión.
     * El cambio de celda y la mejora de señal no están garantizados.
     * El encendido se reintenta hasta tres veces; el flag persistido
     * garantiza que close() encienda los datos aunque la app se cierre
     * en la pausa. Si los tres reintentos fallan, `success = false`
     * y `dataMayStillBeOff = true` (B-F05): los datos pueden seguir
     * apagados y hay que comprobarlo en Inicio o reintentar.
     * Hardware validation required.
     */
    override suspend fun reattachDetailed(pauseSeconds: Double): ReattachResult {
        mutex.withLock {
            val c = requireClient()
            // Flag ANTES de la petición: si el router apagó los datos y
            // la respuesta se perdió, close()/open() los encienden igual.
            val data = c.mobileDataswitch()
            val switch = (data["dataswitch"] as? String)?.trim().orEmpty()
            if (switch == "0") throw MobileDataDisabledException()
            if (switch != "1") {
                throw IllegalArgumentException(
                    "Estado de los datos móviles desconocido. Reconexión cancelada."
                )
            }
            setDataOffPending(true)
            c.setMobileDataswitch(0)
        }
        delay((pauseSeconds * 1000).toLong())
        repeat(3) {
            try {
                mutex.withLock {
                    requireClient().setMobileDataswitch(1)
                    setDataOffPending(false)
                }
                return ReattachResult(success = true, dataMayStillBeOff = false)
            } catch (_: Exception) {
                delay(1000)
            }
        }
        return ReattachResult(success = false, dataMayStillBeOff = true)
    }

    /**
     * Interruptor real de datos móviles del router (botón Cobertura
     * del hero): POST `dialup/mobile-dataswitch` {dataswitch: 0|1}
     * con el token CSRF de la sesión (lo gestiona `HuaweiSession`:
     * `__RequestVerificationToken` + `SesTokInfo`, como la librería
     * huawei-lte-api 2.0.1) y CONFIRMACIÓN por relectura: un «OK»
     * del POST no significa que los datos cambiaran; se lee
     * `dialup/mobile-dataswitch` hasta 3 veces (500 ms entre
     * lecturas, el módem tarda en aplicar el cambio) y solo se
     * devuelve true si el estado leído coincide con lo pedido. Si
     * la relectura falla (sesión, red), se devuelve false y el
     * sondeo (cada 2 s) corregirá el botón solo. No toca el flag
     * `dataOffPending` del reattach.
     */
    override suspend fun setMobileData(enabled: Boolean): Boolean = mutex.withLock {
        val c = requireClient()
        c.setMobileDataswitch(if (enabled) 1 else 0)
        val wanted = if (enabled) "1" else "0"
        repeat(3) {
            delay(500)
            val switch = runCatching {
                (c.mobileDataswitch()["dataswitch"] as? String)?.trim()
            }.getOrNull()
            if (switch == wanted) return true
        }
        false
    }

    // ---- diagnóstico ----

    /** Respuestas GET crudas para el informe de error (solo lectura). */
    override suspend fun collectDiagnostics(): Pair<Map<String, Any?>, Map<String, String>> =
        mutex.withLock {
            val c = requireClient()
            val dumps = mutableMapOf<String, Any?>()
            val errors = mutableMapOf<String, String>()
            val calls: Map<String, suspend () -> Any?> = mapOf(
                "device_information" to { c.deviceInformation() },
                "device_signal" to { c.deviceSignal() },
                "device_antenna_settings" to { c.antennaSettings() },
                "net_current_plmn" to { c.currentPlmn() },
                "net_net_mode" to { c.netMode() },
                "net_net_mode_list" to { c.netModeList() },
                "net_cell_info" to { c.cellInfo() },
                "monitoring_status" to { c.monitoringStatus() },
                "monitoring_traffic_statistics" to { c.trafficStatistics() },
                "dialup_mobile_dataswitch" to { c.mobileDataswitch() },
                "device_nbrcellinfo" to { c.getEndpoint("device/nbrcellinfo") },
                "device_seccellinfo" to { c.getEndpoint("device/seccellinfo") }
            )
            for ((name, fn) in calls) {
                try {
                    dumps[name] = fn()
                } catch (e: Exception) {
                    errors[name] = "${e.javaClass.simpleName}: ${e.message}"
                }
            }
            dumps to errors
        }
}
