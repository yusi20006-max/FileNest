package com.example.filemanager.ui.saf

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.filemanager.data.DocItem
import com.example.filemanager.util.SafManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SafState(
    val roots: List<Uri> = emptyList(),
    val current: DocumentFile? = null,
    val items: List<DocItem> = emptyList()
)

class SafViewModel(app: Application) : AndroidViewModel(app) {

    private val context: Context get() = getApplication()

    private val _state = MutableStateFlow(SafState())
    val state: StateFlow<SafState> = _state.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        refreshRoots()
    }

    fun refreshRoots() {
        _state.update { it.copy(roots = SafManager.roots(context)) }
    }

    fun onPicked(uri: Uri) {
        SafManager.addRoot(context, uri)
        refreshRoots()
        openRoot(uri)
        send("پوشه انتخاب‌شده ذخیره شد")
    }

    fun openRoot(uri: Uri) {
        val tree = SafManager.tree(context, uri) ?: run {
            send("باز کردن پوشه ممکن نشد")
            return
        }
        setCurrent(tree)
    }

    private fun setCurrent(doc: DocumentFile) {
        _state.update {
            it.copy(current = doc, items = SafManager.children(doc).map(::DocItem))
        }
    }

    fun goUp() {
        val cur = _state.value.current ?: return
        val parent = cur.parentFile
        if (parent != null && parent.uri != cur.uri) setCurrent(parent)
        else _state.update { it.copy(current = null, items = emptyList()) }
    }

    fun openEntry(doc: DocItem) {
        if (doc.isDirectory) {
            setCurrent(doc.doc)
        } else {
            openDoc(doc)
        }
    }

    fun createFolder(name: String) {
        val cur = _state.value.current ?: return
        val created = cur.createDirectory(name.trim())
        if (created != null) {
            setCurrent(cur)
            send("پوشه ساخته شد")
        } else {
            send("ساخت پوشه ناموفق بود")
        }
    }

    fun createTextFile(name: String) {
        val cur = _state.value.current ?: return
        var display = name.trim()
        if (!display.contains('.')) display = "$display.txt"
        val created = cur.createFile("text/plain", display)
        if (created != null) {
            setCurrent(cur)
            send("فایل ساخته شد")
        } else {
            send("ساخت فایل ناموفق بود")
        }
    }

    fun delete(doc: DocItem) {
        val ok = doc.doc.delete()
        _state.value.current?.let { setCurrent(it) }
        send(if (ok) "حذف شد" else "حذف نشد")
    }

    fun removeRoot(uri: Uri) {
        SafManager.removeRoot(context, uri)
        refreshRoots()
        send("از فهرست حذف شد")
    }

    fun openDoc(doc: DocItem) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(doc.uri, doc.type ?: "*/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            send("برنامه‌ای برای باز کردن این فایل پیدا نشد")
        }
    }

    private fun send(message: String) {
        viewModelScope.launch { _messages.emit(message) }
    }
}
