package com.example.filemanager.data

data class TrashEntry(
    val trashName: String,
    val originalPath: String,
    val deletedAt: Long
)
