package com.hungngo.hannomdicts.data.pack

import android.content.Context
import android.net.Uri
import com.hungngo.hannomdicts.data.db.RareDatabaseProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

private class ImportException(message: String) : Exception(message)

/**
 * PackImporter — imports the rare-character pack from a user-picked ZIP file.
 *
 * No network is used. The ZIP must contain `manifest.json` with per-file SHA-256
 * checksums; every entry is verified while streaming it to a temporary file and is
 * only committed (atomic rename) after all checksums match.
 */
@Singleton
class PackImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val rareDbProvider: RareDatabaseProvider,
) {
    sealed class ImportState {
        data object Idle : ImportState()
        data object Reading : ImportState()
        data object Verifying : ImportState()
        data object Extracting : ImportState()
        data object Complete : ImportState()
        data class Error(val message: String) : ImportState()
    }

    fun importPack(uri: Uri): Flow<ImportState> = flow {
        emit(ImportState.Reading)
        val packsDir = File(context.filesDir, "packs").apply { mkdirs() }
        val tempZip = File(packsDir, "expansion_rare_v1.zip.tmp")
        val temps = mutableListOf<Pair<File, File>>() // temp → destination

        try {
            context.contentResolver.openInputStream(uri).use { input ->
                if (input == null) throw ImportException("Không mở được tệp gói đã chọn.")
                tempZip.outputStream().use { output -> input.copyTo(output) }
            }

            emit(ImportState.Verifying)
            var manifest: JSONObject? = null
            val hashes = mutableMapOf<String, String>()

            ZipInputStream(tempZip.inputStream().buffered()).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        if (entry.name == "manifest.json") {
                            manifest = JSONObject(zip.readBytes().toString(Charsets.UTF_8))
                        } else {
                            val destination = File(packsDir, entry.name)
                            val temp = File(packsDir, "${entry.name}.tmp")
                            val digest = MessageDigest.getInstance("SHA-256")
                            temp.outputStream().buffered().use { out ->
                                val buffer = ByteArray(65536)
                                var read: Int
                                while (zip.read(buffer).also { read = it } != -1) {
                                    if (read > 0) {
                                        out.write(buffer, 0, read)
                                        digest.update(buffer, 0, read)
                                    }
                                }
                            }
                            hashes[entry.name] = digest.digest().joinToString("") { "%02x".format(it) }
                            temps += temp to destination
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }

            val files = manifest?.optJSONArray("files")
                ?: throw ImportException("Thiếu manifest.json trong tệp gói.")
            for (i in 0 until files.length()) {
                val item = files.optJSONObject(i)
                    ?: throw ImportException("Manifest gói mở rộng không hợp lệ.")
                val name = item.optString("name")
                val expected = item.optString("sha256")
                if (name.isBlank() || expected.length != 64) {
                    throw ImportException("Manifest thiếu mã kiểm tra SHA-256.")
                }
                val actual = hashes[name]
                    ?: throw ImportException("Thiếu tệp $name trong gói mở rộng.")
                if (!actual.equals(expected, ignoreCase = true)) {
                    throw ImportException("Tệp $name không khớp SHA-256.")
                }
            }

            emit(ImportState.Extracting)
            temps.forEach { (temp, destination) ->
                if (destination.exists() && !destination.delete()) {
                    throw ImportException("Không thể thay thế tệp cũ: ${destination.name}.")
                }
                if (!temp.renameTo(destination)) {
                    throw ImportException("Không thể giải nén tệp ${destination.name}.")
                }
            }
            tempZip.delete()
            rareDbProvider.reload()
            emit(ImportState.Complete)
        } catch (e: Exception) {
            temps.forEach { (temp, _) -> temp.delete() }
            tempZip.delete()
            emit(ImportState.Error(e.message ?: "Tệp gói không hợp lệ."))
        }
    }.flowOn(Dispatchers.IO)

    fun removePack() {
        rareDbProvider.remove()
    }
}
