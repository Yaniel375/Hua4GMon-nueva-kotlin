package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import io.github.yaniel375.hua4gmonnueva.ui.components.BackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.StatusText
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberBorderAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.AmberGlassAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS

/**
 * Celda (ui/cell.py): SOLO validación local de PCI (0–503) y
 * EARFCN (0–262143). NO aplica ningún bloqueo al router: el
 * bloqueo de celda no está verificado en el E8372h-153 y la
 * pantalla lo dice en texto, junto al título.
 */
@Composable
fun CellScreen(
    isDemo: Boolean,
    onBack: () -> Unit
) {
    var pciText by remember { mutableStateOf("") }
    var earfcnText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var resultOk by remember { mutableStateOf(false) }

    fun validate() {
        val pci = pciText.trim().toIntOrNull()
        val earfcn = earfcnText.trim().toIntOrNull()
        val errors = mutableListOf<String>()
        if (pci == null || pci !in 0..503) {
            errors.add("PCI debe ser un número entre 0 y 503.")
        }
        if (earfcn == null || earfcn !in 0..262143) {
            errors.add("EARFCN debe ser un número entre 0 y 262143.")
        }
        if (errors.isEmpty()) {
            result = "PCI $pci y EARFCN $earfcn son válidos."
            resultOk = true
        } else {
            result = errors.joinToString("\n")
            resultOk = false
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = { ScreenTitle(text = "Celda") }
    ) {
        // Aviso visible junto al título: solo validación local.
        Text(
            text = "Solo validación local: esta pantalla NO aplica ningún " +
                "bloqueo al router. El bloqueo de celda no está " +
                "verificado en el E8372h-153.",
            modifier = Modifier
                .fillMaxWidth()
                .clip(FieldShape)
                .background(Amber.copy(alpha = AmberGlassAlpha))
                .border(BorderWidth, Amber.copy(alpha = AmberBorderAlpha), FieldShape)
                .padding(SpaceS),
            color = Amber,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = FontBody
        )
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                FieldLabel("PCI (0–503)")
                CrystalTextField(
                    value = pciText,
                    onValueChange = { pciText = it.filter { c -> c.isDigit() } },
                    hint = "Ej.: 287",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth()
                )
                FieldLabel("EARFCN (0–262143)")
                CrystalTextField(
                    value = earfcnText,
                    onValueChange = { earfcnText = it.filter { c -> c.isDigit() } },
                    hint = "Ej.: 1300",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Validar celda",
                    onClick = { validate() },
                    style = ButtonStyle.Primary,
                    modifier = Modifier.fillMaxWidth()
                )
                if (result.isNotEmpty()) {
                    StatusText(
                        text = result,
                        color = if (resultOk) Mint else Red
                    )
                }
            }
        }
        BackButton(onClick = onBack)
    }
}
