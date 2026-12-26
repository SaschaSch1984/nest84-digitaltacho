package de.nest84.digitaltacho

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.rules.ExternalResource

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 28)
class MainActivityRotationTest {
    @get:Rule(order = 0)
    val permissions = object : ExternalResource() {
        override fun before() {
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            val packageName = instrumentation.targetContext.packageName
            instrumentation.uiAutomation.grantRuntimePermission(packageName, android.Manifest.permission.ACCESS_FINE_LOCATION)
            instrumentation.uiAutomation.grantRuntimePermission(packageName, android.Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun activeRideAndOpenSettingsSurviveActivityRecreation() {
        compose.onNodeWithText("START").performClick()
        compose.onNodeWithText("STOPP").assertIsDisplayed()
        compose.onNodeWithText("RESET").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Einstellungen öffnen").performClick()
        compose.onNodeWithText("EINSTELLUNGEN").assertIsDisplayed()

        compose.activityRule.scenario.recreate()

        compose.onNodeWithText("EINSTELLUNGEN").assertIsDisplayed()
        compose.onNodeWithText("FERTIG").performClick()
        compose.onNodeWithText("STOPP").assertIsDisplayed()
        compose.onNodeWithText("RESET").assertIsNotEnabled()
        compose.onNodeWithText("STOPP").performClick()
        compose.onNodeWithText("START").assertIsDisplayed()
    }
}
