package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.NavDestination
import io.github.yaniel375.hua4gmonnueva.ui.theme.BottomBarHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconSize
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
 * Usa el mismo cristal gris que las tarjetas. Igual que en la app
 * Python.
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
 * Los glifos son los Material Outlined de la familia única de la
 * app (Home, Tune, Signal, Build, Settings): el chat de diseño
 * sugirió replicar los paths SVG de la vista, pero el usuario
 * ordenó una sola familia de iconos ya incluidos, sin dibujos
 * hechos a mano.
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
        BottomBarVariant.Main -> NavDestination.entries
            .filter { it.showInBottomBar }
            .map { BarItem(it, it.icon, true) }
        BottomBarVariant.HomeGroup -> listOf(
            BarItem(NavDestination.Home, AppIcons.Home, true),
            BarItem(NavDestination.Bands, AppIcons.Tune, false),
            BarItem(NavDestination.Signal, AppIcons.Signal, false),
            BarItem(NavDestination.Network, AppIcons.Wrench, false),
            BarItem(NavDestination.Menu, AppIcons.Gear, false)
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BottomBarHeight)
            .glassSurface(PillShape)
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
            Row(
                modifier = Modifier
                    .background(itemBg, PillShape)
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
                    modifier = Modifier.size(IconSize),
                    tint = iconTint
                )
                if (active && hasLabel) {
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
