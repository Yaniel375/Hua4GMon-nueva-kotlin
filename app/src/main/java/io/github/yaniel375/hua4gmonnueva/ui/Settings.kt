package io.github.yaniel375.hua4gmonnueva.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Ajustes persistentes (Fase 2 de la auditoría, H-01): credenciales
 * de conexión y última pantalla, en SharedPreferences (en la app
 * Python, settings.json). La contraseña se guarda igual que en Python.
 */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("hua4gmonnueva", Context.MODE_PRIVATE)

    var host by mutableStateOf(prefs.getString("host", "192.168.8.1") ?: "192.168.8.1")
        private set
    var username by mutableStateOf(prefs.getString("username", "admin") ?: "admin")
        private set
    var password by mutableStateOf(prefs.getString("password", "admin") ?: "admin")
        private set
    var remember by mutableStateOf(prefs.getBoolean("remember", true))
        private set
    var demoMode by mutableStateOf(prefs.getBoolean("demo_mode", true))
        private set
    var lastScreen by mutableStateOf(prefs.getString("last_screen", "home") ?: "home")
        private set

    fun saveCredentials(host: String, username: String, password: String, remember: Boolean) {
        this.host = host
        this.username = username
        this.password = password
        this.remember = remember
        prefs.edit()
            .putString("host", host)
            .putString("username", username)
            .putString("password", password)
            .putBoolean("remember", remember)
            .apply()
    }

    fun saveDemoMode(demo: Boolean) {
        demoMode = demo
        prefs.edit().putBoolean("demo_mode", demo).apply()
    }

    fun saveLastScreen(route: String) {
        lastScreen = route
        prefs.edit().putString("last_screen", route).apply()
    }
}
