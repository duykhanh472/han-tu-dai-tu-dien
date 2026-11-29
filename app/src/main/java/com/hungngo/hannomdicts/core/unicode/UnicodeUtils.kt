package com.hungngo.hannomdicts.core.unicode

/**
 * Surrogate-safe Unicode utilities for CJK/Nôm characters.
 *
 * Android strings are UTF-16, so supplementary plane characters (U+10000+) like
 * CJK Extension B (𡨸 U+21A38) are encoded as 2-unit surrogate pairs.
 * Never use String.length or single-char indexing on CJK text without these helpers.
 */
object UnicodeUtils {

    /**
     * Safely iterates a string and returns every Unicode codepoint as an Int.
     * Handles both BMP (single UTF-16 unit) and supplementary plane (surrogate pair) characters.
     *
     * Example: "学𡨸" → [23398, 137272]
     */
    fun String.codePointsList(): List<Int> {
        val result = mutableListOf<Int>()
        var i = 0
        while (i < length) {
            val cp = codePointAt(i)
            result.add(cp)
            i += Character.charCount(cp)
        }
        return result
    }

    /**
     * Converts an integer codepoint back to a Kotlin String.
     * Works for all Unicode codepoints including supplementary plane (U+10000+).
     */
    fun Int.toGlyphString(): String = String(Character.toChars(this))

    /**
     * Returns true if this codepoint requires a UTF-16 surrogate pair
     * (i.e., codepoint >= U+10000, supplementary plane character).
     */
    fun Int.isSupplementaryPlane(): Boolean = this >= 0x10000

    /**
     * Strips Vietnamese diacritics and tones from a string for accent-insensitive
     * FTS5 matching. Maps:
     *   à á ả ã ạ ă ắ ặ ả ẵ â ấ ầ ẩ ẫ ậ → a
     *   è é ẻ ẽ ẹ ê ế ề ể ễ ệ → e
     *   ì í ỉ ĩ ị → i
     *   ò ó ỏ õ ọ ô ố ồ ổ ỗ ộ ơ ớ ờ ở ỡ ợ → o
     *   ù ú ủ ũ ụ ư ứ ừ ử ữ ự → u
     *   ỳ ý ỷ ỹ ỵ → y
     *   đ → d
     */
    fun stripVietnameseDiacritics(text: String): String {
        val sb = StringBuilder(text.length)
        for (char in text) {
            sb.append(DIACRITIC_MAP.getOrDefault(char, char))
        }
        return sb.toString().lowercase()
    }

    private val DIACRITIC_MAP: Map<Char, Char> = buildMap {
        // a family
        for (c in "àáảãạăắặằẵặâấầẩẫậÀÁẢÃẠĂẮẶẰẴẶÂẤẦẨẪẬ") put(c, 'a')
        // e family
        for (c in "èéẻẽẹêếềểễệÈÉẺẼẸÊẾỀỂỄỆ") put(c, 'e')
        // i family
        for (c in "ìíỉĩịÌÍỈĨỊ") put(c, 'i')
        // o family
        for (c in "òóỏõọôốồổỗộơớờởỡợÒÓỎÕỌÔỐỒỔỖỘƠỚỜỞỠỢ") put(c, 'o')
        // u family
        for (c in "ùúủũụưứừửữựÙÚỦŨỤƯỨỪỬỮỰ") put(c, 'u')
        // y family
        for (c in "ỳýỷỹỵỲÝỶỸỴ") put(c, 'y')
        // đ / Đ
        put('đ', 'd'); put('Đ', 'd')
    }

    /**
     * Builds an FTS5 MATCH query string from raw user input.
     * Handles:
     *  - Single CJK glyph: exact glyph match
     *  - Multi-word Vietnamese phrase: each token becomes a prefix term
     *  - Accent-stripped Latin: prefix search on reading_ascii / meaning_ascii
     */
    fun buildFtsQuery(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""

        // Single CJK glyph — search primary_text exactly
        val cps = trimmed.codePointsList()
        if (cps.size == 1 && cps[0] > 0x2E7F) {
            return "\"${trimmed}\""
        }

        // Multi-token: split on whitespace, build prefix terms joined with AND
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (tokens.size == 1) {
            "${tokens[0]}*"
        } else {
            tokens.joinToString(" AND ") { "${it}*" }
        }
    }
}
