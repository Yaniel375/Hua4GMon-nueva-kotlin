package io.github.yaniel375.hua4gmonnueva.data

/**
 * Grupos tipados del API Huawei (huawei-lte-api 2.0.1: api/Device.py,
 * api/Net.py, api/Monitoring.py, api/DialUp.py). Solo los endpoints
 * que usa la app; cada método indica su endpoint exacto.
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
}

class DialUpApi(private val session: HuaweiSession) {
    /** GET dialup/mobile-dataswitch */
    suspend fun mobileDataswitch(): Map<String, Any?> = session.get("dialup/mobile-dataswitch")

    /** POST dialup/mobile-dataswitch {dataswitch: 0|1} */
    suspend fun setMobileDataswitch(value: Int): String =
        session.post("dialup/mobile-dataswitch", mapOf("dataswitch" to value))
}
