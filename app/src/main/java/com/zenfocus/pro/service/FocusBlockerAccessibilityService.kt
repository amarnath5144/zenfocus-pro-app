package com.zenfocus.pro.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.zenfocus.pro.data.preferences.ZenPreferencesRepository
import com.zenfocus.pro.ui.blocker.FocusBlockedActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Lightweight AccessibilityService that listens strictly to TYPE_WINDOW_STATE_CHANGED.
 * Does NOT inspect view hierarchies, text nodes, YouTube Shorts, or Instagram Reels.
 */
class FocusBlockerAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var preferences: ZenPreferencesRepository
    private var lastRedirectPackage: String? = null
    private var lastRedirectTimeMillis: Long = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        preferences = ZenPreferencesRepository(applicationContext)
        serviceScope.launch {
            val blocked = preferences.blockedPackages.first()
            FocusSessionStateHolder.updateBlockedPackages(blocked)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        if (!FocusSessionStateHolder.isFocusActive()) {
            return
        }

        val packageName = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return

        if (GuardStatusHelper.isProtectedSystemOrLauncherPackage(applicationContext, packageName)) {
            return
        }

        if (!FocusSessionStateHolder.isPackageBlocked(packageName)) {
            return
        }

        val now = System.currentTimeMillis()
        if (packageName == lastRedirectPackage && (now - lastRedirectTimeMillis) < 900L) {
            return
        }
        lastRedirectPackage = packageName
        lastRedirectTimeMillis = now

        FocusSessionStateHolder.incrementBlocksTriggered()
        serviceScope.launch {
            preferences.incrementActiveSessionBlocks()
        }

        // Immediately exit distracting app to Home and display calm return screen
        performGlobalAction(GLOBAL_ACTION_HOME)

        val blockedIntent = Intent(this, FocusBlockedActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(FocusBlockedActivity.EXTRA_BLOCKED_PACKAGE, packageName)
        }
        runCatching { startActivity(blockedIntent) }
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
