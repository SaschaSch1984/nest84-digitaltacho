package de.nest84.digitaltacho.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

@Composable
fun DigitalSpeedometer(
    speed: Int,
    nightMode: Boolean,
    orbitron: FontFamily
) {
    val accent = if (nightMode) Color(0xFFFF9800) else Color(0xFFD4AF37)

    BoxWithConstraints(
        contentAlignment = Alignment.Center
    ) {
        val speedSize = minOf(maxWidth.value * 0.34f, maxHeight.value * 0.50f)
            .coerceIn(96f, 220f)
        val labelSize = (speedSize * 0.13f).coerceIn(16f, 28f)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = speed.toString(),
                fontFamily = orbitron,
                color = accent,
                fontSize = speedSize.sp,
                lineHeight = speedSize.sp
            )

            Text(
                text = "KM/H",
                color = accent,
                fontSize = labelSize.sp,
                fontFamily = orbitron
            )
        }
    }
}
