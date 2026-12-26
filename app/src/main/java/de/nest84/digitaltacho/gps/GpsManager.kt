package de.nest84.digitaltacho.gps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationAvailability
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GpsManager(
    permissionGranted: Boolean,
    onSpeedChanged: (Int) -> Unit,
    onGpsChanged: (Boolean) -> Unit,
    onLocationChanged: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }
    val currentSpeedCallback = rememberUpdatedState(onSpeedChanged)
    val currentGpsCallback = rememberUpdatedState(onGpsChanged)
    val currentLocationCallback = rememberUpdatedState(onLocationChanged)
    val scope = rememberCoroutineScope()

    DisposableEffect(permissionGranted, fusedLocationClient) {
        if (!permissionGranted ||
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            currentSpeedCallback.value(0)
            currentGpsCallback.value(false)
            return@DisposableEffect onDispose { }
        }

        val speedTracker = GpsSpeedTracker()
        var disposed = false
        fun publish(reading: GpsReading) {
            currentSpeedCallback.value(reading.speedKmh)
            currentGpsCallback.value(reading.active)
        }
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1_000L
        )
            .setMinUpdateIntervalMillis(500L)
            .build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (disposed) return
                val location = result.lastLocation ?: return
                val reading = speedTracker.onLocation(
                    speedMetersPerSecond = location.speed.takeIf { location.hasSpeed() },
                    fixElapsedRealtimeMillis = location.elapsedRealtimeNanos / 1_000_000L,
                    nowElapsedRealtimeMillis = SystemClock.elapsedRealtime()
                )
                publish(reading)
                if (reading.active) {
                    currentLocationCallback.value(location.latitude, location.longitude)
                }
            }

            override fun onLocationAvailability(availability: LocationAvailability) {
                if (!disposed && !availability.isLocationAvailable) {
                    publish(speedTracker.clear())
                }
            }
        }

        val freshnessJob = scope.launch {
            while (true) {
                delay(500L)
                publish(speedTracker.readingAt(SystemClock.elapsedRealtime()))
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            ).addOnFailureListener {
                if (!disposed) publish(speedTracker.clear())
            }
        } catch (_: SecurityException) {
            publish(speedTracker.clear())
        }

        onDispose {
            disposed = true
            freshnessJob.cancel()
            fusedLocationClient.removeLocationUpdates(locationCallback)
            publish(speedTracker.clear())
        }
    }
}
