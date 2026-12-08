package com.example.ternakku.repositori

import android.content.Context
import com.example.ternakku.apiservice.AuthInterceptor
import com.example.ternakku.apiservice.TernakApiService
import com.example.ternakku.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val tokenManager: TokenManager
    val ternakRepository: TernakRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    // 10.0.2.2 mengarah ke localhost laptop dari Android Emulator
    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    override val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val apiService: TernakApiService by lazy {
        retrofit.create(TernakApiService::class.java)
    }

    override val ternakRepository: TernakRepository by lazy {
        NetworkTernakRepository(apiService, tokenManager)
    }
}