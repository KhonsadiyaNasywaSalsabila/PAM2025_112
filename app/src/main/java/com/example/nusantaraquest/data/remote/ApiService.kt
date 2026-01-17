package com.example.nusantaraquest.data.remote

import com.example.nusantaraquest.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==========================================
    // 1. AUTHENTICATION (Login & Register)
    // ==========================================

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    // ==========================================
    // 2. USER DATA (Profile)
    // ==========================================

    @GET("api/users/profile")
    suspend fun getProfile(): Response<User>

    // 👇 TAMBAHKAN INI (Update Profil)
    @Multipart
    @PUT("api/users/profile")
    suspend fun updateProfile(
        @Part("full_name") fullName: RequestBody,
        @Part profileImage: MultipartBody.Part? // Boleh null jika user tidak ganti foto
    ): Response<User>


    // ==========================================
    // 3. FITUR QUEST (Public Read - Untuk Traveler)
    // ==========================================

    @GET("api/quests")
    suspend fun getAllQuests(): Response<List<Quest>>

    // ==========================================
    // 4. FITUR ADMIN (CRUD Quest)
    // ==========================================

    @Multipart
    @POST("api/admin/quests")
    suspend fun createQuest(
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("highlights") highlights: RequestBody,
        @Part("category") category: RequestBody,
        @Part("difficulty") difficulty: RequestBody,
        @Part("reward_xp") rewardXp: RequestBody,
        @Part("est_duration") duration: RequestBody,
        @Part("total_dist") distance: RequestBody,
        @Part("start_location_name") startLoc: RequestBody,
        @Part("finish_location_name") finishLoc: RequestBody,
        @Part("latitude") lat: RequestBody,
        @Part("longitude") lon: RequestBody,
        @Part thumbnail: MultipartBody.Part,
        @Part stamp: MultipartBody.Part?
    ): Response<Void>

    @DELETE("api/admin/quests/{id}")
    suspend fun deleteQuest(@Path("id") id: Int): Response<Void>

    @Multipart
    @PUT("api/admin/quests/{id}")
    suspend fun updateQuest(
        @Path("id") id: Int,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("highlights") highlights: RequestBody,
        @Part("category") category: RequestBody,
        @Part("difficulty") difficulty: RequestBody,
        @Part("reward_xp") rewardXp: RequestBody,
        @Part("est_duration") duration: RequestBody,
        @Part("total_dist") distance: RequestBody,
        @Part("start_location_name") startLoc: RequestBody,
        @Part("finish_location_name") finishLoc: RequestBody,
        @Part("latitude") lat: RequestBody,
        @Part("longitude") lon: RequestBody,
        @Part thumbnail: MultipartBody.Part?,
        @Part stamp: MultipartBody.Part?
    ): Response<Void>

    // 👇 [FIX] SINKRONISASI STAGE CONTROLLER BACKEND
    @Multipart
    @POST("api/admin/stages") // URL POST tanpa ID
    suspend fun createStage(
        @Part("quest_id") questId: RequestBody, // ID masuk ke Body/Part
        @Part("riddle_text") riddleText: RequestBody, // Backend minta 'riddle_text'
        @Part("lat") lat: RequestBody,
        @Part("lon") lon: RequestBody,
        @Part("location_name") locationName: RequestBody,
        @Part("sequence") sequence: RequestBody,
        @Part("radius") radius: RequestBody,
        @Part("correct_answer") correctAnswer: RequestBody?, // Backend sekarang support ini
        @Part("hints") hintsJson: RequestBody
    ): Response<ResponseBody>

    // 👇 [BARU] Ambil Detail Stage untuk Edit
    @GET("api/admin/stages/detail/{id}")
    suspend fun getStageDetail(@Path("id") stageId: Int): Response<QuestStage>

    // 👇 [BARU] Update Stage
    @Multipart
    @PUT("api/admin/stages/{id}")
    suspend fun updateStage(
        @Path("id") stageId: Int,
        // Kita tidak perlu kirim quest_id saat update, tapi parameter lain sama
        @Part("riddle_text") riddleText: RequestBody,
        @Part("lat") lat: RequestBody,
        @Part("lon") lon: RequestBody,
        @Part("location_name") locationName: RequestBody,
        @Part("sequence") sequence: RequestBody,
        @Part("radius") radius: RequestBody,
        @Part("correct_answer") correctAnswer: RequestBody?,
        @Part("hints") hintsJson: RequestBody
    ): Response<ResponseBody>

    // 👇 INI PERBAIKAN UTAMA UNTUK DELETE STAGE
    @DELETE("api/admin/stages/{id}")
    suspend fun deleteStage(@Path("id") stageId: Int): Response<Void>

    // ==========================================
    // 5. GAMEPLAY & DETAIL (Stages, Hints, Rewards)
    // ==========================================

    // 👇 [FIX] Sesuai route backend: router.get('/:questId')
    @GET("api/admin/stages/{id}")
    suspend fun getQuestStages(@Path("id") questId: Int): Response<List<QuestStage>>

    @GET("api/quests/{id}/rewards")
    suspend fun getQuestRewards(@Path("id") questId: Int): Response<List<QuestReward>>

    @Multipart
    @POST("api/admin/rewards")
    suspend fun createReward(
        @Part("quest_id") questId: RequestBody,
        @Part("type") type: RequestBody,
        @Part("content_text") contentText: RequestBody?,
        @Part("voucher_code") voucherCode: RequestBody?,
        @Part mediaFile: MultipartBody.Part?
    ): Response<ResponseBody>

    @DELETE("api/admin/rewards/{id}")
    suspend fun deleteReward(@Path("id") rewardId: Int): Response<ResponseBody>

    @GET("api/rewards/my-rewards") // Sesuaikan dengan prefix di server.js (misal app.use('/api/rewards', ...))
    suspend fun getMyRewards(): Response<List<QuestReward>>

    @GET("api/stages/{id}/hints")
    suspend fun getStageHints(@Path("id") stageId: Int): Response<List<StageHint>>

    @POST("api/gameplay/use-hint")
    suspend fun useHint(@Body request: Map<String, Int>): Response<HintResponse>

    // ==========================================
    // 6. PASSPORT / PROGRESS GAME
    // ==========================================

    @GET("api/passports")
    suspend fun getUserPassports(): Response<List<UserPassport>>

    @POST("api/passports")
    suspend fun startQuest(@Body request: StartQuestRequest): Response<UserPassport>

    @GET("api/gameplay/status/{questId}")
    suspend fun getQuestStatus(@Path("questId") questId: Int): Response<QuestStatusResponse>

    // 👇 [BARU] Endpoint untuk menyelesaikan quest (Trigger XP & Stempel)
    @POST("api/quests/{id}/complete")
    suspend fun completeQuest(@Path("id") questId: Int): Response<ResponseBody>

    // ... endpoint lainnya ...

    // 2. SIMPAN PROGRESS (Save State)
    // Return Unit karena kita hanya butuh status code 200 OK
    @POST("api/gameplay/progress")
    suspend fun updateStageProgress(@Body request: UpdateProgressRequest): Response<Unit>
}