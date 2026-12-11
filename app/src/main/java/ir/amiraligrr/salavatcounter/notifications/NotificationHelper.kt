package ir.amiraligrr.salavatcounter.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ir.amiraligrr.salavatcounter.MainActivity
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.LocaleController
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.domain.model.CounterState
import ir.amiraligrr.salavatcounter.domain.model.Dhikr

class NotificationHelper(private val context: Context) {
    private val manager = NotificationManagerCompat.from(context)
    private var lastCounterPostAt = 0L

    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val counter = NotificationChannel(
            CHANNEL_COUNTER,
            context.getString(R.string.notification_channel_counter),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_counter_desc)
            setShowBadge(false)
        }
        val reminders = NotificationChannel(
            CHANNEL_REMINDER,
            context.getString(R.string.notification_channel_reminder),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_reminder_desc)
        }
        manager.createNotificationChannels(listOf(counter, reminders))
    }

    fun hasNotificationPermission(): Boolean {
        val runtimeAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return runtimeAllowed && manager.areNotificationsEnabled()
    }

    fun showCounterNotification(
        dhikr: Dhikr?,
        state: CounterState?,
        localizedDhikrName: String,
        force: Boolean = false,
    ) {
        if (!hasNotificationPermission() || dhikr == null || state == null) return
        val now = System.currentTimeMillis()
        if (!force && now - lastCounterPostAt < 450L) return
        lastCounterPostAt = now
        val localized = LocaleController.wrap(context)
        val count = localized.localizedNumber(state.count)
        val target = localized.localizedNumber(state.target)
        val notification = NotificationCompat.Builder(context, CHANNEL_COUNTER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localized.getString(R.string.notification_counter_title, localizedDhikrName, count))
            .setContentText(localized.getString(R.string.notification_counter_body))
            .setSubText(localized.getString(R.string.format_goal, target))
            .setContentIntent(openAppIntent())
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setOngoing(false)
            .addAction(0, localized.getString(R.string.notification_counter_action), openAppIntent())
            .build()
        notifySafely(NOTIFICATION_COUNTER, notification)
    }

    fun cancelCounterNotification() {
        manager.cancel(NOTIFICATION_COUNTER)
    }

    fun showTargetCompleted(localizedDhikrName: String, targetCount: Int) {
        if (!hasNotificationPermission()) return
        val localized = LocaleController.wrap(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localized.getString(R.string.notification_target_title))
            .setContentText(
                localized.getString(
                    R.string.notification_target_body,
                    localizedDhikrName,
                    localized.localizedNumber(targetCount),
                ),
            )
            .setContentIntent(openAppIntent())
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        notifySafely(NOTIFICATION_TARGET, notification)
    }

    fun showDailyReminder(localizedDhikrName: String) {
        if (!hasNotificationPermission()) return
        val localized = LocaleController.wrap(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(localized.getString(R.string.notification_reminder_title))
            .setContentText(localized.getString(R.string.notification_reminder_body, localizedDhikrName))
            .setContentIntent(openAppIntent())
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        notifySafely(NOTIFICATION_REMINDER, notification)
    }

    private fun openAppIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            action = ACTION_OPEN_COUNTER
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_OPEN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun notifySafely(id: Int, notification: android.app.Notification) {
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Permission can be revoked between the check and the call.
        }
    }

    companion object {
        const val CHANNEL_COUNTER = "counter"
        const val CHANNEL_REMINDER = "daily_reminder"
        const val NOTIFICATION_COUNTER = 1001
        const val NOTIFICATION_TARGET = 1002
        const val NOTIFICATION_REMINDER = 1003
        private const val REQUEST_OPEN = 3001
        const val ACTION_OPEN_COUNTER = "ir.amiraligrr.salavatcounter.OPEN_COUNTER"
    }
}
