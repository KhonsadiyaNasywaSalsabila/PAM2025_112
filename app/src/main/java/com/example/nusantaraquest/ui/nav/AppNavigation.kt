package com.example.nusantaraquest.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nusantaraquest.ui.admin.AdminAddStageScreen
import com.example.nusantaraquest.ui.admin.AdminDashboardScreen
import com.example.nusantaraquest.ui.admin.AdminFormQuestScreen
import com.example.nusantaraquest.ui.admin.AdminRewardScreen
import com.example.nusantaraquest.ui.auth.LoginScreen
import com.example.nusantaraquest.ui.auth.RegisterScreen
import com.example.nusantaraquest.ui.auth.VideoLandingScreen
import com.example.nusantaraquest.ui.detail.DetailQuestScreen
import com.example.nusantaraquest.ui.gameplay.GameplayMapScreen
import com.example.nusantaraquest.ui.home.HomeScreen
import com.example.nusantaraquest.ui.profile.EditProfileScreen
import com.example.nusantaraquest.ui.profile.ProfileScreen
import com.example.nusantaraquest.ui.reward.RewardInventoryScreen
import com.example.nusantaraquest.utils.SessionManager

@Composable
fun AppNavigation(
    navController: NavHostController,
    sessionManager: SessionManager
) {
    // 1. ATUR HALAMAN AWAL OTOMATIS
    val startDest = if (sessionManager.isLoggedIn()) {
        if (sessionManager.isAdmin()) "admin_dashboard" else "home"
    } else {
        "landing_page"
    }

    // 2. DAFTAR RUTE (ROUTES)
    NavHost(navController = navController, startDestination = startDest) {

        // --- 0. LANDING PAGE ---
        composable("landing_page") { VideoLandingScreen(navController) }

        // --- 1. LOGIN ---
        composable("login") { LoginScreen(navController, sessionManager) }

        // --- 2. REGISTER ---
        composable("register") { RegisterScreen(navController) }

        // --- 3. HOME (User Biasa) ---
        composable("home") { HomeScreen(navController, sessionManager) }

        // --- 4. DETAIL QUEST ---
        composable(
            route = "detail_quest/{questId}",
            arguments = listOf(navArgument("questId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("questId") ?: 0
            DetailQuestScreen(
                navController = navController,
                questId = id,
                sessionManager = sessionManager
            )
        }

        // --- 5. ADMIN DASHBOARD ---
        composable("admin_dashboard") { AdminDashboardScreen(navController, sessionManager) }

        // --- 6. ADMIN FORM (Tambah/Edit Quest) ---
        composable(
            route = "admin_form_quest/{questId}",
            arguments = listOf(navArgument("questId") { type = NavType.IntType })
        ) { backStackEntry ->
            val questId = backStackEntry.arguments?.getInt("questId") ?: 0
            AdminFormQuestScreen(
                navController = navController,
                questId = questId,
                sessionManager = sessionManager
            )
        }

        // --- 7. ADMIN ADD STAGE (MODE TAMBAH BARU) ---
        composable(
            route = "admin_add_stage/{questId}/{nextSeq}",
            arguments = listOf(
                navArgument("questId") { type = NavType.IntType },
                navArgument("nextSeq") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("questId") ?: 0
            val seq = backStackEntry.arguments?.getInt("nextSeq") ?: 1

            AdminAddStageScreen(
                navController = navController,
                questId = id,
                initialSeq = seq,
                stageId = 0, // 0 Menandakan Mode CREATE
                sessionManager = sessionManager
            )
        }

        // 👇 [BARU] 8. ADMIN EDIT STAGE (MODE UPDATE) ---
        composable(
            route = "admin_edit_stage/{stageId}",
            arguments = listOf(navArgument("stageId") { type = NavType.IntType })
        ) { backStackEntry ->
            val stageId = backStackEntry.arguments?.getInt("stageId") ?: 0

            // Kita gunakan Screen yang sama, tapi kirim stageId yang valid
            // questId & initialSeq diberi nilai dummy karena data akan diload dari server berdasarkan stageId
            AdminAddStageScreen(
                navController = navController,
                questId = 0,
                initialSeq = 0,
                stageId = stageId, // ID valid Menandakan Mode EDIT
                sessionManager = sessionManager
            )
        }

        // --- 9. ADMIN REWARD ---
        composable(
            route = "admin_reward/{questId}",
            arguments = listOf(navArgument("questId") { type = NavType.IntType })
        ) { backStackEntry ->
            val questId = backStackEntry.arguments?.getInt("questId") ?: 0
            AdminRewardScreen(navController = navController, questId = questId)
        }

        // --- 10. GAMEPLAY MAP (TRAVELER) ---
        composable(
            route = "gameplay_map/{questId}",
            arguments = listOf(navArgument("questId") { type = NavType.IntType })
        ) { backStackEntry ->
            val questId = backStackEntry.arguments?.getInt("questId") ?: 0

            GameplayMapScreen(
                navController = navController,
                questId = questId
            )
        }

        // --- 11. PROFILE (PASPOR DIGITAL) ---
        composable("profile") {
            ProfileScreen(
                navController = navController,
                sessionManager = sessionManager
            )
        }
        // 👇 RUTE BARU: INVENTARIS HADIAH
        composable("reward_inventory") {
            RewardInventoryScreen(navController = navController)
        }

        composable(
            route = "edit_profile/{userJson}",
            arguments = listOf(navArgument("userJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val userJson = backStackEntry.arguments?.getString("userJson") ?: ""
            EditProfileScreen(
                navController = navController,
                userJson = userJson
            )
        }
    }
}