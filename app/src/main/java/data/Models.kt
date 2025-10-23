package com.test.a5ch3.data

data class Thread(
    val id: String,
    val title: String,
    val resCount: Int,
    val momentum: Int,
    val lastPostTime: Long
)

data class Board(
    val id: String,
    val name: String,
    val url: String,
    val baseUrl: String = "https://machi.5ch.net"
)