package dev.practicejournal

import android.app.Application

/** Starts once per process and holds the one [AppContainer]. */
class PracticeJournalApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
