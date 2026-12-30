package io.github.achmalearning.scootercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrivingLicenceCatalogTest {

    @Test
    fun recommendsCategoryByDisplacement() {
        assertNull(DrivingLicenceCatalog.recommendedCategoryForCc(null))
        assertNull(DrivingLicenceCatalog.recommendedCategoryForCc(0))
        assertEquals("AM", DrivingLicenceCatalog.recommendedCategoryForCc(50))
        assertEquals("A1", DrivingLicenceCatalog.recommendedCategoryForCc(125))
        assertEquals("A", DrivingLicenceCatalog.recommendedCategoryForCc(150))
        assertEquals("A", DrivingLicenceCatalog.recommendedCategoryForCc(300))
    }

    @Test
    fun estimatesStoppingDistancesMonotonically() {
        val at50 = DrivingLicenceCatalog.estimateStoppingDistance(50)
        val at100 = DrivingLicenceCatalog.estimateStoppingDistance(100)
        assertEquals(15, at50.reactionMeters)
        assertEquals(25, at50.dryTotalMeters)
        assertTrue(at50.wetTotalMeters > at50.dryTotalMeters)
        assertTrue(at100.dryTotalMeters > at50.dryTotalMeters)
    }
}
