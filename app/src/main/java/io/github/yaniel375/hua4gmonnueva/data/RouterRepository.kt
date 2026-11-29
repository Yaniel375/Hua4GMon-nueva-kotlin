package io.github.yaniel375.hua4gmonnueva.data

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
    private val dataSource: RouterDataSource,
    private val pollIntervalSeconds: () -> Double = { PollIntervalSeconds },
    private val autoReconnect: Boolean = true,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    /** Solo en DEMO: ángulo actual del simulador. */
    val demoAngleHint: (() -> String)? = null
) {
    private val _snapshot = MutableStateFlow<Snapshot?>(null)
    val snapshot: StateFlow<Snapshot?> = _snapshot.asStateFlow()

    private val _status = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)
    val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    private val _deviceInfo = MutableStateFlow<Map<String, Any?>?>(null)
    val deviceInfo: StateFlow<Map<String, Any?>?> = _deviceInfo.asStateFlow()

    /** Historial, tendencias y mejores celdas (core/state.py). */
    val signalState = SignalState()

    /** Escáner de celdas (core/scanner.py). */
    val survey = Survey()

    /** Bandas que soporta el módem (para el panel de Band Lock). */
    val supportedBands: List<Int> get() = dataSource.supportedBands

    /** Ajustes originales leídos al conectar (para «Restaurar»). */
    val originalNetMode: NetModeSettings? get() = dataSource.originalNetMode

    private var job: Job? = null
    private val paused = MutableStateFlow(false)

    val isRunning: Boolean get() = job?.isActive == true

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch { runLoop() }
    }

    fun stop() {
        job?.cancel()
        job = null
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
        var fatal: Throwable? = null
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
                } catch (e: Exception) {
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
            _status.value = ConnectionStatus.Connected
            fatal = pollLoop()
            if (fatal != null) _status.value = ConnectionStatus.Fatal(fatal)
        } finally {
            // El cierre de sesión también se hace aquí, así que stop()
            // nunca bloquea la interfaz. El estado Fatal se conserva:
            // la UI lo muestra hasta la próxima conexión.
            runCatching { dataSource.close() }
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
            } catch (e: Exception) {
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
                    } catch (e2: CancellationException) {
                        throw e2
                    } catch (e2: Exception) {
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
                signalState.ingest(snap, System.nanoTime() / 1_000_000_000.0)
                if (dataSource.surveyEnabled) {
                    survey.observe(snap)
                    val surveyCells = raw["_survey_cells"]
                    if (surveyCells != null) survey.acceptCells(surveyCells)
                    @Suppress("UNCHECKED_CAST")
                    val extra = raw["_extra_cells"] as? Map<String, Any?>
                    extra?.forEach { (endpoint, data) ->
                        survey.acceptCells(data, endpoint)
                    }
                }
                _snapshot.value = snap
            } catch (_: Exception) {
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

    suspend fun reattach(pauseSeconds: Double = 3.0): Boolean =
        dataSource.reattach(pauseSeconds)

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

/** ViewModel base que consumen las pantallas (Fase 2). */
class RouterViewModel(private val repository: RouterRepository) : ViewModel() {
    val snapshot: StateFlow<Snapshot?> = repository.snapshot
    val status: StateFlow<ConnectionStatus> = repository.status
    val deviceInfo: StateFlow<Map<String, Any?>?> = repository.deviceInfo
    val signalState: SignalState = repository.signalState
    val survey: Survey = repository.survey
    val supportedBands: List<Int> get() = repository.supportedBands
    val hasOriginalNetMode: Boolean get() = repository.originalNetMode != null

    fun connect() = repository.start()
    fun disconnect() = repository.stop()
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
    suspend fun reattach(pauseSeconds: Double = 3.0): Boolean =
        repository.reattach(pauseSeconds)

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

/** Construye el repositorio real o el DEMO. */
object RouterRepositoryProvider {
    /** Sesión real contra el router (con amarre a su Wi-Fi si aplica). */
    fun createReal(context: Context, ip: String, password: String): RouterRepository {
        val appContext = context.applicationContext
        val binder = RouterSocketBinder(appContext)
        val persistence = SharedPreferencesDataOffPersistence(appContext)
        val session = RouterSession(
            ip = ip,
            password = password,
            socketFactory = binder.socketFactory(ip),
            dataOffPersistence = persistence
        )
        return RouterRepository(session)
    }

    /** Sesión DEMO (mismo flujo, sin router). */
    fun createDemo(): RouterRepository {
        val modem = DemoModem()
        val session = RouterSession(
            ip = "192.168.8.1",
            password = "",
            factory = demoClientFactory(modem)
        )
        return RouterRepository(session, demoAngleHint = { demoAngleHint(modem) })
    }
}
