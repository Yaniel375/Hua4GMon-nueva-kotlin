package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.yaniel375.hua4gmonnueva.R

/**
 * Inter, la única familia tipográfica de la app. Los 4 pesos se
 * copiaron de assets/fonts/ de la app Python (todos se usan).
 */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

/** Tamaños del pliego (sp). */
val FontTitle = 28.sp
val FontHero = 48.sp
val FontValue = 30.sp
val FontUnit = 14.sp
val FontLabel = 12.sp
val FontBody = 14.sp
val FontChip = 13.sp
val FontSubtitle = 13.sp
val FontStatus = 13.sp

/** Tamaños que en la app Python estaban escritos a mano por pantalla. */
val FontField = 16.sp
val FontBandName = 21.sp
val FontMetricHome = 18.sp
val FontConnBw = 24.sp
val FontHealthPct = 22.sp
val FontBandValue = 32.sp

/** Espaciado de letra de las etiquetas pequeñas en MAYÚSCULAS (0,06 em). */
val LabelTracking = 0.06.em
