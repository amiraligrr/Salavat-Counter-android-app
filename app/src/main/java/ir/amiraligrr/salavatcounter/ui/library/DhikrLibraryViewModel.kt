package ir.amiraligrr.salavatcounter.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import ir.amiraligrr.salavatcounter.domain.model.StatisticsSnapshot
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryDhikr(
    val dhikr: Dhikr,
    val todayCount: Int,
    val totalCount: Int,
)

data class LibraryUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val selectedId: String? = null,
    val builtIn: List<LibraryDhikr> = emptyList(),
    val custom: List<LibraryDhikr> = emptyList(),
    val defaultTarget: Int = 33,
) {
    val filteredBuiltIn: List<LibraryDhikr>
        get() = filter(builtIn)
    val filteredCustom: List<LibraryDhikr>
        get() = filter(custom)
    val isEmptySearch: Boolean
        get() = query.isNotBlank() && filteredBuiltIn.isEmpty() && filteredCustom.isEmpty()

    private fun filter(list: List<LibraryDhikr>): List<LibraryDhikr> {
        if (query.isBlank()) return list
        val value = query.trim()
        return list.filter { item ->
            item.dhikr.arabicName.contains(value, ignoreCase = true) ||
                item.dhikr.persianName.contains(value, ignoreCase = true) ||
                item.dhikr.englishName.contains(value, ignoreCase = true)
        }
    }
}

enum class LibraryEvent {
    SAVED,
    DELETED,
    ERROR,
}

class DhikrLibraryViewModel(private val container: AppContainer) : ViewModel() {
    private val query = MutableStateFlow("")
    private val today = todayEpochDay()
    private val selectedId = container.preferences.settings.map { it.selectedDhikrId }
    private val settings = container.preferences.settings
    private val dhikrs = container.dhikrRepository.observeActiveDhikrs()
    private val statistics = container.statisticsRepository.observeStatistics(
        kotlinx.coroutines.flow.flowOf(today),
    )
    private val _events = MutableSharedFlow<LibraryEvent>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<LibraryUiState> = combine(
        dhikrs,
        statistics,
        selectedId,
        query,
        settings,
    ) { list, stats, selected, search, currentSettings ->
        val items = list.map { dhikr ->
            LibraryDhikr(
                dhikr = dhikr,
                todayCount = stats.todayPerDhikr[dhikr.id] ?: 0,
                totalCount = stats.perDhikrTotals.firstOrNull { it.dhikrId == dhikr.id }?.count ?: 0,
            )
        }
        LibraryUiState(
            isLoading = false,
            query = search,
            selectedId = selected,
            builtIn = items.filter { !it.dhikr.isCustom },
            custom = items.filter { it.dhikr.isCustom },
            defaultTarget = currentSettings.defaultTarget,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun select(dhikrId: String) {
        viewModelScope.launch {
            container.dhikrRepository.selectDhikr(dhikrId)
            val item = uiState.value.let { list -> (list.builtIn + list.custom).firstOrNull { it.dhikr.id == dhikrId } }
            ArionTelemetry.event(
                "dhikr_selected",
                mapOf(
                    "dhikr_id" to dhikrId,
                    "is_custom" to (item?.dhikr?.isCustom ?: false),
                    "target" to (item?.dhikr?.defaultTarget ?: 33),
                ),
            )
        }
    }

    fun addDhikr(
        arabicName: String,
        persianName: String,
        englishName: String,
        descriptionFa: String,
        descriptionEn: String,
        target: Int,
    ) {
        viewModelScope.launch {
            runCatching {
                container.dhikrRepository.addCustom(
                    arabicName = arabicName,
                    persianName = persianName,
                    englishName = englishName,
                    descriptionFa = descriptionFa,
                    descriptionEn = descriptionEn,
                    target = target,
                )
            }.onSuccess {
                ArionTelemetry.event(
                    "dhikr_created",
                    mapOf("is_custom" to true, "target" to target, "has_english_name" to englishName.isNotBlank()),
                )
                _events.tryEmit(LibraryEvent.SAVED)
            }.onFailure {
                ArionTelemetry.reportError(it, mapOf("operation" to "create_dhikr"))
                _events.tryEmit(LibraryEvent.ERROR)
            }
        }
    }

    fun updateDhikr(
        id: String,
        arabicName: String,
        persianName: String,
        englishName: String,
        descriptionFa: String,
        descriptionEn: String,
        target: Int,
    ) {
        viewModelScope.launch {
            runCatching {
                container.dhikrRepository.updateCustom(
                    id = id,
                    arabicName = arabicName,
                    persianName = persianName,
                    englishName = englishName,
                    descriptionFa = descriptionFa,
                    descriptionEn = descriptionEn,
                    target = target,
                )
            }.onSuccess {
                ArionTelemetry.event(
                    "dhikr_updated",
                    mapOf("is_custom" to true, "target" to target, "has_english_name" to englishName.isNotBlank()),
                )
                _events.tryEmit(LibraryEvent.SAVED)
            }.onFailure {
                ArionTelemetry.reportError(it, mapOf("operation" to "update_dhikr"))
                _events.tryEmit(LibraryEvent.ERROR)
            }
        }
    }

    fun deleteDhikr(id: String) {
        viewModelScope.launch {
            runCatching { container.dhikrRepository.archiveCustom(id) }
                .onSuccess {
                    ArionTelemetry.event("dhikr_deleted", mapOf("is_custom" to true))
                    _events.tryEmit(LibraryEvent.DELETED)
                }
                .onFailure {
                    ArionTelemetry.reportError(it, mapOf("operation" to "delete_dhikr"))
                    _events.tryEmit(LibraryEvent.ERROR)
                }
        }
    }

    fun statsSnapshot(): StatisticsSnapshot? = null

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { DhikrLibraryViewModel(container) }
        }
    }
}
