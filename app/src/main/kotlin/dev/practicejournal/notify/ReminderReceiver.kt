package dev.practicejournal.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.practicejournal.PracticeJournalApp
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** The reminder alarm rang. Not exported: only the app's own alarm reaches it. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as PracticeJournalApp
        // goAsync keeps the process alive while the database is read off the main thread.
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val progress = app.container.reminders.progressNow()
                onReminderRang(app, progress, app.reminderAlarms, ZonedDateTime.now())
            } finally {
                pending.finish()
            }
        }
    }
}
