package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import io.github.yaniel375.hua4gmonnueva.data.BackupDownloadException
import io.github.yaniel375.hua4gmonnueva.data.DiagnosisKind
import io.github.yaniel375.hua4gmonnueva.data.DiagnosisReadOnly
import io.github.yaniel375.hua4gmonnueva.data.DiagnosisRunState
import io.github.yaniel375.hua4gmonnueva.data.ErrorKind
import io.github.yaniel375.hua4gmonnueva.data.OneKeyDiagResult
import io.github.yaniel375.hua4gmonnueva.data.PingResult
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.TimeRebootSettings
import io.github.yaniel375.hua4gmonnueva.data.TraceHop
import io.github.yaniel375.hua4gmonnueva.data.WanServiceName
import io.github.yaniel375.hua4gmonnueva.data.classifyError
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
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
import io.github.yaniel375.hua4gmonnueva.ui.theme.TertiaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Validación local del host (IP o dominio), sin validación estricta de formato. */
private fun validateHost(value: String): String? {
    val host = value.trim()
    return when {
        host.isEmpty() -> "Escribe un host: una IP o un dominio."
        host.any { it.isWhitespace() } -> "El host no puede tener espacios."
        host.length > 253 -> "El host es demasiado largo."
        else -> null
    }
}

/** Milisegundos con formato («24 ms», «24.5 ms»); null = «—». */
private fun fmtMs(value: Double?): String {
    if (value == null) return "—"
    return if (value == kotlin.math.floor(value)) "${value.toInt()} ms" else "$value ms"
}

/** Porcentaje con formato («0 %»); null = «—». */
private fun fmtLoss(value: Double?): String {
    if (value == null) return "—"
    return if (value == kotlin.math.floor(value)) "${value.toInt()} %" else "$value %"
}

/** ¿Estado positivo del chequeo de un toque? (va en esmeralda; si no, en secundario). */
private fun isPositiveStatus(status: String?): Boolean {
    if (status == null) return false
    val lower = status.lowercase()
    return listOf(
        "correct", "conect", "activ", "ok", "bien",
        "disponible", "en línea", "en linea", "exitos"
    ).any { it in lower }
}

/** Mapa crudo como filas clave:valor en mono (estructura no reconocida: nunca se inventa). */
private fun rawEntriesText(raw: Map<String, Any?>): String {
    if (raw.isEmpty()) return "Sin datos"
    return raw.entries.joinToString(", ") { (key, value) -> "$key: ${value ?: "—"}" }
}

/** Fila «Servicio WAN» (valor crudo o «Sin datos»). */
private fun wanServiceText(wan: WanServiceName?): String {
    if (wan == null) return "Sin datos"
    return wan.name ?: rawEntriesText(wan.raw)
}

/** Fila «Reinicio programado» («Activado · 03:00», «Desactivado» o valor crudo). */
private fun timeRebootText(settings: TimeRebootSettings?): String {
    if (settings == null) return "Sin datos"
    return when (settings.enabled) {
        true -> "Activado" + (settings.time?.let { " · $it" } ?: "")
        false -> "Desactivado"
        null -> rawEntriesText(settings.raw)
    }
}

/** Toast al terminar un ping, con los valores reales del resultado. */
private fun pingDoneToast(result: PingResult): String {
    val host = result.host ?: "el host"
    val sent = result.packetsSent
    val received = result.packetsReceived
    val counts = if (sent != null && received != null) {
        "$received/$sent paquetes"
    } else {
        "ping completado"
    }
    val loss = result.lossPercent?.let { " · pérdida ${fmtLoss(it)}" } ?: ""
    val avg = result.avgMs?.let { " · media ${fmtMs(it)}" } ?: ""
    return "Ping a $host: $counts$loss$avg."
}

/** Mapa crudo como filas clave:valor en mono. */
@Composable
private fun RawMapRows(raw: Map<String, Any?>) {
    Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
        for ((key, value) in raw) {
            Text(
                text = "$key: ${value ?: "—"}",
                color = SecondaryText,
                fontFamily = JetBrainsMono,
                fontSize = FontBody,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Fila de un salto («1 · 192.168.8.1 · 1 ms», sin respuesta «2 · * · sin respuesta»). */
@Composable
private fun TraceHopRow(hop: TraceHop) {
    val target = hop.ip ?: hop.host ?: "*"
    val times = if (hop.timesMs.isEmpty()) {
        "sin respuesta"
    } else {
        hop.timesMs.joinToString(" · ") { fmtMs(it) }
    }
    Text(
        text = "${hop.index} · $target · $times",
        color = White,
        fontFamily = JetBrainsMono,
        fontSize = FontBody,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Diagnóstico (Fase 1 del proyecto WebUI: Diagnosis): ping,
 * traceroute, diagnóstico de un toque (lectura), sistema (solo
 * lectura: servicio WAN y reinicio programado) y copia de
 * configuración (descarga nvram.bak).
 *
 * El ping y el traceroute se ejecutan EN EL ROUTER, no en el
 * teléfono: miden desde el módem hacia internet. El POST solo
 * dice «aceptado»; el resultado se sondea con el GET cada 2 s
 * en el ViewModel (ping 30 s, traceroute 180 s) y el sondeo
 * sobrevive a salir de la pantalla y volver. NO EXISTE
 * cancelación en el router (H-DG-13): cancelar solo detiene el
 * sondeo local. Al salir con un resultado visible, el estado
 * vuelve a Idle (el resultado no se guarda).
 *
 * Los campos de resultado son HIPÓTESIS sin verificar hasta la
 * sonda en vivo (H-DG-3/H-DG-4): si el GET no trae una
 * estructura reconocible, la pantalla muestra el mapa crudo
 * como filas clave:valor en mono, nunca inventa un valor. El
 * reinicio programado NO se puede programar en v1 (sin UI: el
 * router no expone cómo programarlo) y la restauración desde
 * archivo NO está disponible (sin endpoint confirmado).
 *
 * En DEMO los valores son del simulador (ping a 8.8.8.8: 4
 * paquetes, tiempos 24/26/23/25 ms, pérdida 0 %; traceroute de
 * 3 saltos fijos; un toque con 3 entradas; reinicio desactivado;
 * servicio WAN «Internet»): no son del módem real. La copia de
 * seguridad no existe en DEMO (el botón va deshabilitado).
 */
@Composable
fun DiagnosisScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit,
    onSaveBackup: (fileName: String, bytes: ByteArray, onResult: (Boolean) -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    val runState by viewModel.diagnosisRun.collectAsState()
    val running = runState as? DiagnosisRunState.Running
    val isRunning = running != null

    var readOnly by remember { mutableStateOf<DiagnosisReadOnly?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var systemBusy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    var pingHostText by remember { mutableStateOf("8.8.8.8") }
    var pingHostError by remember { mutableStateOf<String?>(null) }
    var traceHostText by remember { mutableStateOf("8.8.8.8") }
    var traceHostError by remember { mutableStateOf<String?>(null) }
    var traceHopsText by remember { mutableStateOf("30") }
    var traceHopsError by remember { mutableStateOf<String?>(null) }
    var lastRunKind by remember { mutableStateOf<DiagnosisKind?>(null) }

    var onekeyResult by remember { mutableStateOf<OneKeyDiagResult?>(null) }
    var onekeyLoading by remember { mutableStateOf(false) }
    var onekeyError by remember { mutableStateOf<String?>(null) }

    var confirmBackup by remember { mutableStateOf(false) }
    var nowMs by remember { mutableStateOf(0L) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Lee los 3 GET de solo lectura (tiempo de reinicio, servicio WAN, un toque). */
    fun load() {
        loading = true
        loadError = null
        statusText = "Leyendo el diagnóstico…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val read = viewModel.diagnosisReadOnly()
                readOnly = read
                onekeyResult = read.onekeyDiag
                statusText = "Diagnóstico leído del router."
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

    /** Relee solo la sección Sistema (sin la tarjeta de carga de toda la pantalla). */
    fun loadSystem() {
        if (systemBusy) return
        systemBusy = true
        scope.launch {
            try {
                val read = viewModel.diagnosisReadOnly()
                readOnly = read
                statusText = "Sistema leído del router."
                statusColor = SecondaryText
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                systemBusy = false
            }
        }
    }

    /** Lee el diagnóstico de un toque (botón «Comprobar ahora»). */
    fun checkOneKey() {
        if (onekeyLoading) return
        onekeyLoading = true
        onekeyError = null
        scope.launch {
            try {
                val result = viewModel.onekeyDiag()
                onekeyResult = result
                statusText = "Comprobación terminada."
                statusColor = SecondaryText
            } catch (e: Exception) {
                if (classifyError(e) == ErrorKind.NOT_SUPPORTED) {
                    // 100002: el modelo/firmware no trae el
                    // chequeo; queda en reposo, sin error rojo.
                    statusText = humanizeError(e)
                    statusColor = SecondaryText
                } else {
                    onekeyError = humanizeError(e)
                    statusText = "Error: ${humanizeError(e)}"
                    statusColor = Red
                }
            } finally {
                onekeyLoading = false
            }
        }
    }

    /** Valida el host y lanza el ping (timeout fijo 4000 ms, no editable). */
    fun doStartPing() {
        if (isRunning) return
        val host = pingHostText.trim()
        val error = validateHost(pingHostText)
        pingHostError = error
        if (error != null) {
            statusText = error
            statusColor = Red
            return
        }
        lastRunKind = DiagnosisKind.Ping
        viewModel.startPing(host)
    }

    /** Valida el host y los saltos máximos y lanza el traceroute. */
    fun doStartTraceroute() {
        if (isRunning) return
        val host = traceHostText.trim()
        val maxHops = traceHopsText.trim().toIntOrNull()
        val hostError = validateHost(traceHostText)
        val hopsError = if (maxHops == null || maxHops !in 1..255) {
            "Los saltos máximos deben ser un número entre 1 y 255."
        } else {
            null
        }
        traceHostError = hostError
        traceHopsError = hopsError
        val error = hostError ?: hopsError
        if (error != null) {
            statusText = error
            statusColor = Red
            return
        }
        lastRunKind = DiagnosisKind.Traceroute
        viewModel.startTraceroute(host, maxHops!!)
    }

    /** Crea la copia y la descarga con el selector del sistema (SAF). */
    fun doBackup() {
        if (busy) return
        busy = true
        statusText = "Creando la copia de seguridad…"
        statusColor = SecondaryText
        scope.launch {
            val bytes = try {
                viewModel.createConfigBackup()
            } catch (e: BackupDownloadException) {
                // El POST pasó (la copia se creó en el router)
                // pero la descarga falló: ámbar, no error rojo.
                statusText = "La copia se creó en el router, pero la descarga " +
                    "falló: inténtalo de nuevo."
                statusColor = Amber
                busy = false
                return@launch
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
                busy = false
                return@launch
            }
            onSaveBackup("nvram.bak", bytes) { saved ->
                busy = false
                if (saved) {
                    statusText = "Copia guardada: nvram.bak."
                    statusColor = Emerald
                    toast("Copia guardada: nvram.bak.")
                } else {
                    // El usuario canceló el selector: sin error.
                    statusText = "Copia no guardada: no elegiste dónde guardarla."
                    statusColor = SecondaryText
                }
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    // Toast al terminar el sondeo, con los valores reales.
    LaunchedEffect(runState) {
        when (val state = runState) {
            is DiagnosisRunState.PingDone -> {
                val result = state.result
                if (result.packetsReceived == 0) {
                    toast("Ping fallido: el host no responde.")
                } else {
                    toast(pingDoneToast(result))
                }
            }
            is DiagnosisRunState.TraceDone -> {
                val result = state.result
                toast(
                    "Traceroute completado: ${result.hops.size} saltos " +
                        "hasta ${result.host ?: "el destino"}."
                )
            }
            else -> { /* Idle, Running, Failed, TimedOut, Cancelled: ya están en pantalla. */ }
        }
    }

    // Reloj del sondeo en curso (1 s): el tiempo transcurrido.
    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000)
        }
    }

    // Al salir con un resultado visible, el estado vuelve a Idle
    // (el resultado no se guarda). Un sondeo en curso sigue.
    DisposableEffect(Unit) {
        onDispose { viewModel.resetDiagnosisRun() }
    }

    val elapsedSeconds = running?.let { run ->
        if (nowMs >= run.startedAtMs) ((nowMs - run.startedAtMs) / 1000).toInt() else 0
    } ?: 0

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = onBack)
                ScreenTitle(
                    text = "Diagnóstico",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Ping, traceroute y copia de seguridad",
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
                    text = "Leyendo el diagnóstico…",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody,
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
        } else {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Text(
                    text = "El ping y el traceroute se ejecutan en el router, " +
                        "no en el teléfono: miden desde el módem hacia " +
                        "internet. Un traceroute puede tardar hasta 3 " +
                        "minutos: puedes salir de la pantalla y volver, el " +
                        "sondeo sigue. La copia de seguridad descarga el " +
                        "archivo nvram.bak del router. Los campos de " +
                        "resultado son hipótesis sin verificar hasta la " +
                        "sonda en vivo.",
                    color = Amber,
                    fontFamily = Inter,
                    fontSize = FontBody
                )
            }
            SectionHeader(text = "Ping")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(1)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    FieldLabel("Host")
                    CrystalTextField(
                        value = pingHostText,
                        onValueChange = { pingHostText = it; pingHostError = null },
                        hint = "8.8.8.8 o ejemplo.com",
                        fontFamily = JetBrainsMono,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pingHostError != null) {
                        Text(
                            text = pingHostError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody
                        )
                    }
                    CrystalButton(
                        text = "Ejecutar ping",
                        onClick = ::doStartPing,
                        style = ButtonStyle.Primary,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth()
                    )
                    when (val state = runState) {
                        is DiagnosisRunState.Running -> {
                            if (state.kind == DiagnosisKind.Ping) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CircularProgressIndicator(color = Emerald)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Haciendo ping a ${state.host}",
                                            color = White,
                                            fontFamily = Inter,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = FontBody,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$elapsedSeconds s",
                                            color = SecondaryText,
                                            fontFamily = JetBrainsMono,
                                            fontSize = FontBody
                                        )
                                    }
                                }
                                CrystalButton(
                                    text = "Cancelar",
                                    onClick = { viewModel.cancelDiagnosis() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(
                                    text = "Todavía no hay ningún ping.",
                                    color = SecondaryText,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                            }
                        }
                        is DiagnosisRunState.PingDone -> {
                            val result = state.result
                            KvRow(
                                label = "Host",
                                value = result.host ?: "Sin datos",
                                mono = true
                            )
                            KvRow(
                                label = "Enviados/Recibidos",
                                value = if (result.packetsSent != null &&
                                    result.packetsReceived != null
                                ) {
                                    "${result.packetsSent}/${result.packetsReceived}"
                                } else {
                                    "Sin datos"
                                },
                                mono = true
                            )
                            KvRow(
                                label = "Pérdida",
                                value = fmtLoss(result.lossPercent),
                                mono = true
                            )
                            KvRow(
                                label = "Mín. / Media / Máx.",
                                value = if (result.minMs != null || result.avgMs != null ||
                                    result.maxMs != null
                                ) {
                                    "${fmtMs(result.minMs)} / ${fmtMs(result.avgMs)} / " +
                                        fmtMs(result.maxMs)
                                } else {
                                    "Sin datos"
                                },
                                mono = true
                            )
                            if (result.timesMs.isNotEmpty()) {
                                Text(
                                    text = result.timesMs.joinToString(" · ") { fmtMs(it) },
                                    color = White,
                                    fontFamily = JetBrainsMono,
                                    fontSize = FontBody,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (!result.finished) {
                                RawMapRows(result.raw)
                            }
                        }
                        is DiagnosisRunState.Failed -> {
                            if (lastRunKind == DiagnosisKind.Ping) {
                                Text(
                                    text = state.message,
                                    color = Red,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = FontBody,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                CrystalButton(
                                    text = "Reintentar",
                                    onClick = ::doStartPing,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        is DiagnosisRunState.TimedOut -> {
                            if (state.kind == DiagnosisKind.Ping) {
                                Text(
                                    text = "El ping se lanzó, pero el router no " +
                                        "devolvió el resultado a tiempo.",
                                    color = Amber,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                                CrystalButton(
                                    text = "Reintentar",
                                    onClick = ::doStartPing,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        is DiagnosisRunState.Cancelled -> {
                            if (state.kind == DiagnosisKind.Ping) {
                                Text(
                                    text = "Ping cancelado.",
                                    color = SecondaryText,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                                Text(
                                    text = "Sondeo cancelado. El router puede " +
                                        "seguir el diagnóstico hasta terminarlo.",
                                    color = SecondaryText,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = "Todavía no hay ningún ping.",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontBody
                            )
                        }
                    }
                    Text(
                        text = "El tiempo de espera es fijo: 4000 ms por " +
                            "paquete (no editable).",
                        color = TertiaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
            SectionHeader(text = "Traceroute")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(2)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    FieldLabel("Host")
                    CrystalTextField(
                        value = traceHostText,
                        onValueChange = { traceHostText = it; traceHostError = null },
                        hint = "8.8.8.8 o ejemplo.com",
                        fontFamily = JetBrainsMono,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (traceHostError != null) {
                        Text(
                            text = traceHostError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody
                        )
                    }
                    FieldLabel("Saltos máximos")
                    CrystalTextField(
                        value = traceHopsText,
                        onValueChange = { traceHopsText = it; traceHopsError = null },
                        hint = "30",
                        keyboardType = KeyboardType.Number,
                        fontFamily = JetBrainsMono,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (traceHopsError != null) {
                        Text(
                            text = traceHopsError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody
                        )
                    }
                    CrystalButton(
                        text = "Ejecutar traceroute",
                        onClick = ::doStartTraceroute,
                        style = ButtonStyle.Primary,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth()
                    )
                    when (val state = runState) {
                        is DiagnosisRunState.Running -> {
                            if (state.kind == DiagnosisKind.Traceroute) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CircularProgressIndicator(color = Emerald)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Haciendo traceroute a ${state.host}",
                                            color = White,
                                            fontFamily = Inter,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = FontBody,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$elapsedSeconds s",
                                            color = SecondaryText,
                                            fontFamily = JetBrainsMono,
                                            fontSize = FontBody
                                        )
                                    }
                                }
                                if (state.partialHops.isNotEmpty()) {
                                    for (hop in state.partialHops) {
                                        TraceHopRow(hop)
                                    }
                                }
                                CrystalButton(
                                    text = "Cancelar",
                                    onClick = { viewModel.cancelDiagnosis() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(
                                    text = "Todavía no hay ningún traceroute.",
                                    color = SecondaryText,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                            }
                        }
                        is DiagnosisRunState.TraceDone -> {
                            val result = state.result
                            if (result.hops.isEmpty()) {
                                RawMapRows(result.raw)
                                Text(
                                    text = "El detalle por saltos no vino en la " +
                                        "respuesta (hipótesis sin verificar).",
                                    color = Amber,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                            } else {
                                for (hop in result.hops) {
                                    TraceHopRow(hop)
                                }
                                if (!result.finished) {
                                    RawMapRows(result.raw)
                                }
                            }
                        }
                        is DiagnosisRunState.Failed -> {
                            if (lastRunKind == DiagnosisKind.Traceroute) {
                                Text(
                                    text = state.message,
                                    color = Red,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = FontBody,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                CrystalButton(
                                    text = "Reintentar",
                                    onClick = ::doStartTraceroute,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        is DiagnosisRunState.TimedOut -> {
                            if (state.kind == DiagnosisKind.Traceroute) {
                                Text(
                                    text = "El traceroute se lanzó, pero el router " +
                                        "no devolvió el resultado a tiempo.",
                                    color = Amber,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                                CrystalButton(
                                    text = "Reintentar",
                                    onClick = ::doStartTraceroute,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        is DiagnosisRunState.Cancelled -> {
                            if (state.kind == DiagnosisKind.Traceroute) {
                                if (state.partialHops.isNotEmpty()) {
                                    for (hop in state.partialHops) {
                                        TraceHopRow(hop)
                                    }
                                    Text(
                                        text = "Cancelado: se muestran los saltos " +
                                            "obtenidos hasta ahora.",
                                        color = SecondaryText,
                                        fontFamily = Inter,
                                        fontSize = FontBody
                                    )
                                } else {
                                    Text(
                                        text = "Traceroute cancelado.",
                                        color = SecondaryText,
                                        fontFamily = Inter,
                                        fontSize = FontBody
                                    )
                                }
                                Text(
                                    text = "Sondeo cancelado. El router puede " +
                                        "seguir el diagnóstico hasta terminarlo.",
                                    color = SecondaryText,
                                    fontFamily = Inter,
                                    fontSize = FontBody
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = "Todavía no hay ningún traceroute.",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontBody
                            )
                        }
                    }
                }
            }
            SectionHeader(text = "Diagnóstico de un toque")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(3)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = "Comprueba de una vez la SIM, la red y los datos, " +
                            "según el router.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    CrystalButton(
                        text = "Comprobar ahora",
                        onClick = ::checkOneKey,
                        style = ButtonStyle.Primary,
                        enabled = !onekeyLoading,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (onekeyLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(color = Emerald)
                            Text(
                                text = "Comprobando…",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontSize = FontBody
                            )
                        }
                    } else if (onekeyError != null) {
                        Text(
                            text = onekeyError!!,
                            color = Red,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = FontBody,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        CrystalButton(
                            text = "Reintentar",
                            onClick = ::checkOneKey,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (onekeyResult != null) {
                        val result = onekeyResult!!
                        if (result.parseable && result.entries.isNotEmpty()) {
                            for (entry in result.entries) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = entry.name,
                                        color = White,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = FontBody,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = entry.status ?: "Sin datos",
                                        color = if (isPositiveStatus(entry.status)) {
                                            Emerald
                                        } else {
                                            SecondaryText
                                        },
                                        fontFamily = Inter,
                                        fontSize = FontBody,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val detail = entry.detail
                                if (detail != null) {
                                    Text(
                                        text = detail,
                                        color = TertiaryText,
                                        fontFamily = Inter,
                                        fontSize = FontBody,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            RawMapRows(result.raw)
                            Text(
                                text = "El router devolvió un resultado que la " +
                                    "app aún no reconoce.",
                                color = Amber,
                                fontFamily = Inter,
                                fontSize = FontBody
                            )
                        }
                    } else {
                        Text(
                            text = "Todavía no se ha comprobado.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                }
            }
            SectionHeader(text = "Sistema")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(4)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    KvRow(
                        label = "Servicio WAN",
                        value = wanServiceText(readOnly?.wanServiceName),
                        mono = true
                    )
                    KvRow(
                        label = "Reinicio programado",
                        value = timeRebootText(readOnly?.timeReboot),
                        mono = true
                    )
                    CrystalButton(
                        text = "Actualizar",
                        onClick = ::loadSystem,
                        enabled = !systemBusy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Programar el reinicio aún no está disponible: " +
                            "el router no expone cómo programarlo (pendiente " +
                            "de confirmar por investigación).",
                        color = TertiaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
            SectionHeader(text = "Copia de configuración")
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(5)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = "Guarda la configuración actual del router en un " +
                            "archivo nvram.bak en el teléfono.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                    CrystalButton(
                        text = "Crear copia y descargar",
                        onClick = { confirmBackup = true },
                        style = ButtonStyle.Primary,
                        enabled = !busy && !isDemo,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isDemo) {
                        Text(
                            text = "No disponible en DEMO: la copia real solo " +
                                "existe en el router.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                    Text(
                        text = "La restauración desde archivo no está " +
                            "disponible: el router no expone cómo subir el " +
                            "archivo.",
                        color = TertiaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
            CrystalButton(
                text = "Actualizar",
                onClick = ::load,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(6)
            )
        }
    }

    if (confirmBackup) {
        ConfirmDialog(
            title = "Crear copia de seguridad",
            message = "Se guardará la configuración actual del router en un " +
                "archivo nvram.bak.",
            confirmText = "Crear copia",
            onConfirm = { confirmBackup = false; doBackup() },
            onDismiss = { confirmBackup = false },
            confirmDanger = false
        )
    }
}
