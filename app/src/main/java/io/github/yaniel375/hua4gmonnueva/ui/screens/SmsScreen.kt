package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.SmsMessage
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.fmtSmsDate
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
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
                loading = false
            }.onFailure { e ->
                error = humanizeError(e)
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    fun markRead(message: SmsMessage) {
        if (message.isRead) return
        scope.launch {
            runCatching { viewModel.setSmsRead(message.index) }
                .onSuccess {
                    messages = messages.map {
                        if (it.index == message.index) it.copy(isRead = true) else it
                    }
                    unread = (unread - 1).coerceAtLeast(0)
                }
        }
    }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Emerald,
        glowAlpha = GlowAlpha,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = onBack)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = SpaceXS)
                ) {
                    Text(
                        text = "Mensajes SMS",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = FontTitle
                    )
                    Text(
                        text = "Bandeja de entrada de la SIM",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontHeaderSubtitle
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .glassSurface(CircleShape)
                        .border(BorderWidth, GlassBorder, CircleShape)
                        .pressEffect(
                            scale = 0.97f,
                            brighten = 0.12f,
                            shape = CircleShape,
                            onClick = { load() }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Refresh,
                        contentDescription = "Actualizar bandeja",
                        modifier = Modifier.size(20.dp),
                        tint = White
                    )
                }
            }
        }
    ) {
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(0)) {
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
                        text = "Sin mensajes en la bandeja.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    else -> {
                        Text(
                            text = if (unread > 0) {
                                "${messages.size} mensajes · $unread sin leer"
                            } else {
                                "${messages.size} mensajes"
                            },
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontSubtitle
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(SpaceXXS)) {
                            messages.forEach { message ->
                                SmsRow(
                                    message = message,
                                    onClick = {
                                        selected = message
                                        markRead(message)
                                    }
                                )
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
                    CrystalButton(
                        text = "Cerrar",
                        onClick = { selected = null },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDelete && current != null) {
        ConfirmDialog(
            title = "Eliminar mensaje",
            message = "Se borra del módem y no se puede recuperar.",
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
}

/** Una fila de la bandeja: remitente, fecha, avance del texto y punto de no leído. */
@Composable
private fun SmsRow(message: SmsMessage, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .pressEffect(onClick = onClick)
            .padding(SpaceXS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!message.isRead) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Emerald)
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
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
            Text(
                text = message.content.ifEmpty { "(mensaje vacío)" },
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontSubtitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
