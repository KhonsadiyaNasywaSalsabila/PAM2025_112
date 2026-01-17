package com.example.nusantaraquest.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusantaraquest.data.model.User
import com.example.nusantaraquest.data.repository.AuthRepository
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class EditProfileViewModel(private val repository: AuthRepository) : ViewModel() {

    // State Form
    var fullNameInput by mutableStateOf("")
    var selectedImageFile: File? by mutableStateOf(null)
    var currentImageUrl by mutableStateOf<String?>(null) // Preview gambar lama

    // State Status
    var isLoading by mutableStateOf(false)
    var successMessage by mutableStateOf<String?>(null)
    var errorMessage by mutableStateOf<String?>(null)

    // Inisialisasi data awal (saat layar dibuka)
    fun initData(user: User?) {
        user?.let {
            fullNameInput = it.fullName
            currentImageUrl = it.profileImage
        }
    }

    fun saveChanges(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                // 1. Siapkan Nama (RequestBody)
                val nameBody = fullNameInput.toRequestBody("text/plain".toMediaTypeOrNull())

                // 2. Siapkan Gambar (MultipartBody.Part) - Jika ada file baru
                val imagePart = selectedImageFile?.let { file ->
                    val reqFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("profile_image", file.name, reqFile)
                }

                // 3. Kirim ke Repository
                val response = repository.updateProfile(nameBody, imagePart)

                if (response.isSuccessful) {
                    successMessage = "Profil berhasil diperbarui!"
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
}