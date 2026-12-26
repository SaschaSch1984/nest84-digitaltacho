package de.nest84.digitaltacho.ride

import de.nest84.digitaltacho.trip.TripState

data class RideRecord(
    val id: Long,
    val startedAt: Long,
    val endedAt: Long,
    val durationSeconds: Long,
    val distanceKm: Float,
    val averageSpeed: Int,
    val maxSpeed: Int,
    val title: String? = null,
    val note: String? = null,
    val synced: Boolean = false
)

fun createRideRecord(
    trip: TripState,
    startedAt: Long,
    endedAt: Long
): RideRecord? {
    if (trip.rideTime <= 0L || trip.distance <= 0f) return null

    return RideRecord(
        id = endedAt,
        startedAt = startedAt,
        endedAt = endedAt,
        durationSeconds = trip.rideTime,
        distanceKm = trip.distance,
        averageSpeed = trip.averageSpeed,
        maxSpeed = trip.maxSpeed
    )
}
