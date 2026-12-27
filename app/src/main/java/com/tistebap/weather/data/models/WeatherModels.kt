package com.tistebap.weather.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeoLocation(
    val id: Long? = null,
    val name: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val country: String? = null,
    @SerialName("admin1") val admin1: String? = null
)

@Serializable
data class GeoSearchResponse(
    val results: List<GeoLocation>? = null
)

@Serializable
data class CurrentWeather(
    val time: String? = null,
    @SerialName("temperature_2m") val temperature2m: Double? = null,
    @SerialName("weather_code") val weatherCode: Int? = null
)

@Serializable
data class HourlyWeather(
    val time: List<String>? = null,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int>? = null,
    @SerialName("precipitation") val precipitation: List<Double>? = null,
    @SerialName("temperature_2m") val temperature2m: List<Double>? = null,
    @SerialName("weather_code") val weatherCode: List<Int>? = null
)

@Serializable
data class ForecastResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    val current: CurrentWeather? = null,
    val hourly: HourlyWeather? = null
)

data class WeatherUiState(
    val cityName: String = "",
    val temperature: Double? = null,
    val weatherCode: Int? = null,
    val conditionLabel: String = "",
    val precipitationChance: Int? = null,
    val hourlyForecast: List<HourlyItem> = emptyList(),
    val isRaining: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class HourlyItem(
    val time: String,
    val temperature: Double?,
    val precipitationProbability: Int?,
    val weatherCode: Int?
)
