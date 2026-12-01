package io.github.yaniel375.hua4gmonnueva.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Historial SMS persistente en el teléfono: un SMS guardado, con
 * fecha y hora, para que la conversación sobreviva al cierre de la
 * app (como Huawei HiLink).
 *
 * Se guarda en `sms-history.json`, en el almacenamiento interno
 * privado de la app (sin permisos nuevos y sin dependencias nuevas:
 * `org.json` viene en Android). No es SharedPreferences (eso solo
 * guarda claves simples) ni Room (sería una dependencia nueva con
 * su plugin y su migración para una sola tabla de texto).
 *
 * Reglas del historial:
 * - Recibidos y enviados, organizados por número y en orden
 *   cronológico (la fecha es la del módem, «yyyy-MM-dd HH:mm:ss»).
 * - Sin duplicados: un mensaje del módem se identifica por
 *   (buzón, índice); un enviado solo local, por
 *   (número, fecha, contenido).
 * - Los índices del módem se reutilizan tras borrar: si un índice
 *   trae otro contenido, el del módem manda y sustituye al viejo.
 * - Lo que se borra en el módem se borra del historial; lo enviado
 *   solo local se conserva hasta que el buzón de enviados del módem
 *   lo traiga (entonces adopta su índice).
 */
data class StoredSms(
    val phone: String,
    val content: String,
    val date: String,
    val outgoing: Boolean,
    val modemIndex: Int?,
    val isRead: Boolean
)

class SmsStore(context: Context) {
    private val file: File = File(context.filesDir, "sms-history.json")
    private val mutex = Mutex()

    /** Historial guardado, ordenado por fecha (el más viejo primero). */
    suspend fun load(): List<StoredSms> = mutex.withLock {
        withContext(Dispatchers.IO) { readLocked() }
    }

    /**
     * Guarda un enviado local justo después de que el módem confirme
     * el envío. No se guarda nada antes: un envío fallido no deja
     * rastro en el historial.
     */
    suspend fun saveSent(phone: String, content: String, date: String) {
        mutex.withLock {
            val all = withContext(Dispatchers.IO) { readLocked() }.toMutableList()
            val item = StoredSms(
                phone = phone,
                content = content,
                date = date,
                outgoing = true,
                modemIndex = null,
                isRead = true
            )
            if (all.none { it.key() == item.key() }) all += item
            withContext(Dispatchers.IO) { writeLocked(all.sortedBy { it.date }) }
        }
    }

    /**
     * Sincroniza el historial con los dos buzones del módem
     * (recibidos y enviados, ya paginados hasta agotar). Devuelve el
     * historial resultante y lo deja guardado.
     */
    suspend fun sync(inbox: List<SmsMessage>, outbox: List<SmsMessage>): List<StoredSms> =
        mutex.withLock {
            val current = withContext(Dispatchers.IO) { readLocked() }
            val modem = inbox.map { it.toStored(outgoing = false) } +
                outbox.map { it.toStored(outgoing = true) }
            val modemKeys = modem.map { it.key() }.toSet()
            // Se conservan los enviados solo locales y los mensajes del
            // módem que siguen en él; lo borrado en el módem se va.
            val kept = current.filter { it.modemIndex == null || it.key() in modemKeys }
            val byKey = kept.associateBy { it.key() }.toMutableMap()
            // Los enviados locales adoptan el índice del módem cuando
            // el buzón de enviados ya los trae (mismo número y
            // contenido, en el mismo minuto: la fecha del módem es la
            // del envío y la local la de la confirmación, que puede
            // caer un segundo después).
            for (local in kept.filter { it.modemIndex == null }) {
                val match = modem.firstOrNull { item ->
                    item.outgoing && item.phone == local.phone &&
                        item.content == local.content &&
                        item.date.take(16) == local.date.take(16)
                }
                if (match != null) {
                    byKey.remove(local.key())
                    byKey[match.key()] = match
                }
            }
            // Lo del módem manda: sustituye al viejo con el mismo índice.
            for (item in modem) byKey[item.key()] = item
            val merged = byKey.values.sortedBy { it.date }
            withContext(Dispatchers.IO) { writeLocked(merged) }
            merged
        }

    /** Quita del historial un mensaje borrado en el módem. */
    suspend fun removeByModemIndex(index: Int, outgoing: Boolean) {
        mutex.withLock {
            val all = withContext(Dispatchers.IO) { readLocked() }
            val kept = all.filterNot { it.modemIndex == index && it.outgoing == outgoing }
            if (kept.size != all.size) withContext(Dispatchers.IO) { writeLocked(kept) }
        }
    }

    /**
     * Marca como leídos los recibidos de un número, en local (sin
     * conexión al módem no hay `sms/set-read` que enviar).
     * Devuelve cuántos se marcaron. Al reconectar, el módem manda:
     * la sincronización repone el estado real y el hilo se marca
     * entonces de verdad.
     */
    suspend fun markThreadRead(phone: String): Int = mutex.withLock {
        val all = withContext(Dispatchers.IO) { readLocked() }
        var marked = 0
        val updated = all.map {
            if (!it.outgoing && it.phone == phone && !it.isRead) {
                marked++
                it.copy(isRead = true)
            } else it
        }
        if (marked > 0) withContext(Dispatchers.IO) { writeLocked(updated) }
        marked
    }

    /** Marca como leídos los recibidos con estos índices del módem. */
    suspend fun markReadByIndexes(indexes: Set<Int>) {
        if (indexes.isEmpty()) return
        mutex.withLock {
            val all = withContext(Dispatchers.IO) { readLocked() }
            var changed = false
            val updated = all.map {
                if (!it.outgoing && it.modemIndex in indexes && !it.isRead) {
                    changed = true
                    it.copy(isRead = true)
                } else it
            }
            if (changed) withContext(Dispatchers.IO) { writeLocked(updated) }
        }
    }

    /** Quita del historial un enviado solo local. */
    suspend fun removeLocalSent(phone: String, date: String, content: String) {
        mutex.withLock {
            val all = withContext(Dispatchers.IO) { readLocked() }
            val kept = all.filterNot {
                it.modemIndex == null && it.phone == phone &&
                    it.date == date && it.content == content
            }
            if (kept.size != all.size) withContext(Dispatchers.IO) { writeLocked(kept) }
        }
    }

    private fun StoredSms.key(): String = if (modemIndex != null) {
        "${if (outgoing) "out" else "in"}:$modemIndex"
    } else {
        "local:$phone|$date|$content"
    }

    private fun SmsMessage.toStored(outgoing: Boolean) = StoredSms(
        phone = phone,
        content = content,
        date = date,
        outgoing = outgoing,
        modemIndex = index,
        // Los enviados ya se enviaron: siempre leídos. El buzón de
        // enviados trae Smstat 3, que parseSmsList lee como no leído.
        isRead = if (outgoing) true else isRead
    )

    private fun readLocked(): List<StoredSms> {
        if (!file.exists()) return emptyList()
        return try {
            val array = JSONArray(file.readText())
            (0 until array.length()).mapNotNull { i ->
                val obj = array.optJSONObject(i) ?: return@mapNotNull null
                StoredSms(
                    phone = obj.optString("phone"),
                    content = obj.optString("content"),
                    date = obj.optString("date"),
                    outgoing = obj.optBoolean("outgoing"),
                    modemIndex = obj.optInt("index", -1).takeIf { it >= 0 },
                    isRead = obj.optBoolean("read", true)
                )
            }.sortedBy { it.date }
        } catch (_: Exception) {
            // Un historial dañado no puede cerrar la app: se empieza
            // vacío, pero se conserva una copia (.bak) en vez de
            // perderlo en silencio (C-08).
            runCatching { file.renameTo(File(file.parentFile, "${file.name}.bak")) }
            emptyList()
        }
    }

    private fun writeLocked(messages: List<StoredSms>) {
        val array = JSONArray()
        for (item in messages) {
            array.put(
                JSONObject().apply {
                    put("phone", item.phone)
                    put("content", item.content)
                    put("date", item.date)
                    put("outgoing", item.outgoing)
                    put("index", item.modemIndex ?: -1)
                    put("read", item.isRead)
                }
            )
        }
        // Escritura atómica (C-08): si la app muere a mitad de
        // escritura, el historial viejo sigue intacto. Antes
        // `file.writeText` directo podía dejar sms-history.json
        // truncado y perder el historial entero. `renameTo` es
        // atómico en el mismo sistema de archivos y existe desde
        // API 1 (`Files.move` exigiría API 26; minSdk es 24).
        val tmp = File(file.parentFile, "${file.name}.tmp")
        tmp.writeText(array.toString())
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
    }
}
