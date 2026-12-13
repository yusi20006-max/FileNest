package com.example.filemanager.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile

object SafManager {

    private const val PREF = "saf_prefs"
    private const val KEY = "tree_uris"

    fun roots(context: Context): List<Uri> {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY, emptySet()).orEmpty()
            .mapNotNull { runCatching { Uri.parse(it) }.getOrNull() }
    }

    fun addRoot(context: Context, uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }
        val set = roots(context).map { it.toString() }.toMutableSet().apply { add(uri.toString()) }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY, set).apply()
    }

    fun removeRoot(context: Context, uri: Uri) {
        runCatching {
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }
        val set = roots(context).filterNot { it == uri }.map { it.toString() }.toSet()
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY, set).apply()
    }

    fun tree(context: Context, uri: Uri): DocumentFile? = DocumentFile.fromTreeUri(context, uri)

    fun children(parent: DocumentFile): List<DocumentFile> = parent.listFiles().toList()
}
