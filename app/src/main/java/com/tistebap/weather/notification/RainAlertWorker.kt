package com.tistebap.weather.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tistebap.weather.R
import com.tistebap.weather.data.WeatherRepository

class RainAlertWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val appContext: Context = context

    override suspend fun doWork(): Result {
        val latitude = inputData.getDouble("latitude", 48.8566)
        val longitude = inputData.getDouble("longitude", 2.3522)
        val cityName = inputData.getString("cityName") ?: "votre ville"

        return try {
            val repository = WeatherRepository()
            val state = repository.getForecast(latitude, longitude)

            if (state.isRaining) {
                showRainNotification(cityName, state.precipitationChance)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showRainNotification(cityName: String, precipitationChance: Int?) {
        val channelId = "rain_alert_channel"
        val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                appContext.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = appContext.getString(R.string.notification_channel_description)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentTitle(appContext.getString(R.string.rain_alert_title))
            .setContentText(
                "$cityName : ${appContext.getString(R.string.rain_alert_text)} " +
                    "Probabilité : ${precipitationChance ?: 0}%"
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (appContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(appContext).notify(1001, notification)
            }
        } else {
            NotificationManagerCompat.from(appContext).notify(1001, notification)
        }
    }
}
