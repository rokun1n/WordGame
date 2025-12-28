package com.example.wordsearchgame.models

data class Player(
    val name: String,
    var wordsFound: Int = 0,
    var timeTaken: Long = 0
)