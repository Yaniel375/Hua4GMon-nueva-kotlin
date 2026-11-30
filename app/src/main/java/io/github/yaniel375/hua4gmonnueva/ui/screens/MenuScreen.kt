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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.AppVersion
import io.github.yaniel375.hua4gmonnueva.data.RouterApiException
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.Snapshot
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.Pill
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetMessage
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.ToggleSwitch
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.MenuRowHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.RadarPulseMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Menú (vista v32, §13): cabecera «Menú» + «Herramientas y
 * ajustes», sin píldora DEMO ni botón de actualizar.
 *
 * Tarjeta 1: Escáner (chip «Beta», chevron, hoja con radar y las
 * celdas observadas en vivo), Tema (valor «Esmeralda», hoja con
 * solo «Acento esmeralda»), Modo demo (interruptor 52×32 que
 * refleja `isDemo`: al activar entra en DEMO; al desactivar
 * desconecta y vuelve a Conexión, porque no hay sesión real a la
 * que volver sin iniciar sesión) y Contraseña del router (hoja
 * con tres campos y validación; cambia la contraseña real del
 * E8372h-153 y actualiza la guardada).
 *
 * Tarjeta 2: Desconectar (tinte rojo, SIN confirmación: va directo
 * a Conexión con el aviso «Sesión cerrada · inicia sesión de
 * nuevo») + «Sesión con el router {host}» (el host configurado,
 * como en la vista, también en DEMO).
 *
 * Pie «Hua4GMon · v1.5.0» (12,5 sp, blanco 45 %, centrado, 30 dp
 * sobre el texto de sesión).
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
 * `survey.report()`, `SurveyHelpEs`). El icono de «Modo demo» es
 * el matraz, el mismo de «Modo de prueba» en Conexión (la vista no
 * especifica el glifo de esa fila).
 */
@Composable
fun MenuScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    host: String,
    onDemoChange: (Boolean) -> Unit,
    onDisconnect: () -> Unit,
    onPasswordChanged: (String, Boolean) -> Unit
) {
    var showScanner by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    val toastHost = LocalToastHost.current

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = {
            ScreenTitle(text = "Menú")
            Text(
                text = "Herramientas y ajustes",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontHeaderSubtitle
            )
        }
    ) {
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(0)) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                MenuRow(
                    icon = AppIcons.Radar,
                    title = "Escáner",
                    badge = "Beta",
                    sub = "Busca celdas cercanas y sus bandas",
                    chevron = true,
                    onClick = { showScanner = true }
                )
                MenuRow(
                    icon = AppIcons.Palette,
                    title = "Tema",
                    sub = "Apariencia de la interfaz",
                    value = "Esmeralda",
                    onClick = { showTheme = true }
                )
                MenuRow(
                    icon = AppIcons.Flask,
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
                MenuRow(
                    icon = ViewIcons.Key,
                    title = "Contraseña del router",
                    sub = "Cambiar la contraseña de administración",
                    chevron = true,
                    onClick = { showPassword = true }
                )
            }
        }
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(1)) {
            Column {
                CrystalButton(
                    text = "Desconectar",
                    onClick = onDisconnect,
                    style = ButtonStyle.Danger,
                    icon = AppIcons.Logout,
                    height = ButtonHeight,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(SpaceXS))
                Text(
                    text = "Sesión con el router $host",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
        Text(
            text = "Hua4GMon · v$AppVersion",
            color = White.copy(alpha = 0.45f),
            fontFamily = Inter,
            fontSize = 12.5.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp)
                .staggeredEnter(2),
            textAlign = TextAlign.Center
        )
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
}

/**
 * Una fila de 84 dp de la tarjeta 1: baldosa 36 dp con glifo de
 * 19 dp en esmeralda, título 15,5 sp/600 + subtítulo 13 sp, y a la
 * derecha el accesorio que toque (chevron, valor o interruptor).
 * `onClick == null` → fila sin botón (Modo demo: solo el
 * interruptor actúa).
 */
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
        val error: Pair<String, FocusRequester>? = when {
            current.isBlank() ->
                "Escribe la contraseña actual." to currentFocus
            newPass.isBlank() ->
                "Escribe la contraseña nueva." to newFocus
            confirm.isBlank() ->
                "Repite la contraseña nueva." to confirmFocus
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
            PasswordField(
                label = "Contraseña actual",
                value = current,
                onValueChange = { current = it; errorText = null },
                visible = showCurrent,
                onToggleVisible = { showCurrent = !showCurrent },
                focusRequester = currentFocus
            )
            Spacer(Modifier.height(SpaceXS))
            PasswordField(
                label = "Contraseña nueva",
                value = newPass,
                onValueChange = { newPass = it; errorText = null },
                visible = showNew,
                onToggleVisible = { showNew = !showNew },
                focusRequester = newFocus
            )
            Spacer(Modifier.height(SpaceXS))
            PasswordField(
                label = "Repetir la contraseña nueva",
                value = confirm,
                onValueChange = { confirm = it; errorText = null },
                visible = showConfirm,
                onToggleVisible = { showConfirm = !showConfirm },
                focusRequester = confirmFocus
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
            CrystalButton(
                text = if (busy) "Cambiando…" else "Cambiar",
                onClick = ::submit,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            )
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
    focusRequester: FocusRequester
) {
    FieldLabel(label)
    CrystalTextField(
        value = value,
        onValueChange = onValueChange,
        hint = label,
        password = !visible,
        keyboardType = KeyboardType.Password,
        leadingIcon = ViewIcons.Lock,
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

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    sub: String,
    onClick: (() -> Unit)? = null,
    badge: String? = null,
    value: String? = null,
    chevron: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MenuRowHeight)
            // Cada fila es una píldora de cristal propia (vista viva
            // `.menu-row`: mismo degradado 155° + tinte radial + borde
            // + brillo que las tarjetas, sombra 14 dp) — auditoría M-I1.
            .shadow(14.dp, PillShape)
            .glassSurface(PillShape)
            .border(BorderWidth, GlassBorder, PillShape)
            .then(
                if (onClick != null) {
                    // Fila de Menú de la vista: presión .98 + brillo 1.22.
                    Modifier.pressEffect(
                        scale = 0.98f,
                        brighten = 0.08f,
                        shape = PillShape,
                        onClick = onClick
                    )
                } else {
                    Modifier.clip(PillShape)
                }
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(IconTileSize)
                .clip(RoundedCornerShape(11.dp))
                .background(Emerald.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(IconTileIconSize),
                tint = Emerald
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = SpaceS)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp
                )
                if (badge != null) {
                    Spacer(Modifier.width(SpaceXS))
                    Pill(text = badge, fontSize = 11.sp, height = 26.dp)
                }
            }
            Text(
                text = sub,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontChip
            )
        }
        if (value != null) {
            Text(
                text = value,
                color = Emerald,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpaceS)
            ) {
                RadarIcon()
                Text(
                    text = "Escaneando bandas cercanas…",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
            if (cells.isNotEmpty()) {
                Spacer(Modifier.height(SpaceS))
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    for (row in cells) {
                        Text(
                            text = scannerCellLine(row.snap),
                            color = White,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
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

/** Una celda observada, en el formato de la vista («B1 eNb 4821:105 PCI 205 EARFCN 500 −98 dBm»). */
private fun scannerCellLine(snap: Snapshot): String {
    val band = snap.bandLabel.takeIf { it != "-" } ?: "—"
    val enb = if (snap.enodeb != null && snap.sector != null) {
        "${snap.enodeb}:${snap.sector}"
    } else {
        "—"
    }
    val pci = snap.pci?.toString() ?: "—"
    val earfcn = snap.earfcn?.toString() ?: "—"
    return "$band eNb $enb PCI $pci EARFCN $earfcn ${fmtNum(snap.rsrp, 0)} dBm"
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
                    .pressEffect(shape = PillShape) {
                        toastHost.show("Acento esmeralda aplicado")
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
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
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            scaleX = checkScale.value
                            scaleY = checkScale.value
                        },
                    tint = Emerald
                )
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
