package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Espaciados y alturas (dp): una sola escala para toda la app.
 * Referencia: DISENO-Vista-interactiva-Hua4GMon-nueva.md (v32),
 * escala 1:1 en dp, sin zoom.
 *
 * Ojo: SpaceS (16 dp) NO es el margen lateral: CrystalCard lo
 * usa como relleno de tarjeta (16 dp) y
 * ScreenScaffold lo usa además como separación entre bloques. El
 * margen lateral es SpaceScreenMargin (20 dp) y la separación entre
 * tarjetas es SpaceCardGap (12 dp); la Etapa 2 los cablea en
 * ScreenScaffold y en las pantallas.
 */
val SpaceXXS = 4.dp
val SpaceXS = 8.dp
val SpaceS = 16.dp
val SpaceM = 20.dp
val SpaceL = 24.dp

/** Margen lateral de todas las pantallas (20 dp). */
val SpaceScreenMargin = 20.dp

/** Separación entre tarjetas y entre elementos apilados (12 dp). */
val SpaceCardGap = 12.dp

/** Relleno de tarjeta (16 dp) y de tarjeta compacta/interior (12 dp). */
val CardPadding = 16.dp
val CardPaddingCompact = 12.dp

/** Alturas de botón (dp). */
val ButtonHeight = 48.dp
val ButtonHeightLarge = 52.dp

/** Barra inferior flotante en píldora: 68 dp de alto, a 22 dp del borde. */
val BottomBarHeight = 68.dp
val BottomBarOffset = 22.dp

/**
 * Respiro final del contenido con scroll y del pie (2026-11-30):
 * 12 dp. Antes eran 136 dp para «librar» la barra flotante, pero
 * eso solo fijaba dónde terminaba la última tarjeta: mientras se
 * desplazaba, todo el contenido viajaba por detrás de la barra
 * (el viewport llegaba hasta el borde inferior de la pantalla).
 * Ahora la zona de la barra la reserva el propio `ScreenScaffold`
 * (su Column exterior termina por encima de la barra + insets), así
 * que aquí solo queda el hueco normal de final de contenido.
 */
val ScreenBottomPadding = 12.dp

/** Desenfoque del cristal (dp), igual que en la app Python.
 * 2026-12-01: 28 → 36 dp, aprobado por el usuario en la vista
 * interactiva para que las letras de las tarjetas se lean mejor.
 * La barra inferior no usa este token (es opaca, sin desenfoque). */
val BlurRadius = 36.dp

/** Tamaño estándar de icono Material (24 dp) y grosor de borde (1 dp). */
val IconSize = 24.dp
val BorderWidth = 1.dp

/** Baldosa de icono: 36 dp con glifo de 19 dp. */
val IconTileSize = 36.dp
val IconTileIconSize = 19.dp

/** Instrumento de salud de Señal (vista v32, SVG 140×140). */
val HealthGaugeSize = 140.dp

/** Interruptor estilo iOS: 52×32 dp, pomo 24 dp, inset 3 dp. */
val ToggleWidth = 52.dp
val ToggleHeight = 32.dp
val ToggleKnobSize = 24.dp

/** Variante pequeña (filas de banda): 42×24 dp, pomo 18 dp, inset 2 dp. */
val ToggleSmallWidth = 42.dp
val ToggleSmallHeight = 24.dp
val ToggleSmallKnobSize = 18.dp
val ToggleSmallKnobInset = 2.dp

/** Variante diminuta (Red compacta, tanda 2): 38×22 dp, pomo 16 dp, inset 2 dp. */
val ToggleTinyWidth = 38.dp
val ToggleTinyHeight = 22.dp
val ToggleTinyKnobSize = 16.dp
val ToggleTinyKnobInset = 2.dp

/** Fila de banda estilo Apple. */
val BandRowHeight = 40.dp

/** Fila de banda compacta de Red (tanda 2, vista §12): 34 dp. */
val BandRowHeightCompact = 34.dp

/** Resplandor radial detrás de las tarjetas (halo). */
val GlowSize = 440.dp
val GlowTopOffset = (-430).dp

/** Pastilla DEMO (banner ámbar): mínimo 44 dp de alto, punto 9 dp. */
val DemoPillHeight = 44.dp
val DemoDotSize = 9.dp

/** Píldoras y filas. */
val PillPadding = 12.dp
val TabLabelGap = 6.dp
val KvRowHeight = 22.dp
val ButtonHeightSmall = 44.dp
val DividerHeight = 1.dp
val RowHighlightRadius = 12.dp

/** Barras de progreso. */
val BarHeightSmall = 6.dp
val BarHeightLarge = 12.dp

/** Altura por defecto de las píldoras e inset del interruptor. */
val PillHeight = 32.dp
val ToggleKnobInset = 3.dp

/**
 * Toggle cápsula Bloquear/Desbloquear (2026-12-02, `BlockToggle`):
 * mismo tamaño que el interruptor pequeño de las filas de banda
 * (`SmallToggleSwitch`, 2026-12-02): 42×24 dp, pomo 18 dp,
 * inset 2 dp, recorrido 18 dp (offset ON = inset + recorrido
 * = 20 dp, igual que `ToggleSwitch`, no ancho − pomo − inset).
 * Antes 80×30 dp (compacto) y 96×36 dp (original).
 */
val BlockToggleWidth = 42.dp
val BlockToggleHeight = 24.dp
val BlockToggleThumbSize = 18.dp
val BlockToggleThumbInset = 2.dp
val BlockToggleTravel = 18.dp

/**
 * Fila de opción con punto de radio (C-18, unificación Menú):
 * medidas de la vista `.radio-row` (B-00, B-06, B-07, B-16).
 */
val RadioDotSize = 22.dp
val RadioDotInner = 10.dp
val RadioBorderWidth = 2.dp
val RadioRowPaddingH = 14.dp
val RadioRowPaddingV = 12.dp

/** Elevación de tarjeta, fila de radio y hoja (vista: sombra 14 dp). */
val CardElevation = 14.dp

/** Altura máxima del contenido con scroll dentro de una hoja (escáner, mensajes). */
val SheetMaxHeight = 320.dp

/** Umbral de arrastre vertical para descartar una hoja (M-D-06). */
val DismissThreshold = 100.dp

/** Separación entre los segmentos del indicador de paso (Quick Setup). */
val StepSegmentGap = 6.dp

/** Baldosa de la cabecera interior de tarjeta de Información (B-11). */
val InfoTileRadius = 11.dp
val InfoTileGap = 10.dp

/** Muestra de color de la fila «Acento esmeralda» (hoja Tema). */
val ThemeSwatchSize = 26.dp
val ThemeSwatchRadius = 10.dp
