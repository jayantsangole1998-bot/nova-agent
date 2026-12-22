package com.nova.companion

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class NovaAccessibilityService : AccessibilityService() {

    private var phonePeForeground = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            phonePeForeground = packageName == PHONEPE_PACKAGE
            if (phonePeForeground) {
                clearScreenText()
                return
            }
        }

        if (packageName == PHONEPE_PACKAGE) {
            phonePeForeground = true
            clearScreenText()
            return
        }

        if (phonePeForeground) return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) return

        val root = rootInActiveWindow ?: return
        val collected = StringBuilder()
        collectText(root, collected, 0)

        getSharedPreferences("nova_screen", MODE_PRIVATE)
            .edit()
            .putString("text", collected.toString().take(12000))
            .apply()

        root.recycle()
    }

    private fun clearScreenText() {
        getSharedPreferences("nova_screen", MODE_PRIVATE)
            .edit()
            .remove("text")
            .apply()
    }

    private fun collectText(
        node: AccessibilityNodeInfo,
        output: StringBuilder,
        depth: Int
    ) {
        if (depth > 25 || output.length > 12000) return

        node.text?.let {
            if (it.isNotBlank()) output.append(it).append('\n')
        }

        node.contentDescription?.let {
            if (it.isNotBlank()) output.append(it).append('\n')
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectText(child, output, depth + 1)
            child.recycle()
        }
    }

    override fun onInterrupt() {}

    companion object {
        private const val PHONEPE_PACKAGE = "com.phonepe.app"
    }
}
