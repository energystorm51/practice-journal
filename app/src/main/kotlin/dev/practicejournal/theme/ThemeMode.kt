package dev.practicejournal.theme

import android.app.UiModeManager
import android.content.Context
import dev.practicejournal.core.settings.model.ThemeChoice

/**
 * Applies 外观 through Android's own per-app dark mode, so the window background and the
 * splash screen switch too, not only what Compose draws. Android remembers it across restarts;
 * the app sets it again whenever the stored choice is read, so the two never drift apart.
 */
fun applyThemeChoice(context: Context, choice: ThemeChoice) {
    val mode = when (choice) {
        ThemeChoice.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
        ThemeChoice.LIGHT -> UiModeManager.MODE_NIGHT_NO
        ThemeChoice.DARK -> UiModeManager.MODE_NIGHT_YES
    }
    context.getSystemService(UiModeManager::class.java).setApplicationNightMode(mode)
}
