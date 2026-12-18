package com.analyzer.football

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class NetworkClient(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("football_analyzer_prefs", Context.MODE_PRIVATE)

    // Увеличенные таймауты (до 6 минут) для полного парсинга и анализа через Ollama
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(360, TimeUnit.SECONDS)
        .writeTimeout(360, TimeUnit.SECONDS)
        .callTimeout(360, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val gson = Gson()

    fun getServerIp(): String {
        return prefs.getString("server_ip", "192.168.199.107") ?: "192.168.199.107"
    }

    fun setServerIp(ip: String) {
        prefs.edit().putString("server_ip", ip.trim()).apply()
    }

    suspend fun fetchMatches(refresh: Boolean = false): Result<List<MatchModel>> {
        return withContext(Dispatchers.IO) {
            try {
                val ip = getServerIp()
                val url = "http://$ip:8000/api/matches?refresh=$refresh"

                val request = Request.Builder()
                    .url(url)
                    .header("Connection", "keep-alive")
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("Код ошибки сервера: ${response.code}")
                    )
                }

                val body = response.body?.string()
                    ?: return@withContext Result.failure(IOException("Пустой ответ"))

                val listType = object : TypeToken<List<MatchModel>>() {}.type
                val matches: List<MatchModel> = gson.fromJson(body, listType)
                Result.success(matches)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
