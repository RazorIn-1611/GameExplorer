package ru.gameexplorer.domain

internal class Game(
    val id: String,
    val title: String,
    val posterUrl: String?,
    val genres: List<String>,
    val platforms: List<String>,
    val tags: List<String>,
    val screenshots: List<String>,
)
