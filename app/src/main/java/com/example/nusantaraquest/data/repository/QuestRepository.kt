// File: data/repository/QuestRepository.kt
package com.example.nusantaraquest.data.repository

import com.example.nusantaraquest.data.model.LoginRequest
import com.example.nusantaraquest.data.model.QuestReward
import com.example.nusantaraquest.data.model.RegisterRequest
import com.example.nusantaraquest.data.model.StartQuestRequest
import com.example.nusantaraquest.data.model.UpdateProgressRequest
import com.example.nusantaraquest.data.remote.ApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import java.io.File

class QuestRepository(private val api: ApiService) {

    // ==========================================
    // 1. AUTHENTICATION & USER
    // ==========================================
    suspend fun login(request: LoginRequest) = api.login(request)
    suspend fun register(request: RegisterRequest) = api.register(request)
    suspend fun getProfile() = api.getProfile()

    // ==========================================
    // 2. QUESTS (TRAVELER VIEW)
    // ==========================================
    suspend fun getQuests() = api.getAllQuests()

    // ==========================================
    // 3. GAMEPLAY & PROGRESS
    // ==========================================
    suspend fun getQuestStages(questId: Int) = api.getQuestStages(questId)
    suspend fun getQuestRewards(questId: Int) = api.getQuestRewards(questId)
    suspend fun getMyRewards() = api.getMyRewards()
    suspend fun getStageHints(stageId: Int) = api.getStageHints(stageId)

    suspend fun useHint(hintId: Int) = api.useHint(mapOf("hint_id" to hintId))

    suspend fun getUserPassports() = api.getUserPassports()
    suspend fun startQuest(request: StartQuestRequest) = api.startQuest(request)
    suspend fun getQuestStatus(questId: Int) = api.getQuestStatus(questId)
    suspend fun completeQuest(questId: Int) = api.completeQuest(questId)

    // Fungsi Save: Simpan index stage terakhir
    suspend fun saveProgress(questId: Int, lastStage: Int) = api.updateStageProgress(UpdateProgressRequest(questId, lastStage))

    // ==========================================
    // 4. ADMIN - QUEST MANAGEMENT (CRUD)
    // ==========================================
    suspend fun createQuest(
        title: RequestBody, desc: RequestBody, highlights: RequestBody,
        cat: RequestBody, diff: RequestBody, rewardXp: RequestBody,
        dur: RequestBody, dist: RequestBody, start: RequestBody, finish: RequestBody,
        lat: RequestBody, lon: RequestBody, image: MultipartBody.Part, stamp: MultipartBody.Part?
    ) = api.createQuest(title, desc, highlights, cat, diff, rewardXp, dur, dist, start, finish, lat, lon, image, stamp)

    suspend fun deleteQuest(id: Int) = api.deleteQuest(id)

    suspend fun updateQuest(
        id: Int, title: RequestBody, desc: RequestBody, highlights: RequestBody,
        cat: RequestBody, diff: RequestBody, rewardXp: RequestBody,
        dur: RequestBody, dist: RequestBody, start: RequestBody, finish: RequestBody,
        lat: RequestBody, lon: RequestBody, image: MultipartBody.Part?, stamp: MultipartBody.Part?
    ) = api.updateQuest(id, title, desc, highlights, cat, diff, rewardXp, dur, dist, start, finish, lat, lon, image, stamp)

    // ==========================================
    // 5. ADMIN - REWARD MANAGEMENT
    // ==========================================
    suspend fun createReward(
        questId: Int,
        type: String,
        contentText: String?,
        voucherCode: String?,
        audioFile: File?
    ): Response<ResponseBody> {
        val textType = "text/plain".toMediaTypeOrNull()
        val reqId = questId.toString().toRequestBody(textType)
        val reqType = type.toRequestBody(textType)
        val reqContent = contentText?.toRequestBody(textType)
        val reqCode = voucherCode?.toRequestBody(textType)

        val bodyAudio = audioFile?.let { file ->
            val requestFile = file.asRequestBody("audio/*".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("media_file", file.name, requestFile)
        }

        return api.createReward(reqId, reqType, reqContent, reqCode, bodyAudio)
    }

    suspend fun deleteReward(rewardId: Int) = api.deleteReward(rewardId)

    // ==========================================
    // 6. ADMIN - STAGE MANAGEMENT (New & Updated)
    // ==========================================

    // CREATE STAGE
    suspend fun createStage(
        questId: Int,
        riddleText: RequestBody,
        lat: RequestBody,
        lon: RequestBody,
        locationName: RequestBody,
        sequence: RequestBody,
        radius: RequestBody,
        correctAnswer: RequestBody?, // Boleh null
        hintsJson: RequestBody
    ): Response<ResponseBody> {
        val textType = "text/plain".toMediaTypeOrNull()
        // Konversi ID quest ke RequestBody karena Backend minta Multipart
        val reqQuestId = questId.toString().toRequestBody(textType)

        return api.createStage(
            questId = reqQuestId,
            riddleText = riddleText,
            lat = lat,
            lon = lon,
            locationName = locationName,
            sequence = sequence,
            radius = radius,
            correctAnswer = correctAnswer,
            hintsJson = hintsJson
        )
    }

    // 👇 [BARU] GET DETAIL STAGE (Untuk Pre-fill Form Edit)
    suspend fun getStageDetail(stageId: Int) = api.getStageDetail(stageId)

    // 👇 [BARU] UPDATE STAGE
    suspend fun updateStage(
        stageId: Int,
        riddleText: RequestBody,
        lat: RequestBody,
        lon: RequestBody,
        locationName: RequestBody,
        sequence: RequestBody,
        radius: RequestBody,
        correctAnswer: RequestBody?,
        hintsJson: RequestBody
    ) = api.updateStage(
        stageId = stageId,
        riddleText = riddleText,
        lat = lat,
        lon = lon,
        locationName = locationName,
        sequence = sequence,
        radius = radius,
        correctAnswer = correctAnswer,
        hintsJson = hintsJson
    )

    suspend fun deleteStage(stageId: Int) = api.deleteStage(stageId)
}