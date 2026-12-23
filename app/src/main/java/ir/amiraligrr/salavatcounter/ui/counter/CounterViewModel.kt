package ir.amiraligrr.salavatcounter.ui.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.core.AppSettings
import ir.amiraligrr.salavatcounter.core.isPersianUi
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.domain.model.CounterState
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import ir.amiraligrr.salavatcounter.domain.model.Goal
import ir.amiraligrr.salavatcounter.domain.model.GoalProgress
import ir.amiraligrr.salavatcounter.domain.model.StatisticsSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class CounterMessage {
    NOTHING_TO_UNDO,
    SESSION_SAVED,
}

data class CounterUiState(
    val isLoading: Boolean = true,
    val dhikr: Dhikr? = null,
    val counter: CounterState? = null,
    val todayCountForDhikr: Int = 0,
    val todayTotal: Int = 0,
    val totalForDhikr: Int = 0,
    val streak: Int = 0,
    val overallGoal: GoalProgress? = null,
    val isPremium: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val allGoals: List<Goal> = emptyList(),
) {
    val progress: Float get() = counter?.progress ?: 0f
    val targetReached: Boolean get() = counter?.isTargetReached == true
}

@OptIn(ExperimentalCoroutinesApi::class)
class CounterViewModel(private val container: AppContainer) : ViewModel() {
    private val preferences = container.preferences
    private val writeMutex = Mutex()
    private val localCounter = MutableStateFlow<CounterState?>(null)
    private val today = MutableStateFlow(todayEpochDay())
    private val selectedDhikrId: Flow<String?> = preferences.settings
        .map { it.selectedDhikrId }
        .distinctUntilChanged()

    private val dhikrFlow: Flow<Dhikr?> = selectedDhikrId.flatMapLatest { id ->
        if (id == null) flowOf(null) else container.dhikrRepository.observeDhikr(id)
    }

    private val statistics = container.statisticsRepository.observeStatistics(today)
    private val goals = container.goalRepository.observeGoals()
    private val settings = preferences.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val _messages = MutableSharedFlow<CounterMessage>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    val uiState: StateFlow<CounterUiState> = combine(
        settings,
        dhikrFlow,
        localCounter,
        statistics,
        goals,
    ) { currentSettings, dhikr, counter, stats, allGoals ->
        val overallGoal = allGoals.firstOrNull { it.isOverall && it.enabled }
        CounterUiState(
            isLoading = dhikr == null || counter == null,
            dhikr = dhikr,
            counter = counter,
            todayCountForDhikr = dhikr?.let { stats.todayPerDhikr[it.id] } ?: 0,
            todayTotal = stats.todayTotal,
            totalForDhikr = dhikr?.let { selected ->
                stats.perDhikrTotals.firstOrNull { it.dhikrId == selected.id }?.count ?: 0
            } ?: 0,
            streak = stats.currentStreak,
            overallGoal = overallGoal?.let { GoalProgress(it, stats.todayTotal) },
            isPremium = currentSettings.premium.isActive,
            settings = currentSettings,
            allGoals = allGoals,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CounterUiState())

    init {
        viewModelScope.launch {
            selectedDhikrId.collect { id ->
                if (id == null) return@collect
                val loaded = loadCounter(id)
                localCounter.value = loaded
                publishCounterNotification(force = false)
            }
        }
        viewModelScope.launch {
            settings.collect { value ->
                if (!value.counterNotificationEnabled) {
                    container.notificationHelper.cancelCounterNotification()
                }
            }
        }
    }

    fun refresh() {
        val day = todayEpochDay()
        today.value = day
        viewModelScope.launch {
            val id = preferences.settings.first().selectedDhikrId ?: return@launch
            writeMutex.withLock {
                localCounter.value = loadCounter(id)
            }
            publishCounterNotification(force = true)
        }
    }

    fun increment(mode: String = "circle") {
        val current = localCounter.value ?: return
        val now = System.currentTimeMillis()
        val day = todayEpochDay()
        today.value = day
        val updated = current.copy(
            count = current.count + 1,
            lastUpdatedAt = now,
            lastIncrementEpochDay = day,
            targetReachedAt = current.targetReachedAt,
        )
        localCounter.value = updated
        ArionTelemetry.event(
            "counter_increment",
            mapOf(
                "dhikr_id" to current.dhikrId,
                "count" to updated.count,
                "target" to current.target,
                "mode" to mode,
                "source" to "app",
            ),
        )
        viewModelScope.launch(Dispatchers.IO) {
            writeMutex.withLock {
                val result = container.counterRepository.increment(
                    dhikrId = current.dhikrId,
                    now = now,
                    epochDay = day,
                )
                if (result.justReachedTarget) {
                    ArionTelemetry.event(
                        "counter_target_reached",
                        mapOf(
                            "dhikr_id" to current.dhikrId,
                            "target" to result.target,
                            "count" to result.count,
                            "mode" to mode,
                        ),
                    )
                    val dhikr = uiState.value.dhikr
                    val persian = container.appContextProvider.isPersianUi()
                    container.notificationHelper.showTargetCompleted(
                        localizedDhikrName = dhikr?.localizedName(persian).orEmpty(),
                        targetCount = result.target,
                    )
                }
            }
            publishCounterNotification(force = false)
        }
    }

    fun undo() {
        val current = localCounter.value ?: return
        if (current.count <= 0) {
            _messages.tryEmit(CounterMessage.NOTHING_TO_UNDO)
            return
        }
        val now = System.currentTimeMillis()
        val newCount = (current.count - 1).coerceAtLeast(0)
        localCounter.value = current.copy(
            count = newCount,
            lastUpdatedAt = now,
            targetReachedAt = if (newCount < current.target) null else current.targetReachedAt,
        )
        ArionTelemetry.event(
            "counter_undo",
            mapOf("dhikr_id" to current.dhikrId, "count" to newCount, "target" to current.target),
        )
        viewModelScope.launch(Dispatchers.IO) {
            writeMutex.withLock {
                container.counterRepository.undo(current.dhikrId, now)
            }
            publishCounterNotification(force = true)
        }
    }

    fun resetSession(mode: String = "circle") {
        val current = localCounter.value ?: return
        val now = System.currentTimeMillis()
        val enriched = uiState.value
        val dhikr = enriched.dhikr
        val persian = container.appContextProvider.isPersianUi()
        val completed = current.target > 0 && current.count >= current.target
        val durationMs = (now - current.startedAt).coerceAtLeast(0L).coerceAtMost(86_400_000L)
        localCounter.value = current.copy(
            count = 0,
            startedAt = now,
            lastUpdatedAt = now,
            lastIncrementEpochDay = null,
            targetReachedAt = null,
        )
        ArionTelemetry.event(
            "counter_session_reset",
            mapOf(
                "dhikr_id" to current.dhikrId,
                "count" to current.count,
                "target" to current.target,
                "completed" to completed,
                "mode" to mode,
                "duration_ms" to durationMs,
            ),
        )
        if (current.count > 0) {
            ArionTelemetry.record(
                "counter_session",
                mapOf(
                    "dhikr_id" to current.dhikrId,
                    "dhikr_name" to (dhikr?.localizedName(persian)?.takeIf { it.isNotBlank() } ?: "Dhikr"),
                    "count" to current.count,
                    "target" to current.target.coerceAtLeast(1),
                    "completed" to completed,
                    "mode" to mode,
                    "duration_ms" to durationMs.toInt(),
                    "source" to "app",
                ),
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            writeMutex.withLock {
                container.counterRepository.resetSession(current.dhikrId, now)
            }
            _messages.tryEmit(CounterMessage.SESSION_SAVED)
            publishCounterNotification(force = true)
        }
    }

    fun setTarget(target: Int) {
        val current = localCounter.value ?: return
        val safe = target.coerceIn(1, 1_000_000)
        val now = System.currentTimeMillis()
        localCounter.value = current.copy(target = safe)
        ArionTelemetry.event(
            "target_changed",
            mapOf("dhikr_id" to current.dhikrId, "target" to safe, "source" to "counter"),
        )
        viewModelScope.launch(Dispatchers.IO) {
            writeMutex.withLock {
                container.counterRepository.setTarget(current.dhikrId, safe, now)
            }
            publishCounterNotification(force = true)
        }
    }

    fun onScreenStopped() {
        publishCounterNotification(force = true)
    }

    fun isPersian(): Boolean = container.appContextProvider.isPersianUi()

    private suspend fun loadCounter(dhikrId: String): CounterState? {
        val existing = container.counterRepository.getState(dhikrId)
        if (existing != null) return existing
        container.dhikrRepository.ensureCounter(dhikrId)
        return container.counterRepository.getState(dhikrId)
    }

    private fun publishCounterNotification(force: Boolean) {
        val currentSettings = settings.value
        if (!currentSettings.counterNotificationEnabled) return
        val dhikr = uiState.value.dhikr ?: return
        val counter = localCounter.value ?: return
        container.notificationHelper.showCounterNotification(
            dhikr = dhikr,
            state = counter,
            localizedDhikrName = dhikr.localizedName(container.appContextProvider.isPersianUi()),
            force = force,
        )
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { CounterViewModel(container) }
        }
    }
}
