package de.nest84.digitaltacho.sync

import com.google.gson.annotations.SerializedName
import de.nest84.digitaltacho.ride.RideRecord
import de.nest84.digitaltacho.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

private interface RideSyncService {
    @POST("device-api.php?action=ride")
    suspend fun upload(
        @Header("Authorization") authorization: String,
        @Body request: RideSyncRequest
    ): Response<RideSyncResponse>
}

private data class RideSyncRequest(val ride: RidePayload)

private data class RidePayload(
    val id: String,
    @SerializedName("started_at") val startedAt: Long,
    @SerializedName("ended_at") val endedAt: Long,
    @SerializedName("duration_seconds") val durationSeconds: Long,
    @SerializedName("distance_km") val distanceKm: Float,
    @SerializedName("average_speed") val averageSpeed: Int,
    @SerializedName("max_speed") val maxSpeed: Int,
    val title: String,
    val note: String
)

private data class RideSyncResponse(
    val ok: Boolean = false
)

object RideSyncClient {
    val isConfigured: Boolean
        get() = BuildConfig.RIDE_SYNC_BASE_URL.isNotEmpty()

    private val service: RideSyncService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.RIDE_SYNC_BASE_URL)
            .client(OkHttpClient.Builder().followRedirects(false).followSslRedirects(false).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RideSyncService::class.java)
    }

    suspend fun upload(token: String, ride: RideRecord): Boolean {
        if (!isConfigured || !token.matches(Regex("^[a-fA-F0-9]{64}$"))) return false
        val response = service.upload(
            authorization = "Bearer ${token.lowercase()}",
            request = RideSyncRequest(
                ride = RidePayload(
                    id = ride.id.toString(),
                    startedAt = ride.startedAt,
                    endedAt = ride.endedAt,
                    durationSeconds = ride.durationSeconds,
                    distanceKm = ride.distanceKm,
                    averageSpeed = ride.averageSpeed,
                    maxSpeed = ride.maxSpeed,
                    title = ride.title.orEmpty().trim().take(120),
                    note = ride.note.orEmpty().trim().take(500)
                )
            )
        )
        return response.isSuccessful && response.body()?.ok == true
    }
}
