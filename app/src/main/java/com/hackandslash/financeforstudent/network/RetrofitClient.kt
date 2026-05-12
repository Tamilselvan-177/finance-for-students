package com.hackandslash.financeforstudent.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // UPDATED: Using your machine's current Wi-Fi IP from ipconfig
    private const val BASE_URL = "http://192.168.100.4:8000/"

    private var authToken: String? = null
    private var onUnauthorized: (() -> Unit)? = null

    fun setToken(token: String?) {
        authToken = token
    }

    fun setUnauthorizedHandler(handler: (() -> Unit)?) {
        onUnauthorized = handler
    }

    private val authInterceptor = Interceptor { chain ->
        val requestBuilder = chain.request().newBuilder()
        val hasAuthToken = !authToken.isNullOrEmpty()
        authToken?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }
        val response = chain.proceed(requestBuilder.build())
        if (hasAuthToken && response.code == 401) {
            onUnauthorized?.invoke()
        }
        response
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        // Coach and parser requests can take longer when Ollama is generating responses.
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .addInterceptor(authInterceptor)
        .build()

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }
}
