package com.example.songrating.network

import android.util.Log
import com.example.songrating.BuildConfig
import com.example.songrating.dto.SongInfoDto
import com.example.songrating.dto.SongStatusDto
import com.example.songrating.exception.SongsNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object ApiService {
    private val JSON = "application/json; charset=utf-8".toMediaType()

    fun sendVote(betterSong: String, worseSong: String): Result<String> {
        return try {
            val payload = JSONObject().apply {
                put("better_song", betterSong)
                put("worse_song", worseSong)
            }

            val body = payload.toString().toRequestBody(JSON)
            val request = Request.Builder()
                .url("${BuildConfig.API_URL}/rate")
                .addHeader("Authorization", "Bearer ${BuildConfig.AUTH_TOKEN}")
                .post(body)
                .build()

            val response = ApiClient.client.newCall(request).execute()

            if (!response.isSuccessful) {
                return Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
            }

            val json = JSONObject(response.body.string())
            val message = json.optString("response", "(no message)")

            Result.success(message)
        }
        catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getRanks(): Result<JSONArray> {
        return try {
            val request = Request.Builder()
                .url("${BuildConfig.API_URL}/rate")
                .addHeader("Authorization", "Bearer ${BuildConfig.AUTH_TOKEN}")
                .get()
                .build()

            val response = ApiClient.client.newCall(request).execute()
            if (!response.isSuccessful) {
                return Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
            }

            val json = JSONObject(response.body.string())
            val ranks = json.getJSONArray("ranks")
            Result.success(ranks)
        }
        catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getEloRanks(): Result<JSONArray> {
        return try {
            val request = Request.Builder()
                .url("${BuildConfig.API_URL}/elo")
                .addHeader("Authorization", "Bearer ${BuildConfig.AUTH_TOKEN}")
                .get()
                .build()

            val response = ApiClient.client.newCall(request).execute()
            if (!response.isSuccessful) {
                return Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
            }

            val json = JSONObject(response.body.string())
            val ranks = json.getJSONArray("ranks")
            Result.success(ranks)
        }
        catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStatusBetweenSongs(song1: String, song2: String): Result<SongStatusDto> {
        return withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject().apply {
                    put("first_song", song1)
                    put("second_song", song2)
                }
                val body = payload.toString().toRequestBody(JSON)

                val request = Request.Builder()
                    .url("${BuildConfig.API_URL}/status")
                    .addHeader("Authorization", "Bearer ${BuildConfig.AUTH_TOKEN}")
                    .post(body)
                    .build()

                ApiClient.client.newCall(request).execute().use { response ->
                    when {
                        response.code == 404 -> {
                            Log.d("ApiService", response.toString())
                            Result.failure(SongsNotFoundException(response.message))
                        }
                        !response.isSuccessful -> {
                            val errorBody = response.body.string()
                            Log.e("ApiService", "HTTP ${response.code}: $errorBody")
                            Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                        }
                        else -> {
                            val json = JSONObject(response.body.string())
                            Log.d("ApiService", json.toString())
                            Result.success(
                                SongStatusDto(
                                    message = json.optString("message", ""),
                                    isCompared = json.optBoolean("is_compared", false)
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun getSongInfos(song: String): Result<SongInfoDto> {
        return try {
            val payload = JSONObject().apply {
                put("song", song)
            }
            val body = payload.toString().toRequestBody(JSON)

            val request = Request.Builder()
                .url("${BuildConfig.API_URL}/song_info")
                .addHeader("Authorization", "Bearer ${BuildConfig.AUTH_TOKEN}")
                .post(body)
                .build()

            val response = ApiClient.client.newCall(request).execute()
            if (response.code == 404) {
                Log.d("ApiService", response.toString())
                Result.failure(SongsNotFoundException(response.message))
            }
            else if (!response.isSuccessful) {
                val errorBody = response.body.string()
                Log.e("ApiService", "HTTP ${response.code}: $errorBody")
                Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
            }
            else {
                val json = JSONObject(response.body.string())
                Log.d("ApiService", json.toString())
                Result.success(
                    SongInfoDto(
                        graphRank = json.optInt("graph_rank", 0),
                        eloRank = json.optInt("elo_rank", 0),
                        eloScore = json.optDouble("elo_score", 0.0),
                        nbUpvotes = json.optInt("nb_upvotes", 0),
                        nbDownvotes = json.optInt("nb_downvotes", 0),
                        certitude = json.optDouble("certitude", 0.0)
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
