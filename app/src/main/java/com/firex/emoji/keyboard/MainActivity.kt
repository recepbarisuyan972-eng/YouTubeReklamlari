package com.firex.emoji.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val red = Color.rgb(255, 35, 55)
    private val dark = Color.rgb(10, 10, 12)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(28))
            setBackgroundColor(dark)
        }
        val title = TextView(this).apply {
            text = "♛  FIREX\nEMOJI KLAVYE"
            setTextColor(Color.WHITE)
            textSize = 30f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Türkçe Q  •  6 özel sticker  •  Kırmızı neon tema"
            setTextColor(Color.LTGRAY)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(28))
        }
        val enable = Button(this).apply {
            text = "KLAVYEYİ ETKİNLEŞTİR"
            setTextColor(Color.WHITE)
            textSize = 14f
            background = buttonBg()
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }
        val choose = Button(this).apply {
            text = "FIREX'İ SEÇ"
            setTextColor(Color.WHITE)
            textSize = 14f
            background = buttonBg()
            setOnClickListener {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        }
        val note = TextView(this).apply {
            text = "Kurulum: Önce klavyeyi etkinleştir, sonra FIREX'i seç.\n\nNot: Sticker gönderimi, hedef uygulamanın görsel içerik eklemeyi desteklemesine bağlıdır. Harf tuşları normal metin olarak çalışır."
            setTextColor(Color.GRAY)
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(22), dp(8), 0)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, dp(110)))
        root.addView(subtitle)
        root.addView(enable, LinearLayout.LayoutParams(-1, dp(54)))
        root.addView(choose, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(12) })
        root.addView(note)
        setContentView(root)
    }

    private fun buttonBg(): GradientDrawable = GradientDrawable().apply {
        setColor(Color.rgb(25, 13, 15))
        setStroke(dp(2), red)
        cornerRadius = dp(16).toFloat()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
