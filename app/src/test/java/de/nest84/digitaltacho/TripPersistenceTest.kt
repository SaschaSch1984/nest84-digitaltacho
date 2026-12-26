package de.nest84.digitaltacho

import androidx.compose.runtime.saveable.SaverScope
import de.nest84.digitaltacho.trip.TripState
import de.nest84.digitaltacho.trip.TripStateSaver
import de.nest84.digitaltacho.trip.updateTripForSecond
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TripPersistenceTest {
    @Test
    fun staleGpsDoesNotAddDistanceOrRideTime() {
        val trip = TripState(distance = 1.5f, averageSpeed = 36, maxSpeed = 50, rideTime = 150L, samples = 150)

        assertEquals(trip, updateTripForSecond(trip, speed = 60, gpsActive = false))
    }

    @Test
    fun freshGpsResumesFromExistingTrip() {
        val trip = updateTripForSecond(TripState(), speed = 36, gpsActive = true)
        val paused = updateTripForSecond(trip, speed = 60, gpsActive = false)
        val resumed = updateTripForSecond(paused, speed = 36, gpsActive = true)

        assertEquals(0.02f, resumed.distance, 0.00001f)
        assertEquals(2L, resumed.rideTime)
        assertEquals(2, resumed.samples)
        assertEquals(36, resumed.averageSpeed)
        assertEquals(36, resumed.maxSpeed)
    }

    @Test
    fun tripSaverRestoresAllFieldsForActivityRecreation() {
        val trip = TripState(distance = 12.5f, averageSpeed = 37, maxSpeed = 64, rideTime = 1_200L, samples = 1_200)
        val scope = object : SaverScope {
            override fun canBeSaved(value: Any): Boolean =
                value is Float || value is Int || value is Long
        }
        val saved = with(TripStateSaver) { scope.save(trip) }

        assertNotNull(saved)
        assertEquals(trip, TripStateSaver.restore(saved!!))
    }
}
