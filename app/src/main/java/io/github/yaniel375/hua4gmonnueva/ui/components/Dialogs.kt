package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.PopupRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceM
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Las ventanas emergentes de la app, como hojas inferiores (.sheet) de
 * cristal (Fase 2, Etapa 1): mismo acabado que las tarjetas, radio
 * 24 dp, márgenes laterales e inferior de 20 dp, velo negro 55 %,
 * botones a 48 dp, sin tirador (la referencia no lo muestra).
 *
 * La API de llamada es EXACTAMENTE la misma que la de los AlertDialog
 * anteriores (mismos parámetros): las pantallas no se tocan. El
 * comportamiento de descarte también se conserva: tocar el velo,
 * deslizar hacia abajo o pulsar atrás llama a `onDismiss`.
 *
 * Sin animación de salida propia: al cerrarse, el llamador retira el
 * composable (la animación de apertura/cierre de las hojas es Etapa 3).
 * En Python las ventanas conservan el degradado sin desenfoque real;
 * aquí igual: el desenfoque es solo para tarjetas y fondo.
 */

/** Hoja de confirmación con botón «Atrás» a la izquierda. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    /** Confirmar en peligro (rojo): lo usa «Reiniciar el router» en Red. */
    confirmDanger: Boolean = false
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.55f),
        dragHandle = null,
        content = {
            SheetCard {
                SheetTitle(title)
                Spacer(Modifier.height(SpaceXS))
                SheetMessage(message)
                Spacer(Modifier.height(SpaceS))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpaceXS)
                ) {
                    CrystalButton(
                        text = "Atrás",
                        onClick = onDismiss,
                        height = ButtonHeight,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = confirmText,
                        onClick = onConfirm,
                        style = if (confirmDanger) ButtonStyle.Danger else ButtonStyle.Primary,
                        height = ButtonHeight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    )
}

/** Hoja informativa (ayuda del escáner, resultado de listas blancas). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    confirmText: String = "Cerrar"
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.55f),
        dragHandle = null,
        content = {
            SheetCard {
                SheetTitle(title)
                Spacer(Modifier.height(SpaceXS))
                SheetMessage(message)
                Spacer(Modifier.height(SpaceS))
                CrystalButton(
                    text = confirmText,
                    onClick = onDismiss,
                    style = ButtonStyle.Primary,
                    height = ButtonHeight,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

/**
 * Tarjeta de cristal de la hoja: radio 24 dp, márgenes 20 dp.
 * Pública para las hojas propias de cada pantalla (p. ej. la de
 * listas blancas en Red, que no es un diálogo genérico).
 */
@Composable
fun SheetCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = SpaceM, end = SpaceM, bottom = SpaceM)
            .glassSurface(RoundedCornerShape(PopupRadius))
            .padding(SpaceM)
    ) {
        content()
    }
}

/** Título de hoja (19 sp, negrita, como el `h3` de la referencia). */
@Composable
fun SheetTitle(text: String) {
    Text(
        text = text,
        color = White,
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        // TODO(Fase 2, Etapa 1): token de título de hoja (19 sp).
        fontSize = 19.sp
    )
}

/** Mensaje de hoja, con scroll si es largo. */
@Composable
fun SheetMessage(text: String) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Text(
            text = text,
            color = White,
            fontFamily = Inter,
            fontSize = FontBody
        )
    }
}

/** Botones del popup en fila (Confirmar / Atrás), para diálogos propios. */
@Composable
fun DialogButtons(
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        CrystalButton(
            text = "Atrás",
            onClick = onDismiss,
            height = ButtonHeight,
            modifier = Modifier.weight(1f)
        )
        CrystalButton(
            text = confirmText,
            onClick = onConfirm,
            style = ButtonStyle.Primary,
            height = ButtonHeight,
            modifier = Modifier.weight(1f)
        )
    }
}
