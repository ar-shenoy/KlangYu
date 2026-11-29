package app.klangyu.feature.library.scan

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import app.klangyu.core.database.dao.AlbumDao
import app.klangyu.core.database.dao.ArtistDao
import app.klangyu.core.database.dao.TrackDao
import app.klangyu.core.database.entity.AlbumEntity
import app.klangyu.core.database.entity.ArtistEntity
import app.klangyu.core.database.entity.TrackEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaStoreScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val trackDao: TrackDao,
    private val albumDao: AlbumDao,
    private val artistDao: ArtistDao,
) {
    data class ScanResult(
        val trackCount: Int,
        val albumCount: Int,
        val artistCount: Int,
        val durationMs: Long,
    )

    suspend fun scan(): ScanResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        val tracks = mutableListOf<TrackEntity>()
        val albums = mutableMapOf<Long, AlbumEntity>()
        val artists = mutableMapOf<Long, ArtistEntity>()

        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ARTIST_ID,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.ALBUM_ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.GENRE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.BITRATE,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?"
        val selectionArgs = arrayOf("30000")

        context.contentResolver.query(
            collection, projection, selection, selectionArgs,
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC",
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val artistIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val albumArtistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ARTIST)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val trackCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val genreCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.GENRE)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val dateModCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val bitrateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.BITRATE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)?.ifBlank { "Unknown" } ?: "Unknown"
                val artistName = cursor.getString(artistCol)?.ifBlank { "Unknown Artist" } ?: "Unknown Artist"
                val artistId = cursor.getLong(artistIdCol).takeIf { it > 0 }
                val albumTitle = cursor.getString(albumCol)?.ifBlank { "Unknown Album" } ?: "Unknown Album"
                val albumId = cursor.getLong(albumIdCol).takeIf { it > 0 }
                val albumArtist = cursor.getString(albumArtistCol)
                val duration = cursor.getLong(durationCol)
                val year = cursor.getInt(yearCol).takeIf { it > 0 }
                val trackNo = cursor.getInt(trackCol).takeIf { it > 0 }
                val genre = cursor.getString(genreCol)
                val dateAdded = cursor.getLong(dateAddedCol) * 1000
                val dateMod = cursor.getLong(dateModCol) * 1000
                val size = cursor.getLong(sizeCol)
                val mime = cursor.getString(mimeCol)
                val path = cursor.getString(dataCol)
                val bitrate = cursor.getInt(bitrateCol).takeIf { it > 0 }
                val contentUri = ContentUris.withAppendedId(collection, id).toString()

                tracks += TrackEntity(
                    id = id, uri = contentUri, path = path, title = title,
                    titleSort = title.removePrefix("The ").removePrefix("A ").removePrefix("An "),
                    artistId = artistId, albumId = albumId,
                    albumArtist = albumArtist ?: artistName, genre = genre, year = year,
                    trackNo = trackNo, discNo = null, durationMs = duration,
                    bitrate = bitrate, sampleRate = null, format = mime, sizeBytes = size,
                    dateAdded = dateAdded, dateModified = dateMod, folderId = null,
                )

                if (albumId != null) {
                    albums.getOrPut(albumId) {
                        AlbumEntity(
                            id = albumId, title = albumTitle,
                            albumArtist = albumArtist ?: artistName, year = year, trackCount = 0,
                            artUri = ContentUris.withAppendedId(
                                MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI, albumId,
                            ).toString(),
                        )
                    }
                }
                if (artistId != null) {
                    artists.getOrPut(artistId) {
                        ArtistEntity(id = artistId, name = artistName, nameSort = artistName.removePrefix("The "), trackCount = 0)
                    }
                }
            }
        }

        val albumCounts = tracks.groupingBy { it.albumId }.eachCount()
        val artistCounts = tracks.groupingBy { it.artistId }.eachCount()
        val finalAlbums = albums.map { (id, a) -> a.copy(trackCount = albumCounts[id] ?: 0) }
        val finalArtists = artists.map { (id, a) -> a.copy(trackCount = artistCounts[id] ?: 0) }

        trackDao.upsertAll(tracks)
        albumDao.upsertAll(finalAlbums)
        artistDao.upsertAll(finalArtists)
        if (tracks.isNotEmpty()) trackDao.deleteMissing(tracks.map { it.id })

        ScanResult(tracks.size, finalAlbums.size, finalArtists.size, System.currentTimeMillis() - start)
    }
}
