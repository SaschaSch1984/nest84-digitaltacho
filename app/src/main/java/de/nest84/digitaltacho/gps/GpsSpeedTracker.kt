package de.nest84.digitaltacho.gps

import kotlin.math.roundToInt

const val GPS_FIX_TIMEOUT_MILLIS = 5_000L

data class GpsReading(
    val speedKmh: Int = 0,
    val active: Boolean = false
)

fun isGpsFixFresh(
    fixElapsedRealtimeMillis: Long,
    nowElapsedRealtimeMillis: Long,
    timeoutMillis: Long = GPS_FIX_TIMEOUT_MILLIS
): Boolean {
    val age = nowElapsedRealtimeMillis - fixElapsedRealtimeMillis
    return fixElapsedRealtimeMillis >= 0L && age >= 0L && age < timeoutMillis
}

/** Holds only speed samples and monotonic timestamps, never coordinates. */
class GpsSpeedTracker {
    private val recentSpeeds = ArrayDeque<Float>()
    private var lastFixElapsedRealtimeMillis: Long? = null
    private var reading = GpsReading()

    fun onLocation(
        speedMetersPerSecond: Float?,
        fixElapsedRealtimeMillis: Long,
        nowElapsedRealtimeMillis: Long
    ): GpsReading {
        if (!isGpsFixFresh(fixElapsedRealtimeMillis, nowElapsedRealtimeMillis)) {
            return clear()
        }

        val previousFix = lastFixElapsedRealtimeMillis
        if (previousFix != null) {
            if (!isGpsFixFresh(previousFix, nowElapsedRealtimeMillis)) {
                clear()
            } else if (fixElapsedRealtimeMillis <= previousFix) {
                return reading
            }
        }

        val rawSpeed = speedMetersPerSecond
            ?.takeIf { it.isFinite() && it >= 0f }
            ?.times(3.6f)
            ?: 0f
        recentSpeeds.addLast(rawSpeed)
        while (recentSpeeds.size > 4) recentSpeeds.removeFirst()

        val averageSpeed = recentSpeeds.average()
        reading = GpsReading(
            speedKmh = if (averageSpeed < 2.5) 0 else averageSpeed.roundToInt(),
            active = true
        )
        lastFixElapsedRealtimeMillis = fixElapsedRealtimeMillis
        return reading
    }

    fun readingAt(nowElapsedRealtimeMillis: Long): GpsReading {
        val lastFix = lastFixElapsedRealtimeMillis ?: return reading
        return if (isGpsFixFresh(lastFix, nowElapsedRealtimeMillis)) reading else clear()
    }

    fun clear(): GpsReading {
        recentSpeeds.clear()
        lastFixElapsedRealtimeMillis = null
        reading = GpsReading()
        return reading
    }
}
