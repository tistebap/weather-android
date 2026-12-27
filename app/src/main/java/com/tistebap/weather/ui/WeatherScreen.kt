package com.tistebap.weather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tistebap.weather.data.models.WeatherUiState
import com.tistebap.weather.ui.theme.WeatherBlue
import com.tistebap.weather.ui.theme.WeatherCardBg
import com.tistebap.weather.ui.theme.WeatherGray

@Composable
fun WeatherScreen(
    state: WeatherUiState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF87CEEB),
                        Color(0xFF4A90D9),
                        Color(0xFF2C5F8A)
                    )
                )
            )
            .padding(16.dp)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        } else if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
                textAlign = TextAlign.Center
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                CityHeader(cityName = state.cityName.ifEmpty { "Ma position" })

                Spacer(modifier = Modifier.height(16.dp))

                CurrentWeatherCard(state = state)

                Spacer(modifier = Modifier.height(16.dp))

                if (state.isRaining) {
                    RainAlertCard(precipitationChance = state.precipitationChance)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                HourlyForecastCard(hourly = state.hourlyForecast)
            }
        }
    }
}

@Composable
fun CityHeader(cityName: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Cloud,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = cityName,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CurrentWeatherCard(state: WeatherUiState, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x55FFFFFF)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x33FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                WeatherIcon(weatherCode = state.weatherCode, size = 48.dp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "${state.temperature?.toInt() ?: 0}°",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = state.conditionLabel,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.precipitationChance != null && state.precipitationChance > 0)
                        "Pluie : ${state.precipitationChance}%"
                    else
                        "Aucune précipitation prévue",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun RainAlertCard(precipitationChance: Int?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFB74D)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Pluie prévue aujourd'hui",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Probabilité : ${precipitationChance ?: 0}% — Pensez à votre parapluie !",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun HourlyForecastCard(hourly: List<com.tistebap.weather.data.models.HourlyItem>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x33FFFFFF)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Prévisions horaires",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(hourly) { item ->
                    HourlyItemColumn(item = item)
                }
            }
        }
    }
}

@Composable
fun HourlyItemColumn(item: com.tistebap.weather.data.models.HourlyItem, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${item.temperature?.toInt() ?: 0}°",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        WeatherIcon(weatherCode = item.weatherCode, size = 24.dp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.time,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp
        )
        if (item.precipitationProbability != null && item.precipitationProbability > 0) {
            Text(
                text = "${item.precipitationProbability}%",
                color = Color(0xFF81D4FA),
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun WeatherIcon(weatherCode: Int?, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    val icon = when (weatherCode) {
        0 -> Icons.Filled.WbSunny
        in 1..3 -> Icons.Filled.Cloud
        in 51..67 -> Icons.Filled.WaterDrop
        in 71..77 -> Icons.Filled.Cloud
        in 80..82 -> Icons.Filled.WaterDrop
        in 95..99 -> Icons.Filled.Cloud
        else -> Icons.Filled.Cloud
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = Color.White,
        modifier = modifier.size(size)
    )
}
