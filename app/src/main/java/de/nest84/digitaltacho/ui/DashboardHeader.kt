package de.nest84.digitaltacho.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nest84.digitaltacho.utils.getWeatherIcon

@Composable
fun DashboardHeader(
    modifier: Modifier = Modifier,
    currentTime: String,
    weatherCode: Int,
    temperature: String,
    trendArrow: String,
    maxSpeed: Int,
    orbitron: FontFamily,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "Einstellungen öffnen" }
        ) {
            Text(text = "☰", color = Color(0xFFD4AF37), fontSize = 24.sp)
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = currentTime,
                color = Color(0xFFB5C0CC),
                fontSize = 12.sp,
                fontFamily = orbitron
            )
            Text(
                text = "${getWeatherIcon(weatherCode)} $temperature $trendArrow",
                color = Color(0xFFD4AF37),
                fontSize = 12.sp,
                fontFamily = orbitron
            )
        }

        Text(
            text = "MAX $maxSpeed",
            color = Color(0xFFB5C0CC),
            fontSize = 11.sp,
            fontFamily = orbitron,
            modifier = Modifier.padding(end = 8.dp)
        )
    }
}
