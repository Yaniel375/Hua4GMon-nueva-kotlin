package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.yaniel375.hua4gmonnueva.data.RouterApiException
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.WifiSettings
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.ToggleSwitch
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.StepSegmentGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Configuración rápida (Quick Setup, SETTINGS › Quick Setup): el
 * asistente de puesta en marcha de la WebUI en 3 pasos.
 *
 * - Paso 1 — Wi-Fi: nombre, clave WPA (con Mostrar/Ocultar),
 *   ocultar SSID y descarga automática de actualizaciones (el
 *   paso 1 del asistente original: GET/POST
 *   `online-update/autoupdate-config`, un interruptor real; la
 *   sección solo aparece si el firmware trae el endpoint).
 * - Paso 2 — Contraseña del router: actual + nueva + repetir,
 *   con las mismas validaciones que la hoja del Menú; se puede
 *   saltar sin cambiar la contraseña.
 * - Paso 3 — Resumen: lo que se va a aplicar + «Aplicar» con
 *   confirmación.
 *
 * Al aplicar, SSID + clave + ocultar + contraseña van EN UNA
 * SOLA LLAMADA (POST `wlan/wlan-guide-settings`, cifrado), como
 * hace la WebUI; la descarga automática va aparte (no
 * desconecta). Si el paso de la contraseña se saltó, la llamada
 * envía la contraseña actual en los tres campos de `accountInfo`
 * (la librería no tiene variante sin `accountInfo`) y la
 * contraseña no cambia. Cada cambio se confirma por relectura:
 * si no llega, NO se finge éxito («Cambio enviado, sin
 * confirmar»). Cambiar el SSID o la clave DESCONECTA el teléfono
 * (hay que reconectar con los datos nuevos); si además cambió
 * la contraseña y la sesión no se pudo reabrir, la app vuelve a
 * Conexión con la nueva prellenada (como el cambio de
 * contraseña del Menú).
 *
 * El asistente no sustituye a la pantalla Wi-Fi ni a la hoja de
 * Contraseña del Menú: las complementa. No cambia el modo de
 * autenticación (se conserva el leído) ni quita la clave: para
 * eso está la pantalla Wi-Fi.
 *
 * En DEMO los valores son del simulador (SSID «HUAWEI-E8372»,
 * clave «demo1234», contraseña «admin») y todo se confirma al
 * instante, sin desconexión.
 */
@Composable
fun QuickSetupScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit,
    onPasswordChanged: (String, Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    var step by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    var loadedSsid by remember { mutableStateOf("") }
    var loadedPsk by remember { mutableStateOf("") }
    var loadedHide by remember { mutableStateOf(false) }
    var loadedAutoUpdate by remember { mutableStateOf<Boolean?>(null) }

    var ssid by remember { mutableStateOf("") }
    var psk by remember { mutableStateOf("") }
    var hide by remember { mutableStateOf(false) }
    var autoUpdate by remember { mutableStateOf(false) }
    var showPsk by remember { mutableStateOf(false) }

    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showCurrent by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var skippedPassword by remember { mutableStateOf(false) }

    var stepError by remember { mutableStateOf<String?>(null) }
    var confirmApply by remember { mutableStateOf(false) }
    var applied by remember { mutableStateOf(false) }
    var appliedWifi by remember { mutableStateOf<WifiSettings?>(null) }
    var autoUpdateChanged by remember { mutableStateOf(false) }
    var autoUpdateConfirmed by remember { mutableStateOf<Boolean?>(null) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    fun load() {
        loading = true
        loadError = null
        // D-360-03: la cabecera mostraba «Sin datos» mientras se
        // cargaba (el estado inicial), como si no hubiera datos.
        statusText = "Leyendo los ajustes actuales…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val w = viewModel.wifiSettings()
                loadedSsid = w.ssid
                ssid = w.ssid
                loadedPsk = w.psk
                psk = w.psk
                loadedHide = w.hide
                hide = w.hide
                // La descarga automática es opcional: si el
                // firmware no trae el endpoint, la sección se
                // esconde en vez de fallar toda la pantalla.
                loadedAutoUpdate = runCatching { viewModel.autoupdateConfig() }.getOrNull()
                autoUpdate = loadedAutoUpdate ?: false
                statusText = "Ajustes leídos del router."
                statusColor = SecondaryText
            } catch (e: Exception) {
                loadError = humanizeError(e)
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                loading = false
            }
        }
    }

    fun validateWifi(): String? = when {
        ssid.isBlank() -> "Escribe el nombre de la red Wi-Fi."
        ssid.trim().length > 32 -> "El nombre de la red no puede tener más de 32 caracteres."
        psk.isNotEmpty() && psk.length < 8 ->
            "La clave Wi-Fi debe tener al menos 8 caracteres."
        loadedPsk.isNotEmpty() && psk.isEmpty() ->
            "La clave Wi-Fi no puede quedar vacía: para quitarla usa la pantalla Wi-Fi."
        else -> null
    }

    fun validatePassword(): String? = when {
        current.isBlank() -> "Escribe la contraseña actual."
        newPass.isBlank() -> "Escribe la contraseña nueva."
        newPass.length < 8 ->
            "La contraseña nueva debe tener al menos 8 caracteres."
        newPass == current ->
            "La contraseña nueva debe ser distinta de la actual."
        confirm != newPass ->
            "La confirmación no coincide con la contraseña nueva."
        else -> null
    }

    fun applyAll() {
        if (busy) return
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                // 1. Descarga automática (no desconecta): solo si cambió.
                val autoChanged =
                    loadedAutoUpdate != null && autoUpdate != loadedAutoUpdate
                autoUpdateChanged = autoChanged
                autoUpdateConfirmed = if (autoChanged) {
                    // B-F04: confirmado solo si lo leído es lo
                    // pedido (la relectura puede traer el valor
                    // viejo); si difiere, null («sin confirmar»),
                    // como si no hubiera llegado.
                    viewModel.setAutoupdateConfig(autoUpdate)
                        ?.takeIf { it == autoUpdate }
                } else {
                    null
                }
                // 2. Wi-Fi + contraseña en una sola llamada.
                val newPassword = if (skippedPassword) null else newPass
                val result = viewModel.applyGuideSettings(
                    ssid.trim(), psk, hide,
                    if (skippedPassword) null else current,
                    newPassword
                )
                appliedWifi = result.wifi
                applied = true
                if (result.wifi != null) {
                    statusText = "Configuración rápida aplicada."
                    statusColor = Emerald
                    toast("Configuración rápida aplicada")
                } else {
                    statusText = "Cambio enviado, sin confirmar: " +
                        "reconéctate a la Wi-Fi nueva para comprobarlo."
                    statusColor = Amber
                }
                if (result.passwordChanged && newPassword != null) {
                    onPasswordChanged(newPassword, result.passwordReconnected)
                }
            } catch (e: Exception) {
                val api = e as? RouterApiException
                val base = "Error: " + when (api?.code) {
                    108002 -> "Contraseña actual incorrecta."
                    108007 -> "Demasiados intentos: espera e inténtalo de nuevo."
                    else -> humanizeError(e)
                }
                // D-360-04: la descarga automática se aplica ANTES
                // de la guía (y no desconecta): si la guía falla,
                // ese cambio ya quedó aplicado y antes el usuario
                // solo veía el error de la guía, sin saber que la
                // mitad de la operación sí se hizo (residuo del
                // bloqueante H1, que era la misma operación a
                // medias). Solo se afirma si la relectura lo
                // confirmó (`autoUpdateConfirmed != null`): si el
                // POST falló, no se afirma nada.
                statusText = base + if (autoUpdateChanged && autoUpdateConfirmed != null) {
                    " Las actualizaciones automáticas sí se aplicaron."
                } else {
                    ""
                }
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    BackHandler(enabled = !confirmApply) {
        if (!applied && step > 0) {
            stepError = null
            step--
        } else onBack()
    }

    // M-D-02 / NAV-01: mientras `busy`, el atrás se consume (este
    // BackHandler se registra después del de pasos y tiene prioridad
    // mientras está habilitado): salir del asistente cancelaría
    // `applyAll` entre sus dos llamadas (autoupdate y guía).
    BackHandler(enabled = busy) { /* Aplicando…: el atrás se consume. */ }

    // «Aplicar» solo si algo cambió frente a lo leído: aplicar sin
    // cambios reiniciaría la Wi-Fi (y desconectaría el teléfono)
    // sin necesidad.
    val hasChanges = ssid.trim() != loadedSsid || psk != loadedPsk ||
        hide != loadedHide ||
        (loadedAutoUpdate != null && autoUpdate != loadedAutoUpdate) ||
        !skippedPassword

    val stepTitles = listOf("Wi-Fi", "Contraseña del router", "Resumen")

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = {
                    if (!busy) {
                        if (!applied && step > 0) {
                            stepError = null
                            step--
                        } else onBack()
                    }
                })
                ScreenTitle(
                    text = "Configuración rápida",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Asistente de puesta en marcha",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = FontHeaderSubtitle
            )
            Spacer(Modifier.height(SpaceXS))
            Text(
                text = statusText,
                color = statusColor,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontHeaderSubtitle,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    ) {
        if (loading) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Text(
                    text = "Leyendo los ajustes actuales…",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else if (loadError != null) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = loadError!!,
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    CrystalButton(
                        text = "Reintentar",
                        onClick = ::load,
                        style = ButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else if (applied) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    val wifi = appliedWifi
                    if (wifi != null) {
                        Text(
                            text = "«${wifi.ssid}» confirmado.",
                            color = Emerald,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody
                        )
                    } else {
                        Text(
                            text = "Cambio enviado, sin confirmar: " +
                                "reconéctate a la Wi-Fi nueva para comprobarlo.",
                            color = Amber,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody
                        )
                    }
                    if (autoUpdateChanged) {
                        val confirmed = autoUpdateConfirmed
                        Text(
                            text = "Actualizaciones automáticas: " + when (confirmed) {
                                true -> "activadas."
                                false -> "desactivadas."
                                null -> "cambio enviado, sin confirmar."
                            },
                            color = if (confirmed == null) Amber else SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                }
            }
            CrystalButton(
                text = "Terminar",
                onClick = onBack,
                style = ButtonStyle.Primary,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            )
        } else {
            // Indicador de paso: 3 segmentos + «Paso X de 3 · título».
            Row(
                horizontalArrangement = Arrangement.spacedBy(StepSegmentGap),
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                for (i in 0..2) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(SpaceXXS)
                            .clip(PillShape)
                            .background(
                                if (i <= step) Emerald
                                else White.copy(alpha = 0.14f)
                            )
                    )
                }
            }
            Text(
                text = "Paso ${step + 1} de 3 · ${stepTitles[step]}",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontHeaderSubtitle,
                modifier = Modifier.staggeredEnter(1)
            )
            when (step) {
                0 -> {
                    SectionHeader(text = "Red Wi-Fi")
                    // B-08: los campos van en tarjeta compacta como
                    // en Wi-Fi (antes iban sueltos sobre negro).
                    CrystalCard(
                        compact = true,
                        modifier = Modifier.fillMaxWidth().staggeredEnter(2)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                            FieldLabel("Nombre de la red")
                            CrystalTextField(
                                value = ssid,
                                onValueChange = { ssid = it; stepError = null },
                                hint = "Nombre de la red Wi-Fi",
                                modifier = Modifier.fillMaxWidth()
                            )
                            FieldLabel("Clave Wi-Fi")
                            CrystalTextField(
                                value = psk,
                                onValueChange = { psk = it; stepError = null },
                                hint = "Clave de la red Wi-Fi",
                                password = !showPsk,
                                keyboardType = KeyboardType.Password,
                                trailingIcon = {
                                    Text(
                                        text = if (showPsk) "Ocultar" else "Mostrar",
                                        color = SecondaryText,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = FontBody,
                                        modifier = Modifier
                                            .clickable { showPsk = !showPsk }
                                            .padding(horizontal = SpaceXS, vertical = SpaceXS)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    CrystalCard(
                        compact = true,
                        modifier = Modifier.fillMaxWidth().staggeredEnter(4)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                            QuickToggleRow(
                                title = "Ocultar SSID",
                                sub = "La red no aparece en la lista de Wi-Fi",
                                active = hide,
                                enabled = !busy,
                                onToggle = { hide = !hide }
                            )
                            if (loadedAutoUpdate != null) {
                                QuickToggleRow(
                                    title = "Actualizaciones automáticas",
                                    sub = "Descargar actualizaciones del router " +
                                        "cuando estén disponibles",
                                    active = autoUpdate,
                                    enabled = !busy,
                                    onToggle = { autoUpdate = !autoUpdate }
                                )
                            }
                        }
                    }
                    Text(
                        text = "Al aplicar, la Wi-Fi se reinicia y el teléfono " +
                            "se desconecta: tendrás que reconectar con los " +
                            "datos nuevos.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody,
                        modifier = Modifier.staggeredEnter(5)
                    )
                    if (stepError != null) {
                        Text(
                            text = stepError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth().staggeredEnter(6)
                    ) {
                        CrystalButton(
                            text = "Cancelar",
                            onClick = onBack,
                            enabled = !busy,
                            height = ButtonHeight,
                            modifier = Modifier.weight(1f)
                        )
                        CrystalButton(
                            text = "Siguiente",
                            onClick = {
                                val error = validateWifi()
                                if (error != null) stepError = error else step = 1
                            },
                            style = ButtonStyle.Primary,
                            enabled = !busy,
                            height = ButtonHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                1 -> {
                    SectionHeader(text = "Contraseña del router")
                    // B-08: los campos van en tarjeta compacta como
                    // en Wi-Fi (antes iban sueltos sobre negro).
                    CrystalCard(
                        compact = true,
                        modifier = Modifier.fillMaxWidth().staggeredEnter(2)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                            FieldLabel("Contraseña actual")
                            CrystalTextField(
                                value = current,
                                onValueChange = { current = it; stepError = null },
                                hint = "Contraseña actual",
                                password = !showCurrent,
                                keyboardType = KeyboardType.Password,
                                trailingIcon = {
                                    Text(
                                        text = if (showCurrent) "Ocultar" else "Mostrar",
                                        color = SecondaryText,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = FontBody,
                                        modifier = Modifier
                                            .clickable { showCurrent = !showCurrent }
                                            .padding(horizontal = SpaceXS, vertical = SpaceXS)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            FieldLabel("Contraseña nueva")
                            CrystalTextField(
                                value = newPass,
                                onValueChange = { newPass = it; stepError = null },
                                hint = "Contraseña nueva (mínimo 8 caracteres)",
                                password = !showNew,
                                keyboardType = KeyboardType.Password,
                                trailingIcon = {
                                    Text(
                                        text = if (showNew) "Ocultar" else "Mostrar",
                                        color = SecondaryText,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = FontBody,
                                        modifier = Modifier
                                            .clickable { showNew = !showNew }
                                            .padding(horizontal = SpaceXS, vertical = SpaceXS)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            FieldLabel("Repetir la contraseña nueva")
                            CrystalTextField(
                                value = confirm,
                                onValueChange = { confirm = it; stepError = null },
                                hint = "Repetir la contraseña nueva",
                                password = !showConfirm,
                                keyboardType = KeyboardType.Password,
                                trailingIcon = {
                                    Text(
                                        text = if (showConfirm) "Ocultar" else "Mostrar",
                                        color = SecondaryText,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = FontBody,
                                        modifier = Modifier
                                            .clickable { showConfirm = !showConfirm }
                                            .padding(horizontal = SpaceXS, vertical = SpaceXS)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (stepError != null) {
                        Text(
                            text = stepError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    CrystalButton(
                        text = "Saltar este paso",
                        onClick = { stepError = null; skippedPassword = true; step = 2 },
                        enabled = !busy,
                        height = ButtonHeight,
                        modifier = Modifier.fillMaxWidth().staggeredEnter(5)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth().staggeredEnter(6)
                    ) {
                        CrystalButton(
                            text = "Atrás",
                            onClick = { stepError = null; step = 0 },
                            enabled = !busy,
                            height = ButtonHeight,
                            modifier = Modifier.weight(1f)
                        )
                        CrystalButton(
                            text = "Siguiente",
                            onClick = {
                                val error = validatePassword()
                                if (error != null) {
                                    stepError = error
                                } else {
                                    // Si antes se saltó el paso y ahora
                                    // se rellena, el salto ya no vale.
                                    skippedPassword = false
                                    step = 2
                                }
                            },
                            style = ButtonStyle.Primary,
                            enabled = !busy,
                            height = ButtonHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {
                    SectionHeader(text = "Resumen")
                    CrystalCard(
                        compact = true,
                        modifier = Modifier.fillMaxWidth().staggeredEnter(2)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                            QuickSummaryRow(
                                label = "Nombre Wi-Fi",
                                value = if (ssid.trim() != loadedSsid) {
                                    "«$loadedSsid» → «${ssid.trim()}»"
                                } else {
                                    "«$loadedSsid» (sin cambios)"
                                }
                            )
                            QuickSummaryRow(
                                label = "Clave Wi-Fi",
                                value = if (psk != loadedPsk) "cambiada" else "sin cambios"
                            )
                            QuickSummaryRow(
                                label = "Ocultar SSID",
                                value = (if (hide) "sí" else "no") +
                                    if (hide == loadedHide) " (sin cambios)" else ""
                            )
                            if (loadedAutoUpdate != null) {
                                QuickSummaryRow(
                                    label = "Actualizaciones automáticas",
                                    value = (if (autoUpdate) "activadas" else "desactivadas") +
                                        if (autoUpdate == loadedAutoUpdate) {
                                            " (sin cambios)"
                                        } else {
                                            ""
                                        }
                                )
                            }
                            QuickSummaryRow(
                                label = "Contraseña del router",
                                value = if (skippedPassword) {
                                    "sin cambios (paso saltado)"
                                } else {
                                    "cambiada"
                                }
                            )
                        }
                    }
                    Text(
                        text = "Al aplicar, el teléfono se desconecta de la " +
                            "Wi-Fi: tendrás que reconectar con los datos " +
                            "nuevos. Si cambias la contraseña, la sesión se " +
                            "cierra y la app vuelve a Conexión con la " +
                            "contraseña nueva prellenada.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody,
                        modifier = Modifier.staggeredEnter(3)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                        modifier = Modifier.fillMaxWidth().staggeredEnter(4)
                    ) {
                        CrystalButton(
                            text = "Atrás",
                            onClick = { stepError = null; step = 1 },
                            enabled = !busy,
                            height = ButtonHeight,
                            modifier = Modifier.weight(1f)
                        )
                        CrystalButton(
                            text = if (busy) "Aplicando…" else "Aplicar",
                            onClick = { confirmApply = true },
                            style = ButtonStyle.Primary,
                            enabled = !busy && hasChanges,
                            height = ButtonHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (confirmApply) {
        ConfirmDialog(
            title = "Aplicar la configuración rápida",
            message = "Se aplican el nombre y la clave Wi-Fi, " +
                (if (skippedPassword) "sin cambiar la contraseña" else "la contraseña nueva") +
                ". El teléfono se desconecta de la Wi-Fi y tendrás " +
                "que reconectar con los datos nuevos." +
                if (skippedPassword) "" else " La sesión se cierra y " +
                    "la app vuelve a Conexión con la contraseña nueva " +
                    "prellenada.",
            confirmText = "Aplicar",
            onConfirm = { confirmApply = false; applyAll() },
            onDismiss = { confirmApply = false }
        )
    }
}

/** Fila con título, subtítulo e interruptor (como las filas de ajustes). */
@Composable
private fun QuickToggleRow(
    title: String,
    sub: String,
    active: Boolean,
    onToggle: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = White,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody
            )
            Text(
                text = sub,
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontHeaderSubtitle
            )
        }
        // B-01: el interruptor respeta `enabled` (antes se podía
        // tocar durante «Aplicando…», mientras en Wi-Fi el mismo
        // control quedaba bloqueado por F2).
        ToggleSwitch(active = active, onToggle = onToggle, enabled = enabled)
    }
}

/** Una fila del resumen: etiqueta a la izquierda, valor a la derecha. */
@Composable
private fun QuickSummaryRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        // B-02: la etiqueta va a ancho natural y el valor se queda
        // todo el resto (antes ambos llevaban `weight(1f)` y el
        // valor solo tenía ~169 dp: el «viejo → nuevo» se recortaba
        // a 2 líneas sin que se viera el SSID nuevo completo).
        Text(
            text = label,
            color = SecondaryText,
            fontFamily = Inter,
            fontSize = FontBody
        )
        Text(
            text = value,
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = FontBody,
            textAlign = TextAlign.End,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
