package com.hazri.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.speech.tts.TextToSpeech
import com.hazri.app.Graph
import com.hazri.app.R
import java.util.Locale

/** Short sounds for every tap, so the owner knows something happened without reading. */
class Sounds(ctx: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val okId = pool.load(ctx, R.raw.snd_ok, 1)
    private val noId = pool.load(ctx, R.raw.snd_no, 1)
    private val coinId = pool.load(ctx, R.raw.snd_coin, 1)
    private val errId = pool.load(ctx, R.raw.snd_err, 1)
    private val tickId = pool.load(ctx, R.raw.snd_tick, 1)

    private fun play(id: Int) {
        if (Graph.prefs.now.sound) pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun ok() = play(okId)
    fun no() = play(noId)
    fun coin() = play(coinId)
    fun err() = play(errId)
    fun tick() = play(tickId)
}

/**
 * Spoken confirmations with the phone's text-to-speech. Urdu is spoken when the phone has an
 * Urdu voice (Google's speech engine offers one); otherwise only the sounds play.
 */
class Voice(ctx: Context) : TextToSpeech.OnInitListener {
    private val tts: TextToSpeech? = try {
        TextToSpeech(ctx.applicationContext, this)
    } catch (e: Exception) {
        null
    }
    @Volatile
    private var ready = false

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
    }

    private fun locale(lang: String): Locale = if (lang == "ur") Locale("ur", "PK") else Locale.US

    fun hasVoice(lang: String): Boolean {
        val t = tts ?: return false
        if (!ready) return false
        return try {
            t.isLanguageAvailable(locale(lang)) >= TextToSpeech.LANG_AVAILABLE
        } catch (e: Exception) {
            false
        }
    }

    fun say(text: String, lang: String) {
        if (!Graph.prefs.now.sound) return
        val t = tts ?: return
        if (!hasVoice(lang)) return
        try {
            t.language = locale(lang)
            t.setSpeechRate(0.95f)
            t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "hazri")
        } catch (_: Exception) {
        }
    }
}
