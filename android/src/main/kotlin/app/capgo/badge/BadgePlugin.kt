package app.capgo.badge

import android.Manifest
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.Permission
import com.getcapacitor.annotation.PermissionCallback

@CapacitorPlugin(
    name = "Badge",
    permissions = [
        Permission(
            alias = BadgePlugin.DISPLAY_PERMISSION_ALIAS,
            strings = [Manifest.permission.POST_NOTIFICATIONS]
        )
    ]
)
class BadgePlugin : Plugin() {
    companion object {
        const val DISPLAY_PERMISSION_ALIAS = "display"
    }

    private val pluginVersion = "9.0.0"
    private lateinit var implementation: Badge

    override fun load() {
        val persist = config.getBoolean("persist", true)
        val autoClear = config.getBoolean("autoClear", false)
        val badgeConfig = BadgeConfig(persist = persist, autoClear = autoClear)
        implementation = Badge(context, badgeConfig)
        implementation.restoreBadgeIfNeeded()
    }

    override fun handleOnResume() {
        super.handleOnResume()
        if (::implementation.isInitialized) {
            implementation.handleOnResume()
        }
    }

    @PluginMethod
    fun get(call: PluginCall) {
        val ret = JSObject().apply {
            put("count", implementation.get())
        }
        call.resolve(ret)
    }

    @PluginMethod
    fun set(call: PluginCall) {
        val count = call.getInt("count")
        if (count == null) {
            call.reject("count must be provided.")
            return
        }
        if (count < 0) {
            call.reject("count must be greater than or equal to 0.")
            return
        }

        try {
            implementation.set(count)
            call.resolve()
        } catch (ex: Exception) {
            call.reject(ex.localizedMessage ?: "Failed to set badge count.", ex)
        }
    }

    @PluginMethod
    fun increase(call: PluginCall) {
        try {
            implementation.increase()
            call.resolve()
        } catch (ex: Exception) {
            call.reject(ex.localizedMessage ?: "Failed to increase badge count.", ex)
        }
    }

    @PluginMethod
    fun decrease(call: PluginCall) {
        try {
            implementation.decrease()
            call.resolve()
        } catch (ex: Exception) {
            call.reject(ex.localizedMessage ?: "Failed to decrease badge count.", ex)
        }
    }

    @PluginMethod
    fun clear(call: PluginCall) {
        try {
            implementation.clear()
            call.resolve()
        } catch (ex: Exception) {
            call.reject(ex.localizedMessage ?: "Failed to clear badge count.", ex)
        }
    }

    @PluginMethod
    fun isSupported(call: PluginCall) {
        val ret = JSObject().apply {
            put("isSupported", implementation.isSupported())
        }
        call.resolve(ret)
    }

    @PluginMethod
    override fun checkPermissions(call: PluginCall) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            val ret = JSObject().apply {
                put(DISPLAY_PERMISSION_ALIAS, if (enabled) "granted" else "denied")
            }
            call.resolve(ret)
            return
        }
        super.checkPermissions(call)
    }

    @PluginMethod
    override fun requestPermissions(call: PluginCall) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            checkPermissions(call)
            return
        }
        requestPermissionForAlias(DISPLAY_PERMISSION_ALIAS, call, "permissionsCallback")
    }

    @PermissionCallback
    private fun permissionsCallback(call: PluginCall) {
        checkPermissions(call)
    }

    @PluginMethod
    fun getPluginVersion(call: PluginCall) {
        val ret = JSObject().apply {
            put("version", pluginVersion)
        }
        call.resolve(ret)
    }
}
