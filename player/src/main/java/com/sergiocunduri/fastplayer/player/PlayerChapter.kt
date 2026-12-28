package com.sergiocunduri.fastplayer.player

data class PlayerChapter(
    val index: Int,
    val title: String,
    val startTimeMs: Long,
    val endTimeMs: Long?
)
