package ru.gameexplorer.presentation.details

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import ru.gameexplorer.domain.Game

internal class DetailsViewModel(savedState: SavedStateHandle) : ViewModel() {
    val state: DetailsState = savedState.get<Bundle>(DETAILS_GAME_ARG)?.toGame()
        ?.let { DetailsState.Content(it) }
        ?: DetailsState.Unavailable
}

internal const val DETAILS_GAME_ARG = "selected_game"

internal fun detailsArguments(game: Game): Bundle = bundleOf(
    DETAILS_GAME_ARG to bundleOf(
        "id" to game.id,
        "title" to game.title,
        "poster" to game.posterUrl,
        "genres" to ArrayList(game.genres),
        "platforms" to ArrayList(game.platforms),
        "tags" to ArrayList(game.tags),
        "screenshots" to ArrayList(game.screenshots),
    ),
)

private fun Bundle.toGame(): Game? {
    val id = getString("id") ?: return null
    val title = getString("title") ?: return null
    return Game(
        id = id,
        title = title,
        posterUrl = getString("poster"),
        genres = getStringArrayList("genres").orEmpty(),
        platforms = getStringArrayList("platforms").orEmpty(),
        tags = getStringArrayList("tags").orEmpty(),
        screenshots = getStringArrayList("screenshots").orEmpty(),
    )
}
