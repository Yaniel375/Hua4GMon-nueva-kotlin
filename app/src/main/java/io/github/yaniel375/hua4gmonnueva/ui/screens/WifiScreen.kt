package io.github.yaniel375.hua4gmonnueva.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.WifiAuthMode
import io.github.yaniel375.hua4gmonnueva.data.WifiSettings
import io.github.yaniel375.hua4gmonnueva.data.WifiWpaEncryption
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
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Wi-Fi (Fase 1 del proyecto WebUI): nombre, clave y ajustes de la
 * red inalámbrica del router, leídos y escritos de verdad
 * (`wlan/basic-settings`, `wlan/security-settings`,
 * `wlan/multi-basic-settings`, `wlan/handover-setting`).
 *
 * La configuración se lee al entrar y se muestra tal cual (sin
 * valores inventados). Cada cambio se guarda con confirmación y se
 * confirma por relectura cuando es posible. Al aplicar, la Wi-Fi
 * se reinicia (WifiRestart = 1) y el teléfono se desconecta: si la
 * relectura no llega, NO se finge éxito ni error («Cambio enviado.
 * Reconéctate a la Wi-Fi nueva para confirmarlo.»).
 *
 * Lo que NO está: el canal Wi-Fi (el firmware de esta generación
 * no expone ese ajuste: `wlan/wififrequence` es ingeniería inversa
 * sin implementar por Huawei) y el modo WEP compartido (SHARE: sin
 * campo de clave WEP en la pantalla, no se puede escribir con
 * seguridad; si el router lo trae, se muestra y no se toca).
 */
@Composable
fun WifiScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    var settings by remember { mutableStateOf<WifiSettings?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    // Campos editables (se inicializan con la configuración real al cargar).
    var ssid by remember { mutableStateOf("") }
    var hide by remember { mutableStateOf(false) }
    var wifiOn by remember { mutableStateOf(true) }
    var selectedAuth by remember { mutableStateOf<WifiAuthMode?>(null) }
    var selectedWpa by remember { mutableStateOf<WifiWpaEncryption?>(null) }
    var psk by remember { mutableStateOf("") }
    var showPsk by remember { mutableStateOf(false) }
    var guestOn by remember { mutableStateOf(false) }
    var selectedHandover by remember { mutableStateOf<Int?>(null) }

    var formError by remember { mutableStateOf<String?>(null) }
    var showWifiOff by remember { mutableStateOf(false) }
    var showSaveBasic by remember { mutableStateOf(false) }
    var showSaveSecurity by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Copia la configuración leída a los campos editables. */
    fun applyLoaded(s: WifiSettings) {
        settings = s
        ssid = s.ssid
        hide = s.hide
        wifiOn = s.enabled
        selectedAuth = WifiAuthMode.fromApi(s.authMode)
        selectedWpa = WifiWpaEncryption.fromApi(s.wpaEncryption)
        psk = s.psk
        guestOn = s.guestEnabled ?: false
        selectedHandover = s.handover
    }

    fun load() {
        loading = true
        loadError = null
        scope.launch {
            try {
                val s = viewModel.wifiSettings()
                applyLoaded(s)
                statusText = "Configuración leída del router."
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

    /**
     * Aplica un cambio y confirma por relectura. `onAccepted` corre
     * cuando el POST pasó (el router lo aceptó) aunque la relectura
     * falle: el interruptor refleja lo aceptado, no lo confirmado.
     * `unconfirmedText` es el aviso ámbar de ese caso.
     */
    fun applyWifi(
        what: String,
        unconfirmedText: String,
        onAccepted: () -> Unit = {},
        call: suspend () -> WifiSettings?
    ) {
        if (busy) return
        busy = true
        formError = null
        statusText = "Aplicando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val result = call()
                onAccepted()
                if (result != null) {
                    applyLoaded(result)
                    statusText = "$what actualizada."
                    statusColor = Emerald
                    toast("$what actualizada")
                } else {
                    statusText = unconfirmedText
                    statusColor = Amber
                    toast("Cambio enviado · reconéctate para confirmarlo")
                }
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    fun applyWifiEnabled(enabled: Boolean) {
        if (enabled) {
            applyWifi(
                what = "Wi-Fi",
                unconfirmedText = "Wi-Fi encendida, sin confirmar: pulsa «Actualizar» " +
                    "al volver a conectarte.",
                onAccepted = { wifiOn = true },
                call = { viewModel.setWifiEnabled(true) }
            )
        } else {
            applyWifi(
                what = "Wi-Fi",
                unconfirmedText = "Wi-Fi apagada. Sin Wi-Fi no podrás volver a entrar " +
                    "desde el teléfono: conecta el módem por USB a un ordenador " +
                    "y abre 192.168.8.1 para encenderla.",
                onAccepted = { wifiOn = false },
                call = { viewModel.setWifiEnabled(false) }
            )
        }
    }

    fun applyGuestEnabled(enabled: Boolean) {
        applyWifi(
            what = "Red de invitados",
            unconfirmedText = "Cambio enviado. La Wi-Fi se reinició: pulsa " +
                "«Actualizar» al volver a conectarte.",
            onAccepted = { guestOn = enabled },
            call = { viewModel.setWifiGuestEnabled(enabled) }
        )
    }

    fun applyHandover(value: Int) {
        applyWifi(
            what = "Handover",
            unconfirmedText = "Handover enviado, sin confirmar.",
            onAccepted = { selectedHandover = value },
            call = { viewModel.setWifiHandover(value) }
        )
    }

    // Las propiedades delegadas no admiten smart cast: se copian a
    // valores locales antes de compararlas.
    val loaded = settings
    val auth = selectedAuth
    val wpa = selectedWpa
    val securityEditable = loaded?.let { WifiAuthMode.fromApi(it.authMode) != null } ?: false
    val basicChanged = loaded?.let { ssid != it.ssid || hide != it.hide } ?: false
    val effectivePsk = if (auth == WifiAuthMode.OPEN) "" else psk
    val securityChanged = loaded?.let { s ->
        (auth != null && auth.apiValue != s.authMode) ||
            (wpa != null && wpa.apiValue != s.wpaEncryption) ||
            effectivePsk != s.psk
    } ?: false

    fun saveBasic() {
        val error = when {
            ssid.trim().isBlank() -> "Escribe el nombre de la red Wi-Fi."
            ssid.trim().length > 32 -> "El nombre de la red no puede tener más de 32 caracteres."
            else -> null
        }
        if (error != null) {
            formError = error
            return
        }
        formError = null
        showSaveBasic = true
    }

    fun saveSecurity() {
        val currentAuth = auth
        val currentWpa = wpa
        val error = when {
            currentAuth == null -> "El modo actual no se puede cambiar desde aquí."
            currentWpa == null -> "El cifrado actual no se puede cambiar desde aquí."
            currentAuth.needsKey && psk.length < 8 ->
                "La clave Wi-Fi debe tener al menos 8 caracteres."
            else -> null
        }
        if (error != null) {
            formError = error
            return
        }
        formError = null
        showSaveSecurity = true
    }

    LaunchedEffect(Unit) { load() }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = onBack)
                ScreenTitle(
                    text = "Wi-Fi",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Nombre, clave y ajustes de la red inalámbrica",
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
                    text = "Leyendo la configuración Wi-Fi…",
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
                        fontSize = FontBody
                    )
                    CrystalButton(
                        text = "Reintentar",
                        onClick = ::load,
                        style = ButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else if (loaded != null) {
            SectionHeader(text = "Red Wi-Fi")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    WifiToggleRow(
                        title = "Wi-Fi",
                        sub = "La red inalámbrica del router",
                        active = wifiOn,
                        enabled = !busy,
                        onToggle = {
                            if (wifiOn) showWifiOff = true else applyWifiEnabled(true)
                        }
                    )
                    FieldLabel("Nombre de la red (SSID)")
                    CrystalTextField(
                        value = ssid,
                        onValueChange = { ssid = it; formError = null },
                        hint = "Nombre de la red",
                        leadingIcon = AppIcons.Wifi,
                        modifier = Modifier.fillMaxWidth()
                    )
                    WifiToggleRow(
                        title = "Ocultar SSID",
                        sub = "La red no aparece en la lista de Wi-Fi",
                        active = hide,
                        enabled = !busy,
                        onToggle = { if (!busy) { hide = !hide; formError = null } }
                    )
                    Text(
                        text = "Cambiar el nombre o la clave desconecta el teléfono: " +
                            "tendrás que volver a conectarte con los datos nuevos.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontHeaderSubtitle
                    )
                    CrystalButton(
                        text = if (busy) "Aplicando…" else "Guardar nombre",
                        onClick = ::saveBasic,
                        style = ButtonStyle.Primary,
                        enabled = basicChanged && !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            SectionHeader(text = "Seguridad")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    if (!securityEditable) {
                        Text(
                            text = "Modo actual: ${loaded.authMode}. Este modo no se " +
                                "puede cambiar desde aquí.",
                            color = Amber,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    } else {
                        FieldLabel("Autenticación")
                        for (mode in WifiAuthMode.entries) {
                            WifiRadioRow(
                                label = mode.labelEs,
                                selected = auth == mode,
                                enabled = !busy,
                                onClick = { selectedAuth = mode; formError = null }
                            )
                        }
                        FieldLabel("Cifrado WPA")
                        for (encryption in WifiWpaEncryption.entries) {
                            WifiRadioRow(
                                label = encryption.apiValue,
                                selected = wpa == encryption,
                                enabled = !busy && auth != WifiAuthMode.OPEN,
                                onClick = { selectedWpa = encryption; formError = null }
                            )
                        }
                        FieldLabel("Clave WPA")
                        CrystalTextField(
                            value = psk,
                            onValueChange = { psk = it; formError = null },
                            hint = "Clave de la red Wi-Fi",
                            password = !showPsk,
                            keyboardType = KeyboardType.Password,
                            enabled = auth != WifiAuthMode.OPEN,
                            leadingIcon = ViewIcons.Key,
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
                        CrystalButton(
                            text = if (busy) "Aplicando…" else "Guardar seguridad",
                            onClick = ::saveSecurity,
                            style = ButtonStyle.Primary,
                            enabled = securityChanged && !busy,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            if (loaded.handover != null || loaded.guestEnabled != null) {
                SectionHeader(text = "Avanzado")
                CrystalCard(
                    compact = true,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(2)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                        if (loaded.handover != null) {
                            FieldLabel("Al perder la Wi-Fi")
                            WifiRadioRow(
                                label = "Preferir Wi-Fi",
                                sub = "Intentar volver a la Wi-Fi antes que a los datos",
                                selected = selectedHandover == 2,
                                enabled = !busy,
                                onClick = {
                                    if (selectedHandover != 2) applyHandover(2)
                                }
                            )
                            WifiRadioRow(
                                label = "Preferir 3G",
                                sub = "Pasar a los datos móviles antes",
                                selected = selectedHandover == 0,
                                enabled = !busy,
                                onClick = {
                                    if (selectedHandover != 0) applyHandover(0)
                                }
                            )
                        }
                        if (loaded.guestEnabled != null) {
                            WifiToggleRow(
                                title = "Red de invitados",
                                sub = "Una segunda red Wi-Fi para visitas",
                                active = guestOn,
                                enabled = !busy,
                                onToggle = { applyGuestEnabled(!guestOn) }
                            )
                        }
                    }
                }
            }
            if (formError != null) {
                Text(
                    text = formError!!,
                    color = Red,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(3)
                )
            }
            CrystalButton(
                text = "Actualizar",
                onClick = {
                    if (basicChanged || securityChanged) showDiscard = true else load()
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3)
            )
            Text(
                text = "El canal Wi-Fi no se puede cambiar desde la app: el " +
                    "firmware no expone ese ajuste.",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontHeaderSubtitle,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().staggeredEnter(4)
            )
        }
    }
    if (showWifiOff) {
        ConfirmDialog(
            title = "Apagar la Wi-Fi",
            message = "Todos los equipos conectados se desconectarán, incluido " +
                "este teléfono. Sin Wi-Fi no podrás volver a entrar desde la " +
                "app: para encenderla de nuevo tendrás que conectar el módem " +
                "por USB a un ordenador y abrir 192.168.8.1.",
            confirmText = "Apagar",
            confirmDanger = true,
            onConfirm = {
                showWifiOff = false
                applyWifiEnabled(false)
            },
            onDismiss = { showWifiOff = false }
        )
    }
    if (showSaveBasic) {
        ConfirmDialog(
            title = "Cambiar el nombre de la red",
            message = "El nombre pasará a ser «$ssid»" +
                (if (hide) " y la red quedará oculta" else "") +
                ". Al aplicar, la Wi-Fi se reinicia y el teléfono se " +
                "desconectará: vuelve a conectarte con el nombre nuevo.",
            confirmText = "Aplicar",
            onConfirm = {
                showSaveBasic = false
                applyWifi(
                    what = "Nombre de la red",
                    unconfirmedText = "Cambio enviado. Reconéctate a la Wi-Fi nueva " +
                        "para confirmarlo.",
                    call = { viewModel.setWifiBasic(ssid.trim(), hide) }
                )
            },
            onDismiss = { showSaveBasic = false }
        )
    }
    if (showSaveSecurity) {
        val mode = auth
        ConfirmDialog(
            title = "Cambiar la seguridad Wi-Fi",
            message = "La seguridad pasará a ${mode?.labelEs ?: "—"}" +
                (if (mode?.needsKey == true) " con la clave nueva" else " (red abierta, sin clave)") +
                ". Al aplicar, la Wi-Fi se reinicia y el teléfono se " +
                "desconectará: vuelve a conectarte con la clave nueva.",
            confirmText = "Aplicar",
            onConfirm = {
                showSaveSecurity = false
                val currentMode = auth
                val currentWpa = wpa
                if (currentMode != null && currentWpa != null) {
                    applyWifi(
                        what = "Seguridad Wi-Fi",
                        unconfirmedText = "Cambio enviado. Reconéctate a la Wi-Fi nueva " +
                            "para confirmarlo.",
                        call = {
                            viewModel.setWifiSecurity(
                                currentMode.apiValue,
                                currentWpa.apiValue,
                                effectivePsk
                            )
                        }
                    )
                }
            },
            onDismiss = { showSaveSecurity = false }
        )
    }
    if (showDiscard) {
        ConfirmDialog(
            title = "Descartar cambios",
            message = "Tienes cambios sin guardar: se perderán.",
            confirmText = "Descartar cambios",
            onConfirm = {
                showDiscard = false
                load()
            },
            onDismiss = { showDiscard = false }
        )
    }
}

/** Fila con título, subtítulo e interruptor (como las filas de ajustes). */
@Composable
private fun WifiToggleRow(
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
        ToggleSwitch(active = active, onToggle = onToggle, enabled = enabled)
    }
}

/**
 * Fila de opción con punto de radio (como la opción «Acento
 * esmeralda» de la hoja Tema): píldora de cristal de 52 dp con el
 * texto a la izquierda y el punto a la derecha (22 px, punto
 * esmeralda de 10 px al elegir).
 */
@Composable
private fun WifiRadioRow(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    sub: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // Mínimo 52 dp (como la fila de radio de Tema); crece si
            // lleva subtítulo (handover), para no recortar el texto.
            .heightIn(min = ButtonHeight + 4.dp)
            .shadow(14.dp, PillShape)
            .glassSurface(PillShape)
            .border(BorderWidth, GlassBorder, PillShape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .pressEffect(
                scale = 0.98f,
                brighten = 0.08f,
                enabled = enabled,
                shape = PillShape,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = if (enabled) White else SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody
            )
            if (sub != null) {
                Text(
                    text = sub,
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontHeaderSubtitle
                )
            }
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(
                    2.dp,
                    if (selected) Emerald else Color.White.copy(alpha = 0.35f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Emerald)
                )
            }
        }
    }
}
