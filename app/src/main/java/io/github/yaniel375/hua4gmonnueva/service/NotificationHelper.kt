package io.github.yaniel375.hua4gmonnueva.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import io.github.yaniel375.hua4gmonnueva.MainActivity
import io.github.yaniel375.hua4gmonnueva.R
import io.github.yaniel375.hua4gmonnueva.data.SmsMessage
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Canales y notificaciones del sistema de supervisión (2026-12-02,
 * informe de investigación §3e).
 *
 * Tres canales, creados antes del primer `startForeground()` (el
 * servicio los crea en su `onCreate` y `MainActivity.onCreate` los
 * crea también para que existan antes de que el usuario toque nada).
 * Canales = API 26+: todo lo de aquí se guarda por versión, porque
 * minSdk es 24. Una vez creado un canal, su importancia y sonido
 * solo los cambia el usuario en Ajustes del sistema — por eso se
 * eligen bien a la primera:
 * - servicio persistente: LOW, silencioso, sin vibración;
 * - SMS: HIGH, sonido + vibración (aviso con heads-up);
 * - Internet: DEFAULT, sonido, sin vibración y sin heads-up (una
 *   caída con flapping no debe encender la pantalla a cada cambio).
 *
 * Sonido y vibración de los avisos (interruptores del centro de
 * notificaciones) se aplican AL CREAR el canal: en API 26+ el
 * canal manda sobre el builder, así que si el usuario cambia los
 * interruptores con el servicio corriendo, los canales de avisos se
 * borran y se recrean con la configuración nueva ([ensureAlertChannels]).
 * La configuración aplicada queda guardada en el prefs (firma):
 * sin ella, un reinicio del servicio no sabría si los canales ya
 * están como tocan y recrearlos en cada arranque borraría los
 * ajustes manuales del usuario en Ajustes del sistema.
 *
 * Sin sonido personalizado: no hay ningún `res/raw` en el repo y el
 * sonido por defecto del sistema es lo correcto para v1. Icono: el
 * de la app (`ic_launcher`), como prevé el informe; un icono pequeño
 * monocromo específico queda como pulido futuro.
 */
object NotificationHelper {

    /** Extra del intent que abre una sección concreta de la app. */
    const val EXTRA_DESTINATION = "hua4gmon.destination"

    /** Valor del extra para abrir la sección SMS. */
    const val DESTINATION_SMS = "sms"

    const val CHANNEL_SERVICE = "hua4gmon_service"
    const val CHANNEL_SMS = "hua4gmon_sms"
    const val CHANNEL_INTERNET = "hua4gmon_internet"

    /** Notificación persistente del servicio en primer plano. */
    const val NOTIFICATION_ID_SERVICE = 1

    /** Alerta de Internet (caída y vuelta comparten ID: una sustituye a la otra). */
    const val NOTIFICATION_ID_INTERNET = 2

    /** Alerta de pérdida de conexión con el router. */
    const val NOTIFICATION_ID_DISCONNECT = 3

    /** Aviso único de login fatal (el servicio se detiene). */
    const val NOTIFICATION_ID_LOGIN = 4

    private const val NOTIFICATION_ID_SMS_BASE = 1000
    private const val REQUEST_OPEN_APP = 1
    private const val REQUEST_INTERNET = 2
    private const val REQUEST_DISCONNECT = 3
    private const val REQUEST_LOGIN = 4

    /**
     * Firma de la configuración de sonido/vibración aplicada a los
     * canales de avisos (servicio interno; no es preferencia de
     * usuario). Si cambia, los canales se recrean.
     */
    private const val KEY_CHANNEL_SIGNATURE = "notif_channel_signature"

    /** Fichero de prefs compartido con `AppSettings` y `NotificationPrefs`. */
    private const val PREFS_FILE = "hua4gmonnueva"

    /** Claves exactas de sonido/vibración (las define `NotificationPrefs`). */
    private const val KEY_NOTIFY_SOUND = "notify_sound"
    private const val KEY_NOTIFY_VIBRATION = "notify_vibration"

    /**
     * Crea los 3 canales con la configuración actual de sonido y
     * vibración. Crear un canal que ya existe no hace nada (no pisa
     * los ajustes manuales del usuario). Sin efecto en API < 26.
     */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val prefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        ensureAlertChannels(
            context,
            soundEnabled = prefs.getBoolean(KEY_NOTIFY_SOUND, true),
            vibrationEnabled = prefs.getBoolean(KEY_NOTIFY_VIBRATION, true)
        )
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val service = NotificationChannel(
            CHANNEL_SERVICE,
            "Monitoreo en segundo plano",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Aviso permanente del servicio de supervisión en segundo plano."
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        manager.createNotificationChannel(service)
    }

    /**
     * (Re)crea los canales de avisos (SMS e Internet) con el sonido
     * y la vibración que tocan. Si la configuración no cambió desde
     * la última vez, solo se asegura de que existan. Si cambió, se
     * borran y se recrean: en API 26+ es la única forma de cambiar
     * el sonido o la vibración de un canal (el builder no manda).
     */
    fun ensureAlertChannels(
        context: Context,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val prefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        val signature = (if (soundEnabled) "S1" else "S0") +
            (if (vibrationEnabled) "V1" else "V0")
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (prefs.getString(KEY_CHANNEL_SIGNATURE, null) != signature) {
            manager.deleteNotificationChannel(CHANNEL_SMS)
            manager.deleteNotificationChannel(CHANNEL_INTERNET)
            prefs.edit().putString(KEY_CHANNEL_SIGNATURE, signature).apply()
        }
        createAlertChannels(manager, soundEnabled, vibrationEnabled)
    }

    private fun createAlertChannels(
        manager: NotificationManager,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ) {
        val soundUri = if (soundEnabled) {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        } else {
            null
        }
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sms = NotificationChannel(
            CHANNEL_SMS,
            "Mensajes SMS",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos de SMS nuevos del módem."
            setSound(soundUri, if (soundUri != null) audioAttributes else null)
            enableVibration(vibrationEnabled)
            if (vibrationEnabled) vibrationPattern = longArrayOf(0L, 300L, 200L, 300L)
        }
        val internet = NotificationChannel(
            CHANNEL_INTERNET,
            "Internet",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos de caída y vuelta de Internet."
            setSound(soundUri, if (soundUri != null) audioAttributes else null)
            enableVibration(false)
        }
        manager.createNotificationChannel(sms)
        manager.createNotificationChannel(internet)
    }

    /**
     * Notificación persistente del servicio: dice el estado REAL que
     * el servicio conoce («Sin conexión al router» si no hay sesión;
     * nunca «Conectado» sin haberlo comprobado). El toque abre la
     * app sin destino (no hay pantalla de «supervisión»).
     */
    fun serviceNotification(context: Context, text: String): Notification =
        NotificationCompat.Builder(context, CHANNEL_SERVICE)
            .setContentTitle("Hua4GMon · Supervisión")
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(appPendingIntent(context, REQUEST_OPEN_APP, null))
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    /**
     * Aviso de un SMS nuevo: título con el remitente, texto con el
     * principio del mensaje (o solo «Nuevo SMS» si la privacidad
     * está activa: [showContent] en false oculta el contenido).
     * El toque abre la sección SMS (deep link, informe §3d). Un
     * aviso por mensaje: el ID es estable por mensaje (hash de
     * remitente + fecha + contenido), así que un re-aviso del mismo
     * mensaje lo sustituye en vez de duplicarlo.
     */
    fun smsNotification(
        context: Context,
        message: SmsMessage,
        showContent: Boolean,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ): Notification {
        val title = message.phone.ifEmpty { "SMS nuevo" }
        val text = if (showContent && message.content.isNotEmpty()) {
            message.content
        } else {
            "Nuevo SMS"
        }
        val builder = NotificationCompat.Builder(context, CHANNEL_SMS)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(
                appPendingIntent(
                    context,
                    smsNotificationId(message),
                    DESTINATION_SMS
                )
            )
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(smsDefaults(soundEnabled, vibrationEnabled))
        if (showContent && message.content.isNotEmpty()) {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message.content))
        }
        // Hora del SMS (la del módem), no la del aviso.
        builder.setWhen(smsTimeMs(message.date))
        builder.setShowWhen(true)
        return builder.build()
    }

    /**
     * Aviso de transición WAN: caída o vuelta de Internet. El toque
     * abre la app (no hay pantalla de «Internet», y no se inventa
     * una). Sin heads-up a propósito: el canal es DEFAULT.
     */
    fun internetNotification(
        context: Context,
        connected: Boolean,
        soundEnabled: Boolean
    ): Notification =
        NotificationCompat.Builder(context, CHANNEL_INTERNET)
            .setContentTitle(if (connected) "Internet de vuelta" else "Internet caído")
            .setContentText(
                if (connected) {
                    "El router volvió a conectarse a Internet."
                } else {
                    "El router perdió la conexión a Internet."
                }
            )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(appPendingIntent(context, REQUEST_INTERNET, null))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(if (soundEnabled) NotificationCompat.DEFAULT_SOUND else 0)
            .build()

    /**
     * Aviso de pérdida de conexión con el router (no confundir con
     * la caída de Internet: aquí ni siquiera se llega al módem).
     * El toque abre la app.
     */
    fun disconnectNotification(
        context: Context,
        soundEnabled: Boolean
    ): Notification =
        NotificationCompat.Builder(context, CHANNEL_INTERNET)
            .setContentTitle("Sin conexión al router")
            .setContentText(
                "No se puede contactar con el router. Revisa la Wi-Fi del módem."
            )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(appPendingIntent(context, REQUEST_DISCONNECT, null))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(if (soundEnabled) NotificationCompat.DEFAULT_SOUND else 0)
            .build()

    /**
     * Aviso único de login fatal: el servicio no pudo entrar al
     * router y se detuvo (no reintenta en bucle). El toque abre la
     * app para corregir la contraseña.
     */
    fun loginFailedNotification(
        context: Context,
        detail: String,
        soundEnabled: Boolean
    ): Notification =
        NotificationCompat.Builder(context, CHANNEL_INTERNET)
            .setContentTitle("No se pudo entrar al router")
            .setContentText("$detail La supervisión se detuvo.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(appPendingIntent(context, REQUEST_LOGIN, null))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(if (soundEnabled) NotificationCompat.DEFAULT_SOUND else 0)
            .build()

    /** ID estable por mensaje (remitente + fecha + contenido). */
    fun smsNotificationId(message: SmsMessage): Int {
        val key = "${message.phone}|${message.date}|${message.content}"
        return NOTIFICATION_ID_SMS_BASE + ((key.hashCode() and Int.MAX_VALUE) % 9000)
    }

    private fun smsDefaults(soundEnabled: Boolean, vibrationEnabled: Boolean): Int {
        var defaults = 0
        if (soundEnabled) defaults = defaults or NotificationCompat.DEFAULT_SOUND
        if (vibrationEnabled) defaults = defaults or NotificationCompat.DEFAULT_VIBRATE
        return defaults
    }

    /** Fecha del módem («yyyy-MM-dd HH:mm:ss») → ms, o ahora si no se entiende. */
    private fun smsTimeMs(date: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            format.parse(date)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    private fun appPendingIntent(
        context: Context,
        requestCode: Int,
        destination: String?
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            if (destination != null) putExtra(EXTRA_DESTINATION, destination)
        }
        // Inmutable obligatorio en API 31+; UPDATE_CURRENT para que
        // el extra del destino no quede obsoleto entre avisos.
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
