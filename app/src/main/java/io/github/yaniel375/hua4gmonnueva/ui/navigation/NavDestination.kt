package io.github.yaniel375.hua4gmonnueva.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Destinos de la app. Las 5 pestañas de la barra inferior son las
 * 5 primeras (Inicio, Señal, Información, Red, Menú); Bandas, Celda
 * y Mensajes SMS son subpantallas de Inicio y Conexión es la
 * pantalla de entrada, igual que en la app Python.
 */
enum class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val showInBottomBar: Boolean
) {
    Home("inicio", "Inicio", AppIcons.Home, true),
    Signal("senal", "Señal", AppIcons.Signal, true),
    Info("info", "Información", AppIcons.Info, true),
    Network("red", "Red", AppIcons.Network, true),
    Menu("menu", "Menú", AppIcons.Menu, true),
    Bands("bandas", "Bandas", AppIcons.Signal, false),
    Cell("celda", "Celda", AppIcons.CellTower, false),
    Sms("sms", "Mensajes SMS", AppIcons.Sms, false),
    Connection("conexion", "Conexión", AppIcons.Wifi, false);

    companion object {
        fun fromRoute(route: String?): NavDestination =
            entries.firstOrNull { it.route == route } ?: Connection
    }
}
