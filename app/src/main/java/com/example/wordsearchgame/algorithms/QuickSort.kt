package com.example.wordsearchgame.algorithms

import com.example.wordsearchgame.models.Player

class QuickSort {

    fun sortPlayers(players: MutableList<Player>) {
        if (players.size <= 1) return
        quickSort(players, 0, players.size - 1)
    }

    private fun quickSort(players: MutableList<Player>, low: Int, high: Int) {
        if (low < high) {
            val pivotIndex = partition(players, low, high)
            quickSort(players, low, pivotIndex - 1)
            quickSort(players, pivotIndex + 1, high)
        }
    }

    private fun partition(players: MutableList<Player>, low: Int, high: Int): Int {
        val pivot = players[high].wordsFound
        var i = low - 1

        for (j in low until high) {
            if (players[j].wordsFound >= pivot) {
                i++
                swap(players, i, j)
            }
        }

        swap(players, i + 1, high)
        return i + 1
    }

    private fun swap(players: MutableList<Player>, i: Int, j: Int) {
        val temp = players[i]
        players[i] = players[j]
        players[j] = temp
    }

    fun sortPlayersByScoreAndTime(players: MutableList<Player>) {
        if (players.size <= 1) return
        quickSortAdvanced(players, 0, players.size - 1)
    }

    private fun quickSortAdvanced(players: MutableList<Player>, low: Int, high: Int) {
        if (low < high) {
            val pivotIndex = partitionAdvanced(players, low, high)
            quickSortAdvanced(players, low, pivotIndex - 1)
            quickSortAdvanced(players, pivotIndex + 1, high)
        }
    }

    private fun partitionAdvanced(players: MutableList<Player>, low: Int, high: Int): Int {
        val pivot = players[high]
        var i = low - 1

        for (j in low until high) {
            if (comparePlayersAdvanced(players[j], pivot)) {
                i++
                swap(players, i, j)
            }
        }

        swap(players, i + 1, high)
        return i + 1
    }

    private fun comparePlayersAdvanced(p1: Player, p2: Player): Boolean {
        return if (p1.wordsFound != p2.wordsFound) {
            p1.wordsFound > p2.wordsFound
        } else {
            p1.timeTaken < p2.timeTaken
        }
    }
}