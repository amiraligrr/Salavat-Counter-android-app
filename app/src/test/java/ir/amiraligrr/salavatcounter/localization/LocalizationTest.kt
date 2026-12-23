package ir.amiraligrr.salavatcounter.localization

import android.app.Application
import android.content.res.Configuration
import android.view.View
import android.text.TextUtils
import androidx.test.core.app.ApplicationProvider
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.AppSettings
import ir.amiraligrr.salavatcounter.core.LanguageOption
import ir.amiraligrr.salavatcounter.core.ThemeStyle
import ir.amiraligrr.salavatcounter.core.formatShortDate
import ir.amiraligrr.salavatcounter.core.localizedNumber
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class LocalizationTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun contextFor(tag: String) = app.createConfigurationContext(
        Configuration(app.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(tag))
        },
    )

    @Test
    fun `english and persian resources resolve natively`() {
        val en = contextFor("en")
        val fa = contextFor("fa")
        assertEquals("Settings", en.getString(R.string.nav_settings))
        assertEquals("تنظیمات", fa.getString(R.string.nav_settings))
        assertEquals("Salavat Counter", en.getString(R.string.app_name))
        assertEquals("صلوات‌شمار", fa.getString(R.string.app_name))
    }

    @Test
    fun `fresh installs default to persian`() {
        assertEquals(LanguageOption.PERSIAN, AppSettings().language)
    }

    @Test
    fun `fresh installs use lucky glass theme`() {
        assertEquals(ThemeStyle.LUCKY_GLASS, AppSettings().themeStyle)
    }

    @Test
    fun `arion attribution wording is exact and untranslated`() {
        assertEquals("Powered by ARION", app.getString(R.string.arion_powered_by))
        val fa = contextFor("fa")
        assertEquals("Powered by ARION", fa.getString(R.string.arion_powered_by))
        assertEquals(
            "ARION (Amiraligrr Resource & Intelligence Operations Network)",
            app.getString(R.string.arion_acronym),
        )
    }

    @Test
    fun `persian locale is right-to-left and english is left-to-right`() {
        assertEquals(View.LAYOUT_DIRECTION_RTL, TextUtils.getLayoutDirectionFromLocale(Locale.forLanguageTag("fa-IR")))
        assertEquals(View.LAYOUT_DIRECTION_LTR, TextUtils.getLayoutDirectionFromLocale(Locale.ENGLISH))
    }

    @Test
    fun `critical screens are not left in english in the persian build`() {
        val en = contextFor("en")
        val fa = contextFor("fa")
        listOf(
            R.string.nav_counter,
            R.string.nav_statistics,
            R.string.nav_settings,
            R.string.counter_undo,
            R.string.counter_reset,
            R.string.library_title,
            R.string.statistics_title,
            R.string.history_title,
            R.string.goals_title,
            R.string.settings_title,
            R.string.premium_title,
            R.string.premium_cta,
            R.string.about_tagline_prefix,
            R.string.onboarding_page_one_body,
            R.string.legal_privacy_body,
            R.string.notification_reminder_title,
            R.string.widget_description,
            R.string.error_generic,
        ).forEach { id ->
            val english = en.getString(id)
            val persian = fa.getString(id)
            if (english.any { it in 'A'..'Z' || it in 'a'..'z' }) {
                assertNotEquals(
                    "Persian translation missing for resource ${en.resources.getResourceEntryName(id)}",
                    english,
                    persian,
                )
            }
        }
    }

    @Test
    fun `persian numbers and jalali dates use native presentation`() {
        val fa = contextFor("fa")
        assertEquals("۱۲۳", fa.localizedNumber(123))
        val epoch = LocalDate.of(2024, 3, 20).toEpochDay()
        assertEquals("۱ فروردین", fa.formatShortDate(epoch))
    }
}
