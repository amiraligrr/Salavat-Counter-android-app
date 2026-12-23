package ir.amiraligrr.salavatcounter.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.domain.model.Session
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryFilter(
    val dhikrId: String,
    val arabicName: String,
    val persianName: String,
    val englishName: String,
)

data class HistoryUiState(
    val isLoading: Boolean = true,
    val sessions: List<Session> = emptyList(),
    val filters: List<HistoryFilter> = emptyList(),
    val selectedDhikrId: String? = null,
    val sortNewest: Boolean = true,
) {
    val filteredSessions: List<Session>
        get() {
            val filtered = if (selectedDhikrId == null) {
                sessions
            } else {
                sessions.filter { it.dhikrId == selectedDhikrId }
            }
            return if (sortNewest) {
                filtered.sortedByDescending { it.endedAt }
            } else {
                filtered.sortedBy { it.endedAt }
            }
        }
}

class HistoryViewModel(private val container: AppContainer) : ViewModel() {
    private val selectedFilter = MutableStateFlow<String?>(null)
    private val sortNewest = MutableStateFlow(true)
    private val _events = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<HistoryUiState> = combine(
        container.statisticsRepository.observeSessions(),
        selectedFilter,
        sortNewest,
    ) { sessions, filter, newest ->
        val filters = sessions
            .map {
                HistoryFilter(
                    dhikrId = it.dhikrId,
                    arabicName = it.dhikrArabicName,
                    persianName = it.dhikrPersianName,
                    englishName = it.dhikrEnglishName,
                )
            }
            .distinctBy { it.dhikrId }
            .sortedBy { it.arabicName }
        val validFilter = filter?.takeIf { id -> filters.any { it.dhikrId == id } }
        HistoryUiState(
            isLoading = false,
            sessions = sessions,
            filters = filters,
            selectedDhikrId = validFilter,
            sortNewest = newest,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setFilter(dhikrId: String?) {
        selectedFilter.value = dhikrId
        ArionTelemetry.event(
            "history_filter_changed",
            mapOf("filter" to if (dhikrId == null) "all" else "dhikr"),
        )
    }

    fun toggleSort() {
        sortNewest.value = !sortNewest.value
        ArionTelemetry.event(
            "history_sort_changed",
            mapOf("sort" to if (sortNewest.value) "newest" else "oldest"),
        )
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            runCatching { container.statisticsRepository.deleteSession(sessionId) }
                .onSuccess {
                    ArionTelemetry.event("history_session_deleted")
                    _events.tryEmit(Unit)
                }
                .onFailure { ArionTelemetry.reportError(it, mapOf("operation" to "delete_session")) }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { HistoryViewModel(container) }
        }
    }
}
