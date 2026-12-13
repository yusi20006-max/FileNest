package com.example.filemanager

import com.example.filemanager.util.AlbumArt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class AlbumArtTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun findsSameStemJpgCover() {
        val dir = temp.newFolder("music")
        val audio = File(dir, "song.mp3").apply { createNewFile() }
        File(dir, "song.jpg").createNewFile()
        File(dir, "other.png").createNewFile()
        assertEquals("song.jpg", AlbumArt.coverFile(audio)?.name)
    }

    @Test
    fun returnsNullWithoutCover() {
        val dir = temp.newFolder("empty")
        val audio = File(dir, "song.mp3").apply { createNewFile() }
        assertNull(AlbumArt.coverFile(audio))
    }
}
