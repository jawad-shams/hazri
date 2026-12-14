package com.hazri.app.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * All records in memory as a [StateFlow], saved to files/data/db.json after every change.
 * Writes happen in order on one background thread, through a temporary file, so a
 * half-written file never replaces a good one. Photos live in files/data/photos.
 */
class Store(context: Context) {
    private val dir = File(context.filesDir, "data").apply { mkdirs() }
    val photos: File = File(dir, "photos").apply { mkdirs() }
    private val file = File(dir, "db.json")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val io = CoroutineScope(SupervisorJob() + Executors.newSingleThreadExecutor().asCoroutineDispatcher())

    private val _db = MutableStateFlow(read())
    val db: StateFlow<Db> = _db.asStateFlow()
    val now: Db get() = _db.value

    /** Called after every change (used to schedule a Drive backup). */
    var onChange: (() -> Unit)? = null

    init {
        io.launch { cleanPhotos() }
    }

    private fun read(): Db {
        if (!file.exists()) return Db()
        return try {
            json.decodeFromString(Db.serializer(), file.readText())
        } catch (e: Exception) {
            // Keep the unreadable file aside instead of losing it.
            try {
                file.copyTo(File(dir, "db-unreadable-${System.currentTimeMillis()}.json"), overwrite = true)
            } catch (_: Exception) {
            }
            Db()
        }
    }

    @Synchronized
    fun update(block: (Db) -> Db) {
        val next = block(_db.value)
        if (next == _db.value) return
        _db.value = next
        val text = json.encodeToString(Db.serializer(), next)
        io.launch { write(text) }
        onChange?.invoke()
    }

    private fun write(text: String) {
        try {
            val tmp = File(dir, "db.json.tmp")
            tmp.writeText(text)
            if (!tmp.renameTo(file)) {
                file.delete()
                tmp.renameTo(file)
            }
        } catch (_: IOException) {
        }
    }

    /** Deletes photo files that no employee uses (left from cancelled edits or deleted employees). */
    private fun cleanPhotos() {
        val used = now.employees.mapNotNull { it.photo }.toSet()
        val cutoff = System.currentTimeMillis() - 10 * 60_000L
        photos.listFiles()?.forEach { f ->
            if (f.name !in used && f.lastModified() < cutoff) f.delete()
        }
    }

    // ------------------------------------------------------------------ backup file

    /** Writes everything (records, settings, photos) as a zip. Returns how many records it holds. */
    fun writeBackup(out: OutputStream, settingsJson: String): Int {
        val d = now
        ZipOutputStream(out).use { z ->
            z.putNextEntry(ZipEntry("db.json"))
            z.write(json.encodeToString(Db.serializer(), d).toByteArray())
            z.closeEntry()
            z.putNextEntry(ZipEntry("settings.json"))
            z.write(settingsJson.toByteArray())
            z.closeEntry()
            val used = d.employees.mapNotNull { it.photo }.toSet()
            photos.listFiles()?.filter { it.isFile && it.name in used }?.forEach { f ->
                z.putNextEntry(ZipEntry("photos/" + f.name))
                f.inputStream().use { it.copyTo(z) }
                z.closeEntry()
            }
        }
        return d.records
    }

    class Restored(val employees: Int, val settingsJson: String?)

    /** Replaces everything on this phone with a backup zip. */
    fun readBackup(input: InputStream): Restored {
        var dbText: String? = null
        var settings: String? = null
        val incoming = File(dir, "photos-incoming").apply { deleteRecursively(); mkdirs() }
        ZipInputStream(input).use { z ->
            while (true) {
                val e = z.nextEntry ?: break
                val name = e.name
                when {
                    name == "db.json" -> dbText = z.readBytes().decodeToString()
                    name == "settings.json" -> settings = z.readBytes().decodeToString()
                    name.startsWith("photos/") && !e.isDirectory -> {
                        val f = File(incoming, name.removePrefix("photos/"))
                        // Only plain file names, never paths that leave the folder.
                        if (f.parentFile?.canonicalPath == incoming.canonicalPath) {
                            f.outputStream().use { z.copyTo(it) }
                        }
                    }
                }
            }
        }
        val d = json.decodeFromString(Db.serializer(), dbText ?: throw IOException("Not a Hazri backup"))
        photos.deleteRecursively()
        if (!incoming.renameTo(photos)) {
            photos.mkdirs()
            incoming.listFiles()?.forEach { it.copyTo(File(photos, it.name), overwrite = true) }
            incoming.deleteRecursively()
        }
        photos.mkdirs()
        synchronized(this) {
            _db.value = d
        }
        val text = json.encodeToString(Db.serializer(), d)
        io.launch { write(text) }
        return Restored(d.active.size, settings)
    }
}
