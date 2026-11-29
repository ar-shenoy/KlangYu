package app.klangyu.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analysis_result")
data class AnalysisResultEntity(
    @PrimaryKey val trackId: Long,
    val bpm: Float,
    val bpmConfidence: Float,
    val beatGridOffsetMs: Float = 0f,
    val firstDownbeatMs: Float = 0f,
    val keyRoot: Int,
    val mode: String,
    val camelot: String,
    val loudnessLufs: Float,
    val truePeakDb: Float = 0f,
    val energy: Float,
    val brightness: Float = 0.5f,
    val danceability: Float = 0.5f,
    val introEndMs: Long = 0,
    val outroStartMs: Long = 0,
    val source: String = "DSP",
    val computedAt: Long = System.currentTimeMillis(),
)
