package dev.practicejournal.notify

import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/** The system pages that decide whether reminders get through (spec §3.6). */
enum class SystemPage { NOTIFICATIONS, AUTOSTART, BATTERY }

/**
 * Opens [page]. The two HyperOS pages are opened by name; if HyperOS has moved them (or
 * this isn't HyperOS), the app's standard Android info page opens instead.
 */
fun openSystemPage(context: Context, page: SystemPage) {
    val pkg = context.packageName
    val intent = when (page) {
        SystemPage.NOTIFICATIONS ->
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
        SystemPage.AUTOSTART ->
            Intent().setComponent(
                ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
            )
        SystemPage.BATTERY ->
            Intent()
                .setComponent(ComponentName("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"))
                .putExtra("package_name", pkg)
                .putExtra("package_label", context.applicationInfo.loadLabel(context.packageManager))
    }
    if (!tryStart(context, intent)) {
        tryStart(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null)))
    }
}

private fun tryStart(context: Context, intent: Intent): Boolean =
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }

/** Whether a reminder would be shown: the app's notifications and its reminder channel are both allowed. */
fun remindersAllowed(context: Context): Boolean {
    val manager = context.getSystemService(NotificationManager::class.java)
    val channel = manager.getNotificationChannel(ReminderNotification.CHANNEL_ID)
    return manager.areNotificationsEnabled() && channel?.importance != NotificationManager.IMPORTANCE_NONE
}
