package com.gamex.keyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    private fun button(text: String, action: () -> Unit): TextView = TextView(this).apply {
        this.text = text; textSize = 17f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        setPadding(24, 22, 24, 22); setBackgroundColor(Color.rgb(35, 39, 48)); typeface = Typeface.DEFAULT_BOLD
        setOnClickListener { action() }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 36, 24, 24); setBackgroundColor(Color.rgb(8, 9, 12)) }
        val title = TextView(this).apply { text = "GAME X\nKEYBOARD"; textSize = 30f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER; setPadding(0,0,0,24) }
        val subtitle = TextView(this).apply { text = "BLACK 3D • RGB GAMING"; textSize = 14f; setTextColor(Color.CYAN); gravity = Gravity.CENTER; setPadding(0,0,0,30) }
        root.addView(title); root.addView(subtitle)
        root.addView(button("①  Enable GameX Keyboard") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 16 })
        root.addView(button("②  Select GameX Keyboard") { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 16 })
        root.addView(button("RGB: Rainbow • Tap keys to glow", {}) , LinearLayout.LayoutParams(-1, -2))
        val note = TextView(this).apply { text = "Languages: English • Deutsch • বাংলা\nKeyboard language key switches layouts.\n\nGameX is an independent keyboard app. It does not collect or send typed text." ; textSize = 14f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER; setPadding(8, 40, 8, 8) }
        root.addView(note)
        setContentView(root)
    }
}
