package com.example.nusantaraquest.data.model

import com.google.gson.annotations.SerializedName

// 1. Model User (Profil)
data class User(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("level") val level: Int? = 1,
    @SerializedName("total_xp") val totalXp: Int? = 0,
    @SerializedName("profile_image") val profileImage: String?
)

// 2. Response Login (Ada wrapper 'data')
data class LoginResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: LoginData
)

data class LoginData(
    @SerializedName("token") val token: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("level") val level: Int?,
    @SerializedName("total_xp") val totalXp: Int?,
    @SerializedName("profile_image") val profileImage: String?
)

// 3. Response Register (PERBAIKAN: Antisipasi wrapper 'data' juga)
data class RegisterResponse(
    @SerializedName("message") val message: String,

    // Kita buat opsional (?) karena kadang backend cuma kirim message
    @SerializedName("data") val data: RegisterData? = null
)

data class RegisterData(
    @SerializedName("user_id") val userId: Int?
)