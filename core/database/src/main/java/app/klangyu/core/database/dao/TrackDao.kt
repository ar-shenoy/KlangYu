package app.klangyu.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import app.klangyu.core.database.entity.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT * FROM track WHERE isHidden = 0 ORDER BY titleSort COLLATE NOCASE")
    fun observeAll(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM track WHERE isHidden = 0 ORDER BY titleSort COLLATE NOCASE")
    suspend fun getAll(): List<TrackEntity>

    @Query("SELECT * FROM track WHERE id = :id")
    suspend fun getById(id: Long): TrackEntity?

    @Query("SELECT * FROM track WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<TrackEntity>

    @Query("""
        SELECT * FROM track
        WHERE isHidden = 0 AND (
            title LIKE '%' || :q || '%' COLLATE NOCASE
            OR albumArtist LIKE '%' || :q || '%' COLLATE NOCASE
            OR genre LIKE '%' || :q || '%' COLLATE NOCASE
        )
        ORDER BY titleSort COLLATE NOCASE
        LIMIT 200
        """)
    suspend fun search(q: String): List<TrackEntity>

    @Query("SELECT * FROM track WHERE isFavourite = 1 AND isHidden = 0 ORDER BY titleSort COLLATE NOCASE")
    fun observeFavourites(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM track WHERE isHidden = 0 ORDER BY dateAdded DESC LIMIT :limit")
    fun observeRecentlyAdded(limit: Int = 50): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tracks: List<TrackEntity>)

    @Update
    suspend fun update(track: TrackEntity)

    @Query("UPDATE track SET isFavourite = :fav WHERE id = :id")
    suspend fun setFavourite(id: Long, fav: Boolean)

    @Query("UPDATE track SET playCount = playCount + 1, lastPlayedAt = :at WHERE id = :id")
    suspend fun recordPlay(id: Long, at: Long)

    @Query("SELECT COUNT(*) FROM track WHERE isHidden = 0")
    suspend fun count(): Int

    @Query("DELETE FROM track WHERE id NOT IN (:keepIds)")
    suspend fun deleteMissing(keepIds: List<Long>)
}
