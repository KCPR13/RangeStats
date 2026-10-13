package pl.kacper.misterski.rangestats.core.data.database.range

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface QueriedCellDao {
    @Query("SELECT * FROM ${QueriedCellEntity.TABLE_NAME} WHERE cellId = :cellId")
    suspend fun getByCellId(cellId: String): QueriedCellEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: QueriedCellEntity)
}
