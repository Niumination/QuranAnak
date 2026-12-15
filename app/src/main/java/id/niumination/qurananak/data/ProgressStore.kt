// file: ProgressStore.kt — progres lokal QuranAnak.
// Dua lapisan:
//   1. SharedPreferences — tetap sinkron supaya UI Compose lama (bintang, sesi, huruf,
//      ayat, kuis) tidak berubah perilaku maupun signature-nya.
//   2. Room — badge, setoran tervalidasi, dan log menit belajar. Semua akses Room
//      berjalan di satu thread latar; tidak ada panggilan disk dari main thread.
package id.niumination.qurananak.data

import android.content.Context
import android.util.Log
import id.niumination.qurananak.data.db.AppDatabase
import id.niumination.qurananak.data.db.BadgeEntity
import id.niumination.qurananak.data.db.DayLogEntity
import id.niumination.qurananak.data.db.ProgressDao
import id.niumination.qurananak.data.db.SetoranEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

class ProgressStore(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs = appContext.getSharedPreferences("qurananak_progress", Context.MODE_PRIVATE)

    /**
     * Satu thread untuk seluruh operasi Room. Sifat FIFO-nya menjamin:
     * load awal selalu selesai sebelum tulisan pertama, dan clear dari resetAll()
     * selalu dieksekusi setelah tulisan yang sudah terlanjur diantre.
     */
    private val dbExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "qurananak-progress-db").apply { isDaemon = true }
    }
    private val scope = CoroutineScope(SupervisorJob() + dbExecutor.asCoroutineDispatcher())

    /**
     * Room dibuka malas dan hanya disentuh dari thread DB, jadi pembuatan database
     * tidak pernah memblokir main thread. Bila Room gagal dibuka (mis. storage rusak),
     * dao bernilai null dan semua jalur prefs tetap bekerja seperti biasa.
     */
    private val dao: ProgressDao? by lazy {
        runCatching { AppDatabase.get(appContext).progressDao() }
            .onFailure { Log.w(TAG, "Room gagal dibuka; progres berjalan lewat prefs", it) }
            .getOrNull()
    }

    // Snapshot Room yang dipublikasikan utuh sebagai referensi @Volatile: pembaca di main
    // thread selalu melihat peta yang konsisten, tanpa lock.
    @Volatile
    private var storedSetoran: Map<String, SetoranEntry> = emptyMap()

    @Volatile
    private var storedDayMinutes: Map<String, Int> = emptyMap()

    @Volatile
    private var storedBadgeIds: Set<String> = emptySet()

    // Tulisan sesi ini. Menang atas snapshot Room, sehingga aman meski load masih berjalan.
    private val sessionSetoran = ConcurrentHashMap<String, SetoranEntry>()
    private val sessionMinutes = ConcurrentHashMap<String, Int>()
    private val sessionBadges: MutableSet<String> = ConcurrentHashMap.newKeySet()

    init {
        scope.launch { loadCaches() }
    }

    private suspend fun loadCaches() {
        val d = dao ?: return
        runCatching {
            storedSetoran = d.allSetoran().associate { row ->
                row.ayahId to SetoranEntry(row.ayahId, row.validated)
            }
            storedDayMinutes = d.allDayLogs().associate { row -> row.date to row.minutes }
            storedBadgeIds = d.badgeIds().toSet()
        }.onFailure { Log.w(TAG, "gagal memuat cache Room", it) }
    }

    // ---------------------------------------------------------------------
    // API lama — SharedPreferences, sinkron, tidak berubah.
    // ---------------------------------------------------------------------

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

    // ---------------------------------------------------------------------
    // API baru — badge (Room + progres saat ini).
    // ---------------------------------------------------------------------

    /**
     * Hitung badge dari progres saat ini, gabungkan dengan badge yang sudah tersimpan,
     * lalu simpan badge baru ke Room di latar. Aman dipanggil dari main thread.
     */
    fun badges(): List<Badge> {
        val known = knownLetters()
        val ayahs = completedAyahs()
        val quizzes = completedQuizzes()

        val earnedNow = HashSet<String>(BADGES.size)
        if (known.isNotEmpty()) earnedNow.add(ID_FIRST_LETTER)
        if (known.size >= 10) earnedNow.add(ID_LETTERS_10)
        if (ayahs.isNotEmpty()) earnedNow.add(ID_FIRST_AYAH)
        if (SURAHS.any { surah -> surah.ayahs.isNotEmpty() && surah.ayahs.all { it.id in ayahs } }) {
            earnedNow.add(ID_SURAH_MASTER)
        }
        if (quizzes.size >= 5) earnedNow.add(ID_QUIZ_5)
        if (stars >= 10) earnedNow.add(ID_STARS_10)

        val stored = storedBadgeIds
        val earned = HashSet<String>(stored)
        earned.addAll(sessionBadges)
        earned.addAll(earnedNow)

        val fresh = earnedNow.filter { id -> id !in stored && sessionBadges.add(id) }
        if (fresh.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val rows = fresh.map { id -> BadgeEntity(id, now) }
            scope.launch {
                val d = dao ?: return@launch
                runCatching { d.insertBadges(rows) }
                    .onFailure { Log.w(TAG, "gagal menyimpan badge", it) }
            }
        }

        return BADGES.filter { badge -> badge.id in earned }
    }

    // ---------------------------------------------------------------------
    // API baru — setoran tervalidasi (Room).
    // ---------------------------------------------------------------------

    /** Snapshot setoran dari cache Room + tulisan sesi ini. Aman dari main thread. */
    fun setoranEntries(): List<SetoranEntry> {
        val merged = HashMap<String, SetoranEntry>(storedSetoran)
        merged.putAll(sessionSetoran)
        return merged.values.toList()
    }

    /** Tandai satu ayat tervalidasi/tidak; cache langsung diperbarui, Room menyusul. */
    fun setSetoranValidated(ayahId: String, validated: Boolean) {
        sessionSetoran[ayahId] = SetoranEntry(ayahId, validated)
        scope.launch {
            val d = dao ?: return@launch
            runCatching {
                d.upsertSetoran(SetoranEntity(ayahId, validated, System.currentTimeMillis()))
            }.onFailure { Log.w(TAG, "gagal menyimpan setoran", it) }
        }
    }

    // ---------------------------------------------------------------------
    // API baru — batas waktu layar (prefs).
    // ---------------------------------------------------------------------

    /** Batas menit belajar per hari. 20 menit bawaan; 0 berarti tanpa batas. */
    fun screenLimitMinutes(): Int = prefs.getInt(KEY_SCREEN_LIMIT, DEFAULT_SCREEN_LIMIT)

    fun setScreenLimitMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_SCREEN_LIMIT, minutes.coerceAtLeast(0)).apply()
    }

    // ---------------------------------------------------------------------
    // API baru — log menit belajar harian (Room + cache memori).
    // ---------------------------------------------------------------------

    /** Catat satu menit belajar hari ini: cache memori langsung, Room di latar. */
    fun recordStudyMinute() {
        val date = todayKey()
        sessionMinutes.merge(date, 1) { current, delta -> current + delta }
        scope.launch {
            val d = dao ?: return@launch
            runCatching {
                d.insertDayLog(DayLogEntity(date, 0))
                d.incrementDayLog(date)
            }.onFailure { Log.w(TAG, "gagal mencatat menit belajar", it) }
        }
    }

    /** Total menit belajar hari ini dari cache memori (dimuat dari Room saat init). */
    fun studyMinutesToday(): Int {
        val today = todayKey()
        return (storedDayMinutes[today] ?: 0) + (sessionMinutes[today] ?: 0)
    }

    // ---------------------------------------------------------------------

    /** Hapus seluruh progres: prefs, cache memori, dan tiga tabel Room. */
    fun resetAll() {
        prefs.edit().clear().apply()
        storedSetoran = emptyMap()
        storedDayMinutes = emptyMap()
        storedBadgeIds = emptySet()
        sessionSetoran.clear()
        sessionMinutes.clear()
        sessionBadges.clear()
        scope.launch {
            val d = dao ?: return@launch
            runCatching {
                d.clearSetoran()
                d.clearDayLogs()
                d.clearBadges()
            }.onFailure { Log.w(TAG, "gagal membersihkan Room", it) }
        }
    }

    private fun todayKey(): String {
        val now = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH),
        )
    }

    private companion object {
        const val TAG = "ProgressStore"

        const val KEY_SCREEN_LIMIT = "screen_limit_minutes"
        const val DEFAULT_SCREEN_LIMIT = 20

        const val ID_FIRST_LETTER = "first-letter"
        const val ID_LETTERS_10 = "letters-10"
        const val ID_FIRST_AYAH = "first-ayah"
        const val ID_SURAH_MASTER = "surah-master"
        const val ID_QUIZ_5 = "quiz-5"
        const val ID_STARS_10 = "stars-10"
    }
}
