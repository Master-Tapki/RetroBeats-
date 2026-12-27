package com.retrobeats.app.data.radio

import com.google.gson.annotations.SerializedName
import com.retrobeats.app.data.model.RadioStation
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private interface RadioApi {
    @GET("json/stations/topvote/50")
    suspend fun topStations(): List<RadioDto>

    @GET("json/stations/search")
    suspend fun search(
        @Query("name") name: String? = null,
        @Query("limit") limit: Int = 50
    ): List<RadioDto>
}

private data class RadioDto(
    @SerializedName("stationuuid") val id: String,
    val name: String,
    @SerializedName("url_resolved") val urlResolved: String?,
    val url: String,
    val favicon: String?,
    val country: String?,
    val tags: String?
)

class RadioRepository {
    private val api: RadioApi = Retrofit.Builder()
        .baseUrl("https://de1.api.radio-browser.info/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RadioApi::class.java)

    suspend fun topStations(): List<RadioStation> =
        api.topStations().mapNotNull { it.toModel() }

    suspend fun search(query: String): List<RadioStation> =
        api.search(name = query).mapNotNull { it.toModel() }

    private fun RadioDto.toModel(): RadioStation? {
        val stream = urlResolved ?: url
        if (stream.isBlank()) return null
        return RadioStation(
            id = id,
            name = name,
            url = stream,
            favicon = favicon,
            country = country,
            tags = tags
        )
    }
}
