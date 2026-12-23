package ir.amiraligrr.salavatcounter.core

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class LanguageOption(val tag: String?) {
    SYSTEM(null),
    PERSIAN("fa"),
    ENGLISH("en"),
}

enum class CounterStyle { CIRCLE, TASBIH }

enum class ThemeStyle { LUCKY_GLASS, CLASSIC, ROYAL_GOLD }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val themeStyle: ThemeStyle = ThemeStyle.LUCKY_GLASS,
    val royalPreviewUntil: Long = 0L,
    val language: LanguageOption = LanguageOption.PERSIAN,
    val soundEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val counterStyle: CounterStyle = CounterStyle.CIRCLE,
    val counterNotificationEnabled: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderMinutes: Int = 20 * 60,
    val onboardingCompleted: Boolean = false,
    val selectedDhikrId: String? = null,
    val defaultTarget: Int = 33,
    val premium: PremiumEntitlement = PremiumEntitlement(),
)

data class PremiumEntitlement(
    val isActive: Boolean = false,
    val store: String? = null,
    val verifiedAt: Long = 0L,
    val purchaseToken: String? = null,
    val expiresAt: Long = 0L,
) {
    fun isActiveAt(now: Long): Boolean =
        isActive && (expiresAt == 0L || expiresAt > now)
}
