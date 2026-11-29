package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.components.BackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockPanel
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockUiState
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha

/**
 * Bandas: el MISMO panel de bloqueo de bandas que en Red, con el
 * mismo estado (BandLockUiState compartido desde MainActivity).
 * Es subpantalla de Inicio: la barra inferior marca Inicio.
 */
@Composable
fun BandsScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    bandLockState: BandLockUiState,
    onBack: () -> Unit
) {
    val snap by viewModel.snapshot.collectAsState()

    // El panel necesita el snapshot para las advertencias de Band Lock.
    LaunchedEffect(snap) { bandLockState.lastSnapshot = snap }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = { ScreenTitle(text = "Bandas") }
    ) {
        BandLockPanel(
            state = bandLockState,
            viewModel = viewModel
        )
        BackButton(onClick = onBack)
    }
}
