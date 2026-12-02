package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.ConnectedDevice
import io.github.yaniel375.hua4gmonnueva.data.ConnectionStatus
import io.github.yaniel375.hua4gmonnueva.data.DataPlan
import io.github.yaniel375.hua4gmonnueva.data.earfcnToBand
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.data.RouterConfig
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.components.bandShortLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.BlockToggle
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.HeroTintOff
import io.github.yaniel375.hua4gmonnueva.ui.components.HeroTintOn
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
import io.github.yaniel375.hua4gmonnueva.ui.coverageBars
import io.github.yaniel375.hua4gmonnueva.ui.fmtBytes
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.fmtRate
import io.github.yaniel375.hua4gmonnueva.ui.fmtSeconds
import io.github.yaniel375.hua4gmonnueva.ui.metricQuality
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.navigation.ViewIcons
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarHeightLarge
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeightSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Cyan
import io.github.yaniel375.hua4gmonnueva.ui.theme.DangerText
import io.github.yaniel375.hua4gmonnueva.ui.theme.DividerHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.EmeraldDark
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontButton
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontCaption
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontChipSmall
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSectionTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillDarkText
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingTrackAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpinMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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
 * El hero «Estado de fijación» muestra el bloqueo de bandas del
 * router (una banda: «B1 fijada.», varias: «B1 + B3 fijadas.»).
 */
@Composable
fun HomeScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onNavigateToBands: () -> Unit,
    onNavigateToSms: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current
    var config by remember { mutableStateOf<RouterConfig?>(null) }
    // A-05 (auditoría 360°): la lectura de la configuración falló
    // (distinto de «aún no leída»): el hero no debe fingir
    // «Nada fijado.» cuando en realidad no se sabe.
    var configError by remember { mutableStateOf(false) }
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
    // La sesión viva para las filas del hero (banda y eNb:CID).
    val snap by viewModel.snapshot.collectAsState()
    // G-R01 (auditoría integral): Inicio no observaba el estado de
    // conexión y mostraba datos obsoletos sin avisar mientras el
    // router estaba caído (solo Información y Conexión lo hacían).
    val status by viewModel.status.collectAsState()

    fun loadConfig(announce: Boolean = false) {
        scope.launch {
            runCatching { viewModel.readConfig() }
                .onSuccess {
                    config = it
                    configError = false
                    // A-02 (auditoría 360°): el aviso solo si la
                    // lectura tuvo éxito; antes se mostraba siempre
                    // al pulsar, incluso con el router inalcanzable.
                    if (announce) toastHost.show("Datos actualizados")
                }
                .onFailure {
                    // A-05: sin lectura no se sabe si hay fijación;
                    // `config == null` deja de fingir «Nada fijado.».
                    configError = true
                    if (announce) toastHost.show("No se pudo actualizar")
                }
        }
    }
    LaunchedEffect(Unit) { loadConfig() }

    // Estado REAL de los datos móviles del ROUTER (hero, 2026-11-30):
    // `snap.dataEnabled` viene de `dialup/mobile-dataswitch`, que el
    // sondeo relee en cada ciclo (2 s) con el resto del snapshot —
    // así el botón refleja también los cambios hechos desde la página
    // oficial 192.168.8.1, sin pulsar nada. Ya NO es el interruptor
    // de datos del teléfono: `data/MobileData.kt` se eliminó (una app
    // normal no puede tocar los datos del teléfono, pero el router
    // sí se controla por su API HiLink). Sin lectura aún, se muestra
    // como activado (el caso habitual; el tinte verde es el aspecto
    // anterior del hero). `dataBusy` marca la operación en curso:
    // mientras dura, el botón no acepta pulsaciones y la línea de
    // estado dice «Cambiando datos móviles…».
    var dataBusy by remember { mutableStateOf(false) }
    val dataOn = snap?.dataEnabled ?: true

    val locked = config?.locked
    // A-05 (auditoría 360°): con `config == null` y sin error la
    // lectura aún está en curso y se mantiene el «Nada fijado.» de
    // siempre (sin parpadeo en el camino feliz); solo si la lectura
    // falló se dice que no se sabe, en vez de fingir que no hay nada
    // fijado.
    val lockDesc = when {
        config == null && configError -> "No se pudo leer la fijación."
        locked == null -> "Nada fijado."
        locked.isEmpty() -> "Nada fijado."
        locked.size == 1 -> "B${locked[0]} fijada."
        else -> locked.joinToString(" + ") { "B$it" } + " fijadas."
    }

    ScreenScaffold(
        isDemo = isDemo,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        centerContent = true,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Huawmod4G",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = FontTitle
                    )
                    Text(
                        text = "Monitor de señal · LTE / 5G NSA",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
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
                        .size(ButtonHeight)
                        .glassSurface(CircleShape)
                        .border(BorderWidth, GlassBorder, CircleShape)
                        .pressEffect(
                            scale = 0.97f,
                            brighten = 0.12f,
                            shape = CircleShape,
                            onClick = {
                                spinAngle += 360f
                                // A-02: el aviso sale de loadConfig
                                // solo si la lectura tuvo éxito.
                                loadConfig(announce = true)
                                refreshTick++
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ViewIcons.RefreshCw,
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
        // G-R01 (auditoría integral): si la sesión murió o está
        // reconectando DESPUÉS del primer dato, el snapshot
        // conserva el último valor y las tarjetas seguirían
        // mostrando datos obsoletos sin avisar. Mismo patrón
        // visual que Información (tarjeta compacta, rojo +
        // explicación) y sin inventar textos nuevos: el título de
        // Fatal y su explicación son los de Información, y
        // «Reconectando…» ya existe en Dial-Up. Solo cuando hay
        // snapshot que avisar (sin dato aún, la pantalla ya
        // muestra sus estados de carga).
        val staleStatus = status
        if (snap != null && (staleStatus is ConnectionStatus.Reconnecting ||
                staleStatus is ConnectionStatus.Fatal)) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = if (staleStatus is ConnectionStatus.Fatal) {
                            "Error: ${humanizeError(staleStatus.error)}"
                        } else {
                            "Reconectando…"
                        },
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (staleStatus is ConnectionStatus.Fatal) {
                            "La sesión se cerró: los datos de abajo pueden estar desactualizados. Vuelve a conectar para actualizarlos."
                        } else {
                            "Los datos de abajo pueden estar desactualizados."
                        },
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            }
        }
        // Hero: fijación y cobertura de la SIM (tanda 2, vista viva §9):
        // sin etiqueta «Estado de fijación», sin «Libre» ni baldosa de
        // candado; el control de cobertura ocupa todo el ancho y la
        // tarjeta es un solo bloque unificado, teñida de verde con los
        // datos activos y de rojo con los datos desactivados. Textos
        // centrados. La banda y el eNb:CID son de la sesión viva del
        // router (o «—» sin datos), nunca demo.
        // Banda como la vista («B1 | 2100»): banda por el EARFCN y
        // frecuencia nominal de la tabla de bandas (auditoría H-I1).
        // La etiqueta del snapshot trae paréntesis y la frecuencia
        // del canal, no la nominal.
        val heroBand = run {
            val band = snap?.earfcn?.let { earfcnToBand(it) }
                ?: snap?.bands?.firstOrNull()
            band?.let { bandShortLabel(it) } ?: "—"
        }
        val heroEnb = if (snap?.enodeb != null && snap?.sector != null) {
            "${snap?.enodeb} : ${snap?.sector}"
        } else {
            "—"
        }
        CrystalCard(
            modifier = Modifier.fillMaxWidth().staggeredEnter(0),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            tint = if (dataOn) HeroTintOn else HeroTintOff,
            outerGlow = if (dataOn) Emerald else Red
        ) {
            Column {
                CoverageControl(
                    rsrp = snap?.rsrp,
                    dataOn = dataOn,
                    busy = dataBusy,
                    onToggleData = {
                        // Interruptor REAL del router (2026-11-30):
                        // POST dialup/mobile-dataswitch + confirmación
                        // por relectura; el estado NO se finge: si la
                        // operación falla, el botón queda como estaba
                        // y solo se avisa con el toast. El sondeo
                        // (cada 2 s) actualiza el botón solo.
                        if (dataBusy) return@CoverageControl
                        val target = !dataOn
                        dataBusy = true
                        scope.launch {
                            val ok = runCatching { viewModel.setMobileData(target) }
                                .getOrElse { false }
                            dataBusy = false
                            if (ok) {
                                toastHost.show(
                                    if (target) "Datos móviles activados"
                                    else "Datos móviles desactivados"
                                )
                                refreshTick++
                            } else {
                                toastHost.show("No se pudo cambiar los datos móviles")
                            }
                        }
                    }
                )
                Text(
                    text = lockDesc,
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontHeaderSubtitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    textAlign = TextAlign.Center
                )
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(DividerHeight)
                            .background(White.copy(alpha = 0.07f))
                    )
                    HeroKvRow(label = "Banda", value = heroBand, mono = false)
                    HeroKvRow(label = "eNb : CID", value = heroEnb, mono = true)
                }
                // Solo queda «Bandas» (la pantalla Celda se eliminó
                // el 2026-11-30: el E8372h-153 no admite bloqueo por
                // celda): a todo el ancho, como el control de
                // cobertura, para que la tarjeta quede un solo bloque
                // uniforme.
                CrystalButton(
                    text = "Bandas",
                    onClick = onNavigateToBands,
                    style = ButtonStyle.Tint,
                    icon = ViewIcons.BarsTile,
                    iconSize = 19.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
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

/**
 * Una fila clave-valor del hero (vista viva §9): 13,5 px en clave
 * y valor, con 6 px arriba y abajo; la clave en blanco 65 % y el
 * valor en blanco 600 (o mono 400 para el eNb:CID, como en
 * Información). Centradas como bloque (tanda 2): clave y valor
 * juntos al centro, con 10 px entre ellos.
 */
@Composable
private fun HeroKvRow(label: String, value: String, mono: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = SecondaryText,
            fontFamily = Inter,
            fontSize = FontHeaderSubtitle
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = value,
            color = White,
            fontFamily = if (mono) JetBrainsMono else Inter,
            fontWeight = if (mono) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = FontHeaderSubtitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Control de cobertura del hero (tanda 2, vista viva §9): botón a
 * todo el ancho con las 4 barras de la SIM, que se encienden según
 * el RSRP vivo (mismos umbrales que Señal) y se tiñen con el color
 * de su calidad, junto a la lectura «−79 dBm · Excelente» y el
 * estado de los datos.
 *
 * `.cov-btn` de la vista: altura mínima 48 px, relleno 8×10 px,
 * radio 14 px, hueco 10 px, fondo blanco 4 % y borde blanco 8 %;
 * con los datos activos, borde esmeralda 32 % y fondo esmeralda
 * 7 %; apagados, borde rojo 32 % y fondo rojo 7 %.
 *
 * Al pulsarlo se encienden o apagan los datos móviles del ROUTER
 * (POST `dialup/mobile-dataswitch` + confirmación por relectura,
 * ver `RouterSession.setMobileData`): es el mismo interruptor de
 * conexión de datos de la interfaz web oficial del Huawei. Mientras
 * dura la operación (`busy`), el botón no acepta pulsaciones y la
 * línea de estado dice «Cambiando datos móviles…»; el diseño no
 * cambia (mismas medidas, colores y animación). Apagados, las barras
 * se apagan, la diagonal roja marca el estado y la lectura pasa a
 * «Sin datos · —».
 *
 * Presión de la vista (H-M11): `:active` escala .98 + brillo 1.25
 * (velo .10 en `pressEffect`). El `box-shadow: inset` superior de
 * `.cov-btn` no se puede hacer en Compose y no se implementa.
 */
@Composable
private fun CoverageControl(
    rsrp: Double?,
    dataOn: Boolean,
    onToggleData: () -> Unit,
    busy: Boolean = false,
    modifier: Modifier = Modifier
) {
    val quality = metricQuality("rsrp", rsrp)
    val lit = coverageBars(rsrp)
    // Sin RSRP no hay lectura, con los datos activos o no (H-M15):
    // «Sin datos · —», igual que el estado apagado.
    val noReading = !dataOn || rsrp == null
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                if (dataOn) Emerald.copy(alpha = 0.07f) else Red.copy(alpha = 0.07f),
                shape
            )
            .border(
                BorderWidth,
                if (dataOn) Emerald.copy(alpha = 0.32f) else Red.copy(alpha = 0.32f),
                shape
            )
            .pressEffect(
                scale = 0.98f,
                brighten = 0.10f,
                shape = shape,
                enabled = !busy,
                onClick = onToggleData
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverageBars(lit = lit, color = quality.second, dataOn = dataOn)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (noReading) "Sin datos" else "${fmtNum(rsrp, 0)} dBm",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontHeaderSubtitle
                    )
                    Text(
                        text = " · ",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontHeaderSubtitle
                    )
                    Text(
                        text = if (noReading) "—" else quality.first,
                        color = if (noReading) SecondaryText else quality.second,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontHeaderSubtitle
                    )
                }
                Text(
                    text = if (busy) "Cambiando datos móviles…"
                    else if (dataOn) "Datos móviles activados"
                    else "Datos móviles desactivados",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontHeaderSubtitle
                )
            }
        }
    }
}

/**
 * Las 4 barras de cobertura (SVG 24×24 de la vista): rects en
 * x 2,4 / 8 / 13,6 / 19,2, ancho 3,4, radio 1,1, alturas 5 / 9 /
 * 13 / 17 con base en y = 20. Las encendidas van en el color de la
 * calidad; las apagadas, en blanco 14 % (16 % con los datos
 * apagados). Apagados, una diagonal roja de (3, 21) a (21, 3).
 */
@Composable
private fun CoverageBars(
    lit: Int,
    color: Color,
    dataOn: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(26.dp)) {
        val s = size.width / 24f
        val xs = listOf(2.4f, 8f, 13.6f, 19.2f)
        val hs = listOf(5f, 9f, 13f, 17f)
        xs.forEachIndexed { i, x ->
            drawRoundRect(
                color = if (dataOn && i < lit) color
                else White.copy(alpha = if (dataOn) 0.14f else 0.16f),
                topLeft = Offset(x * s, (20f - hs[i]) * s),
                size = Size(3.4f * s, hs[i] * s),
                cornerRadius = CornerRadius(1.1f * s, 1.1f * s)
            )
        }
        if (!dataOn) {
            drawLine(
                color = Red,
                start = Offset(3f * s, 21f * s),
                end = Offset(21f * s, 3f * s),
                strokeWidth = 2f * s,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Baldosa con icono, como la del hero y las tarjetas de Red.
 * Por defecto 36 px con glifo de 19 px (§3); las tarjetas
 * compactas de Inicio usan 40 px (Consumo) o 36 px (Dispositivos,
 * achique del 2026-11-30) con su radio y glifo propios.
 */
@Composable
private fun CardTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    size: Dp = IconTileSize,
    iconSize: Dp = IconTileIconSize,
    corner: Dp = 11.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .glassSurface(RoundedCornerShape(corner))
            .border(BorderWidth, GlassBorder, RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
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
                // A-04 (auditoría 360°): si la lectura falla, el
                // límite pasa a desconocido: antes se conservaba el
                // plan viejo y la barra lo mostraba como vigente
                // junto al error, y sin plan previo la tarjeta decía
                // a la vez «Sin límite configurado» y «No se pudo
                // leer el plan de datos del módem.».
                .onFailure { plan = null; planError = true }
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
        (monthTotal.toDouble() / limit.toDouble() * 100).roundToInt()
    } else {
        null
    }
    // `plan` es una propiedad delegada (by remember): el smart cast
    // tras `plan != null` no funciona y hay que copiarla a un val local.
    val currentPlan = plan
    val overThreshold = pct != null && currentPlan != null && pct >= currentPlan.threshold

    CrystalCard(
        modifier = modifier,
        radius = FieldRadius,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardTile(ViewIcons.PieChart, size = 40.dp, iconSize = 19.dp, corner = 14.dp)
                Text(
                    text = "Consumo de datos",
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = FontSectionTitle,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Este mes".uppercase(),
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = FontLabel,
                    letterSpacing = LabelTracking
                )
                Spacer(Modifier.height(2.dp))
                MonthFigure(monthTotal)
            }
            Spacer(Modifier.height(9.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                UsageValue("Bajada".uppercase(), monthDl, Modifier.weight(1f))
                UsageValue("Subida".uppercase(), monthUl, Modifier.weight(1f))
                UsageValue("Total".uppercase(), total, Modifier.weight(1f))
            }
            Spacer(Modifier.height(9.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
                            fontFamily = Inter,
                            fontWeight = if (overThreshold) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = FontBody,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                    monthTotal != null && monthTotal > 0 -> {
                        SplitBar(
                            dlFraction = (monthDl ?: 0L).toFloat() / monthTotal.toFloat(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            // A-04: con error de lectura el límite es
                            // desconocido, no «sin límite»: el consumo
                            // del mes (real) se sigue mostrando.
                            text = if (planError) "Límite no disponible"
                            else "Sin límite configurado",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontBody,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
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
            Spacer(Modifier.height(10.dp))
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
                    style = ButtonStyle.Primary,
                    icon = AppIcons.DataUsage,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showStats) {
        CrystalSheet(onDismiss = { showStats = false }) {
            SheetCard {
                SheetTitle("Estadísticas")
                Spacer(Modifier.height(SpaceXS))
                Text(
                    text = "Contadores de datos del router.",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontSubtitle
                )
                Spacer(Modifier.height(6.dp))
                KvRow("Total acumulado", fmtBytes(total), mono = true)
                KvRow("Este mes", fmtBytes(monthTotal), mono = true)
                KvRow("Bajada este mes", fmtBytes(monthDl), mono = true)
                KvRow("Subida este mes", fmtBytes(monthUl), mono = true)
                KvRow("Tiempo conectado", fmtSeconds(snap?.connectTime))
                KvRow("Velocidad de bajada", fmtRate(snap?.dlRate))
                KvRow("Velocidad de subida", fmtRate(snap?.ulRate))
                KvRow(
                    "Día de inicio",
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
                    style = ButtonStyle.Primary,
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

/**
 * Cifra del mes de la vista (27 px, peso 600) con su unidad en
 * 13 px / blanco 65 % («9,5 GB», como en la vista viva §9).
 */
@Composable
private fun MonthFigure(monthTotal: Long?) {
    val text = fmtBytes(monthTotal)
    if (text == "—") {
        Text(
            text = "—",
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 27.sp
        )
        return
    }
    val parts = text.split(" ")
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = parts[0],
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 27.sp
        )
        if (parts.size > 1) {
            Text(
                text = " ${parts[1]}",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}

/** Una columna de volumen (etiqueta + valor, centrada, como la vista §9). */
@Composable
private fun UsageValue(label: String, bytes: Long?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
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
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = FontButton,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}

/** Barra de progreso lineal (12 dp), con la animación de la vista. */
@Composable
private fun UsageBar(
    fraction: Float,
    color: Color,
    barHeight: Dp = BarHeightLarge,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = motionSpec(BarMs, EaseToken, reduced),
        label = "usageBar"
    )
    Box(
        modifier = modifier
            .height(barHeight)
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
        initialLimit % mb == 0L -> (initialLimit / mb).toString()
        else -> (initialLimit.toDouble() / mb).toString()
            .replace(".", ",").removeSuffix(",0")
    }
    var limitText by remember { mutableStateOf(initialValue) }
    var unit by remember { mutableStateOf(initialUnit) }
    var dayText by remember { mutableStateOf((plan?.startDay ?: 1).toString()) }
    var thresholdText by remember { mutableStateOf((plan?.threshold ?: 90).toString()) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    // A-03 (auditoría 360°): mismo patrón que la hoja APN (F5):
    // la hoja no se descarta mientras guarda, para no perder el
    // resultado ni el error; el guardado sigue su curso y avisa con
    // el toast al terminar.
    CrystalSheet(onDismiss = { if (!saving) onDismiss() }) {
        // P-F3 (auditoría 360°, coordinador): con el teclado abierto,
        // «Cancelar»/«Guardar» quedaban tapados (la hoja no tiene
        // scroll); mismo patrón que la hoja APN (M-D-05).
        SheetCard(modifier = Modifier.imePadding()) {
            SheetTitle("Límite de datos")
            Spacer(Modifier.height(SpaceXS))
            Text(
                text = "La barra de Inicio se tiñe de ámbar cuando el consumo del mes llega al umbral.",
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
                    onValueChange = {
                        limitText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }
                    },
                    hint = "Límite",
                    keyboardType = KeyboardType.Decimal,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                CrystalButton(
                    text = "Cancelar",
                    onClick = onDismiss,
                    // A-03: sin cancelar mientras guarda (igual que
                    // la hoja APN tras F5).
                    enabled = !saving,
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = if (saving) "Guardando…" else "Guardar",
                    onClick = {
                        val limit = limitText.replace(',', '.').toDoubleOrNull()
                        val day = dayText.toIntOrNull()
                        val threshold = thresholdText.toIntOrNull()
                        when {
                            limit == null || limit <= 0.0 -> error = "Escribe un límite mayor que cero."
                            day == null || day !in 1..31 -> error = "El día de inicio debe ser un número entero entre 1 y 31."
                            threshold == null || threshold !in 1..100 -> error = "El umbral debe ser un número entero entre 1 y 100."
                            else -> {
                                error = null
                                saving = true
                                val bytes = (limit * if (unit == "GB") gb else mb).toLong()
                                val newPlan = DataPlan(day, bytes, threshold)
                                scope.launch {
                                    runCatching { viewModel.setStartDate(newPlan) }
                                        .onSuccess { confirmed ->
                                            if (confirmed) {
                                                onSaved(newPlan)
                                            } else {
                                                saving = false
                                                toastHost.show("Límite enviado, sin confirmar")
                                            }
                                        }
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
                    modifier = Modifier.weight(1f)
                )
            }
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
    // Contador compartido (S-M11): SmsScreen publica cada cambio y
    // esta pastilla se actualiza sola, sin esperar a refreshTick.
    val unread by viewModel.smsUnread.collectAsState()

    fun loadCounts() {
        scope.launch {
            runCatching { viewModel.smsCount() }
                .onSuccess { viewModel.setSmsUnread(it.second) }
            // A-06 (auditoría 360°): en caso de fallo se conserva
            // el último valor, como hace el sondeo
            // (RouterRepository.pollLoop: «si la lectura falla se
            // conserva el último valor, nunca se oculta la pastilla
            // por un fallo transitorio»). Antes este camino ponía
            // null y la pastilla desaparecía al pulsar Actualizar
            // con el router momentáneamente inalcanzable.
        }
    }
    LaunchedEffect(refreshTick) { loadCounts() }

    // `unread` es una propiedad delegada: se copia a un val local
    // para que el smart cast funcione (como `plan` en DataUsageCard).
    val unreadCount = unread
    // La pastilla es HERMANA del botón, no hija: el botón se
    // recorta a su círculo (glassSurface y pressEffect hacen
    // clip) y la pastilla, alineada a la esquina superior
    // derecha, quedaba cortada por arriba. Fuera del clip se
    // dibuja entera y queda a caballo del borde, como la
    // referencia. El Box exterior no recorta y el orden de
    // dibujo pone la pastilla encima del botón.
    Box(
        modifier = modifier.size(ButtonHeight),
        contentAlignment = Alignment.Center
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
                    onClick = onNavigateToSms
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ViewIcons.MessageCircle,
                contentDescription = "Mensajes SMS",
                modifier = Modifier.size(20.dp),
                tint = White
            )
        }
        if (unreadCount != null && unreadCount > 0) {
            // Pastilla de la vista (H-M7, HTML :1006-1015): mín.
            // 22×22 dp, 11 px/800, degradado esmeralda 135°,
            // borde 2 px negro, sombra esmeralda. Forma de
            // cápsula al 50 %: círculo perfecto con 1 dígito
            // (22×22) y pastilla equilibrada con 2 o más
            // dígitos, sin ovalar (CircleShape sobre un
            // rectángulo dibuja una elipse). El número va tal
            // cual, sin topar en «9+». Sin font padding para
            // que el dígito quede centrado de verdad en
            // vertical. Al pulsar abre la bandeja como el botón.
            val badgeShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    // A caballo del borde: el centro queda a
                    // 0,88 del radio del botón, como la
                    // referencia (sin esto quedaría más dentro).
                    .offset(x = 2.dp, y = (-2).dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = badgeShape,
                        spotColor = Emerald.copy(alpha = 0.45f),
                        ambientColor = Emerald.copy(alpha = 0.45f)
                    )
                    .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Emerald, EmeraldDark),
                            start = Offset.Zero,
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        ),
                        badgeShape
                    )
                    .border(2.dp, Color.Black, badgeShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onNavigateToSms
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = unreadCount.toString(),
                    color = PillDarkText,
                    fontFamily = Inter,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = FontChipSmall,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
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
    // B-F02 (auditoría integral): las MAC con un bloqueo en curso
    // son un CONJUNTO, no una sola variable. Antes `busyMac` era
    // un `String?`: un segundo bloqueo sustituía al primero y la
    // primera fila perdía su spinner mientras seguía en curso.
    // Ahora cada fila muestra su propio spinner y no se puede
    // lanzar otro bloqueo sobre una MAC ya en curso (el toggle
    // queda deshabilitado en `busy` y `onConfirm` lo vuelve a
    // comprobar).
    var busyMacs by remember { mutableStateOf<Set<String>>(emptySet()) }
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
    // Solo equipos conectados y el botón de bloquear (2026-11-30):
    // sin consumo por equipo (el módem no lo entrega) ni total del
    // mes en la línea de cabecera.
    val connectedCount = currentDevices?.count { !it.blocked } ?: 0
    val blockedCount = currentDevices?.count { it.blocked } ?: 0
    val countLine = if (currentDevices == null) {
        null
    } else if (blockedCount > 0) {
        "$connectedCount ${if (connectedCount == 1) "conectado" else "conectados"} · " +
            "$blockedCount ${if (blockedCount == 1) "bloqueado" else "bloqueados"}"
    } else {
        "$connectedCount ${if (connectedCount == 1) "conectado" else "conectados"}"
    }

    CrystalCard(
        modifier = modifier,
        // Achique del 2026-11-30: un paso más pequeña y uniforme —
        // relleno 10×8 px, baldosa de cabecera de 32 px y título de
        // 13,5 px; mismo ritmo en todas las filas (ver DeviceRow).
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardTile(
                    ViewIcons.MonitorSmartphone,
                    size = 32.dp,
                    iconSize = 15.dp,
                    corner = 11.dp
                )
                Text(
                    text = "Dispositivos conectados",
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = FontHeaderSubtitle,
                    modifier = Modifier.padding(start = SpaceXS)
                )
            }
            if (countLine != null) {
                Text(
                    text = countLine,
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    textAlign = TextAlign.Center
                )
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
                    currentDevices.forEachIndexed { index, device ->
                        if (index > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(DividerHeight)
                                    .background(White.copy(alpha = 0.06f))
                            )
                        }
                        DeviceRow(
                            device = device,
                            isDemo = isDemo,
                            busy = device.mac in busyMacs,
                            onToggleBlock = { confirmTarget = device },
                            modifier = Modifier.padding(
                                top = if (index == 0) 2.dp else 5.dp,
                                bottom = if (index == currentDevices.lastIndex) 0.dp else 5.dp
                            )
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
                "Desbloquear dispositivo"
            } else {
                "Bloquear dispositivo"
            },
            message = if (target.blocked) {
                "«${target.name}» volverá a tener conexión a internet."
            } else {
                "«${target.name}» se quedará sin conexión a internet hasta que lo desbloquees."
            },
            confirmText = if (target.blocked) "Desbloquear" else "Bloquear",
            confirmDanger = !target.blocked,
            onConfirm = {
                confirmTarget = null
                // B-F02: no lanzar otro bloqueo sobre una MAC ya en
                // curso (el toggle ya lo impide al estar `busy`,
                // pero el diálogo podría haberse abierto antes).
                if (target.mac !in busyMacs) {
                    busyMacs = busyMacs + target.mac
                    scope.launch {
                        runCatching { viewModel.setDeviceBlocked(target, !target.blocked) }
                            .onSuccess { ok ->
                                if (ok) {
                                    toastHost.show(
                                        if (target.blocked) {
                                            "${target.name} desbloqueado"
                                        } else {
                                            "${target.name} bloqueado · sin conexión"
                                        }
                                    )
                                    loadDevices()
                                } else {
                                    toastHost.show("No se pudo aplicar el bloqueo")
                                }
                            }
                            .onFailure { toastHost.show("No se pudo aplicar el bloqueo") }
                        busyMacs = busyMacs - target.mac
                    }
                }
            },
            onDismiss = { confirmTarget = null }
        )
    }
}

/**
 * Una fila de la tarjeta de dispositivos (2026-11-30): solo nombre,
 * IP y el toggle de bloquear. Icono 26 px por tipo de equipo, nombre
 * 12,5 px, meta 11 px (IP; en DEMO el S21+ es «Este teléfono ·
 * IP»), toggle cápsula `BlockToggle` de 36 dp de alto y 96 dp de
 * ancho (ver su KDoc en ui/components/BlockToggle.kt). Bloqueado:
 * nombre y meta atenuados, meta en rojo («Bloqueado · sin
 * conexión») y cápsula verde con candado abierto.
 */
@Composable
private fun DeviceRow(
    device: ConnectedDevice,
    isDemo: Boolean,
    busy: Boolean,
    onToggleBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .glassSurface(RoundedCornerShape(8.dp))
                    .border(BorderWidth, GlassBorder, RoundedCornerShape(8.dp))
                    .graphicsLayer {
                        alpha = if (device.blocked) 0.45f else 1f
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = deviceIcon(device.name),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Emerald
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    color = if (device.blocked) SecondaryText else White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (device.blocked) {
                        "Bloqueado · sin conexión"
                    } else if (isDemo && device.name == "Galaxy S21+") {
                        "Este teléfono · ${device.ip}"
                    } else {
                        device.ip
                    },
                    color = if (device.blocked) Red else SecondaryText,
                    fontFamily = Inter,
                    fontWeight = if (device.blocked) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = FontChipSmall
                )
            }
            BlockToggle(
                blocked = device.blocked,
                busy = busy,
                onClick = onToggleBlock
            )
        }
    }
}

/** Glifo de la vista por tipo de equipo (por el nombre que da el módem). */
private fun deviceIcon(name: String): androidx.compose.ui.graphics.vector.ImageVector {
    val lower = name.lowercase()
    return when {
        "tv" in lower || "tele" in lower -> ViewIcons.Tv
        "tablet" in lower || "ipad" in lower -> ViewIcons.Tablet
        "portátil" in lower || "portatil" in lower || "laptop" in lower ||
            "pc" in lower -> ViewIcons.Laptop
        else -> ViewIcons.Phone
    }
}
