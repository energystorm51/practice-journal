package dev.practicejournal.core.days.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CountRulesTest {

    @Test fun `exactly the target is done`() = assertTrue(isDone(count = 21, target = 21))

    @Test fun `above the target is done`() = assertTrue(isDone(count = 25, target = 21))

    @Test fun `below the target is not done`() = assertFalse(isDone(count = 20, target = 21))

    @Test fun `ticking sets the count to the target`() = assertEquals(21, tickedCount(target = 21))

    @Test fun `a cleared box means zero`() = assertEquals(0, parseTyped(""))

    @Test fun `spaces alone mean zero`() = assertEquals(0, parseTyped("  "))

    @Test fun `a normal number`() = assertEquals(12, parseTyped("12"))

    @Test fun `the largest allowed number`() = assertEquals(99_999, parseTyped("99999"))

    @Test fun `too large is rejected`() = assertNull(parseTyped("100000"))

    @Test fun `far too large is rejected`() = assertNull(parseTyped("99999999999999999999"))

    @Test fun `negative is rejected`() = assertNull(parseTyped("-1"))

    @Test fun `letters are rejected`() = assertNull(parseTyped("abc"))

    @Test fun `decimals are rejected`() = assertNull(parseTyped("1.5"))
}
