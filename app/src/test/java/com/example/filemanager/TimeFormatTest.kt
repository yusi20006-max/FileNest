package com.example.filemanager

import com.example.filemanager.util.TimeFormat
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {

    @Test
    fun zero_isZeroClock() {
        assertEquals("00:00", TimeFormat.formatMs(0))
    }

    @Test
    fun sixtyFiveSeconds_isOneMinuteFive() {
        assertEquals("01:05", TimeFormat.formatMs(65_000))
    }

    @Test
    fun twoMinutes_isTwoMinutesZero() {
        assertEquals("02:00", TimeFormat.formatMs(120_000))
    }
}
