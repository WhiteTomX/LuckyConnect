package de.whitetom.luckyconnect.ui.main

import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.ui.theme.RandomContactChooserTheme

/**
 * Route: owns the ViewModel, lifecycle-aware state collection, and the one-shot "open a contact"
 * side effect. Delegates all actual UI rendering to the stateless [MainScreen].
 */
@Composable
fun MainRoute(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is MainEvent.OpenContact -> {
                    val uri = Uri.withAppendedPath(
                        ContactsContract.Contacts.CONTENT_URI,
                        event.contactId.toString(),
                    )
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }
            }
        }
    }

    MainScreen(
        modifier = modifier,
        uiState = uiState,
        onGroupSelected = viewModel::onGroupSelected,
        onGroupMenuToggle = viewModel::onGroupMenuToggle,
        onSelectRandomContact = viewModel::pickRandomContact,
        onSelectFromFavorite = viewModel::pickRandomFromGroup,
        onToggleFavorite = viewModel::toggleFavorite,
        onAvoidRepeatsChange = viewModel::setAvoidRepeats,
        onResetRotation = viewModel::resetRotation,
    )
}

/** Screen: pure UI, receives all data and callbacks as parameters. Testable without a ViewModel. */
@Composable
fun MainScreen(
    uiState: MainUiState,
    onGroupSelected: (ContactGroup) -> Unit,
    onGroupMenuToggle: (Boolean) -> Unit,
    onSelectRandomContact: () -> Unit,
    onSelectFromFavorite: (ContactGroup) -> Unit,
    onToggleFavorite: (ContactGroup) -> Unit,
    onAvoidRepeatsChange: (Boolean) -> Unit,
    onResetRotation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        MainUiState.Loading -> LoadingContent(modifier)
        is MainUiState.Success -> SuccessContent(
            uiState = uiState,
            onGroupSelected = onGroupSelected,
            onGroupMenuToggle = onGroupMenuToggle,
            onSelectRandomContact = onSelectRandomContact,
            onSelectFromFavorite = onSelectFromFavorite,
            onToggleFavorite = onToggleFavorite,
            onAvoidRepeatsChange = onAvoidRepeatsChange,
            onResetRotation = onResetRotation,
            modifier = modifier,
        )
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text("Loading contacts...", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun SuccessContent(
    uiState: MainUiState.Success,
    onGroupSelected: (ContactGroup) -> Unit,
    onGroupMenuToggle: (Boolean) -> Unit,
    onSelectRandomContact: () -> Unit,
    onSelectFromFavorite: (ContactGroup) -> Unit,
    onToggleFavorite: (ContactGroup) -> Unit,
    onAvoidRepeatsChange: (Boolean) -> Unit,
    onResetRotation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "Lucky Connect",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
        )

        val favoriteGroups = uiState.groups.filter { it.id in uiState.favoriteGroupIds }
        if (favoriteGroups.isNotEmpty()) {
            FavoriteGroupsSection(
                favoriteGroups = favoriteGroups,
                onSelectFromFavorite = onSelectFromFavorite,
                onToggleFavorite = onToggleFavorite,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        GroupSelector(
            groups = uiState.groups,
            selectedGroup = uiState.selectedGroup,
            isExpanded = uiState.isGroupMenuExpanded,
            onToggleMenu = onGroupMenuToggle,
            onGroupSelected = onGroupSelected,
            favoriteGroupIds = uiState.favoriteGroupIds,
            onToggleFavorite = onToggleFavorite,
        )

        Spacer(modifier = Modifier.height(32.dp))

        RandomContactButton(
            selectedGroup = uiState.selectedGroup,
            groups = uiState.groups,
            onSelectRandomContact = onSelectRandomContact,
        )

        Spacer(modifier = Modifier.height(24.dp))

        RotationSettings(
            avoidRepeats = uiState.avoidRepeats,
            onAvoidRepeatsChange = onAvoidRepeatsChange,
            onResetRotation = onResetRotation,
        )
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun MainScreenLoadingPreview() {
    RandomContactChooserTheme {
        MainScreen(
            uiState = MainUiState.Loading,
            onGroupSelected = {},
            onGroupMenuToggle = {},
            onSelectRandomContact = {},
            onSelectFromFavorite = {},
            onToggleFavorite = {},
            onAvoidRepeatsChange = {},
            onResetRotation = {},
        )
    }
}

@Preview(name = "Success", showBackground = true)
@Composable
private fun MainScreenSuccessPreview() {
    val previewGroups = listOf(
        ContactGroup(id = 1L, title = "Family"),
        ContactGroup(id = 2L, title = "Friends"),
        ContactGroup(id = 3L, title = "Work"),
    )
    RandomContactChooserTheme {
        MainScreen(
            uiState = MainUiState.Success(
                groups = previewGroups,
                favoriteGroupIds = listOf(1L),
                selectedGroup = previewGroups.first(),
            ),
            onGroupSelected = {},
            onGroupMenuToggle = {},
            onSelectRandomContact = {},
            onSelectFromFavorite = {},
            onToggleFavorite = {},
            onAvoidRepeatsChange = {},
            onResetRotation = {},
        )
    }
}
