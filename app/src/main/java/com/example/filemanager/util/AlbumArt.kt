package com.example.filemanager.util

import java.io.File

object AlbumArt {
    private val imageExtensions = setOf("jpg", "jpeg", "png", "webp")

    fun coverFile(mediaFile: File): File? {
        if (mediaFile.isDirectory) return null
        val parent = mediaFile.parentFile ?: return null
        return parent.listFiles()
            ?.filter { !it.isDirectory && it.extension.lowercase() in imageExtensions }
            ?.firstOrNull {
                it.nameWithoutExtension.equals(mediaFile.nameWithoutExtension, ignoreCase = true)
            }
    }
}
