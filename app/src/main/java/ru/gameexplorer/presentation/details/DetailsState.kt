package ru.gameexplorer.presentation.details

import ru.gameexplorer.domain.Game

internal sealed interface DetailsState {
    data class Content(val game: Game) : DetailsState
    data object Unavailable : DetailsState
}
