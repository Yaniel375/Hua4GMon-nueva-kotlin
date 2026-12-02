package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.viewModelScope
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockPanel
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockUiState
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Bandas, como la vista interactiva v32 (#scr-bandas): cabecera con
 * Atrás circular + «Bandas», subtítulo propio, la MISMA lista de 6
 * filas de Red (mismo BandLockUiState compartido, mismo interruptor
 * 42×24 dp, mismos datos) en una sola tarjeta SIN cabecera de
 * sección, SIN «Bandas actuales», SIN instrucción, SIN línea
 * «Estado» y SIN tarjeta «Acciones». Debajo: línea de conteo y
 * botones «Aplicar fijación» / «Quitar fijación», con la misma
 * hoja de confirmación que Red (con los avisos de `lockWarnings`).
 *
 * La fijación es REAL (misma operación que en Red): «Aplicar
 * fijación» aplica las bandas elegidas al router; sin ninguna
 * marcada, vuelve a AUTO (es lo que hace real el hero «Libre» de
 * la vista). «Quitar fijación» también vuelve a AUTO. Al confirmar
 * el router, se avisa con el toast de la vista y se vuelve a Inicio
 * (el hero lee la configuración viva). Si el router no confirma o
 * falla, se queda en Bandas y el error se muestra en rojo en la
 * línea de conteo (la vista no tiene caso de error; la app real
 * necesita uno).
 */
@Composable
fun BandsScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    bandLockState: BandLockUiState,
    onBack: () -> Unit,
    onApplied: () -> Unit
) {
    val snap by viewModel.snapshot.collectAsState()
    val toastHost = LocalToastHost.current
    var applyError by remember { mutableStateOf<String?>(null) }

    // El panel necesita el snapshot para las advertencias de Band Lock.
    LaunchedEffect(snap) { bandLockState.lastSnapshot = snap }
    // Como en Red (2026-11-30): las bandas aparecen siempre al
    // entrar, sin pulsar Actualizar; comparten el mismo estado.
    LaunchedEffect(Unit) {
        bandLockState.refreshConfig(viewModel, viewModel.viewModelScope, announce = false)
    }
    // El error se borra al cambiar la selección.
    LaunchedEffect(bandLockState.selected) { applyError = null }

    // El toast de éxito lo muestra esta pantalla y lo consume: el
    // panel lo pondría en su LaunchedEffect, pero al navegar a Inicio
    // en onDone el panel ya no está en composición.
    fun showSuccessToast() {
        bandLockState.toastText?.let {
            toastHost.show(it)
            bandLockState.clearToast()
        }
    }

    val chosen = bandLockState.selected.sorted()
    val countText = buildAnnotatedString {
        when {
            // Carga inicial (o relectura tras error): la lista aún no
            // se conoce; no afirmar AUTO antes de leer el router.
            bandLockState.bands.isEmpty() && bandLockState.busy -> append(
                "Leyendo la configuración del router…"
            )
            chosen.isEmpty() -> append(
                "Ninguna banda marcada: el módem elige automáticamente."
            )
            chosen.size == 1 -> {
                append("1 banda marcada: ")
                withStyle(SpanStyle(color = White, fontWeight = FontWeight.Bold)) {
                    append("B${chosen[0]}")
                }
                append(". Pulsa «Aplicar fijación» para fijarla.")
            }
            else -> {
                append("${chosen.size} bandas marcadas: ")
                chosen.forEachIndexed { index, band ->
                    if (index > 0) append(" + ")
                    withStyle(SpanStyle(color = White, fontWeight = FontWeight.Bold)) {
                        append("B$band")
                    }
                }
                append(". Pulsa «Aplicar fijación» para fijarlas.")
            }
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = Emerald,
        glowAlpha = GlowAlpha,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = onBack)
                ScreenTitle(
                    text = "Bandas",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                // A-V01 (auditoría integral): el subtítulo era el
                // único en 14 sp Regular (`FontBody`); ahora sigue
                // el patrón de las otras 13 cabeceras (Medium
                // 13,5 sp, `FontHeaderSubtitle`).
                text = "Fija una o varias bandas LTE. El módem dejará de saltar " +
                    "entre bandas y se quedará en las marcadas.",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = FontHeaderSubtitle
            )
        }
    ) {
        BandLockPanel(
            state = bandLockState,
            viewModel = viewModel,
            rowsOnly = true,
            modifier = Modifier.staggeredEnter(0)
        )
        if (applyError != null) {
            Text(
                text = applyError!!,
                color = Red,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            )
        } else {
            Text(
                text = countText,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontBody,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            )
        }
        CrystalButton(
            text = "Aplicar fijación",
            onClick = {
                applyError = null
                // viewModelScope: la relectura tras aplicar sobrevive
                // a la navegación a Inicio.
                val done: (Boolean) -> Unit = { ok ->
                    if (ok) {
                        showSuccessToast()
                        onApplied()
                    } else {
                        applyError = bandLockState.status
                    }
                }
                if (bandLockState.selected.isEmpty()) {
                    // Sin ninguna marcada, «Aplicar» vuelve a AUTO.
                    bandLockState.requestAuto(viewModel, viewModel.viewModelScope, done)
                } else {
                    bandLockState.requestApply(viewModel, viewModel.viewModelScope, done)
                }
            },
            style = ButtonStyle.Primary,
            enabled = !bandLockState.busy,
            modifier = Modifier.fillMaxWidth().staggeredEnter(2)
        )
        CrystalButton(
            text = "Quitar fijación",
            onClick = {
                applyError = null
                bandLockState.requestAuto(viewModel, viewModel.viewModelScope) { ok ->
                    if (ok) {
                        showSuccessToast()
                        onApplied()
                    } else {
                        applyError = bandLockState.status
                    }
                }
            },
            enabled = !bandLockState.busy,
            modifier = Modifier.fillMaxWidth().staggeredEnter(3)
        )
    }
}
