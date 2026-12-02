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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.SmsMessage
import io.github.yaniel375.hua4gmonnueva.data.SmsStore
import io.github.yaniel375.hua4gmonnueva.data.StoredSms
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.utcNowString
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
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
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.DividerHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChipSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.GridLineAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.RowHighlightRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetMaxHeight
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
 * a la izquierda (recibidos) y a la derecha (enviados) — con la
 * caja de respuesta fijada abajo. Al abrir el hilo se marcan como
 * leídos todos sus mensajes sin leer.
 *
 * Historial persistente (2026-11-30): el módem SÍ entrega los
 * enviados (`sms/sms-list` con BoxType 2, buzón de enviados), así
 * que el hilo se alimenta de los dos buzones y de una copia local
 * (`sms-history.json` en el teléfono) que se sincroniza al entrar:
 * los enviados se guardan solo cuando el módem confirma el envío
 * (`send-sms` OK + `sms/send-status` sin el número en FailPhone),
 * y lo que se borra en el módem se borra del historial. En modo
 * DEMO no se sincroniza ni se envía: la bandeja vacía del simulador
 * no debe borrar el historial real.
 */
@Composable
fun SmsScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    smsStore: SmsStore,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    var messages by remember { mutableStateOf<List<SmsMessage>>(emptyList()) }
    var unread by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<ThreadItem?>(null) }
    var showDelete by remember { mutableStateOf(false) }
    // Ítem a borrar: al pulsar «Eliminar» en el detalle, el detalle
    // se cierra primero y la confirmación se abre sobre este ítem,
    // para no apilar dos velos (D-01).
    var deleteTarget by remember { mutableStateOf<ThreadItem?>(null) }
    // Modo selección (tanda 2): círculos de marca en cada fila.
    var selecting by remember { mutableStateOf(false) }
    var selectedIndexes by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var showDeleteSelected by remember { mutableStateOf(false) }
    // Borrado múltiple en curso (C-03): guarda busy — sin ella, un
    // segundo toque re-lanzaba la tanda y el atrás cancelaba el scope
    // a mitad de los POST.
    var deletingSelected by remember { mutableStateOf(false) }
    // Bandeja sin conexión (C-01): el módem no responde pero hay
    // historial guardado; la bandeja muestra entonces los recibidos
    // guardados (uno por número, el más reciente).
    var offlineHistory by remember { mutableStateOf(false) }
    // Conversación entera: número del hilo abierto (null = bandeja).
    var threadPhone by remember { mutableStateOf<String?>(null) }
    // Historial persistente (sms-history.json en el teléfono):
    // recibidos y enviados, por número y en orden. Se carga al
    // entrar (también sin conexión) y se sincroniza con los dos
    // buzones del módem.
    var storedHistory by remember { mutableStateOf<List<StoredSms>>(emptyList()) }
    // Caja de respuesta del hilo (fijada abajo con el footer).
    var replyText by remember { mutableStateOf("") }
    var replyError by remember { mutableStateOf<String?>(null) }
    var sendingReply by remember { mutableStateOf(false) }
    val replyFocus = remember { FocusRequester() }

    // Atrás del sistema dentro del hilo: vuelve a la bandeja, no
    // sale de la pantalla.
    BackHandler(enabled = threadPhone != null) { threadPhone = null }

    // Atrás en modo selección: sale del modo, no de la pantalla (C-07).
    BackHandler(enabled = selecting && !deletingSelected) {
        selecting = false
        selectedIndexes = emptySet()
    }
    // Atrás durante el borrado múltiple: no cancela la tanda (C-03).
    BackHandler(enabled = deletingSelected) {}

    // Hilo abierto: todo el historial guardado de ese número, en
    // orden (recibidos del buzón de entrada y enviados del buzón
    // de enviados del módem, más los enviados solo locales).
    val threadItems: List<ThreadItem> = run {
        val phone = threadPhone ?: return@run emptyList()
        storedHistory
            .filter { it.phone == phone }
            .map {
                ThreadItem(
                    content = it.content,
                    date = it.date,
                    outgoing = it.outgoing,
                    index = it.modemIndex
                )
            }
            .sortedBy { it.date }
    }

    // O-02 (auditoría 360°, coordinador): el hilo no bajaba al último
    // mensaje al abrirlo; el ScreenScaffold es dueño de su scrollState
    // y no lo exponía. Cada vista lleva el suyo para no heredar la
    // posición de la otra al cambiar entre bandeja e hilo.
    val inboxScrollState = rememberScrollState()
    val threadScrollState = rememberScrollState()
    val density = LocalDensity.current
    val reduced = LocalReducedMotion.current
    // C-A08 (auditoría integral): el umbral «cerca del final» era
    // 400 px fijos; a densidad ~2,6-3 del S21+ son ~133-154 dp y
    // variaba con la densidad. Ahora se mide en dp (150 dp ≈
    // 390-450 px en el S21+).
    val threadNearEndPx = with(density) { 150.dp.toPx() }

    // O-02: al abrir un hilo, bajar al último mensaje. maxValue solo
    // existe tras medir el contenido; se espera hasta 2 s a que haya
    // algo que desplazar (hilo corto: maxValue queda en 0 y no hay
    // nada que hacer).
    LaunchedEffect(threadPhone) {
        if (threadPhone == null) return@LaunchedEffect
        withTimeoutOrNull(2000) {
            snapshotFlow { threadScrollState.maxValue }.first { it > 0 }
            threadScrollState.scrollTo(threadScrollState.maxValue)
        }
    }
    // O-02: al llegar un mensaje nuevo, seguirlo solo si ya se estaba
    // al final (o cerca, 150 dp); si el usuario subió a leer mensajes
    // viejos, no se le arrastra abajo.
    LaunchedEffect(threadItems.size) {
        if (threadPhone == null) return@LaunchedEffect
        if (threadScrollState.value + threadNearEndPx >= threadScrollState.maxValue) {
            // C-A08 (auditoría integral): el auto-scroll usaba la
            // animación por defecto aunque el usuario tuviera
            // «reducir movimiento»; con el ajuste activo la bajada
            // es instantánea, como la bajada inicial al abrir el
            // hilo (`scrollTo` de arriba).
            if (reduced) {
                threadScrollState.scrollTo(threadScrollState.maxValue)
            } else {
                threadScrollState.animateScrollTo(threadScrollState.maxValue)
            }
        }
    }

    // Lee un buzón completo del módem, página a página (20 por
    // página; el total exacto es LocalMax 500).
    suspend fun loadAllBoxes(outgoing: Boolean): List<SmsMessage> {
        val all = mutableListOf<SmsMessage>()
        var page = 1
        while (page <= 25) {
            val chunk = if (outgoing) viewModel.smsListSent(page) else viewModel.smsList(page)
            all += chunk
            if (chunk.size < 20) break
            page++
        }
        return all
    }

    fun load() {
        scope.launch {
            loading = true
            error = null
            offlineHistory = false
            // 1) Historial guardado: aparece al instante, también sin
            // conexión al módem.
            storedHistory = runCatching { smsStore.load() }.getOrDefault(emptyList())
            if (isDemo) {
                // En DEMO no hay módem: no se sincroniza (sincronizar
                // con la bandeja vacía del simulador borraría el
                // historial real) ni se envía nada.
                loading = false
                return@launch
            }
            // 2) Sincronización con el módem: recibidos + enviados.
            runCatching {
                val inbox = loadAllBoxes(outgoing = false)
                val outbox = loadAllBoxes(outgoing = true)
                val counts = viewModel.smsCount()
                Triple(inbox, outbox, counts)
            }.onSuccess { (inbox, outbox, counts) ->
                storedHistory = smsStore.sync(inbox, outbox)
                messages = inbox
                unread = counts.second
                viewModel.setSmsUnread(counts.second)
                // La selección solo conserva los mensajes que siguen.
                selectedIndexes = selectedIndexes.intersect(inbox.map { it.index }.toSet())
                if (inbox.isEmpty()) selecting = false
                loading = false
            }.onFailure { e ->
                // Sin conexión: si hay historial guardado se muestra y
                // solo se avisa; si no hay nada, error como antes.
                if (storedHistory.isEmpty() && messages.isEmpty()) {
                    error = humanizeError(e)
                } else if (messages.isEmpty() && storedHistory.isNotEmpty()) {
                    // La bandeja pasa a ser el historial guardado (C-01).
                    offlineHistory = true
                    selecting = false
                    selectedIndexes = emptySet()
                    toastHost.show("Sin conexión al módem: mostrando el historial guardado")
                } else {
                    toastHost.show("Sin conexión al módem: mostrando la última bandeja cargada")
                }
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    // El borrador de respuesta es por hilo (C-05): al cambiar de hilo
    // (o volver a la bandeja) se limpia, para no enviar a otro número
    // el texto escrito para el anterior.
    LaunchedEffect(threadPhone) {
        replyText = ""
        replyError = null
    }

    // Bandeja que se muestra (C-01): la del módem, y sin conexión los
    // recibidos guardados (uno por número, el más reciente) para que
    // el hilo siga siendo accesible. La selección múltiple sigue
    // siendo solo del módem (`messages`).
    val inboxRows: List<SmsMessage> = when {
        messages.isNotEmpty() -> messages
        offlineHistory -> storedHistory
            .filter { !it.outgoing }
            .groupBy { it.phone }
            .mapNotNull { (_, items) -> items.maxByOrNull { it.date } }
            .map {
                SmsMessage(
                    index = it.modemIndex ?: -1,
                    phone = it.phone,
                    content = it.content,
                    date = it.date,
                    isRead = it.isRead
                )
            }
            .sortedByDescending { it.date }
        else -> emptyList()
    }

    // Al abrir el hilo se marcan como leídos todos sus mensajes
    // sin leer (un `sms/set-read` por índice). Sin conexión, la
    // bandeja del módem está vacía y el hilo se alimenta del
    // historial guardado: se marca en local para que el punto
    // verde y la pastilla se actualicen ya; el `set-read` al
    // módem queda pendiente hasta reconectar.
    fun markThreadRead(phone: String) {
        val targets = messages.filter { it.phone == phone && !it.isRead }
        if (targets.isNotEmpty()) {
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
                    // El historial guardado también se marca, para
                    // no volver a descontarlo si el hilo se abre
                    // sin conexión.
                    runCatching { smsStore.markReadByIndexes(readIndexes) }
                    storedHistory = storedHistory.map {
                        if (!it.outgoing && it.modemIndex in readIndexes) {
                            it.copy(isRead = true)
                        } else it
                    }
                    val newUnread = (unread - readIndexes.size).coerceAtLeast(0)
                    unread = newUnread
                    viewModel.setSmsUnread(newUnread)
                }
            }
            return
        }
        if (!offlineHistory) return
        scope.launch {
            val marked = runCatching { smsStore.markThreadRead(phone) }.getOrDefault(0)
            if (marked > 0) {
                storedHistory = storedHistory.map {
                    if (!it.outgoing && it.phone == phone && !it.isRead) {
                        it.copy(isRead = true)
                    } else it
                }
                val newUnread = (unread - marked).coerceAtLeast(0)
                unread = newUnread
                viewModel.setSmsUnread(newUnread)
            }
        }
    }

    fun deleteSelected() {
        val targets = messages.filter { it.index in selectedIndexes }
        if (targets.isEmpty()) return
        deletingSelected = true
        scope.launch {
            try {
                var deleted = 0
                var lastError: Throwable? = null
                val deletedIndexes = mutableSetOf<Int>()
                for (target in targets) {
                    runCatching { viewModel.deleteSms(target.index) }
                        .onSuccess { deleted++; deletedIndexes += target.index }
                        .onFailure { lastError = it }
                }
                for (index in deletedIndexes) {
                    runCatching { smsStore.removeByModemIndex(index, outgoing = false) }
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
            } finally {
                deletingSelected = false
            }
        }
    }

    // Respuesta desde el hilo: envía al número del hilo abierto y
    // la guarda en el historial solo cuando el módem confirma el
    // envío (send-sms OK + send-status sin el número en FailPhone).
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
        if (isDemo) {
            replyError = "En el modo demo no se envían SMS."
            return
        }
        replyError = null
        sendingReply = true
        scope.launch {
            runCatching { viewModel.sendSms(phone, text) }
                .onSuccess {
                    sendingReply = false
                    replyText = ""
                    val date = utcNowString()
                    // Guardar el enviado es best-effort (C-02): si el
                    // disco falla, la respuesta ya se envió y el aviso
                    // debe salir igual; el próximo sync lo recupera
                    // del buzón de enviados del módem.
                    runCatching { smsStore.saveSent(phone, text, date) }
                    storedHistory = (storedHistory + StoredSms(
                        phone = phone,
                        content = text,
                        date = date,
                        outgoing = true,
                        modemIndex = null,
                        isRead = true
                    )).sortedBy { it.date }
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
        scrollState = if (threadPhone != null) threadScrollState else inboxScrollState,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = {
                    if (threadPhone != null) {
                        threadPhone = null
                    } else if (!deletingSelected) {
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
                            toastHost.show("Actualizando bandeja…")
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
                onBubbleClick = { item -> selected = item }
            )
        } else {
        if (selecting) {
            CrystalCard(
                modifier = Modifier.fillMaxWidth().staggeredEnter(0),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = if (deletingSelected) {
                            "Eliminando…"
                        } else {
                            when (selectedIndexes.size) {
                                0 -> "Ningún mensaje seleccionado"
                                1 -> "1 mensaje seleccionado"
                                else -> "${selectedIndexes.size} mensajes seleccionados"
                            }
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
                            enabled = !deletingSelected,
                            modifier = Modifier.weight(1f)
                        )
                        CrystalButton(
                            text = "Cancelar",
                            onClick = {
                                selecting = false
                                selectedIndexes = emptySet()
                            },
                            enabled = !deletingSelected,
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
                            enabled = selectedIndexes.isNotEmpty() && !deletingSelected,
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
                    inboxRows.isEmpty() -> Text(
                        text = "Bandeja vacía",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    else -> {
                        Column {
                            inboxRows.forEachIndexed { index, message ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        color = White.copy(alpha = GridLineAlpha),
                                        thickness = DividerHeight
                                    )
                                }
                                SmsRow(
                                    message = message,
                                    selecting = selecting,
                                    selected = message.index in selectedIndexes,
                                    onClick = {
                                        if (!deletingSelected) {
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
                SheetTitle((threadPhone ?: "").ifEmpty { "Sin remitente" })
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
                        .heightIn(max = SheetMaxHeight)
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
                        onClick = {
                            deleteTarget = current
                            selected = null
                            showDelete = true
                        },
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


    val deleteItem = deleteTarget
    if (showDelete && deleteItem != null) {
        ConfirmDialog(
            title = "Eliminar mensaje",
            message = "Se eliminará el mensaje de ${(threadPhone ?: "").ifEmpty { "Sin remitente" }}.",
            confirmText = "Eliminar",
            confirmDanger = true,
            onConfirm = {
                showDelete = false
                deleteTarget = null
                selected = null
                scope.launch {
                    val phone = threadPhone
                    val idx = deleteItem.index
                    runCatching {
                        if (idx != null) {
                            viewModel.deleteSms(idx)
                            smsStore.removeByModemIndex(idx, deleteItem.outgoing)
                        } else if (phone != null) {
                            smsStore.removeLocalSent(phone, deleteItem.date, deleteItem.content)
                        }
                    }.onSuccess {
                        storedHistory = storedHistory.filterNot {
                            it.phone == phone && it.date == deleteItem.date &&
                                it.content == deleteItem.content &&
                                it.outgoing == deleteItem.outgoing
                        }
                        toastHost.show("Mensaje eliminado")
                        load()
                    }.onFailure { e -> toastHost.show(humanizeError(e)) }
                }
            },
            onDismiss = { showDelete = false; deleteTarget = null }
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
            .size(ButtonHeight)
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
            .clip(RoundedCornerShape(RowHighlightRadius))
            .background(
                if (selected) Emerald.copy(alpha = 0.08f) else Color.Transparent,
                RoundedCornerShape(RowHighlightRadius)
            )
            .pressEffect(shape = RoundedCornerShape(RowHighlightRadius), onClick = onClick)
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
                    fontSize = FontLabel,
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
    /** Índice en el buzón del módem (null en los enviados aún no sincronizados). */
    val index: Int?
)

/**
 * El hilo entero con un número: burbujas en orden, recibidas a la
 * izquierda con cristal y enviadas a la derecha con tinte
 * esmeralda. Tocar una burbuja abre su hoja (Eliminar).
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
                            .clip(FieldShape)
                            .then(
                                if (item.outgoing) {
                                    Modifier.background(
                                        Emerald.copy(alpha = 0.18f),
                                        FieldShape
                                    )
                                } else {
                                    Modifier.glassSurface(FieldShape)
                                }
                            )
                            .border(BorderWidth, GlassBorder, FieldShape)
                            // 2026-12-01 (M-ANIM-03): la forma real de la
                            // burbuja. Sin `shape`, pressEffect recortaba
                            // con su estadio por defecto y mordía ~5 dp en
                            // burbujas de 3 líneas y ~18 dp en las de 5.
                            .pressEffect(
                                shape = FieldShape,
                                onClick = { onBubbleClick(item) }
                            )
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
                            fontSize = FontChipSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
