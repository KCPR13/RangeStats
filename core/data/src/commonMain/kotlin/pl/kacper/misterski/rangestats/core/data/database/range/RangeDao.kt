package pl.kacper.misterski.rangestats.core.data.database.range

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RangeDao {
    @Query("SELECT * FROM ${RangeEntity.TABLE_NAME}")
    fun getAll(): Flow<List<RangeEntity>>

    @Query("SELECT * FROM ${RangeEntity.TABLE_NAME} WHERE lastUsedAt IS NOT NULL ORDER BY lastUsedAt DESC LIMIT :limit")
    suspend fun getRecentlyUsed(limit: Int): List<RangeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RangeEntity)

    @Query("UPDATE ${RangeEntity.TABLE_NAME} SET lastUsedAt = :timestamp WHERE id = :id")
    suspend fun markAsUsed(
        id: String,
        timestamp: Long,
    )

    @Query(
        """
        INSERT INTO ${RangeEntity.TABLE_NAME} (id, name, lat, lon, source, lastUsedAt, createdAt)
        VALUES (:id, :name, :lat, :lon, :source, NULL, :createdAt)
        ON CONFLICT(id) DO UPDATE SET name = excluded.name, lat = excluded.lat, lon = excluded.lon
        """,
    )
    suspend fun upsertRemote(
        id: String,
        name: String,
        lat: Double?,
        lon: Double?,
        source: String,
        createdAt: Long,
    )

    @Transaction
    suspend fun upsertAllRemote(entities: List<RangeEntity>) {
        entities.forEach { entity ->
            upsertRemote(
                id = entity.id,
                name = entity.name,
                lat = entity.lat,
                lon = entity.lon,
                source = entity.source,
                createdAt = entity.createdAt,
            )
        }
    }
}
