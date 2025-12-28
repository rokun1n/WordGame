package com.example.wordsearchgame.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wordsearchgame.R
import com.example.wordsearchgame.models.Player

class PlayerAdapter(private val players: List<Player>) :
    RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder>() {

    class PlayerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPosition: TextView = view.findViewById(R.id.tvPosition)
        val tvPlayerName: TextView = view.findViewById(R.id.tvPlayerName)
        val tvScore: TextView = view.findViewById(R.id.tvScore)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player, parent, false)
        return PlayerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlayerViewHolder, position: Int) {
        val player = players[position]
        holder.tvPosition.text = "${position + 1}"
        holder.tvPlayerName.text = player.name
        holder.tvScore.text = "Слів: ${player.wordsFound}"
        holder.tvTime.text = "Час: ${player.timeTaken}с"
    }

    override fun getItemCount(): Int = players.size
}
