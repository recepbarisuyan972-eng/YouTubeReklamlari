package com.firex.emoji.keyboard

import android.content.ClipData
import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class FirexImeService : InputMethodService() {
    private val red = Color.rgb(255, 35, 55)
    private val dark = Color.rgb(8, 8, 10)
    private val tile = Color.rgb(22, 22, 25)
    private var shifted = false
    private var symbols = false
    private var stickerPage = true

    private data class Sticker(val title: String, val resource: String, val fileName: String)
    private val stickers = listOf(
        Sticker("MAL", "firex_mal", "firex_mal.png"),
        Sticker("Nah", "firex_nah", "firex_nah.png"),
        Sticker("Sinirli", "firex_angry", "firex_angry.png"),
        Sticker("Şapkalı", "firex_cap", "firex_cap.png"),
        Sticker("Üzgün", "firex_sad", "firex_sad.png"),
        Sticker("Kuru kafa", "firex_skull", "firex_skull.png")
    )

    override fun onCreateInputView(): View = buildKeyboard()

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(5), dp(5), dp(5))
            setBackgroundColor(dark)
        }
        root.addView(buildTopBar(), LinearLayout.LayoutParams(-1, dp(42)))
        if (stickerPage) root.addView(buildStickerStrip(), LinearLayout.LayoutParams(-1, dp(82)))
        if (symbols) {
            addKeyRow(root, listOf("1","2","3","4","5","6","7","8","9","0"))
            addKeyRow(root, listOf("@","#","₺","%","&","-","+","(",")","/"))
            addKeyRow(root, listOf("?123","*","\"","'",":",";","!","?","ABC","⌫"))
        } else {
            addKeyRow(root, listOf("q","w","e","r","t","y","u","ı","o","p","ğ","ü"))
            addKeyRow(root, listOf("a","s","d","f","g","h","j","k","l","ş","i"), horizontalInset = 5)
            addKeyRow(root, listOf("⇧","z","x","c","v","b","n","m","ö","ç","⌫"))
        }
        root.addView(buildBottomRow(), LinearLayout.LayoutParams(-1, dp(49)))
        return root
    }

    private fun buildTopBar(): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        row.addView(textButton("⌨", 19) { stickerPage = false; setInputView(buildKeyboard()) }, weight(0.8f, 40))
        row.addView(textButton("☺", 19) { stickerPage = !stickerPage; setInputView(buildKeyboard()) }, weight(0.8f, 40))
        val brand = TextView(this).apply {
            text = "♛ FIREX EMOJI"
            textSize = 15f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = keyBackground(true)
        }
        row.addView(brand, weight(2.1f, 40))
        row.addView(textButton("GIF", 14) { Toast.makeText(this, "GIF bölümü sonraki sürümde", Toast.LENGTH_SHORT).show() }, weight(0.8f, 40))
        row.addView(textButton("⚙", 18) { Toast.makeText(this, "FIREX Emoji Klavye", Toast.LENGTH_SHORT).show() }, weight(0.8f, 40))
        return row
    }

    private fun buildStickerStrip(): View {
        val scroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        stickers.forEach { sticker ->
            val frame = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = keyBackground(false)
                setPadding(dp(3), dp(3), dp(3), dp(3))
                setOnClickListener { sendSticker(sticker) }
            }
            val id = resources.getIdentifier(sticker.resource, "drawable", packageName)
            val image = ImageView(this).apply {
                if (id != 0) setImageResource(id)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = sticker.title
            }
            frame.addView(image, LinearLayout.LayoutParams(dp(64), dp(58)))
            row.addView(frame, LinearLayout.LayoutParams(dp(72), dp(72)).apply {
                setMargins(dp(3), dp(3), dp(3), dp(3))
            })
        }
        val more = textButton("＋", 25) { Toast.makeText(this, "6 FIREX sticker hazır", Toast.LENGTH_SHORT).show() }
        row.addView(more, LinearLayout.LayoutParams(dp(58), dp(70)))
        scroll.addView(row)
        return scroll
    }

    private fun addKeyRow(parent: LinearLayout, keys: List<String>, horizontalInset: Int = 0) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(horizontalInset), dp(2), dp(horizontalInset), dp(2))
        }
        keys.forEach { key ->
            val special = key.length > 1 || key == "⇧" || key == "⌫"
            val button = textButton(key, if (key.length > 1) 14 else 20) { handleKey(key) }
            row.addView(button, LinearLayout.LayoutParams(0, dp(48), if (special) 1.35f else 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            })
        }
        parent.addView(row, LinearLayout.LayoutParams(-1, dp(52)))
    }

    private fun buildBottomRow(): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        row.addView(textButton(if (symbols) "ABC" else "?123", 14) {
            symbols = !symbols; setInputView(buildKeyboard())
        }, weight(1.25f, 46))
        row.addView(textButton("☺", 20) { stickerPage = !stickerPage; setInputView(buildKeyboard()) }, weight(0.8f, 46))
        row.addView(textButton(",", 20) { currentInputConnection?.commitText(",", 1) }, weight(0.6f, 46))
        row.addView(textButton("♛  FIREX  ♛", 16) { currentInputConnection?.commitText(" ", 1) }, weight(3.4f, 46))
        row.addView(textButton(".", 20) { currentInputConnection?.commitText(".", 1) }, weight(0.6f, 46))
        row.addView(textButton("↵", 22) { handleKey("ENTER") }, weight(1.25f, 46))
        return row
    }

    private fun handleKey(key: String) {
        val connection = currentInputConnection ?: return
        when (key) {
            "⇧" -> { shifted = !shifted; setInputView(buildKeyboard()) }
            "⌫" -> connection.deleteSurroundingText(1, 0)
            "ENTER" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
                if (action != 0 && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) connection.performEditorAction(action)
                else connection.commitText("\n", 1)
            }
            "?123" -> { symbols = true; setInputView(buildKeyboard()) }
            "ABC" -> { symbols = false; setInputView(buildKeyboard()) }
            else -> {
                val value = if (shifted && key.length == 1) key.uppercase(Locale("tr", "TR")) else key
                connection.commitText(value, 1)
                if (shifted) { shifted = false; setInputView(buildKeyboard()) }
            }
        }
    }

    private fun sendSticker(sticker: Sticker) {
        val connection = currentInputConnection
        if (connection == null) {
            Toast.makeText(this, "Önce bir mesaj yazma alanına dokun", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val uri = stickerUri(sticker)
            val description = ClipDescription(sticker.title, arrayOf("image/png"))
            val info = InputContentInfo(uri, description, null)
            val accepted = connection.commitContent(
                info,
                InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                Bundle()
            )
            if (accepted) {
                Toast.makeText(this, "Sticker gönderildi", Toast.LENGTH_SHORT).show()
            } else {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(ClipData.newUri(contentResolver, "FIREX sticker", uri))
                currentInputEditorInfo?.packageName?.let {
                    grantUriPermission(it, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                Toast.makeText(this, "Bu alan sticker eklemeyi desteklemiyor; pano bağlantısı kopyalandı", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Sticker eklenemedi: ${e.message ?: "uygulama desteği yok"}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stickerUri(sticker: Sticker): Uri {
        val folder = File(cacheDir, "stickers").apply { mkdirs() }
        val file = File(folder, sticker.fileName)
        if (!file.exists()) {
            val id = resources.getIdentifier(sticker.resource, "drawable", packageName)
            require(id != 0) { "Sticker kaynağı bulunamadı" }
            val bitmap = BitmapFactory.decodeResource(resources, id) ?: error("Sticker okunamadı")
            FileOutputStream(file).use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
            bitmap.recycle()
        }
        return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
    }

    private fun textButton(text: String, size: Int, action: () -> Unit): TextView = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = keyBackground(text.contains("FIREX"))
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
    }

    private fun keyBackground(highlight: Boolean): GradientDrawable = GradientDrawable().apply {
        orientation = GradientDrawable.Orientation.TOP_BOTTOM
        colors = intArrayOf(if (highlight) Color.rgb(50, 12, 18) else tile, Color.rgb(12, 12, 14))
        setStroke(if (highlight) dp(2) else dp(1), if (highlight) red else Color.rgb(110, 35, 42))
        cornerRadius = dp(10).toFloat()
    }

    private fun weight(value: Float, height: Int): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(0, dp(height), value).apply { setMargins(dp(2), dp(1), dp(2), dp(1)) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
