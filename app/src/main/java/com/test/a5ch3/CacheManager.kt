package com.test.a5ch3.data

class CacheManager private constructor() {
    private val cache = mutableMapOf<String, Pair<List<Thread>, Long>>()
    private val duration = 5 * 60 * 1000L

    fun get(boardId: String): List<Thread>? {
        val (threads, time) = cache[boardId] ?: return null
        return if (System.currentTimeMillis() - time < duration) threads else null
    }

    fun set(boardId: String, threads: List<Thread>) {
        cache[boardId] = threads to System.currentTimeMillis()
    }

    fun clear() = cache.clear()

    companion object {
        private var instance: CacheManager? = null
        fun getInstance() = instance ?: CacheManager().also { instance = it }
    }
}