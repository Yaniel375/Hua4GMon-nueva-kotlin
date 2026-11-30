package io.github.yaniel375.hua4gmonnueva.data

import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * Estado del interruptor de datos móviles del teléfono (hero de
 * Inicio, tanda 2): la vista viva lo enciende y apaga al pulsarlo,
 * y la tarjeta se tiñe de verde o de rojo según el estado.
 *
 * Límites de Android (se documentan, no se fingen):
 * - Leer el estado NO necesita permiso: se lee la clave
 *   "mobile_data" de `Settings.Global` (1 = activados,
 *   0 = desactivados; no existe la constante `MOBILE_DATA`).
 *   Si la lectura falla, el estado queda desconocido (`null`).
 * - Una app normal NO puede apagar ni encender los datos móviles:
 *   `TelephonyManager.setDataEnabled` exige MODIFY_PHONE_STATE, un
 *   permiso de sistema que solo tienen las apps del fabricante o con
 *   privilegios de operador. Por eso el control, al pulsarlo, abre
 *   los ajustes de uso de datos del sistema para que el usuario
 *   cambie el interruptor allí; al volver, Inicio relee el estado
 *   (en `onResume`) y la tarjeta se tiñe según el estado real.
 *   La cobertura (barras + lectura en dBm) SÍ es real: viene del
 *   RSRP vivo del router.
 */
fun isMobileDataEnabled(context: Context): Boolean? {
    return try {
        // No existe la constante `Settings.Global.MOBILE_DATA`: la
        // clave del ajuste es la cadena "mobile_data" (run #37).
        Settings.Global.getInt(context.contentResolver, "mobile_data", -1)
            .let { if (it < 0) null else it != 0 }
    } catch (_: Exception) {
        null
    }
}

/** Abre los ajustes de uso de datos del sistema (allí vive el interruptor). */
fun openMobileDataSettings(context: Context) {
    val intent = Intent(Settings.ACTION_DATA_USAGE_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
