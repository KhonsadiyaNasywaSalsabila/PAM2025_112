package com.example.nusantaraquest.data.repository

import com.example.nusantaraquest.data.model.LoginRequest
import com.example.nusantaraquest.data.model.LoginResponse
import com.example.nusantaraquest.data.model.RegisterRequest
import com.example.nusantaraquest.data.model.RegisterResponse
import com.example.nusantaraquest.data.model.User // Pastikan import User ada
import com.example.nusantaraquest.data.remote.ApiService
import com.example.nusantaraquest.utils.SessionManager // Import SessionManager
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response

// 👇 Update Constructor: Tambahkan sessionManager
class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun login(request: LoginRequest): Response<LoginResponse> {
        return apiService.login(request)
    }

    suspend fun register(request: RegisterRequest): Response<RegisterResponse> {
        return apiService.register(request)
    }

    // 👇 TAMBAHKAN INI (Untuk ProfileViewModel)
    suspend fun getUserProfile(): Response<User> {
        return apiService.getProfile()
    }
    // 👇 TAMBAHKAN INI
    suspend fun updateProfile(fullName: RequestBody, image: MultipartBody.Part?) =
        apiService.updateProfile(fullName, image)

    // 👇 TAMBAHKAN INI (Untuk Logout)
    fun clearSession() {
        sessionManager.clearSession()
    }
}