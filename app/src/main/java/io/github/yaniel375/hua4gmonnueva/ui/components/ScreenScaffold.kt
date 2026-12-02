package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.BottomBarHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.BottomBarOffset
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowSize
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowTopOffset
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LabelTracking
import io.github.yaniel375.hua4gmonnueva.ui.theme.ScreenBottomPadding
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceL
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceScreenMargin
import io.github.yaniel375.hua4gmonnueva.ui.theme.White

/**
 * Título de pantalla (24 sp, blanco, negrita).
 *
 * A-V02 (auditoría integral): con `maxLines = 1` + elipsis. Sin
 * tope, con la fuente del sistema a ~1,15× el título más largo
 * («Configuración rápida») empujaba el botón Atrás y se recortaba
 * por el borde (Compose no envuelve un `Text` sin `maxLines`
 * dentro de un `Row` sin `weight`). Tamaño y peso intactos.
 */
@Composable
fun ScreenTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = White,
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = FontTitle,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/** Etiqueta pequeña en mayúsculas (etiquetas de campo, leyendas). */
@Composable
fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = SecondaryText,
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = FontLabel,
        letterSpacing = LabelTracking
    )
}

/** Texto de estado de una pantalla (líneas de error / aviso). */
@Composable
fun StatusText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontFamily = Inter,
        fontSize = FontBody
    )
}

/**
 * Estructura común de las 12 pantallas: fondo transparente (deja
 * pasar la imagen global de MainActivity), halo con desenfoque
 * real arriba, cabecera fija arriba y contenido con scroll
 * vertical debajo.
 *
 * La cabecera queda FUERA del área con scroll: en las pantallas
 * largas ya no se desplaza al hacer scroll (contrapartida
 * documentada: es la única forma limpia en Compose de centrar
 * solo el bloque de contenido sin centrar también la cabecera;
 * la vista pide «la cabecera queda arriba»).
 *
 * Solo las pantallas con `centerContent = true` (Inicio, Menú y
 * Conexión, que en la vista son flex-column con `.v-spacer`)
 * centran su bloque principal en vertical entre la cabecera y el
 * final; el resto (Señal, Información, Red, Bandas y SMS) va
 * arriba del todo. Por defecto `false`.
 *
 * `footer` (lo usa SMS para el campo de respuesta; el pie del
 * Menú se quitó en 5c48aa0) se renderiza en la Column exterior,
 * DEBAJO del área con scroll, con padding inferior
 * `ScreenBottomPadding`: es el `.app-footer` de la vista
 * (`margin-top: auto`), anclado abajo en vez de quedar justo
 * debajo de la última tarjeta (M-M13). Es nullable para que las
 * pantallas que no lo usan no pierdan área con scroll.
 *
 * `scrollState` (O-02, auditoría 360°): estado de desplazamiento
 * externo opcional. Si una pantalla lo pasa, es dueña del scroll y
 * puede desplazarlo (SMS lo usa para bajar al último mensaje al
 * abrir un hilo); si no, el andamio crea el suyo interno como
 * antes. La pantalla que lo pasa debe recordar uno por vista si
 * cambia de contenido (bandeja/hilo), para no heredar la posición
 * de la otra vista.
 *
 * Zona de la barra inferior (2026-11-30): la Column exterior
 * reserva abajo la altura de la barra (68 dp) + su distancia al
 * borde (22 dp) + un hueco de 12 dp, MÁS los insets de la barra de
 * navegación del sistema (`navigationBarsPadding`, área segura
 * inferior). Así el viewport con scroll TERMINA por encima de la
 * barra: ninguna tarjeta pasa por detrás de ella mientras se
 * desplaza (antes el viewport llegaba hasta el borde inferior y
 * solo el padding interior de 136 dp fijaba dónde terminaba la
 * última tarjeta en reposo). `reserveBarSpace = false` solo lo usa
 * Conexión, la única pantalla sin barra inferior.
 *
 * La pastilla DEMO va DENTRO del área con scroll, como primer
 * elemento antes del contenido, así que sigue desplazándose con
 * el contenido, como antes (salvo en las pantallas que no la
 * llevan en la vista: Información, `showDemoPill = false`).
 *
 * `imePadding` (C-A06, auditoría integral): solo lo pasan las
 * pantallas completas con campos de texto y botones abajo
 * (Conexión: host/usuario/contraseña + «Conectar»); el área con
 * scroll se encoge con el teclado abierto para que el botón no
 * quede tapado sin recorrido de scroll. Las hojas con campos ya
 * llevan su propio `imePadding` (PIN, APN, Límite de datos).
 *
 * El `footer` también lleva `imePadding` siempre: su único uso
 * es el campo de respuesta de SMS (con «Enviar» abajo), que
 * quedaba tapado por el teclado (O-08/P-C13).
 */
@Composable
fun ScreenScaffold(
    isDemo: Boolean,
    showDemoPill: Boolean = true,
    glowColor: Color? = null,
    glowAlpha: Float = 0f,
    centerContent: Boolean = false,
    reserveBarSpace: Boolean = true,
    imePadding: Boolean = false,
    scrollState: ScrollState? = null,
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.() -> Unit = {},
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        if (glowColor != null) {
            BlurGlow(
                color = glowColor,
                alpha = glowAlpha,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = GlowTopOffset)
                    .size(GlowSize)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(
                    start = SpaceScreenMargin,
                    end = SpaceScreenMargin,
                    top = SpaceL,
                    // Zona de la barra (68 + 22 dp) + hueco de 12 dp:
                    // el área con scroll termina por encima de la
                    // barra flotante; nada pasa por detrás de ella.
                    bottom = if (reserveBarSpace) {
                        BottomBarHeight + BottomBarOffset + SpaceCardGap
                    } else {
                        0.dp
                    }
                ),
            verticalArrangement = Arrangement.spacedBy(SpaceCardGap)
        ) {
            header()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(if (imePadding) Modifier.imePadding() else Modifier)
                    .verticalScroll(scrollState ?: rememberScrollState())
                    .padding(bottom = ScreenBottomPadding),
                verticalArrangement = Arrangement.spacedBy(
                    SpaceCardGap,
                    if (centerContent) Alignment.CenterVertically else Alignment.Top
                )
            ) {
                if (isDemo && showDemoPill) {
                    DemoPill(visible = true, modifier = Modifier.staggeredEnter(0))
                }
                content()
            }
            if (footer != null) {
                Column(
                    modifier = Modifier
                        .imePadding()
                        .padding(bottom = ScreenBottomPadding)
                ) {
                    footer()
                }
            }
        }
    }
}
