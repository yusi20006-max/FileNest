package com.example.filemanager

import com.example.filemanager.util.NameValidator
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class NameValidatorTest {

    @Test
    fun emptyName_rejected() {
        assertNotNull(NameValidator.error("   "))
    }

    @Test
    fun forbiddenCharacters_rejected() {
        assertNotNull(NameValidator.error("bad/name"))
        assertNotNull(NameValidator.error("bad:name"))
        assertNotNull(NameValidator.error("bad?name"))
    }

    @Test
    fun dotNames_rejected() {
        assertNotNull(NameValidator.error("."))
        assertNotNull(NameValidator.error(".."))
    }

    @Test
    fun trailingDot_rejected() {
        assertNotNull(NameValidator.error("folder."))
    }

    @Test
    fun validName_accepted() {
        assertNull(NameValidator.error("تصاویر خانوادگی"))
    }
}
