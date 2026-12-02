package io.github.yaniel375.hua4gmonnueva.data

/**
 * Perfiles APN del módem (Dial-Up › Profile Management, huawei-lte-api
 * 2.0.1: api/DialUp.py, enums/dialup.py).
 *
 * - Lectura: GET `dialup/profiles` → `Profiles/Profile[]` con
 *   `Index`, `IsValid`, `Name`, `ApnIsStatic`, `ApnName`, `DialupNum`,
 *   `Username`, `Password`, `AuthMode` (0 auto, 1 PAP, 2 CHAP),
 *   `IpIsStatic`, `IpAddress`, `DnsIsStatic`, `PrimaryDns`,
 *   `SecondaryDns`, `ReadOnly`, `iptype` (0 IPv4, 1 IPv6, 2 IPv4v6)
 *   y `SetDefault` (1 = predeterminado).
 * - Escrituras: POST `dialup/profiles`, CIFRADO (como la librería:
 *   `is_encrypted=True`): crear (`Modify: 1`, `Profile/Index: ""`),
 *   modificar (`Modify: 2`, `Profile/Index` informado,
 *   `SetDefault` = índice si es predeterminado), borrar
 *   (`Delete: índice`, `Modify: 0`) y predeterminado
 *   (`SetDefault: índice`, `Delete: 0`, `Modify: 0`).
 *
 * Notas de la librería: el perfil nuevo puede quedar como
 * predeterminado aunque no se pida («For E5576, the new profile
 * will always become the default», DialUp.py); la pantalla muestra
 * siempre lo que devuelve la relectura, sin fingir nada. El perfil
 * del operador suele venir con `ReadOnly: 1` (y a veces
 * `ReadOnly: 2` en el firmware real): la WebUI no deja
 * editarlo ni borrarlo, y la app tampoco.
 *
 * La contraseña vive solo en memoria (nunca se escribe en logs).
 */

/** Autenticación del perfil (enums/dialup.py: AuthModeEnum). */
enum class ApnAuthMode(val apiValue: Int, val labelEs: String) {
    AUTO(0, "Automática"),
    PAP(1, "PAP"),
    CHAP(2, "CHAP");

    companion object {
        fun fromApi(value: Int?): ApnAuthMode =
            entries.firstOrNull { it.apiValue == value } ?: AUTO
    }
}

/** Tipo de IP del perfil (enums/dialup.py: IpType). */
enum class ApnIpType(val apiValue: Int, val labelEs: String) {
    IPV4(0, "IPv4"),
    IPV6(1, "IPv6"),
    IPV4_IPV6(2, "IPv4 e IPv6");

    companion object {
        fun fromApi(value: Int?): ApnIpType =
            entries.firstOrNull { it.apiValue == value } ?: IPV4_IPV6
    }
}

/** Un perfil APN del módem (un `Profile` de `dialup/profiles`). */
data class ApnProfile(
    val index: Int,
    val name: String,
    val apn: String,
    val username: String,
    val password: String,
    val authMode: ApnAuthMode,
    val ipType: ApnIpType,
    val dialupNumber: String,
    val isDefault: Boolean,
    /** `ReadOnly: 1` (o `2` en el firmware real): perfil del
     * operador, sin editar ni borrar. */
    val readOnly: Boolean
) {
    /** Perfil → mapa tal como lo devuelve el módem (lo usa el simulador DEMO). */
    fun toResponseMap(): Map<String, Any?> = linkedMapOf(
        "Index" to index.toString(),
        "IsValid" to "1",
        "Name" to name,
        "ApnIsStatic" to if (apn.isNotBlank()) "1" else "0",
        "ApnName" to apn,
        "DialupNum" to dialupNumber,
        "Username" to username,
        "Password" to password,
        "AuthMode" to authMode.apiValue.toString(),
        "IpIsStatic" to "0",
        "IpAddress" to "",
        "DnsIsStatic" to "0",
        "PrimaryDns" to "",
        "SecondaryDns" to "",
        "ReadOnly" to if (readOnly) "1" else "0",
        "iptype" to ipType.apiValue.toString(),
        "SetDefault" to if (isDefault) "1" else "0"
    )
}

/** Respuesta de `dialup/profiles` → lista de perfiles. */
fun parseApnProfiles(response: Map<String, Any?>): List<ApnProfile> {
    val profiles = (response["Profiles"] as? Map<*, *>)?.get("Profile") ?: return emptyList()
    val items: List<Any?> = when (profiles) {
        is List<*> -> profiles
        else -> listOf(profiles)
    }
    return items.mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        fun s(key: String): String = m[key]?.toString()?.trim().orEmpty()
        ApnProfile(
            index = toInt(m["Index"]) ?: 0,
            name = s("Name"),
            apn = s("ApnName"),
            username = s("Username"),
            password = s("Password"),
            authMode = ApnAuthMode.fromApi(toInt(m["AuthMode"])),
            ipType = ApnIpType.fromApi(toInt(m["iptype"])),
            dialupNumber = s("DialupNum"),
            isDefault = s("SetDefault") == "1",
            // El firmware real devuelve también `ReadOnly: "2"`
            // en perfiles del operador: también es solo lectura.
            readOnly = s("ReadOnly") == "1" || s("ReadOnly") == "2"
        )
    }
}

/**
 * Perfil → cuerpo POST de `dialup/profiles` (misma carga que
 * `DialUp.create_profile` / `update_profile` de la librería:
 * `SetDefault`, `Delete: 0`, `Modify` y el `Profile` anidado).
 * Con `modify = 1` (crear) el `Index` va vacío; con `modify = 2`
 * (modificar) lleva el índice del perfil. `setDefault` es 0/1 al
 * crear y el índice (o 0) al modificar.
 *
 * Divergencia con la librería, a propósito (estilo WebUI real):
 * `IpIsStatic` y `DnsIsStatic` van a `0` (int), no a `""`: la
 * propia WebUI de Huawei envía `0` al crear y el GET del
 * firmware devuelve estos campos como `"0"`/`"1"`, nunca
 * vacíos; con `""` el módem podía rechazar el POST con 100006.
 * NO se añaden todavía los campos IPv6 (`Ipv6Address`,
 * `PrimaryIpv6Dns`, `SecondaryIpv6Dns`) ni se quita `iptype`:
 * quedan como variantes de prueba en vivo (V-4), sin verificar.
 */
fun buildApnProfileMap(profile: ApnProfile, modify: Int, setDefault: Int): Map<String, Any?> =
    linkedMapOf<String, Any?>(
        "SetDefault" to setDefault,
        "Delete" to 0,
        "Modify" to modify,
        "Profile" to linkedMapOf<String, Any?>(
            "Index" to if (modify == 2) profile.index else "",
            "IsValid" to 1,
            "Name" to profile.name,
            "ApnIsStatic" to if (profile.apn.isNotBlank()) 1 else 0,
            "ApnName" to profile.apn,
            "DialupNum" to profile.dialupNumber,
            "Username" to profile.username,
            "Password" to profile.password,
            "AuthMode" to profile.authMode.apiValue,
            "IpIsStatic" to 0,
            "IpAddress" to "",
            "DnsIsStatic" to 0,
            "PrimaryDns" to "",
            "SecondaryDns" to "",
            "ReadOnly" to "0",
            "iptype" to profile.ipType.apiValue
        )
    )
