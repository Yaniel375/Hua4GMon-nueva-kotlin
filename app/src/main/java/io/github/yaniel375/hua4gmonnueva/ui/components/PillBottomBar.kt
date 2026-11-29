package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.navigation.NavDestination
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.BottomBarHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBottomAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassTopAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintActiveAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.TabLabelGap

/**
 * Barra inferior flotante en píldora (68 dp): 5 pestañas, solo la
 * activa muestra icono + texto, las demás solo icono. Igual que en
 * la app Python.
 */
@Composable
fun PillBottomBar(
    current: NavDestination,
    onNavigate: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(BottomBarHeight / 2)
    val glass = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = GlassTopAlpha),
            Color.White.copy(alpha = GlassBottomAlpha)
        ),
        start = Offset.Zero,
        end = Offset.Infinite
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BottomBarHeight)
            .clip(shape)
            .background(glass, shape)
            .border(BorderWidth, Color.White.copy(alpha = GlassBorderAlpha), shape)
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
                        if (active) Mint.copy(alpha = MintActiveAlpha) else Color.Transparent,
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
                    tint = if (active) Mint else SecondaryText
                )
                if (active) {
                    Text(
                        text = destination.label,
                        modifier = Modifier.padding(start = TabLabelGap),
                        color = Mint,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontChip
                    )
                }
            }
        }
    }
}
