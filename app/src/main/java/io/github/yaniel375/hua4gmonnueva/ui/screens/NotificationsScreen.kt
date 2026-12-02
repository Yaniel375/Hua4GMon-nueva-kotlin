package io.github.yaniel375.hua4gmonnueva.ui.screens

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.data.DemoModem
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.ToggleSwitch
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.DividerHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontCaption
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.GridLineAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Preferencias del sistema de notificaciones (2026-12-02).
 *
 * Viven en el MISMO SharedPreferences `hua4gmonnueva` que ya usa
 * `AppSettings` (el informe de investigación las previó ahí, §3b/§4;
 * `ui/Settings.kt` las crea el implementador A — ESTA clase es solo
 * el acceso de lectura/escritura de ESTA pantalla, con los mismos
 * nombres de clave exactos, para no tocar `Settings.kt`).
 *
 * Claves (nombres EXACTOS, a usar tal cual por el servicio y por
 * `AppSettings`):
 * - `notifications_enabled`: interruptor principal (supervisión).
 * - `notify_sms`: avisar de SMS nuevos.
 * - `notify_internet`: avisar de caída/vuelta de Internet.
 * - `notify_disconnect`: avisar al perder la conexión con el router.
 * - `notify_sound`: sonido en los avisos.
 * - `notify_vibration`: vibración en los avisos.
 * - `notify_show_sms_content`: incluir el texto del SMS en el aviso
 *   (apagado: solo el remitente).
 * - `notif_last_wan_connected` / `notif_last_wan_at_ms`: último
 *   estado WAN visto, que escribe EL SERVICIO (§3b del informe);
 *   esta pantalla solo los LEE.
 */
class NotificationPrefs(context: Context) {
    private val prefs =
        context.getSharedPreferences(PrefsFile, Context.MODE_PRIVATE)

    var monitorEnabled by mutableStateOf(
        prefs.getBoolean(KeyMonitorEnabled, false)
    )
        private set
    var smsEnabled by mutableStateOf(
        prefs.getBoolean(KeyNotifySms, true)
    )
        private set
    var internetEnabled by mutableStateOf(
        prefs.getBoolean(KeyNotifyInternet, true)
    )
        private set
    var disconnectEnabled by mutableStateOf(
        prefs.getBoolean(KeyNotifyDisconnect, true)
    )
        private set
    var soundEnabled by mutableStateOf(
        prefs.getBoolean(KeyNotifySound, true)
    )
        private set
    var vibrationEnabled by mutableStateOf(
        prefs.getBoolean(KeyNotifyVibration, true)
    )
        private set
    var showSmsContent by mutableStateOf(
        prefs.getBoolean(KeyShowSmsContent, true)
    )
        private set

    /**
     * Si la contraseña del router está guardada («Guardar
     * contraseña» activo): sin ella el servicio no puede entrar al
     * router tras morir el proceso (requisito duro del informe,
     * §3c). Se lee del prefs en cada composición, no de una
     * instancia de `AppSettings` (cada instancia guarda su propio
     * estado en memoria y se quedaría obsoleta).
     */
    val passwordSaved: Boolean
        get() = prefs.getBoolean("password_saved", false)

    /**
     * Último estado WAN guardado por el servicio (null si nunca
     * corrió y no hay nada guardado): solo lectura, nunca se
     * escribe desde la pantalla.
     */
    val lastWanConnected: Boolean?
        get() = if (prefs.contains(KeyLastWanConnected)) {
            prefs.getBoolean(KeyLastWanConnected, false)
        } else {
            null
        }

    fun updateMonitorEnabled(value: Boolean) {
        monitorEnabled = value
        prefs.edit().putBoolean(KeyMonitorEnabled, value).apply()
    }

    fun updateSmsEnabled(value: Boolean) {
        smsEnabled = value
        prefs.edit().putBoolean(KeyNotifySms, value).apply()
    }

    fun updateInternetEnabled(value: Boolean) {
        internetEnabled = value
        prefs.edit().putBoolean(KeyNotifyInternet, value).apply()
    }

    fun updateDisconnectEnabled(value: Boolean) {
        disconnectEnabled = value
        prefs.edit().putBoolean(KeyNotifyDisconnect, value).apply()
    }

    fun updateSoundEnabled(value: Boolean) {
        soundEnabled = value
        prefs.edit().putBoolean(KeyNotifySound, value).apply()
    }

    fun updateVibrationEnabled(value: Boolean) {
        vibrationEnabled = value
        prefs.edit().putBoolean(KeyNotifyVibration, value).apply()
    }

    fun updateShowSmsContent(value: Boolean) {
        showSmsContent = value
        prefs.edit().putBoolean(KeyShowSmsContent, value).apply()
    }

    /** Relee todas las claves del prefs (al entrar en la pantalla). */
    fun refresh() {
        monitorEnabled = prefs.getBoolean(KeyMonitorEnabled, false)
        smsEnabled = prefs.getBoolean(KeyNotifySms, true)
        internetEnabled = prefs.getBoolean(KeyNotifyInternet, true)
        disconnectEnabled = prefs.getBoolean(KeyNotifyDisconnect, true)
        soundEnabled = prefs.getBoolean(KeyNotifySound, true)
        vibrationEnabled = prefs.getBoolean(KeyNotifyVibration, true)
        showSmsContent = prefs.getBoolean(KeyShowSmsContent, true)
    }

    companion object {
        const val PrefsFile = "hua4gmonnueva"
        const val KeyMonitorEnabled = "notifications_enabled"
        const val KeyNotifySms = "notify_sms"
        const val KeyNotifyInternet = "notify_internet"
        const val KeyNotifyDisconnect = "notify_disconnect"
        const val KeyNotifySound = "notify_sound"
        const val KeyNotifyVibration = "notify_vibration"
        const val KeyShowSmsContent = "notify_show_sms_content"
        const val KeyLastWanConnected = "notif_last_wan_connected"
        const val KeyLastWanAtMs = "notif_last_wan_at_ms"

        /**
         * Nombre de clase del servicio de supervisión (informe §4):
         * se comprueba POR NOMBRE (cadena), no referenciando la
         * clase, para que esta pantalla compile aunque el servicio
         * (implementador A) aún no exista.
         */
        const val MonitorServiceClassName =
            "io.github.yaniel375.hua4gmonnueva.service.MonitorService"
    }
}

/** Estado real del servicio de supervisión, como lo ve esta pantalla. */
private enum class MonitorStatus {
    /** Interruptor principal apagado. */
    Off,
    /** El servicio está corriendo de verdad. */
    Running,
    /** Encendido, pero el permiso de notificaciones no está concedido. */
    BlockedPermission,
    /** Encendido, pero «Guardar contraseña» está inactivo (modo real). */
    BlockedPassword,
    /** Encendido, pero el servicio no está corriendo (sin motivo conocido). */
    NotRunning
}

/**
 * ¿Está corriendo el servicio de supervisión? Se pregunta al
 * sistema por el nombre de clase (informe §4); nunca se supone.
 * `getRunningServices` está obsoleto desde API 26, pero sigue
 * devolviendo los servicios propios de la app, que es lo único que
 * se necesita aquí.
 */
@Suppress("DEPRECATION")
private fun isMonitorServiceRunning(context: Context): Boolean {
    val manager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return false
    return manager.getRunningServices(Int.MAX_VALUE).any {
        it.service.className == NotificationPrefs.MonitorServiceClassName
    }
}

/** ¿Puede la app mostrar notificaciones? (API 33+: permiso runtime.) */
private fun areNotificationsAllowed(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return context.checkSelfPermission(
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
}

/**
 * Centro de notificaciones (sistema de notificaciones, 2026-12-02):
 * interruptores de avisos (SMS, Internet, desconexión, sonido,
 * vibración, contenido del SMS) y estado REAL del servicio de
 * supervisión (activo/inactivo + motivo si está inactivo).
 *
 * Regla de la casa: cada interruptor lee/escribe su preferencia
 * real en el SharedPreferences `hua4gmonnueva` (ver
 * `NotificationPrefs`) y el estado del servicio se comprueba contra
 * el sistema en cada entrada: si el servicio no está activo, la
 * pantalla lo dice; nunca muestra «activo» sin estarlo.
 *
 * `onMonitorEnabledChange` es el gancho para `MainActivity`
 * (implementador A): al tocar el interruptor principal, la actividad
 * arranca o para el servicio; la pantalla solo guarda la preferencia
 * y vuelve a comprobar el estado real (con el botón «Actualizar
 * estado» el usuario puede re-comprobarlo cuando quiera).
 */
@Composable
fun NotificationsScreen(
    isDemo: Boolean,
    onBack: () -> Unit,
    onMonitorEnabledChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { NotificationPrefs(context) }
    val toastHost = LocalToastHost.current
    var serviceRunning by remember { mutableStateOf(false) }
    var testSmsCount by remember { mutableStateOf(0) }

    fun refreshServiceState() {
        serviceRunning = isMonitorServiceRunning(context)
    }

    LaunchedEffect(Unit) {
        prefs.refresh()
        refreshServiceState()
    }
    // El estado del servicio puede cambiar fuera de esta pantalla
    // (la actividad lo arranca/para al tocar el interruptor): se
    // relee al cambiar el interruptor principal.
    LaunchedEffect(prefs.monitorEnabled) {
        refreshServiceState()
    }

    val notificationsAllowed = areNotificationsAllowed(context)
    val status: MonitorStatus = when {
        !prefs.monitorEnabled -> MonitorStatus.Off
        serviceRunning -> MonitorStatus.Running
        !notificationsAllowed -> MonitorStatus.BlockedPermission
        !isDemo && !prefs.passwordSaved -> MonitorStatus.BlockedPassword
        else -> MonitorStatus.NotRunning
    }
    val statusText = when (status) {
        MonitorStatus.Off -> "Inactivo"
        MonitorStatus.Running -> "Activo"
        MonitorStatus.BlockedPermission,
        MonitorStatus.BlockedPassword,
        MonitorStatus.NotRunning -> "Inactivo"
    }
    val statusColor = when (status) {
        MonitorStatus.Running -> Emerald
        MonitorStatus.Off -> SecondaryText
        MonitorStatus.BlockedPermission,
        MonitorStatus.BlockedPassword,
        MonitorStatus.NotRunning -> Red
    }
    val statusReason: String = when (status) {
        MonitorStatus.Off ->
            "La supervisión está desactivada: no hay avisos en " +
                "segundo plano."
        MonitorStatus.Running ->
            "El servicio de supervisión está corriendo y sondea el " +
                "router aunque la app esté cerrada."
        MonitorStatus.BlockedPermission ->
            "El permiso de notificaciones no está concedido: aunque " +
                "el servicio corra, los avisos no se verían. " +
                "Concédelo en los ajustes del sistema."
        MonitorStatus.BlockedPassword ->
            "«Guardar contraseña» está inactivo: sin la contraseña " +
                "guardada el servicio no puede entrar al router."
        MonitorStatus.NotRunning ->
            "El servicio no está corriendo."
    }
    val lastWan = prefs.lastWanConnected

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = onBack)
                ScreenTitle(
                    text = "Notificaciones",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Avisos de SMS e Internet en segundo plano",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = FontHeaderSubtitle
            )
        }
    ) {
        Column {
            SectionHeader(text = "Supervisión")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Servicio de supervisión",
                                color = White,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontBody
                            )
                            Text(
                                text = statusReason,
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontHeaderSubtitle,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = statusText,
                            color = statusColor,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontHeaderSubtitle
                        )
                    }
                    if (lastWan != null) {
                        NotifDivider()
                        Text(
                            text = "Internet (último estado guardado): " +
                                if (lastWan) "conectado" else "caído",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontCaption,
                            modifier = Modifier.padding(top = SpaceXS)
                        )
                    }
                    Spacer(Modifier.height(SpaceS))
                    CrystalButton(
                        text = "Actualizar estado",
                        onClick = {
                            prefs.refresh()
                            refreshServiceState()
                        },
                        style = ButtonStyle.Secondary,
                        height = ButtonHeight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        Column {
            SectionHeader(text = "Avisos")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    NotificationsToggleRow(
                        title = "Supervisión en segundo plano",
                        sub = "Sondea el router y avisa aunque la app esté cerrada",
                        active = prefs.monitorEnabled,
                        enabled = true,
                        onToggle = {
                            val next = !prefs.monitorEnabled
                            prefs.updateMonitorEnabled(next)
                            onMonitorEnabledChange(next)
                            refreshServiceState()
                        }
                    )
                    NotifDivider()
                    NotificationsToggleRow(
                        title = "SMS nuevos",
                        sub = "Avisa cuando llega un SMS al módem",
                        active = prefs.smsEnabled,
                        enabled = prefs.monitorEnabled,
                        onToggle = { prefs.updateSmsEnabled(!prefs.smsEnabled) }
                    )
                    NotifDivider()
                    NotificationsToggleRow(
                        title = "Internet",
                        sub = "Avisa cuando Internet cae o vuelve",
                        active = prefs.internetEnabled,
                        enabled = prefs.monitorEnabled,
                        onToggle = {
                            prefs.updateInternetEnabled(!prefs.internetEnabled)
                        }
                    )
                    NotifDivider()
                    NotificationsToggleRow(
                        title = "Desconexión",
                        sub = "Avisa cuando se pierde la conexión con el router",
                        active = prefs.disconnectEnabled,
                        enabled = prefs.monitorEnabled,
                        onToggle = {
                            prefs.updateDisconnectEnabled(!prefs.disconnectEnabled)
                        }
                    )
                }
            }
        }
        Column {
            SectionHeader(text = "Sonido y vibración")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(2)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    NotificationsToggleRow(
                        title = "Sonido",
                        sub = "Reproduce el sonido del sistema con cada aviso",
                        active = prefs.soundEnabled,
                        enabled = prefs.monitorEnabled,
                        onToggle = { prefs.updateSoundEnabled(!prefs.soundEnabled) }
                    )
                    NotifDivider()
                    NotificationsToggleRow(
                        title = "Vibración",
                        sub = "Vibra con los avisos de SMS",
                        active = prefs.vibrationEnabled,
                        enabled = prefs.monitorEnabled,
                        onToggle = {
                            prefs.updateVibrationEnabled(!prefs.vibrationEnabled)
                        }
                    )
                }
            }
        }
        Column {
            SectionHeader(text = "Contenido")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    NotificationsToggleRow(
                        title = "Mostrar contenido del SMS",
                        sub = "Incluye el texto del mensaje en el aviso; " +
                            "apagado, solo se muestra el remitente",
                        active = prefs.showSmsContent,
                        enabled = prefs.monitorEnabled && prefs.smsEnabled,
                        onToggle = {
                            prefs.updateShowSmsContent(!prefs.showSmsContent)
                        }
                    )
                }
            }
        }
        if (isDemo) {
            Column {
                SectionHeader(text = "Prueba en DEMO")
                CrystalCard(
                    compact = true,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(4)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Inyecta un SMS fijo en la bandeja demo " +
                                "para probar el servicio y este centro sin " +
                                "router: el remitente es siempre CUBACEL y " +
                                "el texto es fijo (numerado por inyección). " +
                                "No se genera nada solo.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontCaption
                        )
                        Spacer(Modifier.height(SpaceS))
                        CrystalButton(
                            text = "Enviar SMS de prueba",
                            onClick = {
                                testSmsCount += 1
                                DemoModem.addDemoSms(
                                    "CUBACEL",
                                    "SMS de prueba de notificaciones " +
                                        "n.º $testSmsCount"
                                )
                                toastHost.show(
                                    "SMS de prueba inyectado " +
                                        "(n.º $testSmsCount)."
                                )
                            },
                            style = ButtonStyle.Primary,
                            height = ButtonHeight,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(SpaceXS))
                        CrystalButton(
                            text = "Limpiar SMS de prueba",
                            onClick = {
                                DemoModem.clearDemoSms()
                                testSmsCount = 0
                                toastHost.show("SMS de prueba eliminados.")
                            },
                            style = ButtonStyle.Secondary,
                            height = ButtonHeight,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/** Separador sutil entre filas (blanco 6 %, como en el resto de la app). */
@Composable
private fun NotifDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(DividerHeight)
            .background(Color.White.copy(alpha = GridLineAlpha))
    )
}

/**
 * Fila de interruptor del centro (título + subtítulo +
 * ToggleSwitch), como las filas de `SecurityScreen`. Si el
 * interruptor principal está apagado (`enabled = false`), la fila
 * queda bloqueada: no se inventa un estado.
 */
@Composable
private fun NotificationsToggleRow(
    title: String,
    sub: String,
    active: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = White,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody
            )
            Text(
                text = sub,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontHeaderSubtitle
            )
        }
        ToggleSwitch(
            active = active,
            onToggle = onToggle,
            enabled = enabled
        )
    }
}
