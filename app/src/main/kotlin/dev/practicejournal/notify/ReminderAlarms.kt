package dev.practicejournal.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.Instant

/**
 * Keeps exactly one alarm set with Android: the next reminder (spec §3.6). Arming again
 * replaces it, so there's never a stale one to cancel. Exact alarms come from
 * USE_EXACT_ALARM, which a sideloaded app is granted at install.
 */
class ReminderAlarms(private val context: Context, private val next: suspend () -> Instant?) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    suspend fun arm() {
        val at = next()
        if (at == null) {
            alarmManager.cancel(pendingIntent())
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), pendingIntent())
        }
    }

    /** Always the same intent, so setting it again replaces the old alarm. */
    private fun pendingIntent(): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            REQUEST_REMINDER,
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    private companion object {
        const val REQUEST_REMINDER = 1
    }
}
