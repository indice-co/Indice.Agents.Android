package gr.indice.agents.dex.models

import kotlinx.serialization.Serializable

@Serializable
data class WeatherModel(
    val city: String?,
    val country: String?,
    val condition: String?,
    val icon: String?,
    val temperature: Double?,
    val feelsLike: Double?,
    val humidity: Int?,
    val windSpeed: Double?,
    val observedAt: String?
)
