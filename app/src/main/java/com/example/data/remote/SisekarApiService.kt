package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.GasPingResponse
import com.example.data.model.GasShowcaseResponse
import com.example.data.model.GasVisitorAnalyticsResponse
import com.example.data.model.WorkerAiResponse
import com.example.data.model.WorkerRequest
import com.example.security.CyberSecurityGuard
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.ConnectionSpec
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url
import java.io.IOException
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
        @Query("unit") unit: String = "ALL",
        @Query("platform") platform: String = "android",
        @Query("source") source: String = "android_app",
        @Query("channel") channel: String = "android"
    ): GasShowcaseResponse

    @GET
    suspend fun getVisitorAnalytics(
        @Url fullUrl: String,
        @Query("action") action: String = "get_visitor_analytics",
        @Query("platform") platform: String = "android"
    ): GasVisitorAnalyticsResponse

    @GET
    suspend fun trackPortalVisit(
        @Url fullUrl: String,
        @Query("action") action: String = "track_visit",
        @Query("platform") platform: String = "android",
        @Query("source") source: String = "android_app",
        @Query("unit") unit: String = "ALL"
    ): ResponseBody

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

    /**
     * Memastikan seluruh permintaan & pengalihan HTTP hanya menuju domain resmi terizinkan via HTTPS.
     */
    private val securityEndpointInterceptor = Interceptor { chain ->
        val req = chain.request()
        val urlStr = req.url.toString()
        if (!CyberSecurityGuard.isAllowedApiEndpoint(urlStr)) {
            throw IOException("Koneksi diblokir oleh kebijakan keamanan: tujuan tidak masuk daftar domain resmi HTTPS.")
        }
        val hardenedRequest = req.newBuilder()
            .header("X-Client-Platform", "android-sisekar")
            .header("Accept", "application/json")
            .build()
        chain.proceed(hardenedRequest)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            redactHeader("X-Public-Key")
            redactHeader("X-Activation-PIN")
            redactHeader("Authorization")
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(securityEndpointInterceptor)
            .addNetworkInterceptor(securityEndpointInterceptor)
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
        return CyberSecurityGuard.sanitizeDriveImageUrl(raw)
    }
}
