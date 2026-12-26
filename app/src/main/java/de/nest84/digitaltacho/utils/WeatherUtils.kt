package de.nest84.digitaltacho.utils
fun getWeatherIcon(code: Int): String {
    return when (code) {
        0 -> "☀️"
        1, 2, 3 -> "🌤️"
        45, 48 -> "🌫️"
        51, 53, 55 -> "🌦️"
        61, 63, 65 -> "🌧️"
        71, 73, 75 -> "❄️"
        80, 81, 82 -> "🌦️"
        95 -> "⛈️"
        else -> "☠️"
    }
}

fun getTrendArrow(diff: Double): String {
    return when {
        diff > 2 -> "⬆"
        diff < -2 -> "⬇"
        else -> "↔"
    }
}