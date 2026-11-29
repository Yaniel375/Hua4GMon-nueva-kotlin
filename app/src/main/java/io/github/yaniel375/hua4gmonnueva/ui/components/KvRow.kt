package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.KvLabelWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.KvRowHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Fila «etiqueta: valor» de Información y de la tarjeta de estación.
 * Con `mono = true` el valor va en JetBrains Mono (valores técnicos:
 * PLMN, eNb:CID, CI, TAC, PCI, EARFCN, IMSI, Número).
 */
@Composable
fun KvRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    mono: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(KvRowHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.width(KvLabelWidth),
            color = SecondaryText,
            fontFamily = Inter,
            fontSize = FontBody
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            color = White,
            fontFamily = if (mono) JetBrainsMono else Inter,
            fontWeight = FontWeight.Bold,
            fontSize = FontBody,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
