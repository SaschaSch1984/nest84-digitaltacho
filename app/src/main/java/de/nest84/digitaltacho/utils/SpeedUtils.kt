package de.nest84.digitaltacho.utils

fun updateMaxSpeed(
    currentSpeed: Int,
    maxSpeed: Int
): Int {

    return if (currentSpeed > maxSpeed)
        currentSpeed
    else
        maxSpeed
}