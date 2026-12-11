package ru.gameexplorer.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.google.gson.JsonParseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import ru.gameexplorer.data.model.GamesPageDto
import ru.gameexplorer.domain.Game
import java.io.IOException

internal class GamesRepository(private val api: GamesApi) {
    private val requestMutex = Mutex()

    fun catalog(): Flow<PagingData<Game>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,
            prefetchDistance = 5,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = {
            GamesPagingSource { cursor ->
                requestMutex.withLock { api.page(cursor) }
            }
        },
    ).flow
}

internal class GamesPagingSource(
    private val fetchPage: suspend (String?) -> GamesPageDto?,
) : PagingSource<String, Game>() {
    private val loadedIds = mutableSetOf<String>()
    private val loadedCursors = mutableSetOf<String?>()

    override suspend fun load(params: LoadParams<String>): LoadResult<String, Game> = try {
        val page = fetchPage(params.key) ?: throw IOException("Empty page response")
        val rows = page.data ?: throw IOException("Game page has no data field")
        loadedCursors.add(params.key)
        val games = rows.mapNotNull { it?.toGame() }.filter { loadedIds.add(it.id) }
        val next = page.nextCursor?.takeIf {
            rows.isNotEmpty() && it.isNotBlank() && it !in loadedCursors
        }
        LoadResult.Page(data = games, prevKey = null, nextKey = next)
    } catch (error: IOException) {
        LoadResult.Error(error)
    } catch (error: HttpException) {
        LoadResult.Error(error)
    } catch (error: JsonParseException) {
        LoadResult.Error(error)
    }

    override fun getRefreshKey(state: PagingState<String, Game>): String? = null
}
