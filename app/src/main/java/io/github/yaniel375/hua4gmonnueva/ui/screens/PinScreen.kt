package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.yaniel375.hua4gmonnueva.data.PinOperateType
import io.github.yaniel375.hua4gmonnueva.data.PinStatus
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetMessage
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import kotlinx.coroutines.launch

/** PIN válido: 4 a 8 dígitos (documentación Huawei). */
private fun isValidPin(pin: String): Boolean =
    pin.length in 4..8 && pin.all { it.isDigit() }

/** PUK válido: 8 dígitos (estándar GSM). */
private fun isValidPuk(puk: String): Boolean =
    puk.length == 8 && puk.all { it.isDigit() }

/**
 * Una operación PIN pendiente de confirmación. Los valores viven
 * solo en memoria (nunca se guardan en preferencias ni se escriben
 * en logs) y se descartan al confirmar, al cancelar y al terminar
 * la operación.
 */
private data class PinOpRequest(
    val type: PinOperateType,
    val currentPin: String = "",
    val newPin: String = "",
    val pukCode: String = ""
)

/** Título de la operación en la hoja y en el diálogo. */
private fun PinOperateType.title(): String = when (this) {
    PinOperateType.Verify -> "Verificar el PIN"
    PinOperateType.Enable -> "Activar la verificación del PIN"
    PinOperateType.Disable -> "Desactivar la verificación del PIN"
    PinOperateType.Change -> "Cambiar el PIN"
    PinOperateType.Puk -> "Desbloquear con el PUK"
}

/** Descripción de la operación en su hoja. */
private fun PinOperateType.description(): String = when (this) {
    PinOperateType.Verify ->
        "La SIM pide el PIN para funcionar. Escríbelo para verificarlo."
    PinOperateType.Enable ->
        "Cada vez que se encienda el router, pedirá el PIN. Necesitas el PIN actual."
    PinOperateType.Disable ->
        "Cualquiera podrá usar la SIM en otro equipo sin conocer el PIN. Necesitas el PIN actual."
    PinOperateType.Change ->
        "Cambia el PIN que pide la SIM. Necesitas el PIN actual."
    PinOperateType.Puk ->
        "La SIM se bloqueó por agotar los intentos del PIN. Escribe el PUK y fija un PIN nuevo."
}

/** Mensaje de éxito tras confirmar la operación por relectura. */
private fun PinOperateType.successMessage(): String = when (this) {
    PinOperateType.Verify -> "PIN verificado: la SIM está lista."
    PinOperateType.Enable -> "Verificación del PIN activada."
    PinOperateType.Disable -> "Verificación del PIN desactivada."
    PinOperateType.Change -> "PIN cambiado."
    PinOperateType.Puk -> "SIM desbloqueada con el PUK y PIN nuevo fijado."
}

/**
 * PIN de la SIM (Fase 1 del proyecto WebUI: Settings › Dial-Up ›
 * PIN). Estado por GET `pin/status`; operaciones por POST
 * `pin/operate` (cifrado), confirmadas por relectura: si la
 * relectura no llega, NO se finge éxito («Cambio enviado, sin
 * confirmar»).
 *
 * Seguridad: cada operación pide confirmación explícita en un
 * diálogo ANTES de enviarse; un PIN fallido NUNCA se reintenta
 * (cada intento gasta un intento en la SIM: 3 el PIN, 10 el PUK);
 * el PIN y el PUK son campos de contraseña, nunca se guardan y se
 * descartan al terminar la operación. En modo DEMO el estado es
 * simulado y los cambios no tocan ningún router.
 */
@Composable
fun PinScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    var status by remember { mutableStateOf<PinStatus?>(null) }
    var savePinEnabled by remember { mutableStateOf<Boolean?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    var opSheet by remember { mutableStateOf<PinOperateType?>(null) }
    var pendingOp by remember { mutableStateOf<PinOpRequest?>(null) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Copia el estado leído a la pantalla. */
    fun applyLoaded(s: PinStatus, savePin: Boolean?) {
        status = s
        savePinEnabled = savePin
    }

    fun load() {
        loading = true
        loadError = null
        statusText = "Leyendo el estado del PIN…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val s = viewModel.pinStatus()
                val savePin = viewModel.pinSavePinEnabled()
                applyLoaded(s, savePin)
                statusText = "Estado del PIN leído del router."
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

    /** Mensaje del diálogo de confirmación de la operación. */
    fun confirmMessage(request: PinOpRequest, remain: Int?): String {
        val base = when (request.type) {
            PinOperateType.Verify -> "Vas a verificar el PIN de la SIM."
            PinOperateType.Enable ->
                "Vas a activar la verificación del PIN: cada vez que " +
                    "se encienda el router pedirá el PIN."
            PinOperateType.Disable ->
                "Vas a desactivar la verificación del PIN: cualquiera " +
                    "podrá usar la SIM en otro equipo sin conocer el PIN."
            PinOperateType.Change ->
                "Vas a cambiar el PIN de la SIM. El PIN nuevo será el " +
                    "que pida el router a partir de ahora."
            PinOperateType.Puk ->
                "Vas a desbloquear la SIM con el PUK y fijar un PIN nuevo."
        }
        val remainText = if (remain != null) {
            val what = if (request.type == PinOperateType.Puk) "del PUK" else "del PIN"
            " Si el código es incorrecto, gastarás un intento " +
                "(quedan $remain $what)."
        } else {
            ""
        }
        return base + remainText
    }

    /**
     * B-F04: el estado releído confirma la operación solo si
     * refleja lo pedido, no el estado viejo (la relectura no
     * espera: el primer GET puede traer el estado anterior).
     * Los campos tienen que venir conocidos (null = sin datos,
     * no «ya no pide nada»). «Cambiar el PIN» no tiene estado
     * observable distinto (antes y después la SIM está usable):
     * ahí la relectura solo comprueba que la SIM sigue sin
     * pedir código, no que el PIN nuevo quedó.
     */
    fun PinStatus.confirms(request: PinOpRequest): Boolean = when (request.type) {
        PinOperateType.Verify, PinOperateType.Change, PinOperateType.Puk ->
            pinState != null && pukState != null && !pinRequired && !pukRequired
        PinOperateType.Enable -> pinVerificationEnabled
        PinOperateType.Disable ->
            simLockEnable != null && !pinVerificationEnabled
    }

    fun doOperate(request: PinOpRequest) {
        if (busy) return
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val result = viewModel.pinOperate(
                    request.type,
                    request.currentPin.ifEmpty { null },
                    request.newPin.ifEmpty { null },
                    request.pukCode.ifEmpty { null }
                )
                if (result != null && result.confirms(request)) {
                    applyLoaded(result, savePinEnabled)
                    statusText = request.type.successMessage()
                    statusColor = Emerald
                    toast(request.type.successMessage())
                } else {
                    // B-F04: si la relectura llegó con el estado
                    // viejo, se aplica lo leído (la pantalla
                    // muestra el estado real) sin afirmar éxito.
                    if (result != null) applyLoaded(result, savePinEnabled)
                    statusText = "Cambio enviado, sin confirmar: el estado leído " +
                        "aún no refleja el cambio. Pulsa «Actualizar» para verlo."
                    statusColor = Amber
                    toast("Cambio enviado · pulsa Actualizar para confirmarlo")
                }
            } catch (e: Exception) {
                // Un intento fallido gasta un intento: se relee el
                // estado para mostrar cuántos quedan, sin reintentar
                // el PIN (eso gastaría otro).
                val after = runCatching { viewModel.pinStatus() }.getOrNull()
                if (after != null) applyLoaded(after, savePinEnabled)
                val remainText = after?.let {
                    " Intentos restantes: ${it.remainTimes} ${it.remainLabel}."
                } ?: ""
                statusText = "Error: ${humanizeError(e)}$remainText"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    // Las propiedades delegadas no admiten smart cast: se copian a
    // valores locales antes de compararlas.
    val loaded = status
    val loadedRemain = loaded?.remainTimes
    val pending = pendingOp

    LaunchedEffect(Unit) { load() }

    // Mientras `busy`, el atrás se consume: salir de la pantalla
    // cancelaría la operación a mitad (mismo patrón que en Wi-Fi,
    // Filtro MAC y Quick Setup).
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
                    text = "PIN de la SIM",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Verificación, cambio y desbloqueo con PUK",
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
                    text = "Leyendo el estado del PIN…",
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
            SectionHeader(text = "Estado de la SIM")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    KvRow(
                        label = "SIM",
                        value = if (loaded.simState == null) {
                            "Sin datos"
                        } else if (loaded.simPresent) {
                            "Insertada"
                        } else {
                            "Sin SIM"
                        }
                    )
                    KvRow(
                        label = "Verificación del PIN",
                        value = when {
                            loaded.simLockEnable == null -> "Sin datos"
                            loaded.pinVerificationEnabled -> "Activada"
                            else -> "Desactivada"
                        }
                    )
                    KvRow(label = "Estado", value = loaded.stateLabel)
                    KvRow(
                        label = "Intentos restantes",
                        value = loaded.remainTimes?.let {
                            "$it ${loaded.remainLabel}"
                        } ?: "—"
                    )
                    if (isDemo) {
                        Text(
                            text = "En el modo demo los cambios son simulados " +
                                "(PIN «1234», PUK «12345678»).",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Text(
                    text = "Cada intento fallido gasta un intento: 3 para el PIN " +
                        "y 10 para el PUK. Si agotas los intentos del PUK, la " +
                        "SIM se bloquea para siempre y hay que pedir una nueva. " +
                        "Ten a mano el PIN actual y el PUK antes de operar. " +
                        "La app no guarda el PIN ni el PUK.",
                    color = Amber,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            SectionHeader(text = "Operaciones")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(2)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    if (loaded.pukRequired) {
                        CrystalButton(
                            text = PinOperateType.Puk.title(),
                            onClick = { opSheet = PinOperateType.Puk },
                            style = ButtonStyle.Danger,
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (loaded.pinRequired) {
                        CrystalButton(
                            text = PinOperateType.Verify.title(),
                            onClick = { opSheet = PinOperateType.Verify },
                            style = ButtonStyle.Primary,
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (loaded.simState == null ||
                        (loaded.simPresent && (loaded.pinState == null ||
                            loaded.pukState == null || loaded.simLockEnable == null))
                    ) {
                        // Estado desconocido: sin campos no se sabe
                        // qué operación ofrecer; no se muestra «Sin
                        // SIM» ni se ofrecen botones hasta leerlo.
                        Text(
                            text = "Sin datos: no se pudo leer el estado de la SIM.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (loaded.simPresent) {
                        if (loaded.pinVerificationEnabled) {
                            CrystalButton(
                                text = PinOperateType.Disable.title(),
                                onClick = { opSheet = PinOperateType.Disable },
                                style = ButtonStyle.Danger,
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            CrystalButton(
                                text = PinOperateType.Enable.title(),
                                onClick = { opSheet = PinOperateType.Enable },
                                style = ButtonStyle.Primary,
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        CrystalButton(
                            text = PinOperateType.Change.title(),
                            onClick = { opSheet = PinOperateType.Change },
                            style = ButtonStyle.Primary,
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = "Sin SIM: inserta una SIM para operar con el PIN.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            SectionHeader(text = "Autovalidación del PIN")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    if (savePinEnabled != null) {
                        KvRow(
                            label = "Validación automática",
                            value = if (savePinEnabled == true) "Activada" else "Desactivada"
                        )
                    } else {
                        Text(
                            text = "Estado no disponible en este firmware.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "El módem introduce el PIN solo al arrancar. La app " +
                            "no puede activar ni cambiar la autovalidación: su " +
                            "escritura no tiene endpoint confirmado.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            CrystalButton(
                text = "Actualizar",
                onClick = ::load,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(4)
            )
        }
    }
    val sheetOp = opSheet
    if (sheetOp != null) {
        PinOpSheet(
            type = sheetOp,
            busy = busy,
            onDismiss = { opSheet = null },
            onContinue = { request ->
                opSheet = null
                pendingOp = request
            }
        )
    }
    if (pending != null) {
        ConfirmDialog(
            title = pending.type.title(),
            message = confirmMessage(pending, loadedRemain),
            confirmText = when (pending.type) {
                PinOperateType.Verify -> "Verificar"
                PinOperateType.Enable -> "Activar"
                PinOperateType.Disable -> "Desactivar"
                PinOperateType.Change -> "Cambiar el PIN"
                PinOperateType.Puk -> "Desbloquear"
            },
            confirmDanger = pending.type == PinOperateType.Disable ||
                pending.type == PinOperateType.Puk,
            onConfirm = {
                val request = pending
                pendingOp = null
                doOperate(request)
            },
            onDismiss = { pendingOp = null }
        )
    }
}

/**
 * Hoja de una operación PIN: campos de contraseña (ocultos),
 * validación local (4-8 dígitos el PIN, 8 el PUK) para no gastar
 * intentos con códigos mal formados, y botón «Continuar» que NO
 * envía nada: solo entrega la operación para confirmarla en el
 * diálogo. Los campos viven en esta hoja y se descartan al
 * cerrarla (nunca se guardan).
 */
@Composable
private fun PinOpSheet(
    type: PinOperateType,
    busy: Boolean,
    onDismiss: () -> Unit,
    onContinue: (PinOpRequest) -> Unit
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pukCode by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    fun validate(): String? = when (type) {
        PinOperateType.Verify, PinOperateType.Enable, PinOperateType.Disable ->
            if (!isValidPin(currentPin)) "El PIN tiene de 4 a 8 dígitos." else null
        PinOperateType.Change -> when {
            !isValidPin(currentPin) -> "El PIN actual tiene de 4 a 8 dígitos."
            !isValidPin(newPin) -> "El PIN nuevo tiene de 4 a 8 dígitos."
            newPin != confirmPin -> "El PIN nuevo no coincide con la confirmación."
            newPin == currentPin -> "El PIN nuevo es igual al actual."
            else -> null
        }
        PinOperateType.Puk -> when {
            !isValidPuk(pukCode) -> "El PUK tiene 8 dígitos."
            !isValidPin(newPin) -> "El PIN nuevo tiene de 4 a 8 dígitos."
            newPin != confirmPin -> "El PIN nuevo no coincide con la confirmación."
            else -> null
        }
    }

    fun submit() {
        val error = validate()
        if (error != null) {
            formError = error
            return
        }
        onContinue(PinOpRequest(type, currentPin, newPin, pukCode))
    }

    CrystalSheet(onDismiss = { if (!busy) onDismiss() }) {
        SheetCard {
            Column(modifier = Modifier.fillMaxHeight(0.9f).imePadding()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(SpaceXS)
                ) {
                    SheetTitle(text = type.title())
                    SheetMessage(text = type.description())
                    if (type == PinOperateType.Puk) {
                        FieldLabel(text = "PUK")
                        CrystalTextField(
                            value = pukCode,
                            onValueChange = { pukCode = it.filter(Char::isDigit).take(8) },
                            hint = "PUK de 8 dígitos",
                            password = true,
                            keyboardType = KeyboardType.NumberPassword
                        )
                    } else {
                        FieldLabel(text = "PIN actual")
                        CrystalTextField(
                            value = currentPin,
                            onValueChange = { currentPin = it.filter(Char::isDigit).take(8) },
                            hint = "PIN de 4 a 8 dígitos",
                            password = true,
                            keyboardType = KeyboardType.NumberPassword
                        )
                    }
                    if (type == PinOperateType.Change || type == PinOperateType.Puk) {
                        FieldLabel(text = "PIN nuevo")
                        CrystalTextField(
                            value = newPin,
                            onValueChange = { newPin = it.filter(Char::isDigit).take(8) },
                            hint = "PIN nuevo de 4 a 8 dígitos",
                            password = true,
                            keyboardType = KeyboardType.NumberPassword
                        )
                        FieldLabel(text = "Confirmar PIN nuevo")
                        CrystalTextField(
                            value = confirmPin,
                            onValueChange = { confirmPin = it.filter(Char::isDigit).take(8) },
                            hint = "Repite el PIN nuevo",
                            password = true,
                            keyboardType = KeyboardType.NumberPassword
                        )
                    }
                    if (formError != null) {
                        Text(
                            text = formError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(SpaceS))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpaceS)
                ) {
                    CrystalButton(
                        text = "Atrás",
                        onClick = { if (!busy) onDismiss() },
                        style = ButtonStyle.Secondary,
                        enabled = !busy,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = "Continuar",
                        onClick = ::submit,
                        style = ButtonStyle.Primary,
                        enabled = !busy,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
