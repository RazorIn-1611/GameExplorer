package ru.gameexplorer.data

import retrofit2.http.GET
import retrofit2.http.Query
import ru.gameexplorer.data.model.GameDto
import ru.gameexplorer.data.model.GamesPageDto
import ru.gameexplorer.data.model.NamedDto
import ru.gameexplorer.domain.Game

internal interface GamesApi {
    @GET("games/infinite-scroll")
    suspend fun page(@Query("cursor") cursor: String?): GamesPageDto?
}

internal fun GameDto.toGame(): Game? {
    val gameId = id?.takeIf(String::isNotBlank) ?: return null
    val gameTitle = title?.trim()?.takeIf(String::isNotEmpty) ?: return null
    val images = screenshots.orEmpty()
        .mapNotNull { it?.url?.trim()?.takeIf(String::isNotEmpty) }
        .distinct()
    return Game(
        id = gameId,
        title = gameTitle,
        posterUrl = posterUrl?.trim()?.takeIf(String::isNotEmpty) ?: images.firstOrNull(),
        genres = genres.names(),
        platforms = platforms.names(),
        tags = tags.names(),
        screenshots = images,
    )
}

private fun List<NamedDto?>?.names(): List<String> =
    orEmpty().mapNotNull { it?.name?.trim()?.takeIf(String::isNotEmpty) }.distinct()
