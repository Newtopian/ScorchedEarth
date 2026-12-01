package dev.daigno.scorched.ui.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.daigno.scorched.data.repository.SeriesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EditSeriesViewModel(
    private val seriesId: String,
    private val seriesRepository: SeriesRepository
) : ViewModel() {
    val detail: StateFlow<SeriesDetailUi?> = seriesRepository.observeSeries(seriesId)
        .map { it?.toDetailUi() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun save(name: String, notes: String, onDone: () -> Unit) {
        viewModelScope.launch {
            seriesRepository.renameSeries(seriesId, name.ifBlank { null }, notes)
            onDone()
        }
    }

    /** Cascades to every member piece - see SeriesRepository.deleteSeries. */
    fun deleteSeries(onDeleted: () -> Unit) {
        viewModelScope.launch {
            seriesRepository.deleteSeries(seriesId)
            onDeleted()
        }
    }
}
