package de.nest84.digitaltacho

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import de.nest84.digitaltacho.gps.GpsManager
import de.nest84.digitaltacho.ride.RideLogManager
import de.nest84.digitaltacho.ride.RideRecord
import de.nest84.digitaltacho.ride.createRideRecord
import de.nest84.digitaltacho.settings.SettingsManager
import de.nest84.digitaltacho.settings.SettingsState
import de.nest84.digitaltacho.sync.RideSyncClient
import de.nest84.digitaltacho.time.TimeManager
import de.nest84.digitaltacho.trip.TripManager
import de.nest84.digitaltacho.trip.TripState
import de.nest84.digitaltacho.trip.TripStateSaver
import de.nest84.digitaltacho.ui.SettingsDialog
import de.nest84.digitaltacho.ui.MixtureCalculatorDialog
import de.nest84.digitaltacho.ui.RideLogDialog
import de.nest84.digitaltacho.ui.SpeedScreen
import de.nest84.digitaltacho.theme.DigitalTachoTheme
import de.nest84.digitaltacho.utils.formatRideTime
import de.nest84.digitaltacho.weather.WeatherManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            DigitalTachoTheme {
                DigitalTachoApp()
            }
        }
    }
}

@Composable
fun DigitalTachoApp() {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val orbitron = remember {
        FontFamily(Font(R.font.orbitron_bold))
    }
    val settingsManager = remember(context) {
        SettingsManager(context.applicationContext)
    }
    val rideLogManager = remember(context) {
        RideLogManager(context.applicationContext)
    }

    var settings by remember {
        mutableStateOf(
            SettingsState(
                showBackground = settingsManager.loadBackground(),
                nightMode = settingsManager.loadNightMode(),
                analogMode = settingsManager.loadAnalogMode(),
                landscapeMode = settingsManager.loadLandscape(),
                backgroundUri = settingsManager.loadBackgroundUri()
            )
        )
    }
    var locationPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasRequestedLocation by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        locationPermissionGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                locationPermissionGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val backgroundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            settings = settings.copy(
                showBackground = true,
                backgroundUri = uri.toString()
            )
            settingsManager.saveBackground(true)
            settingsManager.saveBackgroundUri(uri.toString())
        }
    }

    var currentTime by remember { mutableStateOf("") }
    var temperature by remember { mutableStateOf("--°C") }
    var weatherCode by remember { mutableIntStateOf(0) }
    var trendArrow by remember { mutableStateOf("↔") }
    var speed by remember { mutableIntStateOf(0) }
    var maxSpeed by rememberSaveable { mutableIntStateOf(0) }
    var gpsActive by remember { mutableStateOf(false) }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showRideLog by rememberSaveable { mutableStateOf(false) }
    var showMixtureCalculator by rememberSaveable { mutableStateOf(false) }
    var trip by rememberSaveable(stateSaver = TripStateSaver) { mutableStateOf(TripState()) }
    var rideActive by rememberSaveable { mutableStateOf(false) }
    var rideStartedAt by rememberSaveable { mutableStateOf<Long?>(null) }
    var savedRides by remember {
        mutableStateOf(rideLogManager.loadRides())
    }
    var weatherEnabled by remember { mutableStateOf(settingsManager.loadWeatherEnabled()) }
    var rideSyncEnabled by remember { mutableStateOf(false) }
    var rideSyncToken by remember { mutableStateOf("") }
    var lastHandledSyncSignal by remember { mutableIntStateOf(0) }
    var rideSyncSignal by remember { mutableIntStateOf(0) }
    var rideSyncStatus by remember { mutableStateOf("") }
    var rideSyncLastAt by remember { mutableStateOf(settingsManager.loadRideSyncLastAt()) }
    var rideSyncLastMessage by remember { mutableStateOf(settingsManager.loadRideSyncLastMessage()) }

    LaunchedEffect(Unit) {
        if (!locationPermissionGranted && !hasRequestedLocation) {
            hasRequestedLocation = true
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    LaunchedEffect(settings.landscapeMode) {
        activity?.requestedOrientation =
            if (settings.landscapeMode) {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
    }

    LaunchedEffect(rideSyncEnabled, rideSyncToken, rideSyncSignal) {
        if (rideSyncSignal <= lastHandledSyncSignal) return@LaunchedEffect
        lastHandledSyncSignal = rideSyncSignal
        if (RideSyncClient.isConfigured && rideSyncEnabled && rideSyncToken.matches(Regex("^[a-fA-F0-9]{64}$"))) {
            val pendingRides = rideLogManager.loadRides().filterNot { it.synced }
            var uploadedCount = 0
            pendingRides.forEach { ride ->
                val uploaded = try {
                    RideSyncClient.upload(rideSyncToken, ride)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    false
                }
                if (uploaded) {
                    savedRides = rideLogManager.markSynced(ride)
                    if (savedRides.any { it.id == ride.id && it.synced }) uploadedCount++
                }
            }
            if (pendingRides.isNotEmpty()) {
                val message = when {
                    uploadedCount == pendingRides.size -> "Alle offenen Fahrten wurden synchronisiert."
                    uploadedCount > 0 -> "$uploadedCount von ${pendingRides.size} Fahrt(en) synchronisiert."
                    else -> "Sync versucht. Wenn nichts ankommt, später erneut probieren."
                }
                rideSyncStatus = message
                rideSyncLastAt = System.currentTimeMillis()
                rideSyncLastMessage = message
                settingsManager.saveRideSyncStatus(rideSyncLastAt, rideSyncLastMessage)
            }
        }
    }

    GpsManager(
        permissionGranted = locationPermissionGranted,
        onSpeedChanged = {
            speed = it
            maxSpeed = maxOf(maxSpeed, it)
        },
        onGpsChanged = { gpsActive = it },
        onLocationChanged = { lat, lon ->
            latitude = lat
            longitude = lon
        }
    )

    if (weatherEnabled && locationPermissionGranted && gpsActive) {
        WeatherManager(
            latitude = latitude,
            longitude = longitude,
            onTemperatureChanged = { temperature = it },
            onTrendChanged = { trendArrow = it },
            onWeatherCodeChanged = { weatherCode = it }
        )
    }
    LaunchedEffect(weatherEnabled) {
        if (!weatherEnabled) {
            temperature = "--°C"
            trendArrow = "↔"
            weatherCode = 0
        }
    }

    TripManager(
        trip = trip,
        speed = speed,
        active = rideActive,
        gpsActive = gpsActive,
        onTripChanged = { if (rideActive) trip = it }
    )

    TimeManager(
        onTimeChanged = { currentTime = it },
        getCurrentTime = { de.nest84.digitaltacho.utils.getCurrentTime() }
    )

    SpeedScreen(
        speed = speed,
        analogMode = settings.analogMode,
        nightMode = settings.nightMode,
        orbitron = orbitron,
        gpsActive = gpsActive,
        currentTime = currentTime,
        weatherCode = weatherCode,
        temperature = temperature,
        trendArrow = trendArrow,
        maxSpeed = maxSpeed,
        trip = trip,
        showBackground = settings.showBackground,
        backgroundUri = settings.backgroundUri,
        rideActive = rideActive,
        onSettingsClick = { showSettings = true },
        onResetTrip = {
            if (!rideActive) {
                trip = TripState()
                maxSpeed = 0
            }
        },
        onToggleRide = {
            if (!rideActive) {
                trip = TripState()
                maxSpeed = 0
                rideStartedAt = System.currentTimeMillis()
                rideActive = true
            } else {
                val endedAt = System.currentTimeMillis()
                val record = createRideRecord(
                    trip = trip,
                    startedAt = rideStartedAt
                        ?: endedAt - trip.rideTime * 1_000L,
                    endedAt = endedAt
                )
                rideActive = false
                rideStartedAt = null
                if (record != null) {
                    savedRides = rideLogManager.addRide(record)
                    showRideLog = true
                }
            }
        }
    )

    SettingsDialog(
        visible = showSettings,
        locationPermissionGranted = locationPermissionGranted,
        onRequestLocationPermission = {
            if (hasRequestedLocation && activity != null &&
                !activity.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)
            ) {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                })
            } else {
                hasRequestedLocation = true
                permissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            }
        },
        showBackground = settings.showBackground,
        onShowBackgroundChange = {
            settings = settings.copy(showBackground = it)
            settingsManager.saveBackground(it)
        },
        hasCustomBackground = settings.backgroundUri != null,
        onChooseBackground = {
            backgroundLauncher.launch(arrayOf("image/*"))
        },
        onRemoveBackground = {
            settings = settings.copy(backgroundUri = null)
            settingsManager.saveBackgroundUri(null)
        },
        nightMode = settings.nightMode,
        onNightModeChange = {
            settings = settings.copy(nightMode = it)
            settingsManager.saveNightMode(it)
        },
        analogMode = settings.analogMode,
        onAnalogModeChange = {
            settings = settings.copy(analogMode = it)
            settingsManager.saveAnalogMode(it)
        },
        landscapeMode = settings.landscapeMode,
        onLandscapeModeChange = {
            settings = settings.copy(landscapeMode = it)
            settingsManager.saveLandscape(it)
        },
        savedRideCount = savedRides.size,
        unsyncedRideCount = savedRides.count { !it.synced },
        rideSyncStatus = rideSyncStatus,
        rideSyncLastAt = rideSyncLastAt,
        rideSyncLastMessage = rideSyncLastMessage,
        onOpenRideLog = {
            showSettings = false
            showRideLog = true
        },
        onOpenMixtureCalculator = {
            showSettings = false
            showMixtureCalculator = true
        },
        rideSyncEnabled = rideSyncEnabled,
        rideSyncToken = rideSyncToken,
        onRideSyncEnabledChange = { enabled ->
            rideSyncEnabled = enabled
            if (!enabled) rideSyncToken = ""
        },
        onRideSyncTokenChange = { token ->
            rideSyncToken = token.trim()
            rideSyncStatus = ""

        },
        onRetryRideSync = {
            rideSyncStatus = "Sync wird gestartet ..."
            rideSyncSignal++
        },
        onClearRideSyncToken = {
            rideSyncToken = ""
            rideSyncEnabled = false
            rideSyncStatus = "Online-Fahrtenbuch getrennt."
            rideSyncLastMessage = "Online-Fahrtenbuch getrennt."
            rideSyncLastAt = System.currentTimeMillis()
            settingsManager.saveRideSyncStatus(rideSyncLastAt, rideSyncLastMessage)
        },
        orbitron = orbitron,
        weatherEnabled = weatherEnabled,
        onWeatherEnabledChange = {
            weatherEnabled = it
            settingsManager.saveWeatherEnabled(it)
        },
        rideSyncAvailable = RideSyncClient.isConfigured,
        onDismiss = { showSettings = false }
    )

    RideLogDialog(
        visible = showRideLog,
        rides = savedRides,
        orbitron = orbitron,
        onUpdateRideDetails = { id, title, note ->
            savedRides = rideLogManager.updateRideDetails(id, title, note)
            rideSyncStatus = "Fahrtdetails gespeichert."

        },
        onShareRideLog = {
            shareWithFeedback(context) { shareRideLog(context, savedRides) }
        },
        onExportCsv = {
            shareWithFeedback(context) { shareRideLogCsv(context, savedRides) }
        },
        onShareRide = { ride ->
            shareWithFeedback(context) { shareSingleRide(context, ride) }
        },
        onDeleteRide = { id ->
            savedRides = rideLogManager.deleteRide(id)
        },
        onDeleteAll = {
            rideLogManager.deleteAll()
            savedRides = emptyList()
        },
        onDismiss = { showRideLog = false }
    )

    MixtureCalculatorDialog(
        visible = showMixtureCalculator,
        initialFuelLiters = settingsManager.loadMixtureFuelLiters(),
        initialSelectedRatio = settingsManager.loadMixtureSelectedRatio(),
        initialCustomRatio = settingsManager.loadMixtureCustomRatio(),
        orbitron = orbitron,
        onSave = { fuelLiters, selectedRatio, customRatio ->
            settingsManager.saveMixtureSettings(
                fuelLiters = fuelLiters,
                selectedRatio = selectedRatio,
                customRatio = customRatio
            )
        },
        onDismiss = { showMixtureCalculator = false }
    )
}

private fun shareWithFeedback(context: Context, action: () -> Unit) {
    try {
        action()
    } catch (_: Exception) {
        Toast.makeText(context, "Teilen gerade nicht möglich. Bitte erneut versuchen.", Toast.LENGTH_LONG).show()
    }
}

private fun shareRideLog(context: Context, rides: List<RideRecord>) {
    if (rides.isEmpty()) return

    val text = buildRideLogShareText(rides)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "DigitalTacho Fahrtenbuch")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Fahrtenbuch teilen"))
}

private fun shareRideLogCsv(context: Context, rides: List<RideRecord>) {
    if (rides.isEmpty()) return

    val exportDir = File(context.cacheDir, "exports").apply {
        mkdirs()
    }
    val file = File(
        exportDir,
        "DigitalTacho-Fahrtenbuch-${System.currentTimeMillis()}.csv"
    )
    file.writeText(buildRideLogCsvText(rides), Charsets.UTF_8)

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "DigitalTacho Fahrtenbuch CSV")
        putExtra(Intent.EXTRA_TEXT, "DigitalTacho Fahrtenbuch als CSV-Export. Keine Route, keine GPS-Rohdaten, keine Adresse.")
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, "CSV exportieren"))
}

private fun shareSingleRide(context: Context, ride: RideRecord) {
    val text = buildSingleRideShareText(ride)
    val title = ride.title?.takeIf { it.isNotBlank() } ?: "DigitalTacho Fahrt"
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Fahrt teilen"))
}

private fun buildSingleRideShareText(ride: RideRecord): String {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY)
    val title = ride.title?.takeIf { it.isNotBlank() } ?: "DigitalTacho Fahrt"

    return buildString {
        appendLine(title)
        appendLine(dateFormat.format(Date(ride.startedAt)))
        appendLine(
            String.format(
                Locale.GERMANY,
                "%.1f km · Ø %d km/h · MAX %d km/h · %s Fahrzeit",
                ride.distanceKm,
                ride.averageSpeed,
                ride.maxSpeed,
                formatRideTime(ride.durationSeconds)
            )
        )
        ride.note?.takeIf { it.isNotBlank() }?.let {
            appendLine()
            appendLine(it)
        }
        appendLine()
        appendLine("Keine Route, keine GPS-Rohdaten, keine Adresse.")
        appendLine("Geteilt mit DigitalTacho / NEST84")
    }.trim()
}

private fun buildRideLogCsvText(rides: List<RideRecord>): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.GERMANY)
    return buildString {
        appendLine(
            listOf(
                "id",
                "start",
                "ende",
                "dauer_sekunden",
                "dauer",
                "strecke_km",
                "durchschnitt_kmh",
                "max_kmh",
                "titel",
                "notiz",
                "sync_status"
            ).joinToString(";")
        )
        rides.sortedByDescending { it.startedAt }.forEach { ride ->
            appendLine(
                listOf(
                    ride.id.toString(),
                    dateFormat.format(Date(ride.startedAt)),
                    dateFormat.format(Date(ride.endedAt)),
                    ride.durationSeconds.toString(),
                    formatRideTime(ride.durationSeconds),
                    String.format(Locale.GERMANY, "%.1f", ride.distanceKm),
                    ride.averageSpeed.toString(),
                    ride.maxSpeed.toString(),
                    ride.title.orEmpty(),
                    ride.note.orEmpty(),
                    if (ride.synced) "synchronisiert" else "lokal"
                ).joinToString(";") { csvCell(it) }
            )
        }
    }
}

private fun csvCell(value: String): String {
    val clean = value.replace("\r", " ").replace("\n", " ").trim()
    val safe = if (clean.firstOrNull() in listOf('=', '+', '-', '@')) "'$clean" else clean
    return "\"" + safe.replace("\"", "\"\"") + "\""
}

private fun buildRideLogShareText(rides: List<RideRecord>): String {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY)
    val totalDistance = rides.sumOf { it.distanceKm.toDouble() }
    val totalSeconds = rides.sumOf { it.durationSeconds.toLong() }
    val averageSpeed = if (totalSeconds > 0) {
        (totalDistance / (totalSeconds / 3600.0)).toInt()
    } else {
        0
    }

    return buildString {
        appendLine("DigitalTacho Fahrtenbuch")
        appendLine(
            String.format(
                Locale.GERMANY,
                "%d Fahrt(en) · %.1f km · Ø %d km/h · %s Fahrzeit",
                rides.size,
                totalDistance,
                averageSpeed,
                formatRideTime(totalSeconds)
            )
        )
        appendLine()

        rides.sortedByDescending { it.startedAt }.forEachIndexed { index, ride ->
            val title = ride.title?.takeIf { it.isNotBlank() }
                ?: "Fahrt ${index + 1}"
            appendLine("$title · ${dateFormat.format(Date(ride.startedAt))}")
            appendLine(
                String.format(
                    Locale.GERMANY,
                    "%.1f km · Ø %d km/h · MAX %d km/h · %s",
                    ride.distanceKm,
                    ride.averageSpeed,
                    ride.maxSpeed,
                    formatRideTime(ride.durationSeconds)
                )
            )
            ride.note?.takeIf { it.isNotBlank() }?.let {
                appendLine(it)
            }
            appendLine()
        }

        appendLine("Gesendet mit DigitalTacho / NEST84")
    }.trim()
}
