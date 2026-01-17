package com.example.nusantaraquest.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.nusantaraquest.data.model.User
import com.example.nusantaraquest.data.remote.RetrofitClient

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        const val KEY_TOKEN = "auth_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_NAME = "full_name"
        const val KEY_EMAIL = "email"
        const val KEY_ROLE = "role"
        const val KEY_LEVEL = "level"
        const val KEY_XP = "total_xp"
    }

    // 1. Simpan Token
    fun saveAuthToken(token: String) {
        val editor = prefs.edit()
        editor.putString(KEY_TOKEN, token)
        editor.apply()
        RetrofitClient.authToken = token
    }

    // 2. Simpan Data User (Login)
    fun saveUser(user: User) {
        val editor = prefs.edit()
        editor.putInt(KEY_USER_ID, user.userId)
        editor.putString(KEY_NAME, user.fullName)
        editor.putString(KEY_EMAIL, user.email)
        editor.putString(KEY_ROLE, user.role)

        // 🔥 PERBAIKAN: Gunakan elvis operator (?:) untuk menangani null
        // Jika user.level null, simpan angka 1
        editor.putInt(KEY_LEVEL, user.level ?: 1)
        // Jika user.totalXp null, simpan angka 0
        editor.putInt(KEY_XP, user.totalXp ?: 0)

        editor.apply()
    }

    // ... (Sisa fungsi getter di bawah ini TETAP SAMA, tidak perlu diubah) ...

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, 0)
    fun getUserName(): String = prefs.getString(KEY_NAME, "Traveler") ?: "Traveler"

    fun getUserRole(): String {
        return prefs.getString(KEY_ROLE, "TRAVELER") ?: "TRAVELER"
    }

    fun getGameLevel(): Int = prefs.getInt(KEY_LEVEL, 1)

    fun isAdmin(): Boolean {
        val role = getUserRole()
        return role.equals("ADMIN", ignoreCase = true)
    }

    fun isLoggedIn(): Boolean = getToken() != null

    fun clearSession() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
        RetrofitClient.authToken = null
    }
}