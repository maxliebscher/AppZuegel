
package com.maxliebscher.appzuegel.core

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.maxliebscher.appzuegel.data.BlockRepository
import com.maxliebscher.appzuegel.ui.BlockerActivity

class BlockerService : AccessibilityService() {

    private val repo: BlockRepository by lazy { BlockRepository(applicationContext) }

    override fun onServiceConnected() {
        super.onServiceConnected()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        val now = System.currentTimeMillis()
        val until = repo.blockedUntil(pkg) ?: return
        if (until > now) {
            // Launch blocker
            val i = Intent(this, BlockerActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            i.putExtra("pkg", pkg)
            startActivity(i)
        }
    }

    override fun onInterrupt() {}

    companion object {
        fun isEnabled(context: Context): Boolean {
            val accessibilityEnabled = try {
                Settings.Secure.getInt(
                    context.contentResolver,
                    Settings.Secure.ACCESSIBILITY_ENABLED,
                    0
                )
            } catch (_: Exception) {
                0
            }
            if (accessibilityEnabled != 1) return false

            val expected = ComponentName(context, BlockerService::class.java)
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false

            return enabled.split(':').any { entry ->
                ComponentName.unflattenFromString(entry.trim()) == expected
            }
        }
    }
}
