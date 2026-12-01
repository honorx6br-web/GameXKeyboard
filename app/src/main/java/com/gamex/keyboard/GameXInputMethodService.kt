
package com.gamex.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.widget.LinearLayout
import android.widget.TextView

class GameXInputMethodService : InputMethodService() {

    private var language = 0
    private var shifted = false
    private var symbol = false
    private var rgbIndex = 0

    private val rgb = intArrayOf(
        Color.CYAN, Color.MAGENTA, Color.RED,
        Color.GREEN, Color.YELLOW, Color.BLUE
    )

    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    override fun onCreateInputView(): View = makeKeyboard()

    private fun makeKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(8), dp(5), dp(8))
            setBackgroundColor(Color.rgb(7, 8, 12))
        }

        val top = row(root)

        listOf("EN", "DE", "বাংলা").forEachIndexed { i, label ->
            addWeighted(
                top,
                key(
                    label,
                    if (language == i) Color.rgb(0, 100, 130)
                    else Color.rgb(27, 30, 38)
                ) {
                    language = i
                    symbol = false
                    requestRefresh()
                },
                1f
            )
        }

        val rows = when (language) {
            1 -> if (symbol) listOf(
                "1234567890",
                "@#$%&-+()",
                "€£¥*\"':;!?ß"
            ) else listOf(
                "QWERTZUIOP",
                "ASDFGHJKL",
                "YXCVBNM"
            )

            2 -> if (symbol) listOf(
                "১২৩৪৫৬৭৮৯০",
                "!@#$%^&*()",
                "-_=+[]{}"
            ) else listOf(
                "কখগঘঙচছজঝঞ",
                "টঠডঢণতথদধন",
                "পফবভমযরলশষস"
            )

            else -> if (symbol) listOf(
                "1234567890",
                "@#$%&-+()",
                "/*:;!?\"'"
            ) else listOf(
                "QWERTYUIOP",
                "ASDFGHJKL",
                "ZXCVBNM"
            )
        }

        rows.forEachIndexed { index, letters ->
            val r = row(root)

            if (index == 2) {
                addWeighted(
                    r,
                    key("⇧", Color.rgb(40, 45, 55)) {
                        shifted = !shifted
                        requestRefresh()
                    },
                    1.2f
                )
            }

            letters.toList().forEach { char ->
                val original = char.toString()
                val output = if (shifted && language != 2)
                    original.uppercase()
                else if (!shifted && language != 2)
                    original.lowercase()
                else original

                addWeighted(
                    r,
                    key(output, Color.rgb(23, 26, 33)) {
                        typeText(output)
                        shifted = false
                        if (language != 2) requestRefresh()
                    },
                    1f
                )
            }

            if (index == 2) {
                addWeighted(
                    r,
                    key("⌫", Color.rgb(65, 25, 35)) {
                        currentInputConnection?.deleteSurroundingText(1, 0)
                    },
                    1.2f
                )
            }
        }

        if (language == 1 && !symbol) {
            val special = row(root)

            listOf("ä", "ö", "ü", "ß", "Ä", "Ö", "Ü").forEach {
                addWeighted(
                    special,
                    key(it, Color.rgb(35, 28, 45)) {
                        typeText(if (shifted) it.uppercase() else it)
                    },
                    1f
                )
            }
        }

        val bottom = row(root)

        addWeighted(
            bottom,
            key("?123", Color.rgb(35, 38, 45)) {
                symbol = !symbol
                requestRefresh()
            },
            1f
        )

        addWeighted(
            bottom,
            key("😊", Color.rgb(35, 38, 45)) {
                typeText("😊")
            },
            1f
        )

        addWeighted(
            bottom,
            key("🌐", Color.rgb(0, 60, 75)) {
                language = (language + 1) % 3
                symbol = false
                requestRefresh()
            },
            1f
        )

        addWeighted(
            bottom,
            key("Space", Color.rgb(35, 38, 45)) {
                typeText(" ")
            },
            2.5f
        )

        addWeighted(
            bottom,
            key("↵", Color.rgb(0, 90, 115)) {
                currentInputConnection?.performEditorAction(
                    EditorInfo.IME_ACTION_DONE
                )
            },
            1f
        )

        return root
    }

    private fun requestRefresh() {
        setInputView(makeKeyboard())
    }

    private fun row(root: LinearLayout): LinearLayout {
        val r = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, dp(3))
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
            LinearLayout.LayoutParams(0, dp(46), weight)
        )
    }

    private fun key(
        label: String,
        base: Int,
        action: () -> Unit
    ): View {
        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = if (label.length > 2) 12f else 17f
            setTextColor(Color.WHITE)
            setPadding(dp(2), dp(8), dp(2), dp(8))

            val shape = GradientDrawable().apply {
                cornerRadius = dp(9).toFloat()
                setColor(base)
                setStroke(dp(1), Color.rgb(48, 52, 62))
            }

            background = shape
            elevation = dp(4).toFloat()

            layoutParams = LinearLayout.LayoutParams(
                0, dp(46), 1f
            ).apply {
                setMargins(dp(2), dp(2), dp(2), dp(3))
            }

            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        val c = rgb[rgbIndex++ % rgb.size]
                        (v.background as? GradientDrawable)?.setStroke(dp(2), c)
                        (v.background as? GradientDrawable)
                            ?.setColor(Color.rgb(42, 46, 55))
                        v.scaleX = 0.96f
                        v.scaleY = 0.96f
                        v.elevation = dp(1).toFloat()
                        true
                    }

                    MotionEvent.ACTION_UP -> {
                        (v.background as? GradientDrawable)
                            ?.setStroke(dp(1), Color.rgb(48, 52, 62))
                        v.scaleX = 1f
                        v.scaleY = 1f
                        v.elevation = dp(4).toFloat()

                        performHapticFeedback(
                            HapticFeedbackConstants.KEYBOARD_TAP
                        )
                        action()
                        true
                    }

                    MotionEvent.ACTION_CANCEL -> {
                        v.scaleX = 1f
                        v.scaleY = 1f
                        v.elevation = dp(4).toFloat()
                        true
                    }

                    else -> false
                }
            }
        }
    }

    private fun typeText(text: String) {
        currentInputConnection?.commitText(text, 1)
    }
}
