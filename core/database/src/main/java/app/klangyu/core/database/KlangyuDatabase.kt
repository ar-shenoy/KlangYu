package app.klangyu.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import app.klangyu.core.database.dao.*
import app.klangyu.core.database.entity.*

@Database(
    entities = [
        TrackEntity::class, AlbumEntity::class, ArtistEntity::class,
        PlaylistEntity::class, PlaylistEntryEntity::class, AnalysisResultEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class KlangyuDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun albumDao(): AlbumDao
    abstract fun artistDao(): ArtistDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun analysisDao(): AnalysisDao
}
