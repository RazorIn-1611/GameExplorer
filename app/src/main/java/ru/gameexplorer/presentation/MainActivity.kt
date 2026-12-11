package ru.gameexplorer.presentation

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.gameexplorer.domain.Game
import ru.gameexplorer.presentation.catalog.CatalogRoute
import ru.gameexplorer.presentation.details.DETAILS_GAME_ARG
import ru.gameexplorer.presentation.details.DetailsRoute
import ru.gameexplorer.presentation.details.detailsArguments

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            ExplorerTheme { GameExplorer() }
        }
    }
}

private const val CATALOG_ROUTE = "CatalogScreen"
private const val DETAILS_ROUTE = "DetailsScreen"

@Composable
private fun GameExplorer() {
    val navController = rememberNavController()

    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { padding ->
        NavHost(
            navController = navController,
            startDestination = CATALOG_ROUTE,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            composable(CATALOG_ROUTE) {
                CatalogRoute(onOpenDetails = navController::openDetails)
            }
            composable(
                route = DETAILS_ROUTE,
                arguments = listOf(navArgument(DETAILS_GAME_ARG) {
                    type = NavType.ParcelableType(Bundle::class.java)
                    nullable = true
                }),
            ) {
                DetailsRoute(onBack = {
                    if (navController.currentDestination?.route == DETAILS_ROUTE) {
                        navController.popBackStack()
                    }
                })
            }
        }
    }
}

private fun NavHostController.openDetails(game: Game) {
    if (currentDestination?.route != CATALOG_ROUTE) return

    val details = checkNotNull(graph.findNode(DETAILS_ROUTE))
    navigate(details.id, detailsArguments(game))
}
