package dev.practicejournal.core.database

import androidx.room.TypeConverter
import dev.practicejournal.core.goals.model.PracticeType
import java.time.LocalDate

/** Dates are stored as ISO text (2026-12-09), which reads well and sorts correctly (spec §6.1). */
internal class Converters {
    @TypeConverter fun dateToText(date: LocalDate?): String? = date?.toString()

    @TypeConverter fun textToDate(text: String?): LocalDate? = text?.let(LocalDate::parse)

    @TypeConverter fun typeToCode(type: PracticeType): String = type.code

    @TypeConverter fun codeToType(code: String): PracticeType = PracticeType.fromCode(code)
}
