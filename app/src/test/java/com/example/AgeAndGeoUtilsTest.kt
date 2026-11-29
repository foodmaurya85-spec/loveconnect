package com.example

import com.example.data.model.AgeAndGeoUtils
import com.example.data.model.AgeVerificationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class AgeAndGeoUtilsTest {

    private fun localDate(year: Int, month: Int, day: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }

    @Test
    fun verifyAdultAge_allowsExactEighteenthBirthdayToday() {
        val ref = localDate(2026, 11, 28)
        val result = AgeAndGeoUtils.verifyAdultAge("2008-11-28", referenceDate = ref)
        assertEquals(AgeVerificationResult.Verified(18), result)
        assertEquals(18, AgeAndGeoUtils.calculateAge("2008-11-28", referenceDate = ref))
    }

    @Test
    fun verifyAdultAge_blocksOneDayBeforeEighteenthBirthday() {
        val ref = localDate(2026, 11, 28)
        val result = AgeAndGeoUtils.verifyAdultAge("2008-11-29", referenceDate = ref)
        assertEquals(AgeVerificationResult.Underage(17), result)
        assertEquals(17, AgeAndGeoUtils.calculateAge("2008-11-29", referenceDate = ref))
    }

    @Test
    fun verifyAdultAge_handlesLeapYearBirthdaysAccurately() {
        val beforeLeapRollover = localDate(2026, 2, 28)
        assertEquals(
            AgeVerificationResult.Underage(17),
            AgeAndGeoUtils.verifyAdultAge("2008-02-29", referenceDate = beforeLeapRollover)
        )

        val afterLeapRollover = localDate(2026, 3, 1)
        assertEquals(
            AgeVerificationResult.Verified(18),
            AgeAndGeoUtils.verifyAdultAge("2008-02-29", referenceDate = afterLeapRollover)
        )
    }

    @Test
    fun verifyAdultAge_rejectsImpossibleCalendarAndFutureDates() {
        val ref = localDate(2026, 11, 28)

        assertTrue(AgeAndGeoUtils.verifyAdultAge("", referenceDate = ref) is AgeVerificationResult.Empty)
        assertTrue(AgeAndGeoUtils.verifyAdultAge("invalid-date", referenceDate = ref) is AgeVerificationResult.Invalid)
        assertTrue(AgeAndGeoUtils.verifyAdultAge("1999-02-30", referenceDate = ref) is AgeVerificationResult.Invalid)
        assertTrue(AgeAndGeoUtils.verifyAdultAge("2001-04-31", referenceDate = ref) is AgeVerificationResult.Invalid)
        assertTrue(AgeAndGeoUtils.verifyAdultAge("2005-02-29", referenceDate = ref) is AgeVerificationResult.Invalid)
        assertTrue(AgeAndGeoUtils.verifyAdultAge("2026-11-29", referenceDate = ref) is AgeVerificationResult.Invalid)
        assertTrue(AgeAndGeoUtils.verifyAdultAge("2027-01-01", referenceDate = ref) is AgeVerificationResult.Invalid)

        assertNull(AgeAndGeoUtils.calculateAge("1999-02-30", referenceDate = ref))
        assertNull(AgeAndGeoUtils.calculateAge("2027-01-01", referenceDate = ref))
    }

    @Test
    fun dobUtcMillisConversion_roundTripsWithoutTimezoneShift() {
        val millis = AgeAndGeoUtils.dobToUtcMillis("1998-06-15")
        assertNotNull(millis)
        assertEquals("1998-06-15", AgeAndGeoUtils.formatUtcMillisAsDob(millis!!))
    }

    @Test
    fun roundToCoarseBucket_hidesExactCoordinates() {
        val rounded = AgeAndGeoUtils.roundToCoarseBucket(37.774929)
        assertEquals(37.75, rounded, 0.001)
    }

    @Test
    fun approxDistanceKm_computesPositiveCityDistance() {
        val sfToOakland = AgeAndGeoUtils.approxDistanceKm(37.75, -122.45, 37.80, -122.25)
        assertTrue(sfToOakland in 10..30)
    }
}

