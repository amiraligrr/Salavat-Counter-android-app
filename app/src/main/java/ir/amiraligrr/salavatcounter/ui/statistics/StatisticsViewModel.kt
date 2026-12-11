package ir.amiraligrr.salavatcounter.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import ir.amiraligrr.salavatcounter.domain.model.GoalProgress
import ir.amiraligrr.salavatcounter.domain.model.StatisticsSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatisticsUiState(
    val isLoading: Boolean = true,
    val snapshot: StatisticsSnapshot? = null,
    val overallGoal: GoalProgress? = null,
)

class StatisticsViewModel(private val container: AppContainer) : ViewModel() {
    private val today = MutableStateFlow(todayEpochDay())
    private val snapshot = container.statisticsRepository.observeStatistics(today)
    private val goals = container.goalRepository.observeGoals()

    val uiState: StateFlow<StatisticsUiState> = combine(snapshot, goals) { stats, goalList ->
        val goal = goalList.firstOrNull { it.isOverall && it.enabled }
        StatisticsUiState(
            isLoading = false,
            snapshot = stats,
            overallGoal = goal?.let { GoalProgress(it, stats.todayTotal) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsUiState())

    fun refreshDay() {
        today.value = todayEpochDay()
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { StatisticsViewModel(container) }
        }
    }
}
