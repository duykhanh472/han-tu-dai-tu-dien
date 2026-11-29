package com.hungngo.hannomdicts.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.hungngo.hannomdicts.data.db.user.UserDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UserDataRepository — All user-generated content.
 *
 * Stored in user_data.db (noBackupFilesDir), completely separate from dictionary DBs.
 * - Mnemonics / notes per character
 * - Bookmarks
 * - Search history
 */
@Singleton
class UserDataRepository @Inject constructor(
    private val userDb: UserDatabase,
) {

    // =========================================================================
    // Notes / Mnemonics
    // =========================================================================

    suspend fun getNote(codepoint: Int): String? = withContext(Dispatchers.IO) {
        userDb.userDatabaseQueries.getNote(codepoint.toLong()).executeAsOneOrNull()?.mnemonic_text
    }

    suspend fun upsertNote(codepoint: Int, text: String) = withContext(Dispatchers.IO) {
        userDb.userDatabaseQueries.upsertNote(
            codepoint = codepoint.toLong(),
            mnemonicText = text,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun deleteNote(codepoint: Int) = withContext(Dispatchers.IO) {
        userDb.userDatabaseQueries.deleteNote(codepoint.toLong())
    }

    // =========================================================================
    // Bookmarks
    // =========================================================================

    suspend fun isBookmarked(codepoint: Int): Boolean = withContext(Dispatchers.IO) {
        userDb.userDatabaseQueries.isBookmarked(codepoint.toLong()).executeAsOne()
    }

    suspend fun addBookmark(codepoint: Int, folderName: String = "Mặc định") =
        withContext(Dispatchers.IO) {
            userDb.userDatabaseQueries.addBookmark(
                codepoint = codepoint.toLong(),
                folderName = folderName,
                createdAt = System.currentTimeMillis(),
            )
        }

    suspend fun removeBookmark(codepoint: Int) = withContext(Dispatchers.IO) {
        userDb.userDatabaseQueries.removeBookmark(codepoint.toLong())
    }

    suspend fun toggleBookmark(codepoint: Int): Boolean = withContext(Dispatchers.IO) {
        val isNowBookmarked = !isBookmarked(codepoint)
        if (isNowBookmarked) addBookmark(codepoint) else removeBookmark(codepoint)
        isNowBookmarked
    }

    fun getAllBookmarks() = flow {
        emit(userDb.userDatabaseQueries.getAllBookmarks().executeAsList())
    }.flowOn(Dispatchers.IO)

    // =========================================================================
    // Search History
    // =========================================================================

    /** Observable: inserts and deletes update the UI without a manual refresh. */
    fun getSearchHistory(limit: Long = 30): Flow<List<com.hungngo.hannomdicts.data.db.user.Search_history>> =
        userDb.userDatabaseQueries.getSearchHistory(limit)
            .asFlow()
            .mapToList(Dispatchers.IO)

    suspend fun insertSearchHistory(query: String, codepoint: Int? = null) =
        withContext(Dispatchers.IO) {
            userDb.userDatabaseQueries.insertSearchHistory(
                queryText = query,
                codepoint = codepoint?.toLong(),
                searchedAt = System.currentTimeMillis(),
            )
        }

    suspend fun deleteHistoryEntry(id: Long) = withContext(Dispatchers.IO) {
        userDb.userDatabaseQueries.deleteSearchHistoryEntry(id)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        userDb.userDatabaseQueries.clearSearchHistory()
    }
}
