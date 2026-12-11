package ru.gameexplorer.data.model

import com.google.gson.annotations.SerializedName

internal data class GamesPageDto(
    val data: List<GameDto?>?,
    @SerializedName("next_cursor") val nextCursor: String?,
)

internal data class GameDto(
    val id: String?,
    @SerializedName("name") val title: String?,
    @SerializedName("background_image") val posterUrl: String?,
    val genres: List<NamedDto?>?,
    val platforms: List<NamedDto?>?,
    val tags: List<NamedDto?>?,
    val screenshots: List<ScreenshotDto?>?,
)

internal data class NamedDto(val name: String?)