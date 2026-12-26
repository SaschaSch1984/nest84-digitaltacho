package de.nest84.digitaltacho

import de.nest84.digitaltacho.gps.GpsReading
import de.nest84.digitaltacho.gps.GpsSpeedTracker
import de.nest84.digitaltacho.gps.isGpsFixFresh
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GpsSpeedTrackerTest {
    @Test
    fun fixExpiresAtFiveSecondsUsingMonotonicTime() {
        assertTrue(isGpsFixFresh(1_000L, 5_999L))
        assertFalse(isGpsFixFresh(1_000L, 6_000L))
        assertFalse(isGpsFixFresh(2_000L, 1_000L))
    }

    @Test
    fun missingUpdatesClearSpeedAndGpsStatus() {
        val tracker = GpsSpeedTracker()
        assertEquals(GpsReading(speedKmh = 36, active = true), tracker.onLocation(10f, 1_000L, 1_000L))

        assertEquals(GpsReading(speedKmh = 36, active = true), tracker.readingAt(5_999L))
        assertEquals(GpsReading(), tracker.readingAt(6_000L))
        assertEquals(GpsReading(), tracker.readingAt(10_000L))
    }

    @Test
    fun delayedCachedFixCannotReactivateGps() {
        val tracker = GpsSpeedTracker()
        tracker.onLocation(10f, 1_000L, 1_000L)

        assertEquals(GpsReading(), tracker.onLocation(20f, 2_000L, 7_000L))
    }

    @Test
    fun speedAfterTimeoutDoesNotUseEarlierSamples() {
        val tracker = GpsSpeedTracker()
        tracker.onLocation(20f, 1_000L, 1_000L)
        tracker.onLocation(20f, 2_000L, 2_000L)
        tracker.readingAt(7_000L)

        assertEquals(GpsReading(speedKmh = 18, active = true), tracker.onLocation(5f, 8_000L, 8_000L))
    }

    @Test
    fun firstCallbackAfterLongGapAlsoClearsEarlierSamples() {
        val tracker = GpsSpeedTracker()
        tracker.onLocation(20f, 1_000L, 1_000L)

        assertEquals(GpsReading(speedKmh = 18, active = true), tracker.onLocation(5f, 7_000L, 7_000L))
    }

    @Test
    fun unavailableGpsClearsSmoothingBeforeNextFix() {
        val tracker = GpsSpeedTracker()
        tracker.onLocation(20f, 1_000L, 1_000L)
        assertEquals(GpsReading(), tracker.clear())

        assertEquals(GpsReading(speedKmh = 0, active = true), tracker.onLocation(0f, 2_000L, 2_000L))
    }

    @Test
    fun duplicateFixDoesNotFillSmoothingWindow() {
        val tracker = GpsSpeedTracker()
        tracker.onLocation(10f, 1_000L, 1_000L)
        tracker.onLocation(10f, 1_000L, 1_001L)
        tracker.onLocation(10f, 1_000L, 1_002L)

        assertEquals(GpsReading(speedKmh = 18, active = true), tracker.onLocation(0f, 2_000L, 2_000L))
    }

    @Test
    fun missingOrInvalidSpeedDoesNotProduceAnInvalidDisplayValue() {
        assertEquals(GpsReading(speedKmh = 0, active = true), GpsSpeedTracker().onLocation(null, 1_000L, 1_000L))
        assertEquals(GpsReading(speedKmh = 0, active = true), GpsSpeedTracker().onLocation(Float.NaN, 1_000L, 1_000L))
        assertEquals(GpsReading(speedKmh = 0, active = true), GpsSpeedTracker().onLocation(-1f, 1_000L, 1_000L))
    }
}
