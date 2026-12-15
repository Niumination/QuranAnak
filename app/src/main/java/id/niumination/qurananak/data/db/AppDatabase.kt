// file: AppDatabase.kt — database Room QuranAnak (qurananak.db, versi 1).
// Tiga tabel: setoran tervalidasi, log menit belajar harian, dan badge yang sudah diraih.
// Skema tidak diekspor: exportSchema = false, jadi tidak perlu folder schemas/.
package id.niumination.qurananak.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Satu ayat yang ditandai tervalidasi (setoran) oleh orang tua/guru. */
@Entity(tableName = "setoran")
data class SetoranEntity(
    @PrimaryKey val ayahId: String,
    val validated: Boolean,
    val validatedAt: Long,
)

/** Total menit belajar pada satu hari, kunci tanggal "yyyy-MM-dd". */
@Entity(tableName = "day_logs")
data class DayLogEntity(
    @PrimaryKey val date: String,
    val minutes: Int,
)

/** Badge yang sudah diraih, disimpan sekali per id. */
@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val id: String,
    val earnedAt: Long,
)

@Dao
interface ProgressDao {

    // --- setoran ---

    @Query("SELECT * FROM setoran ORDER BY ayahId")
    suspend fun allSetoran(): List<SetoranEntity>

    @Query("SELECT * FROM setoran ORDER BY ayahId")
    fun setoranFlow(): Flow<List<SetoranEntity>>

    @Upsert
    suspend fun upsertSetoran(entity: SetoranEntity)

    @Query("DELETE FROM setoran")
    suspend fun clearSetoran()

    // --- log menit belajar ---

    @Query("SELECT * FROM day_logs ORDER BY date")
    suspend fun allDayLogs(): List<DayLogEntity>

    @Query("SELECT * FROM day_logs WHERE date = :date LIMIT 1")
    suspend fun dayLog(date: String): DayLogEntity?

    @Query("SELECT * FROM day_logs ORDER BY date")
    fun dayLogFlow(): Flow<List<DayLogEntity>>

    /** Buat baris hari ini bila belum ada; baris lama tidak disentuh. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDayLog(entity: DayLogEntity)

    /** Tambah satu menit secara atomik di SQL, aman dari balapan tulis. */
    @Query("UPDATE day_logs SET minutes = minutes + 1 WHERE date = :date")
    suspend fun incrementDayLog(date: String)

    @Upsert
    suspend fun upsertDayLog(entity: DayLogEntity)

    @Query("DELETE FROM day_logs")
    suspend fun clearDayLogs()

    // --- badge ---

    @Query("SELECT * FROM badges ORDER BY earnedAt")
    suspend fun allBadges(): List<BadgeEntity>

    @Query("SELECT id FROM badges")
    suspend fun badgeIds(): List<String>

    @Query("SELECT * FROM badges ORDER BY earnedAt")
    fun badgeFlow(): Flow<List<BadgeEntity>>

    /** INSERT OR IGNORE: badge yang sudah ada tidak pernah tertimpa. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadges(items: List<BadgeEntity>)

    @Query("DELETE FROM badges")
    suspend fun clearBadges()
}

@Database(
    entities = [SetoranEntity::class, DayLogEntity::class, BadgeEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun progressDao(): ProgressDao

    companion object {
        private const val DB_NAME = "qurananak.db"

        @Volatile
        private var instance: AppDatabase? = null

        /** Singleton proses. Dipanggil dari thread IO, bukan main thread. */
        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME,
                ).build().also { instance = it }
            }
    }
}
