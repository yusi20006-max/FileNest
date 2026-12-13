package com.example.filemanager.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.filemanager.data.Favorite
import com.example.filemanager.data.FileItem
import com.example.filemanager.data.FileRepository
import com.example.filemanager.data.TrashEntry
import com.example.filemanager.util.BatchRenamer
import com.example.filemanager.util.DeepSearch
import com.example.filemanager.util.Downloader
import com.example.filemanager.util.FileKind
import com.example.filemanager.util.FileSorter
import com.example.filemanager.util.NameValidator
import com.example.filemanager.util.RecentItem
import com.example.filemanager.util.RecentStore
import com.example.filemanager.util.ShareUtils
import com.example.filemanager.util.SortField
import com.example.filemanager.util.ZipUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class ClipMode { NONE, COPY, CUT }

data class UiState(
    val roots: List<FileRepository.Root> = emptyList(),
    val favorites: List<Favorite> = emptyList(),
    val currentDir: File? = null,
    val items: List<FileItem> = emptyList(),
    val query: String = "",
    val filterKind: FileKind? = null,
    val sortField: SortField = SortField.NAME,
    val sortAsc: Boolean = true,
    val selection: Set<String> = emptySet(),
    val clipboard: List<File> = emptyList(),
    val clipMode: ClipMode = ClipMode.NONE,
    val downloading: Boolean = false,
    val downloadProgress: Int = 0,
    val infoPath: String? = null,
    val copying: Boolean = false,
    val copyDone: Int = 0,
    val copyTotal: Int = 0,
    val trashEntries: List<TrashEntry> = emptyList(),
    val showTrash: Boolean = false,
    val deepResults: List<FileItem> = emptyList(),
    val showDeepResults: Boolean = false,
    val recent: List<RecentItem> = emptyList()
)

class FileManagerViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = FileRepository(app)
    private val prefs = app.getSharedPreferences("file_manager_prefs", Context.MODE_PRIVATE)
    private val recentStore = RecentStore(app)

    private val _state = MutableStateFlow(UiState(favorites = loadFavorites(app)))
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        _state.update { it.copy(roots = repo.roots(), recent = recentStore.all()) }
        reload()
    }

    // ---------- Favorites ----------

    private fun loadFavorites(app: Application): List<Favorite> {
        val raw = app.getSharedPreferences("file_manager_prefs", Context.MODE_PRIVATE)
            .getStringSet("favs", emptySet()).orEmpty()
        return raw.mapNotNull { entry ->
            val parts = entry.split("|||")
            if (parts.size == 2) Favorite(parts[0], parts[1]) else null
        }
    }

    private fun persistFavorites(list: List<Favorite>) {
        prefs.edit()
            .putStringSet("favs", list.map { "${it.label}|||${it.path}" }.toSet())
            .apply()
    }

    fun toggleFavorite() {
        val dir = _state.value.currentDir ?: return
        val current = _state.value.favorites
        val exists = current.any { it.path == dir.absolutePath }
        val next = if (exists) {
            current.filterNot { it.path == dir.absolutePath }
        } else {
            current + Favorite(dir.name, dir.absolutePath)
        }
        persistFavorites(next)
        _state.update { it.copy(favorites = next) }
        send(if (exists) "از نشان‌ها حذف شد" else "به نشان‌ها اضافه شد")
    }

    fun openFavorite(fav: Favorite) = reload(File(fav.path))

    fun removeFavorite(fav: Favorite) {
        val next = _state.value.favorites - fav
        persistFavorites(next)
        _state.update { it.copy(favorites = next) }
    }

    // ---------- Navigation and listing ----------

    fun openRoot(root: FileRepository.Root) = reload(root.directory)

    fun goUp() {
        val cur = _state.value.currentDir ?: return
        val rootPaths = _state.value.roots.map { it.directory.canonicalPath }.toSet()
        val parent = cur.parentFile
        if (parent != null && cur.canonicalPath !in rootPaths) {
            reload(parent)
        } else {
            _state.update {
                it.copy(currentDir = null, items = emptyList(), selection = emptySet())
            }
        }
    }

    fun reload(dir: File? = _state.value.currentDir) {
        val list = if (dir == null) emptyList() else repo.list(dir)
        _state.update { st ->
            st.copy(
                currentDir = dir,
                items = applyQueryFilterSort(list, st),
                selection = emptySet()
            )
        }
    }

    private fun applyQueryFilterSort(list: List<FileItem>, st: UiState): List<FileItem> {
        var out = list
        if (st.query.isNotBlank()) {
            out = out.filter { it.name.contains(st.query, ignoreCase = true) }
        }
        st.filterKind?.let { kind -> out = out.filter { it.kind == kind } }
        return FileSorter.sort(out, st.sortField, st.sortAsc)
    }

    fun onQuery(q: String) {
        _state.update { it.copy(query = q) }
        refreshFiltered()
    }

    fun setFilter(kind: FileKind?) {
        _state.update { it.copy(filterKind = kind) }
        refreshFiltered()
    }

    fun cycleSort(field: SortField) {
        _state.update {
            if (it.sortField == field) it.copy(sortAsc = !it.sortAsc)
            else it.copy(sortField = field, sortAsc = true)
        }
        refreshFiltered()
    }

    private fun refreshFiltered() {
        val dir = _state.value.currentDir ?: return
        val list = repo.list(dir)
        _state.update { it.copy(items = applyQueryFilterSort(list, it)) }
    }

    // ---------- Selection ----------

    fun toggleSelect(path: String) = _state.update { st ->
        val sel = st.selection.toMutableSet()
        if (path in sel) sel.remove(path) else sel.add(path)
        st.copy(selection = sel)
    }

    fun clearSelection() = _state.update { it.copy(selection = emptySet()) }

    fun selectAll() =
        _state.update { it.copy(selection = it.items.map { item -> item.path }.toSet()) }

    fun invertSelection() = _state.update { st ->
        val all = st.items.map { it.path }.toSet()
        st.copy(selection = all - st.selection)
    }

    fun recordOpen(path: String) {
        val file = File(path)
        if (file.isFile) {
            recentStore.add(path)
            _state.update { it.copy(recent = recentStore.all()) }
        }
    }

    fun clearRecent() {
        recentStore.clear()
        _state.update { it.copy(recent = emptyList()) }
    }

    // ---------- File operations ----------

    fun createFolder(name: String) {
        val error = NameValidator.error(name)
        if (error != null) {
            send(error)
            return
        }
        val dir = _state.value.currentDir ?: return
        val created = repo.createFolder(dir, name)
        if (created != null) {
            reload()
            send("پوشه ساخته شد")
        } else {
            send("ساخت پوشه ناموفق بود")
        }
    }

    fun createTextFile(rawName: String) {
        val error = NameValidator.error(rawName)
        if (error != null) {
            send(error)
            return
        }
        var name = rawName.trim()
        if (!name.contains('.')) name = "$name.txt"
        val dir = _state.value.currentDir ?: return
        val created = repo.createFile(dir, name)
        if (created != null) {
            reload()
            send("فایل متنی ساخته شد")
        } else {
            send("ساخت فایل ناموفق بود")
        }
    }

    fun renameSelected(newName: String) {
        val error = NameValidator.error(newName)
        if (error != null) {
            send(error)
            return
        }
        val path = _state.value.selection.firstOrNull() ?: return
        val file = File(path)
        if (repo.rename(file, newName)) {
            reload()
            send("نام تغییر کرد")
        } else {
            send("تغییر نام ناموفق بود")
        }
        clearSelection()
    }

    fun batchRenameSelected(pattern: String, start: Int = 1) {
        val files = _state.value.selection.map { File(it) }
        if (files.isEmpty()) {
            send("ابتدا موارد را انتخاب کن")
            return
        }
        val forbidden = setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')
        if (pattern.any { it in forbidden }) {
            send("الگو شامل کاراکتر ممنوع است")
            return
        }
        val plan = BatchRenamer.plan(files, pattern, start)
        viewModelScope.launch {
            var ok = 0
            plan.forEach { item ->
                if (repo.rename(item.source, item.targetName)) ok++
            }
            reload()
            clearSelection()
            send(if (ok == plan.size) "تغییر نام گروهی انجام شد" else "برخی موارد تغییر نام نیافتند")
        }
    }

    fun deleteSelected() {
        val files = _state.value.selection.map { File(it) }
        if (files.isEmpty()) return
        viewModelScope.launch {
            var ok = 0
            files.forEach { if (repo.moveToTrash(it, it.absolutePath)) ok++ }
            _state.update { it.copy(trashEntries = repo.listTrash()) }
            reload()
            clearSelection()
            send(
                if (ok == files.size) "به زباله‌دان منتقل شد؛ برای حذف دائمی به زباله‌دان برو"
                else "برخی موارد منتقل نشدند"
            )
        }
    }

    // ---------- Trash ----------

    fun toggleTrash() {
        if (_state.value.showTrash) {
            _state.update { it.copy(showTrash = false) }
        } else {
            _state.update { it.copy(showTrash = true, trashEntries = repo.listTrash()) }
        }
    }

    fun restoreEntry(entry: TrashEntry) {
        viewModelScope.launch {
            val ok = repo.restore(entry)
            _state.update { it.copy(trashEntries = repo.listTrash()) }
            reload()
            send(if (ok) "بازیابی شد" else "بازیابی ناموفق بود")
        }
    }

    fun deleteForever(entry: TrashEntry) {
        repo.deleteForever(entry)
        _state.update { it.copy(trashEntries = repo.listTrash()) }
        send("برای همیشه حذف شد")
    }

    fun emptyTrash() {
        repo.emptyTrash()
        _state.update { it.copy(trashEntries = emptyList()) }
        send("زباله‌دان خالی شد")
    }

    // ---------- Clipboard ----------

    fun copySelected() = setClipboard(ClipMode.COPY)
    fun cutSelected() = setClipboard(ClipMode.CUT)

    private fun setClipboard(mode: ClipMode) {
        val files = _state.value.selection.map { File(it) }
        _state.update { it.copy(clipboard = files, clipMode = mode, selection = emptySet()) }
        send(if (mode == ClipMode.COPY) "کپی شد؛ مقصد را باز کن و بچسبان" else "بریده شد؛ مقصد را باز کن و بچسبان")
    }

    fun pasteClipboard() {
        val target = _state.value.currentDir ?: return
        val mode = _state.value.clipMode
        if (mode == ClipMode.NONE) return
        val items = _state.value.clipboard
        viewModelScope.launch {
            _state.update { it.copy(copying = true, copyDone = 0, copyTotal = items.size) }
            var done = 0
            items.forEach { src ->
                val success = repo.copyOrMove(src, target, move = mode == ClipMode.CUT) { d, _ ->
                    _state.update { it.copy(copyDone = d) }
                }
                if (success) done++
                _state.update { it.copy(copyDone = done) }
            }
            _state.update {
                it.copy(copying = false, clipboard = emptyList(), clipMode = ClipMode.NONE)
            }
            reload()
            send(if (done == items.size) "چسبانده شد" else "برخی موارد کپی نشدند")
        }
    }

    fun clearClipboard() =
        _state.update { it.copy(clipboard = emptyList(), clipMode = ClipMode.NONE) }

    fun shareSelected(context: android.content.Context) {
        val files = _state.value.selection.map { File(it) }
        if (files.isNotEmpty()) ShareUtils.share(context, files)
        clearSelection()
    }

    // ---------- ZIP ----------

    fun compressSelected(password: String? = null) {
        val files = _state.value.selection.map { File(it) }
        if (files.isEmpty()) {
            send("ابتدا موارد را انتخاب کن")
            return
        }
        val dir = _state.value.currentDir ?: return
        val base = files.firstOrNull { !it.isDirectory }?.nameWithoutExtension
            ?: files.first().name
        val zipName = repo.uniqueChild(dir, "$base.zip").name
        viewModelScope.launch {
            _state.update { it.copy(copying = true, copyDone = 0, copyTotal = files.size) }
            val result = ZipUtils.zip(files, dir, zipName, password) { done, total ->
                _state.update { it.copy(copyDone = done, copyTotal = total) }
            }
            _state.update { it.copy(copying = false) }
            result.onSuccess {
                reload()
                send("فایل فشرده ساخته شد: ${it.name}")
            }.onFailure {
                send("فشرده‌سازی ناموفق بود")
            }
        }
    }

    fun extractSelectedZip(password: String? = null) {
        val path = _state.value.selection.firstOrNull() ?: return
        val file = File(path)
        if (file.extension.lowercase() != "zip") {
            send("فایل انتخاب‌شده zip نیست")
            return
        }
        val dir = _state.value.currentDir ?: return
        val target = File(dir, file.nameWithoutExtension)
        viewModelScope.launch {
            _state.update { it.copy(copying = true) }
            val result = ZipUtils.unzip(file, target, password) {}
            _state.update { it.copy(copying = false) }
            result.onSuccess {
                reload()
                send("استخراج انجام شد")
            }.onFailure {
                send(if (!password.isNullOrEmpty()) "رمز نادرست یا استخراج ناموفق بود" else "استخراج ناموفق بود")
            }
        }
    }

    // ---------- Deep search ----------

    fun searchDeep() {
        val q = _state.value.query.trim()
        if (q.isEmpty()) {
            send("اول در کادر جستجو عبارت بنویس")
            return
        }
        val dir = _state.value.currentDir ?: return
        viewModelScope.launch {
            val results = DeepSearch.search(dir, q)
            _state.update { it.copy(deepResults = results, showDeepResults = true) }
            if (results.isEmpty()) send("در زیرپوشه‌ها موردی پیدا نشد")
        }
    }

    fun closeDeepResults() =
        _state.update { it.copy(showDeepResults = false, deepResults = emptyList()) }

    // ---------- Info / download ----------

    fun showInfo(path: String) = _state.update { it.copy(infoPath = path) }
    fun clearInfo() = _state.update { it.copy(infoPath = null) }

    fun download(url: String) {
        val dir = _state.value.currentDir
            ?: _state.value.roots.firstOrNull { it.label == "دانلودها" }?.directory
            ?: getApplication<Application>().filesDir
        viewModelScope.launch {
            _state.update { it.copy(downloading = true, downloadProgress = 0) }
            val result = Downloader.download(url, dir) { progress ->
                _state.update { it.copy(downloadProgress = progress) }
            }
            _state.update { it.copy(downloading = false, downloadProgress = 0) }
            result.onSuccess { file ->
                reload()
                send("دانلود تمام شد: ${file.name}")
            }.onFailure { error ->
                send("دانلود ناموفق بود: ${error.message ?: "خطای ناشناخته"}")
            }
        }
    }

    private fun send(message: String) {
        viewModelScope.launch { _messages.emit(message) }
    }
}
