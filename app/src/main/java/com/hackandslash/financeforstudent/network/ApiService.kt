package com.hackandslash.financeforstudent.network

import com.hackandslash.financeforstudent.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("api/auth/register/")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api/auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // Home
    @GET("api/home/")
    suspend fun getHomeData(): Response<HomeData>

    // Track
    @POST("api/track/sms/")
    suspend fun sendSMS(@Body body: Map<String, String>): Response<PendingSMSTransaction>

    @POST("api/track/confirm/{id}/")
    suspend fun confirmSMS(@Path("id") id: String): Response<ActionResult>

    @POST("api/track/manual/")
    suspend fun addManualEntry(@Body entry: ManualEntry): Response<ActionResult>

    @POST("api/track/parse/")
    suspend fun parseVoiceText(@Body body: Map<String, String>): Response<Map<String, List<ParsedTransaction>>>

    @GET("api/track/")
    suspend fun getTransactions(): Response<List<TransactionHistoryItem>>

    @GET("api/track/history/")
    suspend fun getTransactionHistoryPage(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int = 20
    ): Response<TransactionHistoryPage>

    // Levels
    @GET("api/levels/")
    suspend fun getLevels(): Response<List<LevelNode>>

    @GET("api/levels/{id}/")
    suspend fun getLevelDetail(@Path("id") id: Int): Response<LevelDetail>

    @POST("api/levels/{id}/quiz/")
    suspend fun submitQuiz(@Path("id") id: Int, @Body body: QuizSubmitRequest): Response<ActionResult>

    // Coach
    @GET("api/coach/")
    suspend fun getCoachData(): Response<CoachData>

    @POST("api/coach/chat/")
    suspend fun sendCoachMessage(@Body body: CoachChatRequest): Response<CoachData>
}
