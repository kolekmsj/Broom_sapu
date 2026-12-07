package com.broom.sapu.data.scanner

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import com.broom.sapu.data.local.CandidateItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class UnusedAppSuggestion(
    val packageName: String,
    val lastUsedMillis: Long,
    val totalForegroundMillis: Long
)

class SafeCleanerEngine(private val context: Context) {

    private val safeTempExtensions = setOf("tmp", "temp", "log", "bak", "chk")

    /**
     * Memindai file sementara/log pada direktori cache/download yang aman milik aplikasi
     * atau folder yang dapat diakses tanpa menyentuh direktori sistem sensitif.
     */
    suspend fun scanSafeTempAndLogs(rootDir: File?): List<CandidateItemEntity> =
        withContext(Dispatchers.IO) {
            if (rootDir == null || !rootDir.exists() || !rootDir.isDirectory) {
                return@withContext emptyList()
            }
            val results = mutableListOf<CandidateItemEntity>()
            rootDir.walkTopDown()
                .onEnter { dir -> !dir.name.startsWith(".") }
                .forEach { file ->
                    if (file.isFile) {
                        val ext = file.extension.lowercase()
                        if (ext in safeTempExtensions && file.length() > 0L) {
                            val category = if (ext == "log") "LOG_FILE" else "TEMP_FILE"
                            results.add(
                                CandidateItemEntity(
                                    uriOrPath = file.absolutePath,
                                    displayName = file.name,
                                    sizeBytes = file.length(),
                                    category = category,
                                    isSelected = true,
                                    isProtected = false
                                )
                            )
                        }
                    }
                }
            results
        }

    /**
     * Memindai video besar (>100 MB) melalui MediaStore secara aman.
     */
    suspend fun scanLargeVideos(minBytes: Long = 100L * 1024L * 1024L): List<CandidateItemEntity> =
        withContext(Dispatchers.IO) {
            val items = mutableListOf<CandidateItemEntity>()
            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.SIZE
            )
            val selection = "${MediaStore.Video.Media.SIZE} >= ?"
            val selectionArgs = arrayOf(minBytes.toString())

            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Video.Media.SIZE} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol) ?: "Video_$id"
                    val size = cursor.getLong(sizeCol)
                    val contentUri = Uri.withAppendedPath(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        id.toString()
                    )
                    items.add(
                        CandidateItemEntity(
                            uriOrPath = contentUri.toString(),
                            displayName = name,
                            sizeBytes = size,
                            category = "LARGE_VIDEO",
                            isSelected = false,
                            isProtected = false
                        )
                    )
                }
            }
            items
        }

    /**
     * Mendeteksi aplikasi yang lama tidak dipakai berdasarkan UsageStatsManager.
     * Memerlukan izin PACKAGE_USAGE_STATS yang diberikan pengguna di Pengaturan.
     */
    fun findInactiveApps(daysThreshold: Int = 30): List<UnusedAppSuggestion> {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()
        val now = System.currentTimeMillis()
        val windowStart = now - daysThreshold.toLong() * 24L * 60L * 60L * 1000L
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            windowStart,
            now
        ) ?: return emptyList()

        val staleCutoff = now - daysThreshold.toLong() * 24L * 60L * 60L * 1000L
        return stats
            .filter { it.lastTimeUsed in 1L..staleCutoff }
            .distinctBy { it.packageName }
            .sortedBy { it.lastTimeUsed }
            .map {
                UnusedAppSuggestion(
                    packageName = it.packageName,
                    lastUsedMillis = it.lastTimeUsed,
                    totalForegroundMillis = it.totalTimeInForeground
                )
            }
    }

    /**
     * Membuka halaman pengaturan detail aplikasi agar pengguna dapat menidurkan / menghentikan paksa.
     */
    fun openAppDetailsSettings(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
