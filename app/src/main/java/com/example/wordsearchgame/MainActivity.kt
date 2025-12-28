package com.example.wordsearchgame

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etPlayerName: EditText
    private lateinit var btnStartGame: Button
    private lateinit var btnViewResults: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etPlayerName = findViewById(R.id.etPlayerName)
        btnStartGame = findViewById(R.id.btnStartGame)
        btnViewResults = findViewById(R.id.btnViewResults)
    }

    private fun setupListeners() {
        btnStartGame.setOnClickListener {
            val playerName = etPlayerName.text.toString().trim()
            if (playerName.isEmpty()) {
                Toast.makeText(this, "Введіть ім'я гравця!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Переходимо до вибору складності
            val intent = Intent(this, DifficultyActivity::class.java)
            intent.putExtra("PLAYER_NAME", playerName)
            startActivity(intent)
        }

        btnViewResults.setOnClickListener {
            startActivity(Intent(this, ResultsActivity::class.java))
        }
    }
}