/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package re.muwmix.yuma.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import re.muwmix.yuma.R

/**
 * Best-effort shortcut to system Live Alerts (realme UI / ColorOS dynamic island capsules)
 * and notification settings.
 *
 * Uses [PackageManager.resolveActivity] checks before starting OEM intents so unsupported
 * devices never crash, and falls back cleanly to standard Android notification settings for puro.
 */
internal fun openLiveAlertsSettings(context: Context) {
    val pm = context.packageManager

    // Try standard OEM notification/Live Alerts actions only if the device advertises them.
    val oemCandidates =
        listOf(
            Intent("com.oplus.settings.action.LIVE_ALERTS"),
            Intent("com.coloros.settings.action.LIVE_ALERTS"),
        )
    for (candidate in oemCandidates) {
        candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val resolved = runCatching { candidate.resolveActivity(pm) }.getOrNull()
        if (resolved != null) {
            val started = runCatching { context.startActivity(candidate) }.isSuccess
            if (started) return
        }
    }

    // Standard fallback: open puro's system notification settings (where realme UI/Android
    // exposes playback notification controls and live capsule eligibility when supported).
    val appNotifIntent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    if (runCatching { context.startActivity(appNotifIntent) }.isSuccess) {
        Toast.makeText(
            context,
            context.getString(R.string.live_alerts_fallback_toast),
            Toast.LENGTH_LONG,
        ).show()
        return
    }

    val appInfoIntent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    if (runCatching { context.startActivity(appInfoIntent) }.isFailure) {
        Toast.makeText(
            context,
            context.getString(R.string.live_alerts_open_failed),
            Toast.LENGTH_SHORT,
        ).show()
    }
}
