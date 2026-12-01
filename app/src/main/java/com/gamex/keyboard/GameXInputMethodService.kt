
package com.gamex.keyboard

import android.inputmethodservice.InputMethodService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.widget.LinearLayout
import android.widget.TextView

class GameXInputMethodService : InputMethodService() {

    private var language = 0
    private var shifted = false
    private var symbol = false
    private var emojiMode = false
    private var clipboardMode = false
    private var rgbIndex = 0

    private val handler = Handler(Looper.getMainLooper())
    private val clipboardHistory = mutableListOf<String>()
    private lateinit var clipboardManager: ClipboardManager

    private val rgb = intArrayOf(
        Color.CYAN, Color.MAGENTA, Color.RED,
        Color.GREEN, Color.YELLOW, Color.BLUE
    )

    private val backspaceRunnable = object : Runnable {
        override fun run() {
            deleteOne()
            handler.postDelayed(this, 65)
        }
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    override fun onCreate() {
        super.onCreate()
        clipboardManager =
            getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        clipboardManager.addPrimaryClipChangedListener {
            try {
                if (clipboardManager.hasPrimaryClip()) {
                    val text = clipboardManager.primaryClip
                        ?.getItemAt(0)?.coerceToText(this)?.toString()

                    if (!text.isNullOrBlank()) {
                        clipboardHistory.remove(text)
                        clipboardHistory.add(0, text)
                        while (clipboardHistory.size > 10) {
                            clipboardHistory.removeAt(10)
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    override fun onCreateInputView(): View = makeKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        refreshKeyboard()
    }

    override fun onDestroy() {
        handler.removeCallbacks(backspaceRunnable)
        super.onDestroy()
    }

    private fun refreshKeyboard() {
        setInputView(makeKeyboard())
    }

    private fun makeKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(5), dp(4), dp(5))
            setBackgroundColor(Color.rgb(7, 8, 13))
        }

        val top = row(root)
        addWeighted(top, key(
            when (language) {
                0 -> "EN"
                1 -> "DE"
                else -> "বাংলা"
            }, Color.rgb(0, 75, 100)
        ) {
            language = (language + 1) % 3
            symbol = false
            emojiMode = false
            clipboardMode = false
            refreshKeyboard()
        }, 1.2f)

        addWeighted(top, key("🌐 Switch", Color.rgb(35, 38, 48)) {
            val manager = getSystemService(
                Context.INPUT_METHOD_SERVICE
            ) as InputMethodManager
            manager.showInputMethodPicker()
        }, 1.5f)

        addWeighted(top, key("📋", Color.rgb(35, 38, 48)) {
            clipboardMode = !clipboardMode
            emojiMode = false
            refreshKeyboard()
        }, 0.8f)

        addWeighted(top, key("😊", Color.rgb(35, 38, 48)) {
            emojiMode = !emojiMode
            clipboardMode = false
            refreshKeyboard()
        }, 0.8f)

        addSuggestions(root)

        if (clipboardMode) {
            showClipboard(root)
            addBottomRow(root)
            return root
        }

        if (emojiMode) {
            showEmoji(root)
            addBottomRow(root)
            return root
        }

        // স্থায়ী Number Row
        val numbers = row(root)
        "1234567890".forEach { ch ->
            addWeighted(numbers, key(ch.toString(), Color.rgb(28, 32, 42)) {
                typeText(ch.toString())
            }, 1f)
        }

        val rows = when (language) {
            1 -> if (symbol) listOf(
                "@#$%&-+()",
                "€£¥*\"':;!?="
            ) else listOf(
                "QWERTZUIOP",
                "ASDFGHJKL",
                "YXCVBNM"
            )

            2 -> if (symbol) listOf(
                "!@#$%^&*()",
                "-_=+[]{};:?"
            ) else listOf(
                "কখগঘঙচছজঝঞ",
                "টঠডঢণতথদধন",
                "পফবভমযরলশষস"
            )

            else -> if (symbol) listOf(
                "@#$%&-+()",
                "/*:;!?\"'="
            ) else listOf(
                "QWERTYUIOP",
                "ASDFGHJKL",
                "ZXCVBNM"
            )
        }

        rows.forEachIndexed { index, letters ->
            val r = row(root)

            if (index == 2) {
                addWeighted(r, key("⇧", Color.rgb(45, 48, 60)) {
                    shifted = !shifted
                    refreshKeyboard()
                }, 1.1f)
            }

            letters.forEach { ch ->
                val original = ch.toString()
                val output = if (language != 2) {
                    if (shifted) original.uppercase()
                    else original.lowercase()
                } else {
                    original
                }

                addWeighted(r, key(output, Color.rgb(24, 28, 37)) {
                    typeText(output)
                    if (shifted) {
                        shifted = false
                        refreshKeyboard()
                    }
                }, 1f)
            }

            if (index == 2) {
                addWeighted(r, key("⌫", Color.rgb(75, 25, 40), true) {
                    deleteOne()
                }, 1.2f)
            }
        }

        // বাংলা স্বরবর্ণ ও কার চিহ্ন
        if (language == 2 && !symbol) {
            addCharacterRow(root, listOf(
                "অ", "আ", "ই", "ঈ", "উ",
                "ঊ", "এ", "ঐ", "ও", "ঔ"
            ))

            addCharacterRow(root, listOf(
                "া", "ি", "ী", "ু", "ূ",
                "ৃ", "ে", "ৈ", "ো", "ৌ"
            ))

            addCharacterRow(root, listOf("ং", "ঃ", "ঁ", "্", "য়"))
        }

        // German special letters
        if (language == 1 && !symbol) {
            addCharacterRow(root, if (shifted) {
                listOf("Ä", "Ö", "Ü", "ẞ")
            } else {
                listOf("ä", "ö", "ü", "ß")
            })
        }

        addBottomRow(root)
        return root
    }

    private fun addSuggestions(root: LinearLayout) {
        val r = row(root)
        val before = currentInputConnection
            ?.getTextBeforeCursor(50, 0)?.toString().orEmpty()

        val prefix = before.takeLastWhile {
            it.isLetter()
        }

        val words = when (language) {
            0 -> listOf("hello", "thanks", "please", "good", "great")
            1 -> listOf("hallo", "danke", "bitte", "guten", "schön")
            else -> listOf("আমি", "তুমি", "আমার", "বাংলা", "ধন্যবাদ")
        }

        val suggestions = if (prefix.isBlank()) {
            words.take(3)
        } else {
            words.filter {
                it.startsWith(prefix, ignoreCase = true)
            }.take(3)
        }

        val shown = if (suggestions.isEmpty()) {
            listOf(prefix).filter { it.isNotBlank() }
        } else suggestions

        shown.forEach { word ->
            addWeighted(r, key(word, Color.rgb(18, 24, 34)) {
                if (prefix.isNotBlank()) {
                    currentInputConnection?.deleteSurroundingText(
                        prefix.length, 0
                    )
                }
                typeText(word)
                typeText(" ")
                refreshKeyboard()
            }, 1f)
        }
    }

    private fun addCharacterRow(
        root: LinearLayout,
        chars: List<String>
    ) {
        val r = row(root)
        chars.forEach { ch ->
            addWeighted(r, key(ch, Color.rgb(35, 28, 48)) {
                typeText(ch)
            }, 1f)
        }
    }

    private fun showEmoji(root: LinearLayout) {
        val emojis = listOf(
            "😀", "😁", "😂", "🤣", "😊", "😍", "🥰", "😘",
            "😎", "😭", "😡", "🤔", "😴", "🥳", "😇", "🤗",
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "💔",
            "👍", "👎", "👏", "🙏", "💪", "🔥", "✨", "🎉",
            "🐶", "🐱", "🐼", "🦁", "🐸", "🐵", "🦋", "🌸",
            "🍎", "🍕", "🍔", "⚽", "🏆", "🚗", "✈️", "🎮"
        )

        emojis.chunked(8).forEach { group ->
            val r = row(root)
            group.forEach { emoji ->
                addWeighted(r, key(emoji, Color.rgb(25, 30, 42)) {
                    typeText(emoji)
                }, 1f)
            }
        }
    }

    private fun showClipboard(root: LinearLayout) {
        if (clipboardHistory.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Clipboard history is empty"
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                textSize = 15f
            }
            root.addView(empty, LinearLayout.LayoutParams(-1, dp(70)))
            return
        }

        clipboardHistory.toList().forEach { item ->
            val r = row(root)
            addWeighted(r, key(
                item.take(24), Color.rgb(25, 35, 48)
            ) {
                typeText(item)
                clipboardMode = false
                refreshKeyboard()
            }, 1f)
        }
    }

    private fun addBottomRow(root: LinearLayout) {
        val bottom = row(root)

        addWeighted(bottom, key("?123", Color.rgb(40, 42, 52)) {
            symbol = !symbol
            emojiMode = false
            clipboardMode = false
            refreshKeyboard()
        }, 1f)

        addWeighted(bottom, key(",", Color.rgb(35, 38, 48)) {
            typeText(",")
        }, 0.7f)

        addWeighted(bottom, key("Space", Color.rgb(35, 38, 48)) {
            typeText(" ")
        }, 2.5f)

        addWeighted(bottom, key(".", Color.rgb(35, 38, 48)) {
            typeText(".")
        }, 0.7f)

        addWeighted(bottom, key("↵", Color.rgb(0, 90, 115)) {
            val connection = currentInputConnection
            val action = currentInputEditorInfo?.imeOptions
                ?.and(EditorInfo.IME_MASK_ACTION)

            if (action == EditorInfo.IME_ACTION_NONE ||
                action == EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                connection?.commitText("\n", 1)
            } else {
                connection?.performEditorAction(action)
            }
        }, 1f)
    }

    private fun deleteOne() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun typeText(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    private fun row(root: LinearLayout): LinearLayout {
        val r = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, dp(2))
        }

        root.addView(r, LinearLayout.LayoutParams(-1, -2))
        return r
    }

    private fun addWeighted(
        parent: LinearLayout,
        view: View,
        weight: Float
    ) {
        parent.addView(
            view,
            LinearLayout.LayoutParams(0, dp(43), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        )
    }

    private fun key(
        label: String,
        base: Int,
        repeat: Boolean = false,
        action: () -> Unit
    ): View {
        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = if (label.length > 3) 11f else 16f
            setTextColor(Color.WHITE)
            setPadding(dp(2), dp(5), dp(2), dp(5))

            background = GradientDrawable().apply {
                cornerRadius = dp(9).toFloat()
                setColor(base)
                setStroke(dp(1), Color.rgb(48, 52, 65))
            }

            elevation = dp(3).toFloat()

            var repeating = false

            setOnTouchListener { v, event ->
                val shape = v.background as? GradientDrawable

                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        repeating = false
                        val glow = rgb[rgbIndex++ % rgb.size]
                        shape?.setStroke(dp(2), glow)
                        shape?.setColor(Color.rgb(42, 46, 58))
                        v.scaleX = 0.96f
                        v.scaleY = 0.96f

                        if (repeat) {
                            handler.postDelayed({
                                repeating = true
                                backspaceRunnable.run()
                            }, 400)
                        }
                        true
                    }

                    MotionEvent.ACTION_UP -> {
                        handler.removeCallbacks(backspaceRunnable)
                        shape?.setStroke(dp(1), Color.rgb(48, 52, 65))
                        shape?.setColor(base)
                        v.scaleX = 1f
                        v.scaleY = 1f

                        performHapticFeedback(
                            HapticFeedbackConstants.KEYBOARD_TAP
                        )

                        if (!repeating) action()
                        true
                    }

                    MotionEvent.ACTION_CANCEL -> {
                        handler.removeCallbacks(backspaceRunnable)
                        v.scaleX = 1f
                        v.scaleY = 1f
                        true
                    }

                    else -> false
                }
            }
        }
    }
}
