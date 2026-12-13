package com.example.filemanager.util

import java.util.Locale

enum class FileKind { FOLDER, IMAGE, VIDEO, AUDIO, DOCUMENT, ARCHIVE, OTHER }

object MimeTypes {

    private val IMAGE_EXT = setOf("jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "heic")
    private val VIDEO_EXT = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp")
    private val AUDIO_EXT = setOf("mp3", "wav", "ogg", "m4a", "flac", "aac")
    private val DOC_EXT = setOf(
        "txt", "md", "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "csv",
        "json", "xml", "html", "htm", "css", "js", "kt", "java", "c", "cpp", "py",
        "log", "ini", "properties", "rtf"
    )
    private val ARCHIVE_EXT = setOf("zip", "rar", "7z", "tar", "gz", "apk")
    private val TEXT_EXT = setOf(
        "txt", "md", "json", "xml", "html", "htm", "css", "js", "kt", "java",
        "c", "cpp", "py", "log", "ini", "csv", "properties", "rtf", "sh"
    )

    fun extension(name: String): String {
        val idx = name.lastIndexOf('.')
        return if (idx >= 0 && idx < name.length - 1) {
            name.substring(idx + 1).lowercase(Locale.US)
        } else ""
    }

    fun kind(name: String, isDirectory: Boolean = false): FileKind {
        if (isDirectory) return FileKind.FOLDER
        return when (extension(name)) {
            in IMAGE_EXT -> FileKind.IMAGE
            in VIDEO_EXT -> FileKind.VIDEO
            in AUDIO_EXT -> FileKind.AUDIO
            in DOC_EXT -> FileKind.DOCUMENT
            in ARCHIVE_EXT -> FileKind.ARCHIVE
            else -> FileKind.OTHER
        }
    }

    fun isTextFile(name: String): Boolean = extension(name) in TEXT_EXT

    fun humanSize(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "%.1f KB".format(bytes / 1024.0)
        bytes < 1024 * 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024))
        else -> "%.2f GB".format(bytes / (1024.0 * 1024 * 1024))
    }
}
