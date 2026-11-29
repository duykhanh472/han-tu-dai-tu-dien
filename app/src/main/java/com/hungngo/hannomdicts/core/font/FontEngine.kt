package com.hungngo.hannomdicts.core.font

import android.content.res.AssetManager
import android.graphics.Typeface
import android.util.Log
import android.graphics.fonts.Font
import android.graphics.fonts.FontFamily
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FontEngine — multi-script typeface manager using Android 10+ CustomFallbackBuilder.
 *
 * The primary family follows the learner's preferred language so the same character is
 * displayed in the appropriate regional form (Japanese, Simplified/Traditional Chinese,
 * Hán-Việt or Chữ Nôm). Missing glyphs fall back to the other bundled fonts and, after
 * the expansion pack is imported, to ext_full.ttf.
 */
@Singleton
class FontEngine @Inject constructor(
    private val assets: AssetManager,
) {
    private var rareExtFile: File? = null
    private val cache = mutableMapOf<String, Typeface>()

    /** Typeface whose primary family matches the given language preference. */
    fun typefaceFor(lang: String): Typeface = cache.getOrPut(lang) { buildTypeface(lang) }

    /** Default typeface used where no language preference is available. */
    val cjkTypeface: Typeface get() = typefaceFor("han_viet")

    /** Rebuilds all cached chains after the expansion pack is imported. */
    fun reload(extFile: File) {
        rareExtFile = extFile.takeIf { it.exists() }
        cache.clear()
    }

    private fun buildTypeface(lang: String): Typeface {
        val primaryAsset = when (lang) {
            "ja" -> "fonts/ja_core.ttf"
            "nom" -> "fonts/nom_core.ttf"
            else -> "fonts/zh_core.ttf" // han_viet, zh_hans, zh_hant
        }
        val builder = Typeface.CustomFallbackBuilder(familyFromAsset(primaryAsset))

        listOf("fonts/ja_core.ttf", "fonts/nom_core.ttf", "fonts/zh_core.ttf")
            .filter { it != primaryAsset }
            .forEach { asset ->
                runCatching { builder.addCustomFallback(familyFromAsset(asset)) }
            }

        rareExtFile?.let { file ->
            runCatching {
                builder.addCustomFallback(FontFamily.Builder(Font.Builder(file).build()).build())
            }.onFailure { Log.w("FontEngine", "Failed to load ${file.name}", it) }
        }
        return builder.build()
    }

    private fun familyFromAsset(path: String): FontFamily =
        FontFamily.Builder(Font.Builder(assets, path).build()).build()
}
