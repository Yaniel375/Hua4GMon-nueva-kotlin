package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Tokens de color del diseño «negro cristalino».
 * Traducidos de ui/theme.py de la app Python. Aquí no hay alias
 * duplicados (GREEN = MINT) ni dos ámbares: cada color tiene un
 * solo nombre y un solo valor.
 */
val Black = Color(0xFF000000)
val Mint = Color(0xFF34F5A5)
val MintDark = Color(0xFF1FBF86)
val Lavender = Color(0xFFB9A7FF)
val PinkLavender = Color(0xFFE8BFE8)
val White = Color(0xFFFFFFFF)

/** Único color de texto secundario en toda la app. */
val SecondaryText = Color(0xFF99A0A5)

val Amber = Color(0xFFFFB020)
val Red = Color(0xFFE04F4F)

/** Calidad de señal (el núcleo decide el nivel; la UI solo asigna el color). */
val QualityExcellent = Mint
val QualityGood = Color(0xFFD4F26B)
val QualityFair = Color(0xFFFFB86B)
val QualityBad = Color(0xFFFF6B6B)

/** Cristal: degradado blanco 9 % → 3,5 %, borde blanco 15 %. */
val GlassTopAlpha = 0.09f
val GlassBottomAlpha = 0.035f
val GlassBorderAlpha = 0.15f
val GlassShineAlpha = 0.17f

/** Acentos translúcidos (botón activo, chip activo). */
val MintGlassAlpha = 0.30f
val MintBorderAlpha = 0.50f
val MintActiveAlpha = 0.24f
val LavenderGlassAlpha = 0.30f
val LavenderBorderAlpha = 0.50f
val AmberGlassAlpha = 0.14f
val AmberBorderAlpha = 0.45f

/** Pista del interruptor apagado (gris iOS) y del anillo de salud. */
val SwitchOff = Color(0xFF3A3A3C)
val RingTrackAlpha = 0.08f
val RingHaloAlpha = 0.20f
val GraphBgAlpha = 0.04f
val GridLineAlpha = 0.08f

/** Alfa del resplandor (halo) detrás de las tarjetas. */
val GlowAlpha = 0.14f

/** Fondo de las ventanas emergentes (cristal oscuro). */
val DialogBackground = Color(0xFF121212)
