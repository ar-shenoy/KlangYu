package app.klangyu.feature.library

import app.klangyu.core.database.dao.AlbumDao
import app.klangyu.core.database.dao.ArtistDao
import app.klangyu.core.database.dao.TrackDao
import app.klangyu.core.database.entity.AlbumEntity
import app.klangyu.core.database.entity.ArtistEntity
import app.klangyu.core.database.entity.TrackEntity
import app.klangyu.core.model.Track
import app.klangyu.feature.library.scan.MediaStoreScanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepository @Inject constructor(
    private val trackDao: TrackDao,
    private val albumDao: AlbumDao,
    private val artistDao: ArtistDao,
    private val scanner: MediaStoreScanner,
) {
    val tracks: Flow<List<Track>> = trackDao.observeAll().map { list -> list.map { it.toDomain() } }
    val albums: Flow<List<AlbumEntity>> = albumDao.observeAll()
    val artists: Flow<List<ArtistEntity>> = artistDao.observeAll()
    val favourites: Flow<List<Track>> = trackDao.observeFavourites().map { list -> list.map { it.toDomain() } }
    val recentlyAdded: Flow<List<Track>> = trackDao.observeRecentlyAdded().map { list -> list.map { it.toDomain() } }

    suspend fun scan() = scanner.scan()
    suspend fun search(query: String): List<Track> =
        if (query.isBlank()) emptyList() else trackDao.search(query.trim()).map { it.toDomain() }
    suspend fun getTrack(id: Long): Track? = trackDao.getById(id)?.toDomain()
    suspend fun getTracksByIds(ids: List<Long>): List<Track> = trackDao.getByIds(ids).map { it.toDomain() }
    suspend fun setFavourite(id: Long, fav: Boolean) = trackDao.setFavourite(id, fav)
    suspend fun recordPlay(id: Long) = trackDao.recordPlay(id, System.currentTimeMillis())
    suspend fun trackCount() = trackDao.count()
}

private fun TrackEntity.toDomain(): Track {
    val art = albumId?.let {
        android.content.ContentUris.withAppendedId(
            android.provider.MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI, it,
        ).toString()
    }
    return Track(
        id = id, uri = uri, title = title,
        artist = albumArtist ?: "Unknown Artist",
        album = albumArtist ?: "",
        durationMs = durationMs,
        albumArtUri = art,
        trackNo = trackNo, discNo = discNo, year = year, genre = genre, path = path,
        isFavourite = isFavourite, playCount = playCount,
    )
}
