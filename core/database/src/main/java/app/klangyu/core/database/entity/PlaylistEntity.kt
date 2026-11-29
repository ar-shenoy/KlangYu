package app.klangyu.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlist")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isSmart: Boolean = false,
)

@Entity(
    tableName = "playlist_entry",
    primaryKeys = ["playlistId", "position"],
)
data class PlaylistEntryEntity(
    val id: Long = 0,
    val playlistId: Long,
    val trackId: Long,
    val position: Int,
    val addedAt: Long,
)
