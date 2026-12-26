package de.nest84.digitaltacho

import de.nest84.digitaltacho.trip.TripState
import de.nest84.digitaltacho.trip.updateTripForSecond
import de.nest84.digitaltacho.ride.createRideRecord
import de.nest84.digitaltacho.mixture.calculateOilMilliliters
import de.nest84.digitaltacho.utils.formatRideTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TripAndFormatTest {
    @Test
    fun stationaryTimeDoesNotCountAsRide() {
        val result = updateTripForSecond(TripState(), speed = 2)

        assertEquals(TripState(), result)
    }

    @Test
    fun oneSecondAt36KmhAddsTenMeters() {
        val result = updateTripForSecond(TripState(), speed = 36)

        assertEquals(0.01f, result.distance, 0.00001f)
        assertEquals(36, result.averageSpeed)
        assertEquals(36, result.maxSpeed)
        assertEquals(1L, result.rideTime)
    }

    @Test
    fun tripTracksAverageAndMaximum() {
        val first = updateTripForSecond(TripState(), speed = 30)
        val second = updateTripForSecond(first, speed = 50)

        assertEquals(40, second.averageSpeed)
        assertEquals(50, second.maxSpeed)
        assertEquals(2L, second.rideTime)
    }

    @Test
    fun rideTimeIsFormattedForDashboard() {
        assertEquals("01:01:05", formatRideTime(3_665))
    }

    @Test
    fun emptyRideIsNotStored() {
        val record = createRideRecord(
            trip = TripState(),
            startedAt = 1_000L,
            endedAt = 2_000L
        )

        assertEquals(null, record)
    }

    @Test
    fun completedRideKeepsSummaryWithoutCoordinates() {
        val record = createRideRecord(
            trip = TripState(
                distance = 12.5f,
                averageSpeed = 37,
                maxSpeed = 64,
                rideTime = 1_200L,
                samples = 1_200
            ),
            startedAt = 1_000L,
            endedAt = 1_201_000L
        )!!

        assertEquals(12.5f, record.distanceKm, 0.001f)
        assertEquals(37, record.averageSpeed)
        assertEquals(64, record.maxSpeed)
        assertEquals(1_200L, record.durationSeconds)
    }

    @Test
    fun fiveLitersAtOneToFiftyNeedsOneHundredMilliliters() {
        assertEquals(
            100.0,
            calculateOilMilliliters(fuelLiters = 5.0, ratio = 50)!!,
            0.001
        )
    }

    @Test
    fun customMixtureRatioIsCalculatedCorrectly() {
        assertEquals(
            125.0,
            calculateOilMilliliters(fuelLiters = 5.0, ratio = 40)!!,
            0.001
        )
    }

    @Test
    fun invalidMixtureValuesAreRejected() {
        assertEquals(null, calculateOilMilliliters(0.0, 50))
        assertEquals(null, calculateOilMilliliters(5.0, 0))
    }
}
