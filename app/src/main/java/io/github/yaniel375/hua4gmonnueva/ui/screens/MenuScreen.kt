package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import io.github.yaniel375.hua4gmonnueva.data.AppVersion
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.SurveyHelpEs
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.InfoDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.DialogBackground
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.PopupShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import kotlinx.coroutines.launch

/**
 * Menú (ui/menu.py): filas con iconos (una sola familia),
 * escáner de celdas con su popup, tema (solo informativo:
 * negro cristalino) y Desconectar.
 */
@Composable
fun MenuScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onDisconnect: () -> Unit
) {
    var showScanner by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showDisconnect by remember { mutableStateOf(false) }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = { ScreenTitle(text = "Menú") }
    ) {
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                MenuRow(
                    icon = AppIcons.Radar,
                    label = "Escáner de celdas",
                    sub = "Busca celdas vecinas y compara su señal",
                    onClick = { showScanner = true }
                )
                MenuRow(
                    icon = AppIcons.Palette,
                    label = "Tema",
                    sub = "Negro cristalino",
                    onClick = { showTheme = true }
                )
                MenuRow(
                    icon = AppIcons.Info,
                    label = "Acerca de",
                    sub = "Hua4GMon-nueva v$AppVersion",
                    onClick = { showAbout = true }
                )
                MenuRow(
                    icon = AppIcons.Logout,
                    label = "Desconectar",
                    sub = "Volver a la pantalla de conexión",
                    danger = true,
                    onClick = { showDisconnect = true }
                )
            }
        }
        Text(
            text = "Hua4GMon · v$AppVersion",
            modifier = Modifier.padding(top = SpaceXS),
            color = SecondaryText,
            fontFamily = Inter,
            fontSize = FontBody
        )
    }
    if (showScanner) {
        ScannerDialog(viewModel = viewModel, onDismiss = { showScanner = false })
    }
    if (showTheme) {
        InfoDialog(
            title = "Tema",
            message = "Negro cristalino (único tema disponible).\n\n" +
                "Fondo negro, tarjetas de cristal, acento verde menta y lavanda.",
            onDismiss = { showTheme = false }
        )
    }
    if (showAbout) {
        InfoDialog(
            title = "Acerca de",
            message = "Hua4GMon-nueva v$AppVersion\n\n" +
                "Monitor LTE / 5G NSA para el router Huawei E8372h-153.\n" +
                "Kotlin + Jetpack Compose.",
            onDismiss = { showAbout = false }
        )
    }
    if (showDisconnect) {
        ConfirmDialog(
            title = "Desconectar",
            message = "¿Desconectar del router y volver a la pantalla de conexión?",
            confirmText = "Desconectar",
            onConfirm = {
                showDisconnect = false
                onDisconnect()
            },
            onDismiss = { showDisconnect = false }
        )
    }
}

/** Una fila del menú: icono, título y subtítulo. */
@Composable
private fun MenuRow(
    icon: ImageVector,
    label: String,
    sub: String,
    onClick: () -> Unit,
    danger: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = SpaceXS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(IconSize),
            tint = if (danger) Red else Mint
        )
        Column(modifier = Modifier.padding(start = SpaceXS)) {
            Text(
                text = label,
                color = if (danger) Red else White,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontBody
            )
            Text(
                text = sub,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontBody
            )
        }
    }
}

/**
 * Popup del escáner de celdas (core/scanner.py): iniciar/detener,
 * buscar redes, ver informe y ayuda. Mientras escanea, cada
 * snapshot nuevo se observa (Survey.observe).
 */
@Composable
private fun ScannerDialog(
    viewModel: RouterViewModel,
    onDismiss: () -> Unit
) {
    val snap by viewModel.snapshot.collectAsState()
    val survey = viewModel.survey
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(survey.running) }
    var status by remember { mutableStateOf("") }
    var showReport by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(snap) {
        if (survey.running) {
            snap?.let { survey.observe(it) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Escáner de celdas",
                color = White,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = FontBody
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                Text(
                    text = if (running) "Escaneo en curso" else "Escaneo detenido",
                    color = if (running) Mint else SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
                Text(
                    text = "Celdas observadas: ${survey.ranked().size}",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
                if (status.isNotEmpty()) {
                    Text(
                        text = status,
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
                CrystalButton(
                    text = if (running) "Detener" else "Iniciar",
                    onClick = {
                        if (running) {
                            survey.stop()
                            running = false
                        } else {
                            survey.start()
                            running = true
                        }
                    },
                    style = ButtonStyle.Primary,
                    height = ButtonHeight,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Buscar redes",
                    onClick = {
                        if (busy) return@CrystalButton
                        busy = true
                        status = "Buscando redes…"
                        scope.launch {
                            try {
                                val (dumps, errors) = viewModel.discoverNetworks()
                                status = if (errors.isEmpty()) {
                                    "Búsqueda terminada: ${dumps.size} respuestas."
                                } else {
                                    "Búsqueda terminada con ${errors.size} errores."
                                }
                            } catch (e: Exception) {
                                status = "Error: ${humanizeError(e)}"
                            } finally {
                                busy = false
                            }
                        }
                    },
                    height = ButtonHeight,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Ver informe",
                    onClick = { showReport = true },
                    height = ButtonHeight,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Ayuda",
                    onClick = { showHelp = true },
                    height = ButtonHeight,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Cerrar",
                    onClick = onDismiss,
                    height = ButtonHeight,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {},
        containerColor = DialogBackground,
        shape = PopupShape
    )
    if (showReport) {
        InfoDialog(
            title = "Informe del escáner",
            message = survey.report(),
            onDismiss = { showReport = false }
        )
    }
    if (showHelp) {
        InfoDialog(
            title = "Ayuda del escáner",
            message = SurveyHelpEs,
            onDismiss = { showHelp = false }
        )
    }
}
