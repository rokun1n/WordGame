package com.example.wordsearchgame.algorithms

import com.example.wordsearchgame.models.GameBoard
import com.example.wordsearchgame.models.WordPosition
import kotlin.random.Random

class BoardGenerator {

    private val ukrainianLetters = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЬЮЯІЇЄ"

    fun generateBoard(size: Int, words: List<String>, timeoutMs: Long = 3000): GameBoard {
        val startTime = System.currentTimeMillis()
        val grid = Array(size) { CharArray(size) { ' ' } }
        val wordPositions = mutableListOf<WordPosition>()

        // Сортуємо слова за довжиною (довші спочатку)
        val sortedWords = words.sortedByDescending { it.length }

        for (word in sortedWords) {
            // ПЕРЕВІРКА TIMEOUT - якщо минуло 3 сек, виходимо
            if (System.currentTimeMillis() - startTime > timeoutMs) {
                android.util.Log.w("BoardGenerator", "Timeout! Розміщено ${wordPositions.size} слів")
                break
            }

            var attempts = 0
            var placed = false
            val maxAttempts = 50 // Зменшено зі 200 до 50

            while (attempts < maxAttempts && !placed) {
                // Додаткова перевірка timeout всередині циклу
                if (System.currentTimeMillis() - startTime > timeoutMs) {
                    break
                }

                val position = placeWordOnGrid(grid, word, size)
                if (position != null) {
                    wordPositions.add(position)
                    placed = true
                    android.util.Log.d("BoardGenerator", "✓ Розміщено: $word (спроба $attempts)")
                }
                attempts++
            }

            if (!placed) {
                android.util.Log.w("BoardGenerator", "✗ Не вдалося розмістити: $word після $attempts спроб")
            }
        }

        fillEmptyCells(grid, size)

        android.util.Log.d("BoardGenerator", "=== РЕЗУЛЬТАТ: ${wordPositions.size}/${words.size} слів розміщено за ${System.currentTimeMillis() - startTime}ms ===")

        return GameBoard(size, grid, wordPositions)
    }

    private fun placeWordOnGrid(
        grid: Array<CharArray>,
        word: String,
        size: Int
    ): WordPosition? {
        // ВСІ 8 НАПРЯМКІВ
        val directions = listOf(
            Pair(0, 1),   // →
            Pair(1, 0),   // ↓
            Pair(1, 1),   // ↘
            Pair(1, -1),  // ↙
            Pair(0, -1),  // ←
            Pair(-1, 0),  // ↑
            Pair(-1, -1), // ↖
            Pair(-1, 1)   // ↗
        )

        // ОПТИМІЗАЦІЯ: перемішуємо напрямки
        val shuffledDirections = directions.shuffled()

        // Пробуємо кожен напрямок
        for (direction in shuffledDirections) {
            // ОПТИМІЗАЦІЯ: обмежуємо діапазон стартових позицій
            val maxStartRow = if (direction.first >= 0) {
                size - word.length * maxOf(1, direction.first)
            } else {
                size - 1
            }
            val maxStartCol = if (direction.second >= 0) {
                size - word.length * maxOf(1, direction.second)
            } else {
                size - 1
            }

            val minStartRow = if (direction.first < 0) {
                word.length * (-direction.first)
            } else {
                0
            }
            val minStartCol = if (direction.second < 0) {
                word.length * (-direction.second)
            } else {
                0
            }

            // Перевірка чи можливо розмістити слово взагалі
            if (maxStartRow < minStartRow || maxStartCol < minStartCol) {
                continue
            }

            // Пробуємо 5 випадкових позицій для цього напрямку
            repeat(5) {
                val startRow = Random.nextInt(minStartRow, maxStartRow + 1)
                val startCol = Random.nextInt(minStartCol, maxStartCol + 1)

                if (canPlaceWord(grid, word, startRow, startCol, direction, size)) {
                    val endRow = startRow + direction.first * (word.length - 1)
                    val endCol = startCol + direction.second * (word.length - 1)

                    // Розміщуємо слово
                    for (i in word.indices) {
                        val row = startRow + direction.first * i
                        val col = startCol + direction.second * i
                        grid[row][col] = word[i]
                    }

                    return WordPosition(word, startRow, startCol, endRow, endCol)
                }
            }
        }

        return null
    }

    private fun canPlaceWord(
        grid: Array<CharArray>,
        word: String,
        startRow: Int,
        startCol: Int,
        direction: Pair<Int, Int>,
        size: Int
    ): Boolean {
        for (i in word.indices) {
            val row = startRow + direction.first * i
            val col = startCol + direction.second * i

            // Перевірка меж
            if (row !in 0 until size || col !in 0 until size) {
                return false
            }

            // Перевірка конфлікту (дозволяємо тільки якщо та сама літера)
            if (grid[row][col] != ' ' && grid[row][col] != word[i]) {
                return false
            }
        }
        return true
    }

    private fun fillEmptyCells(grid: Array<CharArray>, size: Int) {
        for (i in 0 until size) {
            for (j in 0 until size) {
                if (grid[i][j] == ' ') {
                    grid[i][j] = ukrainianLetters.random()
                }
            }
        }
    }
}