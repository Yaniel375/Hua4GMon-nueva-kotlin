package io.github.yaniel375.hua4gmonnueva.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

private val Hua4GMonColors = darkColorScheme(
    primary = Mint,
    onPrimary = Black,
    secondary = Lavender,
    onSecondary = Black,
    tertiary = Amber,
    background = Black,
    onBackground = White,
    surface = Black,
    onSurface = White,
    surfaceVariant = Black,
    onSurfaceVariant = SecondaryText,
    error = Red,
    onError = White
)

private val Hua4GMonTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = FontHero
    ),
    headlineMedium = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = FontTitle
    ),
    titleLarge = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = FontTitle
    ),
    titleMedium = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = FontBody
    ),
    bodyLarge = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = FontBody
    ),
    bodyMedium = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = FontBody
    ),
    labelLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = FontLabel,
        letterSpacing = LabelTracking
    ),
    labelMedium = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = FontChip
    ),
    labelSmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = FontLabel,
        letterSpacing = LabelTracking
    )
)

/** Tema de la app: esquema oscuro Material 3 con los tokens «negro cristalino». */
@Composable
fun Hua4GMonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Hua4GMonColors,
        typography = Hua4GMonTypography,
        shapes = Hua4GMonShapes,
        content = content
    )
}
