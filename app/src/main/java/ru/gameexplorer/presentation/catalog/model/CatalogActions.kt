package ru.gameexplorer.presentation.catalog.model

import ru.gameexplorer.domain.Game

internal sealed interface CatalogIntent {
    data class SetQuery(val value: String) : CatalogIntent
    data class SelectGame(val game: Game) : CatalogIntent
    data object Refresh : CatalogIntent
    data object Retry : CatalogIntent
    data object SearchNextPage : CatalogIntent
}

internal sealed interface CatalogEffect {
    data class OpenDetails(val game: Game) : CatalogEffect
    data object Refresh : CatalogEffect
    data object Retry : CatalogEffect
    data object SearchNextPage : CatalogEffect
}

