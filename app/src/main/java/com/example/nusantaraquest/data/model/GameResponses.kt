package com.example.nusantaraquest.data.model

import com.google.gson.annotations.SerializedName

// Khusus Response (Server -> Client)
data class QuestStatusResponse(
    @SerializedName("status")
    val status: String, // "IN_PROGRESS", "NEW", "COMPLETED"

    @SerializedName("last_stage")
    val lastStage: Int // 0, 1, 2...
)

data class HintResponse(
    @SerializedName("hint_text") val hintText: String,
    @SerializedName("new_xp") val newXp: Int
)