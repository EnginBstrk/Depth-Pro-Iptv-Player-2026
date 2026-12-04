package com.example.xcplayer.data.model

import android.util.Base64
import com.google.gson.annotations.SerializedName

data class XtreamCredentials(
    val serverUrl: String, // Örn: http://domain.com:8080
    val username: String,
    val password: String
)

data class AuthResponse(
    @SerializedName("user_info") val userInfo: UserInfo?,
    @SerializedName("server_info") val serverInfo: ServerInfo?
)

data class UserInfo(
    val username: String?,
    val status: String?,
    @SerializedName("exp_date") val expDate: String?
)

data class ServerInfo(
    val url: String?,
    val port: String?,
    @SerializedName("time_now") val timeNow: String?
)

data class CategoryDto(
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String
)

data class StreamDto(
    val num: Int?,
    val name: String,
    @SerializedName("stream_id") val streamId: Int,
    @SerializedName("stream_icon") val streamIcon: String?,
    @SerializedName("category_id") val categoryId: String?,
    @SerializedName("tv_archive") val tvArchive: Int? = 0, // 1 ise Catch-up destekli
    @SerializedName("tv_archive_duration") val tvArchiveDuration: Int? = 0
)

data class EpgResponse(
    @SerializedName("epg_listings") val epgListings: List<EpgItem>?
)

data class EpgItem(
    val id: String?,
    val title: String?,
    val description: String?,
    val start: String?,
    val end: String?,
    @SerializedName("start_timestamp") val startTimestamp: String?,
    @SerializedName("stop_timestamp") val stopTimestamp: String?,
    @SerializedName("has_archive") val hasArchive: Int? = 0
) {
    fun decodedTitle(): String = decodeBase64(title)
    fun decodedDescription(): String = decodeBase64(description)

    private fun decodeBase64(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return try {
            String(Base64.decode(raw, Base64.DEFAULT), Charsets.UTF_8)
        } catch (e: Exception) {
            raw
        }
    }
}

data class AppSettings(
    val autoPlayLastChannel: Boolean = true,
    val sortCategories: String = "Default",
    val sortContent: String = "Default",
    val hiddenCategories: Set<String> = emptySet(),
    val pinnedCategories: Set<String> = emptySet(),
    val searchInSelectedCategory: Boolean = false,
    val lockMacAddress: Boolean = false,
    val epgOffsetHours: Int = 0,
    val showEmptyContentScreen: Boolean = true
)
