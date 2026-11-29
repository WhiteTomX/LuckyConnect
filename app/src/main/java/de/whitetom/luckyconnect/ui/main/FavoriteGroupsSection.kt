package de.whitetom.luckyconnect.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.ui.theme.RandomContactChooserTheme

@Composable
fun FavoriteGroupsSection(
    favoriteGroups: List<ContactGroup>,
    onSelectFromFavorite: (ContactGroup) -> Unit,
    onToggleFavorite: (ContactGroup) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Favorites",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(favoriteGroups, key = { it.id }) { group ->
                AssistChip(
                    onClick = { onSelectFromFavorite(group) },
                    label = { Text(group.title) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            tint = Color(0xFFFFC107),
                            contentDescription = "Remove favorite",
                            modifier = Modifier.clickable { onToggleFavorite(group) },
                        )
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoriteGroupsSectionPreview() {
    RandomContactChooserTheme {
        FavoriteGroupsSection(
            favoriteGroups = listOf(
                ContactGroup(id = 1L, title = "Family"),
                ContactGroup(id = 2L, title = "Friends"),
            ),
            onSelectFromFavorite = {},
            onToggleFavorite = {},
        )
    }
}
