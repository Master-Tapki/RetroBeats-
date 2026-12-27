package com.retrobeats.app.data.model

data class RadioStation(
    val id: String,
    val name: String,
    val url: String,
    val favicon: String? = null,
    val country: String? = null,
    val tags: String? = null
)
