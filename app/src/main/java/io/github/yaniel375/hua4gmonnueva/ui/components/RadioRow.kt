package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeightLarge
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardElevation
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadioBorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadioDotInner
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadioDotSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadioRowPaddingH
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadioRowPaddingV
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadioUnselectedBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetSurfaceSecondary
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.TertiaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Fila de opción con punto de radio (C-18, unificación del Menú):
 * la misma fila que vivía copiada en Wi-Fi, Filtro MAC y APN, con
 * el texto a la izquierda y el punto a la derecha (22 dp, punto
 * esmeralda de 10 dp al elegir). Píldora de 52 dp mínimo; crece
 * si lleva subtítulo, para no recortar el texto.
 *
 * Superficie (F15): cristal (`glassSurface`) en las pantallas,
 * opaca (`SheetSurfaceSecondary`) dentro de las hojas
 * (`opaque = true`, APN). El aspecto de cada llamador es el mismo
 * que tenía su copia local.
 *
 * B-00: el relleno va DESPUÉS de `pressEffect` (como la píldora
 * ojo de Conexión). Antes iba antes, y el `.clip(PillShape)` de
 * `pressEffect` resolvía el estadio contra el área ya rellenada
 * y mordía ~9 dp del texto de las líneas fuera del centro
 * vertical («Preferir Wi-Fi» → «referir Wi-Fi» en captura real).
 * El clip de `pressEffect` no se toca: otros llamadores dependen
 * de él para la forma del velo de presión.
 *
 * B-06: 8 dp entre la columna de texto y el punto. B-07: con
 * `enabled = false` la etiqueta queda en blanco 60 % y el
 * subtítulo en blanco 45 % (`TertiaryText`), para que la etiqueta
 * no se confunda con el subtítulo (`SecondaryText`).
 */
@Composable
fun RadioRow(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    sub: String? = null,
    opaque: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ButtonHeightLarge)
            .shadow(CardElevation, PillShape)
            .then(
                if (opaque) {
                    Modifier
                        .background(SheetSurfaceSecondary, PillShape)
                        .border(BorderWidth, SheetBorder, PillShape)
                } else {
                    Modifier
                        .glassSurface(PillShape)
                        .border(BorderWidth, GlassBorder, PillShape)
                }
            )
            .pressEffect(
                scale = 0.98f,
                brighten = 0.08f,
                enabled = enabled,
                shape = PillShape,
                onClick = onClick
            )
            .padding(horizontal = RadioRowPaddingH, vertical = RadioRowPaddingV),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = if (enabled) White else White.copy(alpha = 0.60f),
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody
            )
            if (sub != null) {
                Text(
                    text = sub,
                    color = if (enabled) SecondaryText else TertiaryText,
                    fontFamily = Inter,
                    fontSize = FontHeaderSubtitle
                )
            }
        }
        Box(
            modifier = Modifier
                .size(RadioDotSize)
                .border(
                    RadioBorderWidth,
                    if (selected) Emerald else RadioUnselectedBorder,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(RadioDotInner)
                        .clip(CircleShape)
                        .background(Emerald)
                )
            }
        }
    }
}
