
package com.maxliebscher.appzuegel.core

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.maxliebscher.appzuegel.data.BlockRepository
import com.maxliebscher.appzuegel.ui.BlockerActivity

class BlockerService : AccessibilityService() {

    private lateinit var repo: BlockRepository

    override fun onServiceConnected() {
        super.onServiceConnected()
        repo = BlockRepository(this)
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
        fun isEnabled(context: android.content.Context): Boolean {
            val expected = "${context.packageName}/${BlockerService::class.java.name}"
            val enabled = android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabled.contains(expected)
        }
    }
}
