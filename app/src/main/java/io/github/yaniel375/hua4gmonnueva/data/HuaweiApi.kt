package io.github.yaniel375.hua4gmonnueva.data

/**
 * Grupos tipados del API Huawei (huawei-lte-api 2.0.1: api/Device.py,
 * api/Net.py, api/Monitoring.py, api/DialUp.py, api/Sms.py). Solo los
 * endpoints que usa la app; cada método indica su endpoint exacto.
 */

class DeviceApi(private val session: HuaweiSession) {
    /** GET device/information */
    suspend fun information(): Map<String, Any?> = session.get("device/information")

    /** GET device/signal */
    suspend fun signal(): Map<String, Any?> = session.get("device/signal")

    /** GET device/antenna_settings */
    suspend fun getAntennaSettings(): Map<String, Any?> = session.get("device/antenna_settings")

    /** GET device/antenna_type */
    suspend fun antennaType(): Map<String, Any?> = session.get("device/antenna_type")

    /** GET device/antenna_status */
    suspend fun antennaStatus(): Map<String, Any?> = session.get("device/antenna_status")

    /** GET device/antenna_set_type */
    suspend fun antennaSetType(): Map<String, Any?> = session.get("device/antenna_set_type")

    /** POST device/antenna_settings {antenna_type: código 0..3} */
    suspend fun setAntennaSettings(code: Int): String =
        session.post("device/antenna_settings", mapOf("antenna_type" to code))

    /** POST device/control {Control: 1 = reiniciar, 2 = restaurar valores de fábrica} */
    suspend fun setControl(control: Int): String =
        session.post("device/control", mapOf("Control" to control))
}

class NetApi(private val session: HuaweiSession) {
    /** GET net/current-plmn */
    suspend fun currentPlmn(): Map<String, Any?> = session.get("net/current-plmn")

    /** GET net/net-mode */
    suspend fun netMode(): Map<String, Any?> = session.get("net/net-mode")

    /** GET net/net-mode-list */
    suspend fun netModeList(): Map<String, Any?> = session.get("net/net-mode-list")

    /** POST net/net-mode {NetworkMode, NetworkBand, LTEBand} (en ese orden). */
    suspend fun setNetMode(lteband: String, networkband: String, networkmode: String): String =
        session.post(
            "net/net-mode",
            linkedMapOf<String, Any?>(
                "NetworkMode" to networkmode,
                "NetworkBand" to networkband,
                "LTEBand" to lteband
            )
        )

    /** GET net/cell-info */
    suspend fun cellInfo(): Map<String, Any?> = session.get("net/cell-info")

    /** GET net/plmn-list (en huawei-lte-api 2.x es GET, no POST). */
    suspend fun plmnList(): Map<String, Any?> = session.get("net/plmn-list")

    /**
     * GET net/register (estado de registro del operador). Los
     * campos de respuesta no están fijados en ninguna fuente: se
     * parsea de forma tolerante ([parseRegisterState]).
     */
    suspend fun register(): Map<String, Any?> = session.get("net/register")

    /**
     * POST net/register {Mode, Plmn, Rat} (TEXTO PLANO, sin
     * cifrar; api/Net.py `register`). Mode: "1" manual, "0"
     * automático; Plmn: código Numeric del operador ("" en
     * automático); Rat: "0" 2G, "2" 3G, "7" 4G ("" en automático).
     */
    suspend fun setRegister(mode: String, plmn: String, rat: String): String =
        session.post(
            "net/register",
            linkedMapOf<String, Any?>(
                "Mode" to mode,
                "Plmn" to plmn,
                "Rat" to rat
            )
        )

    /**
     * POST net/reconnect {ReconnectAction: 1} (TEXTO PLANO, sin
     * cifrar; api/Net.py `reconnect`): pide al módem que vuelva
     * a registrarse en la red. La conexión se corta unos segundos.
     */
    suspend fun reconnect(): String =
        session.post("net/reconnect", mapOf("ReconnectAction" to 1))
}

class MonitoringApi(private val session: HuaweiSession) {
    /** GET monitoring/status */
    suspend fun status(): Map<String, Any?> = session.get("monitoring/status")

    /** GET monitoring/traffic-statistics */
    suspend fun trafficStatistics(): Map<String, Any?> = session.get("monitoring/traffic-statistics")

    /** GET monitoring/month_statistics */
    suspend fun monthStatistics(): Map<String, Any?> = session.get("monitoring/month_statistics")

    /** GET monitoring/start_date (día de inicio, límite y umbral del mes). */
    suspend fun startDate(): Map<String, Any?> = session.get("monitoring/start_date")

    /**
     * GET monitoring/onekey_diag (estado del chequeo de un toque).
     * No está verificado si el GET solo lee o dispara el chequeo
     * (H-DG-9): la pantalla lo trata como lectura.
     */
    suspend fun onekeyDiag(): Map<String, Any?> = session.get("monitoring/onekey_diag")

    /** POST monitoring/start_date {StartDay, DataLimit («1GB»), MonthThreshold, SetMonthData: 1} */
    suspend fun setStartDate(startDay: Int, dataLimit: String, monthThreshold: Int): String =
        session.post(
            "monitoring/start_date",
            linkedMapOf<String, Any?>(
                "StartDay" to startDay,
                "DataLimit" to dataLimit,
                "MonthThreshold" to monthThreshold,
                "SetMonthData" to 1
            )
        )
}

class SmsApi(private val session: HuaweiSession) {
    /** GET sms/sms-count (bandeja y sin leer). */
    suspend fun smsCount(): Map<String, Any?> = session.get("sms/sms-count")

    /**
     * POST sms/sms-list (bandeja local, más recientes primero).
     * Es un POST que devuelve datos, por eso usa postGet.
     */
    suspend fun smsList(page: Int = 1, readCount: Int = 20): Map<String, Any?> =
        session.postGet(
            "sms/sms-list",
            linkedMapOf<String, Any?>(
                "PageIndex" to page,
                "ReadCount" to readCount,
                "BoxType" to 1,
                "SortType" to 0,
                "Ascending" to 0,
                "UnreadPreferred" to 0
            )
        )

    /**
     * POST sms/sms-list (buzón de enviados local, BoxType 2).
     * El módem guarda ahí los SMS enviados (Smstat 3): es la fuente
     * de verdad de los enviados, incluidos los mandados desde la
     * WebUI o antes de instalar este cambio. Misma respuesta que la
     * bandeja de entrada, así que vale el mismo `parseSmsList`.
     */
    suspend fun smsListSent(page: Int = 1, readCount: Int = 20): Map<String, Any?> =
        session.postGet(
            "sms/sms-list",
            linkedMapOf<String, Any?>(
                "PageIndex" to page,
                "ReadCount" to readCount,
                "BoxType" to 2,
                "SortType" to 0,
                "Ascending" to 0,
                "UnreadPreferred" to 0
            )
        )

    /** GET sms/send-status (confirmación real del envío: Phone / FailPhone). */
    suspend fun sendStatus(): Map<String, Any?> = session.get("sms/send-status")

    /** POST sms/set-read {Index} (marcar un mensaje como leído). */
    suspend fun setRead(index: Int): String =
        session.post("sms/set-read", mapOf("Index" to index))

    /** POST sms/delete-sms {Index} (eliminar un mensaje). */
    suspend fun deleteSms(index: Int): String =
        session.post("sms/delete-sms", mapOf("Index" to index))

    /**
     * POST sms/send-sms (responder un mensaje). Misma carga útil que
     * huawei-lte-api 2.0.1 `send_sms`: Index -1 (nuevo), Phones con el
     * destinatario, Content, Length (puntos de código) y Reserved
     * (modo de texto: 1 = 7 bits, 0 = UCS2) y Date en UTC. Sin Sca:
     * el módem usa el centro de mensajes guardado. La librería envía
     * siempre `<Sca/>` vacío (Sms.py:169-205, `sca` por defecto None);
     * la app omite el elemento por completo. La respuesta es
     * «OK» o una excepción del núcleo.
     */
    suspend fun sendSms(phone: String, message: String): String =
        session.post(
            "sms/send-sms",
            linkedMapOf<String, Any?>(
                "Index" to -1,
                "Phones" to mapOf("Phone" to phone),
                "Content" to message,
                "Length" to smsLength(message),
                "Reserved" to if (isGsm7Bit(message)) 1 else 0,
                "Date" to utcNowString()
            )
        )
}

/**
 * Dispositivos conectados y filtro MAC (huawei-lte-api 2.0.1,
 * api/WLan.py). El consumo por dispositivo no existe en el API
 * del módem: host-list no trae tráfico.
 *
 * Los ajustes Wi-Fi (SSID, clave, handover) viven en [Wifi.kt]:
 * GET/POST `wlan/basic-settings`, `wlan/security-settings`,
 * `wlan/multi-basic-settings` y `wlan/handover-setting`.
 */
class WlanApi(private val session: HuaweiSession) {
    /** GET wlan/host-list (equipos conectados a la Wi-Fi). */
    suspend fun hostList(): Map<String, Any?> = session.get("wlan/host-list")

    /** GET wlan/multi-macfilter-settings (lista negra/blanca). */
    suspend fun macFilterSettings(): Map<String, Any?> =
        session.get("wlan/multi-macfilter-settings")

    /** POST wlan/multi-macfilter-settings (escribe la lista completa). */
    suspend fun setMacFilterSettings(data: Map<String, Any?>): String =
        session.post("wlan/multi-macfilter-settings", data)

    /** GET wlan/basic-settings (SSID y ocultar SSID). */
    suspend fun basicSettings(): Map<String, Any?> = session.get("wlan/basic-settings")

    /**
     * POST wlan/basic-settings {WifiSsid, WifiHide: 0|1, WifiRestart: 0|1}
     * (WifiRestart = 1 aplica el cambio reiniciando la Wi-Fi, como
     * hace la WebUI). Divergencia con api/WLan.py `set_basic_settings`
     * (WLan.py:77-88): la librería pasa el bool de WifiHide tal cual
     * y xmltodict lo serializa como "true"/"false"; la app envía 0/1,
     * coherente con la WebUI documentada y con la lectura
     * (WifiHide == "1"). Solo la prueba en vivo decide cuál acepta
     * el E8372h-153.
     */
    suspend fun setBasicSettings(ssid: String, hide: Boolean, restart: Boolean = true): String =
        session.post(
            "wlan/basic-settings",
            linkedMapOf<String, Any?>(
                "WifiSsid" to ssid,
                "WifiHide" to if (hide) 1 else 0,
                "WifiRestart" to if (restart) 1 else 0
            )
        )

    /** GET wlan/security-settings (modo, cifrado, clave WPA). */
    suspend fun securitySettings(): Map<String, Any?> =
        session.get("wlan/security-settings")

    /**
     * POST wlan/security-settings (misma carga que api/WLan.py
     * `set_security_settings`: WifiAuthmode, WifiWepKey1,
     * WifiWpaencryptionmodes, WifiBasicencryptionmodes, WifiWpapsk,
     * WifiRestart). Los 0/1 van como Int: `buildRequestXml` serializa
     * con `toString()` y un Boolean saldría «true»/«false».
     */
    suspend fun setSecuritySettings(
        authMode: String,
        wpaEncryption: String,
        wepEncryption: String,
        wepKey: String,
        psk: String,
        restart: Boolean = true
    ): String =
        session.post(
            "wlan/security-settings",
            linkedMapOf<String, Any?>(
                "WifiAuthmode" to authMode,
                "WifiWepKey1" to wepKey,
                "WifiWpaencryptionmodes" to wpaEncryption,
                "WifiBasicencryptionmodes" to wepEncryption,
                "WifiWpapsk" to psk,
                "WifiRestart" to if (restart) 1 else 0
            )
        )

    /** GET wlan/multi-basic-settings (lista de SSID con su estado). */
    suspend fun multiBasicSettings(): Map<String, Any?> =
        session.get("wlan/multi-basic-settings")

    /**
     * POST wlan/multi-basic-settings {Ssids: {Ssid: [...]}, WifiRestart: 1}
     * (misma carga que api/WLan.py `set_multi_basic_settings`).
     */
    suspend fun setMultiBasicSettings(data: Map<String, Any?>): String =
        session.post("wlan/multi-basic-settings", data)

    /** GET wlan/handover-setting (preferir 3G o Wi-Fi). */
    suspend fun handoverSetting(): Map<String, Any?> =
        session.get("wlan/handover-setting")

    /** POST wlan/handover-setting {Handover: 0|2} */
    suspend fun setHandoverSetting(value: Int): String =
        session.post("wlan/handover-setting", mapOf("Handover" to value))

    /** GET wlan/wlan-guide-settings (SSID actual para la guía rápida). */
    suspend fun guideSettings(): Map<String, Any?> =
        session.get("wlan/wlan-guide-settings")

    /**
     * POST wlan/wlan-guide-settings (misma carga que api/WLan.py
     * `set_wlan_guide_settings`: Ssids/Ssid[0] tal como se leyó,
     * rebootInfo/isReboot: 0 y accountInfo con las contraseñas en
     * texto plano dentro del cuerpo CIFRADO; `refreshCsrf` limpia
     * los tokens DESPUÉS de la respuesta, no es el `reload()` de la
     * librería, que recarga la sesión ANTES del POST (WLan.py:306-
     * 329). Un token caducado se cubre con el reintento 125002 de
     * `postInternal`, que recarga y reintenta una vez).
     */
    suspend fun setGuideSettings(data: Map<String, Any?>): String =
        session.post(
            "wlan/wlan-guide-settings",
            data,
            refreshCsrf = true,
            encrypted = true
        )
}

/**
 * Actualizaciones de firmware en línea (huawei-lte-api 2.0.1,
 * api/OnlineUpdate.py): solo la descarga automática, que es el
 * paso 1 del asistente de configuración rápida.
 */
class OnlineUpdateApi(private val session: HuaweiSession) {
    /** GET online-update/autoupdate-config (auto_update 0/1). */
    suspend fun autoupdateConfig(): Map<String, Any?> =
        session.get("online-update/autoupdate-config")

    /**
     * POST online-update/autoupdate-config {auto_update: 0|1,
     * ui_download: 0} (misma carga que
     * `OnlineUpdate.set_autoupdate_config`; `ui_download` siempre
     * va a 0 en la librería).
     */
    suspend fun setAutoupdateConfig(enabled: Boolean): String =
        session.post(
            "online-update/autoupdate-config",
            mapOf("auto_update" to if (enabled) 1 else 0, "ui_download" to 0)
        )
}

class DialUpApi(private val session: HuaweiSession) {
    /** GET dialup/mobile-dataswitch */
    suspend fun mobileDataswitch(): Map<String, Any?> = session.get("dialup/mobile-dataswitch")

    /** POST dialup/mobile-dataswitch {dataswitch: 0|1} */
    suspend fun setMobileDataswitch(value: Int): String =
        session.post("dialup/mobile-dataswitch", mapOf("dataswitch" to value))

    /**
     * Ajustes de conexión (huawei-lte-api 2.0.1, api/DialUp.py
     * `set_connection_settings`): GET `dialup/connection`. Los
     * campos de respuesta no están fijados en ninguna fuente: se
     * parsea de forma tolerante ([parseDialUpConnection]).
     */
    /** GET dialup/connection (ajustes de conexión móvil). */
    suspend fun connection(): Map<String, Any?> = session.get("dialup/connection")

    /**
     * POST dialup/connection (TEXTO PLANO, sin cifrar): envía
     * SIEMPRE los seis campos, en este orden (misma carga que
     * `DialUp.set_connection_settings`): RoamAutoConnectEnable
     * (0/1, conectar automáticamente en roaming), MaxIdelTime
     * (segundos; 0 = siempre conectado; el nombre lleva la
     * errata `Idel`), ConnectMode (0 automático, 1 manual:
     * hipótesis sin verificar), MTU (por defecto 1500),
     * auto_dial_switch (0/1, uso sin verificar) y pdp_always_on
     * (0/1, uso sin verificar). Los 0/1 van como Int.
     */
    suspend fun setConnectionSettings(settings: DialUpConnectionSettings): String =
        session.post("dialup/connection", settings.toPostMap())

    /**
     * POST dialup/dial {Action: 1} (TEXTO PLANO, sin cifrar;
     * api/DialUp.py `dial`): conectar ahora. Mecanismo DISTINTO
     * de `dialup/mobile-dataswitch` (el interruptor de datos).
     * No existe acción de desconexión verificada: NO se inventa
     * Action 0.
     */
    suspend fun dial(): String =
        session.post("dialup/dial", mapOf("Action" to 1))

    /**
     * Perfiles APN (huawei-lte-api 2.0.1, api/DialUp.py): GET
     * `dialup/profiles` → `Profiles/Profile[]`. Las escrituras van
     * CIFRADAS (la librería usa `is_encrypted=True` en las cuatro).
     */
    /** GET dialup/profiles (lista de perfiles APN). */
    suspend fun profiles(): Map<String, Any?> = session.get("dialup/profiles")

    /**
     * POST dialup/profiles {SetDefault: índice, Delete: 0, Modify: 0}
     * (cifrado): marca el perfil como predeterminado.
     */
    suspend fun setDefaultProfile(index: Int): String =
        session.post(
            "dialup/profiles",
            linkedMapOf<String, Any?>(
                "SetDefault" to index,
                "Delete" to 0,
                "Modify" to 0
            ),
            encrypted = true
        )

    /**
     * POST dialup/profiles {SetDefault: 0, Delete: índice, Modify: 0}
     * (cifrado): elimina el perfil.
     */
    suspend fun deleteProfile(index: Int): String =
        session.post(
            "dialup/profiles",
            linkedMapOf<String, Any?>(
                "SetDefault" to 0,
                "Delete" to index,
                "Modify" to 0
            ),
            encrypted = true
        )

    /**
     * POST dialup/profiles {SetDefault: 0|1, Delete: 0, Modify: 1,
     * Profile} (cifrado): crea el perfil (misma carga que
     * `DialUp.create_profile`, SALVO `IpIsStatic`/`DnsIsStatic`
     * a `0` como la WebUI real: la librería envía `""` y el
     * firmware podía rechazarlo con 100006).
     */
    suspend fun createProfile(profile: ApnProfile): String =
        session.post(
            "dialup/profiles",
            buildApnProfileMap(
                profile,
                modify = 1,
                setDefault = if (profile.isDefault) 1 else 0
            ),
            encrypted = true
        )

    /**
     * POST dialup/profiles {SetDefault: índice|0, Delete: 0,
     * Modify: 2, Profile} (cifrado): modifica el perfil (misma
     * carga que `DialUp.update_profile`, SALVO `IpIsStatic`/
     * `DnsIsStatic` a `0` como la WebUI real: la librería envía
     * `""` y el firmware podía rechazarlo con 100006).
     */
    suspend fun updateProfile(profile: ApnProfile): String =
        session.post(
            "dialup/profiles",
            buildApnProfileMap(
                profile,
                modify = 2,
                setDefault = if (profile.isDefault) profile.index else 0
            ),
            encrypted = true
        )
}

/**
 * Ajustes DHCP (huawei-lte-api 2.0.1, api/Dhcp.py): SOLO
 * `dhcp/settings` en v1. `dhcp/feature-switch`,
 * `dhcp/dhcp-host-info` y `dhcp/static-addr-info` son solo GET
 * con campos de respuesta desconocidos (docstring: «found by
 * reverse engineering B310s-22 firmware, unknown usage»): no se
 * implementan.
 */
class DhcpApi(private val session: HuaweiSession) {
    /** GET dhcp/settings (IP del router, máscara, rango, concesión, DNS). */
    suspend fun settings(): Map<String, Any?> = session.get("dhcp/settings")

    /**
     * POST dhcp/settings (TEXTO PLANO, sin cifrar): envía
     * SIEMPRE los diez campos, en este orden (misma carga que
     * `Dhcp.set_settings`, Dhcp.py:68-132): DhcpIPAddress,
     * DhcpLanNetmask, DhcpStatus (1/0), DhcpStartIPAddress,
     * DhcpEndIPAddress, DhcpLeaseTime (segundos; 86400 = 24 h),
     * DnsStatus (1/0), PrimaryDns, SecondaryDns, ShowDnsSetting.
     * La WebUI envía además `<accessipaddress>` (vacío) y
     * `<homeurl>hi.link</homeurl>`: se desconoce si el firmware
     * los exige; v1 no los envía.
     */
    suspend fun setSettings(settings: DhcpSettings): String =
        session.post("dhcp/settings", settings.toPostMap())
}

/**
 * Usuario (api/User.py): el cambio de contraseña no existe en
 * huawei-lte-api 2.0.1; [HuaweiSession.changePassword] lo implementa
 * con la carga útil del panel web («Modify Password»).
 */
class UserApi(private val session: HuaweiSession) {
    /** POST user/password: cambia la contraseña de administración. */
    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean =
        session.changePassword(currentPassword, newPassword)
}

/**
 * PIN de la SIM (huawei-lte-api 2.0.1, api/Pin.py). El POST de
 * `pin/operate` va CIFRADO (la librería usa `is_encrypted=True`).
 * La autovalidación solo tiene GET (`pin/save-pin`): la librería
 * no trae la escritura y no se encontró el POST en ninguna fuente.
 */
class PinApi(private val session: HuaweiSession) {
    /** GET pin/status (SimState, PinState, PukState, SimLockEnable, RemainTimes). */
    suspend fun status(): Map<String, Any?> = session.get("pin/status")

    /** GET pin/save-pin (solo lectura del estado de autovalidación). */
    suspend fun savePin(): Map<String, Any?> = session.get("pin/save-pin")

    /**
     * POST pin/operate {OperateType, CurrentPin, NewPin, PukCode}
     * (cifrado). OperateType: 0 verificar, 1 activar, 2 desactivar,
     * 3 cambiar PIN, 4 usar PUK. Los campos que no aplican van a
     * null y se serializan como elementos vacíos, igual que la
     * librería pasa None (xmltodict.unparse). Sin reintento ante
     * 125002 (E-L02): un segundo POST gastaría otro intento del
     * PIN en la SIM; la garantía «un solo POST» vive aquí.
     */
    suspend fun operate(
        type: PinOperateType,
        currentPin: String? = null,
        newPin: String? = null,
        pukCode: String? = null
    ): String = session.post(
        "pin/operate",
        linkedMapOf<String, Any?>(
            "OperateType" to type.apiValue,
            "CurrentPin" to currentPin,
            "NewPin" to newPin,
            "PukCode" to pukCode
        ),
        encrypted = true,
        allowCsrfRetry = false
    )
}

/**
 * Seguridad (huawei-lte-api 2.0.1, api/Security.py). TODOS los
 * POST van en TEXTO PLANO (sin cifrar): la librería usa
 * `post_set` sin `is_encrypted` para todo `Security`, a
 * diferencia de APN/PIN (cifrado). El filtro URL es SOLO
 * LECTURA en v1: su POST es el GET reenviado íntegro, pero los
 * nombres de etiquetas XML no están documentados en ninguna
 * fuente (H-SEG-5) y escribirlo a ciegas es peligroso. No hay
 * `bridgemode()`, `featureSwitch()`, `acl()`/`acls()` ni
 * `macFilter()` (este último duplicaría el Filtro MAC
 * existente, que vive en `wlan/multi-macfilter-settings`).
 */
class SecurityApi(private val session: HuaweiSession) {
    /** GET security/firewall-switch (los 5 interruptores). */
    suspend fun firewallSwitch(): Map<String, Any?> = session.get("security/firewall-switch")

    /**
     * POST security/firewall-switch (TEXTO PLANO, sin cifrar):
     * envía SIEMPRE los 5 campos, en este orden (misma carga
     * que `Security.set_firewall_switch`): FirewallMainSwitch,
     * FirewallIPFilterSwitch, FirewallWanPortPingSwitch,
     * firewallurlfilterswitch, firewallmacfilterswitch (los dos
     * últimos en minúscula). Read-modify-write obligatorio: la
     * pantalla reenvía los 5 valores leídos cambiando solo el
     * tocado.
     */
    suspend fun setFirewallSwitch(settings: FirewallSwitchSettings): String =
        session.post("security/firewall-switch", settings.toPostMap())

    /** GET security/dmz (estado + IP del host DMZ). */
    suspend fun dmz(): Map<String, Any?> = session.get("security/dmz")

    /**
     * POST security/dmz (TEXTO PLANO, sin cifrar): DmzStatus +
     * DmzIPAddress, en este orden (misma carga que
     * `Security.set_dmz`). Al desactivar se sigue enviando la
     * última IP conocida (H-SEG-3).
     */
    suspend fun setDmz(settings: DmzSettings): String =
        session.post("security/dmz", settings.toPostMap())

    /** GET security/upnp (estado). */
    suspend fun upnp(): Map<String, Any?> = session.get("security/upnp")

    /** POST security/upnp (TEXTO PLANO, sin cifrar): UpnpStatus, único campo. */
    suspend fun setUpnp(settings: UpnpSettings): String =
        session.post("security/upnp", settings.toPostMap())

    /** GET security/sip (estado + puerto SIP ALG). */
    suspend fun sip(): Map<String, Any?> = session.get("security/sip")

    /**
     * POST security/sip (TEXTO PLANO, sin cifrar): SipStatus +
     * SipPort, en este orden (misma carga que
     * `Security.set_sip`). Sin puerto por defecto verificado
     * (H-SEG-4): la pantalla pide escribirlo si el GET no lo trae.
     */
    suspend fun setSip(settings: SipSettings): String =
        session.post("security/sip", settings.toPostMap())

    /** GET security/url-filter (SOLO LECTURA en v1, ver H-SEG-5). */
    suspend fun urlFilter(): Map<String, Any?> = session.get("security/url-filter")

    /** GET security/lan-ip-filter (solo lectura: conteo de reglas). */
    suspend fun lanIpFilter(): Map<String, Any?> = session.get("security/lan-ip-filter")

    /** GET security/virtual-servers (solo lectura: conteo de reglas). */
    suspend fun virtualServers(): Map<String, Any?> = session.get("security/virtual-servers")

    /** GET security/special-applications (solo lectura: conteo de reglas). */
    suspend fun specialApplications(): Map<String, Any?> =
        session.get("security/special-applications")

    /** GET security/nat (solo lectura: valor crudo de NATType, ver D-SEG-2). */
    suspend fun nat(): Map<String, Any?> = session.get("security/nat")
}

/**
 * Diagnóstico (huawei-lte-api 2.0.1, api/Diagnosis.py). TODOS
 * los POST van en TEXTO PLANO (sin cifrar): la librería usa
 * `post_set` sin `is_encrypted` para todo `Diagnosis`. Los
 * POST devuelven solo «OK»: el resultado se lee DESPUÉS con el
 * GET de la misma URL (async, H-DG-2). Los campos de respuesta
 * de TODOS los GET son DESCONOCIDOS (la librería devuelve el
 * XML parseado sin lista de campos): se parsean de forma
 * tolerante ([parsePingResult], [parseTracerouteResult]).
 * NO EXISTE endpoint de cancel/stop (H-DG-13).
 */
class DiagnosisApi(private val session: HuaweiSession) {
    /** GET diagnosis/diagnose_ping (resultado del último ping). */
    suspend fun diagnosePing(): Map<String, Any?> = session.get("diagnosis/diagnose_ping")

    /**
     * POST diagnosis/diagnose_ping {Host, Timeout} (TEXTO PLANO,
     * sin cifrar; misma carga que `Diagnosis.set_diagnose_ping`):
     * Timeout en ms, 4000 por defecto (H-DG-1: default sin
     * verificar en el E8372h-153). Devuelve solo «OK».
     */
    suspend fun setDiagnosePing(host: String, timeout: Int = 4000): String =
        session.post(
            "diagnosis/diagnose_ping",
            linkedMapOf<String, Any?>("Host" to host, "Timeout" to timeout)
        )

    /** GET diagnosis/diagnose_traceroute (resultado del último traceroute). */
    suspend fun diagnoseTraceroute(): Map<String, Any?> =
        session.get("diagnosis/diagnose_traceroute")

    /**
     * POST diagnosis/diagnose_traceroute {Host, MaxHopCount,
     * Timeout} (TEXTO PLANO, sin cifrar; misma carga que
     * `Diagnosis.set_diagnose_traceroute`, en ese orden):
     * MaxHopCount 30 y Timeout 4000 por defecto (H-DG-1).
     * Devuelve solo «OK».
     */
    suspend fun setDiagnoseTraceroute(
        host: String,
        maxHopCount: Int = 30,
        timeout: Int = 4000
    ): String =
        session.post(
            "diagnosis/diagnose_traceroute",
            linkedMapOf<String, Any?>(
                "Host" to host,
                "MaxHopCount" to maxHopCount,
                "Timeout" to timeout
            )
        )

    /**
     * GET diagnosis/tracerouteresult. Su relación con el GET de
     * `diagnose_traceroute` NO está verificada (H-DG-4): puede
     * que uno traiga el estado y otro los saltos, o sean
     * duplicados; el ViewModel lee ambos.
     */
    suspend fun traceRouteResult(): Map<String, Any?> =
        session.get("diagnosis/tracerouteresult")

    /**
     * GET diagnosis/time_reboot (reinicio programado). SOLO GET
     * en la librería (sin setter, H-DG-7): la pantalla NO
     * programa el reinicio en v1.
     */
    suspend fun timeReboot(): Map<String, Any?> = session.get("diagnosis/time_reboot")

    /**
     * GET diagnosis/get-wan-service-name (nombre del servicio
     * WAN). Campos/valores DESCONOCIDOS (H-DG-8).
     */
    suspend fun wanServiceName(): Map<String, Any?> =
        session.get("diagnosis/get-wan-service-name")
}
