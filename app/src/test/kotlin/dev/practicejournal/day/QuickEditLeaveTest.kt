package dev.practicejournal.day

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.practicejournal.core.database.PracticeDatabase
import dev.practicejournal.core.days.DaysRepository
import dev.practicejournal.core.goals.GoalsRepository
import dev.practicejournal.core.goals.model.PracticeType
import dev.practicejournal.navigation.LeaveGuard
import dev.practicejournal.theme.AppTheme
import java.time.LocalDate
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The tab a quick edit's banner goes on to (spec §3.2) is forgotten once the banner is put away. */
@RunWith(RobolectricTestRunner::class)
class QuickEditLeaveTest {

    @get:Rule val compose = createComposeRule()

    private val guard = LeaveGuard()
    private var left = 0

    @Before fun show() {
        val today = LocalDate.of(2026, 12, 22)
        val database = PracticeDatabase.open(ApplicationProvider.getApplicationContext<Context>())
        runBlocking { GoalsRepository(database, flowOf(today)).add(PracticeType.NIANJING, "大悲咒", "21") }
        val viewModel = DayViewModel(today, DaysRepository(database, flowOf(today)))
        compose.setContent {
            AppTheme { DayScreen(onOpenDay = {}, onBackToMonth = {}, leaveGuard = guard, viewModel = viewModel) }
        }
    }

    private fun openAndType(text: String) {
        waitForTag(COUNT_TEXT_TAG)
        compose.onNodeWithTag(COUNT_TEXT_TAG).performScrollTo().performTouchInput { doubleClick() }
        waitForTag(COUNT_BOX_TAG)
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement(text)
    }

    private fun tapTab() {
        compose.runOnIdle { guard.leave { left++ } }
        waitForBanner()
    }

    /** Opens another edit, taps off the box and answers the banner with [answer]. */
    private fun editAgainAndAnswer(answer: String) {
        openAndType("9")
        compose.onNodeWithText("/ 21 遍").performTouchInput { down(center); up() }
        waitForBanner()
        press(answer)
        waitForTag(COUNT_TEXT_TAG)
    }

    private fun press(text: String) {
        compose.onNodeWithText(text).performSemanticsAction(SemanticsActions.OnClick)
    }

    private fun waitForTag(tag: String) =
        compose.waitUntil(5_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }

    private fun waitForBanner() =
        compose.waitUntil(5_000) { compose.onAllNodesWithText("有未保存的修改").fetchSemanticsNodes().isNotEmpty() }

    @Test fun `answering the banner after a tab tap goes on to the tab`() {
        openAndType("5")
        tapTab()
        press("保存")
        waitForTag(COUNT_TEXT_TAG)
        compose.runOnIdle { assertEquals(1, left) }
    }

    @Test fun `typing again and saving forgets the tab`() {
        openAndType("5")
        tapTab()
        compose.onNodeWithTag(COUNT_BOX_TAG).performTextReplacement("6")
        compose.onNodeWithTag(COUNT_BOX_TAG).performImeAction()

        editAgainAndAnswer("保存")
        compose.runOnIdle { assertEquals(0, left) }
    }

    @Test fun `the tick beside undo forgets the tab`() {
        openAndType("5")
        tapTab()
        compose.onNodeWithContentDescription("保存").performSemanticsAction(SemanticsActions.OnClick)

        editAgainAndAnswer("放弃")
        compose.runOnIdle { assertEquals(0, left) }
    }

    @Test fun `undo forgets the tab`() {
        openAndType("5")
        tapTab()
        compose.onNodeWithTag(UNDO_TAG).performSemanticsAction(SemanticsActions.OnClick)

        editAgainAndAnswer("放弃")
        compose.runOnIdle { assertEquals(0, left) }
    }
}
