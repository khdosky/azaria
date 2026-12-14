package com.albaniyzaria.audio.model

import kotlinx.serialization.Serializable

@Serializable
data class AudioCatalogue(
    val appName: String = "Albaniy Zaria",
    val subtitle: String = "The Scholarly Audio Archive",
    val reciter: String = "Sheikh Albaniy Zaria",
    val collections: List<AudioCollection> = emptyList()
)

@Serializable
data class AudioCollection(
    val id: String,
    val title: String,
    val description: String = "",
    val category: String = "Audio Library",
    val coverImage: String? = null,
    val tracks: List<AudioTrack> = emptyList()
)

@Serializable
data class AudioTrack(
    val id: String,
    val title: String,
    val trackNumber: Int = 1,
    val audioUrl: String,
    val reciter: String = "Sheikh Albaniy Zaria"
)
