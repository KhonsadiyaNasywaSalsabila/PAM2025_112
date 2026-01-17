package com.example.nusantaraquest.ui.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.HintInput
import com.example.nusantaraquest.data.model.Quest
import com.example.nusantaraquest.data.model.QuestStage
import com.example.nusantaraquest.data.repository.QuestRepository
import com.google.gson.Gson
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AdminViewModel(private val repository: QuestRepository) : ViewModel() {

    // --- GLOBAL DATA STATE ---
    var questList = mutableStateListOf<Quest>()
        private set
    var stageList = mutableStateListOf<QuestStage>()
        private set

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    // ==========================================
    // 1. QUEST FORM STATE (Hoisted from UI)
    // ==========================================
    var titleInput by mutableStateOf("")
    var descInput by mutableStateOf("")
    var highlightsInput by mutableStateOf("")
    var categoryInput by mutableStateOf("HISTORY")
    var difficultyInput by mutableStateOf("EASY")
    var xpInput by mutableStateOf("100")
    var durationInput by mutableStateOf("60")
    var distanceInput by mutableStateOf("1.0")
    var startLocInput by mutableStateOf("")
    var finishLocInput by mutableStateOf("")
    var latInput by mutableStateOf("-6.175392")
    var lonInput by mutableStateOf("106.827153")

    // --- IMAGE HANDLING ---
    // 1. Thumbnail (Wajib)
    var selectedImageFile: File? by mutableStateOf(null)
    var currentThumbnailUrl by mutableStateOf<String?>(null) // Preview gambar lama

    // 2. Stamp (Opsional)
    var selectedStampFile: File? by mutableStateOf(null)
    var currentStampUrl by mutableStateOf<String?>(null) // Preview stamp lama

    // ==========================================
    // 2. STAGE FORM STATE
    // ==========================================
    var stageIdDetail by mutableStateOf(0)
    var locationNameInput by mutableStateOf("")
    var riddleInput by mutableStateOf("")
    var correctAnswerInput by mutableStateOf("")
    var radiusInput by mutableStateOf("50")
    var stageHintsInput = mutableStateListOf<HintInput>()

    init {
        fetchQuests()
    }

    private fun toRequestBody(value: String): RequestBody {
        return value.toRequestBody("text/plain".toMediaTypeOrNull())
    }

    // ==========================================
    // QUEST LOGIC
    // ==========================================

    fun fetchQuests() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.getQuests()
                if (response.isSuccessful) {
                    questList.clear()
                    questList.addAll(response.body() ?: emptyList())
                }
            } catch (e: Exception) {
                errorMessage = "Error fetching quests: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Reset form untuk mode CREATE
    fun resetQuestForm() {
        titleInput = ""
        descInput = ""
        highlightsInput = ""
        categoryInput = "HISTORY"
        difficultyInput = "EASY"
        xpInput = "100"
        durationInput = "60"
        distanceInput = "1.0"
        startLocInput = ""
        finishLocInput = ""
        latInput = "-6.175392"
        lonInput = "106.827153"

        // Reset Gambar Thumbnail
        selectedImageFile = null
        currentThumbnailUrl = null

        // Reset Gambar Stamp (FIXED)
        selectedStampFile = null
        currentStampUrl = null // Jangan akses 'quest' di sini karena belum ada

        stageList.clear()
    }

    // Load data untuk mode EDIT
    fun loadQuestForEdit(id: Int) {
        viewModelScope.launch {
            isLoading = true
            try {
                // 1. Ambil Detail Quest
                var quest = questList.find { it.id == id }

                if (quest == null) {
                    val response = repository.getQuests()
                    if (response.isSuccessful) {
                        questList.clear()
                        questList.addAll(response.body() ?: emptyList())
                        quest = questList.find { it.id == id }
                    }
                }

                // 2. Populate Form State
                quest?.let { q ->
                    titleInput = q.title
                    descInput = q.description
                    highlightsInput = q.highlights ?: ""
                    categoryInput = q.category
                    difficultyInput = q.difficulty
                    xpInput = q.rewardXp.toString()
                    durationInput = q.duration.toString()
                    distanceInput = q.distance.toString()
                    startLocInput = q.startLocationName ?: ""
                    finishLocInput = q.finishLocationName ?: ""
                    latInput = q.latitude.toString()
                    lonInput = q.longitude.toString()

                    // Load Thumbnail Lama
                    currentThumbnailUrl = q.thumbnail
                    selectedImageFile = null

                    // Load Stamp Lama (FIXED)
                    currentStampUrl = q.stampUrl
                    selectedStampFile = null
                }

                // 3. Ambil Stages
                val stageResponse = repository.getQuestStages(id)
                if (stageResponse.isSuccessful) {
                    stageList.clear()
                    stageList.addAll(stageResponse.body() ?: emptyList())
                }

            } catch (e: Exception) {
                errorMessage = "Error loading quest: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun submitQuest(isEditMode: Boolean, questId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                // 1. Siapkan File THUMBNAIL (Wajib/Opsional tergantung mode)
                val bodyThumbnail = selectedImageFile?.let { file ->
                    val reqFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("thumbnail", file.name, reqFile)
                }

                // 2. Siapkan File STAMP (Opsional) - FIXED
                val bodyStamp = selectedStampFile?.let { file ->
                    val reqFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    // Field name harus "stamp" sesuai backend
                    MultipartBody.Part.createFormData("stamp", file.name, reqFile)
                }

                val response = if (isEditMode) {
                    // UPDATE QUEST
                    repository.updateQuest(
                        id = questId,
                        title = toRequestBody(titleInput),
                        desc = toRequestBody(descInput),
                        highlights = toRequestBody(highlightsInput),
                        cat = toRequestBody(categoryInput),
                        diff = toRequestBody(difficultyInput),
                        rewardXp = toRequestBody(xpInput),
                        dur = toRequestBody(durationInput),
                        dist = toRequestBody(distanceInput),
                        start = toRequestBody(startLocInput),
                        finish = toRequestBody(finishLocInput),
                        lat = toRequestBody(latInput),
                        lon = toRequestBody(lonInput),
                        image = bodyThumbnail, // Bisa null
                        stamp = bodyStamp          // Bisa null
                    )
                } else {
                    // CREATE QUEST
                    if (bodyThumbnail == null) throw Exception("Thumbnail wajib diupload")

                    repository.createQuest(
                        title = toRequestBody(titleInput),
                        desc = toRequestBody(descInput),
                        highlights = toRequestBody(highlightsInput),
                        cat = toRequestBody(categoryInput),
                        diff = toRequestBody(difficultyInput),
                        rewardXp = toRequestBody(xpInput),
                        dur = toRequestBody(durationInput),
                        dist = toRequestBody(distanceInput),
                        start = toRequestBody(startLocInput),
                        finish = toRequestBody(finishLocInput),
                        lat = toRequestBody(latInput),
                        lon = toRequestBody(lonInput),
                        image = bodyThumbnail,
                        stamp = bodyStamp // Opsional
                    )
                }

                if (response.isSuccessful) {
                    successMessage = if (isEditMode) "Quest Diperbarui!" else "Quest Dibuat!"
                    fetchQuests()
                    onSuccess()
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

    fun deleteQuest(questId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.deleteQuest(questId)
                if (response.isSuccessful) {
                    questList.removeIf { it.id == questId }
                    successMessage = "Quest dihapus."
                } else {
                    errorMessage = "Gagal hapus: ${response.message()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            }
        }
    }


    // ==========================================
    // STAGE LOGIC
    // ==========================================

    fun loadStageForEdit(stageId: Int) {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.getStageDetail(stageId)
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    stageIdDetail = data.stageId

                    locationNameInput = data.locationName ?: ""
                    riddleInput = data.riddleText
                    correctAnswerInput = data.correctAnswer ?: ""
                    radiusInput = (data.radius ?: 50).toString()

                    stageHintsInput.clear()
                    if (!data.hints.isNullOrEmpty()) {
                        data.hints.forEach { h ->
                            stageHintsInput.add(HintInput(h.hintText, h.hintCost.toString()))
                        }
                    } else {
                        stageHintsInput.add(HintInput("", "10"))
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error load stage: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun deleteStage(stageId: Int) {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.deleteStage(stageId)
                if (response.isSuccessful) {
                    stageList.removeIf { it.stageId == stageId }
                    successMessage = "Stage dihapus"
                } else {
                    errorMessage = "Gagal hapus stage"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun saveStage(
        stageId: Int = 0,
        questId: Int,
        lat: Double,
        lon: Double,
        sequence: Int,
        hints: List<HintInput>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            try {
                val reqRiddle = toRequestBody(riddleInput)
                val reqLat = toRequestBody(lat.toString())
                val reqLon = toRequestBody(lon.toString())
                val reqLocName = toRequestBody(locationNameInput)
                val reqSeq = toRequestBody(sequence.toString())
                val reqRadius = toRequestBody(radiusInput)

                val reqAnswer = if (correctAnswerInput.isNotBlank()) {
                    toRequestBody(correctAnswerInput)
                } else null

                val cleanHints = hints
                    .filter { it.text.isNotBlank() }
                    .map {
                        mapOf(
                            "text" to it.text,
                            "cost" to (it.cost.toIntOrNull() ?: 10)
                        )
                    }
                val reqHints = toRequestBody(Gson().toJson(cleanHints))

                val response = if (stageId == 0) {
                    repository.createStage(
                        questId = questId,
                        riddleText = reqRiddle,
                        lat = reqLat,
                        lon = reqLon,
                        locationName = reqLocName,
                        sequence = reqSeq,
                        radius = reqRadius,
                        correctAnswer = reqAnswer,
                        hintsJson = reqHints
                    )
                } else {
                    repository.updateStage(
                        stageId = stageId,
                        riddleText = reqRiddle,
                        lat = reqLat,
                        lon = reqLon,
                        locationName = reqLocName,
                        sequence = reqSeq,
                        radius = reqRadius,
                        correctAnswer = reqAnswer,
                        hintsJson = reqHints
                    )
                }

                if (response.isSuccessful) {
                    successMessage = if (stageId == 0) "Stage berhasil dibuat!" else "Stage berhasil diperbarui!"
                    resetStageInput()
                    onSuccess()
                } else {
                    errorMessage = "Gagal menyimpan stage: ${response.message()}"
                }

            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun resetStageInput() {
        stageIdDetail = 0 // Reset ID ke 0 (menandakan Mode Create)
        locationNameInput = ""
        riddleInput = ""
        correctAnswerInput = ""
        radiusInput = "50"
        stageHintsInput.clear()
        stageHintsInput.add(HintInput("", "10")) // Tambahkan 1 hint kosong default
    }
}