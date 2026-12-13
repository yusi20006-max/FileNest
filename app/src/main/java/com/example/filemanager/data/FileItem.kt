package com.example.filemanager.data

import com.example.filemanager.util.FileKind
import com.example.filemanager.util.MimeTypes
import java.io.File

class FileItem(val file: File) {
    val name: String get() = file.name
    val isDirectory: Boolean get() = file.isDirectory
    val size: Long get() = file.length()
    val lastModified: Long get() = file.lastModified()
    val extension: String get() = MimeTypes.extension(name)
    val kind: FileKind get() = if (isDirectory) FileKind.FOLDER else MimeTypes.kind(name)
    val path: String get() = file.absolutePath

    override fun equals(other: Any?): Boolean =
        other is FileItem && other.path == path

    override fun hashCode(): Int = path.hashCode()
}
