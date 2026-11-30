package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.SmsMessage
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.utcNowString
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.fmtSmsDate
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Bandeja de entrada SMS del módem (como la sección de mensajes de
 * la app oficial Huawei HiLink): remitente, contenido, fecha y
 * hora, leídos y no leídos, actualizar, abrir para leer completo
 * y eliminar.
 *
 * Todo viene de `sms/sms-list` y `sms/sms-count` del E8372h-153;
 * abrir un mensaje lo marca como leído (`sms/set-read`) y
 * «Eliminar» lo borra del módem (`sms/delete-sms`). En modo DEMO
 * la bandeja está vacía: el simulador no tiene SIM con mensajes
 * y no se inventa ninguno.
 *
 * Tanda 2 (vista §16): modo selección para eliminar varios a la
 * vez (un `sms/delete-sms` por índice; el API no tiene borrado en
 * lote) y «Responder» en la hoja del mensaje, que envía con
 * `sms/send-sms` (7 bits si el texto cabe en GSM, UCS2 si lleva
 * acentos o emoji). Leer o eliminar mensajes actualiza la pastilla
 * del icono de mensaje de la cabecera de Inicio.
 *
 * Conversación entera (2026-11-30): tocar un mensaje abre el hilo
 * completo con ese número — todos sus mensajes en orden, burbujas
 * a la izquierda (recibidos) y a la derecha (enviados desde aquí)
 * — con la caja de respuesta fijada abajo. Al abrir el hilo se
 * marcan como leídos todos sus mensajes sin leer. Las respuestas
 * enviadas desde el hilo se muestran como burbujas propias: son
 * mensajes reales que el router aceptó, solo que el módem no
 * entrega la bandeja de enviados en `sms/sms-list`, así que viven
 * en memoria durante la sesión.
 */
@Composable
fun SmsScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    var messages by remember { mutableStateOf<List<SmsMessage>>(emptyList()) }
    var unread by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<SmsMessage?>(null) }
    var showDelete by remember { mutableStateOf(false) }
    // Modo selección (tanda 2): círculos de marca en cada fila.
    var selecting by remember { mutableStateOf(false) }
    var selectedIndexes by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var showDeleteSelected by remember { mutableStateOf(false) }
    // Conversación entera: número del hilo abierto (null = bandeja).
    var threadPhone by remember { mutableStateOf<String?>(null) }
    // Respuestas enviadas desde el hilo (solo en memoria: el módem
    // no entrega la bandeja de enviados).
    var sentMessages by remember { mutableStateOf<List<SentSms>>(emptyList()) }
    // Caja de respuesta del hilo (fijada abajo con el footer).
    var replyText by remember { mutableStateOf("") }
    var replyError by remember { mutableStateOf<String?>(null) }
    var sendingReply by remember { mutableStateOf(false) }
    val replyFocus = remember { FocusRequester() }

    // Atrás del sistema dentro del hilo: vuelve a la bandeja, no
    // sale de la pantalla.
    BackHandler(enabled = threadPhone != null) { threadPhone = null }

    // Hilo abierto: mensajes recibidos de ese número (los más
    // recientes primero en la bandeja, aquí en orden) + respuestas
    // enviadas desde aquí.
    val threadItems: List<ThreadItem> = run {
        val phone = threadPhone ?: return@run emptyList()
        val incoming = messages
            .filter { it.phone == phone }
            .map {
                ThreadItem(
                    content = it.content,
                    date = it.date,
                    outgoing = false,
                    index = it.index
                )
            }
        val outgoing = sentMessages
            .filter { it.phone == phone }
            .map {
                ThreadItem(
                    content = it.content,
                    date = it.date,
                    outgoing = true,
                    index = null
                )
            }
        (incoming + outgoing).sortedBy { it.date }
    }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching {
                val list = viewModel.smsList()
                val counts = viewModel.smsCount()
                list to counts
            }.onSuccess { (list, counts) ->
                messages = list
                unread = counts.second
                viewModel.setSmsUnread(counts.second)
                // La selección solo conserva los mensajes que siguen.
                selectedIndexes = selectedIndexes.intersect(list.map { it.index }.toSet())
                loading = false
            }.onFailure { e ->
                error = humanizeError(e)
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    // Al abrir el hilo se marcan como leídos todos sus mensajes
    // sin leer (un `sms/set-read` por índice).
    fun markThreadRead(phone: String) {
        val targets = messages.filter { it.phone == phone && !it.isRead }
        if (targets.isEmpty()) return
        scope.launch {
            val readIndexes = mutableSetOf<Int>()
            for (target in targets) {
                runCatching { viewModel.setSmsRead(target.index) }
                    .onSuccess { readIndexes += target.index }
            }
            if (readIndexes.isNotEmpty()) {
                messages = messages.map {
                    if (it.index in readIndexes) it.copy(isRead = true) else it
                }
                val newUnread = (unread - readIndexes.size).coerceAtLeast(0)
                unread = newUnread
                viewModel.setSmsUnread(newUnread)
            }
        }
    }

    fun deleteSelected() {
        val targets = messages.filter { it.index in selectedIndexes }
        if (targets.isEmpty()) return
        scope.launch {
            var deleted = 0
            var lastError: Throwable? = null
            for (target in targets) {
                runCatching { viewModel.deleteSms(target.index) }
                    .onSuccess { deleted++ }
                    .onFailure { lastError = it }
            }
            selecting = false
            selectedIndexes = emptySet()
            if (deleted > 0) {
                toastHost.show(
                    if (deleted == 1) "Mensaje eliminado"
                    else "$deleted mensajes eliminados"
                )
            }
            lastError?.let { toastHost.show(humanizeError(it)) }
            load()
        }
    }

    // Respuesta desde el hilo: envía al número del hilo abierto y
    // la muestra como burbuja propia.
    fun sendReply() {
        val phone = threadPhone ?: return
        if (phone.isBlank()) {
            replyError = "Sin remitente: no se puede responder."
            return
        }
        val text = replyText.trim()
        if (text.isEmpty()) {
            replyError = "Escribe tu respuesta antes de enviarla."
            replyFocus.requestFocus()
            return
        }
        replyError = null
        sendingReply = true
        scope.launch {
            runCatching { viewModel.sendSms(phone, text) }
                .onSuccess {
                    sendingReply = false
                    replyText = ""
                    sentMessages = sentMessages + SentSms(
                        phone = phone,
                        content = text,
                        date = utcNowString()
                    )
                    toastHost.show("Respuesta enviada a $phone")
                }
                .onFailure { e ->
                    sendingReply = false
                    replyError = humanizeError(e)
                }
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = {
                    if (threadPhone != null) {
                        threadPhone = null
                    } else {
                        onBack()
                    }
                })
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = SpaceXS)
                ) {
                    Text(
                        text = threadPhone ?: "Mensajes SMS",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = FontTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (threadPhone != null) {
                            "Conversación · ${threadItems.size} ${if (threadItems.size == 1) "mensaje" else "mensajes"}"
                        } else {
                            "Bandeja de entrada de la SIM"
                        },
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontHeaderSubtitle
                    )
                }
                if (threadPhone == null) {
                    HeaderCircleButton(
                        icon = ViewIcons.Checklist,
                        description = "Seleccionar mensajes",
                        enabled = messages.isNotEmpty() && !loading,
                        onClick = {
                            if (selecting) {
                                selecting = false
                                selectedIndexes = emptySet()
                            } else {
                                selecting = true
                                selectedIndexes = emptySet()
                            }
                        }
                    )
                    Spacer(Modifier.size(SpaceXS))
                    HeaderCircleButton(
                        icon = AppIcons.Refresh,
                        description = "Actualizar bandeja",
                        enabled = true,
                        onClick = {
                            load()
                            toastHost.show("Bandeja actualizada")
                        }
                    )
                }
            }
        },
        footer = {
            if (threadPhone != null) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    CrystalTextField(
                        value = replyText,
                        onValueChange = {
                            replyText = it
                            replyError = null
                        },
                        hint = "Escribe tu mensaje…",
                        focusRequester = replyFocus,
                        height = 84.dp,
                        multiLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (replyError != null) {
                        Text(
                            text = replyError!!,
                            color = DangerText,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody
                        )
                    }
                    CrystalButton(
                        text = if (sendingReply) "Enviando…" else "Enviar",
                        onClick = { sendReply() },
                        style = ButtonStyle.Primary,
                        enabled = !sendingReply,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) {
        if (threadPhone != null) {
            ThreadView(
                items = threadItems,
                onBubbleClick = { item ->
                    if (item.index != null) {
                        selected = messages.firstOrNull { it.index == item.index }
                    }
                }
            )
        } else {
        if (selecting) {
            CrystalCard(
                modifier = Modifier.fillMaxWidth().staggeredEnter(0),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = when (selectedIndexes.size) {
                            0 -> "Ningún mensaje seleccionado"
                            1 -> "1 mensaje seleccionado"
                            else -> "${selectedIndexes.size} mensajes seleccionados"
                        },
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(SpaceXS)) {
                        CrystalButton(
                            text = if (selectedIndexes.size == messages.size) "Ninguno" else "Todos",
                            onClick = {
                                selectedIndexes = if (selectedIndexes.size == messages.size) {
                                    emptySet()
                                } else {
                                    messages.map { it.index }.toSet()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CrystalButton(
                            text = "Cancelar",
                            onClick = {
                                selecting = false
                                selectedIndexes = emptySet()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CrystalButton(
                            text = if (selectedIndexes.isNotEmpty()) {
                                "Eliminar (${selectedIndexes.size})"
                            } else {
                                "Eliminar"
                            },
                            onClick = { showDeleteSelected = true },
                            style = ButtonStyle.Danger,
                            enabled = selectedIndexes.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        CrystalCard(
            modifier = Modifier.fillMaxWidth().staggeredEnter(0),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
                when {
                    loading -> Text(
                        text = "Cargando bandeja…",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    error != null -> Text(
                        text = error!!,
                        color = DangerText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    messages.isEmpty() -> Text(
                        text = "Bandeja vacía",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    else -> {
                        Column {
                            messages.forEachIndexed { index, message ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        color = White.copy(alpha = 0.06f),
                                        thickness = 1.dp
                                    )
                                }
                                SmsRow(
                                    message = message,
                                    selecting = selecting,
                                    selected = message.index in selectedIndexes,
                                    onClick = {
                                        if (selecting) {
                                            selectedIndexes = if (message.index in selectedIndexes) {
                                                selectedIndexes - message.index
                                            } else {
                                                selectedIndexes + message.index
                                            }
                                        } else {
                                            threadPhone = message.phone
                                            markThreadRead(message.phone)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }

    val current = selected
    if (current != null) {
        CrystalSheet(onDismiss = { selected = null }) {
            SheetCard {
                SheetTitle(current.phone.ifEmpty { "Sin remitente" })
                Spacer(Modifier.height(SpaceXXS))
                Text(
                    text = fmtSmsDate(current.date),
                    color = SecondaryText,
                    fontFamily = JetBrainsMono,
                    fontSize = FontLabel,
                    letterSpacing = LabelTracking
                )
                Spacer(Modifier.height(SpaceXS))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = current.content.ifEmpty { "(mensaje vacío)" },
                        color = White,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
                Spacer(Modifier.height(SpaceS))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpaceXS)
                ) {
                    CrystalButton(
                        text = "Eliminar",
                        onClick = { showDelete = true },
                        style = ButtonStyle.Danger,
                        icon = AppIcons.Delete,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(SpaceXS))
                CrystalButton(
                    text = "Cerrar",
                    onClick = { selected = null },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }


    if (showDelete && current != null) {
        ConfirmDialog(
            title = "Eliminar mensaje",
            message = "Se eliminará el mensaje de ${current.phone.ifEmpty { "Sin remitente" }}.",
            confirmText = "Eliminar",
            confirmDanger = true,
            onConfirm = {
                showDelete = false
                val target = current
                selected = null
                scope.launch {
                    runCatching { viewModel.deleteSms(target.index) }
                        .onSuccess {
                            toastHost.show("Mensaje eliminado")
                            load()
                        }
                        .onFailure { e -> toastHost.show(humanizeError(e)) }
                }
            },
            onDismiss = { showDelete = false }
        )
    }

    if (showDeleteSelected) {
        val count = selectedIndexes.size
        ConfirmDialog(
            title = "Eliminar mensajes",
            message = "Se eliminarán $count ${if (count == 1) "mensaje seleccionado." else "mensajes seleccionados."}",
            confirmText = "Eliminar",
            confirmDanger = true,
            onConfirm = {
                showDeleteSelected = false
                deleteSelected()
            },
            onDismiss = { showDeleteSelected = false }
        )
    }
}

/** Botón circular de la cabecera (seleccionar y actualizar): 48 dp, cristal. */
@Composable
private fun HeaderCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .glassSurface(CircleShape)
            .border(BorderWidth, GlassBorder, CircleShape)
            .pressEffect(
                scale = 0.97f,
                brighten = 0.12f,
                shape = CircleShape,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(20.dp),
            tint = if (enabled) White else SecondaryText
        )
    }
}

/** Una fila de la bandeja: remitente, fecha, avance del texto y punto de no leído. */
@Composable
private fun SmsRow(
    message: SmsMessage,
    onClick: () -> Unit,
    selecting: Boolean = false,
    selected: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) Emerald.copy(alpha = 0.08f) else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .pressEffect(onClick = onClick)
            .padding(SpaceXS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selecting) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .then(
                        if (selected) {
                            Modifier.background(Emerald, CircleShape)
                        } else {
                            Modifier.border(BorderWidth, GlassBorder, CircleShape)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = White
                    )
                }
            }
            Spacer(Modifier.size(SpaceXS))
        }
        // Punto siempre presente: en leídos es transparente para
        // conservar la alineación (vista .sms-dot.read); en modo
        // selección se oculta y manda el círculo de marca.
        if (!selecting) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (message.isRead) Color.Transparent else Emerald)
            )
            Spacer(Modifier.size(SpaceXS))
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = message.phone.ifEmpty { "Sin remitente" },
                    color = White,
                    fontFamily = Inter,
                    fontWeight = if (message.isRead) FontWeight.SemiBold else FontWeight.Bold,
                    fontSize = FontBody,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fmtSmsDate(message.date),
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            Text(
                text = message.content.ifEmpty { "(mensaje vacío)" },
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontSubtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Un mensaje del hilo: recibido (izquierda) o enviado desde aquí (derecha). */
private data class ThreadItem(
    val content: String,
    val date: String,
    val outgoing: Boolean,
    /** Índice en el módem (null en las respuestas enviadas desde aquí). */
    val index: Int?
)

/** Respuesta enviada desde el hilo (solo en memoria). */
private data class SentSms(
    val phone: String,
    val content: String,
    val date: String
)

/**
 * El hilo entero con un número: burbujas en orden, recibidas a la
 * izquierda con cristal y enviadas a la derecha con tinte
 * esmeralda. Tocar una burbuja recibida abre su hoja (Eliminar).
 */
@Composable
private fun ThreadView(
    items: List<ThreadItem>,
    onBubbleClick: (ThreadItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
        if (items.isEmpty()) {
            Text(
                text = "Sin mensajes en esta conversación",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontBody,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        } else {
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (item.outgoing) {
                        Arrangement.End
                    } else {
                        Arrangement.Start
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                if (item.outgoing) {
                                    Modifier.background(
                                        Emerald.copy(alpha = 0.18f),
                                        RoundedCornerShape(16.dp)
                                    )
                                } else {
                                    Modifier.glassSurface(RoundedCornerShape(16.dp))
                                }
                            )
                            .border(BorderWidth, GlassBorder, RoundedCornerShape(16.dp))
                            .pressEffect(onClick = { onBubbleClick(item) })
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = item.content.ifEmpty { "(mensaje vacío)" },
                            color = White,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                        Text(
                            text = fmtSmsDate(item.date),
                            color = SecondaryText,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
