
package com.gamex.keyboard

import android.inputmethodservice.InputMethodService
import android.content.Context
import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.MotionEvent
import android.view.HapticFeedbackConstants
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.TextView
import android.os.Handler
import android.os.Looper
import java.text.Normalizer

class GameXInputMethodService : InputMethodService() {

    private var language = 0
    private var shifted = false
    private var symbol = false
    private var emojiMode = false
    private var clipboardMode = false
    private var phoneticMode = false
    private var rgbIndex = 0
    private var phoneticBuffer = ""

    private val handler = Handler(Looper.getMainLooper())
    private val clipboardHistory = mutableListOf<String>()
    private lateinit var clipboardManager: ClipboardManager

    private val rgb = intArrayOf(
        Color.CYAN, Color.MAGENTA, Color.RED,
        Color.GREEN, Color.YELLOW, Color.BLUE
    )

    private val corrections = mapOf(
        "teh" to "the",
        "helo" to "hello",
        "dont" to "don't",
        "recieve" to "receive",
        "thier" to "their",
        "wierd" to "weird",
        "definately" to "definitely",
        "acheive" to "achieve",
        "hallo " to "Hallo ",
        "danke " to "Danke "
    )

    private val repeatDelete = object : Runnable {
        override fun run() {
            deleteOne()
            handler.postDelayed(this, 70)
        }
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density + 0.5f).toInt()

    override fun onCreate() {
        super.onCreate()

        clipboardManager = getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as ClipboardManager

        clipboardManager.addPrimaryClipChangedListener {
            try {
                val text = clipboardManager.primaryClip
                    ?.getItemAt(0)
                    ?.coerceToText(this)
                    ?.toString()

                if (!text.isNullOrBlank()) {
                    clipboardHistory.remove(text)
                    clipboardHistory.add(0, text)

                    while (clipboardHistory.size > 10) {
                        clipboardHistory.removeAt(10)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    override fun onCreateInputView(): View = makeKeyboard()

    override fun onStartInputView(
        info: EditorInfo?,
        restarting: Boolean
    ) {
        super.onStartInputView(info, restarting)
        phoneticBuffer = ""
        refreshKeyboard()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun refreshKeyboard() {
        setInputView(makeKeyboard())
    }

    // বাংলা ফোনেটিক রূপান্তর
    private val consonants = mapOf(
        "kh" to "খ", "gh" to "ঘ",
        "chh" to "ছ", "ch" to "চ",
        "jh" to "ঝ", "th" to "থ",
        "dh" to "ধ", "ph" to "ফ",
        "bh" to "ভ", "sh" to "শ",
        "ng" to "ং", "ny" to "ঞ",
        "kkh" to "ক্ষ", "ksh" to "ক্ষ",
        "k" to "ক", "g" to "গ",
        "j" to "জ", "t" to "ত",
        "d" to "দ", "n" to "ন",
        "p" to "প", "f" to "ফ",
        "b" to "ব", "m" to "ম",
        "r" to "র", "l" to "ল",
        "s" to "স", "h" to "হ",
        "y" to "য", "w" to "ও",
        "v" to "ভ", "z" to "জ",
        "R" to "ড়", "T" to "ট",
        "D" to "ড", "N" to "ণ"
    )

    private val vowelsIndependent = mapOf(
        "aa" to "আ", "ee" to "ঈ",
        "ii" to "ঈ", "uu" to "ঊ",
        "oo" to "ঊ", "oi" to "ঐ",
        "ou" to "ঔ", "ai" to "ঐ",
        "au" to "ঔ", "a" to "আ",
        "i" to "ই", "u" to "উ",
        "e" to "এ", "o" to "ও"
    )

    private val vowelsDependent = mapOf(
        "aa" to "া", "ee" to "ী",
        "ii" to "ী", "uu" to "ূ",
        "oo" to "ূ", "oi" to "ৈ",
        "ou" to "ৌ", "ai" to "ৈ",
        "au" to "ৌ", "a" to "া",
        "i" to "ি", "u" to "ু",
        "e" to "ে", "o" to "ো"
    )

    private fun transliterate(input: String): String {
        val s = input.lowercase()
        val output = StringBuilder()
        var index = 0
        var lastConsonant = false
        var lastVowel = false

        while (index < s.length) {
            val remaining = s.substring(index)

            if (remaining.startsWith("ng")) {
                if (lastConsonant && !lastVowel) {
                    output.append("্")
                }
                output.append("ং")
                lastConsonant = false
                lastVowel = false
                index += 2
                continue
            }

            val vowelKey = vowelsIndependent.keys
                .sortedByDescending { it.length }
                .firstOrNull { remaining.startsWith(it) }

            if (vowelKey != null) {
                output.append(
                    if (lastConsonant) {
                        vowelsDependent[vowelKey]
                    } else {
                        vowelsIndependent[vowelKey]
                    }
                )
                lastConsonant = false
                lastVowel = true
                index += vowelKey.length
                continue
            }

            val consonantKey = consonants.keys
                .sortedByDescending { it.length }
                .firstOrNull { remaining.startsWith(it) }

            if (consonantKey != null) {
                if (lastConsonant && !lastVowel) {
                    output.append("্")
                }
                output.append(consonants[consonantKey])
                lastConsonant = true
                lastVowel = false
                index += consonantKey.length
                continue
            }

            output.append(s[index])
            lastConsonant = false
            lastVowel = false
            index++
        }

        return Normalizer.normalize(
            output.toString(), Normalizer.Form.NFC
        )
    }

    private fun updatePhonetic() {
        if (phoneticBuffer.isNotEmpty()) {
            currentInputConnection?.setComposingText(
                transliterate(phoneticBuffer), 1
            )
        }
    }

    private fun finishPhonetic() {
        if (phoneticBuffer.isNotEmpty()) {
            currentInputConnection?.finishComposingText()
            phoneticBuffer = ""
        }
    }

    private fun typeLetter(text: String) {
        if (language == 2 && phoneticMode) {
            phoneticBuffer += text.lowercase()
            updatePhonetic()
        } else {
            typeText(text)
        }
    }

    private fun typeText(text: String) {
        finishPhonetic()
        currentInputConnection?.commitText(text, 1)
    }

    private fun typeSpace() {
        if (language == 2 && phoneticMode) {
            finishPhonetic()
            currentInputConnection?.commitText(" ", 1)
        } else {
            applyCorrection()
            currentInputConnection?.commitText(" ", 1)
        }
    }

    private fun applyCorrection() {
        val before = currentInputConnection
            ?.getTextBeforeCursor(40, 0)
            ?.toString() ?: return

        val word = before.takeLastWhile { it.isLetter() }
        val replacement = corrections[word.lowercase()] ?: return

        currentInputConnection?.deleteSurroundingText(
            word.length, 0
        )
        currentInputConnection?.commitText(replacement, 1)
    }

    private fun deleteOne() {
        if (language == 2 && phoneticMode &&
            phoneticBuffer.isNotEmpty()
        ) {
            phoneticBuffer = phoneticBuffer.dropLast(1)
            if (phoneticBuffer.isEmpty()) {
                currentInputConnection?.commitText("", 1)
            } else {
                updatePhonetic()
            }
        } else {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }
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
            finishPhonetic()
            language = (language + 1) % 3
            symbol = false
            emojiMode = false
            clipboardMode = false
            refreshKeyboard()
        }, 1.2f)

        addWeighted(top, key(
            "🌐", Color.rgb(35, 38, 48)
        ) {
            finishPhonetic()
            val manager = getSystemService(
                Context.INPUT_METHOD_SERVICE
            ) as InputMethodManager
            manager.showInputMethodPicker()
        }, 0.8f)

        addWeighted(top, key(
            if (phoneticMode) "ফোনেটিক" else "অক্ষর",
            Color.rgb(35, 38, 48)
        ) {
            if (language == 2) {
                finishPhonetic()
                phoneticMode = !phoneticMode
                refreshKeyboard()
            }
        }, 1.2f)

        addWeighted(top, key(
            "📋", Color.rgb(35, 38, 48)
        ) {
            finishPhonetic()
            clipboardMode = !clipboardMode
            emojiMode = false
            refreshKeyboard()
        }, 0.8f)

        addWeighted(top, key(
            "😊", Color.rgb(35, 38, 48)
        ) {
            finishPhonetic()
            emojiMode = !emojiMode
            clipboardMode = false
            refreshKeyboard()
        }, 0.8f)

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

        addSuggestions(root)

        val numberRow = row(root)
        "1234567890".forEach { ch ->
            addWeighted(numberRow, key(
                ch.toString(), Color.rgb(28, 32, 42)
            ) {
                typeText(ch.toString())
            }, 1f)
        }

        val rows = when {
            language == 2 && phoneticMode && !symbol ->
                listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

            language == 2 && !phoneticMode && !symbol ->
                listOf(
                    "কখগঘঙচছজঝঞ",
                    "টঠডঢণতথদধন",
                    "পফবভমযরলশষস"
                )

            language == 1 && !symbol ->
                listOf("QWERTZUIOP", "ASDFGHJKL", "YXCVBNM")

            language == 0 && !symbol ->
                listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

            else -> listOf(
                "@#$%&-+()",
                "/*:;!?\"'="
            )
        }

        rows.forEachIndexed { index, letters ->
            val r = row(root)

            if (index == 2) {
                addWeighted(r, key(
                    "⇧", Color.rgb(45, 48, 60)
                ) {
                    shifted = !shifted
                    refreshKeyboard()
                }, 1.1f)
            }

            letters.forEach { ch ->
                val original = ch.toString()
                val output = if (
                    language != 2 || phoneticMode
                ) {
                    if (shifted) original.uppercase()
                    else original.lowercase()
                } else original

                addWeighted(r, key(
                    output, Color.rgb(24, 28, 37)
                ) {
                    typeLetter(output)
                    if (shifted) {
                        shifted = false
                        refreshKeyboard()
                    }
                }, 1f)
            }

            if (index == 2) {
                addWeighted(r, key(
                    "⌫", Color.rgb(75, 25, 40), true
                ) {
                    deleteOne()
                }, 1.2f)
            }
        }

        if (language == 2 && !phoneticMode && !symbol) {
            addCharacterRow(root, listOf(
                "অ", "আ", "ই", "ঈ", "উ",
                "ঊ", "এ", "ঐ", "ও", "ঔ"
            ))

            addCharacterRow(root, listOf(
                "া", "ি", "ী", "ু", "ূ",
                "ৃ", "ে", "ৈ", "ো", "ৌ"
            ))

            addCharacterRow(root, listOf(
                "ং", "ঃ", "ঁ", "্", "য়", "ৎ"
            ))
        }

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

        val words = when (language) {
            0 -> listOf("hello", "thanks", "please")
            1 -> listOf("hallo", "danke", "bitte")
            else -> listOf("আমি", "তুমি", "বাংলা")
        }

        words.forEach { word ->
            addWeighted(r, key(
                word, Color.rgb(18, 24, 34)
            ) {
                finishPhonetic()
                typeText(word)
                typeText(" ")
            }, 1f)
        }
    }

    private fun addCharacterRow(
        root: LinearLayout,
        chars: List<String>
    ) {
        val r = row(root)

        chars.forEach { ch ->
            addWeighted(r, key(
                ch, Color.rgb(35, 28, 48)
            ) {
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
                addWeighted(r, key(
                    emoji, Color.rgb(25, 30, 42)
                ) {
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

            root.addView(
                empty,
                LinearLayout.LayoutParams(-1, dp(70))
            )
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

        addWeighted(bottom, key(
            "?123", Color.rgb(40, 42, 52)
        ) {
            finishPhonetic()
            symbol = !symbol
            emojiMode = false
            clipboardMode = false
            refreshKeyboard()
        }, 1f)

        addWeighted(bottom, key(
            ",", Color.rgb(35, 38, 48)
        ) {
            typeText(",")
        }, 0.7f)

        addWeighted(bottom, key(
            "Space", Color.rgb(35, 38, 48)
        ) {
            typeSpace()
        }, 2.5f)

        addWeighted(bottom, key(
            ".", Color.rgb(35, 38, 48)
        ) {
            typeText(".")
        }, 0.7f)

        addWeighted(bottom, key(
            "↵", Color.rgb(0, 90, 115)
        ) {
            finishPhonetic()

            val action = currentInputEditorInfo?.imeOptions
                ?.and(EditorInfo.IME_MASK_ACTION)
                ?: EditorInfo.IME_ACTION_NONE

            if (action == EditorInfo.IME_ACTION_NONE ||
                action == EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                currentInputConnection?.commitText("\n", 1)
            } else {
                currentInputConnection?.performEditorAction(action)
            }
        }, 1f)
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
            LinearLayout.LayoutParams(0, dp(40), weight).apply {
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
            textSize = if (label.length > 4) 10f else 16f
            setTextColor(Color.WHITE)
            setPadding(dp(2), dp(5), dp(2), dp(5))

            background = GradientDrawable().apply {
                cornerRadius = dp(9).toFloat()
                setColor(base)
                setStroke(dp(1), Color.rgb(48, 52, 65))
            }

            elevation = dp(3).toFloat()

            var repeating = false
            var holdRunnable: Runnable? = null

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
                            holdRunnable = Runnable {
                                repeating = true
                                deleteOne()
                                handler.postDelayed(repeatDelete, 70)
                            }
                            handler.postDelayed(holdRunnable!!, 400)
                        }
                        true
                    }

                    MotionEvent.ACTION_UP -> {
                        holdRunnable?.let {
                            handler.removeCallbacks(it)
                        }
                        handler.removeCallbacks(repeatDelete)

                        shape?.setStroke(
                            dp(1), Color.rgb(48, 52, 65)
                        )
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
                        holdRunnable?.let {
                            handler.removeCallbacks(it)
                        }
                        handler.removeCallbacks(repeatDelete)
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
