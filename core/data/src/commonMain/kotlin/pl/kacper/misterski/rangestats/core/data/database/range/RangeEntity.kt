package pl.kacper.misterski.rangestats.core.data.database.range

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = RangeEntity.TABLE_NAME)
data class RangeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val lat: Double?,
    val lon: Double?,
    val source: String,
    val lastUsedAt: Long?,
    val createdAt: Long,
) {
    companion object {
        const val TABLE_NAME = "ranges"
    }
}
