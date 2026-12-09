package com.example.ternakku.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    /**
     * PENTING (dibuktikan di mesin ini):
     * Emulator TIDAK bisa menjangkau host lewat 10.0.2.2 (koneksi timeout),
     * jadi dipakai adb reverse:
     *     adb reverse tcp:3000 tcp:3000
     * sehingga 127.0.0.1:3000 di dalam emulator = localhost:3000 di komputer.
     *
     * Kalau adb reverse tidak dipakai, ganti ke "http://10.0.2.2:3000/api/v1/".
     * Kalau memakai HP fisik, ganti dengan IP komputer, misal
     * "http://192.168.1.10:3000/api/v1/".
     */
    const val BASE_URL = "http://127.0.0.1:3000/api/v1/"

    private const val TIMEOUT_SECONDS = 30L

    fun create(): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Interceptor JWT: menambahkan header Authorization pada setiap request.
        val authInterceptor = okhttp3.Interceptor { chain ->
            val token = TokenHolder.token
            val request = if (token.isNullOrBlank()) {
                chain.request()
            } else {
                chain.request()
                    .newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            }
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
