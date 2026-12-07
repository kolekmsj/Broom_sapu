package com.broom.sapu.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "clean_history")
data class CleanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val freedBytes: Long,
    val itemsCleanedCount: Int,
    val sourceCategory: String // JUNK, PHOTO_SWIPE, HIBERNATE_HELPER
)

@Entity(tableName = "candidate_items")
data class CandidateItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uriOrPath: String,
    val displayName: String,
    val sizeBytes: Long,
    val category: String, // TEMP_FILE, LOG_FILE, SCREENSHOT, LARGE_VIDEO, DUPLICATE_CANDIDATE
    val isSelected: Boolean = true,
    val isProtected: Boolean = false
)

@Entity(tableName = "whitelist_entries")
data class WhitelistEntryEntity(
    @PrimaryKey val pathOrPackage: String,
    val label: String,
    val createdAtMillis: Long
)

@Entity(tableName = "streak_state")
data class StreakStateEntity(
    @PrimaryKey val id: Int = 1,
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val lastCleanDayEpoch: Long = 0L,
    val totalFreedAllTimeBytes: Long = 0L
)

@Dao
interface CleanHistoryDao {
    @Insert
    suspend fun insertHistory(item: CleanHistoryEntity): Long

    @Query("SELECT * FROM clean_history ORDER BY timestampMillis DESC LIMIT 50")
    fun observeRecentHistory(): Flow<List<CleanHistoryEntity>>

    @Query("SELECT COALESCE(SUM(freedBytes), 0) FROM clean_history")
    fun observeTotalFreedBytes(): Flow<Long>
}

@Dao
interface CandidateItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CandidateItemEntity>)

    @Query("SELECT * FROM candidate_items WHERE isProtected = 0 ORDER BY sizeBytes DESC")
    fun observeCandidates(): Flow<List<CandidateItemEntity>>

    @Query("UPDATE candidate_items SET isSelected = :selected WHERE id = :id")
    suspend fun setItemSelected(id: Long, selected: Boolean)

    @Query("DELETE FROM candidate_items WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM candidate_items")
    suspend fun clearAll()
}

@Dao
interface WhitelistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWhitelist(entry: WhitelistEntryEntity)

    @Query("SELECT * FROM whitelist_entries ORDER BY label ASC")
    fun observeWhitelist(): Flow<List<WhitelistEntryEntity>>

    @Query("DELETE FROM whitelist_entries WHERE pathOrPackage = :key")
    suspend fun removeWhitelist(key: String)
}

@Dao
interface StreakDao {
    @Query("SELECT * FROM streak_state WHERE id = 1")
    fun observeStreak(): Flow<StreakStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreak(state: StreakStateEntity)
}

@Database(
    entities = [
        CleanHistoryEntity::class,
        CandidateItemEntity::class,
        WhitelistEntryEntity::class,
        StreakStateEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class BroomDatabase : RoomDatabase() {
    abstract fun cleanHistoryDao(): CleanHistoryDao
    abstract fun candidateItemDao(): CandidateItemDao
    abstract fun whitelistDao(): WhitelistDao
    abstract fun streakDao(): StreakDao
}
