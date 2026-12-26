package de.nest84.digitaltacho.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nest84.digitaltacho.trip.TripState
import de.nest84.digitaltacho.utils.formatRideTime
import java.util.Locale

@Composable
fun StatusFooter(
    modifier: Modifier = Modifier,
    gpsActive: Boolean,
    bikeName: String,
    trip: TripState,
    orbitron: FontFamily,
    rideActive: Boolean,
    onResetTrip: () -> Unit,
    onToggleRide: () -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val compactLandscape = maxWidth > maxHeight && maxHeight < 520.dp
        val horizontalPadding = if (compactLandscape) 12.dp else 18.dp
        val verticalPadding = if (compactLandscape) 5.dp else 18.dp
        val titleSize = if (compactLandscape) 12.sp else 16.sp
        val gpsSize = if (compactLandscape) 10.sp else 12.sp
        val tripSize = if (compactLandscape) 11.sp else 12.sp
        val buttonSize = 12.sp
        val spacerHeight = if (compactLandscape) 1.dp else 6.dp
        val buttonPadding = if (compactLandscape) {
            PaddingValues(horizontal = 6.dp, vertical = 0.dp)
        } else {
            PaddingValues(horizontal = 10.dp, vertical = 0.dp)
        }

        if (compactLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(0.9f),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = bikeName,
                        color = Color.White,
                        fontFamily = orbitron,
                        fontSize = titleSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (gpsActive) "GPS AKTIV" else "GPS SUCHE",
                        color = if (gpsActive) Color(0xFF6ED38D) else Color(0xFFFF8A80),
                        fontFamily = orbitron,
                        fontSize = gpsSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    modifier = Modifier.weight(1.6f),
                    text = String.format(
                        Locale.GERMANY,
                        "%.1f km · Ø %d km/h · %s",
                        trip.distance,
                        trip.averageSpeed,
                        formatRideTime(trip.rideTime)
                    ),
                    color = Color(0xFFB8B8B8),
                    fontFamily = orbitron,
                    fontSize = tripSize,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.weight(0.95f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FooterAction(
                        text = if (rideActive) "STOPP" else "START",
                        color = if (rideActive) Color(0xFFFF8A80) else Color(0xFF6ED38D),
                        orbitron = orbitron,
                        fontSize = buttonSize,
                        padding = buttonPadding,
                        onClick = onToggleRide
                    )
                    FooterAction(
                        text = "RESET",
                        color = Color(0xFFD4AF37),
                        orbitron = orbitron,
                        fontSize = buttonSize,
                        padding = buttonPadding,
                        enabled = !rideActive,
                        onClick = onResetTrip
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = bikeName,
                    color = Color.White,
                    fontFamily = orbitron,
                    fontSize = titleSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (gpsActive) "GPS AKTIV" else "GPS WIRD GESUCHT",
                    color = if (gpsActive) Color(0xFF6ED38D) else Color(0xFFFF8A80),
                    fontFamily = orbitron,
                    fontSize = gpsSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(spacerHeight))

                Text(
                    text = String.format(
                        Locale.GERMANY,
                        "TRIP %.1f km · AVG %d km/h · %s",
                        trip.distance,
                        trip.averageSpeed,
                        formatRideTime(trip.rideTime)
                    ),
                    color = Color(0xFFB5C0CC),
                    fontFamily = orbitron,
                    fontSize = tripSize,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FooterAction(
                        text = if (rideActive) "STOPP" else "START",
                        color = if (rideActive) Color(0xFFFF8A80) else Color(0xFF6ED38D),
                        orbitron = orbitron,
                        fontSize = buttonSize,
                        padding = buttonPadding,
                        onClick = onToggleRide
                    )
                    FooterAction(
                        text = "RESET",
                        color = Color(0xFFD4AF37),
                        orbitron = orbitron,
                        fontSize = buttonSize,
                        padding = buttonPadding,
                        enabled = !rideActive,
                        onClick = onResetTrip
                    )
                }
            }
        }
    }
}

@Composable
private fun FooterAction(
    text: String,
    color: Color,
    orbitron: FontFamily,
    fontSize: androidx.compose.ui.unit.TextUnit,
    padding: PaddingValues,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.semantics {
            if (!enabled) stateDescription = "Während einer Fahrt nicht verfügbar"
        },
        contentPadding = padding
    ) {
        Text(
            text = text,
            color = if (enabled) color else Color(0xFF697787),
            fontFamily = orbitron,
            fontSize = fontSize,
            maxLines = 1
        )
    }
}
