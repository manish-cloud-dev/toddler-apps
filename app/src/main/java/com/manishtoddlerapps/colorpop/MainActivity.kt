package com.manishtoddlerapps.colorpop

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private var textToSpeech: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
        }
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.getDefault()
            }
        }

        setContentView(createScreen())
    }

    private fun createScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(226, 237, 255), Color.rgb(244, 231, 255), Color.rgb(222, 248, 242))
            )
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        root.setOnApplyWindowInsetsListener { view, insets ->
            view.setPadding(
                insets.systemWindowInsetLeft + dp(20),
                insets.systemWindowInsetTop + dp(12),
                insets.systemWindowInsetRight + dp(20),
                insets.systemWindowInsetBottom + dp(12)
            )
            insets
        }

        val title = TextView(this).apply {
            text = "Color Pop"
            textSize = 34f
            setTextColor(Color.rgb(48, 48, 82))
            typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
            gravity = Gravity.CENTER
            contentDescription = "Color Pop. Tap a color to hear its name."
        }
        root.addView(title, LinearLayout.LayoutParams(-1, dp(52)))

        val instruction = TextView(this).apply {
            text = "Tap a color!"
            textSize = 20f
            setTextColor(Color.rgb(91, 91, 122))
            gravity = Gravity.CENTER
        }
        root.addView(instruction, LinearLayout.LayoutParams(-1, dp(38)))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.argb(82, 255, 255, 255))
                cornerRadius = dp(32).toFloat()
                setStroke(dp(2), Color.argb(150, 255, 255, 255))
            }
            setPadding(dp(10), dp(10), dp(10), dp(10))
            elevation = dp(8).toFloat()
        }
        root.addView(panel, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(10)
            bottomMargin = dp(12)
        })

        val colors = listOf(
            ColorChoice("Red", 0xFFFF5C68.toInt(), 0xFFE93652.toInt(), Color.WHITE),
            ColorChoice("Blue", 0xFF579BFF.toInt(), 0xFF3972EE.toInt(), Color.WHITE),
            ColorChoice("Yellow", 0xFFFFD166.toInt(), 0xFFFFAE42.toInt(), 0xFF503600.toInt()),
            ColorChoice("Green", 0xFF46D6A0.toInt(), 0xFF20B982.toInt(), Color.WHITE)
        )
        for (rowIndex in 0..1) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            panel.addView(row, LinearLayout.LayoutParams(-1, 0, 1f))
            for (columnIndex in 0..1) {
                val choice = colors[rowIndex * 2 + columnIndex]
                val button = SquareButton(this).apply {
                    text = choice.name
                    textSize = 27f
                    typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
                    setTextColor(choice.textColor)
                    gravity = Gravity.CENTER
                    isAllCaps = false
                    isHapticFeedbackEnabled = true
                    contentDescription = "${choice.name} button. Double tap to hear ${choice.name.lowercase(Locale.getDefault())}."
                    background = GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        intArrayOf(choice.lightColor, choice.darkColor)
                    ).apply {
                        shape = GradientDrawable.OVAL
                        setStroke(dp(3), Color.argb(180, 255, 255, 255))
                    }
                    elevation = dp(7).toFloat()
                    setOnClickListener {
                        it.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        textToSpeech?.speak(
                            choice.name,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "color-${choice.name.lowercase(Locale.ROOT)}"
                        )
                    }
                }
                row.addView(button, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                    setMargins(dp(7), dp(7), dp(7), dp(7))
                })
            }
        }

        val footer = TextView(this).apply {
            text = "Touch a big button to hear the color"
            textSize = 15f
            setTextColor(Color.rgb(91, 91, 122))
            gravity = Gravity.CENTER
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, dp(30)))
        return root
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        super.onDestroy()
    }

    private data class ColorChoice(
        val name: String,
        val lightColor: Int,
        val darkColor: Int,
        val textColor: Int
    )

    private class SquareButton(activity: Activity) : Button(activity) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val width = MeasureSpec.getSize(widthMeasureSpec)
            val height = MeasureSpec.getSize(heightMeasureSpec)
            val side = minOf(width, height)
            val squareSpec = MeasureSpec.makeMeasureSpec(side, MeasureSpec.EXACTLY)
            super.onMeasure(squareSpec, squareSpec)
        }
    }
}
