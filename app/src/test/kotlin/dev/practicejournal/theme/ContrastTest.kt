package dev.practicejournal.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/** Spec §4.7: body text at least 4.5:1, marks and control borders at least 3:1. */
class ContrastTest {

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun check(theme: String, colors: AppColors, goldMarks: Boolean) {
        val text = 4.5
        val mark = 3.0
        val pairs = with(colors) {
            listOf(
                Triple("textPrimary on background", textPrimary to background, text),
                Triple("textPrimary on surface", textPrimary to surface, text),
                Triple("textSecondary on background", textSecondary to background, text),
                Triple("textSecondary on surface", textSecondary to surface, text),
                Triple("accentText on background", accentText to background, text),
                Triple("accentText on surface", accentText to surface, text),
                Triple("accentText on accentContainer", accentText to accentContainer, text),
                Triple("onAccent on accent", onAccent to accent, text),
                Triple("textPrimary on accentContainer", textPrimary to accentContainer, text),
                Triple("specialDate on surface", specialDate to surface, text),
                Triple("specialDate on specialDateContainer", specialDate to specialDateContainer, text),
                Triple("warning on warningContainer", warning to warningContainer, text),
                Triple("lotusPetal on surface", lotusPetal to surface, mark),
                Triple("lotusLeaf on surface", lotusLeaf to surface, mark),
                Triple("goldLotusBase on surface", goldLotusBase to surface, mark),
                Triple("statusRecorded on surface", statusRecorded to surface, mark),
                Triple("statusMissing on surface", statusMissing to surface, mark),
            ) + if (goldMarks) {
                listOf(
                    Triple("accent on surface", accent to surface, mark),
                    Triple("accent on background", accent to background, mark),
                )
            } else {
                emptyList()
            }
        }
        val failures = pairs.mapNotNull { (name, colorsPair, minimum) ->
            val ratio = contrast(colorsPair.first, colorsPair.second)
            if (ratio < minimum) "$theme $name: %.2f < $minimum".format(ratio) else null
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    // Light-mode gold marks are about 2.2:1, an exception the spec accepts (§4.7, Contrast):
    // every gold mark comes with text or a tick that carries its meaning.
    @Test
    fun lightTokensMeetContrast() = check("light", LightAppColors, goldMarks = false)

    @Test
    fun darkTokensMeetContrast() = check("dark", DarkAppColors, goldMarks = true)
}
