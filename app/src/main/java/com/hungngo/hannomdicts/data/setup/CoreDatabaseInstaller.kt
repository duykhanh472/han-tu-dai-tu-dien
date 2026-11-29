package com.hungngo.hannomdicts.data.setup

import android.content.Context
import android.net.Uri
import com.hungngo.hannomdicts.data.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import io.requery.android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * CoreDatabaseInstaller — imports the user-provided core dictionary file.
 *
 * core_dict.db is deliberately NOT bundled in the APK. On first launch the user picks it
 * from local storage; this class copies it into noBackupFilesDir, validates that it is a
 * compatible SQLite database with a working FTS5 index, then commits it atomically.
 */
@Singleton
class CoreDatabaseInstaller @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepo: SettingsRepository,
    @Named("core_db_path") private val coreDbFile: File,
) {
    /**
     * Readiness is based on the file itself so existing installations (which already had
     * the DB copied from assets) upgrade without being forced through setup again.
     * The DataStore flag is still written/cleared so the flow re-emits on import/reset.
     */
    val isReady: Flow<Boolean> = settingsRepo.coreDbReady.map {
        coreDbFile.exists() && coreDbFile.length() > 1_000_000L
    }

    suspend fun import(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        val temp = File(context.noBackupFilesDir, "core_dict.db.importing")
        try {
            temp.parentFile?.mkdirs()
            if (temp.exists()) temp.delete()

            context.contentResolver.openInputStream(uri).use { input ->
                if (input == null) throw IOException("Không mở được tệp đã chọn.")
                temp.outputStream().use { output -> input.copyTo(output) }
            }

            validate(temp)

            if (coreDbFile.exists() && !coreDbFile.delete()) {
                throw IOException("Không thể thay thế từ điển cũ.")
            }
            if (!temp.renameTo(coreDbFile)) {
                throw IOException("Không thể lưu tệp từ điển vào thiết bị.")
            }
            settingsRepo.setCoreDbReady(true)
            Result.success(Unit)
        } catch (e: Exception) {
            temp.delete()
            Result.failure(e)
        }
    }

    /** Allows the user to replace the dictionary file later from Settings. */
    suspend fun reset() {
        settingsRepo.setCoreDbReady(false)
        if (coreDbFile.exists()) coreDbFile.delete()
    }

    private fun validate(file: File) {
        val header = ByteArray(16)
        file.inputStream().use { input ->
            if (input.read(header) != header.size ||
                !header.contentEquals("SQLite format 3\u0000".toByteArray(Charsets.US_ASCII))
            ) {
                throw IllegalArgumentException("Tệp không phải cơ sở dữ liệu SQLite hợp lệ.")
            }
        }

        val db = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        try {
            val count = db.rawQuery("SELECT count(*) FROM characters", null).use { c ->
                if (!c.moveToFirst()) 0 else c.getInt(0)
            }
            if (count <= 0) {
                throw IllegalArgumentException("Từ điển không có dữ liệu chữ (bảng characters trống).")
            }

            // FTS5 is required; platform SQLite on API 29 lacks it. requery's bundled SQLite
            // is used here so an incompatible file is rejected before the app opens it.
            val ftsOk = db.rawQuery(
                "SELECT entry_type FROM fts_search WHERE fts_search MATCH 'hoc*' LIMIT 1",
                null,
            ).use { c -> c.moveToFirst() && c.getString(0) == "char" }
            if (!ftsOk) {
                throw IllegalArgumentException("Từ điển thiếu chỉ mục tìm kiếm FTS5 tương thích.")
            }
        } finally {
            db.close()
        }
    }
}
