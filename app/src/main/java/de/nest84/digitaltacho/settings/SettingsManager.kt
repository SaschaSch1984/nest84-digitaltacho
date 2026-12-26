package de.nest84.digitaltacho.settings

import android.content.Context

class SettingsManager(

    private val context: Context

) {

    private val prefs =

        context.getSharedPreferences(

            "digital_tacho_settings",

            Context.MODE_PRIVATE

        )

    init {
        // Remove credentials persisted by the old private version.
        prefs.edit().remove("ride_sync_token").remove("ride_sync_enabled").apply()
    }

    fun saveNightMode(

        value: Boolean

    ) {

        prefs.edit()

            .putBoolean(

                "night_mode",

                value

            )

            .apply()

    }

    fun loadNightMode(): Boolean {

        return prefs.getBoolean(

            "night_mode",

            false

        )

    }

    fun saveAnalogMode(

        value: Boolean

    ) {

        prefs.edit()

            .putBoolean(

                "analog_mode",

                value

            )

            .apply()

    }

    fun loadAnalogMode(): Boolean {

        return prefs.getBoolean(

            "analog_mode",

            false

        )

    }

    fun saveBackground(

        value: Boolean

    ) {

        prefs.edit()

            .putBoolean(

                "background",

                value

            )

            .apply()

    }

    fun loadBackground(): Boolean {

        return prefs.getBoolean(

            "background",

            true

        )

    }

    fun saveLandscape(

        value: Boolean

    ) {

        prefs.edit()

            .putBoolean(

                "landscape",

                value

            )

            .apply()

    }

    fun loadLandscape(): Boolean {

        return prefs.getBoolean(

            "landscape",

            true

        )

    }

    fun saveBackgroundUri(value: String?) {
        prefs.edit().apply {
            if (value == null) {
                remove("background_uri")
            } else {
                putString("background_uri", value)
            }
        }.apply()
    }

    fun loadBackgroundUri(): String? {
        return prefs.getString("background_uri", null)
    }

    fun saveMixtureSettings(
        fuelLiters: Float,
        selectedRatio: Int,
        customRatio: Int
    ) {
        prefs.edit()
            .putFloat("mixture_fuel_liters", fuelLiters)
            .putInt("mixture_selected_ratio", selectedRatio)
            .putInt("mixture_custom_ratio", customRatio)
            .apply()
    }

    fun loadMixtureFuelLiters(): Float {
        return prefs.getFloat("mixture_fuel_liters", 5f)
    }

    fun loadMixtureSelectedRatio(): Int {
        return prefs.getInt("mixture_selected_ratio", 50)
    }

    fun loadMixtureCustomRatio(): Int {
        return prefs.getInt("mixture_custom_ratio", 40)
    }

    fun loadWeatherEnabled(): Boolean = prefs.getBoolean("weather_enabled", false)

    fun saveWeatherEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("weather_enabled", enabled).apply()
    }

    fun saveRideSyncStatus(timestamp: Long, message: String) {
        prefs.edit()
            .putLong("ride_sync_last_at", timestamp)
            .putString("ride_sync_last_message", message.trim())
            .apply()
    }

    fun loadRideSyncLastAt(): Long {
        return prefs.getLong("ride_sync_last_at", 0L)
    }

    fun loadRideSyncLastMessage(): String {
        return prefs.getString("ride_sync_last_message", "").orEmpty()
    }

}
