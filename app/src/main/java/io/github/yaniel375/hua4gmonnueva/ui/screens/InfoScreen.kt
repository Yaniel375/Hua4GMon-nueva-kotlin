package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.data.DeviceInfo
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.KvRow
import io.github.yaniel375.hua4gmonnueva.ui.components.Pill
import io.github.yaniel375.hua4gmonnueva.ui.components.PillAccent
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.glassSurface
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.fmtVal
import io.github.yaniel375.hua4gmonnueva.ui.navigation.AppIcons
import io.github.yaniel375.hua4gmonnueva.ui.ratLabelEs
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSectionTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileIconSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.IconTileSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Mint
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Información (vista viva v32, `#scr-info`): solo lectura, cabecera
 * «Información» + «Estación, SIM y dispositivo» + píldora de
 * tecnología, tarjeta Estación (7 filas) y tarjeta SIM y dispositivo
 * (6 filas).
 *
 * No están 5G NR, Mejores celdas ni Velocidades (viven al final de
 * Señal); tampoco hay botón de actualizar ni aviso DEMO en esta
 * pantalla (el banner DEMO solo existe en Señal). El MD §11
 * mencionaba filas de «frecuencia y banda» que no existen y quedó
 * corregido.
 *
 * Los datos son los de la sesión viva del router; nada se inventa
 * (sin dato → «—»). Roaming no lo entrega ninguna fuente del núcleo
 * (tampoco la app Python): siempre «—» hasta que exista el dato.
 * La modulación se formatea como en la app Python
 * (core/parsers.py `format_modulation`): «256QAM (MCS 27)». La
 * matriz MIMO del núcleo («2x2») se muestra con «×», como la vista.
 * RRC «1» es conectado y «0» inactivo (la app Python mostraba el
 * valor crudo). La píldora dice «LTE» como la vista (ratLabelEs
 * diría «4G LTE»).
 */

/** Modulación DL compacta, port de core/parsers.py `format_modulation`. */
private fun formatModulation(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val s = raw.trim()
    val pairs = Regex("""(\d+)@(QPSK|\w*QAM)""", RegexOption.IGNORE_CASE).findAll(s).toList()
    if (pairs.isNotEmpty()) {
        val mcs = pairs.map { it.groupValues[1].toInt() }.toSortedSet()
        val qam = pairs.map { it.groupValues[2].uppercase() }.distinct()
        return "${qam.joinToString(" + ")} (MCS ${mcs.joinToString("/")})"
    }
    val codes = Regex(""":\s*(\d+)""").findAll(s).map { it.groupValues[1].toInt() }.toSortedSet()
    if (codes.isNotEmpty()) return "MCS ${codes.joinToString("/")}"
    val n = Regex("""\d+""").find(s)?.value?.toIntOrNull()
    val mod = mcsToModulation(n)
    if (mod != null && n != null) return "$mod (MCS $n)"
    return null
}

/** Índice MCS → modulación, tabla 64QAM de bajada (3GPP TS 36.213). */
private fun mcsToModulation(n: Int?): String? {
    if (n == null || n < 0) return null
    return when {
        n <= 9 -> "QPSK"
        n <= 16 -> "16QAM"
        n <= 28 -> "64QAM"
        else -> null
    }
}

/** Estado RRC: «1» conectado, «0» inactivo; otro valor se muestra tal cual. */
private fun rrcLabel(rrc: String?): String = when (rrc?.trim()) {
    null, "" -> "—"
    "1" -> "Conectado"
    "0" -> "Inactivo"
    else -> rrc.trim()
}

/** Etiqueta de la píldora de tecnología: la vista dice «LTE». */
private fun techPillLabel(rat: String): String = when (rat) {
    "lte" -> "LTE"
    else -> ratLabelEs(rat)
}

@Composable
fun InfoScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean
) {
    val snap by viewModel.snapshot.collectAsState()
    val infoMap by viewModel.deviceInfo.collectAsState()
    val device = infoMap?.let { DeviceInfo.fromMap(it) }

    val techLabel = snap?.let { techPillLabel(it.rat) } ?: "—"
    val enbCid = if (snap?.enodeb != null && snap?.sector != null) {
        "${snap?.enodeb} : ${snap?.sector}"
    } else {
        "—"
    }
    val mimo = snap?.mimoMatrix?.takeIf { it.isNotEmpty() }?.replace("x", "×") ?: "—"
    val dlModulation = formatModulation(snap?.dlMcs) ?: fmtVal(snap?.dlMcs)

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = Mint,
        glowAlpha = GlowAlpha,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    ScreenTitle(text = "Información")
                    Text(
                        text = "Estación, SIM y dispositivo",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = FontHeaderSubtitle
                    )
                }
                Pill(
                    text = techLabel,
                    accent = PillAccent.Mint,
                    solid = true,
                    height = 40.dp,
                    fontSize = 14.sp
                )
            }
        }
    ) {
        // Estación (compacta, tanda 2, vista §11).
        CrystalCard(
            modifier = Modifier.fillMaxWidth().staggeredEnter(0),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
                CardHeader(
                    icon = AppIcons.CellTower,
                    title = "Estación",
                    tileSize = 32.dp,
                    iconSize = 16.dp,
                    titleSize = 14.sp
                )
                InfoRows(
                    listOf(
                        Triple("Operador", fmtVal(snap?.operator), false),
                        Triple("PLMN", fmtVal(snap?.plmn), true),
                        Triple("eNb : CID", enbCid, true),
                        Triple("CI", fmtVal(snap?.cellId), true),
                        Triple("TAC", fmtVal(snap?.tac), true),
                        Triple("PCI", fmtVal(snap?.pci), true),
                        Triple("EARFCN", fmtVal(snap?.earfcn), true)
                    )
                )
            }
        }
        // SIM y dispositivo (compacta, tanda 2, vista §11).
        CrystalCard(
            modifier = Modifier.fillMaxWidth().staggeredEnter(1),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceCardGap)) {
                CardHeader(
                    icon = AppIcons.SimCard,
                    title = "SIM y dispositivo",
                    tileSize = 32.dp,
                    iconSize = 16.dp,
                    titleSize = 14.sp
                )
                InfoRows(
                    listOf(
                        Triple("IMSI", fmtVal(device?.imsi), true),
                        Triple("Número", fmtVal(device?.msisdn), true),
                        Triple("Roaming", "—", false),
                        Triple("Modulación DL", dlModulation, false),
                        Triple("MIMO", mimo, false),
                        Triple("Estado RRC", rrcLabel(snap?.rrc), false)
                    )
                )
            }
        }
    }
}

/**
 * Cabecera interior de tarjeta (vista v32): baldosa de icono de
 * 36 dp + título de 15 sp en negrita. Igual que en Señal. La
 * variante compacta de Información (tanda 2, vista §11) usa
 * baldosa de 32 dp y título de 14 sp.
 */
@Composable
private fun CardHeader(
    icon: ImageVector,
    title: String,
    tileSize: Dp = IconTileSize,
    iconSize: Dp = IconTileIconSize,
    titleSize: TextUnit = FontSectionTitle
) {
    // Vista viva (build c3e6d443): toda la cabecera (baldosa + título)
    // queda centrada como grupo.
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(RoundedCornerShape(11.dp))
                .glassSurface(RoundedCornerShape(11.dp))
                .border(BorderWidth, GlassBorder, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = Emerald
            )
        }
        Text(
            text = title,
            color = White,
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = titleSize,
            modifier = Modifier.padding(start = SpaceXS)
        )
    }
}

/** Filas clave-valor con divisor blanco al 7 % entre filas (vista v32).
 * Compactas (tanda 2, vista §11): claves 13 px, valores 13,5 px
 * (mono 12,5 px) y 6 px de relleno vertical por fila. */
@Composable
private fun InfoRows(rows: List<Triple<String, String, Boolean>>) {
    Column {
        rows.forEachIndexed { index, (label, value, mono) ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.07f))
                )
            }
            KvRow(
                label = label,
                value = value,
                mono = mono,
                keySize = 13.sp,
                valueSize = if (mono) 12.5.sp else 13.5.sp,
                height = null,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
    }
}
