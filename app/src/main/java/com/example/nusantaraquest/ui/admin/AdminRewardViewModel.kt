package com.example.nusantaraquest.ui.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.QuestReward
import com.example.nusantaraquest.data.repository.QuestRepository
import kotlinx.coroutines.launch
import java.io.File

class AdminRewardViewModel(private val repository: QuestRepository) : ViewModel() {

    var rewards by mutableStateOf<List<QuestReward>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    fun loadRewards(questId: Int) {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.getQuestRewards(questId)
                if (response.isSuccessful) {
                    rewards = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                errorMessage = "Gagal memuat: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Fungsi Add Reward (Sesuai Logic Model Anda)
    fun addReward(
        questId: Int,
        type: String,
        contentText: String? = null,
        voucherCode: String? = null,
        audioFile: File? = null // 👈 Ganti mediaUrl String jadi File
    ) {
        viewModelScope.launch {
            isLoading = true
            try {
                // Panggil Repository
                val response = repository.createReward(
                    questId = questId,
                    type = type,
                    contentText = contentText,
                    voucherCode = voucherCode,
                    audioFile = audioFile // Kirim File
                )

                if (response.isSuccessful) {
                    successMessage = "Hadiah berhasil ditambahkan!"
                    loadRewards(questId)
                } else {
                    errorMessage = "Gagal: ${response.message()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun deleteReward(questId: Int, rewardId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.deleteReward(rewardId)
                if (response.isSuccessful) {
                    loadRewards(questId)
                    successMessage = "Dihapus"
                }
            } catch (e: Exception) {
                errorMessage = "Gagal hapus: ${e.message}"
            }
        }
    }
}