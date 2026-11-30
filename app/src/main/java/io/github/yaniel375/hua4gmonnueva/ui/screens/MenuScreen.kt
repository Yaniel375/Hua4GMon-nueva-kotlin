package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.AppVersion
import io.github.yaniel375.hua4gmonnueva.data.Observation
import io.github.yaniel375.hua4gmonnueva.data.RouterApiException
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetMessage
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.ToggleSwitch
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.metricQuality
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassTop
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadarPulseMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Menú (rediseño 2026-11-30, §13): cabecera «Menú» +
 * «Herramientas y ajustes», sin píldora DEMO ni botón de actualizar.
 *
 * Cuatro grupos con cabecera de sección, cada uno en una tarjeta
 * compacta de cristal con filas de 60 dp (glifo lineal esmeralda
 * de 22 dp, sin baldosa) separadas por un divisor blanco 6 %:
 * HERRAMIENTAS (Escáner, chip «Beta», chevron, hoja con radar y
 * las celdas observadas en vivo), PERSONALIZACIÓN (Tema, valor
 * «Esmeralda», hoja con solo «Acento esmeralda»; Modo demo,
 * interruptor 52×32 que refleja `isDemo`: al activar entra en
 * DEMO; al desactivar desconecta y vuelve a Conexión), CONEXIÓN
 * MÓVIL (APN, pantalla con los perfiles de datos móviles del
 * operador: lista, predeterminado, añadir, editar y eliminar;
 * Configuración rápida, asistente en 3 pasos: Wi-Fi,
 * contraseña y resumen, con la guía rápida del módem) y
 * SEGURIDAD Y CONEXIÓN (Contraseña del router, hoja con tres campos y
 * validación; Wi-Fi, pantalla con el nombre, la clave y los
 * ajustes de la red inalámbrica; Filtro MAC, pantalla con el modo
 * y la lista de equipos permitidos/bloqueados; Estado de conexión:
 * modelo Huawei E8372h-153, estado y host; Desconectar, fila roja
 * compacta, SIN confirmación: va directo a Conexión con el aviso
 * «Sesión cerrada · inicia sesión de nuevo»; Restaurar valores de
 * fábrica, fila roja con confirmación explícita: borra toda la
 * configuración del router y desconecta la app).
 *
 * Pie «Hua4GMon · v1.5.0» (12,5 sp, blanco 45 %, centrado) anclado
 * abajo con el slot `footer` del scaffold (`.app-footer` de la
 * vista: `margin-top: auto; padding-top: 30px`).
 *
 * «Acerca de» NO existe en la vista viva (ni fila, ni botón, ni
 * hoja): no se crea.
 *
 * Decisiones: la hoja del escáner arranca el escáner real al abrir
 * y lo detiene al cerrar; muestra las celdas observadas
 * (`survey.ranked()`) en el formato de la vista. Los 1600 ms y las
 * 3 celdas demo de la vista NO se reproducen (eran simuladas). Los
 * botones «Buscar redes», «Ver informe» y «Ayuda» del diálogo
 * anterior no tienen sitio en la hoja de la vista: sus funciones
 * siguen en la capa de datos (`discoverNetworks`,
 * `survey.report()`, `SurveyHelpEs`). Los glifos de las filas son
 * los SVG exactos de la vista (auditoría M-M1): Escáner lupa
 * (`ViewIcons.Search`), Tema semicírculo de contraste
 * (`ViewIcons.ThemeContrast`), Modo demo pulso/actividad
 * (`ViewIcons.ActivityPulse`).
 */
@Composable
fun MenuScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    host: String,
    onDemoChange: (Boolean) -> Unit,
    onDisconnect: () -> Unit,
    onPasswordChanged: (String, Boolean) -> Unit,
    onNavigateToWifi: () -> Unit,
    onNavigateToMacFilter: () -> Unit,
    onNavigateToApn: () -> Unit,
    onNavigateToQuickSetup: () -> Unit,
    onRestored: () -> Unit
) {
    var showScanner by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var showRestore by remember { mutableStateOf(false) }
    var restoreBusy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    /**
     * Restaurar valores de fábrica: solo se ejecuta tras confirmar
     * en el diálogo. En modo real desconecta la app (el router
     * vuelve a fábrica y hay que reconfigurarlo); en DEMO no se
     * restaura nada y no se desconecta. Si falla, aviso de error
     * sin desconectar ni fingir.
     */
    fun doRestore() {
        if (restoreBusy) return
        restoreBusy = true
        scope.launch {
            val result = runCatching { viewModel.restoreDefaults() }
            restoreBusy = false
            result
                .onSuccess {
                    if (isDemo) {
                        toastHost.show("En el modo demo no se restaura nada.")
                    } else {
                        onRestored()
                    }
                }
                .onFailure { exc ->
                    toastHost.show(humanizeError(exc))
                }
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        centerContent = true,
        header = {
            ScreenTitle(text = "Menú")
            Text(
                text = "Herramientas y ajustes",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = FontHeaderSubtitle
            )
        },
        footer = {
            Text(
                text = "Hua4GMon · v$AppVersion",
                color = White.copy(alpha = 0.45f),
                fontFamily = Inter,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 30.dp)
                    .staggeredEnter(4),
                textAlign = TextAlign.Center
            )
        }
    ) {
        MenuGroup(title = "Herramientas", index = 0) {
            MenuRow(
                icon = ViewIcons.Search,
                title = "Escáner",
                badge = "Beta",
                sub = "Busca celdas cercanas y sus bandas",
                chevron = true,
                onClick = { showScanner = true }
            )
        }
        MenuGroup(title = "Personalización", index = 1) {
            MenuRow(
                icon = ViewIcons.ThemeContrast,
                title = "Tema",
                sub = "Apariencia de la interfaz",
                value = "Esmeralda",
                onClick = { showTheme = true }
            )
            MenuDivider()
            MenuRow(
                icon = ViewIcons.ActivityPulse,
                title = "Modo demo",
                sub = "Muestra el aviso “DEMO · datos simulados” en Señal",
                trailing = {
                    ToggleSwitch(
                        active = isDemo,
                        onToggle = {
                            val next = !isDemo
                            toastHost.show(
                                if (next) "Modo demo activado"
                                else "Modo demo desactivado"
                            )
                            onDemoChange(next)
                        }
                    )
                }
            )
        }
        MenuGroup(title = "Conexión móvil", index = 2) {
            MenuRow(
                icon = AppIcons.SimCard,
                title = "APN",
                sub = "Perfiles de datos móviles del operador",
                chevron = true,
                onClick = onNavigateToApn
            )
            MenuDivider()
            MenuRow(
                icon = AppIcons.Bolt,
                title = "Configuración rápida",
                sub = "Asistente: Wi-Fi, actualizaciones y contraseña",
                chevron = true,
                onClick = onNavigateToQuickSetup
            )
        }
        MenuGroup(title = "Seguridad y conexión", index = 3) {
            MenuRow(
                icon = ViewIcons.Key,
                title = "Contraseña del router",
                sub = "Cambiar la contraseña de administración",
                chevron = true,
                onClick = { showPassword = true }
            )
            MenuDivider()
            MenuRow(
                icon = AppIcons.Wifi,
                title = "Wi-Fi",
                sub = "Nombre, clave y ajustes de la red inalámbrica",
                chevron = true,
                onClick = onNavigateToWifi
            )
            MenuDivider()
            MenuRow(
                icon = AppIcons.ShieldCheck,
                title = "Filtro MAC",
                sub = "Quién puede conectarse a la Wi-Fi",
                chevron = true,
                onClick = onNavigateToMacFilter
            )
            MenuDivider()
            MenuRow(
                icon = AppIcons.Router,
                title = "Huawei E8372h-153",
                sub = if (isDemo) "Modo demo · $host" else "Sesión activa · $host",
                value = if (isDemo) "Demo" else "Conectado",
                valueColor = if (isDemo) Amber else Emerald
            )
            MenuDivider()
            MenuRow(
                icon = AppIcons.Logout,
                title = "Desconectar",
                sub = "Cerrar la sesión actual",
                danger = true,
                onClick = onDisconnect
            )
            MenuDivider()
            MenuRow(
                icon = AppIcons.Restore,
                title = "Restaurar valores de fábrica",
                sub = "Borra toda la configuración del router",
                danger = true,
                onClick = { showRestore = true }
            )
        }
    }
    if (showScanner) {
        ScannerSheet(viewModel = viewModel, onDismiss = { showScanner = false })
    }
    if (showTheme) {
        ThemeSheet(onDismiss = { showTheme = false })
    }
    if (showPassword) {
        PasswordSheet(
            viewModel = viewModel,
            onPasswordChanged = onPasswordChanged,
            onDismiss = { showPassword = false }
        )
    }
    if (showRestore) {
        ConfirmDialog(
            title = "Restaurar valores de fábrica",
            message = "Borra el nombre y la clave del Wi-Fi, la contraseña " +
                "del router y toda la configuración. El router vuelve " +
                "a los valores de fábrica y habrá que reconfigurarlo " +
                "y volver a conectarse. Esta acción no se puede deshacer.",
            confirmText = "Restaurar",
            confirmDanger = true,
            onConfirm = {
                showRestore = false
                doRestore()
            },
            onDismiss = { showRestore = false }
        )
    }
}

/**
 * Hoja «Contraseña del router» (vista viva §13, 2026-11-30):
 * tres campos (actual, nueva, repetir) con Mostrar/Ocultar,
 * validación local con error en rojo y foco al campo que falla, y
 * botón «Cambiar» con estado ocupado. Al pulsar se llama al
 * endpoint real `user/password` (Huawei cierra la sesión tras el
 * cambio: `changeRouterPassword` intenta reconectar sola y avisa
 * si lo logró; si no, la app vuelve a Conexión con la nueva
 * contraseña prellenada).
 */
@Composable
private fun PasswordSheet(
    viewModel: RouterViewModel,
    onPasswordChanged: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showCurrent by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val currentFocus = remember { FocusRequester() }
    val newFocus = remember { FocusRequester() }
    val confirmFocus = remember { FocusRequester() }

    fun submit() {
        // Orden de la vista (JS :2601-2611): actual vacía → nueva
        // vacía → <8 caracteres → distinta de la actual →
        // confirmación distinta. Sin caso propio para confirmación
        // vacía: cae en «La confirmación no coincide…» (M-M6).
        val error: Pair<String, FocusRequester>? = when {
            current.isBlank() ->
                "Escribe la contraseña actual." to currentFocus
            newPass.isBlank() ->
                "Escribe la contraseña nueva." to newFocus
            newPass.length < 8 ->
                "La contraseña nueva debe tener al menos 8 caracteres." to newFocus
            newPass == current ->
                "La contraseña nueva debe ser distinta de la actual." to newFocus
            confirm != newPass ->
                "La confirmación no coincide con la contraseña nueva." to confirmFocus
            else -> null
        }
        if (error != null) {
            errorText = error.first
            error.second.requestFocus()
            return
        }
        busy = true
        scope.launch {
            val result = runCatching { viewModel.changeRouterPassword(current, newPass) }
            busy = false
            result
                .onSuccess { reconnected ->
                    toastHost.show("Contraseña del router cambiada")
                    onPasswordChanged(newPass, reconnected)
                    onDismiss()
                }
                .onFailure { exc ->
                    val api = exc as? RouterApiException
                    errorText = when (api?.code) {
                        108002 -> "Contraseña actual incorrecta."
                        108007 -> "Demasiados intentos: espera e inténtalo de nuevo."
                        else -> humanizeError(exc)
                    }
                    if (api?.code == 108002) currentFocus.requestFocus()
                }
        }
    }

    CrystalSheet(onDismiss = onDismiss) {
        SheetCard {
            SheetTitle("Contraseña del router")
            Spacer(Modifier.height(SpaceXS))
            SheetMessage(
                "Es la contraseña de administración con la que inicias sesión. " +
                    "Al cambiarla, la próxima vez que entres tendrás que usar la nueva."
            )
            Spacer(Modifier.height(12.dp))
            PasswordField(
                label = "Contraseña actual",
                value = current,
                onValueChange = { current = it; errorText = null },
                visible = showCurrent,
                onToggleVisible = { showCurrent = !showCurrent },
                focusRequester = currentFocus,
                icon = ViewIcons.Lock
            )
            Spacer(Modifier.height(SpaceXS))
            PasswordField(
                label = "Contraseña nueva",
                value = newPass,
                onValueChange = { newPass = it; errorText = null },
                visible = showNew,
                onToggleVisible = { showNew = !showNew },
                focusRequester = newFocus,
                // La vista pone llave en «Contraseña nueva» y candado
                // en actual y repetir (M-M7).
                icon = ViewIcons.Key
            )
            Spacer(Modifier.height(SpaceXS))
            PasswordField(
                label = "Repetir la contraseña nueva",
                value = confirm,
                onValueChange = { confirm = it; errorText = null },
                visible = showConfirm,
                onToggleVisible = { showConfirm = !showConfirm },
                focusRequester = confirmFocus,
                icon = ViewIcons.Lock
            )
            if (errorText != null) {
                Text(
                    text = errorText!!,
                    color = Red,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    modifier = Modifier.padding(top = SpaceXS)
                )
            }
            Spacer(Modifier.height(SpaceXS))
            // Fila «Cancelar» (cristal) + «Cambiar» (acento) de la
            // vista (`.btn-row`, hueco 8 px); «Cancelar» cierra sin
            // cambiar nada (M-M5).
            Row(
                horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                modifier = Modifier.fillMaxWidth()
            ) {
                CrystalButton(
                    text = "Cancelar",
                    onClick = onDismiss,
                    style = ButtonStyle.Secondary,
                    enabled = !busy,
                    height = ButtonHeight,
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = if (busy) "Cambiando…" else "Cambiar",
                    onClick = ::submit,
                    style = ButtonStyle.Primary,
                    enabled = !busy,
                    height = ButtonHeight,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Un campo de contraseña de la hoja, con Mostrar/Ocultar como en Conexión. */
@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    focusRequester: FocusRequester,
    icon: ImageVector
) {
    FieldLabel(label)
    CrystalTextField(
        value = value,
        onValueChange = onValueChange,
        hint = label,
        password = !visible,
        keyboardType = KeyboardType.Password,
        leadingIcon = icon,
        focusRequester = focusRequester,
        trailingIcon = {
            Text(
                text = if (visible) "Ocultar" else "Mostrar",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody,
                modifier = Modifier
                    .clickable { onToggleVisible() }
                    .padding(horizontal = SpaceXS, vertical = SpaceXS)
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
}

/** Altura de las filas compactas del Menú rediseñado (antes 84 dp). */
private val MenuRowCompactHeight = 60.dp

/** Glifo lineal de las filas del Menú (antes baldosa de 36 dp con glifo de 19 dp). */
private val MenuRowIconSize = 22.dp

/**
 * Un grupo del Menú rediseñado (2026-11-30): cabecera de sección
 * (`SectionHeader`, MAYÚSCULAS) + una tarjeta compacta de cristal
 * con las filas del grupo separadas por `MenuDivider`. Antes cada
 * fila era su propia píldora de cristal de 84 dp con baldosa de
 * 36 dp; ahora las filas comparten la tarjeta del grupo.
 */
@Composable
private fun MenuGroup(
    title: String,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier) {
        SectionHeader(text = title)
        CrystalCard(
            compact = true,
            modifier = Modifier.fillMaxWidth().staggeredEnter(index)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

/** Separador sutil entre filas de un grupo (blanco 6 %, como en el resto de la app). */
@Composable
private fun MenuDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.06f))
    )
}

/**
 * Una fila compacta de 60 dp de un grupo del Menú (rediseño
 * 2026-11-30): sin píldora de cristal propia ni baldosa — el
 * glifo lineal va directo en esmeralda (22 dp), título 14,5 sp/600
 * + subtítulo 12,5 sp, y a la derecha el accesorio que toque
 * (chevron, valor o interruptor). `onClick == null` → fila sin
 * botón (Modo demo, Estado: solo el interruptor o el indicador
 * actúan). `danger = true` → acción destructiva (Desconectar):
 * icono y título en rojo, sin fondo.
 */
@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    sub: String,
    onClick: (() -> Unit)? = null,
    badge: String? = null,
    value: String? = null,
    valueColor: Color = Emerald,
    chevron: Boolean = false,
    danger: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MenuRowCompactHeight)
            .then(
                if (onClick != null) {
                    // Presión .98 + brillo .08, como antes, con radio
                    // 12 dp (el de la tarjeta compacta).
                    Modifier.pressEffect(
                        scale = 0.98f,
                        brighten = 0.08f,
                        shape = RoundedCornerShape(12.dp),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(MenuRowIconSize),
            tint = if (danger) Red else Emerald
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = if (danger) DangerText else White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                )
                if (badge != null) {
                    Spacer(Modifier.width(SpaceXS))
                    // Chip «Beta» (`.chip.pos`): fondo esmeralda 14 %,
                    // borde 43 %, texto #B9FFDD, 11 sp, min-height
                    // 24 dp, relleno 2×9 dp (M-M2).
                    ViewChip(
                        text = badge,
                        positive = true,
                        fontSize = 11.sp,
                        minHeight = 24.dp,
                        verticalPadding = 2.dp,
                        horizontalPadding = 9.dp
                    )
                }
            }
            Text(
                text = sub,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = 12.5.sp
            )
        }
        if (value != null) {
            Text(
                text = value,
                color = valueColor,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontHeaderSubtitle
            )
        }
        if (chevron) {
            Icon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = SecondaryText
            )
        }
        trailing?.invoke()
    }
}

/**
 * Chip de la vista (`.chip` / `.chip.pos`): píldora con fondo de
 * cristal o tinte esmeralda. `Pill` no sirve aquí: su relleno
 * horizontal es fijo (12 dp), su alto es fijo (no mínimo) y su
 * acento esmeralda es 30 %/50 %, no el 14 %/43 % del `.chip.pos`
 * (M-M2, M-M4).
 */
@Composable
private fun ViewChip(
    text: String,
    positive: Boolean,
    fontSize: TextUnit,
    minHeight: Dp,
    verticalPadding: Dp,
    horizontalPadding: Dp
) {
    Box(
        modifier = Modifier
            .heightIn(min = minHeight)
            .clip(PillShape)
            .background(
                if (positive) Emerald.copy(alpha = 0.14f) else GlassTop,
                PillShape
            )
            .border(
                BorderWidth,
                if (positive) Emerald.copy(alpha = 0.43f) else GlassBorder,
                PillShape
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (positive) Color(0xFFB9FFDD) else White,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = fontSize,
            maxLines = 1
        )
    }
}

/**
 * Hoja «Escáner de celdas» (vista v32, §16): radar de 54 dp con
 * «Escaneando bandas cercanas…», las celdas observadas en vivo en
 * el formato de la vista y «Cerrar» a 48 px. El escáner real
 * arranca al abrir la hoja y se detiene al cerrarla; cada snapshot
 * nuevo se observa (Survey.observe).
 */
@Composable
private fun ScannerSheet(
    viewModel: RouterViewModel,
    onDismiss: () -> Unit
) {
    val snap by viewModel.snapshot.collectAsState()
    val survey = viewModel.survey

    DisposableEffect(Unit) {
        survey.start()
        onDispose { survey.stop() }
    }
    LaunchedEffect(snap) {
        if (survey.running) {
            snap?.let { survey.observe(it) }
        }
    }
    val cells = survey.ranked()

    CrystalSheet(onDismiss = onDismiss) {
        SheetCard {
            SheetTitle("Escáner de celdas")
            Spacer(Modifier.height(SpaceS))
            // Hoja centrada de la vista (`#scan-running`): radar
            // arriba, texto centrado debajo (M-M4).
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadarIcon()
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Escaneando bandas cercanas…",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody,
                    textAlign = TextAlign.Center
                )
            }
            if (cells.isNotEmpty()) {
                Spacer(Modifier.height(SpaceS))
                Column {
                    for ((index, row) in cells.withIndex()) {
                        if (index > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Color.White.copy(alpha = 0.07f))
                            )
                        }
                        ScanCellRow(row = row, isFirst = index == 0)
                    }
                }
            }
            Spacer(Modifier.height(SpaceS))
            CrystalButton(
                text = "Cerrar",
                onClick = onDismiss,
                style = ButtonStyle.Primary,
                height = ButtonHeight,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Una celda observada en dos líneas, como las `.scan-line` de la
 * vista: chip de banda (32 px) + «eNb …» 14,5 sp/600, y debajo
 * «PCI … · EARFCN …» 13 sp con el dBm a la derecha en su color de
 * calidad. La primera fila (celda servidora: `ranked()` la pone
 * primero) lleva el chip en positivo, como en la vista (M-M4).
 */
@Composable
private fun ScanCellRow(row: Observation, isFirst: Boolean) {
    val snap = row.snap
    // `bandLabel` trae «B1 (2100 MHz · FDD)»: el chip solo lleva «B1».
    val band = snap.bandLabel.substringBefore(" (").takeIf { it != "-" } ?: "—"
    val enb = if (snap.enodeb != null && snap.sector != null) {
        "${snap.enodeb} : ${snap.sector}"
    } else {
        "—"
    }
    val pci = snap.pci?.toString() ?: "—"
    val earfcn = snap.earfcn?.toString() ?: "—"
    val rsrp = snap.rsrp
    val rsrpQuality = metricQuality("rsrp", rsrp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        ViewChip(
            text = band,
            positive = isFirst,
            fontSize = FontChip,
            minHeight = 32.dp,
            verticalPadding = 6.dp,
            horizontalPadding = 12.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "eNb $enb",
                color = White,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp
            )
            Text(
                text = "PCI $pci · EARFCN $earfcn",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontChip
            )
        }
        Text(
            text = if (rsrp == null) "—" else "${fmtNum(rsrp, 0)} dBm",
            color = rsrpQuality.second,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = FontBody
        )
    }
}

/**
 * Radar de 54 dp (vista v32, Etapa 3, CORRECCIÓN): tres anillos
 * concéntricos y punto central que pulsan en opacidad (1 ↔ .35)
 * en ciclo de 1,4 s ease-in-out infinito. NO gira: la rotación de
 * 2,4 s/vuelta que tenía Kotlin era incorrecta (en la fuente no
 * hay ningún rotate para el escáner) y se quitó, junto con la
 * cuña de barrido.
 */
@Composable
private fun RadarIcon(modifier: Modifier = Modifier) {
    val reduced = LocalReducedMotion.current
    val pulse = rememberInfiniteTransition(label = "radarPulse")
    val radarAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(RadarPulseMs / 2, easing = CssEase),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radarAlpha"
    )
    // Círculo de 54 dp con borde esmeralda 40 % y el SVG exacto de la
    // vista (3 arcos + punto, como el Wi-Fi, 26 dp, trazo 2), con el
    // pulso de opacidad 1 ↔ .35 en 1,4 s (auditoría M-I2).
    Box(
        modifier = modifier
            .size(54.dp)
            .graphicsLayer { alpha = if (reduced) 1f else radarAlpha }
            .border(2.dp, Emerald.copy(alpha = 0.40f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ViewIcons.ScanRadar,
            contentDescription = null,
            modifier = Modifier.size(26.dp),
            tint = Emerald
        )
    }
}

/** Párrafo de la hoja Tema, palabra por palabra de la vista viva (§16). */
private const val ThemeParagraph =
    "Negro cristalino sobre negro OLED. La selección — pestañas, " +
        "botones, interruptores y opciones — va siempre en verde " +
        "esmeralda; el cian queda solo como detalle de señal y gráficos."

/**
 * Hoja Tema (vista v32, §16): párrafo, única opción «Acento
 * esmeralda» en fila de 52 px con muestra de 26×26 px (degradado
 * #34F5A5 → #1FBF86) y marca de elegida, y «Listo» a 48 px. No hay
 * opción cian. Al tocar la opción, la vista avisa «Acento esmeralda
 * aplicado» (Etapa 4).
 */
@Composable
private fun ThemeSheet(onDismiss: () -> Unit) {
    val toastHost = LocalToastHost.current
    val reduced = LocalReducedMotion.current
    // Pop del punto del radio seleccionado (vista viva): escala
    // .3→1 en .3s con la curva del token, al aparecer la hoja.
    val checkScale = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) {
        if (reduced) {
            checkScale.snapTo(1f)
        } else {
            checkScale.animateTo(1f, tween(300, easing = EaseToken))
        }
    }
    CrystalSheet(onDismiss = onDismiss) {
        SheetCard {
            SheetTitle("Tema")
            Spacer(Modifier.height(SpaceXS))
            SheetMessage(ThemeParagraph)
            Spacer(Modifier.height(SpaceS))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    // Misma píldora de cristal que las filas del Menú
                    // (vista viva `.radio-row`, radio de píldora,
                    // relleno 12×14 dp) — auditoría M-I1.
                    .shadow(14.dp, PillShape)
                    .glassSurface(PillShape)
                    .border(BorderWidth, GlassBorder, PillShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    // Presión de la vista (`.radio-row:active`):
                    // escala .98 + brillo 1.22, que en `pressEffect`
                    // es velo blanco .08 (ver PressEffect.kt: 1.22
                    // → .08, NO .22) — M-M9.
                    .pressEffect(scale = 0.98f, brighten = 0.08f, shape = PillShape) {
                        toastHost.show("Acento esmeralda aplicado")
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(Emerald, EmeraldDark))
                        )
                )
                Spacer(Modifier.width(SpaceS))
                Text(
                    text = "Acento esmeralda",
                    color = White,
                    fontFamily = Inter,
                    fontSize = FontBody,
                    modifier = Modifier.weight(1f)
                )
                // Marcador `.rd` de la vista (22 px): punto esmeralda
                // de 10 px de diámetro al elegir, vacío si no (M-M9).
                // La única opción está siempre elegida, así que el
                // punto siempre se ve y el borde va en acento, como
                // `.radio-row.sel .rd{border-color: var(--accent)}`
                // del CSS vivo (el blanco 35 % es solo el estado
                // sin elegir, que aquí nunca se ve).
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .border(2.dp, Emerald, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .graphicsLayer {
                                scaleX = checkScale.value
                                scaleY = checkScale.value
                            }
                            .clip(CircleShape)
                            .background(Emerald)
                    )
                }
            }
            Spacer(Modifier.height(SpaceS))
            CrystalButton(
                text = "Listo",
                onClick = onDismiss,
                style = ButtonStyle.Primary,
                height = ButtonHeight,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
