package com.example.util

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PostMediaStorage {
    fun createTempCaptureUri(context: Context, isVideo: Boolean): Pair<Uri, File> {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        val ext = if (isVideo) "mp4" else "jpg"
        val file = File(dir, "capture_${System.currentTimeMillis()}.$ext")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to file
    }

    suspend fun copyMediaToAppStorage(
        context: Context,
        sourceUri: Uri,
        isVideo: Boolean,
        folderName: String
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, folderName).apply { mkdirs() }
            val ext = if (isVideo) "mp4" else "jpg"
            val outFile = File(dir, "media_${UUID.randomUUID().toString().take(8)}.$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            if (outFile.length() > 0L) outFile.absolutePath else null
        }.onFailure {
            Log.w("PostMediaStorage", "Failed to copy media: ${it.message}")
        }.getOrNull()
    }

    suspend fun moveTempCaptureToStorage(
        context: Context,
        tempFile: File,
        isVideo: Boolean,
        folderName: String
    ): String? = withContext(Dispatchers.IO) {
        if (!tempFile.exists() || tempFile.length() <= 0L) return@withContext null
        runCatching {
            val dir = File(context.filesDir, folderName).apply { mkdirs() }
            val ext = if (isVideo) "mp4" else "jpg"
            val outFile = File(dir, "cap_${UUID.randomUUID().toString().take(8)}.$ext")
            tempFile.copyTo(outFile, overwrite = true)
            tempFile.delete()
            outFile.absolutePath
        }.onFailure {
            Log.w("PostMediaStorage", "Failed to persist capture: ${it.message}")
        }.getOrNull()
    }

    suspend fun computeCacheSizeMb(context: Context): String = withContext(Dispatchers.IO) {
        val bytes = folderSize(context.cacheDir)
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        String.format("%.2f MB", mb)
    }

    suspend fun clearAppCache(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        }
    }

    private fun folderSize(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { folderSize(it) } ?: 0L
    }
}
