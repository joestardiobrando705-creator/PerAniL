package com.watchlog.android.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "anime_entries")
data class AnimeEntryEntity(
    @PrimaryKey val uid: String,
    val mediaId: Int,
    val idMal: Int?,
    val titleEnglish: String?,
    val titleRomaji: String,
    val titleNative: String?,
    val status: String,
    val score: Int,
    val progress: Int,
    val episodes: Int?,
    val format: String?,
    val season: String?,
    val seasonYear: Int?,
    val averageScore: Int?,
    val malMean: Double?,
    val duration: Int?,
    val popularity: Int?,
    val favourites: Int?,
    val coverUrl: String,
    val bannerUrl: String?,
    val description: String?,
    val notes: String?,
    val genresJson: String,
    val studiosJson: String,
    val relationsJson: String,
    val startedYear: Int?,
    val startedMonth: Int?,
    val startedDay: Int?,
    val completedYear: Int?,
    val completedMonth: Int?,
    val completedDay: Int?,
    val updatedAt: Long?
)

@Entity(tableName = "bridge_nodes")
data class BridgeNodeEntity(
    @PrimaryKey val mediaId: Int,
    val edgesJson: String,
    val cachedAt: Long
)

@Entity(tableName = "mal_stats")
data class MalStatsEntity(
    @PrimaryKey val malId: Int,
    val mean: String,
    val members: Int,
    val favorites: Int,
    val ratedBy: Int,
    val fetchedAt: Long
)

@Dao
interface WatchlogDao {
    @Query("SELECT * FROM anime_entries ORDER BY score DESC, titleRomaji ASC")
    fun observeAll(): Flow<List<AnimeEntryEntity>>

    @Query("SELECT * FROM anime_entries")
    suspend fun getAllNow(): List<AnimeEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AnimeEntryEntity>)

    @Query("DELETE FROM anime_entries")
    suspend fun clearEntries()

    @Query("SELECT * FROM mal_stats WHERE malId = :malId LIMIT 1")
    suspend fun getMalStats(malId: Int): MalStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMalStats(stats: MalStatsEntity)

    @Query("SELECT * FROM bridge_nodes")
    suspend fun getAllBridgeNodes(): List<BridgeNodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBridgeNodes(nodes: List<BridgeNodeEntity>)
}

@Database(
    entities = [AnimeEntryEntity::class, BridgeNodeEntity::class, MalStatsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WatchlogDatabase : RoomDatabase() {
    abstract fun dao(): WatchlogDao

    companion object {
        @Volatile private var INSTANCE: WatchlogDatabase? = null

        fun get(context: Context): WatchlogDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WatchlogDatabase::class.java,
                    "watchlog_archive.db"
                ).build().also { INSTANCE = it }
            }
    }
}
