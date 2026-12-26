package de.nest84.digitaltacho.mixture

fun calculateOilMilliliters(
    fuelLiters: Double,
    ratio: Int
): Double? {
    if (!fuelLiters.isFinite() || fuelLiters <= 0.0 || ratio <= 0) return null
    return fuelLiters * 1_000.0 / ratio
}
