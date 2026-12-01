package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardElevation
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardPaddingCompact
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBottom
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassEmeraldTint
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassMid
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassTop
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassTopShine
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroGreenBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroGreenBottom
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroGreenMid
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroGreenRadial
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroGreenTop
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroRedBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroRedBottom
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroRedMid
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroRedRadial
import io.github.yaniel375.hua4gmonnueva.ui.theme.HeroRedTop

/**
 * Tarjeta de cristal del diseño «negro cristalino» (Fase 2, Etapa 1):
 * degradado lineal de 155° en 3 paradas — rgba(23,29,33,.72) →
 * rgba(10,13,16,.55) al 60 % → rgba(15,19,23,.62) — con un leve tinte
 * radial esmeralda en la esquina superior izquierda, borde
 * rgba(205,214,227,.18), brillo superior inset y sombra.
 *
 * Limitaciones frente a la vista interactiva (se documentan, no se fingen):
 * - Compose no tiene `backdrop-filter`: no hay desenfoque real del fondo
 *   detrás de la tarjeta. El degradado gris es el respaldo fiel; el
 *   desenfoque real solo existe en el halo ([BlurGlow]).
 * - La sombra exacta (`0 14px 30px rgba(0,0,0,.50)`) no es reproducible
 *   con `Modifier.shadow`: se aproxima con elevation 14 dp sobre la forma
 *   de la tarjeta.
 *
 * Radio por defecto 24 dp ([CardRadius]), relleno 16 dp. La variante
 * compacta (`compact = true`, tarjetas interiores) usa radio 16 dp y
 * relleno 12 dp.
 *
 * `outerGlow`: halo exterior de color (`0 0 24px rgba(color, .15)`
 * de la vista, H-M10). Lo pasa la tarjeta hero de Inicio con
 * Emerald (datos activos) o Red (datos desactivados); el resto de
 * tarjetas lo deja en `null` y solo lleva la sombra negra de 14 dp.
 */
/**
 * Tinte de una tarjeta de cristal (hero de Inicio, tanda 2): el
 * degradado, el tinte radial y el borde pasan a los colores del
 * tinte; sin tinte, el cristal estándar.
 */
data class CrystalTint(
    val radial: Color,
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val border: Color
)

/** Hero con los datos móviles activos: verde esmeralda (vista §9). */
val HeroTintOn = CrystalTint(
    radial = HeroGreenRadial,
    top = HeroGreenTop,
    mid = HeroGreenMid,
    bottom = HeroGreenBottom,
    border = HeroGreenBorder
)

/** Hero con los datos móviles desactivados: rojo (vista §9). */
val HeroTintOff = CrystalTint(
    radial = HeroRedRadial,
    top = HeroRedTop,
    mid = HeroRedMid,
    bottom = HeroRedBottom,
    border = HeroRedBorder
)

@Composable
fun CrystalCard(
    modifier: Modifier = Modifier,
    radius: Dp = CardRadius,
    compact: Boolean = false,
    contentPadding: PaddingValues? = null,
    tint: CrystalTint? = null,
    outerGlow: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(if (compact) FieldRadius else radius)
    val padding = contentPadding
        ?: if (compact) PaddingValues(CardPaddingCompact) else PaddingValues(CardPadding)
    Box(
        modifier = modifier
            // Halo exterior de color (H-M10) ANTES de la sombra negra:
            // en Compose el primer modificador es el más externo.
            .then(
                if (outerGlow != null) {
                    Modifier.shadow(
                        24.dp,
                        shape,
                        ambientColor = outerGlow.copy(alpha = 0.15f),
                        spotColor = outerGlow.copy(alpha = 0.15f)
                    )
                } else {
                    Modifier
                }
            )
            // F-04 (360-F): el token CardElevation (14 dp) ya existe
            // (Dimens.kt:152); el literal y el pendiente quedan cerrados.
            .shadow(CardElevation, shape)
            .glassSurface(shape, tint)
            .padding(padding),
        content = content
    )
}

/**
 * El fondo de cristal, reutilizable por botones, píldoras, hojas y la
 * barra inferior: degradado 155° de 3 paradas + tinte radial esmeralda
 * (.05) arriba a la izquierda + borde + brillo superior de 1 dp.
 * Con `tint` (hero de Inicio), el degradado, el tinte radial y el
 * borde pasan a los colores del tinte.
 */
fun Modifier.glassSurface(shape: Shape, tint: CrystalTint? = null): Modifier {
    return this
        .clip(shape)
        .drawWithCache {
            // Degradado 155°: de arriba a la derecha a abajo a la izquierda.
            val gradient = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to (tint?.top ?: GlassTop),
                    0.6f to (tint?.mid ?: GlassMid),
                    1.0f to (tint?.bottom ?: GlassBottom)
                ),
                start = Offset(size.width, 0f),
                end = Offset(0f, size.height)
            )
            // Tinte radial en la esquina superior izquierda
            // (120 % × 90 % centrado en 10 % / -10 %, hasta 60 %).
            val tintBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to (tint?.radial ?: GlassEmeraldTint),
                    0.60f to Color.Transparent
                ),
                center = Offset(size.width * 0.10f, size.height * -0.10f),
                radius = size.width * 1.2f
            )
            val shineY = 0.5.dp.toPx()
            val shineWidth = 1.dp.toPx()
            onDrawBehind {
                drawRect(gradient)
                drawRect(tintBrush)
                // Brillo superior inset: línea de 1 dp en el borde superior.
                drawLine(
                    color = GlassTopShine,
                    start = Offset(0f, shineY),
                    end = Offset(size.width, shineY),
                    strokeWidth = shineWidth
                )
            }
        }
        .border(BorderStroke(BorderWidth, tint?.border ?: GlassBorder), shape)
}

/** Cristal con el padding interior de las tarjetas (16 dp). */
fun Modifier.glassBackground(shape: Shape): Modifier =
    glassSurface(shape).padding(CardPadding)
