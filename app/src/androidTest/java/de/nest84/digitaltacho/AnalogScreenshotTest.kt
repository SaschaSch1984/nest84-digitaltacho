package de.nest84.digitaltacho

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.nest84.digitaltacho.theme.DigitalTachoTheme
import de.nest84.digitaltacho.trip.TripState
import de.nest84.digitaltacho.ui.SpeedScreen
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Actual UI, isolated synthetic values; no GPS, network or user records. */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class AnalogScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test fun analogDay() = capture(night = false)
    @Test fun analogNight() = capture(night = true)

    private fun capture(night: Boolean) {
        compose.setContent {
            DigitalTachoTheme {
                SpeedScreen(
                    speed = 45,
                    analogMode = true,
                    nightMode = night,
                    orbitron = FontFamily(Font(R.font.orbitron_bold)),
                    gpsActive = true,
                    currentTime = if (night) "21:10" else "12:34",
                    weatherCode = 0,
                    temperature = "18°C",
                    trendArrow = "↔",
                    maxSpeed = 61,
                    trip = TripState(2.5f, 30, 61, 300L, 5),
                    showBackground = true,
                    backgroundUri = null,
                    rideActive = false,
                    onSettingsClick = {},
                    onResetTrip = {},
                    onToggleRide = {}
                )
            }
        }
        compose.onNodeWithContentDescription("Einstellungen öffnen").assertIsDisplayed()
        compose.onNodeWithText("START").assertIsDisplayed()
        compose.waitForIdle()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(requireNotNull(context.getExternalFilesDir(null)), "qa-analog")
        check(directory.isDirectory || directory.mkdirs())
        val name = if (night) "digitaltacho-analog-night.png" else "digitaltacho-analog-day.png"
        File(directory, name).outputStream().use {
            check(compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }
}
