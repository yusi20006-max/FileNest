package com.example.filemanager.util

import com.example.filemanager.data.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object DeepSearch {

    suspend fun search(root: File, query: String, limit: Int = 200): List<FileItem> =
        withContext(Dispatchers.IO) {
            root.walkTopDown()
                .filter { it.isFile && it.name.contains(query, ignoreCase = true) }
                .take(limit)
                .map(::FileItem)
                .toList()
        }
}
