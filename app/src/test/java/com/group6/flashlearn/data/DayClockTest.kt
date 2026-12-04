package com.group6.flashlearn.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class DayClockTest {

    private val riyadh = TimeZone.getTimeZone("Asia/Riyadh") // UTC+3, no DST
    private val utc = TimeZone.getTimeZone("UTC")

    // 2026-01-10T22:30:00Z, which is 01:30 on Jan 11 in Riyadh.
    private val lateEveningUtc = 1_768_084_200_000L

    @Test
    fun dayRollsOverAtLocalMidnight() {
        assertEquals(DayClock.epochDay(lateEveningUtc, utc) + 1, DayClock.epochDay(lateEveningUtc, riyadh))
    }

    @Test
    fun sameLocalDay_givesSameEpochDay() {
        val oneHour = 3_600_000L
        // 21:30Z on Jan 10 is 00:30 Jan 11 in Riyadh, same local day as 01:30.
        assertEquals(DayClock.epochDay(lateEveningUtc - oneHour, riyadh), DayClock.epochDay(lateEveningUtc, riyadh))
    }

    @Test
    fun beforeEpoch_roundsDown() {
        assertEquals(-1, DayClock.epochDay(-1L, utc))
    }
}
