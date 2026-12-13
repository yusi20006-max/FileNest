package com.example.filemanager.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder

object Downloader {

    suspend fun download(
        urlString: String,
        destDir: File,
        onProgress: (percent: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            destDir.mkdirs()
            val url = URL(urlString)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 15000
                instanceFollowRedirects = true
                requestMethod = "GET"
            }
            conn.connect()
            if (conn.responseCode !in 200..299) {
                throw IOException("HTTP ${conn.responseCode}")
            }
            val total = conn.contentLengthLong
            val name = fileName(urlString, conn.getHeaderField("Content-Disposition"))
            val out = File(destDir, name)
            BufferedInputStream(conn.inputStream, 8192).use { input ->
                FileOutputStream(out).use { output ->
                    val buffer = ByteArray(8192)
                    var read: Int
                    var downloaded = 0L
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) onProgress((downloaded * 100 / total).toInt())
                    }
                }
            }
            conn.disconnect()
            onProgress(100)
            out
        }
    }

    private fun fileName(url: String, disposition: String?): String {
        if (!disposition.isNullOrBlank()) {
            val match = Regex("filename\\*?=?\"?([^\";]+)\"?").find(disposition)
            if (match != null) {
                return URLDecoder.decode(match.groupValues[1].trim(), "UTF-8")
            }
        }
        val raw = url.substringBefore('?').substringAfterLast('/')
        val decoded = runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
        return decoded.ifBlank { "download-${System.currentTimeMillis()}.bin" }
    }
}
