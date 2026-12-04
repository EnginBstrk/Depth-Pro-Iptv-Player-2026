package com.example.xcplayer.data.api

import com.example.xcplayer.data.model.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.*

interface XtreamApi {
    @GET("player_api.php")
    suspend fun login(
        @Query("username") user: String,
        @Query("password") pass: String
    ): AuthResponse

    @GET("player_api.php")
    suspend fun getCategories(
        @Query("username") user: String,
        @Query("password") pass: String,
        @Query("action") action: String
    ): List<CategoryDto>

    @GET("player_api.php")
    suspend fun getStreams(
        @Query("username") user: String,
        @Query("password") pass: String,
        @Query("action") action: String,
        @Query("category_id") categoryId: String? = null
    ): List<StreamDto>

    @GET("player_api.php")
    suspend fun getFullEpg(
        @Query("username") user: String,
        @Query("password") pass: String,
        @Query("action") action: String = "get_simple_data_table",
        @Query("stream_id") streamId: Int
    ): EpgResponse
}

class XtreamRepository(private val creds: XtreamCredentials) {
    private val baseUrl = if (creds.serverUrl.endsWith("/")) creds.serverUrl else "${creds.serverUrl}/"

    val api: XtreamApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(XtreamApi::class.java)

    // Canlı TV Yayın Linki
    fun buildLiveUrl(streamId: Int): String =
        "${baseUrl}live/${creds.username}/${creds.password}/$streamId.ts"

    // Film (VOD) Linki
    fun buildVodUrl(streamId: Int, ext: String = "mp4"): String =
        "${baseUrl}movie/${creds.username}/${creds.password}/$streamId.$ext"

    // Catch-Up (Tekrar İzle / Timeshift) Yayın Linki
    // Format: http://server/timeshift/user/pass/duration/YYYY-MM-DD:HH-mm/stream_id.ts
    fun buildCatchupUrl(streamId: Int, startTimestampSec: Long, stopTimestampSec: Long): String {
        val durationMinutes = ((stopTimestampSec - startTimestampSec) / 60).coerceAtLeast(1)
        val sdf = SimpleDateFormat("yyyy-MM-dd:HH-mm", Locale.US)
        val formattedStart = sdf.format(Date(startTimestampSec * 1000L))
        return "${baseUrl}timeshift/${creds.username}/${creds.password}/$durationMinutes/$formattedStart/$streamId.ts"
    }
}
