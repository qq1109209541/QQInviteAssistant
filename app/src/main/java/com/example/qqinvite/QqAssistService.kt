package com.example.qqinvite

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Privacy-first helper: detects entry into QQ only.
 * It deliberately does not inspect the accessibility tree, read messages,
 * click controls, or send invitations automatically.
 */
class QqAssistService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally no UI inspection or automated action.
        // The user performs every invitation and confirmation inside QQ.
    }

    override fun onInterrupt() = Unit
}
