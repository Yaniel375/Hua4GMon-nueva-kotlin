package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.navigation.NavDestination
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarSurface
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.BottomBarHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardElevation
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintActiveAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.TabLabelGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/** Variante de la barra inferior: principal o del grupo Inicio. */
enum class BottomBarVariant { Main, HomeGroup }

/** Un ítem de la barra: destino, icono y si tiene texto (`<span>` en la vista). */
private data class BarItem(
    val destination: NavDestination,
    val icon: ImageVector,
    val hasLabel: Boolean
)

/**
 * Barra inferior flotante en píldora (68 dp): 5 pestañas, solo la
 * activa muestra icono + texto en esmeralda, las demás solo icono.
 * Fondo OPACO negro verdoso (`BarSurface`): antes llevaba el mismo
 * cristal gris translúcido que las tarjetas (alfas .55–.72) y el
 * contenido se veía a través de la barra mientras se desplazaba.
 * Borde sutil `GlassBorder` y sombra de 14 dp para separarla del
 * contenido. Igual que en la app Python. La píldora activa lleva
 * borde esmeralda 48 % y sombra 0 6px 16px esmeralda 20 % (vista
 * viva, `.nav-item.active`).
 *
 * El área con scroll de las pantallas termina POR ENCIMA de la
 * barra (lo reserva `ScreenScaffold`): ninguna tarjeta pasa por
 * detrás de ella. La barra en sí no se mueve: sigue fija abajo,
 * a 22 dp del borde + insets del sistema (MainActivity).
 *
 * Dos variantes (vista viva v32, `go()` con HOME_GROUP): la
 * principal (Inicio, Señal, Información, Red, Menú) para
 * Señal/Información/Red/Menú, y la del grupo Inicio (Inicio,
 * Bandas, Señal, Red, Menú) para Inicio/Bandas/Celda. En la del
 * grupo Inicio solo Inicio tiene texto: activo muestra icono +
 * «Inicio»; Bandas, Señal, Red y Menú nunca muestran texto (Red
 * es llave inglesa, Menú es engranaje). `current = null` (Celda)
 * no activa ningún ítem.
 *
 * Los glifos son los SVG exactos de la vista viva (ViewIcons,
 * MD §7): casita, 4 barras, círculo de información, Wi-Fi,
 * hamburguesa en la principal; casita, deslizadores, 4 barras,
 * llave inglesa y engranaje en la del grupo Inicio. Trazo 2 en
 * todos salvo llave y engranaje (1,8), glifo de 23 dp, como en
 * la vista. Antes eran los Material Outlined equivalentes; el
 * usuario ordenó los iconos 100 % iguales a la vista («Y los
 * Iconos igual», 2026-11-30) y el MD §7 pide replicar los paths.
 *
 * Nota: la distancia al borde inferior (22 dp) no vive aquí: se aplica
 * en MainActivity con el token BottomBarOffset (ya en 22 dp).
 */
@Composable
fun PillBottomBar(
    current: NavDestination?,
    onNavigate: (NavDestination) -> Unit,
    variant: BottomBarVariant = BottomBarVariant.Main,
    modifier: Modifier = Modifier
) {
    val items: List<BarItem> = when (variant) {
        BottomBarVariant.Main -> listOf(
            BarItem(NavDestination.Home, ViewIcons.BarHome, true),
            BarItem(NavDestination.Signal, ViewIcons.BarSignal, true),
            BarItem(NavDestination.Info, ViewIcons.BarInfo, true),
            BarItem(NavDestination.Network, ViewIcons.BarWifi, true),
            BarItem(NavDestination.Menu, ViewIcons.BarMenu, true)
        )
        BottomBarVariant.HomeGroup -> listOf(
            BarItem(NavDestination.Home, ViewIcons.BarHome, true),
            BarItem(NavDestination.Bands, ViewIcons.BarTune, false),
            BarItem(NavDestination.Signal, ViewIcons.BarSignal, false),
            BarItem(NavDestination.Network, ViewIcons.BarWrench, false),
            BarItem(NavDestination.Menu, ViewIcons.BarGear, false)
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BottomBarHeight)
            // F-05 (360-F): sombra con el token CardElevation (14 dp),
            // como SheetCard; mismo valor, sin cambio visual.
            .shadow(CardElevation, PillShape)
            .background(BarSurface, PillShape)
            .border(BorderWidth, GlassBorder, PillShape)
            .padding(horizontal = SpaceXS),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for ((destination, icon, hasLabel) in items) {
            val active = destination == current
            // Fondo/borde/color del activo en .28s (vista viva); el
            // ítem se presiona como un botón (.97 + brillo 1.25).
            val reduced = LocalReducedMotion.current
            val itemBg by animateColorAsState(
                targetValue = if (active) Emerald.copy(alpha = MintActiveAlpha)
                else Color.Transparent,
                animationSpec = motionSpec(UiMs, CssEase, reduced),
                label = "barBg"
            )
            val iconTint by animateColorAsState(
                targetValue = if (active) Emerald else SecondaryText,
                animationSpec = motionSpec(UiMs, CssEase, reduced),
                label = "barTint"
            )
            // Borde del activo (.nav-item.active de la vista: borde
            // esmeralda 48 %); el alfa se anima igual que el fondo.
            val borderAlpha by animateFloatAsState(
                targetValue = if (active) 0.48f else 0f,
                animationSpec = motionSpec(UiMs, CssEase, reduced),
                label = "barBorder"
            )
            // C-A05 (auditoría integral): la sombra del activo
            // saltaba de 0 a 6 dp sin transición; ahora anima en
            // 280 ms con `CssEase`, como el fondo, el tinte y el
            // borde del ítem.
            val itemElevation by animateDpAsState(
                targetValue = if (active) 6.dp else 0.dp,
                animationSpec = motionSpec(UiMs, CssEase, reduced),
                label = "barElevation"
            )
            Row(
                modifier = Modifier
                    // Sombra del activo (.nav-item.active: 0 6px 16px
                    // esmeralda 20 %); el brillo interior superior ya
                    // lo aporta el cristal de la barra.
                    .shadow(
                        elevation = itemElevation,
                        shape = PillShape,
                        ambientColor = Emerald.copy(alpha = 0.20f),
                        spotColor = Emerald.copy(alpha = 0.20f)
                    )
                    .background(itemBg, PillShape)
                    .border(BorderWidth, Emerald.copy(alpha = borderAlpha), PillShape)
                    .pressEffect(
                        scale = 0.97f,
                        brighten = 0.10f,
                        shape = PillShape,
                        onClick = { onNavigate(destination) }
                    )
                    .padding(horizontal = PillPadding, vertical = SpaceXS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = destination.label,
                    // Glifo de la barra de la vista: 23×23 px (§7).
                    modifier = Modifier.size(23.dp),
                    tint = iconTint
                )
                // C-A05 (auditoría integral): la etiqueta del activo
                // se montaba/desmontaba sin animación y el ancho del
                // ítem saltaba, recolocando a los vecinos de golpe.
                // Ahora entra/sale con anchura + fundido en 280 ms
                // (`CssEase`), como el resto de la barra.
                AnimatedVisibility(
                    visible = active && hasLabel,
                    enter = fadeIn(animationSpec = motionSpec(UiMs, CssEase, reduced)) +
                        expandHorizontally(animationSpec = motionSpec(UiMs, CssEase, reduced)),
                    exit = fadeOut(animationSpec = motionSpec(UiMs, CssEase, reduced)) +
                        shrinkHorizontally(animationSpec = motionSpec(UiMs, CssEase, reduced))
                ) {
                    Text(
                        text = destination.label,
                        modifier = Modifier.padding(start = TabLabelGap),
                        color = Emerald,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontChip
                    )
                }
            }
        }
    }
}
