package de.nest84.digitaltacho

import de.nest84.digitaltacho.weather.WeatherPosition
import de.nest84.digitaltacho.weather.shouldRefreshWeather
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherRefreshPolicyTest {
    private val origin = WeatherPosition(0.0, 0.0)
    private val nearby = WeatherPosition(0.0, 0.01)
    private val farAway = WeatherPosition(0.0, 0.2)

    @Test
    fun firstPositionCanFetchImmediately() {
        assertTrue(shouldRefreshWeather(0L, null, origin, null))
    }

    @Test
    fun movementDoesNotBypassMinimumInterval() {
        assertFalse(shouldRefreshWeather(5 * 60_000L - 1, 0L, farAway, origin))
    }

    @Test
    fun significantTravelAllowsAnEarlierRefresh() {
        assertTrue(shouldRefreshWeather(5 * 60_000L, 0L, farAway, origin))
    }

    @Test
    fun smallGpsMovementWaitsForNormalInterval() {
        assertFalse(shouldRefreshWeather(5 * 60_000L, 0L, nearby, origin))
    }

    @Test
    fun stationaryWeatherRefreshesAfterFifteenMinutes() {
        assertTrue(shouldRefreshWeather(15 * 60_000L, 0L, origin, origin))
    }
}
