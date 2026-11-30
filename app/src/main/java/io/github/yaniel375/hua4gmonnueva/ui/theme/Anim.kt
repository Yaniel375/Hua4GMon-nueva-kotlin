package io.github.yaniel375.hua4gmonnueva.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Tokens de animación de la vista viva v32 (Fase 2, Etapa 3),
 * verificados contra la fuente (el MD §6 decía 0,2 s para el
 * interruptor y «misma curva y duraciones en todas partes»: ambas
 * cosas eran falsas y quedaron corregidas por el chat de diseño).
 *
 * Dos curvas distintas, no una sola:
 * - `EaseToken` (--ease, cubic-bezier(.22,.9,.3,1)): transiciones
 *   de estado con duración propia (.3s entrada escalonada, .34s
 *   hojas, .3s interruptor, .9s arco de salud, .8s barras).
 * - `CssEase` (la palabra clave `ease` de CSS, cubic-bezier
 *   (.25,.1,.25,1)): presión .16s, fundido de pantalla .28s,
 *   cambios de color/fondo .28s/.5s, giro .7s. En Compose se
 *   aproxima con FastOutSlowInEasing, como indicó el chat de
 *   diseño (no con la curva del token).
 * - `EaseOutCubic` (easeOutCubic de JS): el conteo de números
 *   (tweenNum, 650 ms).
 */

/** Curva única de la vista (--ease). */
val EaseToken = CubicBezierEasing(0.22f, 0.9f, 0.3f, 1f)

/** Aproximación a la `ease` de CSS. */
val CssEase: Easing = FastOutSlowInEasing

/** easeOutCubic de JS (conteo de valores). */
val EaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)

/** Presión de botones/filas (.16s). */
const val PressMs = 160

/** Transición de interfaz (.28s): fundido de pantalla, fondos, bordes, colores. */
const val UiMs = 280

/** Entrada escalonada de tarjetas (.3s) y retardo por índice (40 ms). */
const val StaggerMs = 300
const val StaggerStepMs = 40

/** Entrada de hojas inferiores (.34s). */
const val SheetMs = 340

/** Giro del botón de actualizar de Inicio (360° en .7s). */
const val SpinMs = 700

/** Ciclo completo del pulso del punto DEMO (1,6 s) y del radar (1,4 s). */
const val DemoPulseMs = 1600
const val RadarPulseMs = 1400

/** Transición del arco de salud al cambiar el valor (.9s). */
const val ArcMs = 900

/** Conteo de valores (650 ms). */
const val CountMs = 650

/** Ancho de las barras de métricas (.8s). */
const val BarMs = 800

/** Deslizamiento del pulgar del interruptor (.3s, ambos tamaños). */
const val SwitchMs = 300

/** Color de los valores de métrica (.5s). */
const val ColorMs = 500

/** Toast: visible 2600 ms, entra en .3s y sale en .25s. */
const val ToastVisibleMs = 2600
const val ToastEnterMs = 300
const val ToastExitMs = 250

/**
 * «Reducir movimiento» de la vista: acorta TODAS las transiciones
 * a .01 ms y anula fundido de pantalla, entrada escalonada y pop
 * del radio. La vista deja activos por descuido el pulso DEMO, el
 * pulso del radar, el giro y el conteo; aquí se cierra ese hueco
 * (recomendación del chat de diseño): con movimiento reducido todo
 * es instantáneo y los pulsos se quedan fijos.
 *
 * En Android es el ajuste «Quitar animaciones» (escala de duración
 * del animador a 0). Se lee una sola vez al arrancar la app.
 */
val LocalReducedMotion = staticCompositionLocalOf { false }

/** Especificación de animación que respeta «reducir movimiento». */
fun <T> motionSpec(
    durationMs: Int,
    easing: Easing,
    reduced: Boolean
): FiniteAnimationSpec<T> =
    if (reduced) snap() else tween(durationMillis = durationMs, easing = easing)

/** `true` si el sistema tiene las animaciones desactivadas. */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
}
