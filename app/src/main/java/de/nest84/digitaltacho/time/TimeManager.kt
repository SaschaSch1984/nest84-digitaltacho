package de.nest84.digitaltacho.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay

@Composable
fun TimeManager(

    onTimeChanged: (String) -> Unit,

    getCurrentTime: () -> String

) {

    LaunchedEffect(Unit) {

        while (true) {

            onTimeChanged(

                getCurrentTime()

            )

            delay(1000)

        }

    }

}