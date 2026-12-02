package io.github.yaniel375.hua4gmonnueva.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Ajustes persistentes (Fase 2 de la auditoría, H-01): credenciales
 * de conexión en SharedPreferences (en la app Python, settings.json).
 * La contraseña se guarda igual que en Python (decisión registrada
 * en la Etapa 2 de Conexión), aunque la pantalla Conexión arranque
 * con el campo vacío por la vista. Fase 3: se quitaron `demoMode` y
 * `lastScreen`, que se guardaban pero nunca se leían — la app
 * arranca siempre en Conexión, nunca directa en DEMO ni en la
 * última pantalla, así que ese estado no se podía usar.
 */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("hua4gmonnueva", Context.MODE_PRIVATE)

    var host by mutableStateOf(prefs.getString("host", "192.168.8.1") ?: "192.168.8.1")
        private set
    var username by mutableStateOf(prefs.getString("username", "admin") ?: "admin")
        private set
    var password by mutableStateOf(prefs.getString("password", "admin") ?: "admin")
        private set
    var remember by mutableStateOf(prefs.getBoolean("remember", false))
        private set
    /**
     * Si la contraseña se guardó de verdad al conectar con
     * «Guardar contraseña» activado. Sin esto, el valor por defecto
     * («admin») se rellenaría solo en el primer arranque, y la vista
     * dice que la contraseña empieza vacía hasta que el usuario la
     * guarda.
     */
    var passwordSaved by mutableStateOf(prefs.getBoolean("password_saved", false))
        private set

    fun saveCredentials(host: String, username: String, password: String, remember: Boolean) {
        this.host = host
        this.username = username
        this.password = if (remember) password else ""
        this.remember = remember
        this.passwordSaved = remember && password.isNotEmpty()
        prefs.edit()
            .putString("host", host)
            .putString("username", username)
            .putString("password", this.password)
            .putBoolean("remember", remember)
            .putBoolean("password_saved", passwordSaved)
            .apply()
    }

    /** Olvida la contraseña guardada (al apagar «Guardar contraseña»). */
    fun forgetPassword() {
        password = ""
        passwordSaved = false
        prefs.edit()
            .putString("password", "")
            .putBoolean("password_saved", false)
            .apply()
    }

    /** Actualiza solo la contraseña guardada (al cambiarla en el Menú). */
    fun updatePassword(newPassword: String) {
        password = newPassword
        passwordSaved = newPassword.isNotEmpty()
        prefs.edit()
            .putString("password", newPassword)
            .putBoolean("password_saved", passwordSaved)
            .apply()
    }

    /**
     * Actualiza solo la IP/host guardada (al cambiar la IP LAN del
     * router en DHCP): la próxima Conexión la trae prellenada.
     * No toca usuario ni contraseña.
     */
    fun updateHost(newHost: String) {
        host = newHost
        prefs.edit().putString("host", newHost).apply()
    }

    // =========================================================
    // Notificaciones en segundo plano (2026-12-02)
    // =========================================================
    // Las claves EXACTAS las define `NotificationPrefs` (centro de
    // notificaciones, `ui/screens/NotificationsScreen.kt`): se usan
    // tal cual aquí y en el servicio (`service/MonitorService.kt`)
    // para no duplicar nombres que puedan derivar. Los valores por
    // defecto son los del centro: principal apagado, resto
    // encendidos.

    var monitorEnabled by mutableStateOf(
        prefs.getBoolean("notifications_enabled", false)
    )
        private set
    var smsEnabled by mutableStateOf(prefs.getBoolean("notify_sms", true))
        private set
    var internetEnabled by mutableStateOf(prefs.getBoolean("notify_internet", true))
        private set
    var disconnectEnabled by mutableStateOf(prefs.getBoolean("notify_disconnect", true))
        private set
    var soundEnabled by mutableStateOf(prefs.getBoolean("notify_sound", true))
        private set
    var vibrationEnabled by mutableStateOf(prefs.getBoolean("notify_vibration", true))
        private set
    var showSmsContent by mutableStateOf(
        prefs.getBoolean("notify_show_sms_content", true)
    )
        private set

    fun updateMonitorEnabled(value: Boolean) {
        monitorEnabled = value
        prefs.edit().putBoolean("notifications_enabled", value).apply()
    }

    fun updateSmsEnabled(value: Boolean) {
        smsEnabled = value
        prefs.edit().putBoolean("notify_sms", value).apply()
    }

    fun updateInternetEnabled(value: Boolean) {
        internetEnabled = value
        prefs.edit().putBoolean("notify_internet", value).apply()
    }

    fun updateDisconnectEnabled(value: Boolean) {
        disconnectEnabled = value
        prefs.edit().putBoolean("notify_disconnect", value).apply()
    }

    fun updateSoundEnabled(value: Boolean) {
        soundEnabled = value
        prefs.edit().putBoolean("notify_sound", value).apply()
    }

    fun updateVibrationEnabled(value: Boolean) {
        vibrationEnabled = value
        prefs.edit().putBoolean("notify_vibration", value).apply()
    }

    fun updateShowSmsContent(value: Boolean) {
        showSmsContent = value
        prefs.edit().putBoolean("notify_show_sms_content", value).apply()
    }

    /**
     * Último estado WAN guardado por el servicio (solo lo escribe
     * él; la pantalla solo lo lee). null si el servicio nunca
     * corrió. No se cachea en memoria: el servicio lo escribe en
     * cualquier momento y esta instancia se quedaría obsoleta.
     */
    val lastWanConnected: Boolean?
        get() = if (prefs.contains("notif_last_wan_connected")) {
            prefs.getBoolean("notif_last_wan_connected", false)
        } else {
            null
        }

    /** Guarda el último estado WAN visto (lo escribe EL SERVICIO). */
    fun setLastWan(connected: Boolean, atMs: Long) {
        prefs.edit()
            .putBoolean("notif_last_wan_connected", connected)
            .putLong("notif_last_wan_at_ms", atMs)
            .apply()
    }
}
