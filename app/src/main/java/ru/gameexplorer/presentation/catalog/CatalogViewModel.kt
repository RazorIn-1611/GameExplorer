package ru.gameexplorer.presentation.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import ru.gameexplorer.data.GamesRepository
import ru.gameexplorer.domain.Game
import ru.gameexplorer.domain.SearchGamesInteractor
import ru.gameexplorer.presentation.catalog.model.CatalogEffect
import ru.gameexplorer.presentation.catalog.model.CatalogIntent
import ru.gameexplorer.presentation.catalog.model.CatalogState

internal class CatalogViewModel(
    repository: GamesRepository,
    private val interactor: SearchGamesInteractor,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val mutableState = MutableStateFlow(CatalogState(query = savedState[QUERY_KEY] ?: ""))
    val state = mutableState.asStateFlow()
    val games = repository.catalog().cachedIn(viewModelScope)
    private val effectChannel = Channel<CatalogEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun searchLoadedGames(games: List<Game>, query: String): List<Game> =
        interactor.findGamesFrom(games, query)

    fun accept(intent: CatalogIntent) {
        when (intent) {
            is CatalogIntent.SetQuery -> {
                savedState[QUERY_KEY] = intent.value
                mutableState.update { it.copy(query = intent.value) }
            }

            is CatalogIntent.SelectGame -> effectChannel.trySend(CatalogEffect.OpenDetails(intent.game))
            CatalogIntent.Refresh -> effectChannel.trySend(CatalogEffect.Refresh)
            CatalogIntent.Retry -> effectChannel.trySend(CatalogEffect.Retry)
            CatalogIntent.SearchNextPage -> effectChannel.trySend(CatalogEffect.SearchNextPage)
        }
    }

    private companion object {
        const val QUERY_KEY = "catalog_query"
    }
}
