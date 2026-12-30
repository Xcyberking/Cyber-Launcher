package com.cyberos.launcher.gestures

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.TextView
import com.cyberos.launcher.core.model.KeyboardThemeStyle
import com.cyberos.launcher.core.prefs.LauncherPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Real, selectable Android Soft Keyboard (InputMethodService) bundled with CYBER OS Launcher.
 * Features QWERTY, Shift/Caps, Symbols (?123), Emoji row, Space, Backspace, Enter/Search,
 * haptic feedback, and themes synced directly with LauncherSettings.keyboardTheme.
 */
class CyberKeyboardService : InputMethodService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var currentTheme: KeyboardThemeStyle = KeyboardThemeStyle.AMOLED_BLUE
    private var isShifted: Boolean = false
    private var isSymbols: Boolean = false
    private var showEmojis: Boolean = false
    private var rootContainer: LinearLayout? = null

    override fun onCreate() {
        super.onCreate()
        serviceScope.launch {
            LauncherPreferencesRepository.getInstance(this@CyberKeyboardService).settingsFlow.collect { s ->
                if (currentTheme != s.keyboardTheme) {
                    currentTheme = s.keyboardTheme
                    rebuildKeyboard()
                }
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onCreateInputView(): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(dp(6), dp(8), dp(6), dp(12))
        }
        rootContainer = container
        rebuildKeyboard()
        return container
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        rebuildKeyboard()
    }

    private fun rebuildKeyboard() {
        val container = rootContainer ?: return
        container.removeAllViews()

        val palette = paletteFor(currentTheme)
        container.setBackgroundColor(palette.bg)

        // Top toolbar row: emojis + brand badge + numbers toggle hint
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), dp(6))
        }
        val toolbarEmojis = listOf("😊", "😂", "🔥", "❤️", "👍", "⚡", "🎉", "😎")
        topRow.addView(createToolChip("☺", palette) {
            showEmojis = !showEmojis
            rebuildKeyboard()
        })
        toolbarEmojis.take(6).forEach { emoji ->
            topRow.addView(createToolChip(emoji, palette) {
                currentInputConnection?.commitText(emoji, 1)
            })
        }
        topRow.addView(createToolChip("⌨", palette) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        })
        container.addView(topRow)

        if (showEmojis) {
            val emojiRows = listOf(
                listOf("😀", "😁", "😂", "🤣", "😊", "😍", "🤩", "😎"),
                listOf("🔥", "⚡", "💎", "🚀", "🌟", "✨", "💯", "👑"),
                listOf("❤️", "💙", "💜", "💚", "🤍", "🖤", "👍", "🙏"),
                listOf("ABC", "🎉", "🎶", "📱", "💻", "🔒", "⌫", "↵")
            )
            emojiRows.forEach { row ->
                val rowView = newRow()
                row.forEach { key ->
                    rowView.addView(createKeyButton(key, 1f, palette, isSpecial = key in listOf("ABC", "⌫", "↵")) {
                        when (key) {
                            "ABC" -> { showEmojis = false; rebuildKeyboard() }
                            "⌫" -> deleteBackward()
                            "↵" -> sendEnter()
                            else -> currentInputConnection?.commitText(key, 1)
                        }
                    })
                }
                container.addView(rowView)
            }
            return
        }

        val rows = if (isSymbols) {
            listOf(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"),
                listOf("*", "\"", "'", ":", ";", "!", "?", "%", "⌫")
            )
        } else {
            listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫")
            )
        }

        rows.forEachIndexed { idx, keys ->
            val rowView = newRow()
            if (idx == 1 && !isSymbols) {
                rowView.setPadding(dp(18), dp(2), dp(18), dp(2))
            }
            keys.forEach { raw ->
                val label = when {
                    raw == "⇧" -> if (isShifted) "⬆" else "⇧"
                    raw == "⌫" -> "⌫"
                    isShifted && !isSymbols -> raw.uppercase()
                    else -> raw
                }
                val isSpecial = raw == "⇧" || raw == "⌫"
                val weight = if (isSpecial) 1.35f else 1f
                rowView.addView(createKeyButton(label, weight, palette, isSpecial) {
                    when (raw) {
                        "⇧" -> {
                            isShifted = !isShifted
                            rebuildKeyboard()
                        }
                        "⌫" -> deleteBackward()
                        else -> {
                            currentInputConnection?.commitText(label, 1)
                            if (isShifted) {
                                isShifted = false
                                rebuildKeyboard()
                            }
                        }
                    }
                })
            }
            container.addView(rowView)
        }

        // Bottom row: ?123 | , | Space | . | Enter
        val bottomRow = newRow()
        bottomRow.addView(createKeyButton(if (isSymbols) "ABC" else "?123", 1.4f, palette, true) {
            isSymbols = !isSymbols
            rebuildKeyboard()
        })
        bottomRow.addView(createKeyButton(",", 0.9f, palette, false) {
            currentInputConnection?.commitText(",", 1)
        })
        bottomRow.addView(createKeyButton("CYBER OS", 4.0f, palette, false, isSpace = true) {
            currentInputConnection?.commitText(" ", 1)
        })
        bottomRow.addView(createKeyButton(".", 0.9f, palette, false) {
            currentInputConnection?.commitText(".", 1)
        })
        bottomRow.addView(createKeyButton("↵", 1.5f, palette, isAccent = true) {
            sendEnter()
        })
        container.addView(bottomRow)
    }

    private fun deleteBackward() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun sendEnter() {
        val ic = currentInputConnection ?: return
        val handled = ic.performEditorAction(currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_DONE)
        if (!handled) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun newRow(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        setPadding(0, dp(2), 0, dp(2))
    }

    private fun createToolChip(text: String, palette: KbPalette, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            this.text = text
            setTextColor(palette.fg)
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            layoutParams = LinearLayout.LayoutParams(0, dp(34), 1f).apply {
                setMargins(dp(2), 0, dp(2), 0)
            }
            background = roundedDrawable(palette.keyBg, dp(10).toFloat(), palette.border)
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onClick()
            }
        }
    }

    private fun createKeyButton(
        label: String,
        weight: Float,
        palette: KbPalette,
        isSpecial: Boolean = false,
        isAccent: Boolean = false,
        isSpace: Boolean = false,
        onClick: () -> Unit
    ): TextView {
        val bgColor = when {
            isAccent -> palette.accent
            isSpecial -> palette.specialBg
            else -> palette.keyBg
        }
        val fgColor = when {
            isAccent -> Color.WHITE
            isSpace -> palette.fgMuted
            else -> palette.fg
        }
        return TextView(this).apply {
            text = label
            setTextColor(fgColor)
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isSpace) 12f else if (label.length > 2) 13f else 18f)
            layoutParams = LinearLayout.LayoutParams(0, dp(48), weight).apply {
                setMargins(dp(3), dp(2), dp(3), dp(2))
            }
            background = roundedDrawable(bgColor, dp(12).toFloat(), if (isAccent) palette.accent else palette.border)
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onClick()
            }
        }
    }

    private fun roundedDrawable(fill: Int, radius: Float, stroke: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fill)
            cornerRadius = radius
            setStroke(dp(1), stroke)
        }
    }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()

    private data class KbPalette(
        val bg: Int,
        val keyBg: Int,
        val specialBg: Int,
        val accent: Int,
        val fg: Int,
        val fgMuted: Int,
        val border: Int
    )

    private fun paletteFor(style: KeyboardThemeStyle): KbPalette = when (style) {
        KeyboardThemeStyle.AMOLED_BLUE -> KbPalette(
            bg = Color.parseColor("#000000"),
            keyBg = Color.parseColor("#111827"),
            specialBg = Color.parseColor("#0D1B35"),
            accent = Color.parseColor("#2563EB"),
            fg = Color.WHITE,
            fgMuted = Color.parseColor("#60A5FA"),
            border = Color.parseColor("#1E293B")
        )
        KeyboardThemeStyle.RAINBOW_DARK -> KbPalette(
            bg = Color.parseColor("#050507"),
            keyBg = Color.parseColor("#14121E"),
            specialBg = Color.parseColor("#231934"),
            accent = Color.parseColor("#EC4899"),
            fg = Color.WHITE,
            fgMuted = Color.parseColor("#38BDF8"),
            border = Color.parseColor("#6366F1")
        )
        KeyboardThemeStyle.IOS_DARK -> KbPalette(
            bg = Color.parseColor("#0E0F13"),
            keyBg = Color.parseColor("#23252C"),
            specialBg = Color.parseColor("#17191E"),
            accent = Color.parseColor("#3B82F6"),
            fg = Color.WHITE,
            fgMuted = Color.parseColor("#94A3B8"),
            border = Color.parseColor("#2E313A")
        )
        KeyboardThemeStyle.SAGE_MINT -> KbPalette(
            bg = Color.parseColor("#131F18"),
            keyBg = Color.parseColor("#213227"),
            specialBg = Color.parseColor("#19281F"),
            accent = Color.parseColor("#34D399"),
            fg = Color.parseColor("#F0FDF4"),
            fgMuted = Color.parseColor("#86EFAC"),
            border = Color.parseColor("#3F624D")
        )
        KeyboardThemeStyle.LIGHT_CLEAN -> KbPalette(
            bg = Color.parseColor("#E5E7EB"),
            keyBg = Color.parseColor("#FFFFFF"),
            specialBg = Color.parseColor("#CBD5E1"),
            accent = Color.parseColor("#2563EB"),
            fg = Color.parseColor("#0F172A"),
            fgMuted = Color.parseColor("#475569"),
            border = Color.parseColor("#CBD5E1")
        )
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_INPUT_METHODS
            ).orEmpty()
            return enabled.contains(CyberKeyboardService::class.java.name)
        }
    }
}
