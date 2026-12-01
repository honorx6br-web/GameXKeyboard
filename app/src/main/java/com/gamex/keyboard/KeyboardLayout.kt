
package com.gamex.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class KeyboardLayout(private val context: Context) {

    private fun dp(value: Int): Int {
        return (value * context.resources.displayMetrics.density + 0.5f).toInt()
    }

    companion object {
        const val KEY_HEIGHT = 48
        const val ROW_HEIGHT = 54
        const val KEY_MARGIN = 3
        const val KEYBOARD_HEIGHT_PERCENT = 0.42f

        const val BACKGROUND_COLOR = 0xFF080C16.toInt()
        const val KEY_COLOR = 0xFF192438.toInt()
        const val KEY_BORDER_COLOR = 0xFF42516A.toInt()
        const val TEXT_COLOR = Color.WHITE
        const val ACCENT_COLOR = 0xFF00E5FF.toInt()
    }

    fun createKeyboard(): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(7), dp(6), dp(7))
            setBackgroundColor(BACKGROUND_COLOR)

            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (context.resources.displayMetrics.heightPixels *
                    KEYBOARD_HEIGHT_PERCENT).toInt()
            )
        }
    }

    fun createRow(): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ROW_HEIGHT)
            )
        }
    }

    fun createKey(
        label: String,
        weight: Float = 1f,
        special: Boolean = false
    ): TextView {

        val key = TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = if (special) 13f else 18f
            setTextColor(TEXT_COLOR)
            typeface = Typeface.create(
                "sans-serif-medium",
                Typeface.BOLD
            )

            background = createKeyBackground(
                if (special) 0xFF202D43.toInt() else KEY_COLOR
            )

            elevation = dp(4).toFloat()
            isClickable = true
            isFocusable = true

            setPadding(
                dp(2),
                dp(4),
                dp(2),
                dp(4)
            )
        }

        key.layoutParams = LinearLayout.LayoutParams(
            0,
            dp(KEY_HEIGHT),
            weight
        ).apply {
            setMargins(
                dp(KEY_MARGIN),
                dp(2),
                dp(KEY_MARGIN),
                dp(2)
            )
        }

        return key
    }

    fun createKeyBackground(
        color: Int = KEY_COLOR
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(9).toFloat()
            setColor(color)
            setStroke(
                dp(1),
                KEY_BORDER_COLOR
            )
        }
    }

    fun addKey(
        row: LinearLayout,
        label: String,
        weight: Float = 1f,
        special: Boolean = false,
        onClick: (() -> Unit)? = null
    ): TextView {

        val key = createKey(
            label,
            weight,
            special
        )

        onClick?.let { action ->
            key.setOnClickListener {
                action()
            }
        }

        row.addView(key)

        return key
    }

    fun addNumberRow(
        parent: LinearLayout,
        onKeyClick: (String) -> Unit
    ) {
        val row = createRow()

        "1234567890".forEach { digit ->
            addKey(
                row,
                digit.toString()
            ) {
                onKeyClick(digit.toString())
            }
        }

        parent.addView(row)
    }

    fun addCharacterRow(
        parent: LinearLayout,
        characters: List<String>,
        onKeyClick: (String) -> Unit
    ) {
        val row = createRow()

        characters.forEach { character ->
            addKey(
                row,
                character
            ) {
                onKeyClick(character)
            }
        }

        parent.addView(row)
    }

    fun addBottomRow(
        parent: LinearLayout,
        onShift: () -> Unit,
        onSpace: () -> Unit,
        onBackspace: () -> Unit,
        onEnter: () -> Unit
    ) {
        val row = createRow()

        addKey(
            row,
            "⇧",
            1f,
            true,
            onShift
        )

        addKey(
            row,
            "SPACE",
            3f,
            true,
            onSpace
        )

        addKey(
            row,
            "⌫",
            1f,
            true,
            onBackspace
        )

        addKey(
            row,
            "↵",
            1f,
            true,
            onEnter
        )

        parent.addView(row)
    }

    fun clear(parent: LinearLayout) {
        parent.removeAllViews()
    }

    fun getKeyboardHeight(): Int {
        return (
            context.resources.displayMetrics.heightPixels *
                KEYBOARD_HEIGHT_PERCENT
            ).toInt()
    }
}
