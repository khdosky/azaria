package com.albaniyzaria.audio.data

import android.content.Context
import com.albaniyzaria.audio.model.AudioCatalogue
import kotlinx.serialization.json.Json

class CatalogueRepository(private val context: Context) {
    private val parser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun load(): AudioCatalogue {
        val jsonText = context.assets.open("catalogue.json")
            .bufferedReader()
            .use { it.readText() }
        return parser.decodeFromString<AudioCatalogue>(jsonText)
    }
}
