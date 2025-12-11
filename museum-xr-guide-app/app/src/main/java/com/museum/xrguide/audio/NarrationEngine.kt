package com.museum.xrguide.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.museum.xrguide.data.Exhibit
import java.util.Locale
import java.util.UUID

class NarrationEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val textToSpeech: TextToSpeech = TextToSpeech(appContext, this)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var ttsReady = false
    private var pendingScript: String? = null
    private var onNarrationFinished: (() -> Unit)? = null
    private var mediaPlayer: MediaPlayer? = null

    init {
        textToSpeech.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    onNarrationFinished?.invoke()
                    onNarrationFinished = null
                }
            }

            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    onNarrationFinished?.invoke()
                    onNarrationFinished = null
                }
            }
        })
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            textToSpeech.language = Locale("ru")
            pendingScript?.let { speakInternal(it) }
            pendingScript = null
        }
    }

    fun playNarration(exhibit: Exhibit, onFinished: () -> Unit) {
        stop()
        onNarrationFinished = onFinished

        if (exhibit.audioRes != null) {
            mediaPlayer = MediaPlayer.create(appContext, exhibit.audioRes).apply {
                setOnCompletionListener {
                    onNarrationFinished?.invoke()
                    onNarrationFinished = null
                    release()
                    mediaPlayer = null
                }
                start()
            }
        } else {
            speak(exhibit.narrationScript)
        }
    }

    private fun speak(script: String) {
        if (!ttsReady) {
            pendingScript = script
            return
        }
        speakInternal(script)
    }

    private fun speakInternal(script: String) {
        textToSpeech.speak(
            script,
            TextToSpeech.QUEUE_FLUSH,
            null,
            UUID.randomUUID().toString()
        )
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        textToSpeech.stop()
        onNarrationFinished = null
    }

    fun release() {
        stop()
        textToSpeech.shutdown()
    }
}
