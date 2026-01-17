package com.example.nusantaraquest.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.LoginRequest
import com.example.nusantaraquest.data.model.User // Pastikan User model ada
import com.example.nusantaraquest.data.repository.AuthRepository
import com.example.nusantaraquest.utils.SessionManager
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    // --- State Input (User mengetik di sini) ---
    var email by mutableStateOf("")
    var password by mutableStateOf("")

    // --- State UI (Loading, Error, Navigasi) ---
    var isLoading by mutableStateOf(false)
        private set // Hanya bisa diubah di dalam ViewModel

    var errorMessage by mutableStateOf<String?>(null)

    var loginSuccess by mutableStateOf(false)

    fun performLogin(sessionManager: SessionManager) {
        // 1. Validasi Input (Gunakan isBlank agar spasi saja dianggap kosong)
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Email dan Password wajib diisi."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null // Reset error sebelum request baru

            try {
                val request = LoginRequest(email = email, password = password)
                val response = repository.login(request)

                if (response.isSuccessful) {
                    val rootResponse = response.body()
                    val loginData = rootResponse?.data // Ambil objek 'data'

                    if (loginData != null) {
                        // --- SUKSES LOGIN ---

                        // A. Simpan Token
                        sessionManager.saveAuthToken(loginData.token)

                        // B. Mapping dari LoginData (API) ke User (App Model)
                        // Pastikan tipe data (Int/String) sesuai dengan definisi class User Anda
                        val userToSave = User(
                            userId = loginData.userId,
                            fullName = loginData.fullName,
                            email = loginData.email,
                            role = loginData.role,
                            level = loginData.level ?: 0,    // Default 0 jika null
                            totalXp = loginData.totalXp ?: 0, // Default 0 jika null
                            profileImage = loginData.profileImage
                        )

                        // C. Simpan User & Trigger Navigasi
                        sessionManager.saveUser(userToSave)
                        loginSuccess = true

                    } else {
                        errorMessage = "Login berhasil, tapi data user kosong."
                    }
                } else {
                    // --- GAGAL DARI SERVER (Misal: 401 Salah Password) ---
                    errorMessage = "Login Gagal: ${response.message()}"
                }
            } catch (e: Exception) {
                // --- ERROR KONEKSI / CRASH ---
                e.printStackTrace()
                errorMessage = "Terjadi kesalahan: ${e.localizedMessage}"
            } finally {
                // Selesai loading (baik sukses maupun gagal)
                isLoading = false
            }
        }
    }
}