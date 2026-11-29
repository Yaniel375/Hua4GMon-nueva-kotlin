package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.DialogBackground
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.PopupShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Las ventanas emergentes de la app (radio 24 dp, fondo cristal
 * oscuro). En Python conservan el degradado sin desenfoque real;
 * aquí igual: el desenfoque es solo para tarjetas y fondo.
 */

/** Diálogo de confirmación con botón «Atrás» a la izquierda. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                color = White,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontBody
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = message,
                    color = White,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
        },
        confirmButton = {
            CrystalButton(
                text = confirmText,
                onClick = onConfirm,
                style = ButtonStyle.Primary,
                height = ButtonHeight
            )
        },
        dismissButton = {
            CrystalButton(
                text = "Atrás",
                onClick = onDismiss,
                height = ButtonHeight
            )
        },
        containerColor = DialogBackground,
        shape = PopupShape
    )
}

/** Diálogo informativo (ayuda del escáner, resultado de listas blancas). */
@Composable
fun InfoDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                color = White,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontBody
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = message,
                    color = White,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
        },
        confirmButton = {
            CrystalButton(
                text = "Cerrar",
                onClick = onDismiss,
                style = ButtonStyle.Primary,
                height = ButtonHeight
            )
        },
        containerColor = DialogBackground,
        shape = PopupShape
    )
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
