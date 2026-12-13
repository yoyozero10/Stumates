package com.aistudyloop.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/** HTTP contract of the StudyLoop backend (backend/.../api/StudyController.java). */
interface StudyApi {
    @POST("api/generate") suspend fun generate(@Body request: GenerateRequest): GenerateResponse
    @POST("api/explain") suspend fun explain(@Body request: ExplainRequest): ExplainResponse

    companion object {
        /** Long timeouts: generating a roadmap can take up to two minutes. */
        fun create(baseUrl: String): StudyApi = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(OkHttpClient.Builder().callTimeout(140, TimeUnit.SECONDS).readTimeout(130, TimeUnit.SECONDS).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StudyApi::class.java)
    }
}
