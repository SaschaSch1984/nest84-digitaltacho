package de.nest84.digitaltacho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import de.nest84.digitaltacho.ride.RideRecord
import de.nest84.digitaltacho.theme.TachoGraphite
import de.nest84.digitaltacho.utils.formatRideTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RideLogDialog(
    visible: Boolean,
    rides: List<RideRecord>,
    orbitron: FontFamily,
    onUpdateRideDetails: (Long, String, String) -> Unit,
    onShareRideLog: () -> Unit,
    onExportCsv: () -> Unit,
    onShareRide: (RideRecord) -> Unit,
    onDeleteRide: (Long) -> Unit,
    onDeleteAll: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    var confirmDeleteAll by rememberSaveable(rides.size) { mutableStateOf(false) }
    val sortedRides = rides.sortedByDescending { it.startedAt }
    val totalDistance = sortedRides.sumOf { it.distanceKm.toDouble() }
    val totalSeconds = sortedRides.sumOf { it.durationSeconds.toLong() }
    val averageSpeed = if (totalSeconds > 0L) {
        (totalDistance / (totalSeconds / 3600.0)).toInt()
    } else {
        0
    }
    val openSyncs = sortedRides.count { !it.synced }
    val bestMaxSpeed = sortedRides.maxOfOrNull { it.maxSpeed } ?: 0

    AlertDialog(
        containerColor = TachoGraphite,
        onDismissRequest = onDismiss,
        modifier = Modifier
            .widthIn(max = 820.dp)
            .fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Column {
                Text(
                    text = "FAHRTENBUCH",
                    color = Color(0xFFD4AF37),
                    fontFamily = orbitron
                )
                Text(
                    text = "Lokal gespeichert · nur freiwillig synchronisiert",
                    color = Color(0xFF8FA3B8),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        },
        text = {
            if (sortedRides.isEmpty()) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    EmptyRideLog(orbitron)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "stats") {
                        RideLogStats(
                            rideCount = sortedRides.size,
                            totalDistance = totalDistance,
                            averageSpeed = averageSpeed,
                            bestMaxSpeed = bestMaxSpeed,
                            totalSeconds = totalSeconds,
                            openSyncs = openSyncs,
                            orbitron = orbitron
                        )
                    }
                    items(sortedRides, key = { it.id }) { ride ->
                        RideCard(
                            ride = ride,
                            orbitron = orbitron,
                            onSaveDetails = { title, note ->
                                onUpdateRideDetails(ride.id, title, note)
                            },
                            onShare = { onShareRide(ride) },
                            onDelete = { onDeleteRide(ride.id) }
                        )
                    }
                    item(key = "privacy") { PrivacyHint() }
                }
            }
        },
        dismissButton = {
            if (sortedRides.isNotEmpty()) {
                if (confirmDeleteAll) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { confirmDeleteAll = false }) {
                            Text(text = "ABBRECHEN", color = Color(0xFFB5C0CC))
                        }
                        TextButton(onClick = {
                            confirmDeleteAll = false
                            onDeleteAll()
                        }) {
                            Text(text = "WIRKLICH LÖSCHEN", color = Color(0xFFFF8A80))
                        }
                    }
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = onShareRideLog) {
                            Text(text = "TEILEN", color = Color(0xFFD4AF37))
                        }
                        TextButton(onClick = onExportCsv) {
                            Text(text = "CSV", color = Color(0xFF8FA3B8))
                        }
                        TextButton(onClick = { confirmDeleteAll = true }) {
                            Text(text = "ALLE LÖSCHEN", color = Color(0xFFFF8A80))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(text = "SCHLIESSEN", fontFamily = orbitron)
            }
        }
    )
}

@Composable
private fun EmptyRideLog(orbitron: FontFamily) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF080B0F), RoundedCornerShape(18.dp))
            .border(1.dp, Color(0x33D4AF37), RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        Text(
            text = "Noch keine Fahrten gespeichert.",
            color = Color.White,
            fontFamily = orbitron
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tippe unten auf START, fahr deine Runde und beende sie mit STOPP. Danach landet die Zusammenfassung hier.",
            color = Color(0xFFB8C7D9),
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        PrivacyHint()
    }
}

@Composable
private fun RideLogStats(
    rideCount: Int,
    totalDistance: Double,
    averageSpeed: Int,
    bestMaxSpeed: Int,
    totalSeconds: Long,
    openSyncs: Int,
    orbitron: FontFamily
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(
                label = "FAHRTEN",
                value = rideCount.toString(),
                helper = "$openSyncs offen",
                orbitron = orbitron,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "STRECKE",
                value = String.format(Locale.GERMANY, "%.1f km", totalDistance),
                helper = "gesamt",
                orbitron = orbitron,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(
                label = "Ø SPEED",
                value = "$averageSpeed km/h",
                helper = "über alles",
                orbitron = orbitron,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "MAX",
                value = "$bestMaxSpeed km/h",
                helper = formatRideTime(totalSeconds),
                orbitron = orbitron,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    helper: String,
    orbitron: FontFamily,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF090D12), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0x44D4AF37), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFFD4AF37),
            fontFamily = orbitron,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            color = Color.White,
            fontFamily = orbitron,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = helper,
            color = Color(0xFF8FA3B8),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RideCard(
    ride: RideRecord,
    orbitron: FontFamily,
    onSaveDetails: (String, String) -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var editing by rememberSaveable(ride.id) { mutableStateOf(false) }
    var confirmDelete by rememberSaveable(ride.id) { mutableStateOf(false) }
    var title by rememberSaveable(ride.id, ride.title) { mutableStateOf(ride.title.orEmpty()) }
    var note by rememberSaveable(ride.id, ride.note) { mutableStateOf(ride.note.orEmpty()) }
    val date = SimpleDateFormat(
        "dd.MM.yyyy · HH:mm",
        Locale.GERMANY
    ).format(Date(ride.startedAt))
    val displayTitle = ride.title?.takeIf { it.isNotBlank() } ?: "Fahrt"
    val syncText = if (ride.synced) "NEST84 ✓" else "lokal"
    val syncColor = if (ride.synced) Color(0xFF6EF18A) else Color(0xFFFFC400)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF080B0F), RoundedCornerShape(18.dp))
            .border(1.dp, Color(0x332A75FF), RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = date,
                    color = Color(0xFF8FA3B8),
                    fontSize = 11.sp,
                    maxLines = 1
                )
                Text(
                    text = displayTitle,
                    color = Color.White,
                    fontFamily = orbitron,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = syncText,
                color = syncColor,
                fontFamily = orbitron,
                fontSize = 10.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = String.format(
                Locale.GERMANY,
                "%.1f km · Ø %d km/h · MAX %d km/h · %s",
                ride.distanceKm,
                ride.averageSpeed,
                ride.maxSpeed,
                formatRideTime(ride.durationSeconds)
            ),
            color = Color(0xFFD4AF37),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        ride.note?.takeIf { it.isNotBlank() }?.let {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = it,
                color = Color(0xFFB8C7D9),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }

        if (editing) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(120) },
                label = { Text("Titel") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(500) },
                label = { Text("Notiz") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = Color(0xFF202833))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = onShare) {
                Text(
                    text = "TEILEN",
                    color = Color(0xFFB5C0CC),
                    fontSize = 12.sp
                )
            }
            TextButton(onClick = {
                if (editing) {
                    onSaveDetails(title, note)
                }
                editing = !editing
            }) {
                Text(
                    text = if (editing) "SPEICHERN" else "BEARBEITEN",
                    color = Color(0xFFD4AF37),
                    fontSize = 12.sp
                )
            }
            if (editing) {
                TextButton(onClick = {
                    title = ride.title.orEmpty()
                    note = ride.note.orEmpty()
                    editing = false
                }) {
                    Text(text = "ABBRECHEN", color = Color(0xFFB5C0CC), fontSize = 12.sp)
                }
            }
            if (!confirmDelete) {
                TextButton(onClick = { confirmDelete = true }) {
                    Text(text = "LÖSCHEN", color = Color(0xFFFF8A80), fontSize = 12.sp)
                }
            }
        }
        if (confirmDelete) {
            Text(text = "Diese Fahrt löschen?", color = Color(0xFFFF8A80), fontSize = 12.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(text = "ABBRECHEN", color = Color(0xFFB5C0CC), fontSize = 12.sp)
                }
                TextButton(onClick = onDelete) {
                    Text(text = "FAHRT LÖSCHEN", color = Color(0xFFFF8A80), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun PrivacyHint() {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF151307), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0x55FFC107), RoundedCornerShape(10.dp))
            .padding(10.dp),
        text = "Datenschutz: keine Route, keine GPS-Rohdaten, keine Adresse. Online geht nur, was du freiwillig synchronisierst.",
        color = Color(0xFFB8C7D9),
        fontSize = 10.sp,
        lineHeight = 14.sp
    )
}
