package com.example.filemanager.util

import com.example.filemanager.data.FileItem

enum class SortField { NAME, SIZE, DATE }

object FileSorter {

    fun sort(items: List<FileItem>, field: SortField, asc: Boolean): List<FileItem> {
        val comparator = Comparator<FileItem> { a, b ->
            val folderCmp = b.isDirectory.compareTo(a.isDirectory)
            if (folderCmp != 0) return@Comparator folderCmp
            when (field) {
                SortField.NAME -> a.name.lowercase().compareTo(b.name.lowercase())
                SortField.SIZE -> a.size.compareTo(b.size)
                SortField.DATE -> a.lastModified.compareTo(b.lastModified)
            }
        }
        val sorted = items.sortedWith(comparator)
        return if (asc) sorted else sorted.reversed()
    }
}
