package com.example.wordsearchgame.algorithms

class KMPAlgorithm {

    private fun computeLPSArray(pattern: String): IntArray {
        val lps = IntArray(pattern.length)
        var len = 0
        var i = 1

        while (i < pattern.length) {
            if (pattern[i] == pattern[len]) {
                len++
                lps[i] = len
                i++
            } else {
                if (len != 0) {
                    len = lps[len - 1]
                } else {
                    lps[i] = 0
                    i++
                }
            }
        }
        return lps
    }

    fun search(text: String, pattern: String): Int {
        if (pattern.isEmpty()) return 0
        if (text.isEmpty()) return -1

        val lps = computeLPSArray(pattern)
        var i = 0
        var j = 0

        while (i < text.length) {
            if (pattern[j] == text[i]) {
                i++
                j++
            }

            if (j == pattern.length) {
                return i - j
            } else if (i < text.length && pattern[j] != text[i]) {
                if (j != 0) {
                    j = lps[j - 1]
                } else {
                    i++
                }
            }
        }
        return -1
    }

    fun searchInGrid(
        grid: Array<CharArray>,
        word: String
    ): Pair<Int, Int>? {
        val size = grid.size

        for (row in 0 until size) {
            val rowString = String(grid[row])
            val index = search(rowString, word)
            if (index != -1) {
                return Pair(row, index)
            }
        }

        for (col in 0 until size) {
            val colString = buildString {
                for (row in 0 until size) {
                    append(grid[row][col])
                }
            }
            val index = search(colString, word)
            if (index != -1) {
                return Pair(index, col)
            }
        }

        val diagonalResult = searchDiagonals(grid, word, size)
        if (diagonalResult != null) {
            return diagonalResult
        }

        return null
    }

    private fun searchDiagonals(
        grid: Array<CharArray>,
        word: String,
        size: Int
    ): Pair<Int, Int>? {
        for (startRow in 0 until size) {
            for (startCol in 0 until size) {
                val diagonal = buildString {
                    var r = startRow
                    var c = startCol
                    while (r < size && c < size) {
                        append(grid[r][c])
                        r++
                        c++
                    }
                }
                val index = search(diagonal, word)
                if (index != -1) {
                    return Pair(startRow + index, startCol + index)
                }
            }
        }
        return null
    }
}