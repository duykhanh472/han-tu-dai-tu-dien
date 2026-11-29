package com.hungngo.hannomdicts.core.di

import android.content.Context
import android.content.res.AssetManager
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.hungngo.hannomdicts.data.db.dict.DictDatabase
import io.requery.android.database.sqlite.RequerySQLiteOpenHelperFactory
import com.hungngo.hannomdicts.data.db.user.UserDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Named
import javax.inject.Singleton

/**
 * DatabaseModule — Hilt bindings for dict and user SQLite databases.
 *
 * Database isolation rules:
 *  - core_dict.db: imported by the user on first launch into no_backup (read-only).
 *  - rare_pack.db: nullable — lives in filesDir/packs/ after expansion pack import.
 *  - user_data.db: read/write, in noBackupFilesDir. Never combined with dict DBs.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val CORE_DB_NAME = "core_dict.db"
    private const val USER_DB_NAME = "user_data.db"

    @Provides
    @Singleton
    fun provideAssetManager(@ApplicationContext context: Context): AssetManager =
        context.assets

    /** Path of the user-imported core dictionary (never bundled in the APK). */
    @Provides
    @Singleton
    @Named("core_db_path")
    fun provideCoreDbPath(@ApplicationContext context: Context): File =
        File(context.noBackupFilesDir, CORE_DB_NAME)

    @Provides
    @Singleton
    @Named("core_driver")
    fun provideCoreDriver(
        @ApplicationContext context: Context,
        @Named("core_db_path") coreDbFile: File,
    ): app.cash.sqldelight.db.SqlDriver {
        return AndroidSqliteDriver(
            schema = DictDatabase.Schema,
            context = context,
            name = coreDbFile.absolutePath,
            factory = RequerySQLiteOpenHelperFactory(),
        )
    }

    /**
     * Core dictionary database — imported by the user into noBackupFilesDir.
     * Navigation is gated on the import being complete, so this is only created
     * when the file is present.
     */
    @Provides
    @Singleton
    @Named("core")
    fun provideCoreDatabase(@Named("core_driver") driver: app.cash.sqldelight.db.SqlDriver): DictDatabase {
        return DictDatabase(driver)
    }

    /**
     * User data database — read/write, stored in noBackupFilesDir.
     * Completely separate file from all dictionary databases.
     */
    @Provides
    @Singleton
    fun provideUserDatabase(@ApplicationContext context: Context): UserDatabase {
        val driver = AndroidSqliteDriver(
            schema = UserDatabase.Schema,
            context = context,
            name = USER_DB_NAME,
        )
        return UserDatabase(driver)
    }

    /**
     * Provides the path where the rare expansion pack DB will be stored after import.
     */
    @Provides
    @Named("rare_db_path")
    fun provideRareDbPath(@ApplicationContext context: Context): File =
        File(context.filesDir, "packs/rare_pack.db")

    /**
     * Provides the path where ext_full.ttf will be stored after import.
     */
    @Provides
    @Named("ext_font_path")
    fun provideExtFontPath(@ApplicationContext context: Context): File =
        File(context.filesDir, "packs/ext_full.ttf")
}
