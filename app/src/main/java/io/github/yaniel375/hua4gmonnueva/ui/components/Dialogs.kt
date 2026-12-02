package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import io.github.yaniel375.hua4gmonnueva.ui.theme.BorderWidth
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CardElevation
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.DismissThreshold
import io.github.yaniel375.hua4gmonnueva.ui.theme.EaseToken
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontSheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.PopupRadius
import io.github.yaniel375.hua4gmonnueva.ui.theme.ScrimAlpha
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetMaxHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetSecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SheetSurface
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceM
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec
import kotlinx.coroutines.launch

/**
 * Las ventanas emergentes de la app, como hojas inferiores (.sheet)
 * de superficie OPACA (2026-11-30): antes llevaban el mismo cristal
 * translúcido que las tarjetas y el contenido de la pantalla se veía
 * a través de ellas. Ahora el panel es `SheetSurface` (#0B100E, 100 %
 * opaco) con borde fino `SheetBorder` y sombra de 14 dp; radio
 * 24 dp, márgenes laterales e inferior de 20 dp, velo negro 72 %,
 * botones a 48 dp, sin tirador (la referencia no lo muestra).
 *
 * La API de llamada es EXACTAMENTE la misma que la de los AlertDialog
 * anteriores (mismos parámetros): las pantallas no se tocan. El
 * comportamiento de descarte también se conserva: tocar el velo,
 * deslizar hacia abajo o pulsar atrás llama a `onDismiss`.
 *
 * Animación de entrada (Etapa 3, vista viva): el «pop» es entrada
 * desde 16 dp abajo + escala .98→1 en .34s con la curva del token,
 * más fundido de opacidad en .28s; el velo funde en .28s. Aplica a
 * todas las hojas de la app (Tema, Escáner, APN, detalle de SMS y
 * los ConfirmDialog/InfoDialog genéricos: Wi-Fi, APN, Quick Setup,
 * Menú — Restaurar —, Red y SMS; la ayuda de Conexión usa
 * InfoDialog). Al cerrar no hay animación de salida: la
 * vista oculta la hoja al instante (display:none).
 *
 * Es un Dialog propio y no ModalBottomSheet: el de Material 3
 * entra con un deslizamiento de toda la altura de la pantalla y no
 * permite el pop de 16 dp + escala .98 de la vista.
 */
@Composable
fun CrystalSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val reduced = LocalReducedMotion.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    // Velo independiente (2026-11-30): negro 72 % para atenuar el
    // contenido de detrás; el oscurecimiento NO depende de la
    // transparencia del panel, que es 100 % opaco.
    val scrimAlpha by animateFloatAsState(
        targetValue = if (visible) ScrimAlpha else 0f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "scrim"
    )
    val sheetAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "sheetAlpha"
    )
    val sheetScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.98f,
        animationSpec = motionSpec(SheetMs, EaseToken, reduced),
        label = "sheetScale"
    )
    val sheetOffset by animateFloatAsState(
        // 2026-12-01 (M-ANIM-02): 24 dp → 16 dp. Con 24 dp el borde
        // inferior cruzaba el borde de la ventana ~1-4 dp durante la
        // entrada (margen inferior 20 dp + escala .98). Con 16 dp
        // queda siempre por encima (16 − 20 = −4 dp) y se conserva
        // el gesto de «subir desde abajo» de la vista.
        targetValue = if (visible) 0f else 16f,
        animationSpec = motionSpec(SheetMs, EaseToken, reduced),
        label = "sheetOffset"
    )
    val dragOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dismissThreshold = with(density) { DismissThreshold.toPx() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        // Sin el velo propio del Dialog (dimAmount 0): el velo es
        // el Box negro de abajo, con su fundido animado.
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.setDimAmount(0f)
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = scrimAlpha))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDismiss() }
            )
            Box(
                Modifier
                    .graphicsLayer {
                        alpha = sheetAlpha
                        scaleX = sheetScale
                        scaleY = sheetScale
                        translationY = with(density) { sheetOffset.dp.toPx() } +
                            dragOffset.value
                    }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dragOffset.value > dismissThreshold) {
                                    onDismiss()
                                } else {
                                    scope.launch {
                                        // C-A07 (auditoría integral):
                                        // el muelle de retorno
                                        // ignoraba «reducir
                                        // movimiento»; con el ajuste
                                        // activo vuelve al instante,
                                        // como el resto de la hoja.
                                        if (reduced) {
                                            dragOffset.snapTo(0f)
                                        } else {
                                            dragOffset.animateTo(0f, spring())
                                        }
                                    }
                                }
                            },
                            onVerticalDrag = { _, dragAmount ->
                                scope.launch {
                                    dragOffset.snapTo(
                                        (dragOffset.value + dragAmount).coerceAtLeast(0f)
                                    )
                                }
                            }
                        )
                    }
            ) {
                content()
            }
        }
    }
}

/** Hoja de confirmación con botón «Atrás» a la izquierda. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    /** Confirmar en peligro (rojo): lo usa «Reiniciar el router» en Red. */
    confirmDanger: Boolean = false
) {
    CrystalSheet(onDismiss = onDismiss) {
        SheetCard {
            SheetTitle(title)
            Spacer(Modifier.height(SpaceXS))
            SheetMessage(message)
            Spacer(Modifier.height(SpaceS))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                CrystalButton(
                    text = "Atrás",
                    onClick = onDismiss,
                    height = ButtonHeight,
                    modifier = Modifier.weight(1f)
                )
                CrystalButton(
                    text = confirmText,
                    onClick = onConfirm,
                    style = if (confirmDanger) ButtonStyle.Danger else ButtonStyle.Primary,
                    height = ButtonHeight,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Hoja informativa (ayuda de Conexión). */
@Composable
fun InfoDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    confirmText: String = "Cerrar"
) {
    CrystalSheet(onDismiss = onDismiss) {
        SheetCard {
            SheetTitle(title)
            Spacer(Modifier.height(SpaceXS))
            SheetMessage(message)
            Spacer(Modifier.height(SpaceS))
            CrystalButton(
                text = confirmText,
                onClick = onDismiss,
                style = ButtonStyle.Primary,
                height = ButtonHeight,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Tarjeta de la hoja (2026-11-30): superficie OPACA `SheetSurface`
 * con borde fino `SheetBorder` y sombra suave de 14 dp; radio 24 dp,
 * márgenes 20 dp. Antes usaba el cristal translúcido de las tarjetas
 * (`glassSurface`) y la pantalla se veía a través de la hoja.
 * Pública para las hojas propias de cada pantalla (p. ej. la de
 * listas blancas en Red, que no es un diálogo genérico).
 */
@Composable
fun SheetCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = SpaceM, end = SpaceM, bottom = SpaceM)
            .shadow(CardElevation, RoundedCornerShape(PopupRadius))
            .background(SheetSurface, RoundedCornerShape(PopupRadius))
            .border(BorderWidth, SheetBorder, RoundedCornerShape(PopupRadius))
            .padding(SpaceM)
    ) {
        content()
    }
}

/**
 * Título de hoja (19 sp, negrita, como el `h3` de la referencia).
 * B-09: con tope de 3 líneas: un título largo (p. ej. «Eliminar
 * “perfil…”») envolvía sin límite y empujaba mensaje + botones.
 * El tope de altura de la tarjeta no se pone aquí: con el título
 * acotado y el mensaje ya acotado a `SheetMaxHeight`, la altura
 * total queda acotada por construcción.
 */
@Composable
fun SheetTitle(text: String) {
    Text(
        text = text,
        color = White,
        fontFamily = Inter,
        fontWeight = FontWeight.Bold,
        fontSize = FontSheetTitle,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )
}

/** Mensaje de hoja, con scroll si es largo (14 sp, gris claro).
 * 2026-12-01: el tope de altura va ANTES del scroll (heightIn
 * primero, verticalScroll después): con el orden inverso, el
 * nodo de scroll recibía las restricciones infinitas del
 * contenedor con scroll que lo envuelve (la hoja de PIN) y la
 * app se cerraba con IllegalStateException («vertically
 * scrollable component was measured with an infinity maximum
 * height»). Con este orden el tope acota la medida del scroll
 * y el texto rueda dentro de SheetMaxHeight. Es el mismo orden
 * que ya usa SmsScreen para el contenido del mensaje. */
@Composable
fun SheetMessage(text: String) {
    Column(
        Modifier
            .heightIn(max = SheetMaxHeight)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = text,
            color = SheetSecondaryText,
            fontFamily = Inter,
            fontSize = FontBody
        )
    }
}
