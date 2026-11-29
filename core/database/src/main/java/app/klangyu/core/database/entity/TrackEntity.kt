package app.klangyu.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "track",
    indices = [
        Index("titleSort"),
        Index("artistId"),
        Index("albumId"),
        Index("folderId"),
        Index("dateAdded"),
    ],
)
data class TrackEntity(
    @PrimaryKey val id: Long,
    val uri: String,
    val path: String?,
    val title: String,
    val titleSort: String,
    val artistId: Long?,
    val albumId: Long?,
    val albumArtist: String?,
    val genre: String?,
    val year: Int?,
    val trackNo: Int?,
    val discNo: Int?,
    val durationMs: Long,
    val bitrate: Int?,
    val sampleRate: Int?,
    val format: String?,
    val sizeBytes: Long?,
    val dateAdded: Long,
    val dateModified: Long,
    val folderId: Long?,
    val isHidden: Boolean = false,
    val hasEmbeddedLyrics: Boolean = false,
    val replayGainTrack: Float? = null,
    val replayGainAlbum: Float? = null,
    val playCount: Int = 0,
    val lastPlayedAt: Long? = null,
    val isFavourite: Boolean = false,
    val analysisState: String = "NONE",
    val analysisVersion: Int = 0,
)
