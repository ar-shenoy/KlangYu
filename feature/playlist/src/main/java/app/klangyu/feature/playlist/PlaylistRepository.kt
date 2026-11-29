package app.klangyu.feature.playlist

import app.klangyu.core.database.dao.PlaylistDao
import app.klangyu.core.database.dao.TrackDao
import app.klangyu.core.database.entity.PlaylistEntity
import app.klangyu.core.database.entity.PlaylistEntryEntity
import app.klangyu.core.model.Track
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val trackDao: TrackDao,
) {
    val playlists: Flow<List<PlaylistEntity>> = playlistDao.observeAll()

    suspend fun create(name: String, trackIds: List<Long> = emptyList()): Long {
        val now = System.currentTimeMillis()
        val id = playlistDao.insert(PlaylistEntity(name = name, createdAt = now, updatedAt = now))
        if (trackIds.isNotEmpty()) {
            playlistDao.insertEntries(trackIds.mapIndexed { i, tid ->
                PlaylistEntryEntity(playlistId = id, trackId = tid, position = i, addedAt = now)
            })
        }
        return id
    }

    suspend fun rename(id: Long, name: String) {
        playlistDao.getById(id)?.let { playlistDao.update(it.copy(name = name, updatedAt = System.currentTimeMillis())) }
    }

    suspend fun delete(id: Long) {
        playlistDao.clearEntries(id)
        playlistDao.delete(id)
    }

    suspend fun getTracks(playlistId: Long): List<Track> {
        val entries = playlistDao.getEntries(playlistId)
        val tracks = trackDao.getByIds(entries.map { it.trackId }).associateBy { it.id }
        return entries.mapNotNull { e ->
            tracks[e.trackId]?.let {
                Track(it.id, it.uri, it.title, it.albumArtist ?: "Unknown", "", it.durationMs, isFavourite = it.isFavourite, playCount = it.playCount)
            }
        }
    }

    suspend fun setTracks(playlistId: Long, trackIds: List<Long>) {
        playlistDao.clearEntries(playlistId)
        val now = System.currentTimeMillis()
        playlistDao.insertEntries(trackIds.mapIndexed { i, tid ->
            PlaylistEntryEntity(playlistId = playlistId, trackId = tid, position = i, addedAt = now)
        })
        playlistDao.getById(playlistId)?.let { playlistDao.update(it.copy(updatedAt = now)) }
    }
}
