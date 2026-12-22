package com.nova.companion

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var screenText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(28, 35, 28, 25)

        val heading = TextView(this)
        heading.text = "NOVA COMPANION 1.0"
        heading.textSize = 25f
        layout.addView(heading)

        val info = TextView(this)
        info.text = "NOVA Android connection foundation"
        info.textSize = 16f
        layout.addView(info)

        val enable = Button(this)
        enable.text = "Enable Accessibility"
        enable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        layout.addView(enable)

        val refresh = Button(this)
        refresh.text = "Refresh Screen Text"
        refresh.setOnClickListener { showScreenText() }
        layout.addView(refresh)

        screenText = TextView(this)
        screenText.textSize = 15f
        screenText.text = "Screen text will appear here after permission is enabled."
        layout.addView(screenText)

        setContentView(layout)
    }

    private fun showScreenText() {
        val prefs = getSharedPreferences("nova_screen", MODE_PRIVATE)
        screenText.text = prefs.getString("text", "No screen text captured yet.")
    }
}
