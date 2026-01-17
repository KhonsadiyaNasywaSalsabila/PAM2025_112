package com.example.nusantaraquest.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nusantaraquest.data.remote.RetrofitClient
import com.example.nusantaraquest.data.repository.AuthRepository
import com.example.nusantaraquest.data.repository.QuestRepository
import com.example.nusantaraquest.ui.admin.AdminRewardViewModel
import com.example.nusantaraquest.ui.admin.AdminViewModel
import com.example.nusantaraquest.ui.auth.LoginViewModel
import com.example.nusantaraquest.ui.auth.RegisterViewModel
import com.example.nusantaraquest.ui.detail.DetailViewModel
import com.example.nusantaraquest.ui.gameplay.GameplayViewModel
import com.example.nusantaraquest.ui.home.HomeViewModel
import com.example.nusantaraquest.ui.profile.EditProfileViewModel
import com.example.nusantaraquest.ui.profile.ProfileViewModel // 👈 Import ini
import com.example.nusantaraquest.ui.reward.RewardViewModel
import com.example.nusantaraquest.utils.SessionManager

class ViewModelFactory(
    private val questRepository: QuestRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // --- GROUP QUEST (Butuh QuestRepository) ---
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            return AdminViewModel(questRepository) as T
        }
        if (modelClass.isAssignableFrom(AdminRewardViewModel::class.java)) {
            return AdminRewardViewModel(questRepository) as T
        }
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(questRepository, authRepository) as T
        }
        if (modelClass.isAssignableFrom(DetailViewModel::class.java)) {
            return DetailViewModel(questRepository) as T
        }
        if (modelClass.isAssignableFrom(GameplayViewModel::class.java)) {
            return GameplayViewModel(questRepository) as T
        }

        // --- GROUP AUTH (Butuh AuthRepository) ---
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(authRepository) as T
        }
        if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            return RegisterViewModel(authRepository) as T
        }

        // --- GROUP HYBRID (Butuh Auth & Quest Repository) ---
        // 👇 PROFILE VIEW MODEL (Untuk XP dan Paspor)
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(authRepository, questRepository) as T
        }
        if (modelClass.isAssignableFrom(RewardViewModel::class.java)) {
            return RewardViewModel(questRepository) as T
        }
        // 👇 TAMBAHKAN INI (Edit Profile)
        if (modelClass.isAssignableFrom(EditProfileViewModel::class.java)){
            return EditProfileViewModel(authRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
    }

    companion object {
        @Volatile
        private var instance: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory =
            instance ?: synchronized(this) {
                val apiService = RetrofitClient.instance
                val sessionManager = SessionManager(context)
                val questRepo = QuestRepository(apiService)
                val authRepo = AuthRepository(apiService, sessionManager)

                instance ?: ViewModelFactory(questRepo, authRepo).also { instance = it }
            }
    }
}