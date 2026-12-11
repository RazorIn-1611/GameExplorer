package ru.gameexplorer.domain

internal class SearchGamesInteractor {
    fun findGamesFrom(games: List<Game>, query: String): List<Game> {
        val title = query.trim()
        return games.filter { game -> game.title.contains(title, ignoreCase = true) }
    }
}
