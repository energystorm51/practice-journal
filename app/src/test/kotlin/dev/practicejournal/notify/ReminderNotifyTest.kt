package dev.practicejournal.notify

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import dev.practicejournal.MainActivity
import dev.practicejournal.core.reminders.model.Progress
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ReminderNotifyTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val notifications = context.getSystemService(NotificationManager::class.java)

    private val adelaide = ZoneId.of("Australia/Adelaide")
    private fun at(text: String): ZonedDateTime = LocalDateTime.parse(text).atZone(adelaide)

    private var nextTime: Instant? = at("2026-12-14T12:00").toInstant()
    private val alarms = ReminderAlarms(context) { nextTime }

    private fun shown(): List<Notification> = shadowOf(notifications).allNotifications

    @Test fun `arming sets one exact alarm at the next reminder`() = runTest {
        alarms.arm()

        val alarm = shadowOf(alarmManager).scheduledAlarms.single()
        assertEquals(at("2026-12-14T12:00").toInstant().toEpochMilli(), alarm.triggerAtTime)
        assertEquals(AlarmManager.RTC_WAKEUP, alarm.type)
        assertTrue(alarm.isAllowWhileIdle)
    }

    @Test fun `arming again replaces the alarm`() = runTest {
        alarms.arm()
        nextTime = at("2026-12-14T16:00").toInstant()
        alarms.arm()

        val alarm = shadowOf(alarmManager).scheduledAlarms.single()
        assertEquals(at("2026-12-14T16:00").toInstant().toEpochMilli(), alarm.triggerAtTime)
    }

    @Test fun `with reminders off there is no alarm`() = runTest {
        alarms.arm()
        nextTime = null
        alarms.arm()

        assertTrue(shadowOf(alarmManager).scheduledAlarms.isEmpty())
    }

    @Test fun `a reminder while in progress shows x of y, then arms the next`() = runTest {
        onReminderRang(context, Progress(met = 1, total = 3), alarms, at("2026-12-14T12:00"))

        val notification = shown().single()
        assertEquals("今日功课还未完成", notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("已完成 1/3", notification.extras.getString(Notification.EXTRA_TEXT))
        assertEquals(1, shadowOf(alarmManager).scheduledAlarms.size)
    }

    @Test fun `a reminder after the day is complete shows nothing but still arms`() = runTest {
        onReminderRang(context, null, alarms, at("2026-12-14T12:00"))

        assertTrue(shown().isEmpty())
        assertEquals(1, shadowOf(alarmManager).scheduledAlarms.size)
    }

    @Test fun `only one reminder is ever shown`() = runTest {
        onReminderRang(context, Progress(0, 3), alarms, at("2026-12-14T08:00"))
        onReminderRang(context, Progress(1, 3), alarms, at("2026-12-14T12:00"))

        assertEquals("已完成 1/3", shown().single().extras.getString(Notification.EXTRA_TEXT))
    }

    @Test fun `the reminder goes away at midnight`() = runTest {
        onReminderRang(context, Progress(1, 3), alarms, at("2026-12-14T20:00"))

        assertEquals(4 * 60 * 60 * 1000L, shown().single().timeoutAfter)
    }

    @Test fun `clearing removes the reminder`() = runTest {
        onReminderRang(context, Progress(1, 3), alarms, at("2026-12-14T12:00"))
        ReminderNotification.clear(context)

        assertTrue(shown().isEmpty())
    }

    @Test fun `tapping the reminder opens today in the app`() = runTest {
        onReminderRang(context, Progress(1, 3), alarms, at("2026-12-14T12:00"))

        val tap = shadowOf(shown().single().contentIntent)
        assertTrue(tap.isActivity)
        assertTrue(tap.isImmutable)
        val intent = tap.savedIntent
        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertTrue(intent.getBooleanExtra(EXTRA_OPEN_TODAY, false))
    }

    @Test fun `the reminder channel is named in Mandarin`() = runTest {
        onReminderRang(context, Progress(1, 3), alarms, at("2026-12-14T12:00"))

        val channel = notifications.getNotificationChannel(shown().single().channelId)
        assertEquals("每日提醒", channel.name)
        assertNull(channel.group)
    }
}
