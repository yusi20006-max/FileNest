package com.example.filemanager

import com.example.filemanager.util.MediaPlaylist
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class MediaPlaylistTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun groupsAudioAndVideoFromSameFolder() {
        val dir = temp.newFolder("media")
        val b = File(dir, "b.mp3").apply { createNewFile() }
        val a = File(dir, "a.mp4").apply { createNewFile() }
        File(dir, "note.txt").createNewFile()

        val list = MediaPlaylist.around(b)
        assertEquals(listOf(a, b), list)
        assertEquals(1, MediaPlaylist.indexOf(list, b))
    }

    @Test
    fun missingFolderFallsBackToSingleItem() {
        val file = File(temp.root, "alone.mp3")
        assertEquals(listOf(file), MediaPlaylist.around(file))
    }
}
