package com.example.filemanager.data

import android.net.Uri
import androidx.documentfile.provider.DocumentFile

class DocItem(val doc: DocumentFile) {
    val name: String get() = doc.name ?: "بدون نام"
    val isDirectory: Boolean get() = doc.isDirectory
    val size: Long get() = doc.length()
    val lastModified: Long get() = doc.lastModified()
    val uri: Uri get() = doc.uri
    val type: String? get() = doc.type
}
