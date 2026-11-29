package com.hungngo.hannomdicts.data.db

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.hungngo.hannomdicts.data.db.dict.DictDatabase
import io.requery.android.database.sqlite.RequerySQLiteOpenHelperFactory
import com.hungngo.hannomdicts.core.font.FontEngine
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * RareDatabaseProvider — Nullable provider for the optional expansion pack database.
 *
 * Starts as null (pack not installed). After PackImporter completes:
 *   1. `reload()` opens rare_pack.db from filesDir.
 *   2. FontEngine.reload() is called to add ext_full.ttf to the fallback chain.
 *   3. `isInstalled` StateFlow emits `true` to trigger UI updates.
 */
@Singleton
class RareDatabaseProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("rare_db_path") private val rareDbFile: File,
    @Named("ext_font_path") private val extFontFile: File,
    private val fontEngine: FontEngine,
) {
    private var _rareDb: DictDatabase? = null
    private var _driver: app.cash.sqldelight.db.SqlDriver? = null
    private val _isInstalled = MutableStateFlow(rareDbFile.exists())

    val isInstalled: StateFlow<Boolean> = _isInstalled

    init {
        if (rareDbFile.exists()) {
            openRareDb()
            // The font chain is rebuilt from assets at process start, so re-attach the
            // downloaded extension font on every launch, not only right after import.
            if (extFontFile.exists()) fontEngine.reload(extFontFile)
        }
    }

    /** Returns the rare pack database if installed, null otherwise. */
    fun get(): DictDatabase? = _rareDb

    /** Returns the underlying SqlDriver for raw FTS queries if installed. */
    fun getDriver(): app.cash.sqldelight.db.SqlDriver? = _driver

    /** Called by PackImporter after successful extraction of expansion_rare_v1.zip. */
    fun reload() {
        openRareDb()
        if (extFontFile.exists()) {
            fontEngine.reload(extFontFile)
        }
        _isInstalled.value = true
    }

    /** Remove the pack — closes DB, deletes files, resets state. */
    fun remove() {
        _rareDb = null
        _driver?.close()
        _driver = null
        rareDbFile.delete()
        extFontFile.delete()
        _isInstalled.value = false
    }

    private fun openRareDb() {
        val driver = AndroidSqliteDriver(
            schema = DictDatabase.Schema,
            context = context,
            name = rareDbFile.absolutePath,
            factory = RequerySQLiteOpenHelperFactory(),
        )
        _driver = driver
        _rareDb = DictDatabase(driver)
    }
}
