package com.example.nusantaraquest.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.Quest
import com.example.nusantaraquest.data.model.QuestReward
import com.example.nusantaraquest.data.model.QuestStage
import com.example.nusantaraquest.data.model.StartQuestRequest
import com.example.nusantaraquest.data.repository.QuestRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class DetailViewModel(private val repository: QuestRepository) : ViewModel() {

    // --- STATE VARIABLES ---

    // 1. Data Quest Utama
    var questDetail by mutableStateOf<Quest?>(null)
        private set

    // 2. Data Stages & Rewards
    // Menggunakan mutableStateListOf agar UI otomatis terupdate saat isi list berubah
    var stagesList = mutableStateListOf<QuestStage>()
        private set
    var rewardsList = mutableStateListOf<QuestReward>()
        private set

    // 3. Status UI
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        set // Diizinkan set manual untuk fungsi pembersih

    // Status Proses Mulai Misi
    var isStarting by mutableStateOf(false)
        private set
    var startSuccess by mutableStateOf(false)

    // 4. Status Passport User (PENTING untuk Navigasi Tombol)
    // Nilai: "NOT_STARTED", "IN_PROGRESS", "COMPLETED"
    var passportStatus by mutableStateOf("NOT_STARTED")
        private set

    // --- FUNGSI LOAD DATA LENGKAP ---
    fun loadQuestDetail(questId: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                // Eksekusi PARALEL agar loading lebih cepat
                val deferredQuest = async {
                    val res = repository.getQuests()
                    if (res.isSuccessful) res.body()?.find { it.id == questId } else null
                }

                val deferredStages = async { repository.getQuestStages(questId) }
                val deferredRewards = async { repository.getQuestRewards(questId) }
                val deferredPassport = async { repository.getUserPassports() }

                // Menunggu hasil semua request
                val questResult = deferredQuest.await()
                val stagesResult = deferredStages.await()
                val rewardsResult = deferredRewards.await()
                val passportResult = deferredPassport.await()

                // 1. Set Quest Detail
                if (questResult != null) {
                    questDetail = questResult
                } else {
                    errorMessage = "Detail misi tidak ditemukan."
                }

                // 2. Set Stages (Urutkan berdasarkan stage_seq)
                stagesList.clear()
                if (stagesResult.isSuccessful) {
                    val sortedStages = stagesResult.body()?.sortedBy { it.stageSeq } ?: emptyList()
                    stagesList.addAll(sortedStages)
                }

                // 3. Set Rewards
                rewardsList.clear()
                if (rewardsResult.isSuccessful) {
                    rewardsList.addAll(rewardsResult.body() ?: emptyList())
                }

                // 4. Proses Status Passport User
                if (passportResult.isSuccessful) {
                    val passports = passportResult.body() ?: emptyList()
                    val currentPassport = passports.find { it.questId == questId }
                    passportStatus = currentPassport?.status ?: "NOT_STARTED"
                }

            } catch (e: Exception) {
                errorMessage = "Gagal memuat data: ${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    // --- CEK STATUS PASSPORT (RE-SYNC) ---
    fun checkQuestStatus(questId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getUserPassports()
                if (response.isSuccessful) {
                    val passports = response.body() ?: emptyList()
                    val currentPassport = passports.find { it.questId == questId }
                    passportStatus = currentPassport?.status ?: "NOT_STARTED"
                }
            } catch (e: Exception) {
                passportStatus = "NOT_STARTED"
                e.printStackTrace()
            }
        }
    }

    // --- FUNGSI MULAI PETUALANGAN ---
    fun startAdventure(questId: Int) {
        if (isStarting) return // Mencegah double klik

        viewModelScope.launch {
            isStarting = true
            errorMessage = null
            try {
                val response = repository.startQuest(StartQuestRequest(questId))
                if (response.isSuccessful) {
                    passportStatus = "IN_PROGRESS"
                    startSuccess = true
                } else {
                    errorMessage = "Gagal memulai petualangan: ${response.message()}"
                }
            } catch (e: Exception) {
                errorMessage = "Terjadi kesalahan koneksi: ${e.message}"
            } finally {
                isStarting = false
            }
        }
    }

    // --- FUNGSI PEMBERSIH ---
    fun clearErrorMessage() {
        errorMessage = null
    }

    fun resetStartSuccess() {
        startSuccess = false
    }
}