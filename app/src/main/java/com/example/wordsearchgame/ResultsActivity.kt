package com.example.wordsearchgame

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wordsearchgame.adapters.PlayerAdapter
import com.example.wordsearchgame.algorithms.QuickSort
import com.example.wordsearchgame.models.Player

class ResultsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnClearResults: Button
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        initViews()
        loadAndDisplayResults()
        setupListeners()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewPlayers)
        btnClearResults = findViewById(R.id.btnClearResults)
        btnBack = findViewById(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun loadAndDisplayResults() {
        val players = loadPlayers()

        val quickSort = QuickSort()
        quickSort.sortPlayersByScoreAndTime(players)

        recyclerView.adapter = PlayerAdapter(players)
    }

    private fun loadPlayers(): MutableList<Player> {
        val sharedPref = getSharedPreferences("GameResults", MODE_PRIVATE)
        val resultsString = sharedPref.getString("results", "") ?: ""

        val players = mutableListOf<Player>()

        if (resultsString.isNotEmpty()) {
            val results = resultsString.split(";")
            for (result in results) {
                val parts = result.split(",")
                if (parts.size == 3) {
                    val player = Player(
                        name = parts[0],
                        wordsFound = parts[1].toInt(),
                        timeTaken = parts[2].toLong()
                    )
                    players.add(player)
                }
            }
        }

        return players
    }

    private fun setupListeners() {
        btnClearResults.setOnClickListener {
            clearResults()
            loadAndDisplayResults()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun clearResults() {
        val sharedPref = getSharedPreferences("GameResults", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.remove("results")
        editor.apply()
    }
}