package com.example.filemanager.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.filemanager.util.FileKind
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(lastModified: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(lastModified))

fun kindLabel(kind: FileKind): String = when (kind) {
    FileKind.FOLDER -> "پوشه"
    FileKind.IMAGE -> "تصویر"
    FileKind.VIDEO -> "ویدیو"
    FileKind.AUDIO -> "صوت"
    FileKind.DOCUMENT -> "سند"
    FileKind.ARCHIVE -> "آرشیو"
    FileKind.OTHER -> "فایل"
}

@Composable
fun FileIcon(kind: FileKind, modifier: Modifier = Modifier.size(44.dp)) {
    val (vector, tint) = when (kind) {
        FileKind.FOLDER -> Icons.Default.Folder to Color(0xFFF2A93B)
        FileKind.IMAGE -> Icons.Default.Image to Color(0xFF3B82F6)
        FileKind.VIDEO -> Icons.Default.PlayArrow to Color(0xFF8B5CF6)
        FileKind.AUDIO -> Icons.Default.PlayArrow to Color(0xFFEC4899)
        FileKind.DOCUMENT -> Icons.Default.Description to Color(0xFF0E7C66)
        FileKind.ARCHIVE -> Icons.Default.InsertDriveFile to Color(0xFF64748B)
        FileKind.OTHER -> Icons.Default.InsertDriveFile to Color(0xFF64748B)
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(vector, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
    }
}
