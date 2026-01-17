package com.example.nusantaraquest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.* // Import penting untuk state (remember, mutableStateOf)
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.nusantaraquest.data.remote.RetrofitClient
import com.example.nusantaraquest.ui.nav.AppNavigation
import com.example.nusantaraquest.ui.components.SafetyDialog // Import Komponen Dialog Baru
import com.example.nusantaraquest.utils.SessionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ===============================================================
        // 1. LOGIKA SINKRONISASI TOKEN (PENTING!)
        // ===============================================================
        val sessionManager = SessionManager(this)
        val savedToken = sessionManager.getToken()

        if (!savedToken.isNullOrEmpty()) {
            // Restore token ke Retrofit agar user tidak perlu login ulang
            // jika session masih valid di HP.
            RetrofitClient.authToken = savedToken
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // ===========================================================
                    // 2. STATE PERINGATAN KESELAMATAN (SR-SAFE-01)
                    // ===========================================================
                    // Default TRUE agar dialog langsung muncul saat aplikasi dibuka
                    var showSafetyDialog by remember { mutableStateOf(true) }

                    // 3. SETUP NAVIGASI
                    val navController = rememberNavController()

                    // 4. LOAD NAVIGASI UTAMA (Sebagai Background)
                    // Aplikasi tetap memuat halaman di belakang (Home/Login),
                    // tapi user belum bisa interaksi karena tertutup dialog.
                    AppNavigation(
                        navController = navController,
                        sessionManager = sessionManager
                    )

                    // 5. TAMPILKAN DIALOG DI ATAS NAVIGASI (OVERLAY)
                    if (showSafetyDialog) {
                        SafetyDialog(
                            onDismiss = {
                                // Saat tombol "SAYA MENGERTI" ditekan, dialog hilang
                                showSafetyDialog = false
                            }
                        )
                    }
                }
            }
        }
    }
}