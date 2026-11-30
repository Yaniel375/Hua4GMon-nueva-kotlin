package io.github.yaniel375.hua4gmonnueva.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.RouterConfig
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.Pill
import io.github.yaniel375.hua4gmonnueva.ui.components.PillAccent
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.fmtG
import io.github.yaniel375.hua4gmonnueva.ui.fmtNum
import io.github.yaniel375.hua4gmonnueva.ui.fmtVal
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.ratLabelEs
import io.github.yaniel375.hua4gmonnueva.ui.theme.BarHeightLarge
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.Cyan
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
import io.github.yaniel375.hua4gmonnueva.ui.theme.PillShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.RingTrackAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.totalBandwidth
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Inicio, como la vista interactiva v32 (Inicio vivo, verificado
 * contra el artefacto): cabecera «Hua4GMon» con botón circular de
 * actualizar, hero «Estado de fijación», tarjeta Conexión y
 * tarjeta Banda. Sin cuadrícula 2×2, sin anillo y sin tarjeta
 * Velocidad (viven en Señal); sin chips VoLTE/VoWiFi (el núcleo
 * no entrega ese dato y no se inventa); las filas clave-valor
 * viven en Información → Estación.
 *
 * El giro del botón de actualizar al pulsar es animación (Etapa 3).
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
    fixedCell: Pair<Int, Int>? = null
) {
    val snap by viewModel.snapshot.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var config by remember { mutableStateOf<RouterConfig?>(null) }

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

    val (bwText, bwFraction) = snap?.let { totalBandwidth(it) } ?: ("—" to 0f)
    val carrierCount = snap?.let {
        if (it.lteCarriers.isNotEmpty()) it.lteCarriers.size
        else if (it.bandLabel != "-") 1 else 0
    } ?: 0
    val connSubtitle = snap?.let {
        "${fmtVal(it.operator)} · ${ratLabelEs(it.rat)}, $carrierCount " +
            if (carrierCount == 1) "portadora" else "portadoras"
    } ?: "—"
    val bandBw = snap?.lteCarriers?.firstOrNull()?.bandwidth?.let { "${fmtG(it)} MHz" }
        ?: snap?.dlBandwidth?.ifEmpty { "—" } ?: "—"
    val bandTitle = snap?.let {
        if (it.bandLabel == "-") "—" else "${it.bandLabel} ${fmtG(it.freqMhz)}"
    } ?: "—"
    val bandDetail = snap?.let {
        "${ratLabelEs(it.rat)} · EARFCN ${it.earfcn ?: "—"} · PCI ${it.pci ?: "—"} · $bandBw"
    } ?: "— · EARFCN — · PCI — · —"
    val rsrpChip = snap?.rsrp?.let { "${fmtNum(it)} dBm" } ?: "—"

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
                // Botón circular de actualizar (el giro es Etapa 3).
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .glassSurface(CircleShape)
                        .border(BorderWidth, GlassBorder, CircleShape)
                        .clickable {
                            loadConfig()
                            Toast.makeText(context, "Datos actualizados", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Refresh,
                        contentDescription = "Actualizar",
                        modifier = Modifier.size(20.dp),
                        tint = White
                    )
                }
            }
        }
    ) {
        // Hero: estado de fijación.
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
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
        // Tarjeta Conexión.
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(IconTileSize)
                            .clip(RoundedCornerShape(11.dp))
                            .glassSurface(RoundedCornerShape(11.dp))
                            .border(BorderWidth, GlassBorder, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Signal,
                            contentDescription = null,
                            modifier = Modifier.size(IconTileIconSize),
                            tint = Emerald
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = SpaceXS)
                    ) {
                        Text(
                            text = "Conexión",
                            color = White,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = FontSectionTitle
                        )
                        Text(
                            text = connSubtitle,
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontSubtitle
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = bwText,
                            color = White,
                            fontFamily = Inter,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = FontConnBw
                        )
                        Text(
                            text = "Ancho total",
                            color = SecondaryText,
                            fontFamily = Inter,
                            fontSize = FontLabel
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXXS)) {
                    SegmentedBar(fraction = bwFraction, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "0",
                            color = SecondaryText,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "20 MHz",
                            color = SecondaryText,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricTriple("RSRP", fmtNum(snap?.rsrp), "dBm", Modifier.weight(1f))
                    MetricTriple("RSRQ", fmtNum(snap?.rsrq), "dB", Modifier.weight(1f))
                    MetricTriple("SINR", fmtNum(snap?.sinr), "dB", Modifier.weight(1f))
                }
            }
        }
        // Tarjeta Banda.
        CrystalCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(IconTileSize)
                            .clip(RoundedCornerShape(11.dp))
                            .glassSurface(RoundedCornerShape(11.dp))
                            .border(BorderWidth, GlassBorder, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.CellTower,
                            contentDescription = null,
                            modifier = Modifier.size(IconTileIconSize),
                            tint = Emerald
                        )
                    }
                    Text(
                        text = "Banda",
                        modifier = Modifier.padding(start = SpaceXS),
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = FontSectionTitle
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = bandTitle,
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    if (snap != null) {
                        Pill(
                            text = "Primaria",
                            accent = PillAccent.Mint,
                            height = 26.dp,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = SpaceXS)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Pill(
                        text = rsrpChip,
                        fontFamily = JetBrainsMono,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(start = SpaceXS)
                    )
                }
                Text(
                    text = bandDetail,
                    color = SecondaryText,
                    fontFamily = JetBrainsMono,
                    fontSize = FontSubtitle
                )
            }
        }
    }
}

/** Barra de ancho de banda segmentada (10 tramos de 2 MHz, 12 dp). */
@Composable
private fun SegmentedBar(fraction: Float, modifier: Modifier = Modifier) {
    val segments = 10
    val filled = (fraction.coerceIn(0f, 1f) * segments).roundToInt()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        repeat(segments) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(BarHeightLarge)
                    .clip(PillShape)
                    .background(
                        if (index < filled) Emerald
                        else Color.White.copy(alpha = RingTrackAlpha)
                    )
            )
        }
    }
}

/** Una columna de métrica de la tarjeta Conexión (etiqueta + valor mono). */
@Composable
private fun MetricTriple(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = SecondaryText,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = FontLabel,
            letterSpacing = LabelTracking
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                color = White,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
            Text(
                text = " $unit",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontLabel
            )
        }
    }
}
