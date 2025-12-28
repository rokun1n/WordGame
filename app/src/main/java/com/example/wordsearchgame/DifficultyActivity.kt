package com.example.wordsearchgame

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DifficultyActivity : AppCompatActivity() {

    private lateinit var tvPlayerName: TextView
    private lateinit var btnEasy: Button
    private lateinit var btnHard: Button
    private lateinit var btnBack: Button

    private var playerName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_difficulty)

        playerName = intent.getStringExtra("PLAYER_NAME") ?: "Гравець"

        initViews()
        setupListeners()
    }

    private fun initViews() {
        tvPlayerName = findViewById(R.id.tvPlayerName)
        btnEasy = findViewById(R.id.btnEasy)
        btnHard = findViewById(R.id.btnHard)
        btnBack = findViewById(R.id.btnBack)

        tvPlayerName.text = "Привіт, $playerName! 👋\n\nОбери рівень складності:"
    }

    private fun setupListeners() {
        btnEasy.setOnClickListener {
            startGame("EASY")
        }

        btnHard.setOnClickListener {
            startGame("HARD")
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun startGame(difficulty: String) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra("PLAYER_NAME", playerName)
        intent.putExtra("DIFFICULTY", difficulty)
        startActivity(intent)
        finish()
    }
}