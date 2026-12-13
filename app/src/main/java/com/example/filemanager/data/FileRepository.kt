package com.example.filemanager.data

import android.content.Context
import com.example.filemanager.util.MimeTypes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class FileRepository(private val context: Context) {

    data class Root(val label: String, val directory: File)

    fun roots(): List<Root> {
        val ext = context.getExternalFilesDir(null) ?: context.filesDir
        val fixed = listOf(
            Root("حافظه داخلی برنامه", context.filesDir),
            Root("فایل‌های خارجی برنامه", ext)
        )
        val folders = listOf(
            "Download" to "دانلودها",
            "Documents" to "اسناد",
            "Pictures" to "تصاویر",
            "Music" to "موسیقی",
            "Movies" to "ویدیوها"
        )
        return fixed + folders.map { (folder, label) ->
            val dir = File(ext, folder).apply { if (!exists()) mkdirs() }
            Root(label, dir)
        }
    }

    fun list(dir: File): List<FileItem> =
        dir.listFiles()?.filter { it.canRead() }?.map { FileItem(it) } ?: emptyList()

    fun createFolder(parent: File, name: String): File? {
        val target = uniqueChild(parent, name.trim().ifEmpty { "پوشه" })
        return if (target.mkdirs()) target else null
    }

    fun rename(file: File, newName: String): Boolean {
        val safe = newName.trim()
        if (safe.isEmpty() || safe.contains(File.separatorChar)) return false
        val parent = file.parentFile ?: return false
        val target = uniqueChild(parent, safe)
        return file.renameTo(target)
    }

    fun delete(file: File): Boolean = file.deleteRecursively()

    fun createFile(parent: File, name: String, content: String = ""): File? {
        val target = uniqueChild(parent, name)
        return if (target.createNewFile()) {
            if (content.isNotEmpty()) target.writeText(content)
            target
        } else {
            null
        }
    }

    fun uniqueChild(parent: File, name: String): File {
        if (!File(parent, name).exists()) return File(parent, name)
        val ext = MimeTypes.extension(name)
        val base = if (ext.isEmpty()) name else name.substringBeforeLast('.')
        var i = 1
        while (true) {
            val candidate = if (ext.isEmpty()) "$base ($i)" else "$base ($i).$ext"
            val f = File(parent, candidate)
            if (!f.exists()) return f
            i++
        }
    }

    private fun relativePath(base: File, child: File): String {
        val baseParts = base.absolutePath.split(File.separator).filter { it.isNotEmpty() }
        val childParts = child.absolutePath.split(File.separator).filter { it.isNotEmpty() }
        return childParts.drop(baseParts.size).joinToString(File.separator)
    }

    private fun walkFiles(root: File): List<File> =
        root.walkTopDown().filter { it.isFile }.toList()

    suspend fun copyOrMoveEntry(
        src: File,
        targetDir: File,
        move: Boolean,
        onProgress: (done: Int, total: Int) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        try {
            if (src.isFile) {
                val dest = uniqueChild(targetDir, src.name)
                src.copyTo(dest, overwrite = false)
                onProgress(1, 1)
                if (move) src.delete()
                return@withContext dest
            }

            val files = walkFiles(src)
            val total = files.size.coerceAtLeast(1)
            val destRoot = uniqueChild(targetDir, src.name)
            var done = 0
            for (f in files) {
                val rel = relativePath(src, f)
                val dest = File(destRoot, rel)
                val parent = dest.parentFile ?: continue
                parent.mkdirs()
                f.copyTo(uniqueChild(parent, dest.name), overwrite = false)
                done++
                onProgress(done, total)
            }
            if (move) src.deleteRecursively()
            destRoot
        } catch (e: Exception) {
            null
        }
    }

    suspend fun copyOrMove(
        src: File,
        targetDir: File,
        move: Boolean,
        onProgress: (done: Int, total: Int) -> Unit
    ): Boolean = copyOrMoveEntry(src, targetDir, move, onProgress) != null

    // ---------- Trash ----------

    val trashDir: File
        get() = File(context.filesDir, ".trash").apply { if (!exists()) mkdirs() }

    private val manifestFile: File
        get() = File(trashDir, "manifest.tsv")

    private fun readManifest(): MutableList<TrashEntry> {
        if (!manifestFile.exists()) return mutableListOf()
        return manifestFile.readLines().mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size >= 3) TrashEntry(parts[0], parts[1], parts[2].toLongOrNull() ?: 0L) else null
        }.toMutableList()
    }

    private fun writeManifest(entries: List<TrashEntry>) {
        manifestFile.writeText(
            entries.joinToString("\n") { "${it.trashName}\t${it.originalPath}\t${it.deletedAt}" }
        )
    }

    fun listTrash(): List<TrashEntry> =
        readManifest().filter { File(trashDir, it.trashName).exists() }

    suspend fun moveToTrash(file: File, originalPath: String): Boolean {
        val dest = copyOrMoveEntry(file, trashDir, move = true) { _, _ -> } ?: return false
        val entries = readManifest()
        entries.add(TrashEntry(dest.name, originalPath, System.currentTimeMillis()))
        writeManifest(entries)
        return true
    }

    suspend fun restore(entry: TrashEntry): Boolean {
        val trashFile = File(trashDir, entry.trashName)
        val targetParent = File(entry.originalPath).parentFile ?: trashDir
        copyOrMoveEntry(trashFile, targetParent, move = true) { _, _ -> } ?: return false
        writeManifest(readManifest().filterNot { it.trashName == entry.trashName })
        return true
    }

    fun deleteForever(entry: TrashEntry) {
        File(trashDir, entry.trashName).deleteRecursively()
        writeManifest(readManifest().filterNot { it.trashName == entry.trashName })
    }

    fun emptyTrash() {
        trashDir.listFiles()?.forEach { if (it.name != "manifest.tsv") it.deleteRecursively() }
        manifestFile.delete()
    }
}
