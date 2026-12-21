package com.hur.translator.core

/** Engines sit behind interfaces so any of them can be replaced without touching the UI. */
data class Language(val code: String, val name: String)

interface TranslationEngine {
    val languages: List<Language>
    suspend fun download(code: String)
    suspend fun delete(code: String)
    suspend fun translate(text: String, from: String, to: String): String
}

interface SpeechRecognizer {
    suspend fun transcribe(pcm16kMono: FloatArray, language: String?): String
}

interface Speaker {
    fun isAvailableOffline(code: String): Boolean
    fun speak(text: String, code: String, rate: Float)
    fun stop()
}
