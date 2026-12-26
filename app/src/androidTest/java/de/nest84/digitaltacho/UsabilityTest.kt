package de.nest84.digitaltacho

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.nest84.digitaltacho.ride.RideRecord
import de.nest84.digitaltacho.theme.DigitalTachoTheme
import de.nest84.digitaltacho.trip.TripState
import de.nest84.digitaltacho.trip.TripStateSaver
import de.nest84.digitaltacho.ui.MixtureCalculatorDialog
import de.nest84.digitaltacho.ui.RideLogDialog
import de.nest84.digitaltacho.ui.SettingsDialog
import de.nest84.digitaltacho.ui.SpeedScreen
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Isolated UI checks: synthetic data, local callbacks, no GPS or network managers. */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class UsabilityTest {
    @get:Rule
    val compose = createComposeRule()

    private val orbitron = FontFamily(Font(R.font.orbitron_bold))

    @Test
    fun dashboardSettingsMenuHasAccessibleTouchTarget() {
        var settingsClicks = 0
        compose.setContent {
            DigitalTachoTheme {
                SpeedScreen(
                    speed = 0,
                    analogMode = false,
                    nightMode = false,
                    orbitron = orbitron,
                    gpsActive = false,
                    currentTime = "12:34",
                    weatherCode = 0,
                    temperature = "18°C",
                    trendArrow = "↔",
                    maxSpeed = 45,
                    trip = TripState(2.5f, 30, 45, 300L, 5),
                    showBackground = true,
                    backgroundUri = null,
                    rideActive = false,
                    onSettingsClick = { settingsClicks++ },
                    onResetTrip = {},
                    onToggleRide = {}
                )
            }
        }
        compose.onNodeWithContentDescription("Einstellungen öffnen")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        compose.runOnIdle { assertEquals(1, settingsClicks) }
        captureScreenshot("dashboard", dialog = false)
    }

    @Test
    fun settingsRowsToggleAndGpsCanBeRequested() {
        var background by mutableStateOf(true)
        var visible by mutableStateOf(true)
        var locationRequests = 0
        compose.setContent {
            DigitalTachoTheme {
                SettingsDialog(
                    visible = visible,
                    showBackground = background,
                    onShowBackgroundChange = { background = it },
                    hasCustomBackground = false,
                    onChooseBackground = {},
                    onRemoveBackground = {},
                    nightMode = false,
                    onNightModeChange = {},
                    analogMode = false,
                    onAnalogModeChange = {},
                    landscapeMode = false,
                    onLandscapeModeChange = {},
                    savedRideCount = 1,
                    unsyncedRideCount = 1,
                    rideSyncStatus = "",
                    rideSyncLastAt = 0L,
                    rideSyncLastMessage = "",
                    onOpenRideLog = {},
                    onOpenMixtureCalculator = {},
                    rideSyncEnabled = false,
                    rideSyncToken = "",
                    onRideSyncEnabledChange = {},
                    onRideSyncTokenChange = {},
                    onRetryRideSync = {},
                    onClearRideSyncToken = {},
                    orbitron = orbitron,
                    onDismiss = { visible = false },
                    locationPermissionGranted = false,
                    onRequestLocationPermission = { locationRequests++ }
                )
            }
        }
        compose.onNodeWithText("Hintergrund anzeigen")
            .assertIsOn()
            .assertHeightIsAtLeast(48.dp)
            // Tap the right edge of the entire row, away from the checkbox itself.
            .performTouchInput { click(Offset(width - 8f, height / 2f)) }
            .assertIsOff()
        compose.onNodeWithText("Für den Tacho bitte genauen Standort erlauben.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("GPS-Zugriff erlauben")
            .performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertFalse(background)
            assertEquals(1, locationRequests)
        }
        compose.onNodeWithText("Hintergrund anzeigen").performScrollTo()
        captureScreenshot("settings")
        compose.onNodeWithText("FERTIG").assertIsDisplayed().performClick()
        compose.onNodeWithText("EINSTELLUNGEN").assertDoesNotExist()
    }

    @Test
    fun mixtureSupportsStandardAndCustomRatiosOnSmallScreens() {
        var visible by mutableStateOf(true)
        var savedFuel = 0f
        var savedRatio = -1
        var savedCustomRatio = -1
        compose.setContent {
            DigitalTachoTheme {
                MixtureCalculatorDialog(
                    visible = visible,
                    initialFuelLiters = 5f,
                    initialSelectedRatio = 50,
                    initialCustomRatio = 40,
                    orbitron = orbitron,
                    onSave = { fuel, ratio, custom ->
                        savedFuel = fuel
                        savedRatio = ratio
                        savedCustomRatio = custom
                    },
                    onDismiss = { visible = false }
                )
            }
        }
        compose.onNodeWithText("Du brauchst 100,0 ml\nZweitaktöl.")
            .performScrollTo().assertIsDisplayed()
        captureScreenshot("mixture")
        compose.onNodeWithText("1:X").performScrollTo().performClick()
        compose.onNodeWithText("Individuelles Verhältnis 1:X")
            .performScrollTo().performTextReplacement("40")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithText("Du brauchst 125,0 ml\nZweitaktöl.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("1:50").performScrollTo().performClick()
        compose.onNodeWithText("Du brauchst 100,0 ml\nZweitaktöl.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("FERTIG").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(5f, savedFuel, 0f)
            assertEquals(50, savedRatio)
            assertEquals(40, savedCustomRatio)
        }
        compose.onNodeWithText("GEMISCHRECHNER").assertDoesNotExist()
    }

    @Test
    fun rideLogEditingAndDeletionStayReachable() {
        var rides by mutableStateOf(
            listOf(
                RideRecord(
                    id = 1L,
                    startedAt = 1_700_000_000_000L,
                    endedAt = 1_700_000_300_000L,
                    durationSeconds = 300L,
                    distanceKm = 2.5f,
                    averageSpeed = 30,
                    maxSpeed = 45,
                    title = "Testrunde",
                    note = "Synthetische Testfahrt"
                )
            )
        )
        var deleteCalls = 0
        compose.setContent {
            DigitalTachoTheme {
                RideLogDialog(
                    visible = true,
                    rides = rides,
                    orbitron = orbitron,
                    onUpdateRideDetails = { id, title, note ->
                        rides = rides.map {
                            if (it.id == id) it.copy(title = title, note = note) else it
                        }
                    },
                    onShareRideLog = {},
                    onExportCsv = {},
                    onShareRide = {},
                    onDeleteRide = { id ->
                        deleteCalls++
                        rides = rides.filterNot { it.id == id }
                    },
                    onDeleteAll = {},
                    onDismiss = {}
                )
            }
        }
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(1)
        compose.onNodeWithText("Testrunde").assertIsDisplayed()
        captureScreenshot("ridelog")
        compose.onNodeWithText("BEARBEITEN").performScrollTo().performClick()
        compose.onNodeWithText("Titel")
            .performScrollTo().performTextReplacement("Testrunde bearbeitet")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithText("SPEICHERN").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("Testrunde bearbeitet", rides.single().title) }
        compose.onNodeWithText("LÖSCHEN").performScrollTo().performClick()
        compose.onNodeWithText("Diese Fahrt löschen?").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, deleteCalls) }
        compose.onNodeWithText("ABBRECHEN").performScrollTo().performClick()
        compose.onNodeWithText("Diese Fahrt löschen?").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, rides.size) }
        compose.onNodeWithText("LÖSCHEN").performScrollTo().performClick()
        compose.onNodeWithText("FAHRT LÖSCHEN").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, deleteCalls)
            assertTrue(rides.isEmpty())
        }
        compose.onNodeWithText("Noch keine Fahrten gespeichert.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun tripAndActiveRideRestoreTogether() {
        val restoration = StateRestorationTester(compose)
        val expected = "2.5|30|45|300|5|true|1700000000000"
        restoration.setContent {
            var trip by rememberSaveable(stateSaver = TripStateSaver) {
                mutableStateOf(TripState())
            }
            var rideActive by rememberSaveable { mutableStateOf(false) }
            var rideStartedAt by rememberSaveable { mutableStateOf<Long?>(null) }
            DigitalTachoTheme {
                Column {
                    Button(onClick = {
                        trip = TripState(2.5f, 30, 45, 300L, 5)
                        rideActive = true
                        rideStartedAt = 1_700_000_000_000L
                    }) { Text("Testfahrt starten") }
                    Text(
                        "${trip.distance}|${trip.averageSpeed}|${trip.maxSpeed}|" +
                            "${trip.rideTime}|${trip.samples}|$rideActive|$rideStartedAt"
                    )
                }
            }
        }
        compose.onNodeWithText("Testfahrt starten").performClick()
        compose.onNodeWithText(expected).assertExists()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText(expected).assertExists()
    }

    private fun captureScreenshot(screen: String, dialog: Boolean = true) {
        compose.waitForIdle()
        val image = if (dialog) {
            compose.onNode(isDialog()).captureToImage()
        } else {
            compose.onRoot().captureToImage()
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val qaDirectory = File(requireNotNull(context.getExternalFilesDir(null)), "qa")
        check(qaDirectory.isDirectory || qaDirectory.mkdirs())
        File(qaDirectory, "digitaltacho-$screen.png").outputStream().use { stream ->
            check(image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, stream))
        }
    }
}
