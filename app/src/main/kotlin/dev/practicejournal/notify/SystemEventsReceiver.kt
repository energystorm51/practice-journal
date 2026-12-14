package dev.practicejournal.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.practicejournal.PracticeJournalApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Sets the reminder alarm again when Android may have dropped it or its time may be wrong:
 * after a restart, an app update, or a change of time or timezone (spec §3.6).
 * Not exported: the system still delivers its own broadcasts, but no other app can call it.
 */
class SystemEventsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as PracticeJournalApp
        val action = intent.action ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                onSystemEvent(action, app.reminderAlarms, app.container::timeChanged)
            } finally {
                pending.finish()
            }
        }
    }
}

/** A time or timezone change also tells "today" to read the date again. */
suspend fun onSystemEvent(action: String, alarms: ReminderAlarms, timeChanged: () -> Unit) {
    when (action) {
        Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> timeChanged()
        Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> Unit
        else -> return
    }
    alarms.arm()
}
