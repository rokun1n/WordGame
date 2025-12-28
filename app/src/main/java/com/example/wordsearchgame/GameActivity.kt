package com.example.wordsearchgame

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.wordsearchgame.algorithms.BoardGenerator
import com.example.wordsearchgame.algorithms.KMPAlgorithm
import com.example.wordsearchgame.data.WordDatabase
import com.example.wordsearchgame.models.GameBoard
import com.example.wordsearchgame.models.Player

class GameActivity : AppCompatActivity() {

    private lateinit var gridLayout: GridLayout
    private lateinit var btnFinish: Button
    private lateinit var btnClearSelection: Button
    private lateinit var btnShowWords: Button
    private lateinit var tvWordsFound: TextView
    private lateinit var tvFoundWordsList: TextView
    private lateinit var tvWordHints: TextView
    private lateinit var chronometer: Chronometer

    private lateinit var gameBoard: GameBoard
    private lateinit var kmpAlgorithm: KMPAlgorithm
    private lateinit var player: Player

    private var difficulty: String = "EASY"
    private var wordsToFind: List<String> = emptyList()
    private val foundWords = mutableListOf<String>()

    private val selectedCells = mutableListOf<Pair<Int, Int>>()
    private var isSelecting = false
    private val cellViews = mutableMapOf<Pair<Int, Int>, TextView>()

    private val WORDS_COUNT = 10
    private val NORMAL_BG_COLOR = Color.parseColor("#EEEEEE")
    private val SELECTED_BG_COLOR = Color.parseColor("#FFD700")
    private val FOUND_BG_COLOR = Color.parseColor("#90EE90")

    private val foundCellPositions = mutableSetOf<Pair<Int, Int>>()
    private var wordsInGrid: List<String> = emptyList()

    // Для контролю Toast повідомлень
    private var lastToastTime = 0L
    private val TOAST_DELAY = 1000L // Збільшено до 1 секунди
    private var currentToast: Toast? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val playerName = intent.getStringExtra("PLAYER_NAME") ?: "Гравець"
        difficulty = intent.getStringExtra("DIFFICULTY") ?: "EASY"
        player = Player(playerName)

        initViews()

        // Генерація поля в окремому потоці
        showLoadingMessage()
        initGameAsync()

        setupListeners()

        val mode = if (difficulty == "EASY") "😊 EASY" else "🔥 HARD"
        showToastSafe("Режим: $mode")
    }

    private fun showLoadingMessage() {
        tvWordsFound.text = "Генерація поля..."
    }

    private fun initViews() {
        gridLayout = findViewById(R.id.gridLayout)
        btnFinish = findViewById(R.id.btnFinish)
        btnClearSelection = findViewById(R.id.btnClearSelection)
        btnShowWords = findViewById(R.id.btnShowWords)
        tvWordsFound = findViewById(R.id.tvWordsFound)
        tvFoundWordsList = findViewById(R.id.tvWordsList)
        chronometer = findViewById(R.id.chronometer)

        try {
            val wordHintsView = findViewById<TextView>(R.id.tvWordHints)
            tvWordHints = wordHintsView ?: TextView(this)
        } catch (e: Exception) {
            tvWordHints = TextView(this)
            android.util.Log.e("GameActivity", "Error initializing tvWordHints: ${e.message}")
        }

        findViewById<EditText>(R.id.etSearchWord)?.visibility = View.GONE
        findViewById<Button>(R.id.btnSearch)?.visibility = View.GONE

        if (difficulty == "HARD") {
            if (::tvWordHints.isInitialized) {
                tvWordHints.visibility = View.GONE
            }
            btnShowWords.visibility = View.GONE
        } else {
            if (::tvWordHints.isInitialized) {
                tvWordHints.visibility = View.VISIBLE
            }
            btnShowWords.visibility = View.VISIBLE
        }
    }

    private fun initGameAsync() {
        // Виконуємо важку операцію в фоновому потоці
        Thread {
            try {
                var attempts = 0
                val maxAttempts = 20 // Зменшено кількість спроб

                while (attempts < maxAttempts) {
                    val candidateWords = WordDatabase.getRandomWords(WORDS_COUNT * 2)
                    val boardGenerator = BoardGenerator()
                    val tempBoard = boardGenerator.generateBoard(12, candidateWords)

                    wordsInGrid = tempBoard.wordsToFind.map { it.word }

                    if (wordsInGrid.size >= WORDS_COUNT) {
                        wordsInGrid = wordsInGrid.take(WORDS_COUNT)
                        wordsToFind = wordsInGrid
                        gameBoard = tempBoard

                        android.util.Log.d("WordSearch", "✓ Успішно розміщено ${wordsToFind.size} слів")
                        break
                    }

                    attempts++
                }

                if (wordsInGrid.size < WORDS_COUNT) {
                    wordsToFind = wordsInGrid
                    android.util.Log.w("WordSearch", "Розміщено тільки ${wordsInGrid.size} слів")
                }

                kmpAlgorithm = KMPAlgorithm()

                // Повертаємося в UI thread для оновлення інтерфейсу
                runOnUiThread {
                    displayBoard()
                    updateWordsDisplay()
                    startTimer()
                }

            } catch (e: Exception) {
                android.util.Log.e("GameActivity", "Error in initGameAsync: ${e.message}", e)
                runOnUiThread {
                    showToastSafe("Помилка генерації поля")
                    finish()
                }
            }
        }.start()
    }

    private fun displayBoard() {
        gridLayout.removeAllViews()
        cellViews.clear()

        gridLayout.columnCount = gameBoard.size
        gridLayout.rowCount = gameBoard.size

        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val cellSize = (screenWidth - 100) / gameBoard.size

        for (i in 0 until gameBoard.size) {
            for (j in 0 until gameBoard.size) {
                val textView = TextView(this).apply {
                    text = gameBoard.grid[i][j].toString()
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setBackgroundColor(NORMAL_BG_COLOR)
                    setTextColor(Color.BLACK)

                    val params = GridLayout.LayoutParams().apply {
                        width = cellSize
                        height = cellSize
                        columnSpec = GridLayout.spec(j)
                        rowSpec = GridLayout.spec(i)
                        setMargins(2, 2, 2, 2)
                    }
                    layoutParams = params
                    tag = Pair(i, j)

                    setOnClickListener {
                        handleCellClick(Pair(i, j))
                    }
                }

                gridLayout.addView(textView)
                cellViews[Pair(i, j)] = textView
            }
        }

        setupTouchListener()
    }

    private fun handleCellClick(position: Pair<Int, Int>) {
        if (selectedCells.contains(position)) {
            val index = selectedCells.indexOf(position)
            val cellsToRemove = selectedCells.subList(index, selectedCells.size).toList()

            for (cell in cellsToRemove) {
                if (foundCellPositions.contains(cell)) {
                    cellViews[cell]?.setBackgroundColor(FOUND_BG_COLOR)
                    cellViews[cell]?.setPadding(0, 0, 0, 0)
                } else {
                    cellViews[cell]?.setBackgroundColor(NORMAL_BG_COLOR)
                }
                updateCellBorder(cell, false)
            }
            selectedCells.removeAll(cellsToRemove.toSet())
            updateCurrentWordDisplay()
        } else {
            if (selectedCells.isEmpty() || isAdjacent(selectedCells.last(), position)) {
                selectedCells.add(position)
                cellViews[position]?.setBackgroundColor(SELECTED_BG_COLOR)
                updateCellBorder(position, true)
                updateCurrentWordDisplay()
                checkSelectedWordRealtime()
            } else {
                // Показуємо повідомлення рідше
                showToastSafe("Оберіть сусідню клітинку!")
            }
        }
    }

    private fun updateCurrentWordDisplay() {
        if (selectedCells.isEmpty()) {
            tvWordsFound.text = "Знайдено слів: ${foundWords.size}/${wordsToFind.size}"
        } else {
            val currentWord = buildString {
                for (pos in selectedCells) {
                    append(gameBoard.grid[pos.first][pos.second])
                }
            }
            tvWordsFound.text = "Вибрано: \"$currentWord\" | Знайдено: ${foundWords.size}/${wordsToFind.size}"
        }
    }

    private fun updateCellBorder(position: Pair<Int, Int>, selected: Boolean) {
        val textView = cellViews[position] ?: return

        if (selected) {
            textView.setPadding(4, 4, 4, 4)
            val drawable = android.graphics.drawable.GradientDrawable()
            drawable.setColor(SELECTED_BG_COLOR)
            drawable.setStroke(6, Color.parseColor("#FF6200EE"))
            drawable.cornerRadius = 8f
            textView.background = drawable
        } else if (!foundCellPositions.contains(position)) {
            textView.setPadding(0, 0, 0, 0)
            textView.setBackgroundColor(NORMAL_BG_COLOR)
        }
    }

    private fun setupTouchListener() {
        gridLayout.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isSelecting = true
                    selectedCells.clear()
                    handleTouch(event)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (isSelecting) {
                        handleTouch(event)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    isSelecting = false
                    checkSelectedWord()
                    clearSelection()
                    true
                }
                else -> false
            }
        }
    }
    private var lastTouchTime = 0L
    private val TOUCH_DELAY = 50L // мілісекунди між обробкою дотиків
    private fun handleTouch(event: MotionEvent) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastTouchTime < TOUCH_DELAY) {
            return // Ігноруємо занадто часті дотики
        }
        lastTouchTime = currentTime

        val gridLocation = IntArray(2)
        gridLayout.getLocationOnScreen(gridLocation)

        val relativeX = event.rawX.toInt() - gridLocation[0]
        val relativeY = event.rawY.toInt() - gridLocation[1]

        for ((position, textView) in cellViews) {
            if (relativeX >= textView.left && relativeX <= textView.right &&
                relativeY >= textView.top && relativeY <= textView.bottom
            ) {
                if (!selectedCells.contains(position)) {
                    if (selectedCells.isEmpty() || isAdjacent(selectedCells.last(), position)) {
                        selectedCells.add(position)
                        textView.setBackgroundColor(SELECTED_BG_COLOR)
                    }
                }
                break
            }
        }
    }

    private fun isAdjacent(pos1: Pair<Int, Int>, pos2: Pair<Int, Int>): Boolean {
        val rowDiff = kotlin.math.abs(pos1.first - pos2.first)
        val colDiff = kotlin.math.abs(pos1.second - pos2.second)
        return (rowDiff <= 1 && colDiff <= 1) && !(rowDiff == 0 && colDiff == 0)
    }

    private fun checkSelectedWordRealtime() {
        if (selectedCells.isEmpty()) return

        try {
            val currentWord = buildString {
                for (pos in selectedCells) {
                    append(gameBoard.grid[pos.first][pos.second])
                }
            }

            if (wordsToFind.contains(currentWord) && !foundWords.contains(currentWord)) {
                android.util.Log.d("WordSearch", "✓ ЗНАЙДЕНО: $currentWord")

                foundWords.add(currentWord)
                player.wordsFound++
                foundCellPositions.addAll(selectedCells)

                for (pos in selectedCells) {
                    cellViews[pos]?.apply {
                        setPadding(0, 0, 0, 0)
                        setBackgroundColor(FOUND_BG_COLOR)
                    }
                }

                selectedCells.clear()
                showToastSafe("✓ Знайдено: $currentWord!")
                updateWordsDisplay()

                if (foundWords.size == wordsToFind.size) {
                    showToastSafe("🎉 ВСІ СЛОВА ЗНАЙДЕНО!")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("WordSearch", "Помилка при перевірці слова: ${e.message}")
        }
    }

    private fun checkSelectedWord() {
        checkSelectedWordRealtime()
    }

    private fun clearSelection() {
        for (pos in selectedCells) {
            if (!foundCellPositions.contains(pos)) {
                val textView = cellViews[pos]
                textView?.setPadding(0, 0, 0, 0)
                textView?.setBackgroundColor(NORMAL_BG_COLOR)
            }
        }
        selectedCells.clear()
        updateCurrentWordDisplay()
    }

    private fun setupListeners() {
        btnFinish.setOnClickListener {
            finishGame()
        }

        btnClearSelection.setOnClickListener {
            clearSelection()
            showToastSafe("Вибір скинуто")
        }

        btnShowWords.setOnClickListener {
            showWordsDialog()
        }
    }

    private fun showWordsDialog() {
        val wordsText = buildString {
            append("📝 Слова в матриці:\n\n")
            wordsToFind.forEachIndexed { index, word ->
                val status = if (foundWords.contains(word)) "✅" else "⭕"
                append("${index + 1}. $status $word\n")
            }
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Підказка: Слова для пошуку")
            .setMessage(wordsText)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun updateWordsDisplay() {
        tvWordsFound.text = "Знайдено слів: ${foundWords.size}/${wordsToFind.size}"

        if (foundWords.isEmpty()) {
            tvFoundWordsList.text = if (difficulty == "HARD") {
                "🔥 HARD MODE\n\nЗнайдені слова з'являться тут...\n\n💡 Шукайте будь-які українські слова!"
            } else {
                "😊 EASY MODE\n\nЗнайдені слова з'являться тут..."
            }
        } else {
            val wordsList = buildString {
                append("✅ Знайдені слова:\n\n")
                foundWords.forEachIndexed { index, word ->
                    append("${index + 1}. $word (${word.length} букв)\n")
                }
                append("\n📊 Залишилось: ${wordsToFind.size - foundWords.size} слів")
            }
            tvFoundWordsList.text = wordsList
        }

        if (difficulty == "EASY") {
            updateWordHints()
        }
    }

    private fun updateWordHints() {
        if (!::tvWordHints.isInitialized) return

        val hintsText = buildString {
            append("📝 Слова для пошуку:\n\n")
            wordsToFind.forEachIndexed { index, word ->
                val status = if (foundWords.contains(word)) "✅" else "⭕"
                append("${index + 1}. $status $word\n")
            }
        }
        tvWordHints.text = hintsText
    }

    private fun startTimer() {
        chronometer.base = SystemClock.elapsedRealtime()
        chronometer.start()
    }

    private fun finishGame() {
        chronometer.stop()
        player.timeTaken = (SystemClock.elapsedRealtime() - chronometer.base) / 1000

        savePlayerResult()

        showToastSafe("Гру завершено! Знайдено ${foundWords.size} слів.")

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, ResultsActivity::class.java)
            startActivity(intent)
            finish()
        }, 500)
    }

    private fun showToastSafe(message: String, duration: Int = Toast.LENGTH_SHORT) {
        val currentTime = System.currentTimeMillis()

        if (currentTime - lastToastTime > TOAST_DELAY) {
            // Скасовуємо попередній Toast
            currentToast?.cancel()

            // Показуємо новий
            currentToast = Toast.makeText(this, message, duration)
            currentToast?.show()

            lastToastTime = currentTime
        }
    }

    private fun savePlayerResult() {
        val sharedPref = getSharedPreferences("GameResults", MODE_PRIVATE)
        val editor = sharedPref.edit()

        val currentResults = sharedPref.getString("results", "") ?: ""
        val newResult = "${player.name},${player.wordsFound},${player.timeTaken}"
        val updatedResults = if (currentResults.isEmpty()) {
            newResult
        } else {
            "$currentResults;$newResult"
        }

        editor.putString("results", updatedResults)
        editor.apply()
    }

    override fun onDestroy() {
        currentToast?.cancel()
        super.onDestroy()
    }
}