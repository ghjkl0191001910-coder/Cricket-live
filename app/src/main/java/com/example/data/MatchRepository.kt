package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.CricketMatchState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MatchRepository(
    private val matchDao: MatchDao,
    private val appContext: Context
) {
    val matchStateFlow: Flow<CricketMatchState> = matchDao.observeMatch().map { entity ->
        entity?.toDomain() ?: CricketMatchState()
    }

    suspend fun saveMatch(state: CricketMatchState) {
        matchDao.upsertMatch(MatchEntity.fromDomain(state))
    }

    suspend fun persistPickedImage(uri: Uri, slotKey: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val mediaDir = File(appContext.filesDir, "cricket_media").apply {
                if (!exists()) mkdirs()
            }
            // Remove older files for the same slot so storage stays clean
            mediaDir.listFiles { file -> file.name.startsWith("${slotKey}_") }?.forEach { it.delete() }

            val targetFile = File(mediaDir, "${slotKey}_${System.currentTimeMillis()}.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            targetFile.absolutePath
        }.getOrNull()
    }

    fun saveRemoteImageBytes(slotKey: String, bytes: ByteArray?): String? {
        val mediaDir = File(appContext.filesDir, "cricket_media").apply {
            if (!exists()) mkdirs()
        }
        mediaDir.listFiles { file -> file.name.startsWith("remote_${slotKey}_") }?.forEach { it.delete() }
        if (bytes == null || bytes.isEmpty()) return null

        return runCatching {
            val targetFile = File(mediaDir, "remote_${slotKey}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(targetFile).use { it.write(bytes) }
            targetFile.absolutePath
        }.getOrNull()
    }
}
