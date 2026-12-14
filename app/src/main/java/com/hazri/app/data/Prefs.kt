package com.hazri.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("hazri", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val _state = MutableStateFlow(read())
    val state: StateFlow<Settings> = _state.asStateFlow()
    val now: Settings get() = _state.value

    private fun read(): Settings {
        val raw = sp.getString(KEY, null) ?: return Settings()
        return try {
            json.decodeFromString(Settings.serializer(), raw)
        } catch (e: Exception) {
            Settings()
        }
    }

    @Synchronized
    fun update(block: (Settings) -> Settings) {
        val next = block(_state.value)
        if (next == _state.value) return
        _state.value = next
        sp.edit().putString(KEY, json.encodeToString(Settings.serializer(), next)).apply()
    }

    fun toJson(): String = json.encodeToString(Settings.serializer(), _state.value)

    /** Settings from a backup, keeping this phone's language choice and Google connection. */
    fun restoreFrom(raw: String) {
        val s = try {
            json.decodeFromString(Settings.serializer(), raw)
        } catch (e: Exception) {
            return
        }
        update { cur ->
            s.copy(
                lang = cur.lang ?: s.lang,
                driveEmail = cur.driveEmail,
                driveLastMs = cur.driveLastMs,
                driveStatus = cur.driveStatus,
            )
        }
    }

    private companion object {
        const val KEY = "settings"
    }
}
