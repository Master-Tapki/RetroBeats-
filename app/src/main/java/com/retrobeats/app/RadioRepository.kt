package com.retrobeats.app

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Station(
    val id: String,
    val name: String,
    val url: String,
    val country: String?
)

private interface RadioApi {
    @GET("json/stations/topvote/50")
    suspend fun top(): List<RadioDto>

    @GET("json/stations/search")
    suspend fun search(@Query("name") name: String, @Query("limit") limit: Int = 50): List<RadioDto>
}

private data class RadioDto(
    @SerializedName("stationuuid") val id: String,
    val name: String,
    @SerializedName("url_resolved") val urlResolved: String?,
    val url: String,
    val country: String?
)

class RadioRepository {
    private val api: RadioApi = Retrofit.Builder()
        .baseUrl("https://de1.api.radio-browser.info/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RadioApi::class.java)

    suspend fun top(): List<Station> = api.top().mapNotNull { it.toStation() }

    suspend fun search(q: String): List<Station> =
        api.search(q).mapNotNull { it.toStation() }

    private fun RadioDto.toStation(): Station? {
        val link = urlResolved ?: url
        if (link.isBlank()) return null
        return Station(id, name, link, country)
    }
}
