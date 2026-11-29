package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.Lavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS

/**
 * Encabezado de sección único: etiqueta pequeña en MAYÚSCULAS,
 * color lavanda, con espaciado de letra. Todas las pantallas usan
 * este componente; en la app Python había tres formas distintas.
 */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        modifier = modifier.padding(bottom = SpaceXS),
        color = Lavender,
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = FontLabel,
        letterSpacing = LabelTracking
    )
}
