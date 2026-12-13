package com.example.filemanager.util

import java.io.File

object MediaPlaylist {

    fun around(current: File): List<File> {
        val parent = current.parentFile ?: return listOf(current)
        val media = parent.listFiles()
            ?.filter { !it.isDirectory && (MimeTypes.kind(it.name) == FileKind.VIDEO || MimeTypes.kind(it.name) == FileKind.AUDIO) }
            ?.sortedBy { it.name.lowercase() }
            .orEmpty()
        if (media.isEmpty()) return listOf(current)
        val index = media.indexOfFirst { it.absolutePath == current.absolutePath }
        return if (index < 0) listOf(current) else media
    }

    fun indexOf(list: List<File>, current: File): Int =
        list.indexOfFirst { it.absolutePath == current.absolutePath }.coerceAtLeast(0)
}
