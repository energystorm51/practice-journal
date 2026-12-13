package dev.practicejournal.components

import androidx.annotation.StringRes
import dev.practicejournal.R
import dev.practicejournal.core.goals.model.PracticeType

/** core carries the type as a code; its name and unit are text, so they live here. */
@get:StringRes
val PracticeType.nameRes: Int
    get() = when (this) {
        PracticeType.NIANJING -> R.string.practice_nianjing
        PracticeType.XIAOFANGZI -> R.string.practice_xiaofangzi
        PracticeType.BAIHUA -> R.string.practice_baihua
    }

@get:StringRes
val PracticeType.unitRes: Int
    get() = when (this) {
        PracticeType.NIANJING -> R.string.practice_nianjing_unit
        PracticeType.XIAOFANGZI -> R.string.practice_xiaofangzi_unit
        PracticeType.BAIHUA -> R.string.practice_baihua_unit
    }
