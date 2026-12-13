package com.example.filemanager.util

import java.io.File

object FolderSize {

    fun calculate(file: File): Long = when {
        file.isFile -> file.length()
        else -> runCatching {
            file.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }.getOrDefault(0L)
    }
}
