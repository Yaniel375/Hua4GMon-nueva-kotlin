package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Espaciados y alturas (dp): una sola escala para toda la app.
 * Referencia: DISENO-Vista-interactiva-Hua4GMon-nueva.md (v32),
 * escala 1:1 en dp, sin zoom.
 *
 * Ojo: SpaceS (16 dp) NO es el margen lateral: CrystalCard y
 * CellScreen lo usan como relleno de tarjeta (16 dp) y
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
val MenuRowHeight = 84.dp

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

/** Desenfoque del cristal (dp), igual que en la app Python. */
val BlurRadius = 28.dp

/** Tamaño estándar de icono Material (24 dp) y grosor de borde (1 dp). */
val IconSize = 24.dp
val HeroIconSize = 32.dp
val BorderWidth = 1.dp

/** Baldosa de icono: 36 dp con glifo de 19 dp. */
val IconTileSize = 36.dp
val IconTileIconSize = 19.dp

/** Ancho fijo de la etiqueta en las filas «etiqueta: valor». */
val KvLabelWidth = 132.dp

/** Anillo de salud de Señal (etapa anterior, 104 dp). */
val HealthRingSize = 104.dp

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

/** Mini-tarjeta de métrica de Señal. */
val MetricCardHeight = 124.dp

/** Gráfico de señal. */
val GraphHeight = 180.dp

/** Píldora de tecnología (5G NSA / 4G LTE) de la cabecera de Señal. */
val TechPillWidth = 76.dp
val TechPillHeight = 30.dp

/** Botones con ancho fijo. */
val BackButtonWidth = 120.dp
val FindButtonWidth = 96.dp

/** Resplandor radial detrás de las tarjetas (halo). */
val GlowSize = 440.dp
val GlowTopOffset = (-430).dp

/** Pastilla DEMO (banner ámbar): mínimo 44 dp de alto, punto 9 dp. */
val DemoPillHeight = 44.dp
val DemoPillRadius = 14.dp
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

/** Grosor de trazo del anillo de salud y de las líneas del gráfico. */
val HealthRingStroke = 10.dp
val GraphLineWidth = 2.dp

/** Altura por defecto de las píldoras e inset del interruptor. */
val PillHeight = 32.dp
val ToggleKnobInset = 3.dp
