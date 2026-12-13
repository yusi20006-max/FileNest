package com.example.filemanager

import com.example.filemanager.util.BatchRenamer
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class BatchRenamerTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun replacesHashWithPaddedNumberAndKeepsExtension() {
        val dir = temp.newFolder("items")
        val files = listOf(File(dir, "a.txt"), File(dir, "b.txt"))
        val plan = BatchRenamer.plan(files, "note_#", start = 3, digits = 2)
        assertEquals(listOf("note_03.txt", "note_04.txt"), plan.map { it.targetName })
    }

    @Test
    fun appendsNumberWhenPatternHasNoHash() {
        val dir = temp.newFolder("folders")
        val folders = listOf(File(dir, "old"), File(dir, "new"))
        val plan = BatchRenamer.plan(folders, "album")
        assertEquals(listOf("album_1", "album_2"), plan.map { it.targetName })
    }
}
