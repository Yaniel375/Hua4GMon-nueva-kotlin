package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Tokens de color del diseño «negro cristalino» (Fase 2, Etapa 1).
 * Referencia: DISENO-Vista-interactiva-Hua4GMon-nueva.md (v32).
 * Esmeralda es el único color de selección; el cian es solo detalle
 * de señal y gráficos. Sin lavanda, sin rosa y sin lima.
 */
val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)

/** Esmeralda: único color de selección de toda la app. */
val Emerald = Color(0xFF34F5A5)

/** Alias histórico de Emerald; usar Emerald en el código nuevo. */
@Deprecated("Usar Emerald", ReplaceWith("Emerald"))
val Mint = Emerald

/** Esmeralda oscuro (extremo oscuro de degradados esmeralda). */
val EmeraldDark = Color(0xFF1FBF86)

/** Texto oscuro sobre la píldora técnica esmeralda (`.tech-pill`
 * de la vista: #06281A). */
val PillDarkText = Color(0xFF06281A)

/** Texto claro sobre tinte esmeralda (botones `.btn.lav` de la vista). */
val MintText = Color(0xFFC9FFE7)

/** Texto del chip positivo (`.chip.pos` de la vista: #B9FFDD). */
val ChipPositiveText = Color(0xFFB9FFDD)

@Deprecated("Usar EmeraldDark", ReplaceWith("EmeraldDark"))
val MintDark = EmeraldDark

/** Cian: solo detalle de señal y gráficos, nunca selección. */
val Cyan = Color(0xFF22D3EE)

/** Único color de texto secundario en toda la app: blanco al 65 %
 * (`--txt-65` de la vista viva; antes #99A0A5, ligeramente más
 * azulado y oscuro). Todos sus usos van sobre negro/cristal oscuro
 * (subtítulos, apoyos, iconos inactivos de la barra, placeholders),
 * así que ninguno queda ilegible (G9). */
val SecondaryText = Color(0xA6FFFFFF)

/** Texto terciario: blanco al 45 %. */
val TertiaryText = Color(0x73FFFFFF)

val Amber = Color(0xFFFFB020)

/** Peligro / calidad mala. */
val Red = Color(0xFFFF6B6B)

/** Texto sobre fondo de peligro. */
val DangerText = Color(0xFFFFD7D7)

/** Borde del punto de radio sin elegir (blanco 35 %, C-18). */
val RadioUnselectedBorder = White.copy(alpha = 0.35f)

/**
 * Lavanda y rosa: eliminados del tema en Fase 2 (referencia v32).
 * Se conservan como constantes deprecadas porque CrystalButton,
 * Pill, SectionHeader, HomeScreen y SignalScreen todavía las usan;
 * la Etapa 2 retira esos usos y entonces se borran.
 */
@Deprecated("Eliminado del tema en Fase 2: no usar en código nuevo")
val Lavender = Color(0xFFB9A7FF)

@Deprecated("Eliminado del tema en Fase 2: no usar en código nuevo")
val PinkLavender = Color(0xFFE8BFE8)

/** Calidad de señal (el núcleo decide el nivel; la UI solo asigna el color). */
val QualityExcellent = Emerald
val QualityGood = Cyan
val QualityFair = Color(0xFFFFB86B)
val QualityPoor = Color(0xFFFF8A3D)
val QualityBad = Red

/**
 * Cristal: degradado gris de 3 paradas (referencia v32 §2 y §5)
 * con leve tinte radial esmeralda en la esquina superior.
 */
val GlassTop = Color(0xB8171D21) // rgba(23, 29, 33, .72)
val GlassMid = Color(0x8C0A0D10) // rgba(10, 13, 16, .55)
val GlassBottom = Color(0x9E0F1317) // rgba(15, 19, 23, .62)
val GlassBorder = Color(0x2ECDD6E3) // rgba(205, 214, 227, .18)
val GlassTopShine = Color(0x3DE8EEF6) // rgba(232, 238, 246, .24)
val GlassShadow = Color(0x80000000) // negro .50
val GlassEmeraldTint = Color(0x0D34F5A5) // esmeralda .05

/**
 * Tinte del hero de Inicio según los datos móviles (tanda 2, vista
 * §9): verde esmeralda con los datos activos, rojo con los datos
 * desactivados, con el mismo acabado cristalino. Los valores son los
 * de `.hero-card.data-on` / `.hero-card.data-off` de la vista viva.
 */
val HeroGreenRadial = Color(0x2B34F5A5) // rgba(52, 245, 165, .17)
val HeroGreenTop = Color(0xC713211B) // rgba(19, 33, 27, .78)
val HeroGreenMid = Color(0x99090F0C) // rgba(9, 15, 12, .60)
val HeroGreenBottom = Color(0xAD0C1511) // rgba(12, 21, 17, .68)
val HeroGreenBorder = Color(0x6634F5A5) // rgba(52, 245, 165, .40)
val HeroRedRadial = Color(0x2BFF6B6B) // rgba(255, 107, 107, .17)
val HeroRedTop = Color(0xC7231515) // rgba(35, 21, 21, .78)
val HeroRedMid = Color(0x990F0909) // rgba(15, 9, 9, .60)
val HeroRedBottom = Color(0xAD150D0D) // rgba(21, 13, 13, .68)
val HeroRedBorder = Color(0x66FF6B6B) // rgba(255, 107, 107, .40)

/**
 * Alfas del cristal blanco anterior: sustituidos en Fase 2 por los
 * tokens GlassTop/GlassMid/GlassBottom/GlassBorder/GlassTopShine.
 * Se conservan deprecados porque CrystalCard, PillBottomBar, Pill y
 * CrystalTextField todavía los usan; la Etapa 2 los migra al
 * degradado gris y entonces se borran.
 */
@Deprecated("Sustituido en Fase 2 por GlassTop/GlassMid/GlassBottom")
val GlassTopAlpha = 0.09f

@Deprecated("Sustituido en Fase 2 por GlassTop/GlassMid/GlassBottom")
val GlassBottomAlpha = 0.035f

@Deprecated("Sustituido en Fase 2 por GlassBorder")
val GlassBorderAlpha = 0.15f

@Deprecated("Sustituido en Fase 2 por GlassTopShine")
val GlassShineAlpha = 0.17f

/** Acentos translúcidos (botón activo, chip activo). */
val MintGlassAlpha = 0.30f
val MintBorderAlpha = 0.50f
val MintActiveAlpha = 0.24f

@Deprecated("Lavanda eliminada del tema en Fase 2")
val LavenderGlassAlpha = 0.30f

@Deprecated("Lavanda eliminada del tema en Fase 2")
val LavenderBorderAlpha = 0.50f

val AmberGlassAlpha = 0.14f
val AmberBorderAlpha = 0.45f

/** Alfa del velo negro de las hojas (72 %, Dialogs.kt). */
val ScrimAlpha = 0.72f

/** Pista del interruptor apagado (gris iOS) y del anillo de salud. */
val SwitchOff = Color(0xFF3A3A3C)
val RingTrackAlpha = 0.08f
val RingHaloAlpha = 0.20f
val GraphBgAlpha = 0.04f
val GridLineAlpha = 0.06f // Separador entre filas de banda (vista: 1 px blanco 6 %).

/** Alfa del resplandor (halo) detrás de las tarjetas. */
val GlowAlpha = 0.14f

/** Gris-lavanda del halo `.glow-lav` de la vista (148, 163, 184). */
val GlowLavender = Color(0xFF94A3B8)

/** Fondo de las ventanas emergentes (cristal oscuro). */
val DialogBackground = Color(0xFF121212)

/**
 * Fondo de la barra inferior (2026-11-30): negro verdoso OPACO
 * (10, 15, 13). La barra llevaba el cristal gris translúcido de
 * las tarjetas (`GlassTop/Mid/Bottom`, alfas .55–.72) y el contenido
 * se veía a través de ella; con fondo opaco nada pasa por detrás.
 */
val BarSurface = Color(0xFF0A0F0D)

/**
 * Superficies de las hojas y diálogos (2026-11-30): negro verdoso
 * OPACO al 100 %. Las hojas llevaban el cristal translúcido de las
 * tarjetas y el contenido de la pantalla se veía a través de ellas;
 * con estas superficies nada pasa por detrás. Valores pedidos por
 * el usuario: principal #0B100E, secundaria #101915, borde #293A32.
 */
val SheetSurface = Color(0xFF0B100E)
val SheetSurfaceSecondary = Color(0xFF101915)
val SheetBorder = Color(0xFF293A32)

/** Texto secundario dentro de las hojas (gris claro verdoso). */
val SheetSecondaryText = Color(0xFFA7B2AB)

/** Fondo de los campos de Conexión: `rgba(178,188,203,.07)` (vista viva, CSS :770-777). */
val ConnectionFieldBackground = Color(0x12B2BCCB)
