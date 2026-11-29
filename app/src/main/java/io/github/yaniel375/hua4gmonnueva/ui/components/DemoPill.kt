package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.DemoDotSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.DemoPillHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS

/**
 * Pastilla «DEMO · datos simulados» (Fase 2 de la auditoría).
 * Visible en las 8 pantallas cuando el modo DEMO está activo;
 * al conectar al router real se quita de todas.
 *
 * Medidas de la referencia (banner DEMO): 44 dp de alto mínimo,
 * padding 10 × 16 dp, punto ámbar de 9 dp, fondo ámbar .14 + borde
 * ámbar .45. El punto pulsante es animación (Etapa 3): por ahora el
 * punto es estático.
 */
@Composable
fun DemoPill(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(DemoPillHeight)
            .clip(PillShape)
            .background(Amber.copy(alpha = AmberGlassAlpha), PillShape)
            .border(BorderWidth, Amber.copy(alpha = AmberBorderAlpha), PillShape),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceXS)
        ) {
            Box(
                Modifier
                    .size(DemoDotSize)
                    .clip(CircleShape)
                    .background(Amber)
            )
            Text(
                text = "DEMO · datos simulados",
                color = Amber,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontBody
            )
        }
    }
}
