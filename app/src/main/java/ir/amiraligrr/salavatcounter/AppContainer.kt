package ir.amiraligrr.salavatcounter

import android.content.Context
import ir.amiraligrr.salavatcounter.data.ads.AdManager
import ir.amiraligrr.salavatcounter.data.ads.TapsellBannerAdProvider
import ir.amiraligrr.salavatcounter.data.ads.TapsellRewardedAdProvider
import ir.amiraligrr.salavatcounter.data.arion.ArionAccountRepository
import ir.amiraligrr.salavatcounter.data.billing.BillingProviderFactory
import ir.amiraligrr.salavatcounter.data.local.AppDatabase
import ir.amiraligrr.salavatcounter.data.preferences.UserPreferences
import ir.amiraligrr.salavatcounter.data.repository.BackupRepository
import ir.amiraligrr.salavatcounter.data.repository.CounterRepository
import ir.amiraligrr.salavatcounter.data.repository.DhikrRepository
import ir.amiraligrr.salavatcounter.data.repository.GoalRepository
import ir.amiraligrr.salavatcounter.data.repository.PremiumRepository
import ir.amiraligrr.salavatcounter.data.repository.StatisticsRepository
import ir.amiraligrr.salavatcounter.notifications.NotificationHelper
import ir.amiraligrr.salavatcounter.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase = AppDatabase.getInstance(appContext)
    val preferences = UserPreferences(appContext)

    val dhikrRepository = DhikrRepository(database, preferences)
    val counterRepository = CounterRepository(database)
    val statisticsRepository = StatisticsRepository(database)
    val goalRepository = GoalRepository(database)
    val backupRepository = BackupRepository(database, preferences)
    val accountRepository = ArionAccountRepository()
    val premiumRepository = PremiumRepository(
        billingProvider = BillingProviderFactory.create(appContext),
        entitlementStore = preferences,
    )

    val notificationHelper = NotificationHelper(appContext)
    val reminderScheduler = ReminderScheduler(appContext)

    val adManager = AdManager(
        bannerProvider = TapsellBannerAdProvider(),
        rewardedProvider = TapsellRewardedAdProvider(),
    )

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val appContextProvider: Context get() = appContext

    fun bootstrap() {
        notificationHelper.createChannels()
        applicationScope.launch {
            runCatching {
                dhikrRepository.ensureSeedData()
                goalRepository.ensureDefaultGoal()
                dhikrRepository.ensureValidSelection()
            }
        }
        applicationScope.launch {
            var lastReminderConfig: Pair<Boolean, Int>? = null
            preferences.settings.collect { settings ->
                val config = settings.reminderEnabled to settings.reminderMinutes
                if (config != lastReminderConfig) {
                    lastReminderConfig = config
                    reminderScheduler.schedule(settings)
                }
            }
        }
    }
}
