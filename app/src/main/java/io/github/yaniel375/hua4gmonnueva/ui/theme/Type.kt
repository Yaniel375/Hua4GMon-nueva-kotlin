package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.R

/**
 * Inter, la familia tipográfica de la interfaz (pesos 400–800).
 * JetBrains Mono solo para valores técnicos (EARFCN, frecuencias,
 * detalles de banda). Las 3 fuentes nuevas (inter_extrabold,
 * jetbrains_mono_regular, jetbrains_mono_semibold) las genera el
 * workflow de CI; no están versionadas en el repo.
 */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold)
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold)
)

/** Tamaños del pliego (sp). */
val FontTitle = 24.sp
val FontHero = 48.sp
val FontValue = 30.sp
val FontUnit = 14.sp
val FontLabel = 12.sp
val FontBody = 14.sp
val FontChip = 13.sp
val FontSubtitle = 13.sp
val FontStatus = 13.sp
val FontSectionTitle = 15.sp
val FontHeaderSubtitle = 13.5.sp

/** Texto de botón y de título de fila (14,5 sp, vista `.btn` / filas del Menú). */
val FontButton = 14.5.sp

/** Subtítulo de fila y pie (12,5 sp). */
val FontCaption = 12.5.sp

/** Chip pequeño «Beta» del Menú (11 sp). */
val FontChipSmall = 11.sp

/** Título de hoja (19 sp, `h3` de la referencia). */
val FontSheetTitle = 19.sp

/** Tamaños que en la app Python estaban escritos a mano por pantalla. */
val FontField = 16.sp
/**
 * Nombre de banda de las filas de Band Lock (46 dp, dos líneas):
 * 21 sp no cabe junto al subtítulo, así que la vista viva usa 15 sp.
 */
val FontBandName = 14.sp

/** Nombre de banda de las filas compactas de Red (tanda 2, vista §12): 13 sp. */
val FontBandNameCompact = 13.sp
val FontMetricHome = 18.sp
val FontConnBw = 24.sp
val FontHealthPct = 22.sp
val FontBandValue = 32.sp

/** Espaciado de letra de las etiquetas pequeñas en MAYÚSCULAS (0,06 em). */
val LabelTracking = 0.06.em
