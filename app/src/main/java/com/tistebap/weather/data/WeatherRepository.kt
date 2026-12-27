package com.tistebap.weather.data

import com.tistebap.weather.data.models.CurrentWeather
import com.tistebap.weather.data.models.ForecastResponse
import com.tistebap.weather.data.models.GeoSearchResponse
import com.tistebap.weather.data.models.HourlyItem
import com.tistebap.weather.data.models.HourlyWeather
import com.tistebap.weather.data.models.WeatherUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

class WeatherRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private val geoEncodingUrl = "https://geocoding-api.open-meteo.com/v1/search"
    private val forecastUrl = "https://api.open-meteo.com/v1/forecast"

    suspend fun searchCity(query: String): List<com.tistebap.weather.data.models.GeoLocation> = withContext(Dispatchers.IO) {
        val url = "$geoEncodingUrl?name=${encode(query)}&count=5&language=fr&format=json"
        val response = httpGet(url)
        if (response.first == 200) {
            json.decodeFromString<GeoSearchResponse>(response.second)?.results ?: emptyList()
        } else {
            emptyList()
        }
    }

    suspend fun getForecast(latitude: Double, longitude: Double): WeatherUiState = withContext(Dispatchers.IO) {
        try {
            val url = buildString {
                append(forecastUrl)
                append("?latitude=$latitude")
                append("&longitude=$longitude")
                append("&current=temperature_2m,weather_code")
                append("&hourly=temperature_2m,precipitation_probability,precipitation,weather_code")
                append("&forecast_days=1")
                append("&timezone=auto")
            }
            val response = httpGet(url)
            if (response.first == 200) {
                val forecast = json.decodeFromString<ForecastResponse>(response.second)
                mapToUiState(forecast)
            } else {
                WeatherUiState(errorMessage = "Erreur API: ${response.first}")
            }
        } catch (e: Exception) {
            WeatherUiState(errorMessage = e.message ?: "Erreur inconnue")
        }
    }

    private fun mapToUiState(forecast: ForecastResponse): WeatherUiState {
        val current = forecast.current
        val hourly = forecast.hourly

        val hourlyItems = mutableListOf<HourlyItem>()
        var maxPrecipitationProb = 0
        var isRaining = false

        if (hourly?.time != null && hourly.precipitationProbability != null) {
            for (i in hourly.time.indices) {
                val prob = hourly.precipitationProbability.getOrNull(i) ?: 0
                if (prob > maxPrecipitationProb) maxPrecipitationProb = prob
                if (prob >= 50) isRaining = true
                hourlyItems.add(
                    HourlyItem(
                        time = hourly.time[i].substringAfter("T").take(5),
                        temperature = hourly.temperature2m?.getOrNull(i),
                        precipitationProbability = prob,
                        weatherCode = hourly.weatherCode?.getOrNull(i)
                    )
                )
            }
        }

        return WeatherUiState(
            temperature = current?.temperature2m,
            weatherCode = current?.weatherCode,
            conditionLabel = weatherCodeToLabel(current?.weatherCode),
            precipitationChance = maxPrecipitationProb,
            hourlyForecast = hourlyItems.take(12),
            isRaining = isRaining
        )
    }

    private fun weatherCodeToLabel(code: Int?): String {
        return when (code) {
            0 -> "Ciel dégagé"
            1, 2, 3 -> "Nuageux"
            45, 48 -> "Brouillard"
            51, 53, 55 -> "Bruine"
            56, 57 -> "Bruine verglaçante"
            61, 63, 65 -> "Pluie"
            66, 67 -> "Pluie verglaçante"
            71, 73, 75 -> "Neige"
            77 -> "Grains de neige"
            80, 81, 82 -> "Averses"
            85, 86 -> "Averses de neige"
            95 -> "Orage"
            96, 99 -> "Orage avec grêle"
            else -> "Inconnu"
        }
    }

    private fun httpGet(urlString: String): Pair<Int, String> {
        val url = URL(urlString)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        return try {
            val code = conn.responseCode
            val stream = if (code == 200) conn.inputStream else conn.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            code to body
        } finally {
            conn.disconnect()
        }
    }

    private fun encode(s: String): String =
        java.net.URLEncoder.encode(s, "UTF-8")
}
