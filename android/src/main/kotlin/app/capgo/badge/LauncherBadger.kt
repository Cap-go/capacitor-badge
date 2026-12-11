package app.capgo.badge

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationManagerCompat
import com.getcapacitor.Logger

internal object LauncherBadger {
    private const val TAG = "CapgoBadge"
    private const val BADGE_CHANNEL_ID = "capgo_badge_channel"
    private const val BADGE_CHANNEL_NAME = "App Icon Badges"
    private const val ACTION_BADGE_COUNT_UPDATE = "android.intent.action.BADGE_COUNT_UPDATE"

    private val KNOWN_OEM_LAUNCHERS = setOf(
        "com.sec.android.app.launcher",
        "com.sec.android.app.twlauncher",
        "com.huawei.android.launcher",
        "com.hihonor.android.launcher",
        "com.sonyericsson.home",
        "com.sonymobile.home",
        "com.htc.launcher",
        "com.oppo.launcher",
        "com.coloros.launcher",
        "com.bbk.launcher2",
        "com.asus.launcher",
        "com.teslacoilsw.launcher",
        "com.anddoes.launcher",
        "com.lge.launcher2",
        "com.lge.launcher3",
        "com.zui.launcher",
        "com.miui.home"
    )

    fun ensureBadgeNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }
        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(BADGE_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    BADGE_CHANNEL_ID,
                    BADGE_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setShowBadge(true)
                    enableLights(false)
                    enableVibration(false)
                    setSound(null, null)
                }
                manager.createNotificationChannel(channel)
            }
        } catch (ex: Exception) {
            Logger.debug(TAG, "Unable to initialize badge notification channel: ${ex.message}")
        }
    }

    fun isSupported(context: Context): Boolean {
        val launcherPackage = resolveHomeLauncherPackage(context)
        if (launcherPackage != null && launcherPackage in KNOWN_OEM_LAUNCHERS) {
            return true
        }
        if (canResolveBroadcast(context, Intent(ACTION_BADGE_COUNT_UPDATE))) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = manager?.getNotificationChannel(BADGE_CHANNEL_ID)
            if (channel?.canShowBadge() == true && NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                return true
            }
        }
        return false
    }

    fun applyCount(context: Context, count: Int): Boolean {
        val safeCount = count.coerceAtLeast(0)
        val componentName = resolveLaunchComponent(context) ?: return false
        val launcherPackage = resolveHomeLauncherPackage(context)

        val applied = when (launcherPackage) {
            "com.sec.android.app.launcher", "com.sec.android.app.twlauncher" ->
                applySamsungBadge(context, componentName, safeCount)
            "com.huawei.android.launcher" ->
                applyHuaweiBadge(context, componentName, safeCount, "content://com.huawei.android.launcher.settings/badge/")
            "com.hihonor.android.launcher" ->
                applyHuaweiBadge(context, componentName, safeCount, "content://com.hihonor.android.launcher.settings/badge/") ||
                    applyHuaweiBadge(context, componentName, safeCount, "content://com.huawei.android.launcher.settings/badge/")
            "com.sonyericsson.home", "com.sonymobile.home" ->
                applySonyBadge(context, componentName, safeCount)
            "com.htc.launcher" ->
                applyHtcBadge(context, componentName, safeCount)
            "com.oppo.launcher", "com.coloros.launcher", "com.zui.launcher" ->
                applyBundleProviderBadge(context, safeCount)
            "com.bbk.launcher2" ->
                applyVivoBadge(context, componentName, safeCount)
            "com.teslacoilsw.launcher" ->
                applyNovaBadge(context, componentName, safeCount)
            "com.anddoes.launcher" ->
                applyApexBadge(context, componentName, safeCount)
            else ->
                applyDefaultBroadcastBadge(context, componentName, safeCount)
        }

        if (!applied) {
            return applyDefaultBroadcastBadge(context, componentName, safeCount)
        }
        return true
    }

    private fun resolveLaunchComponent(context: Context): ComponentName? {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        return launchIntent?.component
    }

    private fun resolveHomeLauncherPackage(context: Context): String? {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolveInfo?.activityInfo?.packageName
        } catch (ex: Exception) {
            Logger.debug(TAG, "Unable to resolve home launcher: ${ex.message}")
            null
        }
    }

    private fun canResolveBroadcast(context: Context, intent: Intent): Boolean {
        return try {
            val receivers = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.queryBroadcastReceivers(
                    intent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.queryBroadcastReceivers(intent, 0)
            }
            receivers.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    private fun applySamsungBadge(context: Context, component: ComponentName, count: Int): Boolean {
        val broadcastOk = applyDefaultBroadcastBadge(context, component, count)
        val providerOk = try {
            val uri = Uri.parse("content://com.sec.badge/apps?notify=true")
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put("package", component.packageName)
                put("class", component.className)
                put("badgecount", count)
            }
            val updated = resolver.update(
                uri,
                values,
                "package=? AND class=?",
                arrayOf(component.packageName, component.className)
            )
            if (updated == 0) {
                resolver.insert(uri, values) != null
            } else {
                true
            }
        } catch (_: Exception) {
            false
        }
        return broadcastOk || providerOk
    }

    private fun applyHuaweiBadge(context: Context, component: ComponentName, count: Int, uriString: String): Boolean {
        return try {
            val bundle = Bundle().apply {
                putString("package", component.packageName)
                putString("class", component.className)
                putInt("badgenumber", count)
            }
            context.contentResolver.call(Uri.parse(uriString), "change_badge", null, bundle)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun applySonyBadge(context: Context, component: ComponentName, count: Int): Boolean {
        val providerOk = try {
            val uri = Uri.parse("content://com.sonymobile.home.resourceprovider/badge")
            val values = ContentValues().apply {
                put("badge_count", count)
                put("package_name", component.packageName)
                put("activity_name", component.className)
            }
            context.contentResolver.insert(uri, values) != null
        } catch (_: Exception) {
            false
        }

        val broadcastOk = try {
            val intent = Intent("com.sonyericsson.home.action.UPDATE_BADGE").apply {
                putExtra("com.sonyericsson.home.intent.extra.badge.PACKAGE_NAME", component.packageName)
                putExtra("com.sonyericsson.home.intent.extra.badge.ACTIVITY_NAME", component.className)
                putExtra("com.sonyericsson.home.intent.extra.badge.MESSAGE", count.toString())
                putExtra("com.sonyericsson.home.intent.extra.badge.SHOW_MESSAGE", count > 0)
            }
            context.sendBroadcast(intent)
            true
        } catch (_: Exception) {
            false
        }

        return providerOk || broadcastOk
    }

    private fun applyHtcBadge(context: Context, component: ComponentName, count: Int): Boolean {
        return try {
            val notificationIntent = Intent("com.htc.launcher.action.SET_NOTIFICATION").apply {
                putExtra("com.htc.launcher.extra.COMPONENT", component.flattenToShortString())
                putExtra("com.htc.launcher.extra.COUNT", count)
            }
            context.sendBroadcast(notificationIntent)

            val shortcutIntent = Intent("com.htc.launcher.action.UPDATE_SHORTCUT").apply {
                putExtra("packagename", component.packageName)
                putExtra("count", count)
            }
            context.sendBroadcast(shortcutIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun applyBundleProviderBadge(context: Context, count: Int): Boolean {
        return try {
            val extras = Bundle().apply {
                putInt("app_badge_count", count)
            }
            context.contentResolver.call(Uri.parse("content://com.android.badge/badge"), "setAppBadgeCount", null, extras)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun applyVivoBadge(context: Context, component: ComponentName, count: Int): Boolean {
        return try {
            val intent = Intent("launcher.action.CHANGE_APPLICATION_NOTIFICATION_NUM").apply {
                putExtra("packageName", component.packageName)
                putExtra("className", component.className)
                putExtra("notificationNum", count)
            }
            context.sendBroadcast(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun applyNovaBadge(context: Context, component: ComponentName, count: Int): Boolean {
        return try {
            val values = ContentValues().apply {
                put("tag", "${component.packageName}/${component.className}")
                put("count", count)
            }
            context.contentResolver.insert(Uri.parse("content://com.teslacoilsw.notifier/unread_count"), values) != null
        } catch (_: Exception) {
            false
        }
    }

    private fun applyApexBadge(context: Context, component: ComponentName, count: Int): Boolean {
        return try {
            val intent = Intent("com.anddoes.launcher.COUNTER_CHANGED").apply {
                putExtra("package", component.packageName)
                putExtra("count", count)
                putExtra("class", component.className)
            }
            context.sendBroadcast(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun applyDefaultBroadcastBadge(context: Context, component: ComponentName, count: Int): Boolean {
        return try {
            val intent = Intent(ACTION_BADGE_COUNT_UPDATE).apply {
                putExtra("badge_count", count)
                putExtra("badge_count_package_name", component.packageName)
                putExtra("badge_count_class_name", component.className)
            }
            context.sendBroadcast(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
