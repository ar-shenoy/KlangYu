package app.klangyu.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "album")
data class AlbumEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val albumArtist: String?,
    val year: Int?,
    val trackCount: Int = 0,
    val artUri: String? = null,
    val dominantColor: Int? = null,
)
