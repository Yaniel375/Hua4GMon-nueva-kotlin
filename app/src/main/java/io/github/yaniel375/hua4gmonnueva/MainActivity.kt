package io.github.yaniel375.hua4gmonnueva

import android.Manifest
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.yaniel375.hua4gmonnueva.data.ConnectionStatus
import io.github.yaniel375.hua4gmonnueva.data.RouterRepository
import io.github.yaniel375.hua4gmonnueva.data.RouterRepositoryProvider
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModelFactory
import io.github.yaniel375.hua4gmonnueva.data.SmsStore
import io.github.yaniel375.hua4gmonnueva.service.MonitorService
import io.github.yaniel375.hua4gmonnueva.service.NotificationHelper
import io.github.yaniel375.hua4gmonnueva.ui.AppSettings
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockUiState
import io.github.yaniel375.hua4gmonnueva.ui.components.BottomBarVariant
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalEnterKey
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.PillBottomBar
import io.github.yaniel375.hua4gmonnueva.ui.components.ToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ToastHostState
import io.github.yaniel375.hua4gmonnueva.ui.navigation.NavDestination
import io.github.yaniel375.hua4gmonnueva.ui.screens.ApnScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.BandsScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.ConnectionScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.DhcpScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.DiagnosisScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.DialUpScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.HomeScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.InfoScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.MacFilterScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.MenuScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.PinScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.NetworkScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.NotificationsScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.QuickSetupScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.SecurityScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.SignalScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.SmsScreen
import io.github.yaniel375.hua4gmonnueva.ui.screens.WifiScreen
import io.github.yaniel375.hua4gmonnueva.ui.theme.BottomBarOffset
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Hua4GMonTheme
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceScreenMargin
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec
import io.github.yaniel375.hua4gmonnueva.ui.theme.rememberReducedMotion
import java.io.File
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    companion object {
        private var crashHandlerInstalled = false
        private var savedDefaultHandler: Thread.UncaughtExceptionHandler? = null
    }

    lateinit var settings: AppSettings
        private set

    /** Historial SMS persistente (sms-history.json en el teléfono). */
    lateinit var smsStore: SmsStore
        private set

    /**
     * Estado del panel de Band Lock, compartido entre Red y Bandas
     * (decisión explícita, Etapa 4): en la vista viva, Red y Bandas
     * tienen cada una su propio juego de interruptores, pero hay un
     * solo router y una sola configuración; compartir el estado hace
     * que el hero de Inicio, Red y Bandas siempre digan lo mismo y
     * que aplicar desde Bandas se refleje en Red sin relectura.
     */
    val bandLockState = BandLockUiState()

    var currentViewModel: RouterViewModel? by mutableStateOf(null)
        private set
    var isDemo: Boolean by mutableStateOf(true)
        private set

    /**
     * Contraseña nueva tras cambiarla en el Menú (M-M8): prellena el
     * campo de Conexión una sola vez, se guarde o no (la guardada
     * solo si «Guardar contraseña» está activo). Se consume con
     * [consumePasswordPrefill] al entrar en Conexión.
     */
    var passwordPrefill: String? by mutableStateOf(null)
        private set

    /** Devuelve la contraseña prellenada y la borra (un solo uso). */
    fun consumePasswordPrefill(): String? {
        val prefill = passwordPrefill
        passwordPrefill = null
        return prefill
    }

    /**
     * Destino pendiente del deep link de una notificación (patrón
     * `passwordPrefill`, informe §3d): el toque en un aviso de SMS
     * trae el extra `hua4gmon.destination = "sms"`. Si el ViewModel
     * ya está conectado se navega directo; si no, se guarda aquí y
     * se consume en `ConnectionScreen.onConnected` (que si hay
     * pendiente navega a SMS en vez de a Inicio).
     */
    var pendingDestination: String? by mutableStateOf(null)
        private set

    /** Devuelve el destino pendiente y lo borra (un solo uso). */
    fun consumePendingDestination(): String? {
        val destination = pendingDestination
        pendingDestination = null
        return destination
    }

    /**
     * NavController raíz, asignado por `Hua4GMonApp` al componer:
     * `onNewIntent` lo necesita para navegar a SMS cuando la app
     * ya está abierta y conectada.
     */
    var rootNavController: NavController? = null

    /**
     * Permiso de notificaciones (API 33+): se pide al activar la
     * supervisión. Sin él, el servicio corre pero los avisos no se
     * ven; el centro de notificaciones lo dice (N-8) en vez de
     * fingir que funcionan.
     */
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Sin acción: el centro relee el permiso al entrar y muestra
        // el motivo si sigue denegado.
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) return
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    /**
     * Arranca o para el servicio de supervisión (gancho del centro
     * de notificaciones: la pantalla ya guardó la preferencia
     * antes de llamar). El modo (DEMO o real) viaja en el intent;
     * el servicio lo persiste para sobrevivir a reinicios.
     */
    fun setMonitorEnabled(enabled: Boolean) {
        if (enabled) {
            requestNotificationPermissionIfNeeded()
            val intent = Intent(this, MonitorService::class.java).apply {
                action = MonitorService.ACTION_START
                putExtra(MonitorService.EXTRA_DEMO, isDemo)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        } else {
            stopService(Intent(this, MonitorService::class.java))
        }
    }

    /** Lee el destino del deep link de una notificación (si lo trae). */
    private fun handleNotificationIntent(intent: Intent?) {
        val destination = intent?.getStringExtra(NotificationHelper.EXTRA_DESTINATION)
            ?: return
        if (destination != NotificationHelper.DESTINATION_SMS) return
        val connected = currentViewModel?.status?.value == ConnectionStatus.Connected
        val nav = rootNavController
        if (connected && nav != null) {
            nav.navigate(NavDestination.Sms.route) { launchSingleTop = true }
        } else {
            // Sin conectar (o sin NavController todavía): queda
            // pendiente hasta conectar (o hasta el próximo onResume).
            pendingDestination = destination
        }
    }

    /** Si hay destino pendiente y ya se puede navegar, se navega (un solo uso). */
    private fun consumePendingDestinationIfReady() {
        if (pendingDestination != NotificationHelper.DESTINATION_SMS) return
        if (currentViewModel?.status?.value != ConnectionStatus.Connected) return
        val nav = rootNavController ?: return
        pendingDestination = null
        nav.navigate(NavDestination.Sms.route) { launchSingleTop = true }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installCrashHandler()
        showSavedCrashIfAny()
        settings = AppSettings(this)
        smsStore = SmsStore(this)
        // Canales de notificación (los crea también el servicio en
        // su onCreate): existen antes de que el usuario toque nada.
        NotificationHelper.createChannels(this)
        // Si la app se abrió desde una notificación, el intent trae
        // el destino: queda pendiente hasta conectar.
        handleNotificationIntent(intent)
        // Sin sesión al arrancar: primero sale Conexión para elegir
        // el router real o el modo DEMO; nada entra solo en DEMO.
        isDemo = false
        // Pantalla encendida mientras se usa la app (Fase 2 de la auditoría).
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // Un solo ViewModel para toda la vida de la actividad: las
        // pantallas observan siempre el mismo. El NavHost recuerda
        // el primer grafo y un ViewModel nuevo nunca les llegaba,
        // así que Conectar no navegaba nunca a Inicio.
        currentViewModel = ViewModelProvider(
            this,
            RouterViewModelFactory(
                RouterRepository(RouterRepositoryProvider.createDemoSession())
            )
        ).get(RouterViewModel::class.java)
        enableEdgeToEdge()
        setContent {
            Hua4GMonTheme {
                Hua4GMonApp(activity = this)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        currentViewModel?.pausePolling()
    }

    override fun onResume() {
        super.onResume()
        currentViewModel?.resumePolling()
        // El toque en una notificación que llegó antes de que la
        // composición terminara queda pendiente: si ya se puede
        // navegar, se navega ahora.
        consumePendingDestinationIfReady()
    }

    /**
     * Si la app se cierra por un error, guarda el error en un
     * archivo para enseñarlo al abrirla de nuevo.
     */
    private fun installCrashHandler() {
        if (crashHandlerInstalled) return
        crashHandlerInstalled = true
        savedDefaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                openFileOutput("crash.log", Context.MODE_PRIVATE).use {
                    it.write(Log.getStackTraceString(error).toByteArray())
                }
            } catch (_: Exception) {
                // No se pudo guardar: se sigue con el cierre normal.
            }
            savedDefaultHandler?.uncaughtException(thread, error)
        }
    }

    /** Muestra el error guardado del cierre anterior, con botón Copiar. */
    private fun showSavedCrashIfAny() {
        val file = File(filesDir, "crash.log")
        if (!file.exists()) return
        val trace = runCatching { file.readText() }.getOrNull() ?: return
        // Borrarlo al leerlo: si no, el diálogo saldría en cada arranque.
        file.delete()
        // Diálogo nativo con el tema oscuro de la app (superficie
        // opaca #0B100E, acento esmeralda): es el único diálogo fuera
        // del sistema de hojas Compose y hereda el mismo acabado.
        AlertDialog.Builder(ContextThemeWrapper(this, R.style.Theme_Hua4GMon_Dialog))
            .setTitle("La app se cerró: error guardado")
            .setMessage(trace)
            .setPositiveButton("Copiar") { _, _ ->
                val clipboard =
                    getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(
                    ClipData.newPlainText("Error Hua4GMon", trace)
                )
                file.delete()
            }
            .setNegativeButton("Cerrar") { _, _ -> file.delete() }
            .setCancelable(false)
            .show()
    }

    /** Conectar al router real con host y contraseña. */
    fun connectReal(host: String, username: String, password: String, remember: Boolean) {
        settings.saveCredentials(host, username, password, remember)
        isDemo = false
        // La creación de la sesión pide la red Wi-Fi al sistema
        // (puede esperar unos segundos): fuera del hilo principal.
        lifecycleScope.launch {
            try {
                val session = RouterRepositoryProvider.createRealSession(
                    this@MainActivity, host, password
                )
                currentViewModel?.swapDataSource(session)
            } catch (e: Exception) {
                // No se pudo ni construir la sesión: se muestra el
                // error en Conexión en vez de cerrar la app.
                currentViewModel?.setFatal(e)
                return@launch
            }
            currentViewModel?.connect()
        }
    }

    /**
     * Tras cambiar la contraseña en el Menú, el campo de Conexión
     * queda con la nueva SIEMPRE (vista viva, JS :2612-2616): se
     * guarda en [passwordPrefill] para un solo uso. La guardada
     * persistente solo se actualiza si el usuario la tenía guardada
     * («Guardar contraseña» en Conexión); si no, la próxima vez el
     * campo arranca con la nueva prellenada pero sin guardarla.
     */
    fun updateStoredPassword(newPassword: String) {
        passwordPrefill = newPassword
        if (settings.remember) {
            settings.updatePassword(newPassword)
        }
    }

    /**
     * Tras cambiar la IP LAN del router en DHCP, Conexión queda
     * con la IP nueva prellenada (patrón Quick Setup con la
     * contraseña, [updateStoredPassword]): la sesión actual
     * apunta a la IP vieja y hay que volver a entrar con la
     * nueva. No toca usuario ni contraseña.
     */
    fun updateStoredHost(newHost: String) {
        settings.updateHost(newHost)
    }

    /** Usar el modo DEMO (datos simulados, sin router). */
    fun connectDemo() {
        isDemo = true
        currentViewModel?.swapDataSource(RouterRepositoryProvider.createDemoSession())
        currentViewModel?.connect()
    }

    /** Desconectar y limpiar el estado del panel de Band Lock. */
    fun disconnect() {
        currentViewModel?.disconnect()
        bandLockState.reset()
        isDemo = false
    }
}

@Composable
fun Hua4GMonApp(activity: MainActivity) {
    val navController = rememberNavController()
    DisposableEffect(navController) {
        // El onNewIntent de la actividad navega a SMS cuando la app
        // ya está abierta: necesita el NavController raíz.
        activity.rootNavController = navController
        onDispose { activity.rootNavController = null }
    }
    // Animaciones (Etapa 3, vista viva): movimiento reducido se lee
    // una sola vez al arrancar; el estado del toast es único para
    // toda la app; enterKey se incrementa en cada cambio de destino
    // y dispara de nuevo la entrada escalonada de cada pantalla
    // (la vista la repite en cada entrada; al volver del segundo
    // plano NO se re-anima, por eso no se usa ON_RESUME).
    val reduced = rememberReducedMotion()
    val toastHostState = remember { ToastHostState() }
    var enterKey by remember { mutableIntStateOf(0) }
    DisposableEffect(navController) {
        // C-A04 (auditoría integral, G-P13 confirmado): al
        // registrarse, `addOnDestinationChangedListener` envía el
        // destino actual de inmediato y ese envío incrementaba
        // `enterKey`, reiniciando la entrada escalonada de
        // Conexión nada más arrancar. Se ignora solo esa primera
        // emisión; los cambios de destino reales siguen
        // incrementando `enterKey`.
        var firstEvent = true
        val listener = object : NavController.OnDestinationChangedListener {
            override fun onDestinationChanged(
                controller: NavController,
                destination: androidx.navigation.NavDestination,
                arguments: Bundle?
            ) {
                if (firstEvent) {
                    firstEvent = false
                    return
                }
                enterKey++
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = NavDestination.fromRoute(backStackEntry?.destination?.route)
    // Barra del grupo Inicio (Inicio, Bandas, Señal, Red, Menú) para
    // Inicio/Bandas/SMS; principal para el resto. En Bandas el
    // activo es Bandas (icono en esmeralda, sin texto); en SMS
    // ningún ítem queda activo (no es ítem de ninguna barra).
    val barVariant = if (current == NavDestination.Home ||
        current == NavDestination.Bands || current == NavDestination.Sms
    ) BottomBarVariant.HomeGroup else BottomBarVariant.Main
    // Wi-Fi, Filtro MAC, APN, Configuración rápida, Conexión
    // móvil, DHCP, Seguridad, Diagnóstico y Notificaciones no son ítem de ninguna barra (como SMS): ningún ítem queda activo.
    val barCurrent: NavDestination? =
        if (current == NavDestination.Sms || current == NavDestination.Wifi ||
            current == NavDestination.MacFilter || current == NavDestination.Apn ||
            current == NavDestination.QuickSetup || current == NavDestination.DialUp ||
            current == NavDestination.Dhcp || current == NavDestination.Security ||
            current == NavDestination.Diagnosis ||
            current == NavDestination.Notifications
        ) null else current
    // Conexión no tiene barra inferior, igual que en la app Python.
    val showBar = current != NavDestination.Connection
    val viewModel = activity.currentViewModel
    // Desconectar (también al apagar el interruptor «Modo demo»,
    // al cambiar la contraseña sin reconexión y al restaurar):
    // vuelve a Conexión con solo el aviso (toast); la vista no
    // muestra ningún texto fijo en Conexión (C-M8).
    val doDisconnect = { notice: String ->
        activity.disconnect()
        toastHostState.show(notice)
        navController.navigate(NavDestination.Connection.route) {
            popUpTo(NavDestination.Home.route) { inclusive = true }
            launchSingleTop = true
        }
    }

    // Copia de seguridad (Diagnóstico): el selector del sistema
    // (SAF) para guardar nvram.bak. El launcher vive aquí, no en
    // la pantalla: la pantalla solo pide guardar y recibe si se
    // guardó o si el usuario canceló el selector.
    var pendingBackupBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingBackupResult by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val onResult = pendingBackupResult
        val bytes = pendingBackupBytes
        pendingBackupBytes = null
        pendingBackupResult = null
        if (uri == null || bytes == null) {
            onResult?.invoke(false)
            return@rememberLauncherForActivityResult
        }
        val saved = try {
            val stream = activity.contentResolver.openOutputStream(uri)
            if (stream == null) {
                false
            } else {
                stream.use { it.write(bytes) }
                true
            }
        } catch (_: Exception) {
            false
        }
        onResult?.invoke(saved)
    }

    // Botón atrás de Android (Fase 2 de la auditoría): en Inicio y
    // Conexión sale de la app; en el resto vuelve atrás.
    BackHandler(enabled = current != NavDestination.Home && current != NavDestination.Connection) {
        navController.popBackStack()
    }

    // Al arrancar siempre sale Conexión (inicio de sesión): nunca
    // se entra directo en DEMO ni en la última pantalla.
    val startDestination = NavDestination.Connection

    CompositionLocalProvider(
        LocalReducedMotion provides reduced,
        LocalToastHost provides toastHostState,
        LocalEnterKey provides enterKey
    ) {
    // Fondo global de la app (2026-12-01): la imagen
    // `R.drawable.app_background` se carga UNA sola vez aquí, detrás
    // del NavHost, y cubre toda la ventana (ContentScale.Crop); las
    // pantallas son transparentes y la heredan sin duplicar código.
    // `painterResource` recuerda el painter internamente, así que no
    // se recarga por pantalla ni al navegar. El `statusBarsPadding`
    // pasó del Box al NavHost: si quedara en el Box, la imagen no
    // cubriría la zona de la barra de estado.
    val backgroundPainter = painterResource(R.drawable.app_background)
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = backgroundPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (viewModel != null) {
            NavHost(
                navController = navController,
                startDestination = startDestination.route,
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                // Cambio de pantalla de la vista viva: solo fundido
                // de opacidad en .28s al entrar; al salir,
                // instantáneo (display:none). Con movimiento
                // reducido, instantáneo en ambos sentidos.
                enterTransition = { fadeIn(motionSpec(UiMs, CssEase, reduced)) },
                exitTransition = { fadeOut(snap()) },
                popEnterTransition = { fadeIn(motionSpec(UiMs, CssEase, reduced)) },
                popExitTransition = { fadeOut(snap()) }
            ) {
                composable(NavDestination.Home.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onNavigateToBands = {
                            navController.navigate(NavDestination.Bands.route) { launchSingleTop = true }
                        },
                        onNavigateToSms = {
                            navController.navigate(NavDestination.Sms.route) { launchSingleTop = true }
                        }
                    )
                }
                composable(NavDestination.Signal.route) {
                    SignalScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo
                    )
                }
                composable(NavDestination.Info.route) {
                    InfoScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo
                    )
                }
                composable(NavDestination.Network.route) {
                    NetworkScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        bandLockState = activity.bandLockState
                    )
                }
                composable(NavDestination.Menu.route) {
                    MenuScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        host = activity.settings.host,
                        onDemoChange = { demo ->
                            if (demo) {
                                activity.connectDemo()
                            } else {
                                doDisconnect("Sesión cerrada · inicia sesión de nuevo")
                            }
                        },
                        onDisconnect = {
                            doDisconnect("Sesión cerrada · inicia sesión de nuevo")
                        },
                        onNavigateToWifi = {
                            navController.navigate(NavDestination.Wifi.route) { launchSingleTop = true }
                        },
                        onNavigateToMacFilter = {
                            navController.navigate(NavDestination.MacFilter.route) { launchSingleTop = true }
                        },
                        onNavigateToApn = {
                            navController.navigate(NavDestination.Apn.route) { launchSingleTop = true }
                        },
                        onNavigateToQuickSetup = {
                            navController.navigate(NavDestination.QuickSetup.route) { launchSingleTop = true }
                        },
                        onNavigateToPin = {
                            navController.navigate(NavDestination.Pin.route) { launchSingleTop = true }
                        },
                        onNavigateToDialUp = {
                            navController.navigate(NavDestination.DialUp.route) { launchSingleTop = true }
                        },
                        onNavigateToDhcp = {
                            navController.navigate(NavDestination.Dhcp.route) { launchSingleTop = true }
                        },
                        onNavigateToSecurity = {
                            navController.navigate(NavDestination.Security.route) { launchSingleTop = true }
                        },
                        onNavigateToDiagnosis = {
                            navController.navigate(NavDestination.Diagnosis.route) { launchSingleTop = true }
                        },
                        onNavigateToNotifications = {
                            navController.navigate(NavDestination.Notifications.route) { launchSingleTop = true }
                        },
                        onRestored = {
                            doDisconnect(
                                "El router se está restaurando · " +
                                    "vuelve a configurarlo y reconecta"
                            )
                        }
                    )
                }
                composable(NavDestination.Wifi.route) {
                    WifiScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(NavDestination.MacFilter.route) {
                    MacFilterScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(NavDestination.Apn.route) {
                    ApnScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(NavDestination.QuickSetup.route) {
                    QuickSetupScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() },
                        onPasswordChanged = { newPassword, reconnected ->
                            activity.updateStoredPassword(newPassword)
                            if (!reconnected) {
                                doDisconnect("Contraseña cambiada · inicia sesión de nuevo")
                            }
                        }
                    )
                }
                composable(NavDestination.Pin.route) {
                    PinScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(NavDestination.DialUp.route) {
                    DialUpScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() },
                        onNavigateToApn = {
                            navController.navigate(NavDestination.Apn.route) { launchSingleTop = true }
                        },
                        onNavigateToPin = {
                            navController.navigate(NavDestination.Pin.route) { launchSingleTop = true }
                        },
                        onNavigateToDhcp = {
                            navController.navigate(NavDestination.Dhcp.route) { launchSingleTop = true }
                        }
                    )
                }
                composable(NavDestination.Dhcp.route) {
                    DhcpScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() },
                        onIpChanged = { newIp ->
                            // La IP cambió: la sesión actual apunta
                            // a la IP vieja, así que se desconecta
                            // y Conexión arranca con la IP nueva
                            // prellenada (patrón Quick Setup).
                            activity.updateStoredHost(newIp)
                            doDisconnect(
                                "La IP del router cambió a $newIp · " +
                                    "conéctate de nuevo con la IP nueva"
                            )
                        }
                    )
                }
                composable(NavDestination.Security.route) {
                    SecurityScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() },
                        onNavigateToMacFilter = {
                            navController.navigate(NavDestination.MacFilter.route) { launchSingleTop = true }
                        }
                    )
                }
                composable(NavDestination.Diagnosis.route) {
                    DiagnosisScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() },
                        onSaveBackup = { fileName, bytes, onResult ->
                            pendingBackupBytes = bytes
                            pendingBackupResult = onResult
                            backupLauncher.launch(fileName)
                        }
                    )
                }
                composable(NavDestination.Notifications.route) {
                    NotificationsScreen(
                        isDemo = activity.isDemo,
                        onBack = { navController.popBackStack() },
                        onMonitorEnabledChange = { enabled ->
                            activity.setMonitorEnabled(enabled)
                        }
                    )
                }
                composable(NavDestination.Bands.route) {
                    BandsScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        bandLockState = activity.bandLockState,
                        onBack = { navController.popBackStack() },
                        onApplied = {
                            navController.popBackStack()
                        }
                    )
                }
                composable(NavDestination.Sms.route) {
                    SmsScreen(
                        viewModel = viewModel,
                        isDemo = activity.isDemo,
                        smsStore = activity.smsStore,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(NavDestination.Connection.route) {
                    ConnectionScreen(
                        viewModel = viewModel,
                        settings = activity.settings,
                        isDemo = activity.isDemo,
                        passwordPrefill = activity.passwordPrefill,
                        onPasswordPrefillConsumed = { activity.consumePasswordPrefill() },
                        onConnectReal = { host, username, password, remember ->
                            activity.connectReal(host, username, password, remember)
                        },
                        onUseDemo = { activity.connectDemo() },
                        onConnected = {
                            // Deep link de una notificación: si hay
                            // destino pendiente (SMS), se entra ahí
                            // en vez de a Inicio (un solo uso).
                            if (activity.consumePendingDestination() ==
                                NotificationHelper.DESTINATION_SMS
                            ) {
                                navController.navigate(NavDestination.Sms.route) {
                                    popUpTo(NavDestination.Connection.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            } else {
                                navController.navigate(NavDestination.Home.route) {
                                    popUpTo(NavDestination.Connection.route) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }
        if (showBar) {
            PillBottomBar(
                current = barCurrent,
                variant = barVariant,
                onNavigate = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(NavDestination.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = SpaceScreenMargin,
                        end = SpaceScreenMargin,
                        bottom = BottomBarOffset
                    )
            )
        }
        // Toast propio de la vista (Etapa 3): píldora a 104 dp del
        // borde inferior, visible 2600 ms, sobre la barra inferior.
        ToastHost(
            state = toastHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 104.dp)
        )
    }
    }
}
