package de.whitetom.luckyconnect.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.ui.theme.RandomContactChooserTheme

@Composable
fun GroupSelector(
    groups: List<ContactGroup>,
    selectedGroup: ContactGroup?,
    isExpanded: Boolean,
    onToggleMenu: (Boolean) -> Unit,
    onGroupSelected: (ContactGroup) -> Unit,
    favoriteGroupIds: List<Long>,
    onToggleFavorite: (ContactGroup) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Select Group",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        if (groups.isNotEmpty()) {
            Button(
                onClick = { onToggleMenu(!isExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(
                    text = selectedGroup?.title ?: "Choose a group...",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Open group menu",
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            DropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { onToggleMenu(false) },
                modifier = Modifier.fillMaxWidth(0.9f),
            ) {
                groups.forEach { group ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = group.title,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        onClick = { onGroupSelected(group) },
                        trailingIcon = {
                            val isFavorite = group.id in favoriteGroupIds
                            Icon(
                                imageVector = Icons.Filled.Star,
                                tint = if (isFavorite) {
                                    Color(0xFFFFC107)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                },
                                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                                modifier = Modifier.clickable { onToggleFavorite(group) },
                            )
                        },
                    )
                }
            }
        } else {
            Text(
                text = "No groups found",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GroupSelectorPreview() {
    val groups = listOf(
        ContactGroup(id = 1L, title = "Family"),
        ContactGroup(id = 2L, title = "Friends"),
    )
    RandomContactChooserTheme {
        GroupSelector(
            groups = groups,
            selectedGroup = groups.first(),
            isExpanded = false,
            onToggleMenu = {},
            onGroupSelected = {},
            favoriteGroupIds = listOf(1L),
            onToggleFavorite = {},
        )
    }
}
