package io.github.yaniel375.hua4gmonnueva.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.JavaNetCookieJar
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.math.BigInteger
import java.net.CookieManager
import java.net.CookiePolicy
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.spec.RSAPublicKeySpec
import java.util.Base64
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.net.SocketFactory

/**
 * Sesión HTTP con el router Huawei, reescritura de huawei-lte-api 2.0.1
 * (Session.py + api/User.py + Tools.py) sobre OkHttp.
 *
 * Protocolo (verificado en la librería 2.0.1 del venv de pruebas):
 *  1. GET / → token CSRF del <meta name="csrf_token">; si no hay,
 *     GET api/webserver/token (o api/webserver/SesTokInfo → TokInfo).
 *  2. Cada petición lleva __RequestVerificationToken; las respuestas
 *     devuelven tokens nuevos en __RequestVerificationToken(one|two).
 *     Con más de un token, cada POST gasta el primero (rotación).
 *     Un error 125002 (CSRF) recarga la sesión y reintenta una vez.
 *  3. Login: GET api/user/state-login (State 0 = dentro, -1 = fuera,
 *     password_type 0 = base64, 4 = SHA256). La contraseña se cifra:
 *     base64(contraseña) o, con SHA256, base64(sha256(usuario +
 *     base64(sha256(contraseña).hex) + token[0]).hex).
 *     POST api/user/login → "OK".
 *  4. El cifrado RSA (PKCS#1 v1.5 u OAEP, clave de webserver/publickey)
 *     NO se usa en el login: solo cifra cuerpos de POST cifrados
 *     (p. ej. perfiles de DialUp), que esta app no usa. Se implementa
 *     igual, con su autoprueba, porque el protocolo lo contempla.
 */
class HuaweiSession(
    baseUrl: String,
    val username: String = DefaultUsername,
    val password: String,
    val timeoutSeconds: Double = DefaultTimeoutSeconds,
    okHttpClient: OkHttpClient? = null,
    socketFactory: SocketFactory? = null
) {
    val baseUrl: String = baseUrl.trimEnd('/') + "/"

    private val defaultClient: OkHttpClient = okHttpClient ?: OkHttpClient.Builder()
        .connectTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
        .readTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
        .writeTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
        // La cookie SessionID del router vive aquí: sin CookieJar OkHttp
        // descarta cada Set-Cookie y el login va sin sesión (125002).
        // Cada sesión tiene su propio jar en memoria (no se filtra
        // SessionID entre sesiones); los clientes derivados lo heredan.
        // JavaNetCookieJar NO viene en el artefacto principal de OkHttp
        // 4.12.0: está en okhttp-urlconnection (ver build.gradle.kts).
        .cookieJar(JavaNetCookieJar(CookieManager(null, CookiePolicy.ACCEPT_ALL)))
        .apply { if (socketFactory != null) socketFactory(socketFactory) }
        .build()

    // Cliente con tiempos cortos (1 s) para las lecturas extra del escáner.
    private val shortTimeoutClient: OkHttpClient by lazy {
        defaultClient.newBuilder()
            .connectTimeout(1, TimeUnit.SECONDS)
            .readTimeout(1, TimeUnit.SECONDS)
            .writeTimeout(1, TimeUnit.SECONDS)
            .build()
    }

    private val csrfTokens = mutableListOf<String>()
    private var encryptionKey: Map<String, Any?>? = null

    // ---- inicialización de sesión y tokens ----

    /** GET / → CSRF del HTML; si no hay, token/SesTokInfo (como la librería). */
    suspend fun initialize() {
        // Autoprueba de cifrado: si el SHA256/RSA de esta build está
        // roto, se detecta aquí en vez de fallar el login con un 108006.
        cryptoSelfTest()
        csrfTokens.clear()
        val home = withContext(Dispatchers.IO) {
            val request = Request.Builder().url(baseUrl).get().build()
            defaultClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw HttpStatusException(response.code, "HTTP ${response.code}")
                }
                response.body?.string() ?: ""
            }
        }
        val csrf = Regex("""name="csrf_token"\s+content="(\S+)"""").find(home)?.groupValues?.get(1)
        if (csrf != null) {
            csrfTokens.add(csrf)
        } else {
            val token = fetchToken()
            if (token != null) csrfTokens.add(token)
        }
    }

    /** Alias de la librería: recarga la sesión (tras un error CSRF). */
    suspend fun reload() = initialize()

    private suspend fun fetchToken(): String? {
        return try {
            val data = get("webserver/token")
            data["token"] as? String
        } catch (e: RouterApiException) {
            if (e.code != 100002) throw e
            try {
                val data = get("webserver/SesTokInfo")
                data["TokInfo"] as? String
            } catch (e2: RouterApiException) {
                if (e2.code != 100002) throw e2
                null
            }
        }
    }

    // ---- login ----

    /** GET api/user/state-login con hasta 5 reintentos ante errores de conexión. */
    suspend fun stateLogin(): Map<String, Any?> {
        var last: Exception? = null
        repeat(5) { attempt ->
            try {
                return get("user/state-login")
            } catch (e: java.io.IOException) {
                last = e
                if (attempt == 4) throw e
                delay((attempt + 1) * 100L)
            }
        }
        throw last ?: RouterApiException(0, "state-login failed")
    }

    /** Inicia sesión (forceNewLogin = true, como UserSession). */
    suspend fun login(forceNewLogin: Boolean = true): Boolean {
        val state = try {
            stateLogin()
        } catch (e: RouterApiException) {
            if (e.code == 100002) return true // Sin soporte de login: se da por dentro.
            throw e
        }
        val loggedIn = (state["State"] as? String)?.trim()?.toIntOrNull() == 0
        if (loggedIn && !forceNewLogin) return true
        val passwordType = (state["password_type"] as? String)?.trim()?.toIntOrNull() ?: 0
        val encoded = encodePassword(username, password, passwordType)
        val result = post(
            "user/login",
            linkedMapOf<String, Any?>(
                "Username" to username,
                "Password" to encoded,
                "password_type" to passwordType
            ),
            refreshCsrf = true
        )
        return result == "OK"
    }

    suspend fun logout() {
        try {
            post("user/logout", mapOf("Logout" to 1))
        } catch (_: Exception) {
            // El cierre de sesión nunca debe romper el cierre de la app.
        }
    }

    /**
     * Cambia la contraseña de administración del router (POST
     * api/user/password, como «Modify Password» del panel web:
     * Advanced > System > Modify Password).
     *
     * Carga útil: `password_type` (el de state-login, como en el
     * login) + `current_password`, `new_password` y
     * `confirm_password`, los tres cifrados con el mismo esquema
     * que el login ([encodePassword]).
     *
     * El router cierra la sesión al cambiar la contraseña (lo dice
     * la propia documentación de Huawei), así que el llamador debe
     * volver a entrar con la nueva ([RouterSession] lo hace).
     * Errores del router: 108002 = contraseña actual incorrecta,
     * 108007 = demasiados intentos, 115002 = no se pudo modificar.
     * La carga útil no está en huawei-lte-api 2.0.1 (no tiene
     * cambio de contraseña): se validará contra el E8372h-153 en
     * la Fase 5.
     */
    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean {
        val state = stateLogin()
        val passwordType = (state["password_type"] as? String)?.trim()?.toIntOrNull() ?: 0
        val result = post(
            "user/password",
            linkedMapOf<String, Any?>(
                "password_type" to passwordType,
                "current_password" to encodePassword(username, currentPassword, passwordType),
                "new_password" to encodePassword(username, newPassword, passwordType),
                "confirm_password" to encodePassword(username, newPassword, passwordType)
            )
        )
        return result == "OK"
    }

    private fun encodePassword(user: String, pass: String?, passwordType: Int): String {
        if (pass.isNullOrEmpty()) return ""
        if (passwordType == 4) { // SHA256
            val sha = MessageDigest.getInstance("SHA-256")
            val passHashHex = sha.digest(pass.toByteArray(Charsets.UTF_8))
                // Byte con signo: "%02x" directo extiende el signo
                // (0xFF → "ffffffff") y el hash sale mal.
                .joinToString("") { "%02x".format(it.toInt() and 0xFF) }
            val concentrated = user.toByteArray(Charsets.UTF_8) +
                Base64.getEncoder().encode(passHashHex.toByteArray(Charsets.US_ASCII)) +
                (csrfTokens.firstOrNull() ?: "").toByteArray(Charsets.UTF_8)
            val finalHex = sha.digest(concentrated)
                .joinToString("") { "%02x".format(it.toInt() and 0xFF) }
            return Base64.getEncoder().encodeToString(finalHex.toByteArray(Charsets.US_ASCII))
        }
        return Base64.getEncoder().encodeToString(pass.toByteArray(Charsets.UTF_8))
    }

    // ---- GET / POST ----

    private fun tokenHeaders(): Map<String, String> {
        if (csrfTokens.size == 1) {
            return mapOf("__RequestVerificationToken" to csrfTokens[0])
        }
        return emptyMap()
    }

    private fun collectResponseTokens(headers: okhttp3.Headers) {
        val one = headers["__RequestVerificationTokenone"]
        val two = headers["__RequestVerificationTokentwo"]
        val single = headers["__RequestVerificationToken"]
        if (one != null) {
            csrfTokens.add(one)
            if (two != null) csrfTokens.add(two)
        } else if (single != null) {
            csrfTokens.add(single)
        }
    }

    private fun buildUrl(endpoint: String): String = baseUrl + "api/" + endpoint.trimStart('/')

    /** GET api/{endpoint}. timeoutSeconds = null usa el de la sesión. */
    suspend fun get(endpoint: String, timeoutSeconds: Double? = null): Map<String, Any?> {
        return withContext(Dispatchers.IO) {
            val client = if (timeoutSeconds != null) {
                defaultClient.newBuilder()
                    .connectTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
                    .readTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
                    .build()
            } else defaultClient
            val builder = Request.Builder().url(buildUrl(endpoint)).get()
            for ((k, v) in tokenHeaders()) builder.header(k, v)
            client.newCall(builder.build()).execute().use { response ->
                val body = response.body?.bytes() ?: ByteArray(0)
                if (!response.isSuccessful) {
                    // La librería Python no hace raise_for_status en GET:
                    // parsea el cuerpo y deja que el <error> del XML mande.
                    when (val parsed = parseHuaweiXml(body)) {
                        is HuaweiResponse.ApiError ->
                            if (parsed.code != 100005) throw RouterApiException(parsed.code, parsed.message)
                        is HuaweiResponse.Ok -> { /* cuerpo válido pese al estado HTTP */ }
                    }
                    throw HttpStatusException(response.code, "HTTP ${response.code}")
                }
                collectResponseTokens(response.headers)
                when (val parsed = parseHuaweiXml(body)) {
                    is HuaweiResponse.Ok -> parsed.data
                    is HuaweiResponse.ApiError -> throw RouterApiException(parsed.code, parsed.message)
                }
            }
        }
    }

    /** POST api/{endpoint} con cuerpo XML <request>. Devuelve "OK" o el texto. */
    suspend fun post(
        endpoint: String,
        data: Map<String, Any?>? = null,
        refreshCsrf: Boolean = false,
        encrypted: Boolean = false,
        timeoutSeconds: Double? = null
    ): String {
        return when (
            val parsed = postInternal(endpoint, data, refreshCsrf, encrypted, timeoutSeconds, retried = false)
        ) {
            is HuaweiResponse.Ok -> "OK"
            is HuaweiResponse.ApiError -> throw RouterApiException(parsed.code, parsed.message)
        }
    }

    /**
     * POST api/{endpoint} que devuelve datos (como `sms/sms-list`):
     * mismo envío que [post], pero devuelve el mapa parseado en vez
     * de «OK» (en la librería Python es `post_get`).
     */
    suspend fun postGet(
        endpoint: String,
        data: Map<String, Any?>? = null,
        refreshCsrf: Boolean = false,
        encrypted: Boolean = false,
        timeoutSeconds: Double? = null
    ): Map<String, Any?> {
        return when (
            val parsed = postInternal(endpoint, data, refreshCsrf, encrypted, timeoutSeconds, retried = false)
        ) {
            is HuaweiResponse.Ok -> parsed.data
            is HuaweiResponse.ApiError -> throw RouterApiException(parsed.code, parsed.message)
        }
    }

    private suspend fun postInternal(
        endpoint: String,
        data: Map<String, Any?>?,
        refreshCsrf: Boolean,
        encrypted: Boolean,
        timeoutSeconds: Double?,
        retried: Boolean
    ): HuaweiResponse {
        return withContext(Dispatchers.IO) {
            val client = if (timeoutSeconds != null) {
                defaultClient.newBuilder()
                    .connectTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
                    .readTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
                    .build()
            } else defaultClient
            val xmlBytes = buildRequestXml(data)
            val bodyBytes: ByteArray
            val contentType: String
            val extraHeaders = mutableMapOf<String, String>()
            if (encrypted) {
                bodyBytes = rsaEncrypt(xmlBytes, getRsaPadding())
                contentType = "application/x-www-form-urlencoded; charset=UTF-8;enc"
                extraHeaders["encrypt_transmit"] = "encrypt_transmit"
            } else {
                bodyBytes = xmlBytes
                contentType = "application/xml"
            }
            val token = if (csrfTokens.size > 1) csrfTokens.removeAt(0) else csrfTokens.firstOrNull()
            val builder = Request.Builder().url(buildUrl(endpoint))
                .post(bodyBytes.toRequestBody(contentType.toMediaType()))
                .header("Content-Type", contentType)
            if (token != null) builder.header("__RequestVerificationToken", token)
            for ((k, v) in extraHeaders) builder.header(k, v)
            val result: HuaweiResponse
            client.newCall(builder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    throw HttpStatusException(response.code, "HTTP ${response.code}")
                }
                // refresh_csrf limpia ANTES de recoger los tokens nuevos
                // (como Session._post de la librería).
                if (refreshCsrf) csrfTokens.clear()
                collectResponseTokens(response.headers)
                val body = response.body?.bytes() ?: ByteArray(0)
                result = parseHuaweiXml(body)
            }
            if (result is HuaweiResponse.ApiError && result.code == 125002 && !retried) {
                // Error CSRF: recargar la sesión y reintentar una vez (como la librería).
                reload()
                return@withContext postInternal(endpoint, data, refreshCsrf, encrypted, timeoutSeconds, retried = true)
            }
            result
        }
    }

    /** GET crudo con timeout de 1 s (lecturas extra del escáner). */
    suspend fun getShortTimeout(endpoint: String): Map<String, Any?> {
        return withContext(Dispatchers.IO) {
            val builder = Request.Builder().url(buildUrl(endpoint)).get()
            for ((k, v) in tokenHeaders()) builder.header(k, v)
            shortTimeoutClient.newCall(builder.build()).execute().use { response ->
                val body = response.body?.bytes() ?: ByteArray(0)
                if (!response.isSuccessful) {
                    when (val parsed = parseHuaweiXml(body)) {
                        is HuaweiResponse.ApiError ->
                            if (parsed.code != 100005) throw RouterApiException(parsed.code, parsed.message)
                        is HuaweiResponse.Ok -> { /* cuerpo válido pese al estado HTTP */ }
                    }
                    throw HttpStatusException(response.code, "HTTP ${response.code}")
                }
                when (val parsed = parseHuaweiXml(body)) {
                    is HuaweiResponse.Ok -> parsed.data
                    is HuaweiResponse.ApiError -> throw RouterApiException(parsed.code, parsed.message)
                }
            }
        }
    }

    // ---- cifrado RSA (POST cifrados; no se usa en el login) ----

    private suspend fun getPublicKey(): Map<String, Any?> {
        if (encryptionKey == null) encryptionKey = get("webserver/publickey")
        return encryptionKey!!
    }

    private suspend fun getRsaPadding(): Int {
        val state = get("user/state-login")
        return (state["rsapadingtype"] as? String)?.trim()?.toIntOrNull() ?: 0
    }

    /** Cifra datos como Tools.rsa_encrypt: base64 en bloques de 245
     * (PKCS#1 v1.5) o 214 (OAEP) bytes, RSA, salida en hex. */
    suspend fun rsaEncrypt(data: ByteArray, padding: Int): ByteArray {
        val key = getPublicKey()
        val rsaE = key["encpubkeye"] as? String
        val rsaN = key["encpubkeyn"] as? String
        if (rsaN.isNullOrEmpty() || rsaE.isNullOrEmpty()) {
            throw IllegalStateException("No pub key was found")
        }
        return rsaEncryptWithKey(rsaE, rsaN, data, padding)
    }

    fun rsaEncryptWithKey(rsaE: String, rsaN: String, data: ByteArray, padding: Int): ByteArray {
        val transformation = when (padding) {
            0 -> "RSA/ECB/PKCS1Padding"
            1 -> "RSA/ECB/OAEPWithSHA-1AndMGF1Padding"
            else -> throw IllegalArgumentException("Unknown rsa_padding value $padding")
        }
        val blockSize = if (padding == 0) 245 else 214
        val modulus = BigInteger(rsaN, 16)
        val exponent = BigInteger(rsaE, 16)
        val publicKey = KeyFactory.getInstance("RSA")
            .generatePublic(RSAPublicKeySpec(modulus, exponent))
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        val b64 = Base64.getEncoder().encode(data)
        val out = StringBuilder()
        var offset = 0
        while (offset < b64.size) {
            val chunk = b64.copyOfRange(offset, minOf(offset + blockSize, b64.size))
            out.append(cipher.doFinal(chunk).joinToString("") { "%02x".format(it.toInt() and 0xFF) })
            offset += blockSize
        }
        var hex = out.toString()
        if (hex.length % 2 == 1) hex = "0$hex"
        return hex.toByteArray(Charsets.US_ASCII)
    }

    // ---- autoprueba de cifrado ----

    /**
     * Comprueba que el cifrado funciona en esta build, como
     * library_self_test() de Python: XML de muestra y RSA con ambos
     * paddings (módulo de prueba "c" + "f"*511, exponente "10001").
     * Devuelve líneas de informe; lanza excepción si algo falla.
     */
    fun cryptoSelfTest(): List<String> {
        val parsed = parseHuaweiXml(
            "<response><SignalIcon>5</SignalIcon></response>".toByteArray(Charsets.UTF_8)
        )
        val ok = parsed as? HuaweiResponse.Ok
        check(ok?.data?.get("SignalIcon") == "5") { "XML: unexpected result $parsed" }
        val testN = "c" + "f".repeat(511)
        val testE = "10001"
        for ((padding, name) in listOf(0 to "PKCS#1 v1.5", 1 to "OAEP")) {
            val first = rsaEncryptWithKey(testE, testN, "Hua4GMon".toByteArray(Charsets.UTF_8), padding)
            val second = rsaEncryptWithKey(testE, testN, "Hua4GMon".toByteArray(Charsets.UTF_8), padding)
            check(first.size == 512 && first.contentEquals(second).not()) {
                "RSA $name: unexpected ciphertext"
            }
        }
        return listOf("huawei-lte-api 2.0.1 (port)", "XML: OK", "RSA PKCS#1 v1.5 + OAEP: OK")
    }

    suspend fun close() {
        logout()
    }
}
