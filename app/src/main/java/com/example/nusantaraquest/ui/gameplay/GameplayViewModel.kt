package com.example.nusantaraquest.ui.gameplay

import android.location.Location
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.QuestStage
import com.example.nusantaraquest.data.model.StageHint
import com.example.nusantaraquest.data.model.QuestStatusResponse // Pastikan ini diimpor
import com.example.nusantaraquest.data.repository.QuestRepository
import kotlinx.coroutines.launch

class GameplayViewModel(private val repository: QuestRepository) : ViewModel() {

    // --- STATE UTAMA ---
    var activeStage by mutableStateOf<QuestStage?>(null)
        private set

    var isQuestFinished by mutableStateOf(false)
        private set

    // --- STATE XP & HINT ---
    var userXp by mutableStateOf(0)
        private set

    var revealedHints = mutableStateMapOf<Int, String>()
        private set

    // --- STATE PENDUKUNG ---
    private var allStages = listOf<QuestStage>()
    private var currentQuestId: Int = 0
    private var currentStageIndex: Int = 0

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    var distanceToTarget by mutableStateOf(0.0)
    var isWithinRadius by mutableStateOf(false)
    var userLocation by mutableStateOf<Location?>(null)

    // --- LOAD DATA ---
    fun loadGameplayData(questId: Int) {
        this.currentQuestId = questId

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // 1. Ambil Profil User (Gunakan getProfile sesuai QuestRepository)
                val profileResponse = repository.getProfile()
                if (profileResponse.isSuccessful) {
                    userXp = profileResponse.body()?.totalXp ?: 0
                }

                // 2. Ambil Data Stage
                val responseStages = repository.getQuestStages(questId)
                if (responseStages.isSuccessful && responseStages.body() != null) {
                    val stages = responseStages.body()!!
                    allStages = stages.sortedBy { it.stageSeq }

                    if (allStages.isNotEmpty()) {
                        // 3. CEK SAVE STATE (lastStage)
                        val statusResponse = repository.getQuestStatus(questId)
                        if (statusResponse.isSuccessful) {
                            val savedState = statusResponse.body()

                            // Perbaikan error merah di image_4cdb0f.png
                            currentStageIndex = savedState?.lastStage ?: 0

                            if (currentStageIndex >= allStages.size) {
                                currentStageIndex = allStages.size - 1
                                if (savedState?.status == "COMPLETED") {
                                    isQuestFinished = true
                                    activeStage = null
                                } else {
                                    activeStage = allStages.last()
                                }
                            } else {
                                activeStage = allStages[currentStageIndex]
                                isQuestFinished = false
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // --- LOGIC BUKA HINT ---
    fun unlockHint(hint: StageHint) {
        if (userXp < hint.hintCost) {
            errorMessage = "XP tidak cukup! (Kurang ${hint.hintCost - userXp} XP)"
            return
        }

        if (revealedHints.containsKey(hint.hintId)) return

        viewModelScope.launch {
            try {
                // Panggil useHint sesuai QuestRepository
                val response = repository.useHint(hint.hintId)

                if (response.isSuccessful && response.body() != null) {
                    // Berasumsi respons sukses memberikan data hint
                    // revealedHints[hint.hintId] = respons_dari_server.hintText

                    // Update saldo lokal
                    userXp -= hint.hintCost
                    Log.d("HINT", "Hint dibuka. Sisa XP: $userXp")
                } else {
                    errorMessage = "Gagal memotong XP."
                }
            } catch (e: Exception) {
                errorMessage = "Koneksi gagal: ${e.message}"
            }
        }
    }

    // --- LOGIC LOKASI & PROGRESS ---
    fun updateUserLocation(location: Location) {
        userLocation = location
        activeStage?.let { stage ->
            val targetLoc = Location("Target").apply {
                latitude = stage.latitude
                longitude = stage.longitude
            }
            distanceToTarget = location.distanceTo(targetLoc).toDouble()
            isWithinRadius = distanceToTarget <= (stage.radius ?: 50)
        }
    }

    fun validateAnswer(answer: String): Boolean {
        val correct = activeStage?.correctAnswer
        return correct.isNullOrEmpty() || answer.equals(correct, ignoreCase = true)
    }

    fun advanceToNextStage() {
        if (currentStageIndex < allStages.size - 1) {
            currentStageIndex++
            activeStage = allStages[currentStageIndex]
            distanceToTarget = 99999.0
            isWithinRadius = false
            saveProgressToServer(currentStageIndex)
        } else {
            activeStage = null
            isQuestFinished = true
            completeQuestOnServer()
        }
    }

    private fun saveProgressToServer(stageIndex: Int) {
        viewModelScope.launch {
            try {
                repository.saveProgress(currentQuestId, stageIndex)
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun completeQuestOnServer() {
        viewModelScope.launch {
            try {
                repository.completeQuest(currentQuestId)
            } catch (e: Exception) { e.printStackTrace() }
        }
    }
}