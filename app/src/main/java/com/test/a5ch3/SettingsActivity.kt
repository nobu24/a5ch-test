package com.test.a5ch3

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        val titleView = TextView(this).apply {
            text = "BBSMENU 設定"
            textSize = 20f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        root.addView(titleView)

        val urlInput = EditText(this).apply {
            hint = "BBSMENU URL を入力"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        root.addView(urlInput)

        val saveButton = Button(this).apply {
            text = "保存"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        root.addView(saveButton)

        val infoView = TextView(this).apply {
            text = "例: http://bbs.eddibb.cc\nまたは https://open2ch.net/bbsmenu.html"
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        root.addView(infoView)

        setContentView(root)

        val settingsManager = SettingsManager(this)

        // 現在の URL を読み込み
        lifecycleScope.launch {
            settingsManager.bbsMenuUrl.collect { url ->
                urlInput.setText(url)
            }
        }

        // 保存ボタン
        saveButton.setOnClickListener {
            val url = urlInput.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "URL を入力してください", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                settingsManager.saveBbsMenuUrl(url)
                Toast.makeText(this@SettingsActivity, "保存しました", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}