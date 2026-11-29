package de.whitetom.luckyconnect.ui.main

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.ui.theme.RandomContactChooserTheme

@Composable
fun RandomContactButton(
    selectedGroup: ContactGroup?,
    groups: List<ContactGroup>,
    onSelectRandomContact: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedButton(
        onClick = onSelectRandomContact,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = selectedGroup != null || groups.isEmpty(),
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = "Select random contact",
            modifier = Modifier.padding(end = 8.dp),
        )
        val text = selectedGroup?.title ?: "All Contacts"
        Text(
            text = "Pick Random from $text",
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RandomContactButtonPreview() {
    RandomContactChooserTheme {
        RandomContactButton(
            selectedGroup = ContactGroup(id = 1L, title = "Family"),
            groups = listOf(ContactGroup(id = 1L, title = "Family")),
            onSelectRandomContact = {},
        )
    }
}
