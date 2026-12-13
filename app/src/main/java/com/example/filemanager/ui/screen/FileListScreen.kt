@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.filemanager.ui.screen

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.filemanager.R
import com.example.filemanager.data.Favorite
import com.example.filemanager.data.FileItem
import com.example.filemanager.data.FileRepository
import com.example.filemanager.data.TrashEntry
import com.example.filemanager.ui.FileManagerViewModel
import com.example.filemanager.ui.settings.SettingsViewModel
import com.example.filemanager.ui.settings.ViewMode
import com.example.filemanager.util.FileKind
import com.example.filemanager.util.FolderSize
import com.example.filemanager.util.MimeTypes
import com.example.filemanager.util.RecentItem
import com.example.filemanager.util.ShareUtils
import com.example.filemanager.util.SortField
import com.example.filemanager.util.ZipUtils
import kotlinx.coroutines.launch
import java.io.File

private enum class DialogKind {
    NONE, NEW_FOLDER, RENAME, DOWNLOAD, DELETE, NEW_FILE,
    BATCH_RENAME, ZIP_PASSWORD, EXTRACT_PASSWORD
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileListScreen(
    onOpenFile: (String) -> Unit,
    onOpenSaf: () -> Unit,
    onOpenSettings: () -> Unit,
    vm: FileManagerViewModel = viewModel(),
    settings: SettingsViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val settingsState by settings.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        vm.messages.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    var showSearch by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showFilterRow by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf(DialogKind.NONE) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                roots = state.roots,
                favorites = state.favorites,
                recent = state.recent,
                onOpenRoot = { scope.launch { drawerState.close() }; vm.openRoot(it) },
                onOpenFavorite = { scope.launch { drawerState.close() }; vm.openFavorite(it) },
                onOpenRecent = { scope.launch { drawerState.close() }; onOpenFile(it) },
                onOpenSaf = { scope.launch { drawerState.close() }; onOpenSaf() },
                onOpenSettings = { scope.launch { drawerState.close() }; onOpenSettings() },
                onToggleTrash = { scope.launch { drawerState.close() }; vm.toggleTrash() },
                onClearRecent = vm::clearRecent
            )
        }
    ) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            if (state.selection.isNotEmpty()) {
                SelectionTopBar(state.selection.size, state.selection.firstOrNull(), vm) { dialog = it }
            } else {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, "منو")
                        }
                    },
                    title = { Text(state.currentDir?.name ?: stringResource(R.string.app_name)) },
                    actions = {
                        IconButton(onClick = { showSearch = !showSearch }) {
                            Icon(Icons.Default.Search, "جستجو")
                        }
                        IconButton(onClick = { showFilterRow = !showFilterRow }) {
                            Icon(Icons.Default.FilterList, "فیلتر")
                        }
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.Default.Sort, "مرتب‌سازی")
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortMenuItem("نام", SortField.NAME, state.sortField, state.sortAsc) {
                                    vm.cycleSort(SortField.NAME); showSortMenu = false
                                }
                                SortMenuItem("حجم", SortField.SIZE, state.sortField, state.sortAsc) {
                                    vm.cycleSort(SortField.SIZE); showSortMenu = false
                                }
                                SortMenuItem("تاریخ", SortField.DATE, state.sortField, state.sortAsc) {
                                    vm.cycleSort(SortField.DATE); showSortMenu = false
                                }
                            }
                        }
                        val isFavorite = state.favorites.any { it.path == state.currentDir?.absolutePath }
                        IconButton(onClick = vm::toggleFavorite) {
                            Icon(
                                if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                "نشان",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary
                                else androidx.compose.ui.graphics.Color.Unspecified
                            )
                        }
                        IconButton(onClick = settings::toggleView) {
                            Icon(
                                if (settingsState.viewMode == ViewMode.GRID) Icons.Default.ViewList
                                else Icons.Default.GridView,
                                "تغییر نما"
                            )
                        }
                        IconButton(onClick = { vm.reload() }) {
                            Icon(Icons.Default.Refresh, "رفرش")
                        }
                        IconButton(onClick = { dialog = DialogKind.DOWNLOAD }) {
                            Icon(Icons.Default.Download, "دانلود از لینک")
                        }
                        Box {
                            IconButton(onClick = { showMoreMenu = true }) {
                                Icon(Icons.Default.MoreVert, "بیشتر")
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = showMoreMenu,
                                onDismissRequest = { showMoreMenu = false }
                            ) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("فایل متنی جدید") },
                                    onClick = {
                                        showMoreMenu = false
                                        dialog = DialogKind.NEW_FILE
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("انتخاب پوشه از حافظه") },
                                    onClick = {
                                        showMoreMenu = false
                                        onOpenSaf()
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("فشرده‌سازی انتخاب‌شده (ZIP)") },
                                    onClick = {
                                        showMoreMenu = false
                                        dialog = DialogKind.ZIP_PASSWORD
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("استخراج فایل ZIP انتخاب‌شده") },
                                    onClick = {
                                        showMoreMenu = false
                                        vm.extractSelectedZip()
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("زباله‌دان") },
                                    onClick = {
                                        showMoreMenu = false
                                        vm.toggleTrash()
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("جستجوی عمقی در زیرپوشه‌ها") },
                                    onClick = {
                                        showMoreMenu = false
                                        vm.searchDeep()
                                    }
                                )
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (state.currentDir != null) {
                ExtendedFloatingActionButton(
                    onClick = { dialog = DialogKind.NEW_FOLDER },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("پوشه جدید") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.downloading) {
                LinearProgressIndicator(
                    progress = { state.downloadProgress / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "دانلود ${state.downloadProgress}%",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(8.dp)
                )
            }
            if (state.copying) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = {
                            if (state.copyTotal == 0) 0f
                            else state.copyDone.toFloat() / state.copyTotal
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("${state.copyDone}/${state.copyTotal}", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (showSearch) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = vm::onQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    placeholder = { Text("جستجو در نام فایل…") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true
                )
            }
            if (showFilterRow) FilterChips(state.filterKind, vm::setFilter)

            if (state.currentDir == null) {
                RootPanel(
                    favorites = state.favorites,
                    recent = state.recent,
                    roots = state.roots,
                    onOpenRoot = vm::openRoot,
                    onOpenFavorite = vm::openFavorite,
                    onOpenRecent = { path -> vm.recordOpen(path); onOpenFile(path) },
                    onClearRecent = vm::clearRecent,
                    onRemoveFavorite = vm::removeFavorite,
                    onOpenSaf = onOpenSaf
                )
            } else if (state.showTrash) {
                TrashPanel(
                    entries = state.trashEntries,
                    onRestore = vm::restoreEntry,
                    onDeleteForever = vm::deleteForever,
                    onEmpty = vm::emptyTrash,
                    onClose = vm::toggleTrash
                )
            } else {
                BreadcrumbRow(state.currentDir!!, state.roots, vm::reload)
                StatsRow(state.items)
                ClipboardBanner(state.clipboard.size, state.clipMode.clipModeName(), vm::pasteClipboard, vm::clearClipboard)
                when {
                    state.items.isEmpty() -> EmptyState(hasQuery = state.query.isNotBlank())
                    else -> FileList(
                        items = state.items,
                        selection = state.selection,
                        viewMode = settingsState.viewMode,
                        onFolderOpen = vm::reload,
                        onFileOpen = { path -> vm.recordOpen(path); onOpenFile(path) },
                        onToggleSelect = vm::toggleSelect,
                        onShowInfo = vm::showInfo
                    )
                }
            }
        }
    }
    }

    when (dialog) {
        DialogKind.NEW_FOLDER -> NewFolderDialog(onConfirm = {
            vm.createFolder(it); dialog = DialogKind.NONE
        }, onDismiss = { dialog = DialogKind.NONE })

        DialogKind.NEW_FILE -> NewFileDialog(onConfirm = {
            vm.createTextFile(it); dialog = DialogKind.NONE
        }, onDismiss = { dialog = DialogKind.NONE })

        DialogKind.RENAME -> RenameDialog(
            currentName = state.selection.firstOrNull()?.let { File(it).name }.orEmpty(),
            onConfirm = { vm.renameSelected(it); dialog = DialogKind.NONE },
            onDismiss = { dialog = DialogKind.NONE }
        )

        DialogKind.DOWNLOAD -> DownloadDialog(onConfirm = {
            vm.download(it); dialog = DialogKind.NONE
        }, onDismiss = { dialog = DialogKind.NONE })

        DialogKind.DELETE -> DeleteDialog(onConfirm = {
            vm.deleteSelected(); dialog = DialogKind.NONE
        }, onDismiss = { dialog = DialogKind.NONE })

        DialogKind.BATCH_RENAME -> BatchRenameDialog(onConfirm = { pattern, start ->
            vm.batchRenameSelected(pattern, start); dialog = DialogKind.NONE
        }, onDismiss = { dialog = DialogKind.NONE })

        DialogKind.ZIP_PASSWORD -> ZipPasswordDialog(onConfirm = { password ->
            vm.compressSelected(password.ifBlank { null }); dialog = DialogKind.NONE
        }, onDismiss = { dialog = DialogKind.NONE })

        DialogKind.EXTRACT_PASSWORD -> ExtractPasswordDialog(onConfirm = { password ->
            vm.extractSelectedZip(password); dialog = DialogKind.NONE
        }, onDismiss = { dialog = DialogKind.NONE })

        DialogKind.NONE -> Unit
    }

    state.infoPath?.let { path ->
        InfoDialog(
            item = FileItem(File(path)),
            onOpen = {
                val opened = ShareUtils.open(context, it)
                if (!opened) Toast.makeText(context, "برنامه‌ای برای باز کردن پیدا نشد", Toast.LENGTH_SHORT).show()
            },
            onShare = { ShareUtils.share(context, listOf(it)) },
            onDismiss = vm::clearInfo
        )
    }

    if (state.showDeepResults) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = vm::closeDeepResults,
            title = { Text("نتایج جستجوی عمقی (${state.deepResults.size})") },
            text = {
                LazyColumn(Modifier.height(320.dp)) {
                    items(state.deepResults, key = { it.path }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFile(item.path) }
                                .padding(vertical = 8.dp)
                        ) {
                            FileIcon(item.kind)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1
                                )
                                Text(
                                    item.path,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = vm::closeDeepResults) { Text("بستن") } }
        )
    }
}

@Composable
private fun TrashPanel(
    entries: List<TrashEntry>,
    onRestore: (TrashEntry) -> Unit,
    onDeleteForever: (TrashEntry) -> Unit,
    onEmpty: () -> Unit,
    onClose: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                "زباله‌دان",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onEmpty) { Text("تخلیه") }
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, "بستن") }
        }
        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("زباله‌دان خالی است")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp)) {
                items(entries, key = { it.trashName + it.deletedAt }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.trashName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1
                            )
                            Text(
                                entry.originalPath,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onRestore(entry) }) {
                            Icon(Icons.Default.Restore, "بازیابی")
                        }
                        IconButton(onClick = { onDeleteForever(entry) }) {
                            Icon(Icons.Default.DeleteForever, "حذف دائمی")
                        }
                    }
                }
            }
        }
    }
}

private fun com.example.filemanager.ui.ClipMode.clipModeName(): String =
    if (this == com.example.filemanager.ui.ClipMode.COPY) "کپی" else "برش"

@Composable
private fun SelectionTopBar(
    count: Int,
    selectedPath: String?,
    vm: FileManagerViewModel,
    openDialog: (DialogKind) -> Unit
) {
    val context = LocalContext.current
    val encrypted = selectedPath?.let { ZipUtils.isEncrypted(File(it)) } == true
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = vm::clearSelection) { Icon(Icons.Default.Close, "بستن") }
        },
        title = { Text("$count مورد انتخاب‌شده") },
        actions = {
            IconButton(onClick = vm::selectAll) { Icon(Icons.Default.Check, "همه") }
            IconButton(onClick = vm::invertSelection) { Icon(Icons.Default.FilterList, "معکوس کردن انتخاب") }
            IconButton(onClick = { openDialog(DialogKind.ZIP_PASSWORD) }) {
                Icon(Icons.Default.Archive, "فشرده‌سازی")
            }
            IconButton(onClick = {
                if (encrypted) openDialog(DialogKind.EXTRACT_PASSWORD) else vm.extractSelectedZip()
            }) { Icon(Icons.Default.Unarchive, "استخراج ZIP") }
            IconButton(onClick = vm::copySelected) { Icon(Icons.Default.ContentCopy, "کپی") }
            IconButton(onClick = vm::cutSelected) { Icon(Icons.Default.ContentCut, "برش") }
            IconButton(
                onClick = vm::pasteClipboard,
                enabled = vm.state.value.clipboard.isNotEmpty()
            ) { Icon(Icons.Default.ContentPaste, "چسباندن") }
            if (count == 1) {
                IconButton(onClick = { openDialog(DialogKind.RENAME) }) {
                    Icon(Icons.Default.Edit, "تغییر نام")
                }
            }
            if (count > 1) {
                IconButton(onClick = { openDialog(DialogKind.BATCH_RENAME) }) {
                    Icon(Icons.Default.Edit, "تغییر نام گروهی")
                }
            }
            IconButton(onClick = { vm.shareSelected(context) }) {
                Icon(Icons.Default.Share, "اشتراک‌گذاری")
            }
            IconButton(onClick = { openDialog(DialogKind.DELETE) }) {
                Icon(Icons.Default.Delete, "حذف به زباله‌دان")
            }
        }
    )
}

@Composable
private fun SortMenuItem(
    label: String,
    field: SortField,
    currentField: SortField,
    asc: Boolean,
    onPick: () -> Unit
) {
    androidx.compose.material3.DropdownMenuItem(
        text = {
            Row {
                Text(label)
                Spacer(Modifier.width(8.dp))
                Text(if (currentField == field) if (asc) "▲" else "▼" else "")
            }
        },
        onClick = onPick
    )
}

@Composable
private fun FilterChips(selected: FileKind?, onSelect: (FileKind?) -> Unit) {
    val chips = listOf(
        null to "همه",
        FileKind.IMAGE to "تصاویر",
        FileKind.VIDEO to "ویدیوها",
        FileKind.AUDIO to "صوت",
        FileKind.DOCUMENT to "اسناد",
        FileKind.ARCHIVE to "آرشیو"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        chips.forEach { (kind, label) ->
            FilterChip(
                selected = selected == kind,
                onClick = { onSelect(kind) },
                label = { Text(label) },
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}

@Composable
private fun RootPanel(
    favorites: List<Favorite>,
    recent: List<RecentItem>,
    roots: List<FileRepository.Root>,
    onOpenRoot: (FileRepository.Root) -> Unit,
    onOpenFavorite: (Favorite) -> Unit,
    onOpenRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onRemoveFavorite: (Favorite) -> Unit,
    onOpenSaf: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(
                    androidx.compose.ui.graphics.Color(0xFF10265A),
                    androidx.compose.ui.graphics.Color(0xFF07132B),
                    androidx.compose.ui.graphics.Color(0xFF050A16)
                ))).padding(20.dp)
        ) {
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium,
                    color = androidx.compose.ui.graphics.Color(0xFFEFF4FF))
                Spacer(Modifier.height(4.dp))
                Text("فایل‌هایتان، مرتب و همیشه در دسترس", style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color(0xFFB7C9E8))
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DashboardMetric("${roots.size}", "حافظه")
                    Spacer(Modifier.width(22.dp))
                    DashboardMetric("${favorites.size}", "نشان")
                    Spacer(Modifier.width(22.dp))
                    DashboardMetric("${recent.size}", "اخیر")
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("دسترسی سریع", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            Text("${roots.size} حافظه در دسترس", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(10.dp))
        roots.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth()) {
                pair.forEach { root ->
                    Card(onClick = { onOpenRoot(root) },
                        modifier = Modifier.weight(1f).padding(end = 6.dp, bottom = 10.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(root.label, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(root.directory.absolutePath, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        OutlinedButton(onClick = onOpenSaf, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Icon(Icons.Default.Folder, null)
            Spacer(Modifier.width(8.dp))
            Text("افزودن پوشه از حافظه")
        }
        if (favorites.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("علاقه‌مندی‌ها", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            favorites.forEach { fav ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), onClick = { onOpenFavorite(fav) }) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(fav.label, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(fav.path, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        IconButton(onClick = { onRemoveFavorite(fav) }) { Icon(Icons.Default.Close, "حذف نشان") }
                    }
                }
            }
        }
        if (recent.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("فایل‌های اخیر", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onClearRecent) { Text("پاک کردن") }
            }
            recent.take(6).forEach { item ->
                val file = File(item.path)
                if (file.exists()) {
                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), onClick = { onOpenRecent(item.path) }) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            FileIcon(MimeTypes.kind(file.name), Modifier.size(40.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(file.parent ?: "", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DashboardMetric(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge, color = androidx.compose.ui.graphics.Color.White)
        Text(label, style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color(0xFFB7C9E8))
    }
}

@Composable
private fun DrawerContent(
    roots: List<FileRepository.Root>,
    favorites: List<Favorite>,
    recent: List<RecentItem>,
    onOpenRoot: (FileRepository.Root) -> Unit,
    onOpenFavorite: (Favorite) -> Unit,
    onOpenRecent: (String) -> Unit,
    onOpenSaf: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTrash: () -> Unit,
    onClearRecent: () -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth(0.88f)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)) {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                    .background(Brush.linearGradient(listOf(
                        androidx.compose.ui.graphics.Color(0xFF10265A),
                        androidx.compose.ui.graphics.Color(0xFF07132B)
                    ))).padding(horizontal = 18.dp, vertical = 26.dp)
            ) {
                Column {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium,
                        color = androidx.compose.ui.graphics.Color(0xFFEFF4FF))
                    Spacer(Modifier.height(4.dp))
                    Text("مدیریت فایل‌ها، ساده و منظم", style = MaterialTheme.typography.bodySmall,
                        color = androidx.compose.ui.graphics.Color(0xFFB7C9E8))
                    Spacer(Modifier.height(18.dp))
                    Text("${roots.size} حافظه  •  ${favorites.size} نشان  •  ${recent.size} فایل اخیر",
                        style = MaterialTheme.typography.labelMedium,
                        color = androidx.compose.ui.graphics.Color(0xFFD8E5FF))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("حافظه‌ها", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            roots.forEach { root ->
                TextButton(onClick = { onOpenRoot(root) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Folder, null)
                    Spacer(Modifier.width(12.dp))
                    Text(root.label, maxLines = 1, modifier = Modifier.weight(1f))
                }
            }
            if (favorites.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("علاقه‌مندی‌ها", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                favorites.forEach { fav ->
                    TextButton(onClick = { onOpenFavorite(fav) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.StarBorder, null)
                        Spacer(Modifier.width(12.dp))
                        Text(fav.label, maxLines = 1, modifier = Modifier.weight(1f))
                    }
                }
            }
            if (recent.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("فایل‌های اخیر", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                recent.take(5).forEach { item ->
                    val file = File(item.path)
                    TextButton(onClick = { onOpenRecent(item.path) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.History, null)
                        Spacer(Modifier.width(12.dp))
                        Text(file.name, maxLines = 1, modifier = Modifier.weight(1f))
                    }
                }
                TextButton(onClick = onClearRecent, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Close, null)
                    Spacer(Modifier.width(12.dp))
                    Text("پاک کردن تاریخچه")
                }
            }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onOpenSaf, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Folder, null)
                Spacer(Modifier.width(12.dp))
                Text("افزودن پوشه از حافظه")
            }
            TextButton(onClick = onToggleTrash, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Delete, null)
                Spacer(Modifier.width(12.dp))
                Text("سطل زباله")
            }
            TextButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Settings, null)
                Spacer(Modifier.width(12.dp))
                Text("تنظیمات")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BreadcrumbRow(currentDir: File, roots: List<FileRepository.Root>, onOpen: (File) -> Unit) {
    val chain = generateSequence(currentDir) { it.parentFile }.toList().reversed()
    val rootLabel = roots.firstOrNull { it.directory.canonicalPath == chain.first().canonicalPath }?.label
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        chain.forEachIndexed { index, dir ->
            TextButton(onClick = { onOpen(dir) }) {
                Text(if (index == 0) rootLabel ?: dir.name else dir.name)
            }
            if (index != chain.lastIndex) Text(" › ", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StatsRow(items: List<FileItem>) {
    val folderCount = items.count { it.isDirectory }
    val fileCount = items.count { !it.isDirectory }
    val fileTotal = items.filterNot { it.isDirectory }.sumOf { it.size }
    val folderTotal = items.filter { it.isDirectory }.sumOf { FolderSize.calculate(it.file) }
    Text(
        "$fileCount فایل · $folderCount پوشه · ${MimeTypes.humanSize(fileTotal + folderTotal)}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
    )
}

@Composable
private fun ClipboardBanner(
    count: Int,
    modeName: String,
    onPaste: () -> Unit,
    onClear: () -> Unit
) {
    if (count == 0) return
    Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            Icon(Icons.Default.ContentCopy, null, modifier = Modifier.padding(end = 8.dp))
            Column(Modifier.weight(1f)) {
                Text("$count مورد در حافظه موقت ($modeName)")
                Text(
                    "مقصد را باز کنید و بچسبانید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(onPaste) { Text("چسباندن") }
            IconButton(onClick = onClear) { Icon(Icons.Default.Close, "پاک کردن") }
        }
    }
}

@Composable
private fun EmptyState(hasQuery: Boolean) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(if (hasQuery) "چیزی مطابق جستجو پیدا نشد" else "این پوشه خالی است")
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileList(
    items: List<FileItem>,
    selection: Set<String>,
    viewMode: ViewMode,
    onFolderOpen: (File) -> Unit,
    onFileOpen: (String) -> Unit,
    onToggleSelect: (String) -> Unit,
    onShowInfo: (String) -> Unit
) {
    if (viewMode == ViewMode.GRID) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(items, key = { it.path }) { item ->
                val selected = item.path in selection
                Card(
                    modifier = Modifier
                        .padding(6.dp)
                        .combinedClickable(
                            onClick = {
                                if (selection.isNotEmpty()) onToggleSelect(item.path)
                                else if (item.isDirectory) onFolderOpen(item.file)
                                else onFileOpen(item.path)
                            },
                            onLongClick = { onToggleSelect(item.path) }
                        )
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            else androidx.compose.ui.graphics.Color.Transparent
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FileIcon(item.kind, Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text(
                            if (item.isDirectory) MimeTypes.humanSize(FolderSize.calculate(item.file))
                            else MimeTypes.humanSize(item.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        return
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp)) {
        items(items, key = { it.path }) { item ->
            val selected = item.path in selection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {
                            if (selection.isNotEmpty()) onToggleSelect(item.path)
                            else if (item.isDirectory) onFolderOpen(item.file)
                            else onFileOpen(item.path)
                        },
                        onLongClick = { onToggleSelect(item.path) }
                    )
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else androidx.compose.ui.graphics.Color.Transparent
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FileIcon(item.kind)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    val subtitle = if (item.isDirectory) {
                        val count = item.file.listFiles()?.size ?: 0
                        "$count مورد · ${MimeTypes.humanSize(FolderSize.calculate(item.file))}"
                    } else {
                        "${MimeTypes.humanSize(item.size)} · ${formatDate(item.lastModified)}"
                    }
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onShowInfo(item.path) }) {
                    Icon(Icons.Default.Info, "اطلاعات")
                }
                if (selected) {
                    Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun NewFolderDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پوشه جدید") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("نام پوشه") }
            )
        },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim()) }) { Text("تأیید") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun NewFileDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("فایل متنی جدید") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("مثلاً یادداشت") }
            )
        },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim()) }) { Text("ساخت") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun RenameDialog(currentName: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var newName by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغییر نام") },
        text = {
            OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true)
        },
        confirmButton = { TextButton(onClick = { if (newName.isNotBlank()) onConfirm(newName.trim()) }) { Text("تأیید") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun DownloadDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var url by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("دانلود از لینک") },
        text = {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                singleLine = true,
                placeholder = { Text("https://example.com/file.bin") }
            )
        },
        confirmButton = { TextButton(onClick = { if (url.isNotBlank()) onConfirm(url.trim()) }) { Text("شروع دانلود") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun DeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("حذف موارد انتخاب‌شده؟") },
        text = { Text("این عمل قابل بازگشت نیست.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("حذف", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun BatchRenameDialog(onConfirm: (String, Int) -> Unit, onDismiss: () -> Unit) {
    var pattern by remember { mutableStateOf("file_#") }
    var start by remember { mutableStateOf("1") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغییر نام گروهی") },
        text = {
            Column {
                Text("از # برای شماره استفاده کن، مثلاً photo_#", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = pattern,
                    onValueChange = { pattern = it },
                    singleLine = true,
                    placeholder = { Text("photo_#") }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it.filter(Char::isDigit) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    placeholder = { Text("شمارش از") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pattern.trim(), start.toIntOrNull() ?: 1) }) {
                Text("اجرا")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun ZipPasswordDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("فشرده‌سازی ZIP") },
        text = {
            Column {
                Text("برای ZIP معماری، رمز را خالی بگذار", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    placeholder = { Text("رمز اختیاری") }
                )
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(password) }) { Text("ساخت ZIP") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun ExtractPasswordDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("باز کردن ZIP رمزدار") },
        text = {
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { Text("رمز فایل") }
            )
        },
        confirmButton = {
            TextButton(onClick = { if (password.isNotBlank()) onConfirm(password) }) { Text("استخراج") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun InfoDialog(
    item: FileItem,
    onOpen: (File) -> Unit,
    onShare: (File) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.name, maxLines = 1) },
        text = {
            Column {
                Text("نوع: ${kindLabel(item.kind)}")
                Text("حجم: ${MimeTypes.humanSize(item.size)}")
                Text("تاریخ: ${formatDate(item.lastModified)}")
                Text("مسیر: ${item.path}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                Row {
                    TextButton(onClick = { onOpen(item.file) }) { Text("باز کردن") }
                    TextButton(onClick = { onShare(item.file) }) { Text("اشتراک‌گذاری") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}
