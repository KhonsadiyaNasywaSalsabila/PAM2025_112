package com.example.nusantaraquest.ui.home

import androidx.compose.runtime.getValue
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
import java.util.Calendar

class HomeViewModel(
    private val questRepository: QuestRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    var questList by mutableStateOf<List<Quest>>(emptyList())
    var currentUser by mutableStateOf<User?>(null)
    var completedQuestIds by mutableStateOf<List<Int>>(emptyList())

    // --- STATE PENCARIAN & FILTER ---
    var searchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf("ALL")
    val categories = listOf("ALL", "HISTORY", "CULINARY", "MYSTERY")

    var isNightModeActive by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var greetingText by mutableStateOf("")
    var subGreetingText by mutableStateOf("")

    // Properti terhitung untuk menampilkan list yang sudah difilter
    val filteredQuests: List<Quest>
        get() = questList.filter { quest ->
            val matchesSearch = quest.title.contains(searchQuery, ignoreCase = true) ||
                    (quest.startLocationName?.contains(searchQuery, ignoreCase = true) ?: false)
            val matchesCategory = if (selectedCategory == "ALL") true else quest.category == selectedCategory
            matchesSearch && matchesCategory
        }

    init { refresh() }

    fun refresh() { fetchData() }

    private fun fetchData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            checkTimeOfDay()
            try {
                val deferredQuests = async { questRepository.getQuests() }
                val deferredPassports = async { questRepository.getUserPassports() }
                val deferredUser = async { authRepository.getUserProfile() }

                val resQuests = deferredQuests.await()
                val resPassports = deferredPassports.await()
                val resUser = deferredUser.await()

                if (resUser.isSuccessful) currentUser = resUser.body()

                if (resQuests.isSuccessful) {
                    val allQuests = resQuests.body() ?: emptyList()
                    questList = if (isNightModeActive) allQuests else allQuests.filter { it.category != "MYSTERY" }
                }

                if (resPassports.isSuccessful) {
                    completedQuestIds = resPassports.body()
                        ?.filter { it.status == "COMPLETED" }
                        ?.map { it.questId } ?: emptyList()
                }
            } catch (e: Exception) {
                errorMessage = "Gagal terhubung: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    private fun checkTimeOfDay() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        isNightModeActive = (hour in 18..22)
        if (isNightModeActive) {
            greetingText = "Mode Malam Hari 🌙"
            subGreetingText = "Misi Misteri tersedia hingga pukul 23.00."
        } else {
            greetingText = "Mode Siang Hari ☀️"
            subGreetingText = "Misi Misteri akan muncul kembali pukul 18.00."
        }
    }
}