package ir.amiraligrr.salavatcounter.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ir.amiraligrr.salavatcounter.SalavatApplication
import ir.amiraligrr.salavatcounter.core.LocaleController
import ir.amiraligrr.salavatcounter.core.localizedNumber
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? SalavatApplication ?: return Result.success()
        val settings = app.container.preferences.settings.first()
        if (!settings.reminderEnabled) return Result.success()
        if (!app.container.notificationHelper.hasNotificationPermission()) return Result.success()

        val selectedId = settings.selectedDhikrId
        val dhikr = selectedId?.let { app.container.dhikrRepository.getDhikr(it) }
            ?: app.container.dhikrRepository.getDhikr(ir.amiraligrr.salavatcounter.data.local.seed.DefaultDhikrs.SALAWAT_ID)
        val localized = LocaleController.wrap(app)
        val persian = localized.resources.configuration.locales[0].language == "fa"
        val name = dhikr?.localizedName(persian) ?: ""
        app.container.notificationHelper.showDailyReminder(name)
        return Result.success()
    }
}

class ReminderScheduler(private val context: Context) {
    fun schedule(settings: ir.amiraligrr.salavatcounter.core.AppSettings) {
        if (!settings.reminderEnabled) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            return
        }
        val now = ZonedDateTime.now()
        val hour = settings.reminderMinutes / 60
        val minute = settings.reminderMinutes % 60
        var next = now.toLocalDate().atTime(hour, minute).atZone(now.zone)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delay = Duration.between(now, next).toMinutes().coerceAtLeast(1)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun sync(settings: ir.amiraligrr.salavatcounter.core.AppSettings) = schedule(settings)

    companion object {
        private const val WORK_NAME = "daily_dhikr_reminder"
    }
}
