package io.github.yaniel375.hua4gmonnueva.data

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.min
import kotlin.math.pow

/**
 * Repositorio: sondeo en segundo plano y estado para las pantallas,
 * portado de core/router.py (SessionWorker).
 *
 * Política de errores:
 *  * error de red — reintento en la misma sesión; tras
 *    RECONNECT_REOPEN_AFTER errores seguidos — nueva entrada;
 *  * sesión caducada — nueva entrada inmediata;
 *  * errores de entrada (contraseña, bloqueo, «ya entraron») — stop:
 *    reintentarlo no ayuda y puede bloquear la entrada al router.
 *
 * Los callbacks de Python (on_connected / on_snapshot / on_status /
 * on_fatal) son aquí StateFlows que Compose observa.
 */

sealed interface ConnectionStatus {
    /** Sin conectar (o desconectado). */
    data object Idle : ConnectionStatus

    /** Entrando al router. */
    data object Connecting : ConnectionStatus

    /** Conectado y sondeando. */
    data object Connected : ConnectionStatus

    /** Error temporal: se reintentará en [delaySeconds] segundos. */
    data class Reconnecting(val delaySeconds: Double, val error: Throwable?) : ConnectionStatus

    /** Error fatal (p. ej. contraseña incorrecta): no se reintenta. */
    data class Fatal(val error: Throwable) : ConnectionStatus
}

class RouterRepository(
    private var dataSource: RouterDataSource,
    private val pollIntervalSeconds: () -> Double = { PollIntervalSeconds },
    private val autoReconnect: Boolean = true,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    /** Solo en DEMO: ángulo actual del simulador. */
    var demoAngleHint: (() -> String)? = null
) {
    private val _snapshot = MutableStateFlow<Snapshot?>(null)
    val snapshot: StateFlow<Snapshot?> = _snapshot.asStateFlow()

    private val _status = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)
    val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    private val _deviceInfo = MutableStateFlow<Map<String, Any?>?>(null)
    val deviceInfo: StateFlow<Map<String, Any?>?> = _deviceInfo.asStateFlow()

    /** No leídos SMS compartidos (S-M11): SmsScreen publica, Inicio observa. */
    private val _smsUnread = MutableStateFlow<Int?>(null)
    val smsUnread: StateFlow<Int?> = _smsUnread.asStateFlow()

    /** Historial, tendencias y mejores celdas (core/state.py). */
    val signalState = SignalState()

    /** Escáner de celdas (core/scanner.py). */
    val survey = Survey()

    /** Bandas que soporta el módem (para el panel de Band Lock). */
    val supportedBands: List<Int> get() = dataSource.supportedBands

    /** Ajustes originales leídos al conectar (para «Restaurar»). */
    val originalNetMode: NetModeSettings? get() = dataSource.originalNetMode

    private var job: Job? = null
    /**
     * Jobs cancelados que aún no terminaron (G-R04): `stop()` no
     * puede hacer `join()` (no es suspend y lo llaman desde la
     * UI), así que el job viejo se encola aquí y el bucle nuevo
     * lo espera antes de entrar (ver `runLoop`). Sin esto, un
     * cambio de fuente durante la entrada dejaba dos logins en
     * vuelo: el viejo (OkHttp bloqueante, no interrumpible por
     * la cancelación) podía completarse después de empezar el
     * nuevo.
     */
    private val stoppingJobs = ConcurrentLinkedQueue<Job>()
    private val paused = MutableStateFlow(false)

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch { runLoop() }
    }

    fun stop() {
        // Se encola el job para que el próximo bucle lo espere
        // (G-R04); la cancelación sola no basta: el login viejo
        // sigue en su OkHttp.execute() bloqueante hasta 4 s por
        // petición. `disconnect()`/`onCleared()` no arrancan un
        // bucle nuevo, así que ahí basta con cancelar.
        job?.let { stoppingJobs.add(it) }
        job?.cancel()
        job = null
    }

    /**
     * Cambia la fuente de datos (real o DEMO) sin cambiar de
     * ViewModel: las pantallas observan siempre el mismo
     * ViewModel, porque el NavHost recuerda el primer grafo y
     * un ViewModel nuevo nunca les llegaba (Conectar no
     * navegaba nunca a Inicio). Es una sesión nueva: el estado
     * acumulado de señal (picos, mejores celdas) se reinicia
     * para no arrastrar cumbres de la sesión anterior.
     */
    fun swapDataSource(
        newDataSource: RouterDataSource,
        newDemoAngleHint: (() -> String)? = null
    ) {
        stop()
        dataSource = newDataSource
        demoAngleHint = newDemoAngleHint
        _snapshot.value = null
        _deviceInfo.value = null
        _smsUnread.value = null
        _status.value = ConnectionStatus.Idle
        signalState.reset()
    }

    /** Marca un error fatal sin conectar (p. ej. no se pudo construir la sesión). */
    fun setFatal(error: Throwable) {
        _status.value = ConnectionStatus.Fatal(error)
    }

    /** Publica el contador de SMS no leídos para Inicio (S-M11). */
    fun setSmsUnread(count: Int?) {
        _smsUnread.value = count
    }

    fun pausePolling() {
        paused.value = true
    }

    fun resumePolling() {
        paused.value = false
    }

    fun setSurveyEnabled(enabled: Boolean) {
        dataSource.surveyEnabled = enabled
        if (enabled) survey.start() else survey.stop()
    }

    private suspend fun runLoop() {
        // G-R04: esperar a que termine la entrada anterior antes
        // de abrir la nueva (dos logins en vuelo si no). Va ANTES
        // de poner Connecting: el `finally` del bucle viejo
        // (que cierra SU sesión y deja Idle si no hubo fatal)
        // ya terminó cuando el `join()` vuelve, así que no pisa
        // el estado nuevo. Sin interbloqueo: el bucle viejo no
        // espera a este (su `finally` solo cierra su sesión, y
        // esta aún no tomó el Mutex de la sesión nueva).
        var oldJob = stoppingJobs.poll()
        while (oldJob != null) {
            oldJob.join()
            oldJob = stoppingJobs.poll()
        }
        var fatal: Throwable? = null
        // La fuente que posee ESTE bucle: swapDataSource() cambia el
        // campo tras cancelar el job, pero el finally del bucle viejo
        // puede correr después; si cerrara el campo, cerraría la
        // sesión NUEVA antes de que abriera (o a mitad de su primer
        // open). Se captura la fuente al arrancar y se cierra esa.
        val ownedDataSource = dataSource
        try {
            _status.value = ConnectionStatus.Connecting
            var opened = false
            for (attempt in 0 until 3) {
                try {
                    val info = dataSource.open()
                    _deviceInfo.value = info
                    opened = true
                    break
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    if (attempt == 2 || !autoReconnect ||
                        classifyError(e) != ErrorKind.NETWORK
                    ) {
                        fatal = e
                        _status.value = ConnectionStatus.Fatal(e)
                        return
                    }
                    val delaySeconds = min(
                        ReconnectDelayInitialSeconds * 2.0.pow(attempt),
                        ReconnectDelayMaxSeconds
                    )
                    _status.value = ConnectionStatus.Reconnecting(delaySeconds, e)
                    delay((delaySeconds * 1000).toLong())
                }
            }
            if (!opened) return
            // Nueva sesión de sondeo: se reinicia el estado acumulado.
            signalState.reset()
            _status.value = ConnectionStatus.Connected
            fatal = pollLoop()
            if (fatal != null) _status.value = ConnectionStatus.Fatal(fatal)
        } finally {
            // El cierre de sesión también se hace aquí, así que stop()
            // nunca bloquea la interfaz. El estado Fatal se conserva:
            // la UI lo muestra hasta la próxima conexión.
            runCatching { ownedDataSource.close() }
            if (fatal == null) _status.value = ConnectionStatus.Idle
        }
    }

    /** Sondeo continuo. Devuelve el error fatal, o null si se canceló. */
    private suspend fun pollLoop(): Throwable? {
        var failures = 0
        var delaySeconds = ReconnectDelayInitialSeconds
        while (true) {
            while (paused.value) delay(200)
            val raw: Map<String, Any?>
            try {
                raw = dataSource.fetch()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val kind = classifyError(e)
                if (kind == ErrorKind.LOGIN_FATAL || !autoReconnect) {
                    return e
                }
                failures += 1
                _status.value = ConnectionStatus.Reconnecting(delaySeconds, e)
                delay((delaySeconds * 1000).toLong())
                delaySeconds = min(delaySeconds * 2, ReconnectDelayMaxSeconds)
                if (kind == ErrorKind.SESSION || failures >= ReconnectReopenAfter) {
                    try {
                        val info = dataSource.open()
                        _deviceInfo.value = info
                        // Nueva sesión de sondeo: se reinicia el estado
                        // acumulado (igual que en runLoop), para no
                        // arrastrar celdas y picos de la sesión anterior.
                        signalState.reset()
                    } catch (e2: CancellationException) {
                        throw e2
                    } catch (e2: Throwable) {
                        if (classifyError(e2) == ErrorKind.LOGIN_FATAL) {
                            return e2
                        }
                        // La re-entrada falló: se sigue intentando.
                    }
                }
                continue
            }
            if (failures > 0) {
                failures = 0
                delaySeconds = ReconnectDelayInitialSeconds
                _status.value = ConnectionStatus.Connected
            }
            try {
                val snap = buildSnapshot(raw, dataSource.supportedBands)
                // now = segundos monótonos (como time.monotonic() en Python):
                // SignalState lo usa para la edad y la obsolescencia.
                val now = System.nanoTime() / 1_000_000_000.0
                signalState.ingest(snap, now)
                // Las vecinas alimentan «Mejores celdas» siempre (no solo
                // con el escáner abierto); el escáner sigue con su fuente.
                signalState.ingestNeighbors(raw["_survey_cells"], now, dataSource.supportedBands)
                if (dataSource.surveyEnabled) {
                    survey.observe(snap)
                    val surveyCells = raw["_survey_cells"]
                    if (surveyCells != null) survey.acceptCells(surveyCells)
                    @Suppress("UNCHECKED_CAST")
                    val extra = raw["_extra_cells"] as? Map<String, Any?>
                    extra?.forEach { (endpoint, data) ->
                        survey.acceptCells(data, endpoint)
                        signalState.ingestNeighbors(data, now, dataSource.supportedBands)
                    }
                }
                _snapshot.value = snap
                // SMS sin pulsar Actualizar: el contador de no
                // leídos se relee en cada ciclo del sondeo y se
                // publica en el flujo compartido, así la pastilla
                // de Inicio se actualiza sola. Si la lectura falla
                // se conserva el último valor (nunca se oculta la
                // pastilla por un fallo transitorio).
                runCatching { dataSource.smsCount() }
                    .onSuccess { _smsUnread.value = it.second }
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                // La construcción del snapshot falló: tick saltado.
            }
            val interval = maxOf(MinPollIntervalSeconds, pollIntervalSeconds())
            delay((interval * 1000).toLong())
        }
    }

    // ---- acciones (las pantallas las llaman desde sus corrutinas) ----

    suspend fun planBandLock(bands: Iterable<Int>): BandLockPlan =
        dataSource.planBandLock(bands)

    suspend fun planAllBands(): BandLockPlan = dataSource.planAllBands()

    suspend fun planRestoreOriginal(): BandLockPlan? = dataSource.planRestoreOriginal()

    suspend fun applyPlan(plan: BandLockPlan): Boolean = dataSource.applyPlan(plan)

    suspend fun applyAntenna(code: Int): Int? = dataSource.applyAntenna(code)

    suspend fun readConfig(): RouterConfig = dataSource.readConfig()

    suspend fun reboot() = dataSource.reboot()

    suspend fun restoreDefaults() = dataSource.restoreDefaults()

    suspend fun reattach(pauseSeconds: Double = 3.0): Boolean =
        dataSource.reattach(pauseSeconds)

    /** Como [reattach], con el detalle del fallo (B-F05). */
    suspend fun reattachDetailed(pauseSeconds: Double = 3.0): ReattachResult =
        dataSource.reattachDetailed(pauseSeconds)

    /** Plan mensual de datos del módem (límite y umbral de aviso). */
    suspend fun startDate(): DataPlan = dataSource.startDate()

    suspend fun setStartDate(plan: DataPlan) = dataSource.setStartDate(plan)

    /** Bandeja de entrada SMS del módem. */
    suspend fun smsCount(): Pair<Int, Int> = dataSource.smsCount()

    suspend fun smsList(page: Int = 1, readCount: Int = 20): List<SmsMessage> =
        dataSource.smsList(page, readCount)

    suspend fun smsListSent(page: Int = 1, readCount: Int = 20): List<SmsMessage> =
        dataSource.smsListSent(page, readCount)

    suspend fun setSmsRead(index: Int) = dataSource.setSmsRead(index)

    suspend fun deleteSms(index: Int) = dataSource.deleteSms(index)

    suspend fun sendSms(phone: String, message: String) = dataSource.sendSms(phone, message)

    /** Equipos conectados a la Wi-Fi y bloqueo por filtro MAC. */
    suspend fun connectedDevices(): List<ConnectedDevice> = dataSource.connectedDevices()

    suspend fun setDeviceBlocked(device: ConnectedDevice, blocked: Boolean): Boolean =
        dataSource.setDeviceBlocked(device, blocked)

    /** Ajustes del filtro MAC (modo + lista). */
    suspend fun macFilterSettings(): MacFilterSettings = dataSource.macFilterSettings()

    suspend fun setMacFilterSettings(settings: MacFilterSettings): MacFilterSettings? =
        dataSource.setMacFilterSettings(settings)

    /** Ajustes Wi-Fi del módem (SSID, clave, modos, invitado, handover). */
    suspend fun wifiSettings(): WifiSettings = dataSource.wifiSettings()

    suspend fun setWifiEnabled(enabled: Boolean): WifiSettings? =
        dataSource.setWifiEnabled(enabled)

    suspend fun setWifiGuestEnabled(enabled: Boolean): WifiSettings? =
        dataSource.setWifiGuestEnabled(enabled)

    suspend fun setWifiBasic(ssid: String, hide: Boolean): WifiSettings? =
        dataSource.setWifiBasic(ssid, hide)

    suspend fun setWifiSecurity(
        authMode: String,
        wpaEncryption: String,
        psk: String
    ): WifiSettings? = dataSource.setWifiSecurity(authMode, wpaEncryption, psk)

    suspend fun setWifiHandover(value: Int): WifiSettings? =
        dataSource.setWifiHandover(value)

    /** Configuración rápida (Quick Setup). */
    suspend fun autoupdateConfig(): Boolean? = dataSource.autoupdateConfig()

    suspend fun setAutoupdateConfig(enabled: Boolean): Boolean? =
        dataSource.setAutoupdateConfig(enabled)

    suspend fun applyGuideSettings(
        ssid: String,
        psk: String,
        hide: Boolean,
        currentPassword: String?,
        newPassword: String?
    ): GuideApplyResult =
        dataSource.applyGuideSettings(ssid, psk, hide, currentPassword, newPassword)

    /** Perfiles APN del módem (`dialup/profiles`). */
    suspend fun apnProfiles(): List<ApnProfile> = dataSource.apnProfiles()

    suspend fun setDefaultApnProfile(index: Int): List<ApnProfile>? =
        dataSource.setDefaultApnProfile(index)

    suspend fun deleteApnProfile(index: Int): List<ApnProfile>? =
        dataSource.deleteApnProfile(index)

    suspend fun createApnProfile(profile: ApnProfile): List<ApnProfile>? =
        dataSource.createApnProfile(profile)

    suspend fun updateApnProfile(profile: ApnProfile): List<ApnProfile>? =
        dataSource.updateApnProfile(profile)

    suspend fun changeRouterPassword(current: String, new: String): Boolean =
        dataSource.changeRouterPassword(current, new)

    /** PIN de la SIM (`pin/status` + `pin/operate`). */
    suspend fun pinStatus(): PinStatus = dataSource.pinStatus()

    suspend fun pinSavePinEnabled(): Boolean? = dataSource.pinSavePinEnabled()

    suspend fun pinOperate(
        type: PinOperateType,
        currentPin: String? = null,
        newPin: String? = null,
        pukCode: String? = null
    ): PinStatus? = dataSource.pinOperate(type, currentPin, newPin, pukCode)

    /** Conexión móvil (Dial-Up: `dialup/connection`, `dialup/dial`, `net/register`, `net/reconnect`). */
    suspend fun dialUpConnection(): DialUpConnectionSettings =
        dataSource.dialUpConnection()

    suspend fun setDialUpConnection(
        settings: DialUpConnectionSettings
    ): DialUpConnectionSettings? = dataSource.setDialUpConnection(settings)

    /** Ajustes DHCP (`dhcp/settings`). */
    suspend fun dhcpSettings(): DhcpSettings = dataSource.dhcpSettings()

    suspend fun setDhcpSettings(settings: DhcpSettings): DhcpSettings? =
        dataSource.setDhcpSettings(settings)

    /** Seguridad (`security/firewall-switch`, `security/dmz`, `security/upnp`, `security/sip`). */
    suspend fun securitySettings(): SecuritySettings = dataSource.securitySettings()

    suspend fun setFirewallSwitch(
        settings: FirewallSwitchSettings
    ): FirewallSwitchSettings? = dataSource.setFirewallSwitch(settings)

    suspend fun setDmzSettings(settings: DmzSettings): DmzSettings? =
        dataSource.setDmzSettings(settings)

    suspend fun setUpnpSettings(settings: UpnpSettings): UpnpSettings? =
        dataSource.setUpnpSettings(settings)

    suspend fun setSipSettings(settings: SipSettings): SipSettings? =
        dataSource.setSipSettings(settings)

    /** Diagnóstico (`diagnosis/diagnose_ping`, `diagnosis/diagnose_traceroute`, ...). */
    suspend fun diagnosisReadOnly(): DiagnosisReadOnly = dataSource.diagnosisReadOnly()

    suspend fun onekeyDiag(): OneKeyDiagResult = dataSource.onekeyDiag()

    suspend fun diagnosePing(): PingResult = dataSource.diagnosePing()

    suspend fun diagnoseTraceroute(): TracerouteResult = dataSource.diagnoseTraceroute()

    suspend fun traceRouteResult(): TracerouteResult = dataSource.traceRouteResult()

    suspend fun setDiagnosePing(host: String, timeoutMs: Int = 4000) =
        dataSource.setDiagnosePing(host, timeoutMs)

    suspend fun setDiagnoseTraceroute(
        host: String,
        maxHopCount: Int = 30,
        timeoutMs: Int = 4000
    ) = dataSource.setDiagnoseTraceroute(host, maxHopCount, timeoutMs)

    /** Copia de seguridad de la configuración (POST Control 3 + descarga nvram.bak). */
    suspend fun createConfigBackup(): ByteArray = dataSource.createConfigBackup()

    suspend fun dialUpDial() = dataSource.dialUpDial()

    suspend fun registerState(): RegisterState = dataSource.registerState()

    suspend fun currentPlmn(): CurrentPlmn = dataSource.currentPlmn()

    suspend fun setRegister(mode: String, plmn: String, rat: String): CurrentPlmn? =
        dataSource.setRegister(mode, plmn, rat)

    suspend fun reconnect() = dataSource.reconnect()

    /** Interruptor real de datos móviles del router (botón Cobertura). */
    suspend fun setMobileData(enabled: Boolean): Boolean =
        dataSource.setMobileData(enabled)

    /** Búsqueda explícita de operadores; alimenta el escáner. */
    suspend fun discoverNetworks(): Pair<Map<String, Any?>, Map<String, String>> {
        val (dumps, errors) = dataSource.discoverNetworks()
        survey.acceptDiscovery(dumps, errors)
        return dumps to errors
    }

    /** Informe de diagnóstico con los identificadores enmascarados. */
    suspend fun collectDiagnosticsReport(): Map<String, Any?> {
        val (dumps, errors) = dataSource.collectDiagnostics()
        return buildDiagnostics(
            AppVersion,
            "Kotlin (protocolo huawei-lte-api 2.0.1)",
            "Android",
            dumps,
            errors
        )
    }

    suspend fun checkWhitelist(
        white: List<Pair<String, Int>> = WhitelistHostsRu,
        neutral: List<Pair<String, Int>> = ControlHostsNeutral,
        timeoutSeconds: Double = WlCheckTimeoutSeconds
    ): WhitelistReport = runWhitelistCheck(white, neutral, timeoutSeconds)
}

/** Qué diagnóstico corre (ping o traceroute): un solo sondeo a la vez. */
enum class DiagnosisKind { Ping, Traceroute }

/**
 * Estado del sondeo de ping/traceroute. Vive en el ViewModel, no
 * en la pantalla: un traceroute puede durar ~3 min y al salir y
 * volver el sondeo sigue. `Failed.message` ya viene humanizado
 * ([humanizeError]). Al salir con un resultado visible, la
 * pantalla lo vuelve a [Idle] (el resultado no se guarda).
 */
sealed interface DiagnosisRunState {
    /** Sin diagnóstico en curso ni resultado visible. */
    data object Idle : DiagnosisRunState

    /** Sondeo en curso (GET cada 2 s); `partialHops` son los saltos obtenidos hasta ahora. */
    data class Running(
        val kind: DiagnosisKind,
        val host: String,
        val startedAtMs: Long,
        val partialHops: List<TraceHop> = emptyList()
    ) : DiagnosisRunState

    /** Ping terminado con resultado. */
    data class PingDone(val result: PingResult) : DiagnosisRunState

    /** Traceroute terminado con resultado. */
    data class TraceDone(val result: TracerouteResult) : DiagnosisRunState

    /** Fallo (POST rechazado o 3 GET seguidos fallidos): mensaje ya humanizado. */
    data class Failed(val message: String) : DiagnosisRunState

    /** El router no devolvió el resultado a tiempo (30 s ping, 180 s traceroute). */
    data class TimedOut(val kind: DiagnosisKind) : DiagnosisRunState

    /** Cancelado por el usuario: el router puede seguir el diagnóstico hasta terminarlo. */
    data class Cancelled(
        val kind: DiagnosisKind,
        val partialHops: List<TraceHop> = emptyList()
    ) : DiagnosisRunState
}

/** ViewModel base que consumen las pantallas (Fase 2). */
class RouterViewModel(private val repository: RouterRepository) : ViewModel() {
    val snapshot: StateFlow<Snapshot?> = repository.snapshot
    val status: StateFlow<ConnectionStatus> = repository.status
    val deviceInfo: StateFlow<Map<String, Any?>?> = repository.deviceInfo
    /** No leídos SMS compartidos (S-M11): SmsScreen publica, Inicio observa. */
    val smsUnread: StateFlow<Int?> = repository.smsUnread
    val signalState: SignalState = repository.signalState
    val survey: Survey = repository.survey
    val supportedBands: List<Int> get() = repository.supportedBands
    val hasOriginalNetMode: Boolean get() = repository.originalNetMode != null

    fun connect() = repository.start()
    fun disconnect() = repository.stop()

    /** Cambia la fuente de datos sin cambiar de ViewModel (ver RouterRepository.swapDataSource). */
    fun swapDataSource(dataSource: RouterDataSource, demoAngleHint: (() -> String)? = null) =
        repository.swapDataSource(dataSource, demoAngleHint)

    /** Marca un error fatal sin conectar. */
    fun setFatal(error: Throwable) = repository.setFatal(error)

    /** Publica el contador de SMS no leídos para Inicio (S-M11). */
    fun setSmsUnread(count: Int?) = repository.setSmsUnread(count)

    override fun onCleared() {
        repository.stop()
        super.onCleared()
    }
    fun pausePolling() = repository.pausePolling()
    fun resumePolling() = repository.resumePolling()
    fun setSurveyEnabled(enabled: Boolean) = repository.setSurveyEnabled(enabled)

    suspend fun planBandLock(bands: Iterable<Int>): BandLockPlan =
        repository.planBandLock(bands)

    suspend fun planAllBands(): BandLockPlan = repository.planAllBands()
    suspend fun planRestoreOriginal(): BandLockPlan? = repository.planRestoreOriginal()
    suspend fun applyPlan(plan: BandLockPlan): Boolean = repository.applyPlan(plan)
    suspend fun applyAntenna(code: Int): Int? = repository.applyAntenna(code)
    suspend fun readConfig(): RouterConfig = repository.readConfig()
    suspend fun reboot() = repository.reboot()
    suspend fun restoreDefaults() = repository.restoreDefaults()

    /** Restauración en curso (E-360-02, auditoría 360°): vive en el
     * ViewModel, no en la composición del Menú, para que salir de la
     * pestaña por la barra inferior no cancele el POST
     * `device/control` a mitad ni permita lanzarlo dos veces. */
    private val _restoreBusy = MutableStateFlow(false)
    val restoreBusy: StateFlow<Boolean> = _restoreBusy

    /** Restaura los valores de fábrica en el alcance del ViewModel
     * (sobrevive a la pestaña) e informa del resultado. Si ya hay
     * una restauración en curso, la segunda llamada no hace nada. */
    fun restoreDefaultsAsync(onResult: (Result<Unit>) -> Unit) {
        if (_restoreBusy.value) return
        _restoreBusy.value = true
        viewModelScope.launch {
            val result = runCatching { repository.restoreDefaults() }
            _restoreBusy.value = false
            onResult(result)
        }
    }
    suspend fun reattach(pauseSeconds: Double = 3.0): Boolean =
        repository.reattach(pauseSeconds)

    /** Como [reattach], con el detalle del fallo (B-F05). */
    suspend fun reattachDetailed(pauseSeconds: Double = 3.0): ReattachResult =
        repository.reattachDetailed(pauseSeconds)

    suspend fun startDate(): DataPlan = repository.startDate()

    /**
     * Guarda el plan mensual y lo confirma por relectura de
     * `monitoring/start_date`: solo devuelve true si lo releído
     * coincide con lo pedido. El límite se compara con el texto
     * que acepta el módem (`formatDataLimit`), porque el POST
     * trunca valores que no son MB exactos (p. ej. 1,2 GB se
     * guarda como «1GB»); lo que se confirma es lo enviado.
     * Si la relectura falla, no se finge éxito: false.
     */
    suspend fun setStartDate(plan: DataPlan): Boolean {
        repository.setStartDate(plan)
        val read = runCatching { repository.startDate() }.getOrNull() ?: return false
        if (read.startDay != plan.startDay || read.threshold != plan.threshold) return false
        val wanted = plan.limitBytes
        val got = read.limitBytes
        if (wanted == null) return got == null
        if (got == null) return false
        return formatDataLimit(wanted) == formatDataLimit(got)
    }

    suspend fun smsCount(): Pair<Int, Int> = repository.smsCount()

    suspend fun smsList(page: Int = 1, readCount: Int = 20): List<SmsMessage> =
        repository.smsList(page, readCount)

    suspend fun smsListSent(page: Int = 1, readCount: Int = 20): List<SmsMessage> =
        repository.smsListSent(page, readCount)

    suspend fun setSmsRead(index: Int) = repository.setSmsRead(index)

    suspend fun deleteSms(index: Int) = repository.deleteSms(index)

    suspend fun sendSms(phone: String, message: String) = repository.sendSms(phone, message)

    suspend fun connectedDevices(): List<ConnectedDevice> = repository.connectedDevices()

    suspend fun setDeviceBlocked(device: ConnectedDevice, blocked: Boolean): Boolean =
        repository.setDeviceBlocked(device, blocked)

    suspend fun macFilterSettings(): MacFilterSettings = repository.macFilterSettings()

    suspend fun setMacFilterSettings(settings: MacFilterSettings): MacFilterSettings? =
        repository.setMacFilterSettings(settings)

    suspend fun wifiSettings(): WifiSettings = repository.wifiSettings()

    suspend fun setWifiEnabled(enabled: Boolean): WifiSettings? =
        repository.setWifiEnabled(enabled)

    suspend fun setWifiGuestEnabled(enabled: Boolean): WifiSettings? =
        repository.setWifiGuestEnabled(enabled)

    suspend fun setWifiBasic(ssid: String, hide: Boolean): WifiSettings? =
        repository.setWifiBasic(ssid, hide)

    suspend fun setWifiSecurity(
        authMode: String,
        wpaEncryption: String,
        psk: String
    ): WifiSettings? = repository.setWifiSecurity(authMode, wpaEncryption, psk)

    suspend fun setWifiHandover(value: Int): WifiSettings? =
        repository.setWifiHandover(value)

    suspend fun autoupdateConfig(): Boolean? = repository.autoupdateConfig()

    suspend fun setAutoupdateConfig(enabled: Boolean): Boolean? =
        repository.setAutoupdateConfig(enabled)

    suspend fun applyGuideSettings(
        ssid: String,
        psk: String,
        hide: Boolean,
        currentPassword: String?,
        newPassword: String?
    ): GuideApplyResult =
        repository.applyGuideSettings(ssid, psk, hide, currentPassword, newPassword)

    suspend fun apnProfiles(): List<ApnProfile> = repository.apnProfiles()

    suspend fun setDefaultApnProfile(index: Int): List<ApnProfile>? =
        repository.setDefaultApnProfile(index)

    suspend fun deleteApnProfile(index: Int): List<ApnProfile>? =
        repository.deleteApnProfile(index)

    suspend fun createApnProfile(profile: ApnProfile): List<ApnProfile>? =
        repository.createApnProfile(profile)

    suspend fun updateApnProfile(profile: ApnProfile): List<ApnProfile>? =
        repository.updateApnProfile(profile)

    suspend fun changeRouterPassword(current: String, new: String): Boolean =
        repository.changeRouterPassword(current, new)

    /** PIN de la SIM (`pin/status` + `pin/operate`). */
    suspend fun pinStatus(): PinStatus = repository.pinStatus()

    suspend fun pinSavePinEnabled(): Boolean? = repository.pinSavePinEnabled()

    suspend fun pinOperate(
        type: PinOperateType,
        currentPin: String? = null,
        newPin: String? = null,
        pukCode: String? = null
    ): PinStatus? = repository.pinOperate(type, currentPin, newPin, pukCode)

    /** Conexión móvil (Dial-Up: `dialup/connection`, `dialup/dial`, `net/register`, `net/reconnect`). */
    suspend fun dialUpConnection(): DialUpConnectionSettings =
        repository.dialUpConnection()

    suspend fun setDialUpConnection(
        settings: DialUpConnectionSettings
    ): DialUpConnectionSettings? = repository.setDialUpConnection(settings)

    suspend fun dhcpSettings(): DhcpSettings = repository.dhcpSettings()

    suspend fun setDhcpSettings(settings: DhcpSettings): DhcpSettings? =
        repository.setDhcpSettings(settings)

    /** Seguridad (`security/firewall-switch`, `security/dmz`, `security/upnp`, `security/sip`). */
    suspend fun securitySettings(): SecuritySettings = repository.securitySettings()

    suspend fun setFirewallSwitch(
        settings: FirewallSwitchSettings
    ): FirewallSwitchSettings? = repository.setFirewallSwitch(settings)

    suspend fun setDmzSettings(settings: DmzSettings): DmzSettings? =
        repository.setDmzSettings(settings)

    suspend fun setUpnpSettings(settings: UpnpSettings): UpnpSettings? =
        repository.setUpnpSettings(settings)

    suspend fun setSipSettings(settings: SipSettings): SipSettings? =
        repository.setSipSettings(settings)

    /** Diagnóstico (`diagnosis/diagnose_ping`, `diagnosis/diagnose_traceroute`, ...). */
    suspend fun diagnosisReadOnly(): DiagnosisReadOnly = repository.diagnosisReadOnly()

    suspend fun onekeyDiag(): OneKeyDiagResult = repository.onekeyDiag()

    suspend fun createConfigBackup(): ByteArray = repository.createConfigBackup()

    /**
     * Sondeo de ping/traceroute (Diagnóstico): vive aquí, no en
     * la pantalla, para que salir y volver no lo cancele. El
     * POST solo dice «aceptado»; el GET se sondea cada 2 s
     * (ping 15 intentos = 30 s, traceroute 90 intentos = 180 s;
     * cubre 30 saltos × 4000 ms). Un GET fallido aislado no
     * aborta; 3 seguidos → [DiagnosisRunState.Failed] (mensaje
     * ya humanizado). En traceroute se lee también
     * `tracerouteresult` cuando el primer GET trae pocos saltos
     * o aún no terminó (H-DG-4: puede que uno traiga el estado
     * y otro los saltos). Si ya hay un sondeo en curso, el nuevo
     * lanzamiento no hace nada (la pantalla deshabilita los
     * botones). NO EXISTE cancelación en el router (H-DG-13):
     * [cancelDiagnosis] solo detiene el sondeo local.
     */
    private val _diagnosisRun = MutableStateFlow<DiagnosisRunState>(DiagnosisRunState.Idle)
    val diagnosisRun: StateFlow<DiagnosisRunState> = _diagnosisRun.asStateFlow()
    private var diagnosisJob: Job? = null

    fun startPing(host: String) {
        if (_diagnosisRun.value is DiagnosisRunState.Running) return
        diagnosisJob?.cancel()
        diagnosisJob = viewModelScope.launch {
            val kind = DiagnosisKind.Ping
            val startedAtMs = System.currentTimeMillis()
            _diagnosisRun.value = DiagnosisRunState.Running(kind, host, startedAtMs)
            try {
                repository.setDiagnosePing(host)
                var failures = 0
                repeat(DiagnosisPingPollAttempts) {
                    delay(DiagnosisPollDelayMs)
                    val result = runCatching { repository.diagnosePing() }
                    result.onFailure { e ->
                        if (e is CancellationException) throw e
                        failures += 1
                        if (failures >= DiagnosisMaxConsecutiveFailures) {
                            _diagnosisRun.value = DiagnosisRunState.Failed(humanizeError(e))
                            return@launch
                        }
                    }
                    result.onSuccess { ping ->
                        failures = 0
                        if (ping.finished) {
                            _diagnosisRun.value = DiagnosisRunState.PingDone(ping)
                            return@launch
                        }
                    }
                }
                _diagnosisRun.value = DiagnosisRunState.TimedOut(kind)
            } catch (e: CancellationException) {
                _diagnosisRun.value = DiagnosisRunState.Cancelled(kind)
                throw e
            } catch (e: Exception) {
                _diagnosisRun.value = DiagnosisRunState.Failed(humanizeError(e))
            }
        }
    }

    fun startTraceroute(host: String, maxHopCount: Int) {
        if (_diagnosisRun.value is DiagnosisRunState.Running) return
        diagnosisJob?.cancel()
        diagnosisJob = viewModelScope.launch {
            val kind = DiagnosisKind.Traceroute
            val startedAtMs = System.currentTimeMillis()
            var partialHops: List<TraceHop> = emptyList()
            _diagnosisRun.value = DiagnosisRunState.Running(kind, host, startedAtMs)
            try {
                repository.setDiagnoseTraceroute(host, maxHopCount)
                var failures = 0
                repeat(DiagnosisTracePollAttempts) {
                    delay(DiagnosisPollDelayMs)
                    val result = runCatching { repository.diagnoseTraceroute() }
                    result.onFailure { e ->
                        if (e is CancellationException) throw e
                        failures += 1
                        if (failures >= DiagnosisMaxConsecutiveFailures) {
                            _diagnosisRun.value = DiagnosisRunState.Failed(humanizeError(e))
                            return@launch
                        }
                    }
                    result.onSuccess { trace ->
                        failures = 0
                        var merged = trace
                        if (!trace.finished || trace.hops.isEmpty()) {
                            val alt = try {
                                repository.traceRouteResult()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                null
                            }
                            if (alt != null && alt.hops.isNotEmpty()) {
                                merged = TracerouteResult(
                                    host = trace.host ?: alt.host,
                                    hops = alt.hops,
                                    finished = trace.finished || alt.finished,
                                    raw = trace.raw
                                )
                            }
                        }
                        partialHops = merged.hops
                        if (merged.finished) {
                            _diagnosisRun.value = DiagnosisRunState.TraceDone(merged)
                            return@launch
                        }
                        _diagnosisRun.value = DiagnosisRunState.Running(
                            kind, host, startedAtMs, merged.hops
                        )
                    }
                }
                _diagnosisRun.value = DiagnosisRunState.TimedOut(kind)
            } catch (e: CancellationException) {
                _diagnosisRun.value = DiagnosisRunState.Cancelled(kind, partialHops)
                throw e
            } catch (e: Exception) {
                _diagnosisRun.value = DiagnosisRunState.Failed(humanizeError(e))
            }
        }
    }

    /** Cancela el sondeo local (el router puede seguir el diagnóstico hasta terminarlo). */
    fun cancelDiagnosis() {
        diagnosisJob?.cancel()
    }

    /**
     * Al salir con un resultado visible, el estado vuelve a
     * Idle (el resultado no se guarda). No toca un sondeo en
     * curso: ese sigue y al volver se ve su avance.
     */
    fun resetDiagnosisRun() {
        if (_diagnosisRun.value !is DiagnosisRunState.Running) {
            _diagnosisRun.value = DiagnosisRunState.Idle
        }
    }

    suspend fun dialUpDial() = repository.dialUpDial()

    suspend fun registerState(): RegisterState = repository.registerState()

    suspend fun currentPlmn(): CurrentPlmn = repository.currentPlmn()

    suspend fun setRegister(mode: String, plmn: String, rat: String): CurrentPlmn? =
        repository.setRegister(mode, plmn, rat)

    suspend fun reconnect() = repository.reconnect()

    /** Interruptor real de datos móviles del router (botón Cobertura). */
    suspend fun setMobileData(enabled: Boolean): Boolean =
        repository.setMobileData(enabled)

    suspend fun discoverNetworks(): Pair<Map<String, Any?>, Map<String, String>> =
        repository.discoverNetworks()

    suspend fun collectDiagnosticsReport(): Map<String, Any?> =
        repository.collectDiagnosticsReport()

    suspend fun checkWhitelist(): WhitelistReport = repository.checkWhitelist()

    /** Ángulo actual del simulador DEMO (null con el router real). */
    fun demoAngleHint(): String? = repository.demoAngleHint?.invoke()
}

class RouterViewModelFactory(
    private val repository: RouterRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RouterViewModel::class.java)) {
            return RouterViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

/** Construye la sesión real o la DEMO (la fuente de datos del repositorio). */
object RouterRepositoryProvider {
    /**
     * Sesión real contra el router (con amarre a su Wi-Fi si aplica).
     * Si el tráfico no se puede amarrar a la Wi-Fi del router, no se
     * intenta la conexión a ciegas: se lanza WifiBindException con el
     * motivo, que Conexión muestra en vez de «El router no responde».
     */
    suspend fun createRealSession(context: Context, ip: String, password: String): RouterSession {
        val appContext = context.applicationContext
        val binder = RouterSocketBinder(appContext)
        val persistence = SharedPreferencesDataOffPersistence(appContext)
        val factory = binder.socketFactoryForHost(ip)
            ?: throw WifiBindException(
                binder.lastBindError
                    ?: "No se pudo usar la Wi-Fi del router. Conéctate a su Wi-Fi y vuelve a intentarlo."
            )
        return RouterSession(
            ip = ip,
            password = password,
            socketFactory = factory,
            dataOffPersistence = persistence,
            wifiBinder = binder
        )
    }

    /** Sesión DEMO (mismo flujo, sin router). */
    fun createDemoSession(): RouterSession {
        val modem = DemoModem()
        return RouterSession(
            ip = "192.168.8.1",
            // La contraseña de la sesión TIENE que ser la del
            // simulador («admin», DemoModem.password): al saltar
            // el paso de la contraseña, applyGuideSettings envía
            // la contraseña de la sesión como currentpassword y
            // el simulador la rechaza con 108002 si no coincide
            // (antes era "" y la Configuración rápida en DEMO
            // fallaba siempre al saltar ese paso).
            password = "admin",
            factory = demoClientFactory(modem)
        )
    }
}
