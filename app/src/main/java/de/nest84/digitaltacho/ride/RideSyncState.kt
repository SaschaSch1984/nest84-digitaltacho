package de.nest84.digitaltacho.ride

internal fun markUploadedRideSynced(
    rides: List<RideRecord>,
    uploadedRide: RideRecord
): List<RideRecord> = rides.map { currentRide ->
    // Details may have changed while the upload was waiting for its response.
    if (currentRide.syncPayload() == uploadedRide.syncPayload()) {
        currentRide.copy(synced = true)
    } else {
        currentRide
    }
}

private fun RideRecord.syncPayload(): RideRecord = copy(
    title = title.orEmpty().trim().take(120),
    note = note.orEmpty().trim().take(500),
    synced = false
)
