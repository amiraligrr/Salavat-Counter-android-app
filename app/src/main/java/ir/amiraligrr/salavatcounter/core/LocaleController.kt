package ir.amiraligrr.salavatcounter.core

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Small, deterministic app-language layer.
 *
 * The selected language is mirrored into a tiny SharedPreferences file so it can be applied
 * synchronously while the Activity/Application base context is being attached. Datastore remains
 * the settings source of truth; the Activity observes it and reconciles once per change.
 *
 * We deliberately do not call AppCompatDelegate.setApplicationLocales: on some Android 13+
 * devices/locale combinations it can relaunch the Activity repeatedly while the platform and
 * AppCompat disagree about the current override configuration. Attaching a wrapped Context is
 * predictable across API 26–36 and applies the correct RTL direction before the first frame.
 */
object LocaleController {
    private const val PREFERENCES = "app_locale"
    private const val KEY_LANGUAGE = "language"

    fun wrap(base: Context): Context {
        val tag = base.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
            ?: return base
        val locale = Locale.forLanguageTag(tag)
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return base.createConfigurationContext(configuration)
    }

    /**
     * Called by the foreground Activity after the persisted data setting has loaded. If the app
     * language changed, writes the mirror and performs exactly one Activity recreation.
     */
    fun sync(activity: Activity, language: LanguageOption) {
        val preferences = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val stored = preferences.getString(KEY_LANGUAGE, null)
        val desired = language.tag
        if (stored == desired) return

        val editor = preferences.edit()
        if (desired == null) editor.remove(KEY_LANGUAGE) else editor.putString(KEY_LANGUAGE, desired)
        // commit so that the recreated Activity sees the new value immediately.
        editor.commit()
        activity.recreate()
    }

    fun localizedContext(base: Context, language: LanguageOption): Context {
        val tag = language.tag ?: return base
        val locale = Locale.forLanguageTag(tag)
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return base.createConfigurationContext(configuration)
    }
}
