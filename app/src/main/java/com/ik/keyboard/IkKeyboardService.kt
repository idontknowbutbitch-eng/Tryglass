package com.ik.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class IkKeyboardService : InputMethodService() {
    private var shifted = false
    private var symbols = false

    override fun onEvaluateInputViewShown(): Boolean = true

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(8), dp(6), dp(8))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(19, 29, 45), Color.rgb(40, 37, 59), Color.rgb(18, 31, 43))
            ).apply { cornerRadius = dp(18).toFloat() }
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(286))
        }
        val brand = TextView(this).apply {
            text = "ik.     ✦"
            setTextColor(Color.WHITE)
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, 0, 0)
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, dp(28)))

        if (!symbols) {
            addKeyRow(root, listOf("q","w","e","r","t","y","u","i","o","p"))
            addKeyRow(root, listOf("a","s","d","f","g","h","j","k","l"), dp(13))
            addActionRow(root, listOf("⇧","z","x","c","v","b","n","m","⌫"))
        } else {
            addKeyRow(root, listOf("1","2","3","4","5","6","7","8","9","0"))
            addKeyRow(root, listOf("@","#","$","%","&","-","+","(",")","/"))
            addKeyRow(root, listOf("*","'",";",":","!","?"), dp(28))
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        addSpecial(bottom, if (symbols) "ABC" else "123", 1.25f) {
            symbols = !symbols
            setInputView(onCreateInputView())
        }
        addSpecial(bottom, ",", .8f) { commitText(",") }
        addSpecial(bottom, "English (US)", 4.2f) { commitText(" ") }
        addSpecial(bottom, ".", .8f) { commitText(".") }
        addSpecial(bottom, "↵", 1.2f) { sendEnter() }
        root.addView(bottom, LinearLayout.LayoutParams(-1, dp(48)))
        return root
    }

    private fun addKeyRow(root: LinearLayout, keys: List<String>, inset: Int = 0) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(inset, 0, inset, 0)
        }
        keys.forEach { key ->
            addKey(row, if (shifted) key.uppercase() else key, 1f, action = {
                commitText(if (shifted) key.uppercase() else key)
                if (shifted) shifted = false
            })
        }
        root.addView(row, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(5) })
    }

    private fun addActionRow(root: LinearLayout, keys: List<String>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        keys.forEach { key ->
            val weight = if (key == "⇧" || key == "⌫") 1.35f else 1f
            addKey(row, key, weight, action = {
                when (key) {
                    "⇧" -> { shifted = !shifted; setInputView(onCreateInputView()) }
                    "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                    else -> {
                        commitText(if (shifted) key.uppercase() else key)
                        if (shifted) { shifted = false; setInputView(onCreateInputView()) }
                    }
                }
            })
        }
        root.addView(row, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(5) })
    }

    private fun addSpecial(row: LinearLayout, label: String, weight: Float, action: () -> Unit) {
        addKey(row, label, weight, action, small = true)
    }

    private fun addKey(row: LinearLayout, label: String, weight: Float, action: () -> Unit, small: Boolean = false) {
        val key = TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = if (small) 12f else 19f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(11).toFloat()
                setColor(if (small) 0x665D6A80 else 0x557F91A8)
                setStroke(dp(1), 0x447FFFFFFF.toInt())
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            val lp = LinearLayout.LayoutParams(0, dp(43), weight)
            lp.setMargins(dp(2), dp(2), dp(2), dp(2))
            layoutParams = lp
        }
        row.addView(key)
    }

    private fun commitText(value: String) {
        currentInputConnection?.commitText(value, 1)
    }

    private fun sendEnter() {
        val connection = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(0xff) ?: 0
        if (action != 0) connection.performEditorAction(action)
        else {
            connection.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
            connection.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
