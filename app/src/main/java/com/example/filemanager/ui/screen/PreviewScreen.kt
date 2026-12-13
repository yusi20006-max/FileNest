@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.filemanager.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.filemanager.data.FileItem
import com.example.filemanager.util.FileKind
import com.example.filemanager.util.MimeTypes
import com.example.filemanager.util.ShareUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PreviewScreen(path: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val file = remember(path) { File(path) }
    val item = remember(path) { FileItem(file) }

    val text by produceState<String?>(null, path) {
        value = withContext(Dispatchers.IO) {
            if (MimeTypes.isTextFile(file.name)) {
                runCatching {
                    file.bufferedReader().useLines { lines -> lines.take(500).joinToString("\n") }
                }.getOrNull()
            } else {
                null
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                title = { Text(item.name, maxLines = 1) },
                actions = {
                    IconButton(onClick = { ShareUtils.share(context, listOf(file)) }) {
                        Icon(Icons.Default.Share, "اشتراک‌گذاری")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            when {
                item.kind == FileKind.IMAGE -> AsyncImage(
                    model = file,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentScale = ContentScale.Crop
                )

                text != null -> Text(
                    text = text.orEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall
                )

                else -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FileIcon(item.kind, Modifier.size(96.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "حجم: ${MimeTypes.humanSize(item.size)}",
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Text(
                "تاریخ: ${formatDate(item.lastModified)}",
                modifier = Modifier.padding(horizontal = 12.dp)
            )
Text(
                "مسیر: $path",
                modifier = Modifier.padding(horizontal = 12.dp),
                style = MaterialTheme.typography.bodySmall
            )

            if (item.kind != FileKind.FOLDER && text == null) {
                Button(
                    onClick = {
                        val opened = ShareUtils.open(context, file)
                        if (!opened) {
                            Toast.makeText(
                                context,
                                "برنامه‌ای برای باز کردن این فایل پیدا نشد",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text("باز کردن با برنامه دیگر")
                }
            }
        }
    }
}
