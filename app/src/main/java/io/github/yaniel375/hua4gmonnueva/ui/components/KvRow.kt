package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.KvRowHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Fila «etiqueta: valor» de Información y de la tarjeta de estación.
 * Con `mono = true` el valor va en JetBrains Mono (valores técnicos:
 * PLMN, eNb:CID, CI, TAC, PCI, EARFCN, IMSI, Número).
 *
 * Como las filas `.kv` de la vista: sin ancho fijo de etiqueta (toma
 * su ancho natural), alineación por línea base y valor no-mono en
 * peso 600 (SemiBold) y mono en 400 (Normal).
 *
 * La variante compacta de Información (tanda 2, vista §11) pasa
 * `keySize = 13.sp`, `valueSize = 13.5.sp` (mono 12.5.sp) y
 * `height = null` (la fila la fija el relleno vertical del llamador).
 */
@Composable
fun KvRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    mono: Boolean = false,
    keySize: TextUnit = FontBody,
    valueSize: TextUnit = FontBody,
    height: Dp? = KvRowHeight
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height) else Modifier)
    ) {
        Text(
            text = label,
            modifier = Modifier.alignByBaseline(),
            color = SecondaryText,
            fontFamily = Inter,
            fontSize = keySize,
            maxLines = 1,
            // F-03 (360-F): con `maxLines = 1` y sin `overflow` el
            // corte era en seco (Clip, a mitad de glifo); el valor
            // ya llevaba Ellipsis (F26).
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f).alignByBaseline(),
            color = White,
            fontFamily = if (mono) JetBrainsMono else Inter,
            fontWeight = if (mono) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = valueSize,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
