package com.example.filemanager

import com.example.filemanager.data.FileItem
import com.example.filemanager.util.SortField
import com.example.filemanager.util.FileSorter
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FileSorterTest {

    @get:Rule
    val temp = TemporaryFolder()

    private fun file(name: String, bytes: Long): FileItem {
        val f = File(temp.root, name)
        f.writeBytes(ByteArray(bytes.toInt()))
        return FileItem(f)
    }

    private fun folder(name: String): FileItem {
        val f = File(temp.root, name).apply { mkdir() }
        return FileItem(f)
    }

    @Test
    fun foldersComeFirst_thenNameAscending() {
        val items = listOf(file("b.txt", 10), folder("zdir"), file("a.txt", 5))
        val sorted = FileSorter.sort(items, SortField.NAME, asc = true)
        assertEquals("zdir", sorted[0].name)
        assertEquals("a.txt", sorted[1].name)
        assertEquals("b.txt", sorted[2].name)
    }

    @Test
    fun sizeDescending_largestFirst() {
        val items = listOf(file("small.txt", 10), file("large.txt", 500), file("mid.txt", 100))
        val sorted = FileSorter.sort(items, SortField.SIZE, asc = false)
        assertEquals("large.txt", sorted[0].name)
        assertEquals("small.txt", sorted[2].name)
    }
}
