package dev.practicejournal

import android.app.Application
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

    /** Work that lives as long as the process, such as keeping the theme in step with 设置. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.settings.settings
                .map { it.theme }
                .distinctUntilChanged()
                .collect { applyThemeChoice(this@PracticeJournalApp, it) }
        }
    }
}
