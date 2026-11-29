package app.klangyu.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "artist")
data class ArtistEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val nameSort: String,
    val trackCount: Int = 0,
)
