package dev.practicejournal.notify

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SystemEventsTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val alarms = ReminderAlarms(context) { Instant.parse("2026-12-14T01:30:00Z") }
    private var timeChanged = false

    private suspend fun deliver(action: String) = onSystemEvent(action, alarms) { timeChanged = true }
    private fun alarmSet() = shadowOf(alarmManager).scheduledAlarms.size == 1

    @Test fun `after a restart the alarm is set again`() = runTest {
        deliver(Intent.ACTION_BOOT_COMPLETED)
        assertTrue(alarmSet())
        assertFalse(timeChanged)
    }

    @Test fun `after an update the alarm is set again`() = runTest {
        deliver(Intent.ACTION_MY_PACKAGE_REPLACED)
        assertTrue(alarmSet())
    }

    @Test fun `a new time moves today and resets the alarm`() = runTest {
        deliver(Intent.ACTION_TIME_CHANGED)
        assertTrue(timeChanged)
        assertTrue(alarmSet())
    }

    @Test fun `a new timezone moves today and resets the alarm`() = runTest {
        deliver(Intent.ACTION_TIMEZONE_CHANGED)
        assertTrue(timeChanged)
        assertTrue(alarmSet())
    }

    @Test fun `anything else is ignored`() = runTest {
        deliver(Intent.ACTION_SCREEN_ON)
        assertFalse(timeChanged)
        assertEquals(0, shadowOf(alarmManager).scheduledAlarms.size)
    }
}
