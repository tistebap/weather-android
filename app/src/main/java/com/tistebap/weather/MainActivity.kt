package com.tistebap.weather

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.tistebap.weather.data.WeatherRepository
import com.tistebap.weather.data.models.WeatherUiState
import com.tistebap.weather.notification.RainAlertWorker
import com.tistebap.weather.ui.WeatherScreen
import com.tistebap.weather.ui.theme.WeatherAndroidTheme
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    private val repository = WeatherRepository()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermission()

        setContent {
            WeatherAndroidTheme {
                var uiState by remember { mutableStateOf(WeatherUiState(isLoading = true)) }

                LaunchedEffect(Unit) {
                    loadWeather { newState -> uiState = newState }
                    scheduleRainAlert()
                }

                WeatherScreen(state = uiState)
            }
        }
    }

    private fun loadWeather(onState: (WeatherUiState) -> Unit) {
        lifecycleScope.launch {
            onState(WeatherUiState(isLoading = true))
            try {
                val state = repository.getForecast(
                    latitude = 48.8566,
                    longitude = 2.3522
                )
                onState(state.copy(cityName = "Paris, France"))
            } catch (e: Exception) {
                onState(WeatherUiState(errorMessage = e.message ?: "Erreur"))
            }
        }
    }

    private fun scheduleRainAlert() {
        val request = PeriodicWorkRequestBuilder<RainAlertWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "rain_alert_work",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
