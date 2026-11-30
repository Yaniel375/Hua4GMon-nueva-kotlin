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

    /** GET device/basic_information (la usa el descubrimiento para el modelo). */
    suspend fun basicInformation(): Map<String, Any?> = session.get("device/basic_information")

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

    /** POST device/control {Control: 1 = reiniciar} */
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
     * el módem usa el centro de mensajes guardado. La respuesta es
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
}

class DialUpApi(private val session: HuaweiSession) {
    /** GET dialup/mobile-dataswitch */
    suspend fun mobileDataswitch(): Map<String, Any?> = session.get("dialup/mobile-dataswitch")

    /** POST dialup/mobile-dataswitch {dataswitch: 0|1} */
    suspend fun setMobileDataswitch(value: Int): String =
        session.post("dialup/mobile-dataswitch", mapOf("dataswitch" to value))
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
