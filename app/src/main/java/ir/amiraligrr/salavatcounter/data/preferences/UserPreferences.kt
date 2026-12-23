package ir.amiraligrr.salavatcounter.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.amiraligrr.salavatcounter.core.AppSettings
import ir.amiraligrr.salavatcounter.core.CounterStyle
import ir.amiraligrr.salavatcounter.core.LanguageOption
import ir.amiraligrr.salavatcounter.core.PremiumEntitlement
import ir.amiraligrr.salavatcounter.core.ThemeMode
import ir.amiraligrr.salavatcounter.core.ThemeStyle
import ir.amiraligrr.salavatcounter.domain.billing.EntitlementStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class UserPreferences(
    private val dataStore: DataStore<Preferences>,
) : EntitlementStore {
    constructor(context: Context) : this(context.applicationContext.userDataStore)

    private object Keys {
        val theme = stringPreferencesKey("theme")
        val themeStyle = stringPreferencesKey("theme_style")
        val language = stringPreferencesKey("language")
        val sound = booleanPreferencesKey("sound")
        val haptics = booleanPreferencesKey("haptics")
        val animations = booleanPreferencesKey("animations")
        val counterStyle = stringPreferencesKey("counter_style")
        val counterNotification = booleanPreferencesKey("counter_notification")
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderMinutes = intPreferencesKey("reminder_minutes")
        val onboarding = booleanPreferencesKey("onboarding_completed")
        val selectedDhikr = stringPreferencesKey("selected_dhikr")
        val defaultTarget = intPreferencesKey("default_target")
        val royalPreviewUntil = longPreferencesKey("royal_preview_until")
        val premium = booleanPreferencesKey("premium_active")
        val premiumStore = stringPreferencesKey("premium_store")
        val premiumVerifiedAt = longPreferencesKey("premium_verified_at")
        val premiumToken = stringPreferencesKey("premium_token")
        val premiumExpiresAt = longPreferencesKey("premium_expires_at")
    }

    val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences.toSettings() }
        .distinctUntilChanged()

    override val entitlement: Flow<PremiumEntitlement> = settings.map { it.premium }

    suspend fun setTheme(mode: ThemeMode) = edit { it[Keys.theme] = mode.name }

    suspend fun setThemeStyle(style: ThemeStyle) = edit { it[Keys.themeStyle] = style.name }

    suspend fun setLanguage(language: LanguageOption) = edit { it[Keys.language] = language.name }

    suspend fun setSound(enabled: Boolean) = edit { it[Keys.sound] = enabled }

    suspend fun setHaptics(enabled: Boolean) = edit { it[Keys.haptics] = enabled }

    suspend fun setAnimations(enabled: Boolean) = edit { it[Keys.animations] = enabled }

    suspend fun setCounterStyle(style: CounterStyle) = edit { it[Keys.counterStyle] = style.name }

    suspend fun setCounterNotification(enabled: Boolean) = edit { it[Keys.counterNotification] = enabled }

    suspend fun setReminder(enabled: Boolean) = edit { it[Keys.reminderEnabled] = enabled }

    suspend fun setReminderMinutes(minutes: Int) =
        edit { it[Keys.reminderMinutes] = minutes.coerceIn(0, 24 * 60 - 1) }

    suspend fun setOnboardingCompleted() = edit { it[Keys.onboarding] = true }

    suspend fun completeOnboarding(language: LanguageOption, theme: ThemeMode) = edit {
        it[Keys.onboarding] = true
        it[Keys.language] = language.name
        it[Keys.theme] = theme.name
    }

    suspend fun setSelectedDhikr(id: String) = edit { it[Keys.selectedDhikr] = id }

    suspend fun setDefaultTarget(target: Int) = edit { it[Keys.defaultTarget] = target }

    suspend fun setRoyalPreviewUntil(timestamp: Long) = edit { it[Keys.royalPreviewUntil] = timestamp }

    suspend fun setPremium(entitlement: PremiumEntitlement) = edit {
        it[Keys.premium] = entitlement.isActive
        it[Keys.premiumStore] = entitlement.store.orEmpty()
        it[Keys.premiumVerifiedAt] = entitlement.verifiedAt
        it[Keys.premiumToken] = entitlement.purchaseToken.orEmpty()
        it[Keys.premiumExpiresAt] = entitlement.expiresAt
    }

    override suspend fun save(entitlement: PremiumEntitlement) = setPremium(entitlement)

    override suspend fun clear() = clearPremium()

    suspend fun clearPremium() = edit {
        it[Keys.premium] = false
        it.remove(Keys.premiumStore)
        it.remove(Keys.premiumVerifiedAt)
        it.remove(Keys.premiumToken)
        it.remove(Keys.premiumExpiresAt)
    }

    suspend fun restoreSettings(settings: AppSettings) = edit { preferences ->
        preferences[Keys.theme] = settings.themeMode.name
        preferences[Keys.themeStyle] = settings.themeStyle.name
        preferences[Keys.language] = settings.language.name
        preferences[Keys.sound] = settings.soundEnabled
        preferences[Keys.haptics] = settings.hapticsEnabled
        preferences[Keys.animations] = settings.animationsEnabled
        preferences[Keys.counterStyle] = settings.counterStyle.name
        preferences[Keys.counterNotification] = settings.counterNotificationEnabled
        preferences[Keys.reminderEnabled] = settings.reminderEnabled
        preferences[Keys.reminderMinutes] = settings.reminderMinutes
        preferences[Keys.defaultTarget] = settings.defaultTarget
        preferences[Keys.royalPreviewUntil] = 0L
        settings.selectedDhikrId?.let { preferences[Keys.selectedDhikr] = it }
        // Premium entitlement is intentionally not restored from user-generated files.
    }

    private suspend fun edit(block: (MutablePreferences) -> Unit) {
        dataStore.edit(block)
    }

    private fun Preferences.toSettings(): AppSettings {
        val storedLanguage = this[Keys.language]
        val storedTheme = this[Keys.theme]
        return AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(storedTheme ?: "") }.getOrDefault(ThemeMode.DARK),
            themeStyle = runCatching { ThemeStyle.valueOf(this[Keys.themeStyle] ?: "") }
                .getOrDefault(ThemeStyle.LUCKY_GLASS),
            language = runCatching { LanguageOption.valueOf(storedLanguage ?: "") }
                .getOrDefault(LanguageOption.PERSIAN),
            soundEnabled = this[Keys.sound] ?: false,
            hapticsEnabled = this[Keys.haptics] ?: true,
            animationsEnabled = this[Keys.animations] ?: true,
            counterStyle = runCatching { CounterStyle.valueOf(this[Keys.counterStyle] ?: "") }
                .getOrDefault(CounterStyle.CIRCLE),
            counterNotificationEnabled = this[Keys.counterNotification] ?: false,
            reminderEnabled = this[Keys.reminderEnabled] ?: false,
            reminderMinutes = (this[Keys.reminderMinutes] ?: (20 * 60)).coerceIn(0, 24 * 60 - 1),
            onboardingCompleted = this[Keys.onboarding] ?: false,
            selectedDhikrId = this[Keys.selectedDhikr],
            defaultTarget = (this[Keys.defaultTarget] ?: 33).coerceIn(1, 1_000_000),
            royalPreviewUntil = this[Keys.royalPreviewUntil] ?: 0L,
            premium = PremiumEntitlement(
                isActive = this[Keys.premium] ?: false,
                store = this[Keys.premiumStore]?.takeIf { it.isNotBlank() },
                verifiedAt = this[Keys.premiumVerifiedAt] ?: 0L,
                purchaseToken = this[Keys.premiumToken]?.takeIf { it.isNotBlank() },
                expiresAt = this[Keys.premiumExpiresAt] ?: 0L,
            ),
        )
    }
}
