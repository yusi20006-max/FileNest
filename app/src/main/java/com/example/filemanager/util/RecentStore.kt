package com.example.filemanager.util

import android.content.Context

data class RecentItem(val path: String, val time: Long)

class RecentStore(context: Context) {
    private val prefs = context.getSharedPreferences("recent_prefs", Context.MODE_PRIVATE)

    fun all(): List<RecentItem> =
        prefs.getStringSet("recent", emptySet()).orEmpty()
            .mapNotNull { entry ->
                val parts = entry.split("\t")
                if (parts.size == 2) RecentItem(parts[0], parts[1].toLongOrNull() ?: 0L) else null
            }
            .sortedByDescending { it.time }

    fun add(path: String) {
        val existing = all().filterNot { it.path == path }.toMutableList()
        existing.add(0, RecentItem(path, System.currentTimeMillis()))
        val set = existing.take(30).map { "${it.path}\t${it.time}" }.toSet()
        prefs.edit().putStringSet("recent", set).apply()
    }

    fun clear() = prefs.edit().remove("recent").apply()
}
