package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SoundManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isMuted = false

    private val positivePhrases = listOf(
        "Bravo !",
        "Bien !",
        "Tu me surprends !",
        "Waw, magnifique !",
        "Continue !",
        "Continue comme ça !",
        "Super travail !",
        "Excellent !",
        "Trop fort !",
        "C'est parfait !",
        "Génial !",
        "Quelle intelligence !",
        "Formidable !",
        "Tu es un as des calculs !",
        "Impeccable !",
        "Très bien joué !",
        "Tu progresses à grands pas !",
        "Exactement !",
        "Champion !",
        "Tu es très fort !"
    )

    private val retryPhrases = listOf(
        "Hein ? Regarde bien et continue !",
        "Presque ! Tu vas y arriver !",
        "Courage, continue !",
        "Attention aux retenues, réessaie !",
        "Ne t'inquiète pas, prends ton temps et continue !",
        "Tu y es presque, vérifie tes chiffres !",
        "Ce n'est rien, on apprend à chaque essai !",
        "Prends une bonne respiration et réessaie !",
        "Regarde bien chaque colonne !",
        "Allez champion, tu peux le faire !",
        "Concentre-toi, la prochaine sera la bonne !",
        "Courage, recompte doucement !"
    )

    private val streakPhrases = listOf(
        "Tu me surprends ! Quelle vitesse !",
        "Waw ! Une série impressionnante !",
        "Bravo, quel enchaînement !",
        "Incroyable ! Tu es inarrêtable !",
        "Waw ! Tu maîtrises parfaitement !",
        "Superbe série de victoires !"
    )

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.FRENCH)
                    if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                        isTtsReady = true
                        tts?.setPitch(1.25f) // Cheerful, warm and child-friendly tone
                        tts?.setSpeechRate(1.02f)
                    }
                }
            }
        } catch (_: Exception) {
            isTtsReady = false
        }
    }

    /**
     * Prononce directement une voix d'encouragement ou d'invite bienveillante,
     * sans aucun bip sonore préalable.
     */
    fun playEncouragement(isSuccess: Boolean, customPhrase: String? = null) {
        if (isMuted) return

        val textToSpeak = customPhrase ?: if (isSuccess) {
            positivePhrases.random()
        } else {
            retryPhrases.random()
        }

        speak(textToSpeak)
    }

    /**
     * Voix d'encouragement spéciale lors de séries ou de combos réussis.
     */
    fun playStreakEncouragement() {
        if (isMuted) return
        speak(streakPhrases.random())
    }

    /**
     * Synthèse vocale naturelle et fluide.
     */
    fun speak(text: String) {
        if (isMuted) return
        try {
            if (isTtsReady && tts != null) {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_${System.currentTimeMillis()}")
            }
        } catch (_: Exception) {}
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            try {
                tts?.stop()
            } catch (_: Exception) {}
        }
    }

    fun isMuted(): Boolean = isMuted

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        if (isMuted) {
            try {
                tts?.stop()
            } catch (_: Exception) {}
        }
        return isMuted
    }

    fun destroy() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}
