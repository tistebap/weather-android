package com.tistebap.weather.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.tistebap.weather.MainActivity
import com.tistebap.weather.R
import com.tistebap.weather.data.WeatherRepository
import com.tistebap.weather.location.LocationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WeatherWidgetProvider : AppWidgetProvider() {

    companion object {
        fun updateWidget(context: Context, appWidgetId: Int) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val views = RemoteViews(context.packageName, R.layout.weather_widget)

            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse("weather://widget/$appWidgetId")
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_city_name, pendingIntent)
            views.setOnClickPendingIntent(R.id.widget_temperature, pendingIntent)

            updateWidgetData(context, views, appWidgetId)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun updateWidgetData(context: Context, views: RemoteViews, appWidgetId: Int) {
            val scope = CoroutineScope(Dispatchers.Main)
            scope.launch {
                try {
                    val locationHelper = LocationHelper(context)
                    val location = locationHelper.getCurrentLocation()
                        ?: locationHelper.getLastLocation()

                    val lat = location?.latitude ?: 48.8566
                    val lon = location?.longitude ?: 2.3522
                    val cityName = location?.cityName ?: "Paris"

                    val repository = WeatherRepository()
                    val state = withContext(Dispatchers.IO) {
                        repository.getForecast(lat, lon)
                    }

                    views.setTextViewText(R.id.widget_city_name, cityName)
                    views.setTextViewText(
                        R.id.widget_temperature,
                        "${state.temperature?.toInt() ?: 0}°"
                    )
                    views.setTextViewText(R.id.widget_condition, state.conditionLabel)

                    if (state.isRaining) {
                        views.setViewVisibility(R.id.widget_rain_alert, android.view.View.VISIBLE)
                        views.setTextViewText(
                            R.id.widget_rain_alert,
                            "Pluie : ${state.precipitationChance ?: 0}%"
                        )
                    } else {
                        views.setViewVisibility(R.id.widget_rain_alert, android.view.View.GONE)
                    }

                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    views.setTextViewText(R.id.widget_condition, "Erreur")
                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
    }
}
