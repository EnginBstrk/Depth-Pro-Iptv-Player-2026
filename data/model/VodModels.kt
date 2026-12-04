package com.example.xcplayer.data.model

import com.google.gson.annotations.SerializedName

data class VodStreamDto(
    val num: Int?,
    val name: String,
    @SerializedName("stream_id") val streamId: Int,
    @SerializedName("stream_icon") val streamIcon: String?,
    @SerializedName("category_id") val categoryId: String?,
    @SerializedName("container_extension") val containerExtension: String? = "mp4",
    val rating: String? = ""
)

data class SeriesDto(
    val num: Int?,
    val name: String,
    @SerializedName("series_id") val seriesId: Int,
    val cover: String?,
    val plot: String?,
    val rating: String?,
    @SerializedName("category_id") val categoryId: String?
)

data class SeriesInfoResponse(
    val episodes: Map<String, List<EpisodeDto>>? // Sezon numarası -> Bölüm listesi
)

data class EpisodeDto(
    val id: String,
    @SerializedName("episode_num") val episodeNum: Int,
    val title: String,
    @SerializedName("container_extension") val containerExtension: String? = "mp4"
)

