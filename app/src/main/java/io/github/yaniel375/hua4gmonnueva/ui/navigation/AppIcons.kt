package io.github.yaniel375.hua4gmonnueva.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * La única familia de iconos de la app: Material Icons de Compose,
 * variante de trazo fino (Outlined), una sola familia en toda la app.
 * Misma dependencia (material-icons-extended), sin añadir nada.
 * Ningún icono se dibuja a mano: todo icono nuevo se añade aquí
 * y se usa desde este objeto.
 */
object AppIcons {
    val Home: ImageVector = Icons.Outlined.Home
    val Signal: ImageVector = Icons.Outlined.SignalCellularAlt
    val Info: ImageVector = Icons.Outlined.Info
    val Network: ImageVector = Icons.Outlined.Public
    val Menu: ImageVector = Icons.Outlined.Menu
    val Lock: ImageVector = Icons.Outlined.Lock
    val Refresh: ImageVector = Icons.Outlined.Refresh
    val Back: ImageVector = Icons.Outlined.ArrowBack
    val Wifi: ImageVector = Icons.Outlined.Wifi
    val CellTower: ImageVector = Icons.Outlined.CellTower
    val Radar: ImageVector = Icons.Outlined.Radar
    val Palette: ImageVector = Icons.Outlined.Palette
    val Play: ImageVector = Icons.Outlined.PlayArrow
    val Logout: ImageVector = Icons.Outlined.Logout
    val Search: ImageVector = Icons.Outlined.Search
    val Copy: ImageVector = Icons.Outlined.ContentCopy
    val ShowPassword: ImageVector = Icons.Outlined.Visibility
    val HidePassword: ImageVector = Icons.Outlined.VisibilityOff
    /** Diana (RSRP) y onda (RSRQ) de las tarjetas de Señal; velocímetro de Velocidades. */
    val Target: ImageVector = Icons.Outlined.GpsFixed
    val Waves: ImageVector = Icons.Outlined.Waves
    val Speed: ImageVector = Icons.Outlined.Speed
    /** SIM de la tarjeta «SIM y dispositivo» de Información. */
    val SimCard: ImageVector = Icons.Outlined.SimCard
    /** Persona (usuario), matraz (Modo de prueba), entrar (Conectar) y ayuda de Conexión. */
    val Person: ImageVector = Icons.Outlined.Person
    val Flask: ImageVector = Icons.Outlined.Science
    val Login: ImageVector = Icons.Outlined.Login
    val Help: ImageVector = Icons.Outlined.HelpOutline
}
