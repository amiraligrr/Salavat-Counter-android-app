package ir.amiraligrr.salavatcounter.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import ir.amiraligrr.salavatcounter.SalavatApplication
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.data.local.seed.DefaultDhikrs
import kotlinx.coroutines.flow.first

class WidgetIncrementAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val app = context.applicationContext as? SalavatApplication ?: return
        val settings = app.container.preferences.settings.first()
        val dhikrId = settings.selectedDhikrId ?: DefaultDhikrs.SALAWAT_ID
        val result = app.container.counterRepository.increment(
            dhikrId = dhikrId,
            now = System.currentTimeMillis(),
            epochDay = todayEpochDay(),
        )
        ArionTelemetry.event(
            "counter_increment",
            mapOf(
                "dhikr_id" to dhikrId,
                "count" to result.count,
                "target" to result.target,
                "mode" to settings.counterStyle.name.lowercase(),
                "source" to "widget",
            ),
        )
        if (result.justReachedTarget) {
            ArionTelemetry.event(
                "counter_target_reached",
                mapOf("dhikr_id" to dhikrId, "target" to result.target, "count" to result.count, "source" to "widget"),
            )
        }
        if (settings.counterNotificationEnabled) {
            val dhikr = app.container.dhikrRepository.getDhikr(dhikrId)
            val state = app.container.counterRepository.getState(dhikrId)
            val persian = app.resources.configuration.locales[0].language == "fa"
            if (dhikr != null && state != null) {
                app.container.notificationHelper.showCounterNotification(
                    dhikr = dhikr,
                    state = state,
                    localizedDhikrName = dhikr.localizedName(persian),
                    force = true,
                )
            }
        }
        CounterWidget().update(context, glanceId)
    }
}
