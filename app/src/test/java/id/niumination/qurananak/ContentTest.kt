// file: ContentTest.kt — integritas data kurikulum fondasi + Juz 30.
package id.niumination.qurananak

import id.niumination.qurananak.data.JUZ30
import id.niumination.qurananak.data.JUZ30_B
import id.niumination.qurananak.data.LETTERS
import id.niumination.qurananak.data.SURAHS
import id.niumination.qurananak.data.SURAH_ALIKHLAS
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
        assertEquals(21, SURAHS.size)
        assertEquals(10, JUZ30.size)
        assertEquals(10, JUZ30_B.size)
        assertEquals(7, SURAHS[0].ayahs.size)
        assertEquals(7 + 48 + 90, SURAHS.sumOf { it.ayahs.size })
        assertEquals(48, JUZ30.sumOf { it.ayahs.size })
        assertEquals(90, JUZ30_B.sumOf { it.ayahs.size })
    }

    @Test
    fun juz30_isInMushafOrderAndAlIkhlasNotDuplicated() {
        assertEquals(
            listOf(114, 113, 112, 111, 110, 109, 108, 107, 106, 105),
            JUZ30.map { it.number },
        )
        assertEquals(
            listOf(104, 103, 102, 101, 100, 99, 98, 97, 96, 95),
            JUZ30_B.map { it.number },
        )
        assertEquals(
            listOf(1) + (114 downTo 95).toList(),
            SURAHS.map { it.number },
        )
        assertTrue("Al-Ikhlas harus memakai objek SURAH_ALIKHLAS yang sama", SURAHS[3] === SURAH_ALIKHLAS)
        assertEquals(21, SURAHS.map { it.number }.toSet().size)
    }

    @Test
    fun everyAyahHasTextAndChunksInsideText() {
        SURAHS.forEach { surah ->
            surah.ayahs.forEach { ayah ->
                assertTrue("teks kosong di ${surah.nameLatin} ayat ${ayah.number}", ayah.text.isNotBlank())
                assertTrue("latin kosong di ${surah.nameLatin} ayat ${ayah.number}", ayah.latin.isNotBlank())
                assertTrue("chunk tidak ditemukan di ${surah.nameLatin} ayat ${ayah.number}", ayah.chunks.all { it in ayah.text })
                assertTrue("chunk kosong di ${surah.nameLatin} ayat ${ayah.number}", ayah.chunks.all { it.isNotBlank() })
                assertTrue(ayah.chunks.isNotEmpty())
                assertTrue(ayah.meaningKid.isNotBlank())
                assertTrue(ayah.amal.isNotBlank())
                assertTrue(ayah.visualEmoji.isNotBlank())
            }
        }
    }

    @Test
    fun everyQuizHasValidAnswerKey() {
        SURAHS.forEach { surah ->
            surah.ayahs.forEach { ayah ->
                ayah.quiz?.let { quiz ->
                    assertEquals("opsi quiz ${surah.nameLatin} ayat ${ayah.number}", 3, quiz.options.size)
                    assertTrue("correctIndex di luar 0..2", quiz.correctIndex in 0..2)
                    assertTrue("prompt kosong", quiz.prompt.isNotBlank())
                    assertTrue("opsi kosong", quiz.options.all { it.isNotBlank() })
                    assertEquals("opsi harus unik", 3, quiz.options.toSet().size)
                }
            }
        }
    }

    @Test
    fun quizCoverage_isAtLeastSixtyPercent() {
        val total = SURAHS.sumOf { it.ayahs.size }
        val withQuiz = SURAHS.sumOf { surah -> surah.ayahs.count { it.quiz != null } }
        assertTrue("quiz hanya $withQuiz dari $total ayat", withQuiz * 100 >= total * 60)
    }

    @Test
    fun hiddenText_hidesTailWords() {
        val hidden = hiddenText("satu dua tiga empat", 1)
        assertTrue(hidden.endsWith("•••"))
        assertTrue(hidden.startsWith("satu dua tiga"))
    }
}
