// file: ProgressStore.kt — progres lokal (SharedPreferences), tanpa server & tanpa internet.
package id.niumination.qurananak.data

import android.content.Context

class ProgressStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("qurananak_progress", Context.MODE_PRIVATE)

    val stars: Int get() = prefs.getInt("stars", 0)
    val sessions: Int get() = prefs.getInt("sessions", 0)

    fun bumpSession() {
        prefs.edit().putInt("sessions", sessions + 1).apply()
    }

    fun knownLetters(): Set<String> =
        prefs.getStringSet("letters", emptySet()) ?: emptySet()

    fun completedAyahs(): Set<String> =
        prefs.getStringSet("ayahs", emptySet()) ?: emptySet()

    fun completedQuizzes(): Set<String> =
        prefs.getStringSet("quizzes", emptySet()) ?: emptySet()

    /** Beri bintang hanya sekali per kunci. Mengembalikan true bila bintang baru diberikan. */
    fun awardOnce(key: String): Boolean {
        val awarded = prefs.getStringSet("awarded", emptySet()) ?: emptySet()
        if (key in awarded) return false
        val next = HashSet(awarded).apply { add(key) }
        prefs.edit()
            .putStringSet("awarded", next)
            .putInt("stars", stars + 1)
            .apply()
        return true
    }

    fun markLetterKnown(glyph: String): Boolean {
        val cur = knownLetters().toMutableSet()
        val added = cur.add(glyph)
        if (added) prefs.edit().putStringSet("letters", cur).apply()
        return added
    }

    fun markAyahComplete(id: String) {
        val cur = completedAyahs().toMutableSet().apply { add(id) }
        prefs.edit().putStringSet("ayahs", cur).apply()
    }

    fun markQuizDone(id: String) {
        val cur = completedQuizzes().toMutableSet().apply { add(id) }
        prefs.edit().putStringSet("quizzes", cur).apply()
    }

    fun resetAll() {
        prefs.edit().clear().apply()
    }
}
