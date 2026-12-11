package com.example.data.remote

import com.example.data.model.GasPingResponse
import com.example.data.model.GasShowcaseResponse
import com.example.data.model.WorkerAiResponse
import com.example.data.model.WorkerRequest
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

interface SisekarApiService {

    @GET
    suspend fun pingGas(
        @Url fullUrl: String,
        @Query("action") action: String = "ping"
    ): GasPingResponse

    @GET
    suspend fun getPublicShowcase(
        @Url fullUrl: String,
        @Query("action") action: String = "get_public_showcase",
        @Query("unit") unit: String = "ALL"
    ): GasShowcaseResponse

    @POST
    suspend fun analyzePublicAiWorker(
        @Url workerUrl: String,
        @Header("X-Project-ID") projectId: String,
        @Header("X-Public-Key") publicKey: String,
        @Body request: WorkerRequest
    ): WorkerAiResponse
}

object SisekarNetworkClient {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    val apiService: SisekarApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://script.google.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SisekarApiService::class.java)
    }

    fun normalizeDriveImageUrl(raw: String?): String {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return ""
        val pathRegex = Regex("/d/([a-zA-Z0-9_-]{15,})")
        pathRegex.find(value)?.groupValues?.getOrNull(1)?.let { id ->
            return "https://drive.google.com/thumbnail?id=$id&sz=w1200"
        }
        val queryRegex = Regex("[?&]id=([a-zA-Z0-9_-]{15,})")
        queryRegex.find(value)?.groupValues?.getOrNull(1)?.let { id ->
            return "https://drive.google.com/thumbnail?id=$id&sz=w1200"
        }
        if (Regex("^[a-zA-Z0-9_-]{20,}$").matches(value)) {
            return "https://drive.google.com/thumbnail?id=$value&sz=w1200"
        }
        return value
    }
}
