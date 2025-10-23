package com.test.a5ch3

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import androidx.lifecycle.lifecycleScope
import com.test.a5ch3.data.ThreadRepository
import com.test.a5ch3.data.Board
import com.test.a5ch3.data.Thread
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private var currentThreads: List<Thread> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        val titleView = TextView(this).apply {
            text = "スレッド一覧"
            textSize = 20f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        root.addView(titleView)

        val loadButton = Button(this).apply {
            text = "スレッド取得"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }
        root.addView(loadButton)

        val listView = ListView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(listView)

        val flowButton = Button(this).apply {
            text = "コメント流し開始"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }
        root.addView(flowButton)

        setContentView(root)

        // スレッド取得
        loadButton.setOnClickListener {
            lifecycleScope.launch {
                val repo = ThreadRepository()
                val board = Board("liveall", "test", "", "http://machi.5ch.net")
                val res = repo.getThreadsWithCache(board, useCache = false)

                res.onSuccess { threads ->
                    currentThreads = threads
                    val items = threads.map { "${it.title} (${it.resCount})" }
                    val adapter = ArrayAdapter(
                        this@MainActivity,
                        android.R.layout.simple_list_item_1,
                        items
                    )
                    listView.adapter = adapter
                }
            }
        }

        // コメント流し開始
        flowButton.setOnClickListener {
            if (currentThreads.isEmpty()) {
                Toast.makeText(this, "スレッドを先に取得してください", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // シンプルなコメント流し表示
            val flowWindow = FrameLayout(this).apply {
                setBackgroundColor(android.graphics.Color.argb(50, 0, 0, 0))
            }

            val textView = TextView(this).apply {
                text = currentThreads.joinToString("\n") {
                    ">> ${it.title}"
                }
                textSize = 14f
                setTextColor(android.graphics.Color.WHITE)
                setPadding(16, 16, 16, 16)
            }
            flowWindow.addView(textView)

            val dialog = android.app.AlertDialog.Builder(this)
                .setView(flowWindow)
                .setTitle("コメント流し中...")
                .setNegativeButton("閉じる", null)
                .show()

            val settingsButton = Button(this).apply {
                text = "⚙ 設定"
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 16 }
                setOnClickListener {
                    val intent = Intent(this@MainActivity, SettingsActivity::class.java)
                    startActivity(intent)
                }
            }
            root.addView(settingsButton, 1)  // タイトルの下に追加
        }
    }
}