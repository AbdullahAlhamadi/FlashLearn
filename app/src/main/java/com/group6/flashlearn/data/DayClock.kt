package com.group6.flashlearn.data

import java.util.TimeZone

object DayClock {
    private const val MILLIS_PER_DAY = 86_400_000L

    /** Days since the epoch in the user's time zone, so "today" rolls over at local midnight. */
    fun epochDay(millis: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): Int =
        Math.floorDiv(millis + zone.getOffset(millis), MILLIS_PER_DAY).toInt()
}
