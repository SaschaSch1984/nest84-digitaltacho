package de.nest84.digitaltacho.trip

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val MOVING_SPEED_THRESHOLD = 3

@Composable
fun TripManager(
    trip: TripState,
    speed: Int,
    active: Boolean,
    gpsActive: Boolean,
    onTripChanged: (TripState) -> Unit
) {
    val currentTrip by rememberUpdatedState(trip)
    val currentSpeed by rememberUpdatedState(speed)
    val currentActive by rememberUpdatedState(active)
    val currentGpsActive by rememberUpdatedState(gpsActive)
    val currentCallback by rememberUpdatedState(onTripChanged)

    LaunchedEffect(active, gpsActive) {
        if (!active || !gpsActive) return@LaunchedEffect
        while (true) {
            delay(1_000L)
            if (currentActive) {
                val updatedTrip = updateTripForSecond(
                    currentTrip,
                    currentSpeed,
                    currentGpsActive
                )
                if (updatedTrip != currentTrip) currentCallback(updatedTrip)
            }
        }
    }
}

fun updateTripForSecond(
    trip: TripState,
    speed: Int,
    gpsActive: Boolean = true
): TripState {
    if (!gpsActive || speed < MOVING_SPEED_THRESHOLD) return trip

    val sampleCount = trip.samples + 1
    val distance = trip.distance + speed / 3_600f
    val rideTime = trip.rideTime + 1

    return trip.copy(
        distance = distance,
        averageSpeed = (distance * 3_600f / rideTime).roundToInt(),
        maxSpeed = maxOf(trip.maxSpeed, speed),
        rideTime = rideTime,
        samples = sampleCount
    )
}
