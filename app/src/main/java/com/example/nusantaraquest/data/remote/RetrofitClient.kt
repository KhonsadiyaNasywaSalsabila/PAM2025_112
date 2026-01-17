package com.example.nusantaraquest.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // URL Server
    private const val BASE_URL = "http://10.0.2.2:5000/"

    // Variabel Token
    var authToken: String? = null

    // Konfigurasi Client
    private val client: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()

                if (!authToken.isNullOrEmpty()) {
                    requestBuilder.header("Authorization", "Bearer $authToken")
                }

                chain.proceed(requestBuilder.build())
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // 👇 TAMBAHKAN FUNGSI INI DI PALING BAWAH (SEBELUM KURUNG KURAWAL TUTUP)
    // Fungsi ini mengubah path relatif (misal: "uploads/gambar.jpg")
    // menjadi URL lengkap (misal: "http://10.0.2.2:5000/uploads/gambar.jpg")
    fun getImageUrl(filename: String?): String {
        if (filename.isNullOrEmpty()) return ""

        // 1. Bersihkan path (Ganti backslash Windows jadi slash biasa)
        var cleanPath = filename.replace("\\", "/")

        // 2. Jika sudah berupa URL lengkap (misal dari internet), pakai langsung
        if (cleanPath.startsWith("http")) return cleanPath

        // 3. Hapus slash di awal jika ada
        if (cleanPath.startsWith("/")) cleanPath = cleanPath.substring(1)

        // 4. [PENTING] Cek apakah path sudah ada folder 'uploads/'
        // Data database Anda: "17685...png" (Tidak ada 'uploads/')
        // Jadi kita harus menambahkannya manual.
        if (!cleanPath.startsWith("uploads/")) {
            cleanPath = "uploads/$cleanPath"
        }

        // Hasil Akhir: http://10.0.2.2:5000/uploads/17685...png
        return "$BASE_URL$cleanPath"
    }
}