package com.example.filemanager.util

import java.io.File

data class RenamePlan(val source: File, val targetName: String)

object BatchRenamer {

    fun plan(items: List<File>, pattern: String, start: Int = 1, digits: Int = 2): List<RenamePlan> {
        val template = pattern.trim().ifEmpty { "file_#" }
        val hasNumberPlaceholder = "#" in template
        return items.mapIndexed { index, source ->
            val rawNumber = (start + index).toString()
            val number = if (hasNumberPlaceholder) {
                rawNumber.padStart(digits.coerceAtLeast(1), '0')
            } else {
                rawNumber
            }
            val base = if (hasNumberPlaceholder) template.replace("#", number) else "${template}_$number"
            val extension = source.extension.let { ext -> if (source.isDirectory || ext.isEmpty()) "" else ".$ext" }
            val targetName = if (extension.isNotEmpty() && !base.lowercase().endsWith(extension.lowercase())) {
                base + extension
            } else {
                base
            }
            RenamePlan(source, targetName.ifBlank { source.name })
        }
    }
}
