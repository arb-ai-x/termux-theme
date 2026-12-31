package com.arbaix.termuxtheme

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

private data class Theme(
    val name: String,
    val background: String,
    val foreground: String,
    val cursor: String,
    val accent: String,
    val colors: List<String>,
)

class MainActivity : Activity() {
    private val themes = listOf(
        Theme(
            "ليلي", "#11111B", "#CDD6F4", "#F5C2E7", "#7C5CFC",
            listOf(
                "#45475A", "#F38BA8", "#A6E3A1", "#F9E2AF",
                "#89B4FA", "#F5C2E7", "#94E2D5", "#BAC2DE",
                "#585B70", "#F38BA8", "#A6E3A1", "#F9E2AF",
                "#89B4FA", "#F5C2E7", "#94E2D5", "#A6ADC8",
            ),
        ),
        Theme(
            "محيط", "#0B1D2A", "#D9F0FF", "#63D6C5", "#19A7A0",
            listOf(
                "#193549", "#FF5874", "#A2E57B", "#FFD166",
                "#5CC8FF", "#DDA0DD", "#63D6C5", "#D9F0FF",
                "#2B5068", "#FF7188", "#B5F28D", "#FFE08A",
                "#80D9FF", "#E8B1E8", "#7DE5D2", "#FFFFFF",
            ),
        ),
        Theme(
            "غروب", "#20121E", "#F5DDEB", "#FFB86C", "#D87935",
            listOf(
                "#4B3447", "#FF6B81", "#A8D672", "#FFD166",
                "#7AA2F7", "#DDA0DD", "#72D6C9", "#E7C7D9",
                "#65465E", "#FF8294", "#B9E486", "#FFDC80",
                "#91B2FF", "#E7B4E7", "#8BE3D7", "#FFF0F7",
            ),
        ),
        Theme(
            "نعناع", "#10221E", "#D6F5E9", "#8FE3B0", "#218C69",
            listOf(
                "#354F45", "#FF7B83", "#8FE3B0", "#E9D985",
                "#79C9C1", "#C7A3E6", "#73D6C2", "#D6F5E9",
                "#45675A", "#FF9298", "#A3EBC0", "#F0E39C",
                "#91D9D2", "#D4B7EB", "#8BE2CE", "#F4FFF9",
            ),
        ),
        Theme(
            "هكر أحمر", "#120A0A", "#F5EAEA", "#FF3333", "#D62828",
            listOf(
                "#503333", "#FF3333", "#72D572", "#E8C547",
                "#5CA9FF", "#D879D8", "#45D6B0", "#F5EAEA",
                "#704848", "#FF5C5C", "#91E391", "#F2D66D",
                "#80B9FF", "#E69BE6", "#67E5C2", "#FFFFFF",
            ),
        ),
    )

    private lateinit var preview: LinearLayout
    private lateinit var themeButtons: List<Button>
    private lateinit var saveButton: Button
    private lateinit var favoritesSection: LinearLayout
    private lateinit var favoritesRow: LinearLayout
    private var favoriteThemeIndexes = mutableSetOf<Int>()
    private var selectedThemeIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(17, 17, 27)
        window.navigationBarColor = Color.rgb(17, 17, 27)
        val preferences = getSharedPreferences("theme_preferences", Context.MODE_PRIVATE)
        favoriteThemeIndexes = preferences.getStringSet("favorites", emptySet())
            .orEmpty()
            .mapNotNull(String::toIntOrNull)
            .filter { it in themes.indices }
            .toMutableSet()
        selectedThemeIndex = preferences.getInt("selected_theme", 0).coerceIn(themes.indices)
        buildScreen()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            background = rounded("#11111B", 0)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(page)
        }

        page.addView(label("ألوان Termux", 28, "#F5C2E7", bold = true))
        page.addView(label("اختار ثيمك وشوف شكله قبل التطبيق", 15, "#A6ADC8", top = 6))
        page.addView(sectionTitle("الثيمات الجاهزة", top = 28))

        val choices = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        themeButtons = themes.mapIndexed { index, theme ->
            Button(this).apply {
                text = theme.name
                isAllCaps = false
                textSize = 14f
                setTextColor(Color.WHITE)
                background = rounded(theme.accent, dp(16))
                setPadding(dp(10), 0, dp(10), 0)
                minWidth = dp(100)
                minHeight = dp(44)
                stateListAnimator = null
                setOnClickListener { selectTheme(index) }
                choices.addView(this, LinearLayout.LayoutParams(dp(108), dp(44)).apply {
                    marginStart = dp(4)
                    marginEnd = dp(4)
                })
            }
        }
        page.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(choices)
        }, marginTop(10))

        favoritesSection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        favoritesSection.addView(sectionTitle("المفضّلة", 22))
        favoritesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        favoritesSection.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(favoritesRow)
        }, marginTop(8))
        page.addView(favoritesSection)

        preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            elevation = dp(4).toFloat()
        }
        page.addView(preview, marginTop(18))
        page.addView(sectionTitle("لوحة الألوان", top = 24))

        val hint = label(
            "اضغط «نسخ أمر التطبيق»، ثم الصق الأمر في Termux واضغط Enter.",
            14,
            "#A6ADC8",
            top = 8,
        )
        page.addView(hint)

        saveButton = Button(this).apply {
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { toggleFavorite() }
        }
        page.addView(saveButton, marginTop(18).apply { height = dp(48) })

        val applyButton = Button(this).apply {
            text = "نسخ أمر التطبيق"
            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)
            background = rounded("#7C5CFC", dp(14))
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { copyApplyCommand() }
        }
        page.addView(applyButton, marginTop(10).apply { height = dp(54) })

        setContentView(scroll)
        selectTheme(selectedThemeIndex, animate = false)
        renderFavorites()
    }

    private fun selectTheme(index: Int, animate: Boolean = true) {
        selectedThemeIndex = index
        val theme = themes[index]
        getSharedPreferences("theme_preferences", Context.MODE_PRIVATE)
            .edit()
            .putInt("selected_theme", index)
            .apply()
        themeButtons.forEachIndexed { buttonIndex, button ->
            button.background = rounded(themes[buttonIndex].accent, dp(16))
            button.alpha = if (buttonIndex == index) 1f else 0.55f
        }
        saveButton.background = rounded(theme.accent, dp(14))
        saveButton.text = if (index in favoriteThemeIndexes) "★ محفوظ في المفضّلة" else "☆ احفظ الثيم"
        renderFavorites()

        if (animate && ::preview.isInitialized) {
            preview.animate().cancel()
            preview.animate()
                .alpha(0.35f)
                .scaleX(0.98f)
                .scaleY(0.98f)
                .setDuration(100)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .withEndAction {
                    renderPreview(theme)
                    preview.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(180)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .start()
                }
                .start()
        } else {
            renderPreview(theme)
        }
    }

    private fun toggleFavorite() {
        if (!favoriteThemeIndexes.add(selectedThemeIndex)) {
            favoriteThemeIndexes.remove(selectedThemeIndex)
        }
        getSharedPreferences("theme_preferences", Context.MODE_PRIVATE)
            .edit()
            .putStringSet("favorites", favoriteThemeIndexes.map(Int::toString).toSet())
            .apply()
        selectTheme(selectedThemeIndex, animate = false)
        Toast.makeText(
            this,
            if (selectedThemeIndex in favoriteThemeIndexes) "تم حفظ الثيم" else "تمت إزالة الثيم من المفضّلة",
            Toast.LENGTH_SHORT,
        ).show()
    }

    private fun renderFavorites() {
        if (!::favoritesSection.isInitialized) return
        favoritesRow.removeAllViews()
        favoriteThemeIndexes.sorted().forEach { index ->
            val theme = themes[index]
            favoritesRow.addView(Button(this).apply {
                text = theme.name
                isAllCaps = false
                setTextColor(Color.WHITE)
                background = rounded(theme.accent, dp(14))
                setOnClickListener { selectTheme(index) }
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
            })
        }
        favoritesSection.visibility = if (favoriteThemeIndexes.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun renderPreview(theme: Theme) {
        preview.removeAllViews()
        preview.background = rounded(theme.background, dp(18))
        preview.addView(terminalLine("~  Termux", theme.foreground, 13, bold = true))
        preview.addView(terminalLine("user@termux:~ \$", theme.colors[2], 15, bold = true), marginTop(14))
        preview.addView(terminalLine("مرحباً بك 👋", theme.foreground, 14), marginTop(6))
        preview.addView(terminalLine("غيّر ألوان الطرفية بسهولة", theme.colors[6], 13), marginTop(3))

        val swatches = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
        theme.colors.forEach { color ->
            val swatch = View(this).apply {
                background = rounded(color, dp(5))
                contentDescription = color
            }
            swatches.addView(swatch, LinearLayout.LayoutParams(0, dp(22), 1f).apply {
                marginStart = dp(2)
                marginEnd = dp(2)
            })
        }
        preview.addView(swatches, marginTop(16))
    }

    private fun copyApplyCommand() {
        val command = themes[selectedThemeIndex].asShellCommand()
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Termux theme command", command))
        Toast.makeText(this, "تم نسخ الأمر. الصقه في Termux واضغط Enter.", Toast.LENGTH_LONG).show()
    }

    private fun Theme.asShellCommand(): String {
        val properties = buildString {
            appendLine("background=$background")
            appendLine("foreground=$foreground")
            appendLine("cursor=$cursor")
            colors.forEachIndexed { index, color -> appendLine("color$index=$color") }
        }.trimEnd()

        return "mkdir -p \"\$HOME/.termux\" && cat > \"\$HOME/.termux/colors.properties\" <<'TERMUX_THEME'\n" +
            properties +
            "\nTERMUX_THEME\n"
    }

    private fun sectionTitle(text: String, top: Int): TextView =
        label(text, 18, "#F5C2E7", bold = true, top = top)

    private fun terminalLine(text: String, color: String, size: Int, bold: Boolean = false) =
        label(text, size, color, bold = bold).apply {
            typeface = Typeface.MONOSPACE
        }

    private fun label(
        text: String,
        size: Int,
        color: String,
        bold: Boolean = false,
        top: Int = 0,
    ) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(Color.parseColor(color))
        if (bold) setTypeface(typeface, Typeface.BOLD)
        gravity = Gravity.CENTER_VERTICAL
        if (top > 0) {
            layoutParams = marginTop(top)
        }
    }

    private fun rounded(color: String, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = radius.toFloat()
        }

    private fun marginTop(top: Int) =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(top) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
