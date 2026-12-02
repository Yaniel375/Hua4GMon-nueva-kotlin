package io.github.yaniel375.hua4gmonnueva.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Destinos de la app. Las 5 pestañas de la barra inferior son las
 * 5 primeras (Inicio, Señal, Información, Red, Menú); Bandas,
 * Mensajes SMS, Wi-Fi, Filtro MAC, APN, Configuración rápida, PIN
 * de la SIM, Conexión móvil, DHCP y Seguridad son subpantallas (de
 * Inicio las dos primeras, del Menú las ocho últimas) y Conexión es
 * la pantalla de entrada, igual que en la app Python.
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
    Sms("sms", "Mensajes SMS", AppIcons.Sms, false),
    Wifi("wifi", "Wi-Fi", AppIcons.Wifi, false),
    MacFilter("filtro-mac", "Filtro MAC", AppIcons.ShieldCheck, false),
    Apn("apn", "APN", AppIcons.SimCard, false),
    QuickSetup("configuracion-rapida", "Configuración rápida", AppIcons.Bolt, false),
    Pin("pin", "PIN de la SIM", AppIcons.Lock, false),
    DialUp("dial-up", "Conexión móvil", AppIcons.CellTower, false),
    Dhcp("dhcp", "DHCP", AppIcons.Dhcp, false),
    Security("seguridad", "Seguridad", AppIcons.Shield, false),
    Connection("conexion", "Conexión", AppIcons.Wifi, false);

    companion object {
        fun fromRoute(route: String?): NavDestination =
            entries.firstOrNull { it.route == route } ?: Connection
    }
}
