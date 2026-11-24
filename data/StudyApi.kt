package com.aistudyloop.data

import com.aistudyloop.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class GenerateRequest(val goal: String, val material: String, val timeframe: String, val pdfBase64: String?, val level: String, val minutesPerDay: Int)
data class PlanDto(val day: Int, val topic: String, val tasks: List<String>)
data class QuizDto(val day: Int, val question: String, val options: List<String>, val answer: String, val explanation: String)
data class GenerateResponse(val plan: List<PlanDto>, val quizzes: List<QuizDto>)
data class ExplainRequest(val question: String, val userAnswer: String, val correctAnswer: String, val context: String)
data class ExplainResponse(val explanation: String)

interface StudyApi {
    @POST("api/generate") suspend fun generate(@Body request: GenerateRequest): GenerateResponse
    @POST("api/explain") suspend fun explain(@Body request: ExplainRequest): ExplainResponse

    companion object {
        fun create(): StudyApi = Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL)
            .client(OkHttpClient.Builder().callTimeout(140, TimeUnit.SECONDS).readTimeout(130, TimeUnit.SECONDS).build())
            .addConverterFactory(GsonConverterFactory.create()).build().create(StudyApi::class.java)
    }
}
