package io.github.yaniel375.hua4gmonnueva.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.CssEase
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontField
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlassBorder
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.LocalReducedMotion
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.UiMs
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import io.github.yaniel375.hua4gmonnueva.ui.theme.motionSpec

/**
 * El ÚNICO campo de texto de la app (Conexión, Wi-Fi, Filtro MAC,
 * APN, Configuración rápida, SMS y el límite de datos de Inicio).
 * Radio 16 dp, alto 48 dp, icono principal opcional de 20 dp en
 * esmeralda; al enfocar, borde esmeralda 55 % + anillo de foco de
 * 3 dp esmeralda 18 %. `focusRequester` permite llevar el focus al
 * campo (validación de Conexión y SMS: el campo inválido recibe el
 * focus). `fontFamily` y `height` solo los cambian Conexión y SMS
 * (JetBrains Mono 16 px, alto mínimo 52 dp de la vista viva); el
 * resto usa Inter y 48 dp.
 * `containerColor` solo lo usa Conexión (fondo gris .07 de la vista,
 * `rgba(178,188,203,.07)`); el resto sigue transparente.
 */
@Composable
fun CrystalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String = "",
    password: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
    fontFamily: FontFamily = Inter,
    height: Dp = ButtonHeight,
    containerColor: Color = Color.Transparent,
    // `multiLine = true` (hoja de respuesta de SMS, tanda 2): el campo
    // crece con el texto (mínimo `height`, hasta 5 líneas) en vez de
    // una sola línea; la vista usa un área de 3 filas para la respuesta.
    multiLine: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    // Anillo de foco de la referencia (0 0 0 3px esmeralda 18 %):
    // aparece en .28s al enfocar (vista viva). El borde del propio
    // OutlinedTextField lo anima Material 3 por su cuenta.
    val reduced = LocalReducedMotion.current
    val ringAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = motionSpec(UiMs, CssEase, reduced),
        label = "focusRing"
    )
    Box(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .border(3.dp, Emerald.copy(alpha = 0.18f * ringAlpha), FieldShape)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (multiLine) Modifier.heightIn(min = height) else Modifier.height(height)
                )
                .then(
                    if (focusRequester != null) {
                        Modifier.focusRequester(focusRequester)
                    } else {
                        Modifier
                    }
                ),
            placeholder = {
                Text(
                    text = hint,
                    color = SecondaryText,
                    fontFamily = fontFamily,
                    fontSize = FontField
                )
            },
            singleLine = !multiLine,
            maxLines = if (multiLine) 5 else 1,
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        // TODO(Fase 2, Etapa 1): token de icono de campo (20 dp).
                        modifier = Modifier.size(20.dp),
                        tint = Emerald
                    )
                }
            } else {
                null
            },
            trailingIcon = trailingIcon,
            textStyle = TextStyle(fontFamily = fontFamily, fontSize = FontField, color = White),
            shape = FieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                // Borde al enfocar: esmeralda 55 %; sin enfocar, el borde
                // de cristal rgba(205,214,227,.16).
                focusedBorderColor = Emerald.copy(alpha = 0.55f),
                unfocusedBorderColor = GlassBorder.copy(alpha = 0.16f),
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                cursorColor = Emerald,
                focusedTextColor = White,
                unfocusedTextColor = White,
                focusedPlaceholderColor = SecondaryText,
                unfocusedPlaceholderColor = SecondaryText
            )
        )
    }
}
