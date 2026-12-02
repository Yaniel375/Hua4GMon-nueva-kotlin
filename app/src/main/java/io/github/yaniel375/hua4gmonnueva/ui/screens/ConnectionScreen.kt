package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.data.ConnectionStatus
import io.github.yaniel375.hua4gmonnueva.data.RouterSocketBinder
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.discoverRouter
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.AppSettings
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.InfoDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.ToggleSwitch
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeightLarge
import io.github.yaniel375.hua4gmonnueva.ui.theme.ConnectionFieldBackground
import io.github.yaniel375.hua4gmonnueva.ui.theme.DividerHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontButton
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontCaption
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Conexión (vista viva v32, `#scr-conexion`): pantalla inicial sin
 * barra inferior; cabecera «Conexión» + «Inicia sesión en tu router
 * Huawei» + baldosa de Wi-Fi; una tarjeta con host + «Buscar»,
 * usuario y contraseña (vacía al arrancar); «Conectar» esmeralda y
 * fila «Modo de prueba» + «Ayuda».
 *
 * El error es un solo texto rojo dentro de la tarjeta, bajo la
 * contraseña: validación de campos vacíos (en orden, con focus al
 * campo) o el error real de la conexión (red, credenciales, sesión).
 * La vista no tiene estado «conectando» ni error de credenciales/red:
 * la app real añade el conectando (botón deshabilitado + «Conectando…»)
 * y los errores reales en ese mismo sitio. «Buscar» es búsqueda real
 * (Discovery.kt, con amarre a la Wi-Fi); si no aparece el router,
 * error en el mismo sitio. «Modo de prueba» activa el modo DEMO
 * (mismo estado que el interruptor «Modo demo» del Menú, que llega
 * con la pantalla Menú) y va a Inicio con datos simulados.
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
    passwordPrefill: String? = null,
    onPasswordPrefillConsumed: () -> Unit = {},
    onConnectReal: (host: String, username: String, password: String, remember: Boolean) -> Unit,
    onUseDemo: () -> Unit,
    onConnected: () -> Unit
) {
    val context = LocalContext.current
    val toastHost = LocalToastHost.current
    val scope = rememberCoroutineScope()
    var host by remember { mutableStateOf(settings.host) }
    var username by remember { mutableStateOf(settings.username) }
    // La contraseña solo viene rellena si el usuario activó
    // «Guardar contraseña» (vista viva §8): si no, empieza vacía.
    var password by remember {
        mutableStateOf(
            if (settings.remember && settings.passwordSaved) settings.password else ""
        )
    }
    var savePassword by remember { mutableStateOf(settings.remember) }
    // Al entrar (p. ej. tras desconectar) el campo arranca vacío si
    // no hay contraseña guardada, y relleno si la hay (C-M6): la
    // composición puede reutilizarse al volver, así que no basta con
    // el valor inicial del `remember`.
    LaunchedEffect(Unit) {
        password =
            if (settings.remember && settings.passwordSaved) settings.password else ""
    }
    // Contraseña nueva tras cambiarla en el Menú (M-M8): prellena el
    // campo siempre; se consume una sola vez en MainActivity.
    LaunchedEffect(passwordPrefill) {
        val prefill = passwordPrefill
        if (prefill != null) {
            password = prefill
            onPasswordPrefillConsumed()
        }
    }
    var showPassword by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var searching by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var awaitingConnection by remember { mutableStateOf(false) }
    var pendingDemo by remember { mutableStateOf(false) }
    val hostFocus = remember { FocusRequester() }
    val userFocus = remember { FocusRequester() }
    val passFocus = remember { FocusRequester() }

    val status by viewModel.status.collectAsState()
    val busy = status is ConnectionStatus.Connecting ||
        status is ConnectionStatus.Reconnecting

    // Al conectar (real o DEMO) se espera a Connected para entrar.
    // `status` es una propiedad delegada y el smart cast no aplica
    // sobre ella: se copia a una variable local antes del when.
    LaunchedEffect(status, awaitingConnection) {
        if (!awaitingConnection) return@LaunchedEffect
        val currentStatus = status
        when (currentStatus) {
            ConnectionStatus.Connected -> {
                awaitingConnection = false
                if (!pendingDemo) {
                    toastHost.show("Conectado al router ${host.trim()}")
                }
                pendingDemo = false
                onConnected()
            }
            is ConnectionStatus.Fatal -> {
                awaitingConnection = false
                pendingDemo = false
                errorText = humanizeError(currentStatus.error)
            }
            else -> {}
        }
    }

    /** Validación de campos vacíos, en orden, con focus al campo. */
    fun validate(): Boolean {
        return when {
            host.isBlank() -> {
                errorText = "Escribe la IP o el host del router."
                hostFocus.requestFocus()
                false
            }
            username.isBlank() -> {
                errorText = "Escribe el usuario del router."
                userFocus.requestFocus()
                false
            }
            password.isBlank() -> {
                errorText = "Escribe la contraseña del router."
                passFocus.requestFocus()
                false
            }
            else -> {
                errorText = null
                true
            }
        }
    }

    /** Búsqueda real del router en la red local (Discovery.kt). */
    fun searchRouter() {
        if (searching || busy) return
        searching = true
        errorText = null
        scope.launch {
            val bindHost = host.trim().ifEmpty { "192.168.8.1" }
            val binder = RouterSocketBinder(context)
            val factory = runCatching { binder.socketFactory(bindHost) }.getOrNull()
            val found = runCatching { discoverRouter(socketFactory = factory) }.getOrNull()
            binder.releaseWifiRequest()
            searching = false
            if (found != null) {
                host = found.ip
                toastHost.show("Router encontrado en ${found.ip}")
            } else {
                errorText = "No se encontró ningún router Huawei en tu red."
            }
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        centerContent = true,
        // Sin barra inferior en Conexión: no se reserva su zona.
        reserveBarSpace = false,
        // C-A06 (auditoría integral): con el teclado abierto, el
        // área con scroll se encoge para que «Conectar» no quede
        // tapado (los campos host/usuario/contraseña están arriba
        // y el botón abajo, en un contenido corto sin recorrido
        // de scroll).
        imePadding = true,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    ScreenTitle(text = "Conexión")
                    Text(
                        text = "Inicia sesión en tu router Huawei",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = FontHeaderSubtitle
                    )
                }
                Box(
                    modifier = Modifier
                        .size(ButtonHeight)
                        .clip(FieldShape)
                        .glassSurface(FieldShape)
                        .border(BorderWidth, GlassBorder, FieldShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ViewIcons.ConnectionTile,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = Emerald
                    )
                }
            }
        }
    ) {
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(0)) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
                FieldLabel("IP o host del router")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CrystalTextField(
                        value = host,
                        onValueChange = { host = it; errorText = null },
                        hint = "192.168.8.1",
                        keyboardType = KeyboardType.Uri,
                        leadingIcon = AppIcons.Network,
                        focusRequester = hostFocus,
                        fontFamily = JetBrainsMono,
                        height = ButtonHeightLarge,
                        containerColor = ConnectionFieldBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(SpaceXS))
                    CrystalButton(
                        text = if (searching) "Buscando…" else "Buscar",
                        icon = AppIcons.Search,
                        onClick = { searchRouter() },
                        enabled = !busy && !searching
                    )
                }
                FieldLabel("Usuario")
                CrystalTextField(
                    value = username,
                    onValueChange = { username = it; errorText = null },
                    hint = "admin",
                    leadingIcon = AppIcons.Person,
                    focusRequester = userFocus,
                    fontFamily = JetBrainsMono,
                    height = ButtonHeightLarge,
                    containerColor = ConnectionFieldBackground,
                    modifier = Modifier.fillMaxWidth()
                )
                FieldLabel("Contraseña")
                CrystalTextField(
                    value = password,
                    onValueChange = { password = it; errorText = null },
                    hint = "Contraseña del router",
                    password = !showPassword,
                    leadingIcon = ViewIcons.Lock,
                    focusRequester = passFocus,
                    fontFamily = JetBrainsMono,
                    height = ButtonHeightLarge,
                    containerColor = ConnectionFieldBackground,
                    trailingIcon = {
                        // Píldora de cristal con ojo + texto (vista
                        // viva `.fld-btn`, CSS :795-813): mismo ojo
                        // en ambos estados, como la vista.
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .glassSurface(PillShape)
                                .pressEffect(
                                    shape = PillShape,
                                    onClick = { showPassword = !showPassword }
                                )
                                .padding(horizontal = PillPadding, vertical = SpaceXS)
                        ) {
                            Icon(
                                imageVector = ViewIcons.Eye,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = White
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (showPassword) "Ocultar" else "Mostrar",
                                color = White,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontSubtitle
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                // «Guardar contraseña» (vista viva §8, 2026-11-30):
                // activada, la contraseña queda guardada y al
                // desconectar el campo ya viene relleno; apagada,
                // el campo vuelve vacío y se olvida la guardada.
                // Borde superior blanco 7 % (vista `.save-row`).
                HorizontalDivider(
                    color = White.copy(alpha = 0.07f),
                    thickness = DividerHeight
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Guardar contraseña",
                            color = White,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontButton
                        )
                        Text(
                            text = if (savePassword && settings.passwordSaved) {
                                "Guardada en este dispositivo · se rellena sola"
                            } else {
                                // B-18: acortado para caber en 1 línea
                                // (antes envolvía siempre a 2 líneas).
                                "Entra sin escribirla la próxima vez"
                            },
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontCaption
                        )
                    }
                    ToggleSwitch(
                        active = savePassword,
                        onToggle = {
                            val next = !savePassword
                            savePassword = next
                            if (next) {
                                toastHost.show("La contraseña se guardará al conectar")
                            } else {
                                // Solo olvida la guardada: el campo
                                // se vacía al desconectar (C-M6), no
                                // al apagar el interruptor.
                                settings.forgetPassword()
                                toastHost.show("La contraseña ya no se guardará")
                            }
                        }
                    )
                }
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = SpaceCardGap)
                    )
                }
            }
        }
        CrystalButton(
            text = if (busy) "Conectando…" else "Conectar",
            icon = AppIcons.Login,
            onClick = {
                errorText = null
                if (!validate()) return@CrystalButton
                pendingDemo = false
                awaitingConnection = true
                onConnectReal(host.trim(), username.trim(), password, savePassword)
            },
            style = ButtonStyle.Primary,
            // A-01 (auditoría 360°): `busy` solo se pone a true
            // cuando el estado pasa a Connecting, pero
            // MainActivity.connectReal() crea antes la sesión
            // (amarre a la Wi-Fi, segundos) sin cambiar el estado:
            // sin esta guarda un segundo toque lanzaba otra
            // createRealSession + swapDataSource + connect().
            // `awaitingConnection` se pone a true de forma síncrona
            // en el onClick y solo se limpia con Connected/Fatal,
            // así que cubre todo el intento. No hay bloqueo
            // permanente: el amarre tiene timeout y su fallo llega
            // como Fatal, que limpia la guarda.
            enabled = !busy && !searching && !awaitingConnection,
            modifier = Modifier.fillMaxWidth().staggeredEnter(2)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpaceXS),
            modifier = Modifier.fillMaxWidth().staggeredEnter(3)
        ) {
            CrystalButton(
                text = "Modo de prueba",
                icon = AppIcons.Flask,
                onClick = {
                    errorText = null
                    pendingDemo = true
                    awaitingConnection = true
                    toastHost.show("Modo de prueba · datos simulados")
                    onUseDemo()
                },
                // A-01 (auditoría 360°): misma guarda que
                // «Conectar»: connectDemo() tampoco cambia el estado
                // a Connecting de forma síncrona.
                enabled = !busy && !searching && !awaitingConnection,
                modifier = Modifier.weight(1.5f)
            )
            CrystalButton(
                text = "Ayuda",
                icon = AppIcons.Help,
                onClick = { showHelp = true },
                modifier = Modifier.weight(1f)
            )
        }
    }
    if (showHelp) {
        InfoDialog(
            title = "Ayuda de conexión",
            message = "1. Conéctate primero a la red Wi-Fi del router.\n\n" +
                "2. La dirección habitual del router es 192.168.8.1; con «Buscar» la app la localiza en tu red.\n\n" +
                "3. El usuario habitual es admin y la contraseña es la de administración del router: la de su pegatina o la que pusiste en su panel web.\n\n" +
                "«Modo de prueba» abre la app con datos simulados, sin conectar con el router.",
            confirmText = "Entendido",
            onDismiss = { showHelp = false }
        )
    }
}
