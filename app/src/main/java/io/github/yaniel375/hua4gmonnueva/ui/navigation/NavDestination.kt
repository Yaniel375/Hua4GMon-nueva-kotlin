package io.github.yaniel375.hua4gmonnueva.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Destinos de la app. Las 5 pestañas de la barra inferior son las
 * 5 primeras (Inicio, Señal, Información, Red, Menú); Bandas,
 * Mensajes SMS, Wi-Fi, Filtro MAC, APN, Configuración rápida, PIN
 * de la SIM, Conexión móvil, DHCP, Seguridad y Diagnóstico son
 * subpantallas (de Inicio las dos primeras, del Menú las nueve
 * últimas) y Conexión es la pantalla de entrada, igual que en la
 * app Python.
 */
enum class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home("inicio", "Inicio", AppIcons.Home),
    Signal("senal", "Señal", AppIcons.Signal),
    Info("info", "Información", AppIcons.Info),
    Network("red", "Red", AppIcons.Network),
    Menu("menu", "Menú", AppIcons.Menu),
    Bands("bandas", "Bandas", AppIcons.Signal),
    Sms("sms", "Mensajes SMS", AppIcons.Sms),
    Wifi("wifi", "Wi-Fi", AppIcons.Wifi),
    MacFilter("filtro-mac", "Filtro MAC", AppIcons.ShieldCheck),
    Apn("apn", "APN", AppIcons.SimCard),
    QuickSetup("configuracion-rapida", "Configuración rápida", AppIcons.Bolt),
    Pin("pin", "PIN de la SIM", AppIcons.Lock),
    DialUp("dial-up", "Conexión móvil", AppIcons.CellTower),
    Dhcp("dhcp", "DHCP", AppIcons.Dhcp),
    Security("seguridad", "Seguridad", AppIcons.Shield),
    Diagnosis("diagnostico", "Diagnóstico", AppIcons.Diagnosis),
    Connection("conexion", "Conexión", AppIcons.Wifi);

    companion object {
        fun fromRoute(route: String?): NavDestination =
            entries.firstOrNull { it.route == route } ?: Connection
    }
}
