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
}
