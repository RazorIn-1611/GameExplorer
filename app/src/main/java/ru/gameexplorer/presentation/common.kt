package ru.gameexplorer.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ru.gameexplorer.R

@Composable
internal fun GameImage(
    url: String?,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val placeholder = painterResource(R.drawable.ic_image_placeholder)
    AsyncImage(
        model = url,
        contentDescription = description,
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        fallback = placeholder,
        error = placeholder,
        modifier = modifier,
    )
}

@Composable
internal fun StatusMessage(
    @StringRes message: Int,
    modifier: Modifier = Modifier,
    @StringRes action: Int? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            TextButton(onClick = onAction) {
                Text(stringResource(action))
            }
        }
    }
}
