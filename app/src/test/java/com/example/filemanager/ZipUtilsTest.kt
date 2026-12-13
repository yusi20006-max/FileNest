package com.example.filemanager

import com.example.filemanager.util.ZipUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlinx.coroutines.test.runTest
import java.io.File

class ZipUtilsTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun passwordZip_thenUnzipWithPassword() = runTest {
        val src = temp.newFolder("secret-src")
        val out = temp.newFolder("secret-out")
        val source = File(src, "a.txt").apply { writeText("رمزدار") }
        val archive = ZipUtils.zip(listOf(source), out, "secret.zip", "pass123") { _, _ -> }.getOrThrow()
        assertTrue(ZipUtils.isEncrypted(archive))
        val dest = File(out, "extracted")
        ZipUtils.unzip(archive, dest, "pass123") {}.getOrThrow()
        assertEquals("رمزدار", File(dest, "a.txt").readText())
    }

    @Test
    fun zipThenUnzip_restoresContent() = runTest {
        val src = temp.newFolder("src")
        val out = temp.newFolder("out")
        File(src, "a.txt").writeText("سلام")
        val sub = File(src, "sub").apply { mkdirs() }
        File(sub, "b.txt").writeText("world")

        val archive = ZipUtils.zip(listOf(src), out, "backup.zip") { _, _ -> }.getOrThrow()
        assertTrue(archive.exists())

        val dest = File(out, "extracted")
        ZipUtils.unzip(archive, dest) {}.getOrThrow()

        assertEquals("سلام", File(dest, "src/a.txt").readText())
        assertEquals("world", File(dest, "src/sub/b.txt").readText())
    }
}
