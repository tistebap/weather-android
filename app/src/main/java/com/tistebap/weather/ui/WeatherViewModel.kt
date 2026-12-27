package com.tistebap.weather.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tistebap.weather.data.WeatherRepository
import com.tistebap.weather.data.models.WeatherUiState
import com.tistebap.weather.location.AppLocation
import com.tistebap.weather.location.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository()
    private val locationHelper = LocationHelper(application)

    private val _uiState = MutableStateFlow(WeatherUiState(isLoading = true))
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var currentLocation: AppLocation? = null

    fun loadWeather() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val location = locationHelper.getCurrentLocation()
                    ?: locationHelper.getLastLocation()
                if (location != null) {
                    currentLocation = location
                }

                val lat = currentLocation?.latitude ?: 48.8566
                val lon = currentLocation?.longitude ?: 2.3522
                val cityName = currentLocation?.cityName ?: "Paris, France"

                val state = repository.getForecast(latitude = lat, longitude = lon)
                _uiState.value = state.copy(cityName = cityName)
            } catch (e: Exception) {
                _uiState.value = WeatherUiState(
                    errorMessage = e.message ?: "Erreur inconnue",
                    cityName = currentLocation?.cityName ?: "Paris, France"
                )
            }
        }
    }

    fun getCurrentCoordinates(): Pair<Double, Double> {
        return (currentLocation?.latitude ?: 48.8566) to
            (currentLocation?.longitude ?: 2.3522)
    }

    fun getCurrentCityName(): String {
        return currentLocation?.cityName ?: "Paris, France"
    }
}
