package io.github.yaniel375.hua4gmonnueva.ui.screens

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSectionTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Celda, como la vista interactiva v32 (#scr-celda): cabecera con
 * Atrás circular + «Celda», texto de apoyo, tarjeta «Celda objetivo»
 * (baldosa de pin en cian) con PCI y EARFCN, error rojo oculto BAJO
 * la tarjeta con los textos exactos de la vista, y botones
 * «Fijar celda» / «Quitar fijación» a 48 px.
 *
 * SOLO validación local (PCI 0–503, EARFCN 0–262143): NO aplica
 * ningún bloqueo al router. Sin aviso ámbar, sin hoja de
 * confirmación, sin estado «aplicando». Los valores iniciales NO
 * son fijos: vienen de la sesión viva (PCI/EARFCN actuales) o
 * quedan vacíos si no hay dato; «Quitar fijación» los restaura a
 * esos valores vivos. Al fijar, el hero de Inicio muestra
 * «Celda fijada» y se vuelve a Inicio.
 */
@Composable
fun CellScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit,
    onFixed: (pci: Int, earfcn: Int) -> Unit,
    onCleared: () -> Unit
) {
    val snap by viewModel.snapshot.collectAsState()
    val toastHost = LocalToastHost.current
    val pciFocus = remember { FocusRequester() }
    val earfcnFocus = remember { FocusRequester() }
    var pciText by remember { mutableStateOf("") }
    var earfcnText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    // Valores iniciales de la sesión viva (una sola vez: no se pisa
    // lo que el usuario ya escribió).
    LaunchedEffect(snap?.pci) {
        if (pciText.isEmpty()) {
            snap?.pci?.let { pciText = it.toString() }
        }
    }
    LaunchedEffect(snap?.earfcn) {
        if (earfcnText.isEmpty()) {
            snap?.earfcn?.let { earfcnText = it.toString() }
        }
    }

    fun fixCell() {
        val pci = pciText.trim().toIntOrNull()
        if (pci == null || pci !in 0..503) {
            error = "PCI no válido: escribe un número entero entre 0 y 503."
            pciFocus.requestFocus()
            return
        }
        val earfcn = earfcnText.trim().toIntOrNull()
        if (earfcn == null || earfcn !in 0..262143) {
            error = "EARFCN no válido: escribe un número entero entre 0 y 262143."
            earfcnFocus.requestFocus()
            return
        }
        error = null
        toastHost.show("Celda fijada · PCI $pci · EARFCN $earfcn")
        onFixed(pci, earfcn)
    }

    fun clearFixation() {
        error = null
        pciText = snap?.pci?.toString() ?: ""
        earfcnText = snap?.earfcn?.toString() ?: ""
        toastHost.show("Fijación de celda retirada")
        onCleared()
    }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = onBack)
                ScreenTitle(
                    text = "Celda",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Fija el módem a una celda concreta por su PCI y su EARFCN. " +
                    "Útil para quedarte en la torre con mejor señal.",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontBody
            )
        }
    ) {
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(0)) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                // Cabecera interior: baldosa 36 dp con pin en cian.
                // Vista viva (build c3e6d443): toda la cabecera
                // (baldosa + título) queda centrada como grupo.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(IconTileSize)
                            .clip(RoundedCornerShape(11.dp))
                            .glassSurface(RoundedCornerShape(11.dp))
                            .border(BorderWidth, GlassBorder, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Pin,
                            contentDescription = null,
                            modifier = Modifier.size(IconTileIconSize),
                            tint = Emerald
                        )
                    }
                    Text(
                        text = "Celda objetivo",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = FontSectionTitle,
                        modifier = Modifier.padding(start = SpaceXS)
                    )
                }
                Text(
                    text = "PCI",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = FontLabel,
                    letterSpacing = LabelTracking
                )
                CrystalTextField(
                    value = pciText,
                    onValueChange = { pciText = it.filter { c -> c.isDigit() } },
                    keyboardType = KeyboardType.Number,
                    focusRequester = pciFocus,
                    fontFamily = JetBrainsMono,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "EARFCN",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = FontLabel,
                    letterSpacing = LabelTracking
                )
                CrystalTextField(
                    value = earfcnText,
                    onValueChange = { earfcnText = it.filter { c -> c.isDigit() } },
                    keyboardType = KeyboardType.Number,
                    focusRequester = earfcnFocus,
                    fontFamily = JetBrainsMono,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (error != null) {
            Text(
                text = error!!,
                color = Red,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            )
        }
        CrystalButton(
            text = "Fijar celda",
            onClick = { fixCell() },
            style = ButtonStyle.Primary,
            modifier = Modifier.fillMaxWidth().staggeredEnter(2)
        )
        CrystalButton(
            text = "Quitar fijación",
            onClick = { clearFixation() },
            modifier = Modifier.fillMaxWidth().staggeredEnter(3)
        )
    }
}
