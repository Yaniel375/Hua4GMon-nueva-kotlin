package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.ui.navigation.NavDestination
import io.github.yaniel375.hua4gmonnueva.ui.theme.BottomBarHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintActiveAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.TabLabelGap

/**
 * Barra inferior flotante en píldora (68 dp): 5 pestañas, solo la
 * activa muestra icono + texto en esmeralda, las demás solo icono.
 * Usa el mismo cristal gris que las tarjetas. Igual que en la app
 * Python.
 *
 * Nota: la distancia al borde inferior (22 dp) no vive aquí: se aplica
 * en MainActivity con el token BottomBarOffset (ya en 22 dp).
 */
@Composable
fun PillBottomBar(
    current: NavDestination,
    onNavigate: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BottomBarHeight)
            .glassSurface(PillShape)
            .padding(horizontal = SpaceXS),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (destination in NavDestination.entries.filter { it.showInBottomBar }) {
            val active = destination == current
            Row(
                modifier = Modifier
                    .clip(PillShape)
                    .background(
                        if (active) Emerald.copy(alpha = MintActiveAlpha) else Color.Transparent,
                        PillShape
                    )
                    .clickable { onNavigate(destination) }
                    .padding(horizontal = PillPadding, vertical = SpaceXS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = destination.icon,
                    contentDescription = destination.label,
                    modifier = Modifier.size(IconSize),
                    tint = if (active) Emerald else SecondaryText
                )
                if (active) {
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
