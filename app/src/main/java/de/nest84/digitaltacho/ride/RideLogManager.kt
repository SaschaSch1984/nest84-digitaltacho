package de.nest84.digitaltacho.ride

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class RideLogManager(context: Context) {
    private val preferences = context.getSharedPreferences(
        "digital_tacho_ride_log",
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    fun loadRides(): List<RideRecord> {
        val json = preferences.getString(KEY_RIDES, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<RideRecord>>() {}.type
            gson.fromJson<List<RideRecord>>(json, type).orEmpty()
                .sortedByDescending { it.startedAt }
        }.getOrDefault(emptyList())
    }

    fun addRide(ride: RideRecord): List<RideRecord> {
        val rides = (listOf(ride) + loadRides())
            .distinctBy { it.id }
            .sortedByDescending { it.startedAt }
        saveRides(rides)
        return rides
    }

    fun deleteRide(id: Long): List<RideRecord> {
        val rides = loadRides().filterNot { it.id == id }
        saveRides(rides)
        return rides
    }

    fun deleteAll() {
        preferences.edit().remove(KEY_RIDES).apply()
    }

    fun markSynced(expectedRide: RideRecord): List<RideRecord> {
        val rides = markUploadedRideSynced(loadRides(), expectedRide)
        saveRides(rides)
        return rides
    }

    fun updateRideDetails(
        id: Long,
        title: String,
        note: String
    ): List<RideRecord> {
        val cleanTitle = title.trim().take(120)
        val cleanNote = note.trim().take(500)
        val rides = loadRides().map { ride ->
            if (ride.id == id) {
                val changed = ride.title.orEmpty() != cleanTitle ||
                    ride.note.orEmpty() != cleanNote
                ride.copy(
                    title = cleanTitle.ifBlank { null },
                    note = cleanNote.ifBlank { null },
                    synced = if (changed) false else ride.synced
                )
            } else {
                ride
            }
        }
        saveRides(rides)
        return rides
    }

    private fun saveRides(rides: List<RideRecord>) {
        preferences.edit()
            .putString(KEY_RIDES, gson.toJson(rides))
            .apply()
    }

    private companion object {
        const val KEY_RIDES = "rides"
    }
}
