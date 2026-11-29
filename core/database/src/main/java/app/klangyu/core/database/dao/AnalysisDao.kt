package app.klangyu.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.klangyu.core.database.entity.AnalysisResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalysisDao {
    @Query("SELECT * FROM analysis_result WHERE trackId = :trackId")
    suspend fun get(trackId: Long): AnalysisResultEntity?

    @Query("SELECT * FROM analysis_result")
    suspend fun getAll(): List<AnalysisResultEntity>

    @Query("SELECT * FROM analysis_result")
    fun observeAll(): Flow<List<AnalysisResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(result: AnalysisResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(results: List<AnalysisResultEntity>)

    @Query("SELECT COUNT(*) FROM analysis_result")
    suspend fun count(): Int

    @Query("SELECT trackId FROM analysis_result")
    suspend fun analysedTrackIds(): List<Long>
}
