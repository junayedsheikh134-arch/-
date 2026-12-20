package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object AvatarStorage {
    suspend fun saveAvatarFromUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "avatars").apply { mkdirs() }
            val outFile = File(dir, "avatar_${UUID.randomUUID().toString().take(8)}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val raw = BitmapFactory.decodeStream(input) ?: return@withContext null
                val scaled = scaleDownBitmap(raw, maxDim = 512)
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
                if (scaled !== raw) raw.recycle()
            } ?: return@withContext null
            outFile.absolutePath
        }.onFailure {
            Log.w("AvatarStorage", "Failed to save avatar: ${it.message}")
        }.getOrNull()
    }

    suspend fun loadBitmap(path: String): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        runCatching {
            BitmapFactory.decodeFile(file.absolutePath)
        }.getOrNull()
    }

    private fun scaleDownBitmap(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, nw, nh, true)
    }
}

class VoiceRecorderHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startedAtMillis: Long = 0L

    fun startRecording(): Boolean {
        stopAndDiscard()
        return runCatching {
            val dir = File(context.filesDir, "voices").apply { mkdirs() }
            val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            currentFile = file
            startedAtMillis = System.currentTimeMillis()
            true
        }.onFailure {
            Log.w("VoiceRecorder", "Failed to start recording: ${it.message}")
            stopAndDiscard()
        }.getOrDefault(false)
    }

    fun stopAndSave(): Pair<String, Int>? {
        val activeRecorder = recorder ?: return null
        val file = currentFile
        val elapsedSec = ((System.currentTimeMillis() - startedAtMillis) / 1000L).toInt().coerceAtLeast(1)
        recorder = null
        currentFile = null
        return runCatching {
            activeRecorder.stop()
            activeRecorder.release()
            if (file != null && file.exists() && file.length() > 0L) {
                file.absolutePath to elapsedSec
            } else {
                null
            }
        }.onFailure {
            runCatching { activeRecorder.release() }
            file?.delete()
            Log.w("VoiceRecorder", "Failed to stop recording: ${it.message}")
        }.getOrNull()
    }

    fun stopAndDiscard() {
        val activeRecorder = recorder
        val file = currentFile
        recorder = null
        currentFile = null
        if (activeRecorder != null) {
            runCatching { activeRecorder.stop() }
            runCatching { activeRecorder.release() }
        }
        if (file != null && file.exists()) {
            runCatching { file.delete() }
        }
    }
}

class VoicePlayerHelper {
    private var player: MediaPlayer? = null
    private var currentPath: String? = null

    fun play(path: String, onCompletion: () -> Unit): Boolean {
        stop()
        val file = File(path)
        if (!file.exists()) return false
        return runCatching {
            val mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            mp.setOnCompletionListener {
                stop()
                onCompletion()
            }
            mp.prepare()
            mp.start()
            player = mp
            currentPath = path
            true
        }.onFailure {
            stop()
            Log.w("VoicePlayer", "Failed to play voice: ${it.message}")
        }.getOrDefault(false)
    }

    fun stop() {
        val mp = player
        player = null
        currentPath = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
    }

    fun activePath(): String? = currentPath
}
