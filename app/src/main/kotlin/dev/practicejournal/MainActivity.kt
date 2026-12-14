package dev.practicejournal

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.practicejournal.navigation.AppNavigation
import dev.practicejournal.notify.EXTRA_OPEN_TODAY
import dev.practicejournal.theme.AppTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {

    /** A tapped reminder asks for today's day screen; the navigation picks it up. */
    private val openToday = Channel<Unit>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only on a fresh start: after a rotation the intent is the old one, already handled.
        if (savedInstanceState == null) handle(intent)
        setContent {
            AppTheme {
                AppNavigation(openToday = openToday.receiveAsFlow())
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        if (intent.getBooleanExtra(EXTRA_OPEN_TODAY, false)) openToday.trySend(Unit)
    }
}
