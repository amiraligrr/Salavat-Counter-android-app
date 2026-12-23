package ir.amiraligrr.salavatcounter.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ir.amiraligrr.salavatcounter.MainActivity
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.SalavatApplication
import ir.amiraligrr.salavatcounter.core.ThemeMode
import ir.amiraligrr.salavatcounter.core.ThemeStyle
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import ir.amiraligrr.salavatcounter.data.local.seed.DefaultDhikrs
import ir.amiraligrr.salavatcounter.domain.model.CounterState
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import kotlinx.coroutines.flow.first

class CounterWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as SalavatApplication
        val settings = app.container.preferences.settings.first()
        val selectedId = settings.selectedDhikrId ?: DefaultDhikrs.SALAWAT_ID
        val dhikr = app.container.dhikrRepository.getDhikr(selectedId)
            ?: app.container.dhikrRepository.getDhikr(DefaultDhikrs.SALAWAT_ID)
        val state = app.container.counterRepository.getState(selectedId)
        val persian = context.resources.configuration.locales[0].language == "fa"
        val todayTotal = runCatching {
            app.container.counterRepository.totalForDay(todayEpochDay())
        }.getOrDefault(0)

        val systemDark = (context.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val dark = when (settings.themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        val now = System.currentTimeMillis()
        val royalActive = settings.premium.isActiveAt(now) || settings.royalPreviewUntil > now
        val themeStyle = if (settings.themeStyle == ThemeStyle.ROYAL_GOLD && !royalActive) {
            ThemeStyle.LUCKY_GLASS
        } else {
            settings.themeStyle
        }
        provideContent {
            WidgetContent(
                dhikr = dhikr,
                state = state,
                todayTotal = todayTotal,
                persian = persian,
                dark = dark,
                themeStyle = themeStyle,
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun WidgetContent(
    dhikr: Dhikr?,
    state: CounterState?,
    todayTotal: Int,
    persian: Boolean,
    dark: Boolean,
    themeStyle: ThemeStyle,
) {
    val context = LocalContext.current
    val lucky = themeStyle == ThemeStyle.LUCKY_GLASS
    val background = when {
        lucky && dark -> Color(0xFF111424)
        lucky -> Color(0xFFF0F2FA)
        dark -> Color(0xFF0B241A)
        else -> Color(0xFF075B3D)
    }
    val gold = when {
        lucky && dark -> Color(0xFFA855F7)
        lucky -> Color(0xFF8B5CF6)
        else -> Color(0xFFD9AC52)
    }
    val ivory = when {
        lucky && dark -> Color(0xFFF5F5FA)
        lucky -> Color(0xFF181827)
        else -> Color(0xFFF5F0E5)
    }
    val muted = when {
        lucky && dark -> Color(0xFF9292AC)
        lucky -> Color(0xFF73738A)
        dark -> Color(0xFFB8C9BF)
        else -> Color(0xFFD8E8DF)
    }
    val accentSecondary = if (lucky) {
        if (dark) Color(0xFF00D9FF) else Color(0xFF00BFEA)
    } else {
        gold
    }
    val onGold = when {
        lucky -> Color.White
        else -> Color(0xFF043B2A)
    }
    val count = state?.count ?: 0
    val target = state?.target ?: dhikr?.defaultTarget ?: 33
    val name = dhikr?.arabicName ?: context.getString(R.string.app_name)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(background)
            .cornerRadius(24.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                provider = ImageProvider(R.drawable.brand_mark),
                contentDescription = context.getString(R.string.about_icon_content_description),
                modifier = GlanceModifier.size(30.dp).cornerRadius(9.dp),
            )
            Spacer(modifier = GlanceModifier.size(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = name,
                    style = TextStyle(
                        color = ColorProvider(ivory),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = context.getString(
                        R.string.widget_today,
                        context.localizedNumber(todayTotal),
                    ),
                    style = TextStyle(color = ColorProvider(muted), fontSize = 11.sp),
                    maxLines = 1,
                )
            }
            Box(
                modifier = GlanceModifier
                    .background(gold)
                    .cornerRadius(14.dp)
                    .clickable(actionRunCallback<WidgetIncrementAction>())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+1",
                    style = TextStyle(
                        color = ColorProvider(onGold),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = context.localizedNumber(count),
            style = TextStyle(
                color = ColorProvider(ivory),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
            ),
            maxLines = 1,
        )
        Text(
            text = context.getString(R.string.widget_target, context.localizedNumber(target)),
            style = TextStyle(color = ColorProvider(muted), fontSize = 12.sp),
            maxLines = 1,
        )
        val progress = if (target <= 0) 0 else ((count.toFloat() / target) * 100).toInt().coerceIn(0, 100)
        Text(
            text = context.getString(R.string.counter_progress_percent, context.localizedNumber(progress)),
            style = TextStyle(color = ColorProvider(accentSecondary), fontSize = 11.sp),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (persian) {
                    dhikr?.persianName.orEmpty()
                } else {
                    dhikr?.englishName.orEmpty()
                },
                style = TextStyle(color = ColorProvider(gold), fontSize = 11.sp),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            Text(
                text = context.getString(R.string.widget_open),
                style = TextStyle(color = ColorProvider(gold), fontSize = 11.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
                modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>()),
            )
        }
    }
}

class CounterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CounterWidget()
}
