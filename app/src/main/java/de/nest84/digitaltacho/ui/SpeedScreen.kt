package de.nest84.digitaltacho.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

import de.nest84.digitaltacho.R
import de.nest84.digitaltacho.trip.TripState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SpeedScreen(

    speed: Int,

    analogMode: Boolean,

    nightMode: Boolean,

    orbitron: FontFamily,

    gpsActive: Boolean,

    currentTime: String,

    weatherCode: Int,

    temperature: String,

    trendArrow: String,

    maxSpeed: Int,

    trip: TripState,

    showBackground: Boolean,

    backgroundUri: String?,

    rideActive: Boolean,

    onSettingsClick: () -> Unit,

    onResetTrip: () -> Unit,

    onToggleRide: () -> Unit

) {
    val context = LocalContext.current
    val customBackground by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = backgroundUri
    ) {
        value = if (backgroundUri == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver
                        .openInputStream(Uri.parse(backgroundUri))
                        ?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                }.getOrNull()
            }
        }
    }

    BoxWithConstraints(

        modifier = Modifier

            .fillMaxSize()

            .background(

                Color.Black

            )

    ) {
        val compactLandscape = maxWidth > maxHeight && maxHeight < 520.dp
        val tachoBottomReserve = if (compactLandscape) 54.dp else 0.dp

        if (showBackground) {
            val imageModifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
                .alpha(if (nightMode) 0.10f else 0.42f)

            if (customBackground != null) {
                Image(
                    bitmap = customBackground!!,
                    contentDescription = "Eigenes Fahrzeugfoto",
                    modifier = imageModifier,
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.neutral_bike_bg),
                    contentDescription = null,
                    modifier = imageModifier,
                    contentScale = ContentScale.Crop
                )
            }

        }


        DashboardHeader(

            modifier = Modifier.align(

                Alignment.TopStart

            ),

            currentTime = currentTime,

            weatherCode = weatherCode,

            temperature = temperature,

            trendArrow = trendArrow,

            maxSpeed = maxSpeed,

            orbitron = orbitron,

            onSettingsClick = onSettingsClick

        )


        Box(

            modifier = Modifier

                .fillMaxSize()
                .padding(bottom = tachoBottomReserve),

            contentAlignment = Alignment.Center

        ) {

            if (analogMode) {

                AnalogTacho(

                    speed = speed,

                    nightMode = nightMode

                )

            }

            else {

                DigitalSpeedometer(

                    speed = speed,

                    nightMode = nightMode,

                    orbitron = orbitron

                )

            }

        }


        StatusFooter(

            modifier = Modifier.align(

                Alignment.BottomCenter

            ),

            gpsActive = gpsActive,

            bikeName = "DIGITAL TACHO",

            trip = trip,

            orbitron = orbitron,

            rideActive = rideActive,

            onResetTrip = onResetTrip,

            onToggleRide = onToggleRide

        )

    }

}
