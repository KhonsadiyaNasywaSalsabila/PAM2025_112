package com.example.nusantaraquest.ui.reward

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.QuestReward
import com.example.nusantaraquest.data.repository.QuestRepository
import kotlinx.coroutines.launch

class RewardViewModel(private val repository: QuestRepository) : ViewModel() {

    // 1. List hadiah yang akan ditampilkan di UI
    var unlockedRewards by mutableStateOf<List<QuestReward>>(emptyList())
        private set

    // 2. State untuk UI (Loading & Error)
    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)

    init {
        loadMyRewards()
    }

    /**
     * Mengambil semua hadiah milik user dari satu endpoint tunggal.
     * Logic JOIN (Rewards + Quests) sudah dikerjakan oleh Backend.
     */
    fun loadMyRewards() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // 👇 CUKUP SATU KALI PANGGIL API
                // Endpoint ini sudah otomatis memfilter quest yang 'COMPLETED'
                val response = repository.getMyRewards()

                if (response.isSuccessful) {
                    // Update state dengan list hadiah + judul quest-nya
                    unlockedRewards = response.body() ?: emptyList()
                } else {
                    errorMessage = "Gagal memuat inventaris: ${response.message()}"
                }
            } catch (e: Exception) {
                errorMessage = "Terjadi kesalahan koneksi: ${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
}