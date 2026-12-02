package io.github.yaniel375.hua4gmonnueva.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.yaniel375.hua4gmonnueva.data.ApnAuthMode
import io.github.yaniel375.hua4gmonnueva.data.ApnIpType
import io.github.yaniel375.hua4gmonnueva.data.ApnProfile
import io.github.yaniel375.hua4gmonnueva.data.RouterViewModel
import io.github.yaniel375.hua4gmonnueva.data.humanizeError
import io.github.yaniel375.hua4gmonnueva.ui.components.ButtonStyle
import io.github.yaniel375.hua4gmonnueva.ui.components.CircleBackButton
import io.github.yaniel375.hua4gmonnueva.ui.components.ConfirmDialog
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalButton
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalCard
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalSheet
import io.github.yaniel375.hua4gmonnueva.ui.components.CrystalTextField
import io.github.yaniel375.hua4gmonnueva.ui.components.FieldLabel
import io.github.yaniel375.hua4gmonnueva.ui.components.LocalToastHost
import io.github.yaniel375.hua4gmonnueva.ui.components.Pill
import io.github.yaniel375.hua4gmonnueva.ui.components.PillAccent
import io.github.yaniel375.hua4gmonnueva.ui.components.RadioRow
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenScaffold
import io.github.yaniel375.hua4gmonnueva.ui.components.ScreenTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.SectionHeader
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetCard
import io.github.yaniel375.hua4gmonnueva.ui.components.SheetTitle
import io.github.yaniel375.hua4gmonnueva.ui.components.pressEffect
import io.github.yaniel375.hua4gmonnueva.ui.components.staggeredEnter
import io.github.yaniel375.hua4gmonnueva.ui.theme.Amber
import io.github.yaniel375.hua4gmonnueva.ui.theme.ButtonHeight
import io.github.yaniel375.hua4gmonnueva.ui.theme.Emerald
import io.github.yaniel375.hua4gmonnueva.ui.theme.FieldShape
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontBody
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontHeaderSubtitle
import io.github.yaniel375.hua4gmonnueva.ui.theme.FontLabel
import io.github.yaniel375.hua4gmonnueva.ui.theme.GlowLavender
import io.github.yaniel375.hua4gmonnueva.ui.theme.Inter
import io.github.yaniel375.hua4gmonnueva.ui.theme.JetBrainsMono
import io.github.yaniel375.hua4gmonnueva.ui.theme.Red
import io.github.yaniel375.hua4gmonnueva.ui.theme.SecondaryText
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceCardGap
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceS
import io.github.yaniel375.hua4gmonnueva.ui.theme.SpaceXS
import io.github.yaniel375.hua4gmonnueva.ui.theme.White
import kotlinx.coroutines.launch

/**
 * Perfiles APN (Fase 1 del proyecto WebUI, Dial-Up › Profile
 * Management): los perfiles de datos móviles del operador
 * (`dialup/profiles`, huawei-lte-api 2.0.1).
 *
 * Los perfiles se leen al entrar y se muestran tal cual (sin
 * valores inventados). Cada cambio se confirma por relectura: si
 * la relectura no llega, NO se finge éxito («Cambio enviado, sin
 * confirmar»). Tocar un perfil lo marca como predeterminado, solo
 * tras confirmar: cambiar el perfil activo corta los datos
 * móviles hasta que el módem vuelva a conectar con el perfil
 * nuevo. El perfil predeterminado no se puede eliminar, y el
 * perfil del operador (solo lectura) ni se edita ni se elimina.
 *
 * La contraseña se muestra oculta, con Mostrar/Ocultar como la
 * clave Wi-Fi, y nunca se escribe en logs.
 *
 * En DEMO los dos perfiles son del simulador («CUBACEL» con APN
 * «nauta», predeterminado y de solo lectura, e «Internet»): no
 * son del módem real.
 */
@Composable
fun ApnScreen(
    viewModel: RouterViewModel,
    isDemo: Boolean,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val toastHost = LocalToastHost.current

    var profiles by remember { mutableStateOf<List<ApnProfile>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Sin datos") }
    var statusColor by remember { mutableStateOf(SecondaryText) }

    var showSheet by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ApnProfile?>(null) }
    var confirmDefault by remember { mutableStateOf<ApnProfile?>(null) }
    var confirmDelete by remember { mutableStateOf<ApnProfile?>(null) }

    fun toast(text: String) {
        toastHost.show(text)
    }

    /** Aplica la lista releída, o el ámbar «sin confirmar» si es null. */
    fun applyLoaded(next: List<ApnProfile>?) {
        if (next != null) {
            profiles = next
        } else {
            statusText = "Cambio enviado, sin confirmar: pulsa «Actualizar» para verlo."
            statusColor = Amber
            toast("Cambio enviado · pulsa Actualizar para confirmarlo")
        }
    }

    /**
     * B-F04: aplica la lista releída; éxito solo si `confirmed`
     * (lo leído coincide con lo pedido: la relectura no espera
     * y el primer GET puede traer la lista vieja). Si llegó con
     * la lista vieja, se aplica la lista (la pantalla muestra
     * lo real) sin afirmar éxito.
     */
    fun applyChecked(
        next: List<ApnProfile>?,
        confirmed: Boolean,
        okText: String,
        okToast: String = okText
    ) {
        if (next == null) {
            applyLoaded(null)
        } else {
            profiles = next
            if (confirmed) {
                statusText = okText
                statusColor = Emerald
                toast(okToast)
            } else {
                statusText = "Cambio enviado, sin confirmar: lo leído aún no " +
                    "refleja el cambio. Pulsa «Actualizar» para verlo."
                statusColor = Amber
                toast("Cambio enviado · pulsa Actualizar para confirmarlo")
            }
        }
    }

    fun load() {
        loading = true
        loadError = null
        // D-360-03: la cabecera mostraba «Sin datos» mientras se
        // cargaba (el estado inicial), como si no hubiera datos.
        statusText = "Leyendo los perfiles APN…"
        statusColor = SecondaryText
        scope.launch {
            try {
                profiles = viewModel.apnProfiles()
                statusText = "Perfiles leídos del router."
                statusColor = SecondaryText
            } catch (e: Exception) {
                loadError = humanizeError(e)
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                loading = false
            }
        }
    }

    fun setDefault(profile: ApnProfile) {
        if (busy) return
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val result = viewModel.setDefaultApnProfile(profile.index)
                // B-F04: confirmado solo si el perfil pedido es
                // ahora el predeterminado en la lista leída.
                val confirmed = result?.any {
                    it.index == profile.index && it.isDefault
                } == true
                applyChecked(
                    result, confirmed,
                    "«${profile.name}» es ahora el perfil predeterminado.",
                    "Perfil predeterminado actualizado"
                )
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    fun deleteProfile(profile: ApnProfile) {
        // Guardia: el predeterminado no se borra (al tocar
        // «Eliminar» en él, la fila ya avisa sin borrar; esto cubre
        // un cambio de estado entre el toque y la confirmación).
        if (profile.isDefault) {
            statusText = "No se puede eliminar el perfil predeterminado: " +
                "marca otro como predeterminado primero."
            statusColor = Red
            return
        }
        if (busy) return
        busy = true
        statusText = "Aplicando…"
        statusColor = SecondaryText
        scope.launch {
            try {
                val result = viewModel.deleteApnProfile(profile.index)
                // B-F04: confirmado solo si el perfil ya no está
                // en la lista leída.
                val confirmed = result?.none { it.index == profile.index } == true
                applyChecked(
                    result, confirmed,
                    "Perfil «${profile.name}» eliminado.",
                    "Perfil eliminado"
                )
            } catch (e: Exception) {
                statusText = "Error: ${humanizeError(e)}"
                statusColor = Red
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    // M-D-02 / NAV-01: mientras `busy`, el atrás se consume: salir
    // de la pantalla cancelaría `setDefault`/`deleteProfile` o el
    // guardado de la hoja a mitad de operación.
    BackHandler(enabled = busy) { /* Aplicando…: el atrás se consume. */ }

    ScreenScaffold(
        isDemo = isDemo,
        showDemoPill = false,
        glowColor = GlowLavender,
        glowAlpha = 0.07f,
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBackButton(onClick = { if (!busy) onBack() })
                ScreenTitle(
                    text = "APN",
                    modifier = Modifier.padding(start = SpaceCardGap)
                )
            }
            Text(
                text = "Perfiles de datos móviles del operador",
                color = SecondaryText,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = FontHeaderSubtitle
            )
            Spacer(Modifier.height(SpaceXS))
            Text(
                text = statusText,
                color = statusColor,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontHeaderSubtitle,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    ) {
        if (loading) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Text(
                    text = "Leyendo los perfiles APN…",
                    color = SecondaryText,
                    fontFamily = Inter,
                    fontSize = FontBody,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else if (loadError != null) {
            CrystalCard(
                compact = true,
                modifier = Modifier.fillMaxWidth().staggeredEnter(0)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpaceXS)) {
                    Text(
                        text = loadError!!,
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    CrystalButton(
                        text = "Reintentar",
                        onClick = ::load,
                        style = ButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            SectionHeader(text = "Perfiles")
            // Índice de entrada del primer elemento tras la lista
            // (la tarjeta de «vacío» cuenta como un elemento).
            val afterList = if (profiles.isEmpty()) 1 else profiles.size
            if (profiles.isEmpty()) {
                CrystalCard(
                    compact = true,
                    modifier = Modifier.fillMaxWidth().staggeredEnter(0)
                ) {
                    Text(
                        text = "No hay perfiles en el router.",
                        color = SecondaryText,
                        fontFamily = Inter,
                        fontSize = FontBody
                    )
                }
            } else {
                profiles.forEachIndexed { i, profile ->
                    ApnProfileCard(
                        profile = profile,
                        busy = busy,
                        onSetDefault = { confirmDefault = profile },
                        onEdit = { editing = profile; showSheet = true },
                        onDelete = {
                            if (profile.isDefault) {
                                statusText = "No se puede eliminar el perfil " +
                                    "predeterminado: marca otro como " +
                                    "predeterminado primero."
                                statusColor = Red
                            } else {
                                confirmDelete = profile
                            }
                        },
                        modifier = Modifier.fillMaxWidth().staggeredEnter(i)
                    )
                }
            }
            Text(
                text = "Toca un perfil para marcarlo como predeterminado. " +
                    "Cambiar el perfil activo corta los datos móviles " +
                    "hasta que el módem vuelva a conectar.",
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontBody,
                modifier = Modifier.staggeredEnter(afterList)
            )
            CrystalButton(
                text = "Añadir perfil",
                onClick = { editing = null; showSheet = true },
                style = ButtonStyle.Primary,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(afterList + 1)
            )
            CrystalButton(
                text = "Actualizar",
                onClick = ::load,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().staggeredEnter(afterList + 2)
            )
        }
    }

    if (showSheet) {
        ApnProfileSheet(
            viewModel = viewModel,
            initial = editing,
            onSaved = { next, submitted ->
                val wasEditing = editing != null
                // B-F04: confirmado solo si lo leído trae el perfil
                // pedido (al crear, por nombre + APN: el índice lo
                // asigna el módem; al editar, por índice + nombre + APN).
                val confirmed = if (wasEditing) {
                    next?.any {
                        it.index == submitted.index && it.name == submitted.name &&
                            it.apn == submitted.apn
                    } == true
                } else {
                    next?.any {
                        it.name == submitted.name && it.apn == submitted.apn
                    } == true
                }
                applyChecked(
                    next, confirmed,
                    if (wasEditing) "Perfil actualizado." else "Perfil añadido."
                )
                showSheet = false
                editing = null
            },
            onDismiss = { showSheet = false; editing = null }
        )
    }
    confirmDefault?.let { profile ->
        ConfirmDialog(
            title = "Usar «${profile.name}» como predeterminado",
            message = "«${profile.name}» pasará a ser el perfil de datos móviles. " +
                "Los datos se cortarán hasta que el módem vuelva a conectar " +
                "con el perfil nuevo.",
            confirmText = "Usar como predeterminado",
            onConfirm = { confirmDefault = null; setDefault(profile) },
            onDismiss = { confirmDefault = null }
        )
    }
    confirmDelete?.let { profile ->
        ConfirmDialog(
            title = "Eliminar «${profile.name}»",
            message = "El perfil se borra del router y no se puede recuperar.",
            confirmText = "Eliminar",
            onConfirm = { confirmDelete = null; deleteProfile(profile) },
            onDismiss = { confirmDelete = null },
            confirmDanger = true
        )
    }
}

/**
 * Una tarjeta por perfil: nombre + píldora «Predeterminado» en el
 * activo, APN en mono, autenticación y tipo de IP, y (salvo el
 * perfil de solo lectura) las acciones «Editar» y «Eliminar».
 * Tocar la tarjeta marca el perfil como predeterminado (salvo el
 * que ya lo es); «Eliminar» en el predeterminado avisa y no borra.
 */
@Composable
private fun ApnProfileCard(
    profile: ApnProfile,
    busy: Boolean,
    onSetDefault: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    CrystalCard(
        compact = true,
        // E-APN-01 (misma familia que B-00, medida en captura real):
        // `pressEffect` recorta por defecto con `PillShape`
        // (`CircleShape`); aplicado a toda la tarjeta, el recorte
        // resolvía un estadio de radio = alto/2 (~59 dp en la
        // tarjeta con acciones) que mordía el contenido cerca de
        // las esquinas: el nombre («internet» → «.nternet», ~9 dp
        // en la parte alta de la «i»), la esquina superior derecha
        // de la pastilla «Predeterminado» y la «E» de «Editar»
        // abajo a la izquierda. La tarjeta CUBACEL, más baja
        // (~98 dp, radio ~49 dp), quedaba justo fuera de la
        // mordida y por eso se veía intacta. Se pasa la forma
        // propia de la tarjeta compacta (`FieldShape`, 16 dp, la
        // misma que `CrystalCard` usa en `glassSurface`), como ya
        // hacen el hero de Inicio y las filas de Menú con su forma;
        // el `clip` de `pressEffect` no se toca (otros llamadores
        // dependen de él). La tarjeta vuelve a ser el rectángulo
        // de 16 dp del sistema, no una píldora.
        modifier = modifier.pressEffect(
            enabled = !busy && !profile.isDefault,
            shape = FieldShape,
            onClick = onSetDefault
        )
    ) {
        // `fillMaxWidth`: la fila del nombre ocupa todo el
        // interior (347 dp) en cualquier densidad y la pastilla
        // queda anclada a la derecha con su margen, sin depender
        // de que el `weight(1f)` del nombre estire la fila.
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SpaceXS)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                Text(
                    text = profile.name,
                    color = White,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = FontBody,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (profile.isDefault) {
                    Pill(
                        text = "Predeterminado",
                        accent = PillAccent.Mint,
                        solid = true,
                        height = 26.dp,
                        fontSize = FontLabel
                    )
                }
            }
            Text(
                text = profile.apn.ifBlank { "Sin APN" },
                color = SecondaryText,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = FontBody,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(profile.authMode.labelEs)
                    append(" · ")
                    append(profile.ipType.labelEs)
                    if (profile.readOnly) append(" · Solo lectura")
                },
                color = SecondaryText,
                fontFamily = Inter,
                fontSize = FontHeaderSubtitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!profile.readOnly) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpaceS),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Editar",
                        color = White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        modifier = Modifier
                            .clickable(enabled = !busy) { onEdit() }
                            .padding(horizontal = SpaceXS, vertical = SpaceXS)
                    )
                    Text(
                        text = "Eliminar",
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        modifier = Modifier
                            .clickable(enabled = !busy) { onDelete() }
                            .padding(horizontal = SpaceXS, vertical = SpaceXS)
                    )
                }
            }
        }
    }
}

/**
 * Hoja para añadir (`initial = null`) o editar un perfil APN. Los
 * campos son los que envía `DialUp.create_profile` / `update_profile`
 * (nombre, APN, usuario, contraseña, autenticación, tipo de IP y
 * número de marcación, «*99#» por defecto); el nombre y el APN son
 * obligatorios. La contraseña va oculta, con Mostrar/Ocultar como
 * la clave Wi-Fi. Al guardar, la hoja llama al ViewModel y devuelve
 * la lista releída (o null si no llegó) y el perfil enviado a
 * `onSaved`; la pantalla decide el estado, sin fingir éxito.
 */
@Composable
private fun ApnProfileSheet(
    viewModel: RouterViewModel,
    initial: ApnProfile?,
    onSaved: (List<ApnProfile>?, ApnProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var apn by remember { mutableStateOf(initial?.apn.orEmpty()) }
    var username by remember { mutableStateOf(initial?.username.orEmpty()) }
    var password by remember { mutableStateOf(initial?.password.orEmpty()) }
    var showPassword by remember { mutableStateOf(false) }
    var dialupNumber by remember {
        mutableStateOf(initial?.dialupNumber.orEmpty().ifBlank { "*99#" })
    }
    var selectedAuth by remember { mutableStateOf(initial?.authMode ?: ApnAuthMode.AUTO) }
    var selectedIpType by remember { mutableStateOf(initial?.ipType ?: ApnIpType.IPV4_IPV6) }
    var busy by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    fun submit() {
        val error = when {
            name.isBlank() -> "Escribe el nombre del perfil."
            apn.isBlank() -> "Escribe el APN del operador."
            else -> null
        }
        if (error != null) {
            formError = error
            return
        }
        if (busy) return
        busy = true
        formError = null
        val profile = ApnProfile(
            index = initial?.index ?: -1,
            name = name.trim(),
            apn = apn.trim(),
            username = username.trim(),
            password = password,
            authMode = selectedAuth,
            ipType = selectedIpType,
            dialupNumber = dialupNumber.trim().ifBlank { "*99#" },
            isDefault = initial?.isDefault ?: false,
            readOnly = initial?.readOnly ?: false
        )
        scope.launch {
            try {
                val result = if (initial == null) {
                    viewModel.createApnProfile(profile)
                } else {
                    viewModel.updateApnProfile(profile)
                }
                // B-F04: se devuelve también el perfil enviado,
                // para que la pantalla compare lo leído con lo pedido.
                onSaved(result, profile)
            } catch (e: Exception) {
                formError = humanizeError(e)
            } finally {
                busy = false
            }
        }
    }

    CrystalSheet(onDismiss = { if (!busy) onDismiss() }) {
        SheetCard {
            // M-D-05: la hoja reserva la zona del teclado: con el
            // teclado abierto, los botones «Cancelar» / «Añadir»
            // suben por encima de él en vez de quedar tapados.
            // Solo afecta a esta hoja (la única del Menú con campos
            // de texto); el componente base no se toca. Pendiente
            // de confirmación en el teléfono (prueba P-4).
            Column(modifier = Modifier.fillMaxHeight(0.9f).imePadding()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(SpaceXS)
                ) {
                    SheetTitle(if (initial == null) "Añadir perfil" else "Editar perfil")
                    FieldLabel("Nombre")
                    CrystalTextField(
                        value = name,
                        onValueChange = { name = it; formError = null },
                        hint = "Nombre del perfil",
                        // D-360-02: los botones ya se bloquean
                        // durante «Guardando…»; los campos quedaban
                        // editables y lo escrito después de pulsar
                        // no entraba en la petición en curso.
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("APN")
                    CrystalTextField(
                        value = apn,
                        onValueChange = { apn = it; formError = null },
                        hint = "APN del operador",
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("Usuario")
                    CrystalTextField(
                        value = username,
                        onValueChange = { username = it; formError = null },
                        hint = "Usuario (opcional)",
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("Contraseña")
                    CrystalTextField(
                        value = password,
                        onValueChange = { password = it; formError = null },
                        hint = "Contraseña (opcional)",
                        password = !showPassword,
                        keyboardType = KeyboardType.Password,
                        enabled = !busy,
                        trailingIcon = {
                            Text(
                                text = if (showPassword) "Ocultar" else "Mostrar",
                                color = SecondaryText,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = FontBody,
                                modifier = Modifier
                                    .clickable { showPassword = !showPassword }
                                    .padding(horizontal = SpaceXS, vertical = SpaceXS)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("Número de marcación")
                    CrystalTextField(
                        value = dialupNumber,
                        onValueChange = { dialupNumber = it; formError = null },
                        hint = "*99#",
                        fontFamily = JetBrainsMono,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FieldLabel("Autenticación")
                    ApnAuthMode.entries.forEach { mode ->
                        RadioRow(
                            label = mode.labelEs,
                            sub = when (mode) {
                                ApnAuthMode.AUTO -> "El módem negocia con la red"
                                ApnAuthMode.PAP -> "Contraseña sin cifrar"
                                ApnAuthMode.CHAP -> "Contraseña con desafío cifrado"
                            },
                            selected = selectedAuth == mode,
                            enabled = !busy,
                            opaque = true,
                            onClick = { selectedAuth = mode; formError = null }
                        )
                    }
                    FieldLabel("Tipo de IP")
                    ApnIpType.entries.forEach { type ->
                        RadioRow(
                            label = type.labelEs,
                            sub = when (type) {
                                ApnIpType.IPV4 -> "Solo direcciones IPv4"
                                ApnIpType.IPV6 -> "Solo direcciones IPv6"
                                ApnIpType.IPV4_IPV6 -> "IPv4 e IPv6 a la vez"
                            },
                            selected = selectedIpType == type,
                            enabled = !busy,
                            opaque = true,
                            onClick = { selectedIpType = type; formError = null }
                        )
                    }
                }
                // M-D-01: el error va FUERA de la zona con scroll,
                // justo encima de los botones: antes quedaba al
                // final del formulario y no se veía al fallar la
                // validación sin haber bajado.
                if (formError != null) {
                    Spacer(Modifier.height(SpaceXS))
                    Text(
                        text = formError!!,
                        color = Red,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = FontBody,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpaceXS),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CrystalButton(
                        text = "Cancelar",
                        onClick = onDismiss,
                        enabled = !busy,
                        height = ButtonHeight,
                        modifier = Modifier.weight(1f)
                    )
                    CrystalButton(
                        text = when {
                            busy -> "Guardando…"
                            initial == null -> "Añadir"
                            else -> "Guardar"
                        },
                        onClick = ::submit,
                        style = ButtonStyle.Primary,
                        enabled = !busy,
                        height = ButtonHeight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
