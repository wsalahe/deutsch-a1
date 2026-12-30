package com.wsalahe.deutscha1.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale

class AudioPlayer(private val context: Context) {

    private var player: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pending: Pair<String, Boolean>? = null

    fun play(audioId: String, text: String, slow: Boolean = false): Boolean {
        stopPlayer()
        val path = "audio/" + audioId + ".mp3"
        try {
            val fd = context.assets.openFd(path)
            val mp = MediaPlayer()
            mp.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            fd.close()
            mp.setOnCompletionListener { it.release() }
            mp.prepare()
            if (slow) {
                val params = mp.playbackParams
                params.speed = 0.6f
                params.pitch = 1.0f
                mp.playbackParams = params
            }
            mp.start()
            player = mp
            return true
        } catch (e: Exception) {
            return speak(text, slow)
        }
    }

    private fun speak(text: String, slow: Boolean): Boolean {
        if (text.isBlank()) return false
        val rate = if (slow) 0.6f else 0.9f
        if (tts == null) {
            pending = text to slow
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                val t = tts
                if (ttsReady && t != null) {
                    t.language = Locale.GERMAN
                    val p = pending
                    if (p != null) {
                        t.setSpeechRate(if (p.second) 0.6f else 0.9f)
                        t.speak(p.first, TextToSpeech.QUEUE_FLUSH, null, "de")
                        pending = null
                    }
                }
            }
            return true
        }
        if (!ttsReady) return false
        tts?.setSpeechRate(rate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "de")
        return true
    }

    fun availableClips(): Set<String> {
        val out = HashSet<String>()
        try {
            val list = context.assets.list("audio") ?: return out
            for (name in list) {
                if (name.endsWith(".mp3")) out.add(name.removeSuffix(".mp3"))
            }
        } catch (e: Exception) {
        }
        return out
    }

    fun hasRecording(audioId: String): Boolean = try {
        context.assets.openFd("audio/" + audioId + ".mp3").use { true }
    } catch (e: Exception) {
        false
    }

    private fun stopPlayer() {
        try {
            player?.stop()
            player?.release()
        } catch (e: Exception) {
        }
        player = null
    }

    fun stop() {
        stopPlayer()
        try {
            tts?.stop()
        } catch (e: Exception) {
        }
    }

    fun release() {
        stop()
        try {
            tts?.shutdown()
        } catch (e: Exception) {
        }
        tts = null
    }
}
