package de.nest84.digitaltacho.weather

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val WEATHER_REFRESH_MILLIS = 15 * 60 * 1_000L
private const val MOVED_REFRESH_MIN_MILLIS = 5 * 60 * 1_000L
private const val MOVED_REFRESH_DISTANCE_METERS = 10_000.0

internal data class WeatherPosition(val latitude: Double, val longitude: Double)

internal fun shouldRefreshWeather(
    now: Long,
    lastAttemptAt: Long?,
    position: WeatherPosition,
    lastAttemptPosition: WeatherPosition?
): Boolean {
    if (lastAttemptAt == null || lastAttemptPosition == null) return true
    val elapsed = now - lastAttemptAt
    return elapsed >= WEATHER_REFRESH_MILLIS ||
        (elapsed >= MOVED_REFRESH_MIN_MILLIS &&
            distanceMeters(position, lastAttemptPosition) >= MOVED_REFRESH_DISTANCE_METERS)
}

private fun distanceMeters(first: WeatherPosition, second: WeatherPosition): Double {
    val firstLatitude = Math.toRadians(first.latitude)
    val secondLatitude = Math.toRadians(second.latitude)
    val latitudeDifference = secondLatitude - firstLatitude
    val longitudeDifference = Math.toRadians(second.longitude - first.longitude)
    val haversine = sin(latitudeDifference / 2).let { it * it } +
        cos(firstLatitude) * cos(secondLatitude) * sin(longitudeDifference / 2).let { it * it }
    return 2 * 6_371_000 * asin(sqrt(haversine.coerceIn(0.0, 1.0)))
}
