@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.filemanager.ui.saf

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.filemanager.data.DocItem
import com.example.filemanager.ui.screen.FileIcon
import com.example.filemanager.ui.screen.formatDate
import com.example.filemanager.ui.screen.kindLabel
import com.example.filemanager.util.MimeTypes

@Composable
fun SafScreen(onBack: () -> Unit, vm: SafViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.messages.collect { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    var dialog by remember { mutableIntStateOf(0) } // 0 none, 1 folder, 2 file

    val pickTree = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) vm.onPicked(uri) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { if (state.current != null) vm.goUp() else onBack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                title = {
                    Text(if (state.current != null) state.current?.name ?: "پوشه" else "پوشه‌های حافظه")
                },
                actions = {
                    if (state.current == null) {
                        IconButton(onClick = { pickTree.launch(null) }) {
                            Icon(Icons.Default.Add, "افزودن پوشه")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.current != null) {
                ExtendedFloatingActionButton(
                    onClick = { dialog = 1 },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("پوشه جدید") }
                )
            }
        }
    ) { padding ->
        if (state.current == null) {
            Column(Modifier.padding(padding).fillMaxSize()) {
                Text(
                    "پوشه‌هایی که از حافظه انتخاب کرده‌اید",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(16.dp)
                )
                if (state.roots.isEmpty()) {
                    Text(
                        "هنوز پوشه‌ای اضافه نشده است. دکمه‌ی + را بزنید و یک پوشه را انتخاب کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                    OutlinedButton(
                        onClick = { pickTree.launch(null) },
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(Icons.Default.Folder, null)
                        Spacer(Modifier.width(8.dp))
                        Text("انتخاب پوشه")
                    }
                }
                LazyColumn(Modifier.fillMaxSize()) {
                    items(state.roots, key = { it.toString() }) { uri ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            onClick = { vm.openRoot(uri) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Folder,
                                    null,
                                    tint = androidx.compose.ui.graphics.Color(0xFFF2A93B),
                                    modifier = Modifier.padding(12.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(uri.lastPathSegment ?: "پوشه")
                                    Text(
                                        uri.toString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { vm.removeRoot(uri) }) {
                                    Icon(Icons.Default.Delete, "حذف")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize()) {
                items(state.items, key = { it.uri.toString() }) { doc ->
                    SafRow(
                        doc = doc,
                        onClick = { vm.openEntry(doc) },
                        onDelete = { vm.delete(doc) }
                    )
                }
            }
        }
    }

    when (dialog) {
        1 -> NameDialog(
            title = "پوشه جدید",
            confirmLabel = "ساخت",
            onConfirm = { vm.createFolder(it); dialog = 0 },
            onDismiss = { dialog = 0 }
        )

        2 -> NameDialog(
            title = "فایل متنی جدید",
            confirmLabel = "ساخت",
            onConfirm = { vm.createTextFile(it); dialog = 0 },
            onDismiss = { dialog = 0 }
        )
    }
}

@Composable
private fun SafRow(doc: DocItem, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FileIcon(MimeTypes.kind(doc.name, doc.isDirectory))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(doc.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                if (doc.isDirectory) kindLabel(MimeTypes.kind(doc.name, true))
                else "${MimeTypes.humanSize(doc.size)} · ${formatDate(doc.lastModified)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!doc.isDirectory) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "حذف")
            }
        }
    }
}

@Composable
private fun NameDialog(
    title: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true)
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim()) }) {
                Text(confirmLabel)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
