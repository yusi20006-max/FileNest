package com.example.filemanager

import com.example.filemanager.util.FileKind
import com.example.filemanager.util.MimeTypes
import org.junit.Assert.assertEquals
import org.junit.Test

class MimeTypesTest {

    @Test
    fun extension_extractsLowercase() {
        assertEquals("jpg", MimeTypes.extension("Photo.JPG"))
    }

    @Test
    fun extension_withoutDot_isEmpty() {
        assertEquals("", MimeTypes.extension("README"))
    }

    @Test
    fun kind_png_isImage() {
        assertEquals(FileKind.IMAGE, MimeTypes.kind("a.png"))
    }

    @Test
    fun kind_mp4_isVideo() {
        assertEquals(FileKind.VIDEO, MimeTypes.kind("clip.mp4"))
    }

    @Test
    fun kind_zip_isArchive() {
        assertEquals(FileKind.ARCHIVE, MimeTypes.kind("data.zip"))
    }

    @Test
    fun kind_mp3_isAudio() {
        assertEquals(FileKind.AUDIO, MimeTypes.kind("song.MP3"))
    }

    @Test
    fun kind_pdf_isDocument() {
        assertEquals(FileKind.DOCUMENT, MimeTypes.kind("guide.pdf"))
    }

    @Test
    fun unknownExtension_isOther() {
        assertEquals(FileKind.OTHER, MimeTypes.kind("video.xyz"))
    }

    @Test
    fun humanSize_zeroBytes() {
        assertEquals("0 B", MimeTypes.humanSize(0))
    }
}
