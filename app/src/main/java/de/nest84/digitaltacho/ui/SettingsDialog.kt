package de.nest84.digitaltacho.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import de.nest84.digitaltacho.R
import de.nest84.digitaltacho.theme.TachoGraphite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsDialog(
    visible: Boolean,
    showBackground: Boolean,
    onShowBackgroundChange: (Boolean) -> Unit,
    hasCustomBackground: Boolean,
    onChooseBackground: () -> Unit,
    onRemoveBackground: () -> Unit,
    nightMode: Boolean,
    onNightModeChange: (Boolean) -> Unit,
    analogMode: Boolean,
    onAnalogModeChange: (Boolean) -> Unit,
    landscapeMode: Boolean,
    onLandscapeModeChange: (Boolean) -> Unit,
    savedRideCount: Int,
    unsyncedRideCount: Int,
    rideSyncStatus: String,
    rideSyncLastAt: Long,
    rideSyncLastMessage: String,
    onOpenRideLog: () -> Unit,
    onOpenMixtureCalculator: () -> Unit,
    rideSyncEnabled: Boolean,
    rideSyncToken: String,
    onRideSyncEnabledChange: (Boolean) -> Unit,
    onRideSyncTokenChange: (String) -> Unit,
    onRetryRideSync: () -> Unit,
    onClearRideSyncToken: () -> Unit,
    orbitron: FontFamily,
    onDismiss: () -> Unit,
    locationPermissionGranted: Boolean = true,
    onRequestLocationPermission: () -> Unit = {},
    weatherEnabled: Boolean = false,
    onWeatherEnabledChange: (Boolean) -> Unit = {},
    rideSyncAvailable: Boolean = false
) {
    if (!visible) return

    val uriHandler = LocalUriHandler.current
    val rideSyncTokenValid = rideSyncToken.matches(Regex("^[a-fA-F0-9]{64}$"))

    AlertDialog(
        containerColor = TachoGraphite,
        titleContentColor = Color(0xFFD4AF37),
        textContentColor = Color.White,
        onDismissRequest = onDismiss,
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Text(
                text = "EINSTELLUNGEN",
                fontFamily = orbitron,
                color = Color(0xFFD4AF37)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                SettingsSectionTitle("ANZEIGE", orbitron)
                SettingCheckbox(
                    checked = showBackground,
                    label = "Hintergrund anzeigen",
                    orbitron = orbitron,
                    onCheckedChange = onShowBackgroundChange
                )
                OutlinedButton(
                    onClick = onChooseBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eigenes Fahrzeugfoto wählen", fontFamily = orbitron)
                }
                if (hasCustomBackground) {
                    OutlinedButton(
                        onClick = onRemoveBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Eigenes Foto entfernen", fontFamily = orbitron)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                SettingCheckbox(
                    checked = landscapeMode,
                    label = "Querformat",
                    orbitron = orbitron,
                    onCheckedChange = onLandscapeModeChange
                )
                Text(
                    text = "Breite Anzeige für die Fahrzeughalterung.",
                    color = Color(0xFF8FA3B8),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
                SettingCheckbox(
                    checked = nightMode,
                    label = "Nachtmodus",
                    orbitron = orbitron,
                    onCheckedChange = onNightModeChange
                )
                SettingCheckbox(
                    checked = analogMode,
                    label = "Analogtacho",
                    orbitron = orbitron,
                    onCheckedChange = onAnalogModeChange
                )

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFF303030))
                Spacer(modifier = Modifier.height(8.dp))

                SettingsSectionTitle("GPS", orbitron)
                Text(
                    text = if (locationPermissionGranted) {
                        "Genauer Standort ist erlaubt."
                    } else {
                        "Für den Tacho bitte genauen Standort erlauben."
                    },
                    color = if (locationPermissionGranted) Color(0xFFB5C0CC) else Color(0xFFD4AF37),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                if (!locationPermissionGranted) {
                    OutlinedButton(
                        onClick = onRequestLocationPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("GPS-Zugriff erlauben", fontFamily = orbitron)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF303030))
                Spacer(modifier = Modifier.height(10.dp))

                SettingsSectionTitle("WERKZEUGE", orbitron)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenRideLog,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Fahrtenbuch ($savedRideCount)",
                            fontFamily = orbitron
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenMixtureCalculator,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Gemischrechner",
                            fontFamily = orbitron
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF303030))
                Spacer(modifier = Modifier.height(10.dp))

                SettingsSectionTitle("WETTER", orbitron)
                SettingCheckbox(
                    checked = weatherEnabled,
                    label = "Online-Wetter aktivieren",
                    orbitron = orbitron,
                    onCheckedChange = onWeatherEnabledChange
                )
                Text(
                    text = "Bei Aktivierung erhält Open-Meteo während der GPS-Nutzung auf 0,01° gerundete Koordinaten und deine IP-Adresse.",
                    color = Color(0xFFB8C7D9),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                HorizontalDivider(color = Color(0xFF303030))
                SettingsSectionTitle("ONLINE-FAHRTENBUCH", orbitron)
                if (!rideSyncAvailable) {
                    Text(
                        text = "Kein Sync-Server konfiguriert. Dein Fahrtenbuch bleibt auf diesem Gerät.",
                        color = Color(0xFFB8C7D9),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                } else {
                    Text(
                        text = "Nur auf ausdrücklichen Wunsch werden alle offenen Fahrten inkl. Zeit, Strecke, Tempo, Titel und Notiz an den konfigurierten Server gesendet. Keine GPS-Route.",
                        color = Color(0xFFB8C7D9),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    SettingCheckbox(
                        checked = rideSyncEnabled,
                        label = "Manuellen Sync erlauben",
                        orbitron = orbitron,
                        onCheckedChange = onRideSyncEnabledChange
                    )
                    if (rideSyncEnabled) {
                        OutlinedTextField(
                            value = rideSyncToken,
                            onValueChange = { onRideSyncTokenChange(it.trim().take(64)) },
                            label = { Text("Geräteschlüssel (nur für diese Sitzung)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (rideSyncTokenValid) "$unsyncedRideCount Fahrt(en) offen." else "64 hexadezimale Zeichen erforderlich.",
                            color = Color(0xFFB8C7D9),
                            fontSize = 11.sp
                        )
                        if (rideSyncStatus.isNotBlank()) {
                            Text(text = rideSyncStatus, fontSize = 11.sp)
                        }
                        if (rideSyncLastAt > 0L || rideSyncLastMessage.isNotBlank()) {
                            Text(text = "Letzter Sync: " + formatRideSyncTime(rideSyncLastAt) + " · " + rideSyncLastMessage, fontSize = 10.sp)
                        }
                        OutlinedButton(
                            onClick = onRetryRideSync,
                            enabled = rideSyncTokenValid && unsyncedRideCount > 0,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Offene Fahrten jetzt senden", fontFamily = orbitron)
                        }
                        TextButton(onClick = onClearRideSyncToken) {
                            Text("Schlüssel aus App entfernen", color = Color(0xFFFF6B6B))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            uriHandler.openUri("https://nest84.de/")
                        }
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.nest84_logo),
                        contentDescription = "NEST84-Website öffnen",
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "NEST84",
                        color = Color(0xFFD4AF37),
                        fontFamily = orbitron
                    )
                    Text(
                        text = "Privat fahren, nur freiwillig veröffentlichen.",
                        color = Color(0xFF8FA3B8),
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(
                    text = "FERTIG",
                    fontFamily = orbitron
                )
            }
        }
    )
}

@Composable
private fun SettingsSectionTitle(
    text: String,
    orbitron: FontFamily
) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        color = Color(0xFFD4AF37),
        fontFamily = orbitron,
        fontSize = 12.sp,
        letterSpacing = 1.sp
    )
}

private fun formatRideSyncTime(timestamp: Long): String {
    if (timestamp <= 0L) return "noch nie"
    return SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY).format(Date(timestamp))
}

@Composable
private fun SettingCheckbox(
    checked: Boolean,
    label: String,
    orbitron: FontFamily,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(
            text = label,
            color = Color.White,
            fontFamily = orbitron,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f).padding(start = 10.dp)
        )
    }
}
