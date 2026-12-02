package io.github.yaniel375.hua4gmonnueva.service

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import io.github.yaniel375.hua4gmonnueva.data.DefaultTimeoutSeconds
import io.github.yaniel375.hua4gmonnueva.data.DefaultUsername
import io.github.yaniel375.hua4gmonnueva.data.DemoModem
import io.github.yaniel375.hua4gmonnueva.data.ErrorKind
import io.github.yaniel375.hua4gmonnueva.data.MonitorDisconnectAfterFailures
import io.github.yaniel375.hua4gmonnueva.data.MonitorPollIntervalMs
import io.github.yaniel375.hua4gmonnueva.data.MonitorSmsMaxPages
import io.github.yaniel375.hua4gmonnueva.data.MonitorSmsMinAgeMs
import io.github.yaniel375.hua4gmonnueva.data.MonitorSmsPageSize
import io.github.yaniel375.hua4gmonnueva.data.ReconnectReopenAfter
import io.github.yaniel375.hua4gmonnueva.data.RouterClient
import io.github.yaniel375.hua4gmonnueva.data.RouterSocketBinder
import io.github.yaniel375.hua4gmonnueva.data.SmsMessage
import io.github.yaniel375.hua4gmonnueva.data.SmsStore
import io.github.yaniel375.hua4gmonnueva.data.WifiBindException
import io.github.yaniel375.hua4gmonnueva.data.classifyError
import io.github.yaniel375.hua4gmonnueva.data.demoClientFactory
import io.github.yaniel375.hua4gmonnueva.data.huaweiClientFactory
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.parseSmsCount
import io.github.yaniel375.hua4gmonnueva.data.parseSmsList
import io.github.yaniel375.hua4gmonnueva.data.toInt
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Servicio de supervisión en segundo plano (sistema de
 * notificaciones, 2026-12-02; informe de investigación §3).
 *
 * Foreground Service tipo `dataSync` con notificación persistente,
 * arrancado por el usuario desde el centro de notificaciones y
 * parado solo cuando él desactiva la función. Sondea el router cada
 * 30 s con un ciclo ligero — solo `sms/sms-count` +
 * `monitoring/status` (2 GET por ciclo) — y avisa de SMS nuevos y
 * de transiciones de Internet (conectado ↔ caído). WorkManager NO
 * se usa aquí: es solo el vigilante de reinicio de la fase 2 y no
 * forma parte de esta v1.
 *
 * Sesión propia, nunca la del ViewModel: el servicio construye su
 * propio cliente con las mismas piezas que `createRealSession` usa
 * por dentro (su `RouterSocketBinder` con `applicationContext` +
 * `huaweiClientFactory`, que hace initialize + login; en DEMO,
 * `demoClientFactory`). NO se usa `RouterRepositoryProvider.
 * createRealSession` directamente porque devuelve un `RouterSession`
 * y `RouterDataSource` no expone `monitoring/status`: el único
 * camino a la WAN por ahí sería el `fetch()` completo (señal,
 * PLMN, tráfico, celdas), que el informe prohíbe expresamente
 * («Nunca el fetch() completo», «Nada de deviceSignal, traffic,
 * plmn, cell-info»). La sesión sigue siendo propia e independiente
 * de la de la app; solo cambia el envoltorio.
 *
 * Requisito duro (informe §3c): las notificaciones en segundo plano
 * exigen «Guardar contraseña» activo. Sin contraseña guardada el
 * servicio no puede entrar al router tras morir el proceso: en ese
 * caso el login es fatal, se avisa una vez y el servicio se detiene
 * (no reintenta en bucle). Nada de esto se «arregla» inventando
 * nada: si el módem no responde, el servicio reintenta y NO
 * notifica nada falso.
 *
 * Riesgo sin verificar (prueba en vivo N-1, antes de entregar):
 * el login del servicio puede invalidar la sesión de la app
 * (108003 / re-login en bucle) si el router no tolera dos sesiones
 * simultáneas. Si eso pasa, este diseño es inviable y hay que
 * rediseñar (p. ej. sondear solo cuando la app no está en primer
 * plano).
 *
 * Android 15 (informe §3a, N-11): el tope de 6 h/24 h de los FGS
 * `dataSync` solo aplica con targetSdk 35 o superior; esta app
 * tiene targetSdk 34, así que hoy no aplica. El día que se suba el
 * targetSdk habrá que implementar `onTimeout()` y reforzar el
 * vigilante WorkManager.
 *
 * Reglas de aviso (sin duplicados, sin alertas repetidas):
 * - SMS: el primer ciclo solo toma la línea base (foto de
 *   `(phone, date, content)` del `SmsStore`): con 5 SMS sin leer
 *   al activar no llegan 5 avisos de golpe, solo lo que llegue
 *   después. Se avisa solo por mensajes sin leer cuya clave no
 *   estaba en la foto; el `Index` NO se usa como identidad (se
 *   reutiliza tras borrar, documentado en `SmsStore`). En real se
 *   sincroniza el historial tras avisar (así un reinicio no
 *   re-avisa); en DEMO no se sincroniza (misma regla que
 *   `SmsScreen`: sincronizar con la bandeja del simulador borraría
 *   el historial real) y la deduplicación es en memoria.
 * - SMS multipartes: un mensaje con menos de 10 s no se avisa aún
 *   (el ciclo siguiente lo ve completo); el aviso no se pierde:
 *   queda en diferidos y el ciclo siguiente lo reintenta aunque
 *   los contadores ya no suban.
 * - Internet: solo en TRANSICIÓN (conectado → caído, caído →
 *   conectado); mientras siga caído, silencio. `ConnectionStatus`
 *   901 = conectado, 902/903 = desconectado; 900 (conectando) y
 *   cualquier otro valor (904 no existe en el código: no se
 *   inventa) no deciden nada. Si los datos móviles del router
 *   están apagados a mano (`dialup/mobile-dataswitch` == 0), la
 *   caída NO se avisa: apagarlos con el botón Cobertura no es una
 *   caída de la WAN.
 * - «Wi-Fi al módem» ≠ «Internet real»: 901 es contexto PDP
 *   activo en el módem, no que un paquete llegue a Internet. La
 *   sonda de Internet real por el amarre Wi-Fi es trabajo futuro
 *   (N-4); este servicio no finge medirla.
 * - Sin conexión al router: tras 2 ciclos fallidos seguidos se
 *   avisa una sola vez (si el interruptor de desconexión está
 *   activo); al volver, silencio (la persistente ya muestra el
 *   estado). Un fallo aislado no avisa.
 */
class MonitorService : Service() {

    companion object {
        private const val TAG = "MonitorService"

        const val ACTION_START =
            "io.github.yaniel375.hua4gmonnueva.service.MonitorService.START"
        const val ACTION_STOP =
            "io.github.yaniel375.hua4gmonnueva.service.MonitorService.STOP"

        /** Extra del intent de arranque: true = modo DEMO. */
        const val EXTRA_DEMO = "hua4gmon.demo"

        /**
         * Modo con el que se arrancó, persistido para sobrevivir a
         * reinicios del sistema (el `BOOT_COMPLETED` no sabe si la
         * app estaba en DEMO o en real: no hay bandera persistida
         * de modo en `AppSettings`).
         */
        const val KEY_NOTIF_DEMO = "notif_demo"

        /** Fichero de prefs compartido con `AppSettings` y `NotificationPrefs`. */
        private const val PREFS_FILE = "hua4gmonnueva"

        /** Claves exactas (las define `NotificationPrefs`). */
        private const val KEY_MONITOR_ENABLED = "notifications_enabled"
        private const val KEY_NOTIFY_SMS = "notify_sms"
        private const val KEY_NOTIFY_INTERNET = "notify_internet"
        private const val KEY_NOTIFY_DISCONNECT = "notify_disconnect"
        private const val KEY_NOTIFY_SOUND = "notify_sound"
        private const val KEY_NOTIFY_VIBRATION = "notify_vibration"
        private const val KEY_SHOW_SMS_CONTENT = "notify_show_sms_content"
        private const val KEY_LAST_WAN_CONNECTED = "notif_last_wan_connected"
        private const val KEY_LAST_WAN_AT_MS = "notif_last_wan_at_ms"

        /** Claves de credenciales (las define `AppSettings`). */
        private const val KEY_HOST = "host"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null

    private lateinit var prefs: SharedPreferences
    private lateinit var smsStore: SmsStore
    private lateinit var notificationManager: NotificationManager

    /** Cliente propio del servicio (nunca el del ViewModel). */
    private var client: RouterClient? = null

    /** Amarre a la Wi-Fi del router, propio de este cliente. */
    private var wifiBinder: RouterSocketBinder? = null

    private var demoMode: Boolean = false

    /** Primer ciclo con datos: solo línea base, sin avisos. */
    private var baselined: Boolean = false

    private var prevInbox: Int? = null
    private var prevUnread: Int? = null
    private var consecutiveFailures: Int = 0
    private var disconnectNotified: Boolean = false
    private var routerReachable: Boolean = true
    private var lastError: Throwable? = null
    private var lastWanConnected: Boolean? = null
    private var lastWanDataOff: Boolean = false
    private var lastUnread: Int = 0
    private var lastStatusText: String? = null

    /** Claves (phone, date, content) ya vistas al arrancar. */
    private val seenSmsKeys = mutableSetOf<Triple<String, String, String>>()

    /** Claves ya avisadas en esta vida del servicio (cubre DEMO, sin sync). */
    private val notifiedSmsKeys = mutableSetOf<Triple<String, String, String>>()

    /** Claves vistas pero aún demasiado recientes para avisar (anti-parciales). */
    private val deferredSmsKeys = mutableSetOf<Triple<String, String, String>>()

    /** Fecha del módem («yyyy-MM-dd HH:mm:ss»); el bucle es de un solo hilo. */
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        smsStore = SmsStore(this)
        notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        demoMode = prefs.getBoolean(KEY_NOTIF_DEMO, false)
        lastWanConnected = if (prefs.contains(KEY_LAST_WAN_CONNECTED)) {
            prefs.getBoolean(KEY_LAST_WAN_CONNECTED, false)
        } else {
            null
        }
        NotificationHelper.createChannels(this)
        // Antes de cualquier red: el sistema da pocos segundos y si
        // no, mata el servicio (ForegroundServiceDidNotStartInTime).
        startForegroundCompat(
            NotificationHelper.serviceNotification(this, "Iniciando supervisión…")
        )
        monitorJob = scope.launch { runMonitor() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        // Reinicio del sistema con START_STICKY (intent null): si la
        // función ya no está habilitada, no se resucita.
        if (!monitorEnabled()) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent != null && intent.hasExtra(EXTRA_DEMO)) {
            val demo = intent.getBooleanExtra(EXTRA_DEMO, false)
            if (demo != demoMode) {
                // Cambio de modo en caliente (no es el flujo normal:
                // apagar para el servicio y encenderlo crea una
                // instancia nueva): se suelta la sesión y se vuelve
                // a tomar la línea base en el modo nuevo.
                demoMode = demo
                prefs.edit().putBoolean(KEY_NOTIF_DEMO, demo).apply()
                resetCycleState()
            } else {
                prefs.edit().putBoolean(KEY_NOTIF_DEMO, demo).apply()
            }
        }
        if (monitorJob?.isActive != true) {
            monitorJob = scope.launch { runMonitor() }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        monitorJob?.cancel()
        // El cierre de la sesión (logout + liberar el amarre Wi-Fi)
        // es suspend: se lanza sin cancelar (best-effort; el login
        // del router caduca solo y el amarre se libera al morir el
        // proceso) y luego se cancela el ámbito.
        scope.launch {
            withContext(NonCancellable) {
                runCatching { closeClient() }
            }
            scope.cancel()
        }
        super.onDestroy()
    }

    // ---- bucle ----

    private suspend fun runMonitor() {
        while (scope.isActive) {
            if (!monitorEnabled()) {
                stopSelf()
                return
            }
            try {
                // Sonido/vibración: si el usuario los cambió en el
                // centro con el servicio corriendo, los canales de
                // avisos se recrean con lo nuevo (sin esto, el cambio
                // solo valdría tras reiniciar el servicio).
                NotificationHelper.ensureAlertChannels(
                    this, soundEnabled(), vibrationEnabled()
                )
                if (pollOnce()) baselined = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // pollOnce ya clasifica sus fallos; esto solo cubre
                // lo inesperado: no se cae el bucle por ello.
                Log.w(TAG, "Ciclo de supervisión fallido", e)
            }
            delay(MonitorPollIntervalMs)
        }
    }

    /**
     * Un ciclo ligero: `sms/sms-count` + `monitoring/status` (2
     * GET). Solo si los contadores subieron se lee la bandeja.
     * Devuelve true si el ciclo llegó al router.
     */
    private suspend fun pollOnce(): Boolean {
        if (client == null && !openSession()) return false
        val c = client ?: return false
        return try {
            val (inbox, unread) = parseSmsCount(c.smsCount())
            val connection = toInt(c.monitoringStatus()["ConnectionStatus"])
            onCycleSuccess(c, inbox, unread, connection)
            consecutiveFailures = 0
            disconnectNotified = false
            routerReachable = true
            lastError = null
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            lastError = e
            if (classifyError(e) == ErrorKind.LOGIN_FATAL) {
                onLoginFatal(e)
                return false
            }
            val failures = consecutiveFailures + 1
            // Error de sesión, o 2 fallos seguidos (misma política
            // que el repositorio): la próxima vez se vuelve a entrar.
            if (classifyError(e) == ErrorKind.SESSION ||
                failures >= ReconnectReopenAfter
            ) {
                closeClient()
            }
            consecutiveFailures = failures
            onCycleFailed()
            false
        }
    }

    private suspend fun onCycleSuccess(
        client: RouterClient,
        inbox: Int,
        unread: Int,
        connection: Int?
    ) {
        lastUnread = unread
        handleWan(connection, client)
        if (!baselined) {
            // Línea base de SMS: lo que ya había no se avisa.
            seenSmsKeys.addAll(
                smsStore.load()
                    .filter { !it.outgoing }
                    .map { Triple(it.phone, it.date, it.content) }
            )
            prevInbox = inbox
            prevUnread = unread
            updatePersistentNotification()
            return
        }
        if (smsEnabled()) {
            val inboxRose = prevInbox != null &&
                (inbox > prevInbox!! || unread > prevUnread!!)
            val smsOk = if (inboxRose || deferredSmsKeys.isNotEmpty()) {
                checkNewSms(client)
            } else {
                true
            }
            // Si la lectura falló no se actualizan los contadores:
            // el próximo ciclo vuelve a intentarlo en vez de perder
            // el aviso.
            if (smsOk) {
                prevInbox = inbox
                prevUnread = unread
            }
        } else {
            prevInbox = inbox
            prevUnread = unread
        }
        updatePersistentNotification()
    }

    // ---- sesión propia ----

    /**
     * Abre la sesión propia del servicio (login una vez; el bucle
     * la mantiene entre ciclos). Devuelve false si no se pudo
     * entrar: el fallo ya se contó y se reflejó en la persistente.
     */
    private suspend fun openSession(): Boolean {
        closeClient()
        return try {
            if (demoMode) {
                client = demoClientFactory(DemoModem())(
                    "http://192.168.8.1", DefaultUsername, "admin",
                    DefaultTimeoutSeconds, null
                )
            } else {
                val host = prefs.getString(KEY_HOST, "192.168.8.1") ?: "192.168.8.1"
                val username =
                    prefs.getString(KEY_USERNAME, DefaultUsername) ?: DefaultUsername
                val password = prefs.getString(KEY_PASSWORD, "") ?: ""
                val binder = RouterSocketBinder(applicationContext)
                val factory = binder.socketFactoryForHost(host)
                if (factory == null) {
                    throw WifiBindException(
                        binder.lastBindError ?: "No se pudo usar la Wi-Fi del router."
                    )
                }
                wifiBinder = binder
                client = huaweiClientFactory(
                    "http://$host", username, password, DefaultTimeoutSeconds, factory
                )
            }
            lastError = null
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            lastError = e
            closeClient()
            if (classifyError(e) == ErrorKind.LOGIN_FATAL) {
                onLoginFatal(e)
            } else {
                consecutiveFailures++
                onCycleFailed()
            }
            false
        }
    }

    private suspend fun closeClient() {
        val c = client
        client = null
        if (c != null) {
            runCatching { c.close() }
        }
        wifiBinder?.releaseWifiRequest()
        wifiBinder = null
    }

    // ---- SMS ----

    /**
     * Detecta SMS nuevos por diff de `(phone, date, content)`
     * antes/después de leer la bandeja (el `Index` se reutiliza
     * tras borrar y no sirve de identidad). Devuelve false si la
     * bandeja no se pudo leer entera: no se avisa a medias ni se
     * sincroniza con una lista parcial (borraría historial).
     */
    private suspend fun checkNewSms(client: RouterClient): Boolean {
        // Foto ANTES de sincronizar: lo que ya estaba guardado no
        // se avisa aunque el proceso haya muerto y vuelto.
        val photo = smsStore.load()
            .filter { !it.outgoing }
            .map { Triple(it.phone, it.date, it.content) }
            .toSet() + seenSmsKeys + notifiedSmsKeys
        val inbox = readFullBox(client, outgoing = false) ?: return false
        val inboxKeys = inbox.map { Triple(it.phone, it.date, it.content) }.toSet()
        deferredSmsKeys.retainAll(inboxKeys)
        val fresh = inbox.filter { message ->
            !message.isRead &&
                Triple(message.phone, message.date, message.content) !in photo
        }
        for (message in fresh) {
            val key = Triple(message.phone, message.date, message.content)
            if (isTooRecent(message)) {
                // Anti-parciales (N-10): menos de 10 s, el ciclo
                // siguiente lo ve completo. Queda en diferidos para
                // no perderlo aunque los contadores ya no suban.
                deferredSmsKeys += key
                continue
            }
            deferredSmsKeys -= key
            notifiedSmsKeys += key
            seenSmsKeys += key
            notificationManager.notify(
                NotificationHelper.smsNotificationId(message),
                NotificationHelper.smsNotification(
                    this, message, showSmsContent(), soundEnabled(), vibrationEnabled()
                )
            )
        }
        // En DEMO no se sincroniza (misma regla que SmsScreen):
        // la bandeja del simulador no es el historial real.
        if (demoMode) return true
        val outbox = readFullBox(client, outgoing = true) ?: return false
        // Los demasiado recientes no entran en el sync: si el
        // parcial entrara en el historial, el completo que llega
        // después ya estaría «visto» y no se avisaría.
        val syncInbox = inbox.filter { message ->
            !isTooRecent(message) ||
                Triple(message.phone, message.date, message.content) in photo
        }
        return runCatching { smsStore.sync(syncInbox, outbox) }.isSuccess
    }

    /** Lee un buzón completo, página a página (20 por página, como `SmsScreen`). */
    private suspend fun readFullBox(
        client: RouterClient,
        outgoing: Boolean
    ): List<SmsMessage>? {
        return try {
            val all = mutableListOf<SmsMessage>()
            var page = 1
            var lastFirstIndex: Int? = null
            while (page <= MonitorSmsMaxPages) {
                val chunk = if (outgoing) {
                    parseSmsList(client.smsListSent(page, MonitorSmsPageSize))
                } else {
                    parseSmsList(client.smsList(page, MonitorSmsPageSize))
                }
                // Si la página no avanza (en DEMO `smsList` ignora
                // la paginación y devuelve la lista entera: con más
                // de 20 SMS se repetiría la misma página), se para:
                // si no, los mensajes se duplicarían en la lista.
                val firstIndex = chunk.firstOrNull()?.index
                if (firstIndex != null && firstIndex == lastFirstIndex) break
                lastFirstIndex = firstIndex
                all += chunk
                if (chunk.size < MonitorSmsPageSize) break
                page++
            }
            all
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Un SMS con menos de 10 s no se avisa aún (misma espera que
     * la librería para los multipartes). Si la fecha es futura o no
     * se entiende (reloj del módem distinto al del teléfono), no se
     * difiere: nunca se bloquea un aviso por eso.
     */
    private fun isTooRecent(message: SmsMessage): Boolean {
        val at = try {
            dateFormat.parse(message.date)?.time ?: return false
        } catch (_: Exception) {
            return false
        }
        val ageMs = System.currentTimeMillis() - at
        return ageMs in 0 until MonitorSmsMinAgeMs
    }

    // ---- WAN / Internet ----

    /**
     * Transiciones WAN: solo se avisa al cambiar (conectado ↔
     * caído). 901 = conectado, 902/903 = desconectado; 900
     * (conectando) y cualquier otro valor no deciden nada. Sin
     * valor previo, el estado actual es la línea base (sin avisar).
     */
    private suspend fun handleWan(connection: Int?, client: RouterClient) {
        val wanConnected: Boolean? = when (connection) {
            901 -> true
            902, 903 -> false
            else -> null
        }
        if (wanConnected == null) return
        val was = lastWanConnected
        if (was == null) {
            lastWanConnected = wanConnected
            persistLastWan(wanConnected)
            return
        }
        if (was == wanConnected) {
            if (wanConnected) lastWanDataOff = false
            return
        }
        if (wanConnected) {
            lastWanDataOff = false
            lastWanConnected = true
            persistLastWan(true)
            if (internetEnabled()) {
                notificationManager.notify(
                    NotificationHelper.NOTIFICATION_ID_INTERNET,
                    NotificationHelper.internetNotification(this, true, soundEnabled())
                )
            }
            return
        }
        // Caída aparente: ¿datos apagados a mano con el botón
        // Cobertura? Eso no es una caída de la WAN: no se avisa y
        // no se toca el último estado (al reencenderlos no llega un
        // «de vuelta» falso).
        if (isDataSwitchOff(client)) {
            lastWanDataOff = true
            return
        }
        lastWanDataOff = false
        lastWanConnected = false
        persistLastWan(false)
        if (internetEnabled()) {
            notificationManager.notify(
                NotificationHelper.NOTIFICATION_ID_INTERNET,
                NotificationHelper.internetNotification(this, false, soundEnabled())
            )
        }
    }

    /**
     * ¿Están apagados los datos móviles del router a mano?
     * (`dialup/mobile-dataswitch` == 0). Es un GET extra, solo en
     * caídas aparentes: el ciclo normal sigue siendo 2 GET. Si no
     * se puede leer, no se supone apagado: se avisa.
     */
    private suspend fun isDataSwitchOff(client: RouterClient): Boolean {
        return try {
            toInt(client.mobileDataswitch()["dataswitch"]) == 0
        } catch (_: Exception) {
            false
        }
    }

    private fun persistLastWan(connected: Boolean) {
        prefs.edit()
            .putBoolean(KEY_LAST_WAN_CONNECTED, connected)
            .putLong(KEY_LAST_WAN_AT_MS, System.currentTimeMillis())
            .apply()
    }

    // ---- fallos ----

    private fun onCycleFailed() {
        routerReachable = false
        updatePersistentNotification()
        if (consecutiveFailures >= MonitorDisconnectAfterFailures &&
            !disconnectNotified && disconnectEnabled()
        ) {
            disconnectNotified = true
            notificationManager.notify(
                NotificationHelper.NOTIFICATION_ID_DISCONNECT,
                NotificationHelper.disconnectNotification(this, soundEnabled())
            )
        }
    }

    /**
     * Login fatal (108001/108002/108003/108006/108007/115002): se
     * avisa UNA vez, se apaga la función y se para el servicio.
     * No se reintenta en bucle. Es el requisito duro del informe:
     * sin «Guardar contraseña» activo no hay forma de entrar al
     * router tras morir el proceso.
     */
    private fun onLoginFatal(e: Exception) {
        notificationManager.notify(
            NotificationHelper.NOTIFICATION_ID_LOGIN,
            NotificationHelper.loginFailedNotification(
                this, humanizeError(e), soundEnabled()
            )
        )
        prefs.edit().putBoolean(KEY_MONITOR_ENABLED, false).apply()
        stopSelf()
    }

    // ---- persistente ----

    /** La persistente dice el estado real conocido; solo se repone si cambió el texto. */
    private fun updatePersistentNotification() {
        val prefix = if (demoMode) "DEMO · " else ""
        val text = when {
            !routerReachable -> prefix + if (lastError is WifiBindException) {
                "Sin Wi-Fi al router"
            } else {
                "Sin conexión al router"
            }
            lastWanDataOff -> prefix + "Datos móviles apagados · $lastUnread SMS sin leer"
            lastWanConnected == false -> prefix + "Internet caído · $lastUnread SMS sin leer"
            lastWanConnected == true -> prefix + "Conectado · $lastUnread SMS sin leer"
            else -> prefix + "Supervisando · $lastUnread SMS sin leer"
        }
        if (text == lastStatusText) return
        lastStatusText = text
        notificationManager.notify(
            NotificationHelper.NOTIFICATION_ID_SERVICE,
            NotificationHelper.serviceNotification(this, text)
        )
    }

    private fun startForegroundCompat(notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NotificationHelper.NOTIFICATION_ID_SERVICE,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NotificationHelper.NOTIFICATION_ID_SERVICE, notification)
        }
    }

    private fun resetCycleState() {
        // Se llama desde onStartCommand (hilo principal): el cierre
        // de la sesión vieja es suspend, así que se lanza aparte y
        // el bucle abre la nueva al ver que no hay cliente.
        val oldClient = client
        client = null
        wifiBinder?.releaseWifiRequest()
        wifiBinder = null
        if (oldClient != null) {
            scope.launch { runCatching { oldClient.close() } }
        }
        baselined = false
        prevInbox = null
        prevUnread = null
        consecutiveFailures = 0
        disconnectNotified = false
        routerReachable = true
        lastError = null
        lastWanConnected = null
        lastWanDataOff = false
        lastUnread = 0
        lastStatusText = null
        seenSmsKeys.clear()
        notifiedSmsKeys.clear()
        deferredSmsKeys.clear()
    }

    // ---- preferencias (claves EXACTAS que define `NotificationPrefs`) ----

    private fun monitorEnabled(): Boolean =
        prefs.getBoolean(KEY_MONITOR_ENABLED, false)

    private fun smsEnabled(): Boolean =
        prefs.getBoolean(KEY_NOTIFY_SMS, true)

    private fun internetEnabled(): Boolean =
        prefs.getBoolean(KEY_NOTIFY_INTERNET, true)

    private fun disconnectEnabled(): Boolean =
        prefs.getBoolean(KEY_NOTIFY_DISCONNECT, true)

    private fun soundEnabled(): Boolean =
        prefs.getBoolean(KEY_NOTIFY_SOUND, true)

    private fun vibrationEnabled(): Boolean =
        prefs.getBoolean(KEY_NOTIFY_VIBRATION, true)

    private fun showSmsContent(): Boolean =
        prefs.getBoolean(KEY_SHOW_SMS_CONTENT, true)
}
