package com.example.filemanager.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.model.ZipParameters
import net.lingala.zip4j.model.enums.EncryptionMethod
import java.io.File

object ZipUtils {

    suspend fun zip(
        sources: List<File>,
        destDir: File,
        archiveName: String,
        password: String? = null,
        onProgress: (done: Int, total: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            destDir.mkdirs()
            val out = File(destDir, archiveName)
            val parameters = ZipParameters().apply {
                compressionLevel = 5
                if (!password.isNullOrEmpty()) {
                    encryptionMethod = EncryptionMethod.AES_STRENGTH_256
                    setPassword(password.toCharArray())
                }
            }
            val files = sources.filter { it.isFile }
            val folders = sources.filter { it.isDirectory }
            val archive = ZipFile(out)
            if (files.isNotEmpty()) archive.addFiles(files, parameters)
            folders.forEach { archive.addFolder(it, parameters) }
            onProgress(sources.size, sources.size.coerceAtLeast(1))
            out
        }
    }

    suspend fun unzip(
        archive: File,
        destDir: File,
        password: String? = null,
        onProgress: (entries: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            destDir.mkdirs()
            val zipFile = ZipFile(archive)
            if (!password.isNullOrEmpty()) zipFile.setPassword(password.toCharArray())
            zipFile.extractAll(destDir.canonicalPath)
            onProgress(1)
            destDir
        }
    }

    fun isEncrypted(archive: File): Boolean =
        runCatching { ZipFile(archive).isEncrypted }.getOrDefault(false)
}
