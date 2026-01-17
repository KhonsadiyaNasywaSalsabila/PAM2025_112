package com.example.nusantaraquest.data.model

import com.google.gson.annotations.SerializedName

/**
 * Request Body untuk Endpoint: POST /api/passports (Mulai Game)
 * Backend mengharapkan JSON: { "quest_id": 1 }
 */
data class StartQuestRequest(
    @SerializedName("quest_id")
    val questId: Int
)

/**
 * (Persiapan Tahap Berikutnya)
 * Request Body untuk validasi jawaban stage (GPS / Riddle)
 */
data class SubmitStageRequest(
    @SerializedName("quest_id")
    val questId: Int,

    @SerializedName("stage_seq")
    val stageSeq: Int,

    @SerializedName("user_lat")
    val latitude: Double,

    @SerializedName("user_lon")
    val longitude: Double,

    @SerializedName("answer")
    val answer: String? = null // Nullable jika hanya butuh check-in lokasi
)

data class UpdateProgressRequest(
    @SerializedName("quest_id")
    val questId: Int,

    @SerializedName("last_stage")
    val lastStage: Int
)