package dev.practicejournal.goals

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import dev.practicejournal.core.goals.model.Goal
import dev.practicejournal.core.goals.model.PracticeType.NIANJING
import dev.practicejournal.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Dragging a goal by its handle reorders it within its type (spec §4.4). */
@RunWith(RobolectricTestRunner::class)
class GoalGroupCardTest {

    @get:Rule val compose = createComposeRule()

    private val goals = listOf(Goal(1, NIANJING, "大悲咒", 21), Goal(2, NIANJING, "心经", 7), Goal(3, NIANJING, "往生咒", 3))
    private var reordered: List<Long>? = null
    private var edited: Goal? = null

    // Stands in for the database: a reported order is saved and comes back as the group.
    private var saved by mutableStateOf(goals)

    private fun show() = compose.setContent {
        AppTheme {
            GoalGroupCard(
                group = GoalsGroup(NIANJING, saved),
                onEdit = { edited = it },
                onReorder = { _, ids ->
                    reordered = ids
                    saved = ids.map { id -> goals.single { it.id == id } }
                },
            )
        }
    }

    private fun handle(id: Long) = compose.onNodeWithTag(dragHandleTag(id))

    @Test fun `dragging a goal down past the next one moves it below`() {
        show()
        handle(1).performTouchInput { swipeDown(startY = centerY, endY = centerY + height * 1.6f, durationMillis = 400) }
        assertEquals(listOf(2L, 1L, 3L), reordered)
    }

    @Test fun `dragging the last goal to the top`() {
        show()
        handle(3).performTouchInput { swipeUp(startY = centerY, endY = centerY - height * 5f, durationMillis = 600) }
        assertEquals(listOf(3L, 1L, 2L), reordered)
    }

    @Test fun `a second drag works from the saved order`() {
        show()
        handle(1).performTouchInput { swipeDown(startY = centerY, endY = centerY + height * 1.6f, durationMillis = 400) }
        compose.waitForIdle()
        handle(1).performTouchInput { swipeUp(startY = centerY, endY = centerY - height * 1.6f, durationMillis = 400) }
        assertEquals(listOf(1L, 2L, 3L), reordered)
    }

    @Test fun `a short drag changes nothing`() {
        show()
        handle(2).performTouchInput { swipeDown(startY = centerY, endY = centerY + height * 0.2f, durationMillis = 200) }
        assertEquals(null, reordered)
    }

    @Test fun `screen readers can move a goal down`() {
        show()
        val actions = handle(1).fetchSemanticsNode().config[SemanticsActions.CustomActions]
        compose.runOnIdle { actions.single { it.label == "下移" }.action() }
        assertEquals(listOf(2L, 1L, 3L), reordered)
    }

    @Test fun `tapping a goal still opens it`() {
        show()
        compose.onNodeWithText("心经").performClick()
        assertEquals(2L, edited?.id)
    }
}
