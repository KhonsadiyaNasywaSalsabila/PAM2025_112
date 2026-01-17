package com.example.nusantaraquest.data.model

import com.google.gson.annotations.SerializedName

// Ganti nama class dari 'QuestResponse' menjadi 'Quest'
data class Quest(
    // Mapping: JSON 'quest_id' -> Variabel Kotlin 'id'
    @SerializedName("quest_id") val id: Int,

    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("highlights") val highlights: String?,
    @SerializedName("category") val category: String,
    @SerializedName("difficulty") val difficulty: String,

    // Mapping: JSON 'thumbnail_url' -> Variabel Kotlin 'thumbnail'
    @SerializedName("thumbnail_url") val thumbnail: String?,

    // 👇 FIELD BARU: Gambar Khusus Stempel
    @SerializedName("stamp_url") val stampUrl: String?,
    // Mapping: JSON 'est_duration' -> Variabel Kotlin 'duration'
    @SerializedName("est_duration") val duration: Int,

    // Mapping: JSON 'total_dist' -> Variabel Kotlin 'distance'
    @SerializedName("total_dist") val distance: Double,

    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("start_location_name") val startLocationName: String?,
    @SerializedName("finish_location_name") val finishLocationName: String?,

    // Field baru Reward XP
    @SerializedName("reward_xp") val rewardXp: Int = 100
)