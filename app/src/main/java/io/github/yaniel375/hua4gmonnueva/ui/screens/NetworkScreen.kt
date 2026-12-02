package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.AntennaMode
import io.github.yaniel375.hua4gmonnueva.data.ControlHostsNeutral
import io.github.yaniel375.hua4gmonnueva.data.ProbeResult
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.WhitelistHostsRu
import io.github.yaniel375.hua4gmonnueva.data.WhitelistReport
import io.github.yaniel375.hua4gmonnueva.data.diagnosticsJson
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockPanel
import io.github.yaniel375.hua4gmonnueva.ui.components.BandLockUiState
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.qualityColor
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardPaddingCompact
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontCaption
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChip
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSectionTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.MintText
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetSurfaceSecondary
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


/**
 * Red de la vista viva v32 (ui/network.py): cabecera «Red» +
 * «Bandas, antena y router» + una sola línea de estado («Sin datos»
 * al inicio; verde al ir bien, rojo al fallar, ámbar para avisos),
 * Bloqueo de bandas con tarjeta interior «Acciones» 2×2, Antena en
 * fila de 4 modos, y Gestión del router 2×2 con Listas blancas.
 * Sin botón de actualizar, sin píldora técnica y sin aviso DEMO.
 *
 * Todas las operaciones son reales del núcleo: nada de lo que la
 * vista simula (tiempos ~700–1100 ms, resultados «TCP ✓ · TLS ✓ · OK»
 * prefijados, veredicto «Sin filtro», plantilla «Huawei B311-221»)
 * se reproduce como dato. La hoja de listas blancas muestra los
 * resultados reales del núcleo, revelados fila a fila como en la vista.
 */
@Composable
fun NetworkScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    bandLockState: BandLockUiState
) {
    val snap by viewModel.snapshot.collectAsState()
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    val clipboard = LocalClipboardManager.current

    // Línea de estado única de la pantalla (vista v32).
    var screenStatus by remember { mutableStateOf("Sin datos") }
    var screenStatusColor by remember { mutableStateOf(SecondaryText) }
    // El estado del panel de Band Lock es la fuente de esa línea para
    // las operaciones de bandas.
    LaunchedEffect(bandLockState.status, bandLockState.statusColor) {
        screenStatus = bandLockState.status
        screenStatusColor = bandLockState.statusColor
    }

    var antennaCode by remember { mutableStateOf<Int?>(null) }
    var antennaBusy by remember { mutableStateOf(false) }
    var pendingAntenna by remember { mutableStateOf<AntennaMode?>(null) }
    var mgmtBusy by remember { mutableStateOf(false) }
    var showReattach by remember { mutableStateOf(false) }
    var showReboot by remember { mutableStateOf(false) }
    var showWhitelist by remember { mutableStateOf(false) }
    var whitelistReport by remember { mutableStateOf<WhitelistReport?>(null) }
    var whitelistError by remember { mutableStateOf<String?>(null) }
    // Ocupado propio de la prueba de listas blancas (Etapa 4): en la
    // vista, durante la prueba los demás botones de Red SIGUEN
    // habilitados (no hay estado ocupado para ella), así que NO usa
    // mgmtBusy; solo bloquea «Repetir prueba» y «Cerrar» de su hoja.
    var whitelistBusy by remember { mutableStateOf(false) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    // Mientras hay una operación en curso, los 8 botones de Red
    // (4 de Acciones + 4 de Gestión) quedan deshabilitados. El
    // cambio de antena también los bloquea (vista viva, R-M5:
    // `setRedBusy(true)`); el panel recibe `antennaBusy` como
    // ocupado externo para sus 4 Acciones.
    val busy = bandLockState.busy || mgmtBusy || antennaBusy

    val antennaMode = AntennaMode.fromCode(antennaCode)
    // `.antenna-now` 12 px (HTML :716-721): etiqueta en gris +
    // valor en blanco semibold, a la derecha del título.
    val antennaHeaderText = buildAnnotatedString {
        when {
            antennaBusy -> append("Aplicando…")
            antennaMode != null -> {
                append("Antena actual: ")
                withStyle(SpanStyle(color = White, fontWeight = FontWeight.SemiBold)) {
                    append(antennaAdjective(antennaMode))
                }
            }
            else -> {
                append("Antena actual: ")
                withStyle(SpanStyle(color = White, fontWeight = FontWeight.SemiBold)) {
                    append("—")
                }
            }
        }
    }

    // El panel necesita el snapshot para las advertencias de Band Lock.
    LaunchedEffect(snap) { bandLockState.lastSnapshot = snap }

    // Al entrar a Red las bandas aparecen siempre (2026-11-30): la
    // configuración se lee del router al entrar, sin tocar la línea
    // de estado ni avisar; «Actualizar» queda solo como refresco
    // manual (y las bandas se ven igual en Bandas, que comparte
    // este mismo estado).
    LaunchedEffect(Unit) {
        bandLockState.refreshConfig(viewModel, scope, announce = false)
    }

    fun applyAntenna(mode: AntennaMode) {
        if (antennaBusy) return
        antennaBusy = true
        // Vista viva (HTML :2428-2435): durante el cambio, estado
        // «Cambiando antena a X…»; al éxito, «Antena actual: X.»
        // en verde, además del aviso «Antena: X».
        screenStatus = "Cambiando antena a ${antennaAdjective(mode)}…"
        screenStatusColor = SecondaryText
        scope.launch {
            try {
                val applied = viewModel.applyAntenna(mode.code)
                if (applied != null) {
                    antennaCode = applied
                    AntennaMode.fromCode(applied)?.let {
                        toast("Antena: ${it.labelEs}")
                        screenStatus = "Antena actual: ${antennaAdjective(it)}."
                        screenStatusColor = Emerald
                    }
                } else {
                    screenStatus = "No se pudo aplicar la antena."
                    screenStatusColor = Red
                }
            } catch (e: Exception) {
                screenStatus = "Error: ${humanizeError(e)}"
                screenStatusColor = Red
            } finally {
                antennaBusy = false
            }
        }
    }

    fun doReattach() {
        if (mgmtBusy) return
        mgmtBusy = true
        screenStatus = "Reconectando enlace…"
        screenStatusColor = SecondaryText
        scope.launch {
            try {
                val result = viewModel.reattachDetailed()
                if (result.success) {
                    screenStatus = "Enlace reconectado."
                    screenStatusColor = Emerald
                    toast("Enlace reconectado.")
                } else if (result.dataMayStillBeOff) {
                    screenStatus = "Reconectar enviado, sin confirmar: " +
                        "los datos móviles pueden seguir apagados."
                    screenStatusColor = Amber
                } else {
                    screenStatus = "Reconectar enviado, sin confirmar."
                    screenStatusColor = Amber
                }
            } catch (e: Exception) {
                screenStatus = "Error: ${humanizeError(e)}"
                screenStatusColor = Red
            } finally {
                mgmtBusy = false
            }
        }
    }

    fun doReboot() {
        if (mgmtBusy) return
        mgmtBusy = true
        screenStatus = "Reiniciando el router…"
        screenStatusColor = Amber
        scope.launch {
            try {
                viewModel.reboot()
                // La vista no tiene más estado: el router está reiniciando.
                toast("Reiniciando el router…")
            } catch (e: Exception) {
                screenStatus = "Error: ${humanizeError(e)}"
                screenStatusColor = Red
            } finally {
                mgmtBusy = false
            }
        }
    }

    fun copyDiagnostics() {
        if (mgmtBusy) return
        mgmtBusy = true
        screenStatus = "Recogiendo diagnóstico…"
        screenStatusColor = SecondaryText
        scope.launch {
            try {
                val report = viewModel.collectDiagnosticsReport()
                clipboard.setText(AnnotatedString(diagnosticsJson(report)))
                screenStatus = "Diagnóstico copiado al portapapeles."
                screenStatusColor = Emerald
                // Vista viva: el estado dice «…al portapapeles.» y el
                // aviso es el corto «Diagnóstico copiado».
                toast("Diagnóstico copiado")
            } catch (e: Exception) {
                screenStatus = "No se pudo copiar al portapapeles."
                screenStatusColor = Red
            } finally {
                mgmtBusy = false
            }
        }
    }

    fun runWhitelist() {
        if (whitelistBusy) return
        whitelistBusy = true
        showWhitelist = true
        whitelistReport = null
        whitelistError = null
        screenStatus = "Comprobando listas blancas…"
        screenStatusColor = SecondaryText
        scope.launch {
            try {
                val report = viewModel.checkWhitelist()
                whitelistReport = report
                screenStatus = "Listas blancas: ${report.title}"
                screenStatusColor = qualityColor(report.colorHex)
            } catch (e: Exception) {
                whitelistError = humanizeError(e)
                screenStatus = "Error: ${humanizeError(e)}"
                screenStatusColor = Red
            } finally {
                whitelistBusy = false
            }
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXXS)) {
                ScreenTitle(text = "Red")
                Text(
                    text = "Bandas, antena y router",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = FontHeaderSubtitle
                )
                // El estado va a 16 dp del bloque de cabecera (vista:
                // `.head-row{margin-bottom:16px}`, HTML :411): 4 del
                // hueco de la columna + 8 de este separador + 4 del
                // hueco de la columna.
                Spacer(Modifier.height(8.dp))
                Text(
                    text = screenStatus,
                    color = screenStatusColor,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontHeaderSubtitle
                )
            }
        }
    ) {
        BandLockPanel(
            state = bandLockState,
            viewModel = viewModel,
            onConfig = { config -> antennaCode = config.antenna },
            showStatus = false,
            compact = true,
            externalBusy = antennaBusy,
            modifier = Modifier.staggeredEnter(0)
        )
        // Antena (relleno 12×16 px de la vista viva).
        CrystalCard(
            contentPadding = PaddingValues(horizontal = SpaceS, vertical = CardPaddingCompact),
            modifier = Modifier.fillMaxWidth().staggeredEnter(1)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                CardHeaderRow(
                    icon = AppIcons.Waves,
                    title = "Antena",
                    rightText = antennaHeaderText,
                    // Cabecera Antena→botones 12 dp (vista:
                    // `#antenna-seg{margin-top:12px}`, HTML :722):
                    // 8 del hueco de la columna + 4 de este relleno.
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    for (mode in listOf(
                        AntennaMode.AUTO,
                        AntennaMode.INTERNAL,
                        AntennaMode.EXTERNAL_BOTH,
                        AntennaMode.EXTERNAL_1
                    )) {
                        AntennaModeButton(
                            mode = mode,
                            active = antennaMode == mode,
                            // Como los 8 botones de Acciones y Gestión:
                            // bloqueados durante CUALQUIER operación en
                            // curso (fijación, gestión o antena), no
                            // solo durante el cambio de antena.
                            enabled = !busy,
                            onClick = { if (antennaMode != mode) pendingAntenna = mode },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        // Gestión del router (radio 16 px, relleno 12 px, igual que Acciones).
        CrystalCard(
            compact = true,
            modifier = Modifier.fillMaxWidth().staggeredEnter(2)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                CardHeaderRow(
                    icon = AppIcons.Router,
                    title = "Gestión del router",
                    titleColor = Emerald,
                    tileSize = 28.dp,
                    iconSize = 15.dp,
                    tileRadius = 8.dp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    CrystalButton(
                        text = "Reconectar enlace",
                        onClick = { showReattach = true },
                        enabled = !busy,
                        icon = AppIcons.Link,
                        fontSize = FontChip,
                        iconSize = 16.dp,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = "Reiniciar router",
                        onClick = { showReboot = true },
                        style = ButtonStyle.Danger,
                        enabled = !busy,
                        icon = AppIcons.Power,
                        fontSize = FontChip,
                        iconSize = 16.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    CrystalButton(
                        text = "Copiar diagnóstico",
                        onClick = { copyDiagnostics() },
                        enabled = !busy,
                        icon = AppIcons.Paste,
                        fontSize = FontChip,
                        iconSize = 16.dp,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = "Listas blancas",
                        onClick = { runWhitelist() },
                        style = ButtonStyle.Primary,
                        enabled = !busy,
                        icon = AppIcons.ShieldCheck,
                        fontSize = FontChip,
                        iconSize = 16.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "«Listas blancas» comprueba si el operador está filtrando internet: " +
                        "prueba TCP + TLS contra sitios de la lista blanca y sitios neutrales de control.",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody,
                    // Apoyo de Gestión a 12 dp de los botones (vista:
                    // `margin-top:12px`, HTML :1560): 8 del hueco de
                    // la columna + 4 de este relleno.
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
    if (showReattach) {
        ConfirmDialog(
            title = "Reconectar enlace",
            message = "Apaga y vuelve a encender los datos móviles del router. " +
                "Internet se cortará unos segundos.",
            confirmText = "Reconectar",
            onConfirm = {
                showReattach = false
                doReattach()
            },
            onDismiss = { showReattach = false }
        )
    }
    if (showReboot) {
        ConfirmDialog(
            title = "Reiniciar el router",
            message = "La conexión se cortará durante aproximadamente un minuto " +
                "mientras el router vuelve a arrancar.",
            confirmText = "Reiniciar",
            confirmDanger = true,
            onConfirm = {
                showReboot = false
                doReboot()
            },
            onDismiss = { showReboot = false }
        )
    }
    pendingAntenna?.let { mode ->
        ConfirmDialog(
            title = "Cambio de antena",
            message = "Cambiar la antena a «${mode.labelEs}».",
            confirmText = "Cambiar",
            onConfirm = {
                pendingAntenna = null
                applyAntenna(mode)
            },
            onDismiss = { pendingAntenna = null }
        )
    }
    if (showWhitelist) {
        WhitelistSheet(
            report = whitelistReport,
            error = whitelistError,
            busy = whitelistBusy,
            onRepeat = { runWhitelist() },
            // Como el botón «Cerrar» (deshabilitado durante la
            // prueba) y como la hoja APN durante el guardado (F5):
            // el velo y el atrás tampoco cierran mientras la prueba
            // corre; si no, la hoja no se podría reabrir hasta que
            // terminara (runWhitelist ignora la llamada con busy).
            onDismiss = { if (!whitelistBusy) showWhitelist = false }
        )
    }
}

/** «Automática» para el modo Auto; el resto usa su etiqueta. */
private fun antennaAdjective(mode: AntennaMode): String =
    if (mode == AntennaMode.AUTO) "Automática" else mode.labelEs

private fun antennaIcon(mode: AntennaMode): ImageVector = when (mode) {
    AntennaMode.AUTO -> AppIcons.Autorenew
    AntennaMode.INTERNAL -> ViewIcons.AntennaInternal
    AntennaMode.EXTERNAL_BOTH -> ViewIcons.AntennaExternal
    AntennaMode.EXTERNAL_1 -> ViewIcons.AntennaMixed
}

/**
 * Cabecera de tarjeta de Red (vista, build c3e6d443): título a la
 * izquierda, a 15 px; con texto a la derecha (Antena,
 * «Antena actual: …»), ese texto va a 12 px con la etiqueta en
 * gris y el valor en blanco semibold (`.antenna-now`, HTML
 * :716-721), pegado a la derecha; sin texto a la derecha
 * (Gestión), toda la cabecera (baldosa + título) se centra como
 * grupo. Baldosa con radio de 10 px.
 */
@Composable
private fun CardHeaderRow(
    icon: ImageVector,
    title: String,
    rightText: AnnotatedString? = null,
    titleColor: Color = White,
    tileSize: Dp = 30.dp,
    iconSize: Dp = 16.dp,
    tileRadius: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (rightText == null) Arrangement.Center else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(RoundedCornerShape(tileRadius))
                .glassSurface(RoundedCornerShape(tileRadius))
                .border(BorderWidth, GlassBorder, RoundedCornerShape(tileRadius)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = Emerald
            )
        }
        Text(
            text = title,
            color = titleColor,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = FontSectionTitle,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .padding(start = SpaceXS)
                .then(if (rightText == null) Modifier else Modifier.weight(1f))
        )
        if (rightText != null) {
            Text(
                text = rightText,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontLabel
            )
        }
    }
}

/**
 * Botón de modo de antena de la vista viva: 48 dp, texto 12,5 sp,
 * icono 15 dp, hueco icono→texto 5 dp. Activo: fondo esmeralda
 * 15 %, borde 48 %, texto #C9FFE7 y brillo
 * `0 0 12px rgba(52,245,165,.16)` (HTML :731-736). Inactivo:
 * cristal, texto en gris 65 % (`SecondaryText`).
 *
 * Animaciones (Etapa 3): presión .97 + brillo 1.28; el activo
 * (velo, borde y color del contenido) anima en .28s; la opacidad
 * de deshabilitado también anima en .28s.
 */
@Composable
private fun AntennaModeButton(
    mode: AntennaMode,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val veilAlpha by animateFloatAsState(
        targetValue = if (active) 0.15f else 0f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "veilAlpha"
    )
    val borderAlpha by animateFloatAsState(
        targetValue = if (active) 0.48f else 0f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "borderAlpha"
    )
    val contentColor by animateColorAsState(
        targetValue = if (active) MintText else SecondaryText,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "contentColor"
    )
    val disabledAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.45f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "disabledAlpha"
    )
    val shape = PillShape
    Box(
        modifier = modifier
            .height(ButtonHeight)
            .shadow(
                elevation = if (active) 12.dp else 0.dp,
                shape = shape,
                spotColor = Emerald.copy(alpha = 0.16f),
                ambientColor = Emerald.copy(alpha = 0.16f)
            )
            .pressEffect(
                scale = 0.97f,
                brighten = 0.12f,
                enabled = enabled,
                shape = shape,
                onClick = onClick
            )
            .graphicsLayer { alpha = disabledAlpha },
        contentAlignment = Alignment.Center
    ) {
        // Base cristal siempre; el velo esmeralda y el borde animan.
        Box(
            modifier = Modifier
                .matchParentSize()
                .glassSurface(shape)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Emerald.copy(alpha = veilAlpha), shape)
                .border(BorderWidth, Emerald.copy(alpha = borderAlpha), shape)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = antennaIcon(mode),
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = contentColor
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = mode.labelEs,
                color = contentColor,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontCaption,
                maxLines = 1
            )
        }
    }
}

/**
 * Hoja de listas blancas de la vista viva: se abre al pulsar el
 * botón y ejecuta la prueba real; antes de correr, cada fila
 * muestra «—»; al correr, cada fila pasa de «Probando…» a su
 * resultado real («TCP ✓ · TLS ✓ · OK» o el error), la primera
 * a los 500 ms y una cada 280 ms, y el veredicto queda dentro de
 * la hoja. Nada de esto se simula: los resultados y el veredicto
 * vienen del núcleo.
 */
@Composable
private fun WhitelistSheet(
    report: WhitelistReport?,
    error: String?,
    busy: Boolean,
    onRepeat: () -> Unit,
    onDismiss: () -> Unit
) {
    var revealed by remember { mutableStateOf(0) }
    LaunchedEffect(report) {
        revealed = 0
        if (report != null) {
            // Vista viva: primera fila a los 500 ms, una cada 280 ms.
            delay(500)
            val total = report.white.size + report.neutral.size
            repeat(total) {
                revealed++
                delay(280)
            }
        }
    }
    CrystalSheet(onDismiss = onDismiss) {
        SheetCard {
            SheetTitle("Listas blancas")
            Spacer(Modifier.height(SpaceXS))
            // Párrafo introductorio exacto de la vista (HTML :1875).
            Text(
                text = "Prueba de filtrado del operador: conexión TCP y saludo TLS (SNI) " +
                    "al puerto 443. Un sitio «responde» solo si el saludo TLS se completa; " +
                    "así se distingue el bloqueo por IP del bloqueo por SNI.",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontBody
            )
            Spacer(Modifier.height(SpaceXS))
            WhitelistGroup(
                label = "En la lista blanca del operador",
                hosts = WhitelistHostsRu,
                results = report?.white ?: emptyList(),
                revealed = revealed,
                offset = 0
            )
            Spacer(Modifier.height(SpaceXS))
            WhitelistGroup(
                label = "Control · sitios neutrales",
                hosts = ControlHostsNeutral,
                results = report?.neutral ?: emptyList(),
                revealed = revealed,
                offset = report?.white?.size ?: WhitelistHostsRu.size
            )
            if (report != null) {
                Spacer(Modifier.height(SpaceS))
                // Veredicto en caja (vista `.wl-verdict`, HTML :904-905):
                // superficie secundaria OPACA con relleno 16 y radio
                // 24, título 16 px en verde esmeralda y detalle
                // 13,5 px en gris (antes era CrystalCard de cristal).
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            SheetSurfaceSecondary,
                            RoundedCornerShape(CardRadius)
                        )
                        .border(
                            BorderWidth,
                            SheetBorder,
                            RoundedCornerShape(CardRadius)
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = report.title,
                        color = Emerald,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = report.detail,
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontHeaderSubtitle
                    )
                }
            }
            if (error != null) {
                Spacer(Modifier.height(SpaceS))
                Text(
                    text = error,
                    color = Red,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
            Spacer(Modifier.height(SpaceS))
            Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                CrystalButton(
                    text = "Repetir prueba",
                    onClick = onRepeat,
                    enabled = !busy,
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = "Cerrar",
                    onClick = onDismiss,
                    style = ButtonStyle.Primary,
                    enabled = !busy,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Grupo de destinos de la hoja: nombre a la izquierda, resultado a la derecha. */
@Composable
private fun WhitelistGroup(
    label: String,
    hosts: List<Pair<String, Int>>,
    results: List<ProbeResult>,
    revealed: Int,
    offset: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(SpaceXXS)) {
        Text(
            text = label.uppercase(),
            color = SecondaryText,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = FontLabel,
            letterSpacing = LabelTracking
        )
        hosts.forEachIndexed { index, (host, _) ->
            val result = results.getOrNull(index)
            val shown = result != null && index + offset < revealed
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = host,
                    color = White,
                    fontFamily = JetBrainsMono,
                    fontSize = FontHeaderSubtitle,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = probeResultText(result, shown),
                    color = probeResultColor(result, shown),
                    fontFamily = Inter,
                    fontSize = FontCaption
                )
            }
        }
    }
}

private fun probeResultText(result: ProbeResult?, shown: Boolean): String = when {
    // Antes de correr la prueba la vista muestra «—» (HTML :1877).
    result == null -> "—"
    !shown -> "Probando…"
    result.ok -> "TCP ✓ · TLS ✓ · OK"
    result.tcpOk -> "TCP ✓ · TLS ✗ · ${result.detail}"
    else -> "TCP ✗ · ${result.detail}"
}

private fun probeResultColor(result: ProbeResult?, shown: Boolean): Color = when {
    result == null || !shown -> SecondaryText
    result.ok -> Emerald
    else -> Red
}
