package io.github.yaniel375.hua4gmonnueva.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Relanza el servicio de supervisión tras reiniciar el teléfono,
 * SOLO si la función estaba habilitada (informe §3a).
 *
 * El `BOOT_COMPLETED` recibido en un `BroadcastReceiver` es una de
 * las exenciones documentadas para arrancar un Foreground Service
 * desde segundo plano (Android 12+, targetSdk 34). Sin la función
 * habilitada no se arranca nada: un reinicio no enciende la
 * supervisión por sí solo.
 *
 * Requisito duro (informe §3c): sin «Guardar contraseña» activo el
 * servicio no puede entrar al router tras morir el proceso; en modo
 * real y sin contraseña guardada no se arranca (en DEMO no hace
 * falta contraseña). El modo (DEMO o real) se lee de la clave que
 * el servicio persistió al arrancar (`KEY_NOTIF_DEMO`): no hay
 * bandera persistida de modo en `AppSettings`.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_MONITOR_ENABLED, false)) return
        val demoMode = prefs.getBoolean(MonitorService.KEY_NOTIF_DEMO, false)
        if (!demoMode && !prefs.getBoolean(KEY_PASSWORD_SAVED, false)) return
        val serviceIntent = Intent(context, MonitorService::class.java).apply {
            action = MonitorService.ACTION_START
            putExtra(MonitorService.EXTRA_DEMO, demoMode)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }

    companion object {
        /** Fichero de prefs compartido con `AppSettings` y `NotificationPrefs`. */
        private const val PREFS_FILE = "hua4gmonnueva"

        /** Claves exactas (las define `NotificationPrefs` / `AppSettings`). */
        private const val KEY_MONITOR_ENABLED = "notifications_enabled"
        private const val KEY_PASSWORD_SAVED = "password_saved"
    }
}
