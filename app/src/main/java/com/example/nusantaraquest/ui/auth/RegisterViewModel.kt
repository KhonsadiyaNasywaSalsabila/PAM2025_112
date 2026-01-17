package com.example.nusantaraquest.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.RegisterRequest
import com.example.nusantaraquest.data.repository.AuthRepository
import com.example.nusantaraquest.data.repository.QuestRepository
import kotlinx.coroutines.launch

class RegisterViewModel(private val repository: AuthRepository) : ViewModel(){

    // State Input User
    var fullName by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("") // ✅ Tambahan Validasi

    // State Status UI
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)

    fun performRegister() {
        // 1. Validasi Input Lokal
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            errorMessage = "Semua kolom wajib diisi!"
            return
        }

        if (password.length < 6) {
            errorMessage = "Password minimal 6 karakter!"
            return
        }

        if (password != confirmPassword) {
            errorMessage = "Konfirmasi password tidak cocok!"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            isSuccess = false

            try {
                // 2. Buat Object Request (Gunakan camelCase sesuai model baru)
                // Role default "TRAVELER" sudah diatur di data class, tapi bisa eksplisit
                val request = RegisterRequest(
                    fullName = fullName,
                    email = email,
                    password = password,
                    role = "TRAVELER"
                )

                // 3. Panggil API via Repository
                val response = repository.register(request)

                if (response.isSuccessful && response.body() != null) {
                    isSuccess = true
                } else {
                    // Coba ambil pesan error spesifik dari backend
                    val errorBody = response.errorBody()?.string() ?: ""
                    errorMessage = if (errorBody.contains("Email already exists")) {
                        "Email sudah terdaftar! Silakan login."
                    } else {
                        "Gagal mendaftar. Coba lagi nanti."
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error koneksi: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Reset state jika user keluar halaman dan masuk lagi
    fun resetState() {
        fullName = ""
        email = ""
        password = ""
        confirmPassword = ""
        errorMessage = null
        isSuccess = false
    }
}