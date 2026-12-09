package com.example.ucp2pam_0021.data

import android.content.Context
import com.example.ucp2pam_0021.data.local.TokenManager
import com.example.ucp2pam_0021.data.remote.ApiConfig
import com.example.ucp2pam_0021.data.remote.ApiService
import com.example.ucp2pam_0021.data.remote.AuthInterceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val tokenManager: TokenManager
    val apiService: ApiService
    val ternakRepository: TernakRepository
}

class ContainerDataApp(private val context: Context) : ContainerApp {

    override val tokenManager: TokenManager by lazy { TokenManager(context) }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    override val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override val ternakRepository: TernakRepository by lazy {
        NetworkTernakRepository(apiService, tokenManager)
    }
}