package dev.practicejournal

import android.app.Application
import dev.practicejournal.notify.ReminderAlarms
import dev.practicejournal.notify.watchReminders
import dev.practicejournal.theme.applyThemeChoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Starts once per process and holds the one [AppContainer]. */
class PracticeJournalApp : Application() {
    lateinit var container: AppContainer
        private set

    /** The one reminder alarm, used by the watcher below and by the receivers. */
    lateinit var reminderAlarms: ReminderAlarms
        private set

    /** Work that lives as long as the process: keeping the theme and the alarm in step. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        reminderAlarms = ReminderAlarms(this, container.reminders::next)
        appScope.launch {
            container.settings.settings
                .map { it.theme }
                .distinctUntilChanged()
                .collect { applyThemeChoice(this@PracticeJournalApp, it) }
        }
        appScope.launch { watchReminders(this@PracticeJournalApp, container.reminders, reminderAlarms) }
    }
}
