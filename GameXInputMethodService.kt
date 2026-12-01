package com.gamex.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.widget.LinearLayout
import android.widget.TextView
import android.view.MotionEvent
import android.view.HapticFeedbackConstants
import kotlin.math.abs

class GameXInputMethodService : InputMethodService() {
    private var language = 0 // 0 English, 1 German, 2 Bengali
    private var shifted = false
    private var symbol = false
    private val handler = Handler(Looper.getMainLooper())
    private val rgb = intArrayOf(Color.rgb(0,220,255), Color.rgb(140,40,255), Color.rgb(255,40,90), Color.rgb(0,255,140), Color.rgb(255,190,0))
    private var colorIndex = 0
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onCreateInputView(): View = makeKeyboard()
    private fun makeKeyboard(): View {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(5), dp(8), dp(5), dp(8)); setBackgroundColor(Color.rgb(5,6,9)) }
        val top = row(root)
        listOf("EN", "DE", "বাংলা").forEachIndexed { i, label -> addWeighted(top, key(label, if (language == i) Color.rgb(0,90,110) else Color.rgb(26,28,34)) { language=i; requestRefresh() }, 1f) }
        val rows = when(language) {
            1 -> listOf("QWERTZUIOP", "ASDFGHJKL", "YXCVBNM")
            2 -> listOf("কখগঘঙচছজঝঞ", "টঠডঢণতথদধন", "পফবভমযরলশষস")
            else -> listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        }
        rows.forEachIndexed { index, letters ->
            val r = row(root)
            if (index == 2) addWeighted(r, key("⇧", Color.rgb(24,27,33)) { shifted = !shifted; requestRefresh() }, 1f)
            letters.toList().forEach { char ->
                val s = char.toString()
                val shown = if (language != 2 && shifted) s.uppercase() else if (language != 2) s.lowercase() else s
                addWeighted(r, key(shown, Color.rgb(23,25,31)) { typeText(if (language != 2 && shifted) s.uppercase() else if (language != 2) s.lowercase() else s); shifted=false; requestRefresh() }, 1f)
            }
            if (index == 2) addWeighted(r, key("⌫", Color.rgb(50,22,30)) { currentInputConnection?.deleteSurroundingText(1,0) }, 1f)
        }
        val bottom = row(root)
        addWeighted(bottom, key("?123", Color.rgb(28,31,38)) { symbol=!symbol; requestRefresh() }, 1.1f)
        addWeighted(bottom, key("☺", Color.rgb(28,31,38)) { typeText("😊") }, 0.8f)
        addWeighted(bottom, key("🌐", Color.rgb(20,60,75)) { language=(language+1)%3; requestRefresh() }, 0.8f)
        addWeighted(bottom, key(if(language==2) "বাংলা" else "English", Color.rgb(20,45,52)) { language=(language+1)%3; requestRefresh() }, 1f)
        addWeighted(bottom, key("Space", Color.rgb(28,31,38)) { typeText(" ") }, 2.8f)
        addWeighted(bottom, key("↵", Color.rgb(0,85,105)) { currentInputConnection?.performEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_DONE) }, 1.1f)
        return root
    }
    private fun requestRefresh() { setInputView(makeKeyboard()) }
    private fun addWeighted(parent: LinearLayout, view: View, weight: Float) { parent.addView(view, LinearLayout.LayoutParams(0, dp(46), weight)) }
    private fun row(root: LinearLayout): LinearLayout = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER; setPadding(0,dp(3),0,dp(3)); root.addView(this, LinearLayout.LayoutParams(-1, -2)) }
    private fun key(label: String, base: Int, action: () -> Unit): View = TextView(this).apply {
        text=label; gravity=Gravity.CENTER; textSize=if(label.length>2) 12f else 17f; setTextColor(Color.WHITE)
        setPadding(dp(2),dp(12),dp(2),dp(12))
        val shape=GradientDrawable().apply { shape=GradientDrawable.RECTANGLE; cornerRadius=dp(8).toFloat(); setColor(base); setStroke(dp(1), Color.rgb(45,49,57)) }
        background=shape; elevation=dp(5).toFloat()
        val lp=LinearLayout.LayoutParams(0,dp(46),1f).apply { setMargins(dp(2),dp(2),dp(2),dp(3)) }; layoutParams=lp
        setOnTouchListener { v, event ->
            when(event.action) {
                MotionEvent.ACTION_DOWN -> { val c=rgb[colorIndex++ % rgb.size]; (v.background as? GradientDrawable)?.setStroke(dp(2), c); (v.background as? GradientDrawable)?.setColor(Color.rgb(38,42,49)); v.elevation=dp(1).toFloat(); v.scaleX=.96f; v.scaleY=.96f; true }
                MotionEvent.ACTION_UP -> { (v.background as? GradientDrawable)?.setStroke(dp(1),Color.rgb(45,49,57)); v.elevation=dp(5).toFloat(); v.scaleX=1f; v.scaleY=1f; performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); action(); true }
                MotionEvent.ACTION_CANCEL -> { (v.background as? GradientDrawable)?.setStroke(dp(1),Color.rgb(45,49,57)); v.elevation=dp(5).toFloat(); v.scaleX=1f; v.scaleY=1f; true }
                else -> false
            }
        }
    }
    private fun typeText(text: String) { currentInputConnection?.commitText(text,1) }
}
