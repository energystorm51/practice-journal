package dev.practicejournal.core.goals.model

/**
 * The fixed practice types (spec §3.1). Each fixes its unit; the names and units are
 * display text, so they live in app's strings_practice.xml, keyed by this type.
 *
 * [code] is what the database and exports store. Never change an existing code.
 */
enum class PracticeType(val code: String) {
    NIANJING("nianjing"),
    XIAOFANGZI("xiaofangzi"),
    BAIHUA("baihua"),
    ;

    companion object {
        fun fromCode(code: String): PracticeType = entries.first { it.code == code }
    }
}
