package app.klangyu.feature.smart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.klangyu.audio.analysis.AnalysisPipeline
import app.klangyu.audio.engine.PlayerController
import app.klangyu.core.database.dao.AnalysisDao
import app.klangyu.core.model.Track
import app.klangyu.feature.smart.queue.SmartQueueBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SmartViewModel @Inject constructor(
    private val analysisPipeline: AnalysisPipeline,
    private val analysisDao: AnalysisDao,
    private val playerController: PlayerController,
) : ViewModel() {
    private val builder = SmartQueueBuilder()
    val analysisProgress = analysisPipeline.progress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalysisPipeline.AnalysisProgress(0, 0, false))

    fun runAnalysis() { viewModelScope.launch { analysisPipeline.analyseLibrary() } }

    fun startSmartQueue(seed: Track, library: List<Track>, mode: SmartQueueBuilder.Mode = SmartQueueBuilder.Mode.SIMILAR) {
        viewModelScope.launch {
            val results = analysisDao.getAll().associateBy { it.trackId }
            val queue = builder.build(seed, results[seed.id], library.map { it to results[it.id] }, mode, 30)
            playerController.setLibrary(queue)
            playerController.setQueue(queue.map { it.id }, 0)
            playerController.play()
        }
    }
}
