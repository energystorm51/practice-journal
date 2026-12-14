package dev.practicejournal.core.settings.model

/** 外观. The codes are stored (and will be exported), so they never change; the labels live in app. */
enum class ThemeChoice(internal val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    internal companion object {
        /** An unknown code, from a newer version say, falls back to the phone's setting. */
        fun fromCode(code: String?): ThemeChoice = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}
