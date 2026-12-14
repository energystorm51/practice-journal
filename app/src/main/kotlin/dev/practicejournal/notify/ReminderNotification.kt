package dev.practicejournal.notify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dev.practicejournal.MainActivity
import dev.practicejournal.R
import dev.practicejournal.core.reminders.model.Progress
import java.time.Duration
import java.time.ZonedDateTime

/** Set on the intent a reminder opens: go straight to today's day screen. */
const val EXTRA_OPEN_TODAY = "dev.practicejournal.OPEN_TODAY"

/** The one reminder notification: 今日功课还未完成 / 已完成 x/y (spec §3.6). */
object ReminderNotification {
    internal const val CHANNEL_ID = "reminders"
    private const val NOTIFICATION_ID = 1

    fun show(context: Context, progress: Progress, now: ZonedDateTime) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notify_channel_reminders),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = context.getString(R.string.notify_channel_reminders_description) },
        )
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notify_lotus)
            .setContentTitle(context.getString(R.string.notify_reminder_title))
            .setContentText(context.getString(R.string.notify_reminder_text, progress.met, progress.total))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(openToday(context))
            .setAutoCancel(true)
            // "今日" is wrong after midnight, so it goes by itself then, even if the app isn't running.
            .setTimeoutAfter(untilMidnight(now).toMillis())
            .build()
        // The same id each time, so a new reminder replaces the last one.
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun clear(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
    }

    private fun openToday(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_OPEN_TODAY, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    private fun untilMidnight(now: ZonedDateTime): Duration =
        Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay(now.zone))
}

/** What happens when the alarm rings: remind if today is still in progress, then set the next one. */
suspend fun onReminderRang(context: Context, progress: Progress?, alarms: ReminderAlarms, now: ZonedDateTime) {
    if (progress != null) ReminderNotification.show(context, progress, now)
    alarms.arm()
}
