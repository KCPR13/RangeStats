package pl.kacper.misterski.rangestats.core.data.database.range

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = QueriedCellEntity.TABLE_NAME)
data class QueriedCellEntity(
    @PrimaryKey val cellId: String,
    val lastQueriedAt: Long,
) {
    companion object {
        const val TABLE_NAME = "queried_cells"
    }
}
