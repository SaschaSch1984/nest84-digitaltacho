package de.nest84.digitaltacho.trip

import androidx.compose.runtime.saveable.listSaver

data class TripState(

    val distance: Float = 0f,

    val averageSpeed: Int = 0,

    val maxSpeed: Int = 0,

    val rideTime: Long = 0L,

    val samples: Int = 0

)

val TripStateSaver = listSaver<TripState, Any>(
    save = { trip ->
        listOf(trip.distance, trip.averageSpeed, trip.maxSpeed, trip.rideTime, trip.samples)
    },
    restore = { values ->
        TripState(
            distance = (values[0] as Number).toFloat(),
            averageSpeed = (values[1] as Number).toInt(),
            maxSpeed = (values[2] as Number).toInt(),
            rideTime = (values[3] as Number).toLong(),
            samples = (values[4] as Number).toInt()
        )
    }
)
