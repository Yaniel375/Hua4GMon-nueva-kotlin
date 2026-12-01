package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.yaniel375.hua4gmonnueva.data.MacFilterSettings
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.normalizeMac
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.RadioRow
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/** Una MAC es válida si, normalizada, son 6 pares hexadecimales con dos puntos. */
private fun isValidMac(mac: String): Boolean =
    Regex("""^([0-9A-F]{2}:){5}[0-9A-F]{2}$""").matches(normalizeMac(mac))

/**
 * Filtro MAC (Fase 1 del proyecto WebUI, «lo barato»): quién puede
 * conectarse a la Wi-Fi del router (`wlan/multi-macfilter-settings`).
 *
 * La configuración se lee al entrar y se muestra tal cual (sin
 * valores inventados). El modo y la lista se guardan juntos con
 * «Guardar» y se confirman por relectura: si la relectura no llega,
 * NO se finge éxito («Cambio enviado, sin confirmar»).
 *
 * Interacción con el bloqueo por dispositivo de Inicio: ese botón
 * usa la lista negra (estado 2) y al bloquear escribe siempre en
 * ese modo; aquí se muestra la nota cuando el modo es lista
 * blanca, y al guardar se conserva el modo que trae la pantalla
 * (el leído del módem, salvo que el usuario lo cambie en el
 * selector).
 */
@Composable
fun MacFilterScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    var settings by remember { mutableStateOf<MacFilterSettings?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    // Campos editables (se inicializan con la configuración real al cargar).
    var selectedStatus by remember { mutableStateOf("0") }
    var entries by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var newMac by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }

    var formError by remember { mutableStateOf<String?>(null) }
    var showEmptyWhitelist by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Copia la configuración leída a los campos editables. */
    fun applyLoaded(s: MacFilterSettings) {
        settings = s
        selectedStatus = s.status
        entries = s.entries
    }

    fun load() {
        loading = true
        loadError = null
        // D-360-03: la cabecera mostraba «Sin datos» mientras se
        // cargaba (el estado inicial), como si no hubiera datos.
        statusText = "Leyendo el filtro MAC…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val s = viewModel.macFilterSettings()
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

    // Las propiedades delegadas no admiten smart cast: se copian a
    // valores locales antes de compararlas.
    val loaded = settings
    val status = selectedStatus
    val changed = loaded?.let {
        it.status != status || it.entries != entries
    } ?: false

    fun addEntry() {
        val mac = normalizeMac(newMac)
        val error = when {
            newMac.isBlank() -> "Escribe la dirección MAC del equipo."
            !isValidMac(newMac) ->
                "La MAC no es válida: usa 6 pares hexadecimales, como AA:BB:CC:DD:EE:FF."
            entries.size >= 32 -> "La lista solo admite 32 equipos."
            entries.any { normalizeMac(it.first) == mac } ->
                "Esa MAC ya está en la lista."
            else -> null
        }
        if (error != null) {
            formError = error
            return
        }
        formError = null
        entries = entries + (mac to newName.trim())
        newMac = ""
        newName = ""
    }

    fun doSave() {
        if (busy) return
        busy = true
        formError = null
        statusText = "Aplicando…"
        statusColor = SecondaryText
        val toSave = MacFilterSettings(status = status, entries = entries)
        scope.launch {
            try {
                val result = viewModel.setMacFilterSettings(toSave)
                if (result != null) {
                    applyLoaded(result)
                    statusText = "Filtro MAC actualizado."
                    statusColor = Emerald
                    toast("Filtro MAC actualizado")
                } else {
                    statusText = "Cambio enviado, sin confirmar: pulsa «Actualizar» " +
                        "para verlo."
                    statusColor = Amber
                    toast("Cambio enviado · pulsa Actualizar para confirmarlo")
                }
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    /**
     * Guardar: con lista blanca vacía ningún equipo podría
     * conectarse a la Wi-Fi (incluido este teléfono), así que se
     * pide confirmación explícita antes de aplicar.
     */
    fun save() {
        if (status == "1" && entries.isEmpty()) {
            showEmptyWhitelist = true
            return
        }
        doSave()
    }

    LaunchedEffect(Unit) { load() }

    // M-D-02 / NAV-01: mientras `busy`, el atrás se consume: salir
    // de la pantalla cancelaría la corrutina de `doSave` a mitad de
    // operación (mismo patrón que en Wi-Fi y Quick Setup).
    BackHandler(enabled = busy) { /* Aplicando…: el atrás se consume. */ }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = { if (!busy) onBack() })
                ScreenTitle(
                    text = "Filtro MAC",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Quién puede conectarse a la Wi-Fi",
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
                    text = "Leyendo el filtro MAC…",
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
        } else if (loaded != null) {
            SectionHeader(text = "Modo")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    RadioRow(
                        label = "Apagado",
                        sub = "Cualquier equipo puede conectarse",
                        selected = status == "0",
                        enabled = !busy,
                        onClick = { selectedStatus = "0"; formError = null }
                    )
                    RadioRow(
                        label = "Lista blanca",
                        sub = "Solo los equipos de la lista pueden conectarse",
                        selected = status == "1",
                        enabled = !busy,
                        onClick = { selectedStatus = "1"; formError = null }
                    )
                    RadioRow(
                        label = "Lista negra",
                        sub = "Los equipos de la lista no pueden conectarse",
                        selected = status == "2",
                        enabled = !busy,
                        onClick = { selectedStatus = "2"; formError = null }
                    )
                    if (status == "1") {
                        Text(
                            text = "El bloqueo por dispositivo de Inicio solo aplica " +
                                "en modo lista negra: con la lista blanca, solo " +
                                "los equipos de la lista pueden conectarse.",
                            color = Amber,
                            fontFamily = Inter,
                            fontSize = FontBody,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (status == "1" && entries.isEmpty()) {
                        Text(
                            text = "Con la lista blanca vacía ningún equipo podrá " +
                                "conectarse a la Wi-Fi.",
                            color = Amber,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            SectionHeader(text = "Lista")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    if (entries.isEmpty()) {
                        Text(
                            text = "La lista está vacía.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    } else {
                        for ((mac, name) in entries) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mac,
                                        color = White,
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = FontBody
                                    )
                                    if (name.isNotBlank()) {
                                        Text(
                                            text = name,
                                            color = SecondaryText,
                                            fontFamily = Inter,
                                            fontSize = FontHeaderSubtitle,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = "Quitar",
                                    color = Red,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = FontBody,
                                    modifier = Modifier
                                        .clickable(enabled = !busy) {
                                            entries = entries.filter {
                                                normalizeMac(it.first) != normalizeMac(mac)
                                            }
                                            formError = null
                                        }
                                        .padding(horizontal = SpaceXS, vertical = SpaceXS)
                                )
                            }
                        }
                    }
                    FieldLabel("Añadir equipo")
                    CrystalTextField(
                        value = newMac,
                        onValueChange = { newMac = it; formError = null },
                        hint = "AA:BB:CC:DD:EE:FF",
                        fontFamily = JetBrainsMono,
                        leadingIcon = AppIcons.ShieldCheck,
                        // D-360-02: «Añadir» ya se bloquea durante
                        // «Aplicando…»; el campo quedaba editable y
                        // lo escrito se perdía al releer sin avisar.
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CrystalTextField(
                        value = newName,
                        onValueChange = { newName = it; formError = null },
                        hint = "Nombre (opcional)",
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CrystalButton(
                        text = "Añadir",
                        onClick = ::addEntry,
                        style = ButtonStyle.Primary,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (formError != null) {
                Text(
                    text = formError!!,
                    color = Red,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(2)
                )
            }
            CrystalButton(
                text = if (busy) "Aplicando…" else "Guardar",
                onClick = ::save,
                style = ButtonStyle.Primary,
                enabled = changed && !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(2)
            )
            CrystalButton(
                text = "Actualizar",
                onClick = { if (changed) showDiscard = true else load() },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3)
            )
        }
    }
    if (showEmptyWhitelist) {
        ConfirmDialog(
            title = "Lista blanca vacía",
            message = "Con la lista blanca vacía ningún equipo podrá " +
                "conectarse a la Wi-Fi, incluido este teléfono. Para " +
                "recuperar el acceso haría falta conectar el módem " +
                "por USB a un ordenador o restaurarlo.",
            confirmText = "Guardar igualmente",
            confirmDanger = true,
            onConfirm = {
                showEmptyWhitelist = false
                doSave()
            },
            onDismiss = { showEmptyWhitelist = false }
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
