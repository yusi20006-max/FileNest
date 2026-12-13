package com.example.filemanager

import com.example.filemanager.util.Versioning
import org.junit.Assert.assertEquals
import org.junit.Test

class VersioningTest {

    @Test
    fun mapsSemanticVersionToMonotonicCode() {
        assertEquals(10000, Versioning.versionCode(1, 0, 0))
        assertEquals(10001, Versioning.versionCode(1, 0, 1))
        assertEquals(10402, Versioning.versionCode(1, 4, 2))
        assertEquals(20000, Versioning.versionCode(2, 0, 0))
    }
}
