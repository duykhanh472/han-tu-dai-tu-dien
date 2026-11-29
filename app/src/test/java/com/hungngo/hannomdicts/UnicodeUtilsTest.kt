package com.hungngo.hannomdicts

import com.hungngo.hannomdicts.core.unicode.UnicodeUtils
import com.hungngo.hannomdicts.core.unicode.UnicodeUtils.codePointsList
import com.hungngo.hannomdicts.core.unicode.UnicodeUtils.isSupplementaryPlane
import com.hungngo.hannomdicts.core.unicode.UnicodeUtils.toGlyphString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnicodeUtilsTest {

    @Test
    fun testCodePointsListBmpAndSurrogates() {
        // "学" = U+5B66 (BMP), "𡨸" = U+21A38 (Supplementary plane Ext B)
        val text = "学𡨸"
        val cps = text.codePointsList()

        assertEquals(2, cps.size)
        assertEquals(0x5B66, cps[0])
        assertEquals(0x21A38, cps[1])
    }

    @Test
    fun testToGlyphString() {
        val cpBmp = 0x5B66
        val cpExtB = 0x21A38

        assertEquals("学", cpBmp.toGlyphString())
        assertEquals("𡨸", cpExtB.toGlyphString())
    }

    @Test
    fun testIsSupplementaryPlane() {
        assertFalse(0x5B66.isSupplementaryPlane())
        assertTrue(0x21A38.isSupplementaryPlane())
        assertTrue(0x20000.isSupplementaryPlane())
        assertFalse(0xFFFF.isSupplementaryPlane())
    }

    @Test
    fun testStripVietnameseDiacritics() {
        assertEquals("hoc sinh", UnicodeUtils.stripVietnameseDiacritics("Học Sinh"))
        assertEquals("mat troi", UnicodeUtils.stripVietnameseDiacritics("Mặt Trời"))
        assertEquals("chu nom", UnicodeUtils.stripVietnameseDiacritics("Chữ Nôm"))
        assertEquals("tieng viet", UnicodeUtils.stripVietnameseDiacritics("Tiếng Việt"))
        assertEquals("dong bang", UnicodeUtils.stripVietnameseDiacritics("Đồng Bằng"))
    }

    @Test
    fun testBuildFtsQuery() {
        // Single CJK glyph -> exact quote match
        val cjkQuery = UnicodeUtils.buildFtsQuery("學")
        assertEquals("\"學\"", cjkQuery)

        // Single surrogate CJK glyph -> exact quote match
        val nomQuery = UnicodeUtils.buildFtsQuery("𡨸")
        assertEquals("\"𡨸\"", nomQuery)

        // Single Latin term -> prefix wildcard
        val singleWord = UnicodeUtils.buildFtsQuery("hoc")
        assertEquals("hoc*", singleWord)

        // Multi-word phrase -> AND joined with prefix wildcard
        val phrase = UnicodeUtils.buildFtsQuery("hoc sinh")
        assertEquals("hoc* AND sinh*", phrase)
    }
}
