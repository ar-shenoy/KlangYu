package app.klangyu.audio.analysis

import app.klangyu.audio.analysis.dsp.DspAnalyzer
import app.klangyu.core.database.dao.AnalysisDao
import app.klangyu.core.database.dao.TrackDao
import app.klangyu.core.database.entity.AnalysisResultEntity
import app.klangyu.core.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalysisPipeline @Inject constructor(
    private val analysisDao: AnalysisDao,
    private val trackDao: TrackDao,
) {
    private val analyzer = DspAnalyzer()
    private val _progress = MutableStateFlow(AnalysisProgress(0, 0, false))
    val progress: StateFlow<AnalysisProgress> = _progress.asStateFlow()

    data class AnalysisProgress(val done: Int, val total: Int, val running: Boolean)

    suspend fun analyseLibrary() = withContext(Dispatchers.Default) {
        val entities = trackDao.getAll()
        val already = analysisDao.analysedTrackIds().toSet()
        val pending = entities.filter { it.id !in already }
        _progress.value = AnalysisProgress(0, pending.size, true)
        pending.forEachIndexed { index, entity ->
            val track = Track(entity.id, entity.uri, entity.title, entity.albumArtist ?: "Unknown", "", entity.durationMs)
            analysisDao.upsert(analyzer.analyse(track))
            trackDao.update(entity.copy(analysisState = "DONE", analysisVersion = 1))
            _progress.value = AnalysisProgress(index + 1, pending.size, true)
        }
        _progress.value = AnalysisProgress(pending.size, pending.size, false)
    }

    suspend fun getResult(trackId: Long) = analysisDao.get(trackId)
    suspend fun getAllResults() = analysisDao.getAll()
}
