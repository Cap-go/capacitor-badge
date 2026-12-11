package app.capgo.badge

import android.content.Context
import android.content.SharedPreferences

class Badge(
    private val context: Context,
    private val config: BadgeConfig = BadgeConfig(),
    private val preferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    private val badgeApplier: (Int) -> Boolean = { count -> LauncherBadger.applyCount(context, count) }
) {
    companion object {
        const val PREFS_NAME = "app.capgo.badge.prefs"
        const val KEY_COUNT = "capgo.badge.count"
    }

    private val lock = Any()
    private var currentCount: Int = loadInitialCount()

    private fun loadInitialCount(): Int {
        return if (config.persist && preferences.contains(KEY_COUNT)) {
            preferences.getInt(KEY_COUNT, 0).coerceAtLeast(0)
        } else {
            0
        }
    }

    fun restoreBadgeIfNeeded() {
        LauncherBadger.ensureBadgeNotificationChannel(context)
        if (config.autoClear) {
            clear()
        } else if (config.persist && preferences.contains(KEY_COUNT)) {
            val saved = get()
            badgeApplier(saved)
        }
    }

    fun handleOnResume() {
        if (config.autoClear) {
            clear()
        }
    }

    fun get(): Int {
        synchronized(lock) {
            return currentCount
        }
    }

    fun set(count: Int) {
        require(count >= 0) { "count must be greater than or equal to 0." }
        synchronized(lock) {
            badgeApplier(count)
            currentCount = count
            if (config.persist) {
                preferences.edit().putInt(KEY_COUNT, count).apply()
            }
        }
    }

    fun increase() {
        synchronized(lock) {
            set(currentCount + 1)
        }
    }

    fun decrease() {
        synchronized(lock) {
            val next = if (currentCount > 0) currentCount - 1 else 0
            set(next)
        }
    }

    fun clear() {
        set(0)
    }

    fun isSupported(): Boolean {
        return LauncherBadger.isSupported(context)
    }
}
