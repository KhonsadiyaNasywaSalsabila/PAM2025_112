package com.example.nusantaraquest.data.model

import com.google.gson.annotations.SerializedName

// --- QUEST STAGES ---
data class QuestStage(
    @SerializedName("stage_id") val stageId: Int,
    @SerializedName("quest_id") val questId: Int,
    @SerializedName("stage_seq") val stageSeq: Int,
    @SerializedName("location_name") val locationName: String? = "Lokasi Rahasia",
    @SerializedName("riddle_text") val riddleText: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("radius") val radius: Int,
    @SerializedName("correct_answer") val correctAnswer: String?,
    // 👇 TAMBAHKAN BARIS INI (List Hint dari Server)
    @SerializedName("hints") val hints: List<StageHint>? = null
)

// --- STAGE HINTS (DATA DARI SERVER) ---
data class StageHint(
    @SerializedName("hint_id") val hintId: Int,
    @SerializedName("stage_id") val stageId: Int,
    @SerializedName("hint_text") val hintText: String,
    @SerializedName("hint_cost") val hintCost: Int
)

// --- HINT INPUT (DATA DARI UI ADMIN) ---
// 👇 TAMBAHAN BARU (Digunakan di AdminAddStageScreen)
data class HintInput(
    var text: String = "",
    var cost: String = "10" // String agar mudah diedit di TextField
)

// --- REWARDS ---
data class QuestReward(
    @SerializedName("reward_id") val rewardId: Int,
    @SerializedName("quest_id") val questId: Int,
    @SerializedName("type") val type: String, // STORY, AUDIO, VOUCHER
    @SerializedName("content_text") val contentText: String?,
    @SerializedName("media_url") val mediaUrl: String?,
    @SerializedName("voucher_code") val voucherCode: String?,
    // 👇 FIELD BARU (Menampung judul quest dari backend)
    @SerializedName("quest_title") val questTitle: String?
)

// --- PASSPORT (Riwayat Permainan) ---
data class UserPassport(
    @SerializedName("passport_id") val passportId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("quest_id") val questId: Int,
    @SerializedName("status") val status: String,
    @SerializedName("last_stage") val lastStage: Int,
    @SerializedName("started_at") val startedAt: String?,
    @SerializedName("completed_at") val completedAt: String?,

    // Field Tambahan dari JOIN
    //@SerializedName("title") val title: String?,
    //@SerializedName("thumbnail_url") val thumbnailUrl: String?,
    //@SerializedName("total_dist") val totalDist: Double?
)