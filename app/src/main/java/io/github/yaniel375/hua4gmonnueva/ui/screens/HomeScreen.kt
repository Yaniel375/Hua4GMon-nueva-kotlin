package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.ConnectedDevice
import io.github.yaniel375.hua4gmonnueva.data.DataPlan
import io.github.yaniel375.hua4gmonnueva.data.RouterConfig
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.fmtBytes
import io.github.yaniel375.hua4gmonnueva.ui.fmtRate
import io.github.yaniel375.hua4gmonnueva.ui.fmtSeconds
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarHeightLarge
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeightSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Cyan
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontConnBw
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSectionTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingTrackAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpinMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec
import kotlinx.coroutines.launch

/**
 * Inicio, como la vista interactiva v32 (Inicio vivo, verificado
 * contra el artefacto) + rediseño 2026-11-30: cabecera «Hua4GMon»
 * con botón circular de actualizar y un icono de mensaje con la
 * pastilla de no leídos (abre la bandeja SMS), hero «Estado de
 * fijación», tarjeta «Consumo de datos» y tarjeta «Dispositivos
 * conectados».
 *
 * Las tarjetas de Conexión y Banda se quitaron SOLO de Inicio:
 * la conexión sigue en su pantalla y las bandas en Red/Bandas,
 * con todo funcionando. La información que mostraban (ancho de
 * banda, RSRP/RSRQ/SINR, banda primaria) sigue en Señal y Red.
 *
 * Consumo de datos, SMS y dispositivos usan solo datos reales del
 * E8372h-153 (monitoring/traffic-statistics, monitoring/start_date,
 * sms/sms-list y wlan/host-list): si el módem no entrega un dato,
 * se muestra «—» y nunca se inventa. El módem no entrega el
 * consumo por dispositivo, así que la tarjeta de dispositivos lo
 * muestra como no disponible; el bloqueo usa la lista negra del
 * filtro MAC (wlan/multi-macfilter-settings).
 *
 * El botón de actualizar gira 360° en .7s con `ease` solo al
 * pulsar (Etapa 3, vista viva); al cargar no gira.
 *
 * El hero «Estado de fijación» muestra la fijación de celda
 * (`fixedCell`, solo local: PCI/EARFCN validados en Celda) con
 * prioridad sobre el bloqueo de bandas del router; sin celda
 * fijada, muestra el bloqueo de bandas (una banda: «B1 fijada.»,
 * varias: «B1 + B3 fijadas.»). La fijación de bandas limpia la de
 * celda (la última acción manda, como en la vista).
 */
@Composable
fun HomeScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onNavigateToBands: () -> Unit,
    onNavigateToCell: () -> Unit,
    onNavigateToSms: () -> Unit,
    fixedCell: Pair<Int, Int>? = null
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    var config by remember { mutableStateOf<RouterConfig?>(null) }
    // Giro del botón de actualizar (Etapa 3): cada pulsación suma
    // 360° y la animación lo gira en .7s; al cargar no gira.
    val reduced = LocalReducedMotion.current
    var spinAngle by remember { mutableStateOf(0f) }
    val animatedAngle by animateFloatAsState(
        targetValue = spinAngle,
        animationSpec = motionSpec(SpinMs, CssEase, reduced),
        label = "spin"
    )
    // Cada pulsación de actualizar recarga también el plan de datos
    // y el contador de SMS de las tarjetas de abajo.
    var refreshTick by remember { mutableStateOf(0) }

    fun loadConfig() {
        scope.launch {
            runCatching { config = viewModel.readConfig() }
        }
    }
    LaunchedEffect(Unit) { loadConfig() }

    val locked = config?.locked
    val lockState = when {
        fixedCell != null -> "Celda fijada"
        locked.isNullOrEmpty() -> "Libre"
        else -> "Fijado"
    }
    val lockDesc = when {
        fixedCell != null -> "PCI ${fixedCell.first} · EARFCN ${fixedCell.second}."
        locked == null -> "Sin datos del bloqueo"
        locked.isEmpty() -> "Nada fijado."
        locked.size == 1 -> "B${locked[0]} fijada."
        else -> locked.joinToString(" + ") { "B$it" } + " fijadas."
    }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = Emerald,
        glowAlpha = GlowAlpha,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hua4GMon",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = FontTitle
                    )
                    Text(
                        text = "Monitor de señal · LTE / 5G NSA",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontHeaderSubtitle
                    )
                }
                // Icono de mensaje con la pastilla de no leídos:
                // abre la misma bandeja que la tarjeta de antes.
                SmsHeaderButton(
                    viewModel = viewModel,
                    refreshTick = refreshTick,
                    onNavigateToSms = onNavigateToSms,
                    modifier = Modifier.padding(end = SpaceXS)
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .glassSurface(CircleShape)
                        .border(BorderWidth, GlassBorder, CircleShape)
                        .pressEffect(
                            scale = 0.97f,
                            brighten = 0.12f,
                            shape = CircleShape,
                            onClick = {
                                spinAngle += 360f
                                loadConfig()
                                refreshTick++
                                toastHost.show("Datos actualizados")
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Refresh,
                        contentDescription = "Actualizar",
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = animatedAngle },
                        tint = White
                    )
                }
            }
        }
    ) {
        // Hero: estado de fijación.
        CrystalCard(modifier = Modifier.fillMaxWidth().staggeredEnter(0)) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ESTADO DE FIJACIÓN",
                            color = Cyan,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = FontLabel,
                            letterSpacing = LabelTracking
                        )
                        Text(
                            text = lockState,
                            color = White,
                            fontFamily = Inter,
                            fontWeight = FontWeight.ExtraBold,
                            // Estado grande de la vista: 38 px.
                            fontSize = 38.sp
                        )
                        Text(
                            text = lockDesc,
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .glassSurface(RoundedCornerShape(16.dp))
                            .border(BorderWidth, GlassBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = Emerald
                        )
                    }
                }
                CrystalButton(
                    text = "Bandas",
                    onClick = onNavigateToBands,
                    style = ButtonStyle.Primary,
                    icon = AppIcons.Signal,
                    modifier = Modifier.fillMaxWidth()
                )
                CrystalButton(
                    text = "Celda",
                    onClick = onNavigateToCell,
                    icon = AppIcons.CellTower,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        // Tarjeta Consumo de datos (datos reales del módem).
        DataUsageCard(
            viewModel = viewModel,
            refreshTick = refreshTick,
            modifier = Modifier.fillMaxWidth().staggeredEnter(1)
        )
        // Tarjeta Dispositivos conectados (Wi-Fi del router).
        DevicesCard(
            viewModel = viewModel,
            isDemo = isDemo,
            refreshTick = refreshTick,
            modifier = Modifier.fillMaxWidth().staggeredEnter(2)
        )
    }
}

/** Baldosa de 48 px con icono, como la del hero y las tarjetas de Red. */
@Composable
private fun CardTile(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .size(IconTileSize)
            .clip(RoundedCornerShape(11.dp))
            .glassSurface(RoundedCornerShape(11.dp))
            .border(BorderWidth, GlassBorder, RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(IconTileIconSize),
            tint = Emerald
        )
    }
}

/**
 * Tarjeta «Consumo de datos»: bajada y subida del mes, total del
 * mes y barra de progreso contra el límite del módem
 * (`monitoring/start_date`). Sin límite, la barra reparte el mes
 * entre bajada (esmeralda) y subida (cian). «Estadísticas» abre la
 * hoja con todos los contadores; «Límite» abre el formulario para
 * configurar el plan mensual en el router.
 */
@Composable
private fun DataUsageCard(
    viewModel: RouterViewModel,
    refreshTick: Int,
    modifier: Modifier = Modifier
) {
    val snap by viewModel.snapshot.collectAsState()
    val toastHost = LocalToastHost.current
    val scope = rememberCoroutineScope()
    var plan by remember { mutableStateOf<DataPlan?>(null) }
    var planError by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showLimit by remember { mutableStateOf(false) }

    fun loadPlan() {
        scope.launch {
            runCatching { viewModel.startDate() }
                .onSuccess { plan = it; planError = false }
                .onFailure { planError = true }
        }
    }
    LaunchedEffect(refreshTick) { loadPlan() }

    val monthDl = snap?.monthDl
    val monthUl = snap?.monthUl
    val monthTotal = if (monthDl != null && monthUl != null) monthDl + monthUl else null
    val totalDl = snap?.totalDl
    val totalUl = snap?.totalUl
    val total = if (totalDl != null && totalUl != null) totalDl + totalUl else null
    val limit = plan?.limitBytes
    val pct = if (limit != null && monthTotal != null && limit > 0) {
        ((monthTotal * 100L) / limit).toInt()
    } else {
        null
    }
    // `plan` es una propiedad delegada (by remember): el smart cast
    // tras `plan != null` no funciona y hay que copiarla a un val local.
    val currentPlan = plan
    val overThreshold = pct != null && currentPlan != null && pct >= currentPlan.threshold

    CrystalCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CardTile(AppIcons.DataUsage)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = SpaceXS),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Consumo de datos",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = FontSectionTitle
                    )
                    Text(
                        text = "Período actual",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontSubtitle
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = fmtBytes(monthTotal),
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = FontConnBw
                    )
                    Text(
                        text = "Este mes",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontLabel
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                UsageValue("Bajada", monthDl, Modifier.weight(1f))
                UsageValue("Subida", monthUl, Modifier.weight(1f))
                UsageValue("Total", total, Modifier.weight(1f))
            }
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXXS)) {
                when {
                    limit != null && monthTotal != null -> {
                        UsageBar(
                            fraction = monthTotal.toFloat() / limit.toFloat(),
                            color = if (overThreshold) Amber else Emerald,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "${fmtBytes(monthTotal)} de ${fmtBytes(limit)} · $pct %",
                            color = if (overThreshold) Amber else SecondaryText,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp
                        )
                    }
                    monthTotal != null && monthTotal > 0 -> {
                        SplitBar(
                            dlFraction = (monthDl ?: 0L).toFloat() / monthTotal.toFloat(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Sin límite configurado",
                            color = SecondaryText,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp
                        )
                    }
                    else -> {
                        Text(
                            text = "Sin datos de consumo del módem",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontSubtitle
                        )
                    }
                }
            }
            if (planError) {
                Text(
                    text = "No se pudo leer el plan de datos del módem.",
                    color = DangerText,
                    fontFamily = Inter,
                    fontSize = FontSubtitle
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                CrystalButton(
                    text = "Estadísticas",
                    onClick = { showStats = true },
                    icon = AppIcons.Stats,
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = "Límite",
                    onClick = { showLimit = true },
                    icon = AppIcons.DataUsage,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showStats) {
        CrystalSheet(onDismiss = { showStats = false }) {
            SheetCard {
                SheetTitle("Estadísticas de datos")
                Spacer(Modifier.height(SpaceXS))
                KvRow("Descarga total", fmtBytes(totalDl), mono = true)
                KvRow("Subida total", fmtBytes(totalUl), mono = true)
                KvRow("Total", fmtBytes(total), mono = true)
                KvRow("Descarga este mes", fmtBytes(monthDl), mono = true)
                KvRow("Subida este mes", fmtBytes(monthUl), mono = true)
                KvRow("Total este mes", fmtBytes(monthTotal), mono = true)
                KvRow("Tiempo conectado", fmtSeconds(snap?.connectTime))
                KvRow("Velocidad de bajada", fmtRate(snap?.dlRate))
                KvRow("Velocidad de subida", fmtRate(snap?.ulRate))
                KvRow(
                    "Día de inicio del ciclo",
                    plan?.startDay?.toString() ?: "—",
                    mono = true
                )
                KvRow(
                    "Límite mensual",
                    limit?.let { fmtBytes(it) } ?: "Sin límite",
                    mono = true
                )
                KvRow(
                    "Umbral de aviso",
                    plan?.threshold?.let { "$it %" } ?: "—",
                    mono = true
                )
                Spacer(Modifier.height(SpaceS))
                CrystalButton(
                    text = "Cerrar",
                    onClick = { showStats = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showLimit) {
        DataLimitSheet(
            viewModel = viewModel,
            plan = plan,
            onDismiss = { showLimit = false },
            onSaved = { saved ->
                plan = saved
                planError = false
                showLimit = false
                toastHost.show("Límite actualizado")
            }
        )
    }
}

/** Una columna de volumen (etiqueta + valor mono). */
@Composable
private fun UsageValue(label: String, bytes: Long?, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = SecondaryText,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = FontLabel,
            letterSpacing = LabelTracking
        )
        Text(
            text = fmtBytes(bytes),
            color = White,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Barra de progreso lineal (12 dp), con la animación de la vista. */
@Composable
private fun UsageBar(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val reduced = LocalReducedMotion.current
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = motionSpec(BarMs, EaseToken, reduced),
        label = "usageBar"
    )
    Box(
        modifier = modifier
            .height(BarHeightLarge)
            .clip(PillShape)
            .background(Color.White.copy(alpha = RingTrackAlpha))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(PillShape)
                .background(color)
        )
    }
}

/** Barra repartida entre bajada (esmeralda) y subida (cian). */
@Composable
private fun SplitBar(dlFraction: Float, modifier: Modifier = Modifier) {
    val reduced = LocalReducedMotion.current
    val animated by animateFloatAsState(
        targetValue = dlFraction.coerceIn(0f, 1f),
        animationSpec = motionSpec(BarMs, EaseToken, reduced),
        label = "splitBar"
    )
    Box(
        modifier = modifier
            .height(BarHeightLarge)
            .clip(PillShape)
            .background(Color.White.copy(alpha = RingTrackAlpha))
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(animated.coerceAtLeast(0.01f))
                    .background(Emerald)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight((1f - animated).coerceAtLeast(0.01f))
                    .background(Cyan)
            )
        }
    }
}

/**
 * Hoja para configurar el plan mensual en el módem: límite, día de
 * inicio del ciclo y umbral de aviso. Se guarda con
 * `monitoring/start_date`; el módem lo aplica y lo devuelve al
 * leerlo. Los valores se validan antes de enviar.
 */
@Composable
private fun DataLimitSheet(
    viewModel: RouterViewModel,
    plan: DataPlan?,
    onDismiss: () -> Unit,
    onSaved: (DataPlan) -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    val gb = 1_024L * 1_024L * 1_024L
    val mb = 1_024L * 1_024L
    val initialLimit = plan?.limitBytes
    val initialUnit = if (initialLimit != null && initialLimit % gb == 0L) "GB" else "MB"
    val initialValue = when {
        initialLimit == null -> ""
        initialLimit % gb == 0L -> (initialLimit / gb).toString()
        else -> (initialLimit / mb).toString()
    }
    var limitText by remember { mutableStateOf(initialValue) }
    var unit by remember { mutableStateOf(initialUnit) }
    var dayText by remember { mutableStateOf((plan?.startDay ?: 1).toString()) }
    var thresholdText by remember { mutableStateOf((plan?.threshold ?: 90).toString()) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    CrystalSheet(onDismiss = onDismiss) {
        SheetCard {
            SheetTitle("Límite de consumo")
            Spacer(Modifier.height(SpaceXS))
            Text(
                text = "El módem avisa cuando el consumo del mes llega al umbral.",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontSubtitle
            )
            Spacer(Modifier.height(SpaceXS))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CrystalTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter { c -> c.isDigit() } },
                    hint = "Límite",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = "MB",
                    onClick = { unit = "MB" },
                    style = if (unit == "MB") ButtonStyle.Primary else ButtonStyle.Secondary,
                    height = ButtonHeightSmall,
                    modifier = Modifier.weight(0.5f)
                )
                CrystalButton(
                    text = "GB",
                    onClick = { unit = "GB" },
                    style = if (unit == "GB") ButtonStyle.Primary else ButtonStyle.Secondary,
                    height = ButtonHeightSmall,
                    modifier = Modifier.weight(0.5f)
                )
            }
            Spacer(Modifier.height(SpaceXS))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                CrystalTextField(
                    value = dayText,
                    onValueChange = { dayText = it.filter { c -> c.isDigit() } },
                    hint = "Día de inicio (1-31)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                CrystalTextField(
                    value = thresholdText,
                    onValueChange = { thresholdText = it.filter { c -> c.isDigit() } },
                    hint = "Umbral % (1-100)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
            if (error != null) {
                Spacer(Modifier.height(SpaceXS))
                Text(
                    text = error!!,
                    color = DangerText,
                    fontFamily = Inter,
                    fontSize = FontSubtitle
                )
            }
            Spacer(Modifier.height(SpaceS))
            CrystalButton(
                text = if (saving) "Guardando…" else "Guardar límite",
                onClick = {
                    val limit = limitText.toIntOrNull()
                    val day = dayText.toIntOrNull()
                    val threshold = thresholdText.toIntOrNull()
                    when {
                        limit == null || limit <= 0 -> error = "Escribe un límite mayor que 0."
                        day == null || day !in 1..31 -> error = "El día de inicio va de 1 a 31."
                        threshold == null || threshold !in 1..100 -> error = "El umbral va de 1 a 100 %."
                        else -> {
                            error = null
                            saving = true
                            val bytes = limit.toLong() * if (unit == "GB") gb else mb
                            val newPlan = DataPlan(day, bytes, threshold)
                            scope.launch {
                                runCatching { viewModel.setStartDate(newPlan) }
                                    .onSuccess { onSaved(newPlan) }
                                    .onFailure {
                                        saving = false
                                        toastHost.show("No se pudo guardar el límite")
                                    }
                            }
                        }
                    }
                },
                style = ButtonStyle.Primary,
                enabled = !saving,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Icono circular de mensaje en la cabecera de Inicio, con la
 * pastilla de no leídos (`sms/sms-count`). Abre la bandeja SMS.
 * Sin no leídos, el icono queda solo; si el módem no responde,
 * tampoco se muestra pastilla.
 */
@Composable
private fun SmsHeaderButton(
    viewModel: RouterViewModel,
    refreshTick: Int,
    onNavigateToSms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var unread by remember { mutableStateOf<Int?>(null) }

    fun loadCounts() {
        scope.launch {
            runCatching { viewModel.smsCount() }
                .onSuccess { unread = it.second }
                .onFailure { unread = null }
        }
    }
    LaunchedEffect(refreshTick) { loadCounts() }

    // `unread` es una propiedad delegada: se copia a un val local
    // para que el smart cast funcione (como `plan` en DataUsageCard).
    val unreadCount = unread
    Box(
        modifier = modifier
            .size(48.dp)
            .glassSurface(CircleShape)
            .border(BorderWidth, GlassBorder, CircleShape)
            .pressEffect(
                scale = 0.97f,
                brighten = 0.12f,
                shape = CircleShape,
                onClick = onNavigateToSms
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.Sms,
            contentDescription = "Mensajes SMS",
            modifier = Modifier.size(20.dp),
            tint = White
        )
        if (unreadCount != null && unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Emerald),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                    color = Color.Black,
                    fontFamily = Inter,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

/**
 * Tarjeta «Dispositivos conectados»: equipos de la Wi-Fi del
 * router (`wlan/host-list`) con su IP y el botón de bloquear o
 * desbloquear (lista negra del filtro MAC, con confirmación).
 * El módem no entrega el consumo por dispositivo: en modo real
 * se muestra «No disponible»; en modo DEMO el simulador trae los
 * valores de muestra de la vista (con su barra).
 */
@Composable
private fun DevicesCard(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    refreshTick: Int,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    var devices by remember { mutableStateOf<List<ConnectedDevice>?>(null) }
    var loadError by remember { mutableStateOf(false) }
    var busyMac by remember { mutableStateOf<String?>(null) }
    var confirmTarget by remember { mutableStateOf<ConnectedDevice?>(null) }

    fun loadDevices() {
        scope.launch {
            runCatching { viewModel.connectedDevices() }
                .onSuccess { devices = it; loadError = false }
                .onFailure { loadError = true }
        }
    }
    LaunchedEffect(refreshTick) { loadDevices() }

    val currentDevices = devices
    val maxBytes = currentDevices?.mapNotNull { it.monthBytes }?.maxOrNull() ?: 0L

    CrystalCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CardTile(AppIcons.Devices)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = SpaceXS),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Dispositivos conectados",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = FontSectionTitle
                    )
                    Text(
                        text = "Wi-Fi del router",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontSubtitle
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = currentDevices?.size?.toString() ?: "—",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = FontConnBw
                    )
                    Text(
                        text = "Conectados",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontLabel
                    )
                }
            }
            when {
                loadError -> {
                    Text(
                        text = "No se pudo leer los dispositivos del módem.",
                        color = DangerText,
                        fontFamily = Inter,
                        fontSize = FontSubtitle
                    )
                }
                currentDevices == null -> {
                    Text(
                        text = "Cargando dispositivos…",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontSubtitle
                    )
                }
                currentDevices.isEmpty() -> {
                    Text(
                        text = "Sin dispositivos conectados.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontSubtitle
                    )
                }
                else -> {
                    if (!isDemo) {
                        Text(
                            text = "El módem no entrega el consumo por dispositivo.",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontSubtitle
                        )
                    }
                    currentDevices.forEach { device ->
                        DeviceRow(
                            device = device,
                            isDemo = isDemo,
                            maxBytes = maxBytes,
                            busy = busyMac == device.mac,
                            onToggleBlock = { confirmTarget = device }
                        )
                    }
                }
            }
        }
    }

    val target = confirmTarget
    if (target != null) {
        ConfirmDialog(
            title = if (target.blocked) {
                "Desbloquear a ${target.name}?"
            } else {
                "Bloquear a ${target.name}?"
            },
            message = if (target.blocked) {
                "Volverá a poder conectarse a la Wi-Fi del router."
            } else {
                "No podrá conectarse a la Wi-Fi del router hasta que lo desbloquees."
            },
            confirmText = if (target.blocked) "Desbloquear" else "Bloquear",
            confirmDanger = !target.blocked,
            onConfirm = {
                confirmTarget = null
                busyMac = target.mac
                scope.launch {
                    runCatching { viewModel.setDeviceBlocked(target, !target.blocked) }
                        .onSuccess { ok ->
                            if (ok) {
                                toastHost.show(
                                    if (target.blocked) {
                                        "Dispositivo desbloqueado"
                                    } else {
                                        "Dispositivo bloqueado"
                                    }
                                )
                                loadDevices()
                            } else {
                                toastHost.show("No se pudo aplicar el bloqueo")
                            }
                        }
                        .onFailure { toastHost.show("No se pudo aplicar el bloqueo") }
                    busyMac = null
                }
            },
            onDismiss = { confirmTarget = null }
        )
    }
}

/** Una fila de la tarjeta de dispositivos: nombre, IP y bloqueo. */
@Composable
private fun DeviceRow(
    device: ConnectedDevice,
    isDemo: Boolean,
    maxBytes: Long,
    busy: Boolean,
    onToggleBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.graphicsLayer {
            alpha = if (device.blocked) 0.55f else 1f
        },
        verticalArrangement = Arrangement.spacedBy(SpaceXXS)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = FontBody,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = device.ip,
                    color = SecondaryText,
                    fontFamily = JetBrainsMono,
                    fontSize = FontSubtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CrystalButton(
                text = if (device.blocked) "Desbloquear" else "Bloquear",
                onClick = onToggleBlock,
                style = if (device.blocked) {
                    ButtonStyle.Secondary
                } else {
                    ButtonStyle.Danger
                },
                height = ButtonHeightSmall,
                fontSize = 13.sp,
                enabled = !busy,
                modifier = Modifier.padding(start = SpaceXS)
            )
        }
        if (device.blocked) {
            Text(
                text = "Bloqueado · sin conexión",
                color = DangerText,
                fontFamily = Inter,
                fontSize = FontSubtitle
            )
        } else if (isDemo && device.monthBytes != null) {
            UsageBar(
                fraction = if (maxBytes > 0) {
                    device.monthBytes.toFloat() / maxBytes.toFloat()
                } else {
                    0f
                },
                color = Emerald,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = fmtBytes(device.monthBytes),
                color = SecondaryText,
                fontFamily = JetBrainsMono,
                fontSize = 11.sp
            )
        } else {
            Text(
                text = "Consumo: no disponible",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontSubtitle
            )
        }
    }
}
