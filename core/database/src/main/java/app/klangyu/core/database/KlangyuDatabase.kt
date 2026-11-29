package app.klangyu.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import app.klangyu.core.database.dao.AlbumDao
import app.klangyu.core.database.dao.ArtistDao
import app.klangyu.core.database.dao.PlaylistDao
import app.klangyu.core.database.dao.TrackDao
import app.klangyu.core.database.entity.AlbumEntity
import app.klangyu.core.database.entity.ArtistEntity
import app.klangyu.core.database.entity.PlaylistEntity
import app.klangyu.core.database.entity.PlaylistEntryEntity
import app.klangyu.core.database.entity.TrackEntity

@Database(
    entities = [
        TrackEntity::class,
        AlbumEntity::class,
        ArtistEntity::class,
        PlaylistEntity::class,
        PlaylistEntryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class KlangyuDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun albumDao(): AlbumDao
    abstract fun artistDao(): ArtistDao
    abstract fun playlistDao(): PlaylistDao
}
