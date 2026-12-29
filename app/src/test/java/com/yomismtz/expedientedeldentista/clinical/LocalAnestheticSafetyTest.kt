package com.yomismtz.expedientedeldentista.clinical

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAnestheticSafetyTest {
    @Test fun pediatricLidocaineUsesConservativeAapdMaximum() {
        val result = calculatePediatricDentalAnestheticLimit(PediatricDentalAnesthetic.LIDOCAINE, 20.0, 8.0)
        assertEquals(AnestheticCalculationStatus.VALID, result.status)
        assertEquals(88.0, result.maxMg!!, 0.001)
        assertEquals(36.0, result.mgPerCartridge!!, 0.001)
        assertEquals(2, result.wholeCartridges)
    }

    @Test fun articaineIsNotCalculatedBelowFourYears() {
        val result = calculatePediatricDentalAnestheticLimit(PediatricDentalAnesthetic.ARTICAINE, 15.0, 3.9)
        assertEquals(AnestheticCalculationStatus.BELOW_MINIMUM_AGE, result.status)
        assertNull(result.maxMg)
    }

    @Test fun bupivacaineIsNotCalculatedBelowTwelveYears() {
        val result = calculatePediatricDentalAnestheticLimit(PediatricDentalAnesthetic.BUPIVACAINE, 30.0, 11.9)
        assertEquals(AnestheticCalculationStatus.BELOW_MINIMUM_AGE, result.status)
    }

    @Test fun amideDoseIsReducedThirtyPercentBelowSixMonths() {
        val result = calculatePediatricDentalAnestheticLimit(PediatricDentalAnesthetic.LIDOCAINE, 5.0, 0.4)
        assertEquals(AnestheticCalculationStatus.VALID, result.status)
        assertEquals(3.08, result.appliedMgPerKg!!, 0.001)
        assertEquals(15.4, result.maxMg!!, 0.001)
    }

    @Test fun mepivacaineTwoPercentUsesCorrectCartridgeStrength() {
        val result = calculatePediatricDentalAnestheticLimit(PediatricDentalAnesthetic.MEPIVACAINE_2_WITH_LEVONORDEFRIN, 20.0, 8.0)
        assertEquals(36.0, result.mgPerCartridge!!, 0.001)
        assertEquals(88.0, result.maxMg!!, 0.001)
    }

    @Test fun adultAgeDoesNotReceivePediatricDoseCalculation() {
        val result = calculatePediatricDentalAnestheticLimit(PediatricDentalAnesthetic.LIDOCAINE, 70.0, 18.0)
        assertEquals(AnestheticCalculationStatus.NOT_PEDIATRIC_REFERENCE, result.status)
        assertNull(result.maxMg)
    }

    @Test fun invalidWeightIsRejected() {
        val result = calculatePediatricDentalAnestheticLimit(PediatricDentalAnesthetic.LIDOCAINE, 0.0, 8.0)
        assertEquals(AnestheticCalculationStatus.INVALID_WEIGHT, result.status)
        assertTrue(result.maxMg == null)
    }
}
