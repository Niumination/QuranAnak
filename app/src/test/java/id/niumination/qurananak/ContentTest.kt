// file: ContentTest.kt — integritas data kurikulum fondasi.
package id.niumination.qurananak

import id.niumination.qurananak.data.LETTERS
import id.niumination.qurananak.data.SURAHS
import id.niumination.qurananak.data.hiddenText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {
    @Test
    fun letters_are28AndUnique() {
        assertEquals(28, LETTERS.size)
        assertEquals(28, LETTERS.map { it.glyph }.toSet().size)
        assertTrue(LETTERS.all { it.name.isNotBlank() && it.exampleArabic.isNotBlank() })
    }

    @Test
    fun surah_ayahCounts() {
        assertEquals(2, SURAHS.size)
        assertEquals(7, SURAHS[0].ayahs.size)
        assertEquals(4, SURAHS[1].ayahs.size)
    }

    @Test
    fun everyChunkIsSubstringOfAyah() {
        SURAHS.forEach { surah ->
            surah.ayahs.forEach { ayah ->
                assertTrue("chunk tidak ditemukan di ${surah.nameLatin} ayat ${ayah.number}", ayah.chunks.all { it in ayah.text })
                assertTrue(ayah.chunks.isNotEmpty())
                assertTrue(ayah.meaningKid.isNotBlank())
            }
        }
    }

    @Test
    fun hiddenText_hidesTailWords() {
        val hidden = hiddenText("satu dua tiga empat", 1)
        assertTrue(hidden.endsWith("•••"))
        assertTrue(hidden.startsWith("satu dua tiga"))
    }
}
