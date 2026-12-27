package com.ultraboost.app

import com.ultraboost.app.core.model.GameProfile
import com.ultraboost.app.core.model.RamSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceModelsTest {
    @Test
    fun gameProfilesContainAllExpectedModes() {
        val names = GameProfile.entries.map { it.label }
        assertEquals(listOf("BALANCED", "PERFORMANCE", "EXTREME"), names)
    }

    @Test
    fun ramSnapshotUsageIsWithinBounds() {
        val snap = RamSnapshot(
            totalBytes = 8_000_000_000L,
            availableBytes = 3_000_000_000L,
            usedBytes = 5_000_000_000L,
            lowMemory = false,
            usagePercent = 62
        )
        assertTrue(snap.usagePercent in 0..100)
        assertEquals(snap.totalBytes, snap.availableBytes + snap.usedBytes)
    }
}
