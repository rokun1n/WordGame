package com.example.wordsearchgame.models

data class WordPosition(
    val word: String,
    val startRow: Int,
    val startCol: Int,
    val endRow: Int,
    val endCol: Int,
    var isFound: Boolean = false
)