package de.nest84.digitaltacho

import de.nest84.digitaltacho.ride.RideRecord
import de.nest84.digitaltacho.ride.markUploadedRideSynced
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RideSyncStateTest {
    private val uploaded = RideRecord(1L, 100L, 200L, 100L, 2f, 72, 80, "Runde", "Notiz")

    @Test
    fun unchangedUploadedRideIsMarkedSynced() {
        assertTrue(markUploadedRideSynced(listOf(uploaded), uploaded).single().synced)
    }

    @Test
    fun editingDetailsDuringUploadKeepsCurrentRidePending() {
        val edited = uploaded.copy(note = "Neue Notiz")
        assertEquals(edited, markUploadedRideSynced(listOf(edited), uploaded).single())
    }

    @Test
    fun changedTripMetricsAreNotMarkedSynced() {
        val edited = uploaded.copy(distanceKm = 3f)
        assertFalse(markUploadedRideSynced(listOf(edited), uploaded).single().synced)
    }

    @Test
    fun otherRidesRemainUnchanged() {
        val other = uploaded.copy(id = 2L)
        val result = markUploadedRideSynced(listOf(uploaded, other), uploaded)
        assertTrue(result.first().synced)
        assertEquals(other, result.last())
    }

    @Test
    fun deletedRideIsNotRestoredWhenItsUploadCompletes() {
        assertTrue(markUploadedRideSynced(emptyList(), uploaded).isEmpty())
    }

    @Test
    fun equivalentWirePayloadsCanBeMarkedSynced() {
        val current = uploaded.copy(title = " Runde ", note = null)
        val sent = uploaded.copy(note = "", synced = true)
        assertTrue(markUploadedRideSynced(listOf(current), sent).single().synced)
    }
}
