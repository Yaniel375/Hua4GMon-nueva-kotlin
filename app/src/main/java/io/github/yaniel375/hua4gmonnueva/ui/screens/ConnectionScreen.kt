package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import io.github.yaniel375.hua4gmonnueva.data.ConnectionStatus
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.AppSettings
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.InfoDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.StatusText
import io.github.yaniel375.hua4gmonnueva.ui.connectionStatusText
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Black
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Conexión (ui/connection.py): formulario host / usuario / contraseña,
 * botón Conectar, estado y modo DEMO. El selector de idioma está
 * ELIMINADO: la app es solo español (decisión del usuario).
 *
 * La sesión Kotlin solo usa host y contraseña (createReal): el
 * usuario es siempre «admin» en el E8372h-153; el campo se guarda
 * como en Python, pero no se envía al router.
 */
@Composable
fun ConnectionScreen(
    viewModel: RouterViewModel,
    settings: AppSettings,
    isDemo: Boolean,
    onConnectReal: (host: String, username: String, password: String, remember: Boolean) -> Unit,
    onUseDemo: () -> Unit,
    onConnected: () -> Unit
) {
    var host by remember { mutableStateOf(settings.host) }
    var username by remember { mutableStateOf(settings.username) }
    var password by remember { mutableStateOf(settings.password) }
    var rememberMe by remember { mutableStateOf(settings.remember) }
    var showPassword by remember { mutableStateOf(false) }
    var awaitingConnection by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }

    val status by viewModel.status.collectAsState()
    val (statusText, statusColor) = connectionStatusText(status)
    val busy = status is ConnectionStatus.Connecting ||
        status is ConnectionStatus.Reconnecting

    // Al conectar (real o DEMO) se espera a Connected para entrar.
    LaunchedEffect(status, awaitingConnection) {
        if (!awaitingConnection) return@LaunchedEffect
        when (status) {
            ConnectionStatus.Connected -> {
                awaitingConnection = false
                onConnected()
            }
            is ConnectionStatus.Fatal -> {
                awaitingConnection = false
            }
            else -> {}
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScreenTitle(text = "Conexión", modifier = Modifier.weight(1f))
                IconButton(onClick = { showHelp = true }) {
                    Icon(
                        imageVector = AppIcons.Info,
                        contentDescription = "Ayuda",
                        modifier = Modifier.size(IconSize),
                        tint = SecondaryText
                    )
                }
            }
        }
    ) {
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                FieldLabel("Dirección del router")
                CrystalTextField(
                    value = host,
                    onValueChange = { host = it },
                    hint = "192.168.8.1",
                    keyboardType = KeyboardType.Uri,
                    modifier = Modifier.fillMaxWidth()
                )
                FieldLabel("Usuario")
                CrystalTextField(
                    value = username,
                    onValueChange = { username = it },
                    hint = "admin",
                    modifier = Modifier.fillMaxWidth()
                )
                FieldLabel("Contraseña")
                CrystalTextField(
                    value = password,
                    onValueChange = { password = it },
                    hint = "Contraseña del router",
                    password = !showPassword,
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) AppIcons.HidePassword else AppIcons.ShowPassword,
                                contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                                modifier = Modifier.size(IconSize),
                                tint = SecondaryText
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Mint,
                            uncheckedColor = SecondaryText,
                            checkmarkColor = Black
                        )
                    )
                    Text(
                        text = "Recordar contraseña",
                        color = White,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
        }
        StatusText(text = statusText, color = statusColor)
        CrystalButton(
            text = if (busy) "Conectando…" else "Conectar",
            onClick = {
                awaitingConnection = true
                onConnectReal(host.trim(), username.trim(), password, rememberMe)
            },
            style = ButtonStyle.Primary,
            enabled = !busy && host.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
        CrystalButton(
            text = "Usar modo DEMO",
            onClick = {
                awaitingConnection = true
                onUseDemo()
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "El modo DEMO usa datos simulados, sin router. " +
                "Conéctate al Wi-Fi del router y escribe su dirección " +
                "para ver los datos reales.",
            modifier = Modifier.padding(top = SpaceXS),
            color = SecondaryText,
            fontFamily = Inter,
            fontSize = FontBody
        )
    }
    if (showHelp) {
        InfoDialog(
            title = "Ayuda de conexión",
            message = "Conéctate al Wi-Fi del router Huawei (normalmente " +
                "192.168.8.1) y escribe la contraseña de administrador " +
                "del router (por defecto, «admin»).\n\n" +
                "Si no tienes el router a mano, usa el modo DEMO: " +
                "los datos son simulados, pero la interfaz es la misma.",
            onDismiss = { showHelp = false }
        )
    }
}
