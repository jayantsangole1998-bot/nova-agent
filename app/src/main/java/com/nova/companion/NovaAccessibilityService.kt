package com.nova.companion

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class NovaAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        val collected = StringBuilder()
        collectText(root, collected, 0)

        getSharedPreferences("nova_screen", MODE_PRIVATE)
            .edit()
            .putString("text", collected.toString().take(12000))
            .apply()

        root.recycle()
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
}
