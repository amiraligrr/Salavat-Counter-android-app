package ir.amiraligrr.salavatcounter.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import ir.amiraligrr.salavatcounter.domain.model.Goal
import ir.amiraligrr.salavatcounter.domain.model.GoalProgress
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DhikrGoalUi(
    val dhikr: Dhikr,
    val goal: Goal?,
    val todayCount: Int,
)

data class GoalsUiState(
    val isLoading: Boolean = true,
    val overallGoal: Goal? = null,
    val overallProgress: GoalProgress? = null,
    val perDhikr: List<DhikrGoalUi> = emptyList(),
    val todayTotal: Int = 0,
    val streak: Int = 0,
    val reminderEnabled: Boolean = false,
    val reminderMinutes: Int = 20 * 60,
)

class GoalsViewModel(private val container: AppContainer) : ViewModel() {
    private val today = MutableStateFlow(todayEpochDay())
    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
    val saved = _saved.asSharedFlow()

    val uiState: StateFlow<GoalsUiState> = combine(
        container.goalRepository.observeGoals(),
        container.statisticsRepository.observeStatistics(today),
        container.dhikrRepository.observeActiveDhikrs(),
        container.preferences.settings,
    ) { goals, stats, dhikrs, settings ->
        val overall = goals.firstOrNull { it.isOverall }
        val goalsByDhikr = goals.filter { it.dhikrId != null }.associateBy { it.dhikrId }
        GoalsUiState(
            isLoading = false,
            overallGoal = overall,
            overallProgress = overall?.let {
                GoalProgress(it, stats.todayTotal, dhikrName = null)
            },
            perDhikr = dhikrs.map { dhikr ->
                DhikrGoalUi(
                    dhikr = dhikr,
                    goal = goalsByDhikr[dhikr.id],
                    todayCount = stats.todayPerDhikr[dhikr.id] ?: 0,
                )
            },
            todayTotal = stats.todayTotal,
            streak = stats.currentStreak,
            reminderEnabled = settings.reminderEnabled,
            reminderMinutes = settings.reminderMinutes,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())

    fun refreshDay() {
        today.value = todayEpochDay()
    }

    fun setOverallGoal(target: Int, enabled: Boolean) {
        viewModelScope.launch {
            container.goalRepository.setOverallGoal(target, enabled)
            ArionTelemetry.event(
                "goal_updated",
                mapOf("scope" to "overall", "target" to target, "enabled" to enabled),
            )
            _saved.tryEmit(Unit)
        }
    }

    fun setOverallEnabled(enabled: Boolean) {
        val goal = uiState.value.overallGoal
        setOverallGoal(goal?.target ?: 100, enabled)
    }

    fun setDhikrGoal(dhikr: Dhikr, target: Int, enabled: Boolean) {
        viewModelScope.launch {
            container.goalRepository.setDhikrGoal(dhikr.id, target, enabled)
            ArionTelemetry.event(
                "goal_updated",
                mapOf(
                    "scope" to "dhikr",
                    "dhikr_id" to dhikr.id,
                    "target" to target,
                    "enabled" to enabled,
                ),
            )
            _saved.tryEmit(Unit)
        }
    }

    fun setDhikrEnabled(dhikr: Dhikr, target: Int, enabled: Boolean) {
        setDhikrGoal(dhikr, target, enabled)
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.preferences.setReminder(enabled)
            ArionTelemetry.event("daily_reminder_changed", mapOf("enabled" to enabled))
        }
    }

    fun setReminderTime(minutes: Int) {
        viewModelScope.launch {
            container.preferences.setReminderMinutes(minutes)
            ArionTelemetry.event("daily_reminder_time_changed", mapOf("minutes" to minutes))
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { GoalsViewModel(container) }
        }
    }
}
