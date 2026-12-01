package com.lumera.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.view.inputmethod.InputConnection

class LumeraInputMethod : InputMethodService() {
    private val rows = listOf(
        listOf("Q","W","E","R","T","Y","U","I","O","P"),
        listOf("A","S","D","F","G","H","J","K","L"),
        listOf("⇧","Z","X","C","V","B","N","M","⌫"),
        listOf("?123",",","☻","SPACE",".","↵")
    )

    // Long-press alternatives gathered from the user's previously approved LÚMÉRA groups.
    private val variants = mapOf(
        "A" to listOf("À","Á","Â","Ã","Ä","Å","Æ","Ā","Ă","ª","Ą"),
        "B" to listOf("Ɓ","b"),
        "C" to listOf("Ç","Ć","Ĉ","Č","Č̣","C"),
        "D" to listOf("Ð","Ď","Ɗ","Ḍ","đ","ď","ð"),
        "E" to listOf("È","É","Ê","Ë","Ē","Ė","Ę","Ě","Ĕ","Ə","Ɛ","Ẹ","e"),
        "F" to listOf("F","f"),
        "G" to listOf("ʻ","Ĝ","Ģ","Ğ","Ɣ","Ǧ","g"),
        "H" to listOf("Ĥ","Ḥ","H","h"),
        "I" to listOf("Ì","Í","Î","Ï","Ī","Į","İ","Ị","ı","ị","i"),
        "J" to listOf("J̌","J̣̌","Ĵ","j"),
        "K" to listOf("Ķ","Ƙ","K"),
        "L" to listOf("Ĺ","Ļ","Ľ","Ł","L·","L"),
        "N" to listOf("N̈","Ñ","Ń","Ņ","Ň","ŉ","Ŋ","Ɲ","Ṅ","n"),
        "O" to listOf("Oʻ","Ò","Ó","Ô","Õ","Ö","Ø","Ō","Ŏ","Ő","Œ","Ɔ","Ơ","Ọ","º"),
        "R" to listOf("Ŕ","Ř","Ṛ","R","r"),
        "S" to listOf("ẞ","§","Ś","Ŝ","Š","Ṣ̌","Ş","Ș","Ṣ","S"),
        "T" to listOf("Þ","Ť","Ŧ","Ț","Ţ","Ṭ"),
        "U" to listOf("Ù","Ú","Û","Ü","Ū","Ŭ","Ů","Ű","Ų","Ư","Ụ"),
        "W" to listOf("Ŵ","Ẁ","Ẃ","Ẅ"),
        "X" to listOf("X̌"),
        "Y" to listOf("Ÿ","Ý","Ỳ","Ƴ","Ŷ","y"),
        "Z" to listOf("Ź","Ż","Ž","Ẓ̌")
    )

    private var shifted = false
    private var symbols = false
    private lateinit var root: LinearLayout

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 8, 5, 8)
            setBackgroundColor(Color.rgb(235, 238, 242))
        }
        renderKeyboard()
        return root
    }

    private fun renderKeyboard() {
        root.removeAllViews()
        val activeRows = if (symbols) {
            listOf(
                listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","$","%","&","-","+","(",")","/"),
                listOf("Ə","Ɛ","Ɓ","Ɗ","Ɣ","Ɲ","Ŋ","Ɔ","Þ","§"),
                listOf("ABC",",","SPACE",".","⌫","↵")
            )
        } else rows

        activeRows.forEachIndexed { index, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { label ->
                val button = Button(this).apply {
                    text = when (label) {
                        "SPACE" -> "English / LÚMÉRA"
                        else -> if (shifted && label.length == 1) label.uppercase() else label
                    }
                    isAllCaps = false
                    textSize = if (label == "SPACE") 12f else 17f
                    setTextColor(Color.rgb(25, 30, 38))
                    typeface = Typeface.DEFAULT_BOLD
                    background = rounded(if (label in listOf("↵","⌫","⇧","?123","ABC")) Color.rgb(194, 207, 224) else Color.WHITE)
                    setPadding(1, 0, 1, 0)
                    minWidth = 0
                    minHeight = dp(46)
                    layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                        setMargins(2, 3, 2, 3)
                    }
                    setOnClickListener { handleKey(label) }
                    setOnLongClickListener {
                        showVariants(this, label)
                        true
                    }
                }
                line.addView(button)
            }
            root.addView(line, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        val hint = TextView(this).apply {
            text = "LÚMÉRA • اضغط مطولًا على الحرف لعرض أشكاله"
            textSize = 11f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, dp(2))
        }
        root.addView(hint)
    }

    private fun handleKey(key: String) {
        when (key) {
            "⇧" -> { shifted = !shifted; renderKeyboard() }
            "?123" -> { symbols = true; renderKeyboard() }
            "ABC" -> { symbols = false; renderKeyboard() }
            "SPACE" -> currentInputConnection?.commitText(" ", 1)
            "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
            "↵" -> currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
            "☻" -> currentInputConnection?.commitText("☺", 1)
            else -> {
                val out = if (shifted) key.uppercase() else key
                currentInputConnection?.commitText(out, 1)
                if (shifted) { shifted = false; renderKeyboard() }
            }
        }
    }

    private fun showVariants(anchor: View, key: String) {
        val options = variants[key.uppercase()] ?: return
        val popup = PopupMenu(this, anchor)
        options.distinct().forEach { option -> popup.menu.add(option) }
        popup.setOnMenuItemClickListener {
            currentInputConnection?.commitText(it.title, 1)
            true
        }
        popup.show()
    }

    private fun rounded(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(8).toFloat()
        setStroke(dp(1), Color.rgb(215, 220, 228))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
