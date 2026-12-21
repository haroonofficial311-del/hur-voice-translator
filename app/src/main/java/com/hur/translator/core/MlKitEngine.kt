package com.hur.translator.core

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.*
import kotlinx.coroutines.tasks.await
import java.util.Locale

object MlKitEngine : TranslationEngine {
    private val first = listOf("ur", "en", "ar", "hi", "fa", "zh", "fr", "de", "es", "tr", "ja", "ko")
    private val models get() = RemoteModelManager.getInstance()

    override val languages: List<Language> by lazy {
        TranslateLanguage.getAllLanguages()
            .map { Language(it, Locale(it).getDisplayLanguage(Locale.ENGLISH)) }
            .sortedWith(compareBy({ first.indexOf(it.code).let { i -> if (i < 0) first.size else i } }, { it.name }))
    }

    suspend fun downloaded(): Set<String> =
        models.getDownloadedModels(TranslateRemoteModel::class.java).await().map { it.language }.toSet()

    override suspend fun download(code: String) {
        models.download(TranslateRemoteModel.Builder(code).build(), DownloadConditions.Builder().build()).await()
    }

    override suspend fun delete(code: String) {
        models.deleteDownloadedModel(TranslateRemoteModel.Builder(code).build()).await()
    }

    /** Returns null when the language is unclear, romanised or unsupported. */
    suspend fun detect(text: String): String? {
        val client = LanguageIdentification.getClient()
        try {
            val tag = client.identifyLanguage(text).await()
            return if ("Latn" in tag) null else TranslateLanguage.fromLanguageTag(tag)
        } finally { client.close() }
    }

    override suspend fun translate(text: String, from: String, to: String): String {
        val client = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(from).setTargetLanguage(to).build()
        )
        try { return client.translate(text).await() } finally { client.close() }
    }
}
