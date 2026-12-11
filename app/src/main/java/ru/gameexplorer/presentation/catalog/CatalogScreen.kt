package ru.gameexplorer.presentation.catalog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import org.koin.compose.viewmodel.koinViewModel
import ru.gameexplorer.R
import ru.gameexplorer.domain.Game
import ru.gameexplorer.presentation.GameImage
import ru.gameexplorer.presentation.StatusMessage
import ru.gameexplorer.presentation.catalog.model.CatalogEffect
import ru.gameexplorer.presentation.catalog.model.CatalogIntent

@Composable
internal fun CatalogRoute(
    onOpenDetails: (Game) -> Unit,
    viewModel: CatalogViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val games = viewModel.games.collectAsLazyPagingItems()
    val query = state.query
    val loadedGames = games.itemSnapshotList.items
    val matches = remember(viewModel, loadedGames, query) {
        if (query.isBlank()) emptyList() else viewModel.searchLoadedGames(loadedGames, query)
    }
    val openDetails by rememberUpdatedState(onOpenDetails)

    LaunchedEffect(viewModel, games) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CatalogEffect.OpenDetails -> openDetails(effect.game)
                CatalogEffect.Refresh -> {
                    if (games.loadState.refresh !is LoadState.Loading) games.refresh()
                }

                CatalogEffect.Retry -> games.retry()
                CatalogEffect.SearchNextPage -> {
                    if (games.itemCount > 0) games[games.itemCount - 1]
                }
            }
        }
    }

    CatalogScreen(query = query, games = games, matches = matches, onIntent = viewModel::accept)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogScreen(
    query: String,
    games: LazyPagingItems<Game>,
    matches: List<Game>,
    onIntent: (CatalogIntent) -> Unit,
) {
    val searching = query.isNotBlank()
    val catalogState = rememberLazyListState()
    val resultsState = rememberLazyListState()
    val loadState = games.loadState
    val hasGames = games.itemCount > 0
    val focusManager = LocalFocusManager.current
    val openGame: (Game) -> Unit = {
        focusManager.clearFocus()
        onIntent(CatalogIntent.SelectGame(it))
    }
    val refresh = { onIntent(CatalogIntent.Refresh) }
    val retry = { onIntent(CatalogIntent.Retry) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            CatalogHeader(
                query = query,
                onQuery = { onIntent(CatalogIntent.SetQuery(it)) },
                onSearch = { focusManager.clearFocus() },
            )
            PullToRefreshBox(
                isRefreshing = hasGames && loadState.refresh is LoadState.Loading,
                onRefresh = refresh,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                LazyColumn(
                    state = if (searching) resultsState else catalogState,
                    modifier = Modifier.fillMaxSize().testTag("Catalog_List_Games"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!hasGames) {
                        item(key = "catalogStatus") {
                            when (loadState.refresh) {
                                LoadState.Loading -> LoadingRow()
                                is LoadState.Error -> StatusMessage(
                                    message = R.string.catalog_error,
                                    action = R.string.retry,
                                    onAction = retry,
                                )
                                is LoadState.NotLoading -> StatusMessage(
                                    message = R.string.no_games,
                                    action = R.string.refresh,
                                    onAction = refresh,
                                )
                            }
                        }
                    } else {
                        if (loadState.refresh is LoadState.Error) {
                            item(key = "refreshError") {
                                StatusMessage(
                                    message = R.string.refresh_error,
                                    action = R.string.retry,
                                    onAction = retry,
                                )
                            }
                        }
                        if (searching) {
                            if (matches.isEmpty()) {
                                item(key = "noMatches") {
                                    StatusMessage(message = R.string.no_search_results)
                                }
                            }
                            items(matches, key = Game::id) { game ->
                                GameCard(game = game, onClick = { openGame(game) })
                            }
                        } else {
                            items(games.itemCount, key = games.itemKey(Game::id)) { index ->
                                val game = games[index]
                                if (game != null) GameCard(game = game, onClick = { openGame(game) })
                            }
                        }
                        item(key = "moreGames") {
                            when (val append = loadState.append) {
                                LoadState.Loading -> LoadingRow()
                                is LoadState.Error -> StatusMessage(
                                    message = R.string.append_error,
                                    action = R.string.retry,
                                    onAction = retry,
                                )
                                is LoadState.NotLoading -> {
                                    if (searching && !append.endOfPaginationReached &&
                                        loadState.refresh is LoadState.NotLoading
                                    ) {
                                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            TextButton(
                                                onClick = {
                                                    onIntent(CatalogIntent.SearchNextPage)
                                                },
                                                modifier = Modifier.testTag("Catalog_Button_SearchNext"),
                                            ) {
                                                Text(stringResource(R.string.search_continue))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogHeader(query: String, onQuery: (String) -> Unit, onSearch: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_game_logo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)),
            )
            Text(
                text = stringResource(R.string.catalog_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("Catalog_Input_Search"),
            label = { Text(stringResource(R.string.search_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { onQuery("") }, modifier = Modifier.testTag("Catalog_Button_ClearSearch")) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_search))
                    }
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            shape = RoundedCornerShape(16.dp),
        )
        if (query.isNotBlank()) {
            Text(
                text = stringResource(R.string.search_scope),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun GameCard(game: Game, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GameImage(
                url = game.posterUrl,
                modifier = Modifier.size(width = 102.dp, height = 72.dp).clip(RoundedCornerShape(10.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = game.genres.joinToString(" · ").ifEmpty { stringResource(R.string.no_metadata) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun LoadingRow() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(25.dp),
            strokeWidth = 3.dp,
        )
    }
}
