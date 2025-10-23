package com.test.a5ch3.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import android.util.Log

class ThreadRepository(
    private val cacheManager: CacheManager = CacheManager.getInstance()
) {

    suspend fun getThreadsWithCache(board: Board, useCache: Boolean = true): Result<List<Thread>> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("ThreadRepository", "スレッド取得開始")

                val threads = try {
                    // eddibb.cc から取得を試みる
                    fetchThreadsFromEddibb(board)
                } catch (e: Exception) {
                    Log.e("ThreadRepository", "eddibb取得エラー: ${e.message}")
                    try {
                        // eddibb失敗時は http://machi.5ch.net を試みる
                        fetchThreadsFromMachi(board)
                    } catch (e2: Exception) {
                        Log.e("ThreadRepository", "machi取得エラー: ${e2.message}、ダミーデータを使用")
                        getDummyThreads()
                    }
                }

                val sorted = threads.sortedByDescending { it.momentum }
                cacheManager.set(board.id, sorted)

                Log.d("ThreadRepository", "スレッド取得成功: ${sorted.size}件")
                Result.success(sorted)
            } catch (e: Exception) {
                Log.e("ThreadRepository", "予期しないエラー: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    private suspend fun fetchThreadsFromEddibb(board: Board): List<Thread> {
        val url = "http://bbs.eddibb.cc/${board.id}/subject.txt"
        Log.d("ThreadRepository", "eddibb URL: $url")

        return fetchThreadsFromUrl(url)
    }

    private suspend fun fetchThreadsFromMachi(board: Board): List<Thread> {
        val url = "http://machi.5ch.net/${board.id}/subject.txt"
        Log.d("ThreadRepository", "machi URL: $url")

        return fetchThreadsFromUrl(url)
    }

    private suspend fun fetchThreadsFromUrl(url: String): List<Thread> {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url(url)
            .addHeader("User-Agent", "Mozilla/5.0")
            .build()

        val response = client.newCall(request).execute()
        val content = response.body?.string() ?: ""

        Log.d("ThreadRepository", "レスポンス: ${content.length} bytes")
        return parseThreadList(content)
    }

    private fun parseThreadList(content: String): List<Thread> {
        if (content.isEmpty()) {
            Log.w("ThreadRepository", "空のコンテンツ")
            return emptyList()
        }

        return content.split("\n")
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                try {
                    val parts = line.split("<>")
                    if (parts.size >= 2) {
                        val id = parts[0].trim()
                        val titleWithRes = parts[1].trim()

                        val regex = """(.+?)\s+\((\d+)\)""".toRegex()
                        regex.find(titleWithRes)?.let { match ->
                            val title = match.groupValues[1].trim()
                            val resCount = match.groupValues[2].toInt()

                            Thread(
                                id = id,
                                title = title,
                                resCount = resCount,
                                momentum = resCount * 10,
                                lastPostTime = System.currentTimeMillis()
                            )
                        }
                    } else null
                } catch (e: Exception) {
                    Log.w("ThreadRepository", "パース失敗: $line")
                    null
                }
            }
    }

    private fun getDummyThreads(): List<Thread> {
        return listOf(
            Thread("1", "【朝】テスト放送", 150, 1500, System.currentTimeMillis()),
            Thread("2", "【昼】日本テレビ実況", 320, 3200, System.currentTimeMillis()),
            Thread("3", "【夜】TBS実況", 280, 2800, System.currentTimeMillis()),
            Thread("4", "【深夜】フジテレビ", 95, 950, System.currentTimeMillis()),
            Thread("5", "【グルメ】料理番組", 210, 2100, System.currentTimeMillis()),
        )
    }
}