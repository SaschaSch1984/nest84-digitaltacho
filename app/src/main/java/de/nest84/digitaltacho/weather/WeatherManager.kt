package de.nest84.digitaltacho.weather

import android.util.Log
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import de.nest84.digitaltacho.api.WeatherClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlin.math.round

@Composable
fun WeatherManager(
    latitude: Double?,
    longitude: Double?,
    onTemperatureChanged: (String) -> Unit,
    onTrendChanged: (String) -> Unit,
    onWeatherCodeChanged: (Int) -> Unit
) {
    val temperatureCallback = rememberUpdatedState(onTemperatureChanged)
    val trendCallback = rememberUpdatedState(onTrendChanged)
    val weatherCodeCallback = rememberUpdatedState(onWeatherCodeChanged)
    val latestLatitude = rememberUpdatedState(latitude)
    val latestLongitude = rememberUpdatedState(longitude)

    LaunchedEffect(Unit) {
        var previousTemperature: Int? = null
        var lastAttemptAt: Long? = null
        var lastAttemptPosition: WeatherPosition? = null
        while (true) {
            val currentLatitude = latestLatitude.value
            val currentLongitude = latestLongitude.value
            if (currentLatitude == null || currentLongitude == null) {
                delay(10_000L)
                continue
            }
            // Send only coarse coordinates and keep one refresh loop during a ride.
            val position = WeatherPosition(
                round(currentLatitude * 100) / 100,
                round(currentLongitude * 100) / 100
            )
            val now = SystemClock.elapsedRealtime()
            if (!shouldRefreshWeather(now, lastAttemptAt, position, lastAttemptPosition)) {
                delay(10_000L)
                continue
            }
            // Failed requests count as attempts, so offline travel does not cause retries in a loop.
            lastAttemptAt = now
            lastAttemptPosition = position
            try {
                val weather = WeatherClient.api.getWeather(
                    position.latitude,
                    position.longitude
                )
                val currentTemperature = weather.current_weather.temperature.toInt()
                temperatureCallback.value("$currentTemperature°C")
                weatherCodeCallback.value(weather.current_weather.weathercode)
                trendCallback.value(
                    when {
                        previousTemperature == null -> "↔"
                        currentTemperature > previousTemperature!! -> "↑"
                        currentTemperature < previousTemperature!! -> "↓"
                        else -> "→"
                    }
                )
                previousTemperature = currentTemperature
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("WEATHER", "Wetterabruf fehlgeschlagen")
                if (previousTemperature == null) {
                    temperatureCallback.value("--°C")
                    trendCallback.value("↔")
                    weatherCodeCallback.value(0)
                }
            }
            delay(10_000L)
        }
    }
}
