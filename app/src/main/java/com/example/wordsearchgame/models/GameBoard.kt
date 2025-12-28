package com.example.wordsearchgame.models

data class GameBoard(
    val size: Int,
    val grid: Array<CharArray>,
    val wordsToFind: List<WordPosition>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as GameBoard
        if (size != other.size) return false
        if (!grid.contentDeepEquals(other.grid)) return false
        if (wordsToFind != other.wordsToFind) return false
        return true
    }

    override fun hashCode(): Int {
        var result = size
        result = 31 * result + grid.contentDeepHashCode()
        result = 31 * result + wordsToFind.hashCode()
        return result
    }
}