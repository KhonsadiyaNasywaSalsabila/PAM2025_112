package com.example.nusantaraquest.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.Quest
import com.example.nusantaraquest.data.model.User
import com.example.nusantaraquest.data.repository.AuthRepository
import com.example.nusantaraquest.data.repository.QuestRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepo: AuthRepository,
    private val questRepo: QuestRepository
) : ViewModel() {

    // State Data User
    var user by mutableStateOf<User?>(null)
        private set

    // PENTING: List ini berisi objek 'Quest' (karena UI butuh Gambar & Judul)
    // Bukan 'UserPassport' yang isinya cuma ID.
    var completedPassports = mutableStateListOf<Quest>()
        private set

    // State Leveling
    var currentLevel by mutableStateOf(1)
    var progressToNextLevel by mutableStateOf(0.0f)
    var xpToNextLevel by mutableStateOf(0)

    // State UI
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun loadProfile() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // 1. Jalankan request secara PARALEL (Lebih Cepat)
                val deferredProfile = async { authRepo.getUserProfile() }
                val deferredPassports = async { questRepo.getUserPassports() }
                val deferredQuests = async { questRepo.getQuests() }

                val resProfile = deferredProfile.await()
                val resPassports = deferredPassports.await()
                val resQuests = deferredQuests.await()

                // 2. Proses Data Profil & Level
                if (resProfile.isSuccessful) {
                    user = resProfile.body()
                    calculateLevel(user?.totalXp ?: 0)
                }

                // 3. Proses Data Stempel (LOGIKA JOIN DI SINI)
                if (resPassports.isSuccessful && resQuests.isSuccessful) {
                    val allPassports = resPassports.body() ?: emptyList()
                    val allQuests = resQuests.body() ?: emptyList()

                    // A. Ambil ID quest yang statusnya COMPLETED dari tabel UserPassport
                    val completedQuestIds = allPassports
                        .filter { it.status == "COMPLETED" }
                        .map { it.questId }

                    // B. Cari detail Quest lengkap yang ID-nya ada di daftar completedQuestIds
                    val unlockedQuests = allQuests.filter { it.id in completedQuestIds }

                    // C. Masukkan ke list untuk ditampilkan di UI
                    completedPassports.clear()
                    completedPassports.addAll(unlockedQuests)
                }

            } catch (e: Exception) {
                errorMessage = "Gagal memuat profil: ${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    private fun calculateLevel(xp: Int) {
        val xpPerLevel = 500
        currentLevel = (xp / xpPerLevel) + 1

        val xpInCurrentLevel = xp % xpPerLevel
        progressToNextLevel = xpInCurrentLevel.toFloat() / xpPerLevel.toFloat()
        xpToNextLevel = xpPerLevel - xpInCurrentLevel
    }

    fun logout() {
        authRepo.clearSession()
    }
}