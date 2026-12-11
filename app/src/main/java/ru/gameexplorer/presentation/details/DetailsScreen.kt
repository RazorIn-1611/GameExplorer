package ru.gameexplorer.presentation.details

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ru.gameexplorer.R
import ru.gameexplorer.domain.Game
import ru.gameexplorer.presentation.GameImage
import ru.gameexplorer.presentation.StatusMessage

@Composable
internal fun DetailsRoute(
    onBack: () -> Unit,
    viewModel: DetailsViewModel = koinViewModel(),
) {
    DetailsScreen(state = viewModel.state, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailsScreen(state: DetailsState, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            TopAppBar(
                title = { Text(stringResource(R.string.details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_to_catalog),
                        )
                    }
                },
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            )
            when (state) {
                is DetailsState.Content -> DetailsContent(state.game)
                DetailsState.Unavailable -> StatusMessage(message = R.string.details_unavailable)
            }
        }
    }
}

@Composable
private fun DetailsContent(game: Game) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("Details_List_Content"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "title") {
            Text(
                text = game.title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }.testTag("Details_Text_Title"),
            )
        }
        item(key = "hero") {
            GameImage(
                url = game.posterUrl,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(22.dp)),
            )
        }
        item(key = "screenshots") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(R.string.screenshots)
                if (game.screenshots.isEmpty()) {
                    Text(
                        text = stringResource(R.string.screenshots_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("Details_List_Screenshots"),
                    ) {
                        itemsIndexed(game.screenshots, key = { _, url -> url }) { index, url ->
                            GameImage(
                                url = url,
                                description = stringResource(R.string.screenshot_description, index + 1, game.title),
                                modifier = Modifier.width(228.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(14.dp)),
                            )
                        }
                    }
                }
            }
        }
        item(key = "genres") { MetadataSection(R.string.genres, game.genres) }
        item(key = "platforms") { MetadataSection(R.string.platforms, game.platforms) }
        item(key = "tags") { MetadataSection(R.string.tags, game.tags) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetadataSection(@StringRes title: Int, values: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title)
        if (values.isEmpty()) {
            Text(
                text = stringResource(R.string.no_metadata),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                values.forEach { value ->
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(@StringRes label: Int) {
    Text(
        text = stringResource(label),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.semantics { heading() },
    )
}
