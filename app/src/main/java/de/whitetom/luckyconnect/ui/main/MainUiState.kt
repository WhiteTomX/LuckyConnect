package de.whitetom.luckyconnect.ui.main

import de.whitetom.luckyconnect.data.model.ContactGroup

sealed interface MainUiState {

    data object Loading : MainUiState

    data class Success(
        val groups: List<ContactGroup> = emptyList(),
        val favoriteGroupIds: List<Long> = emptyList(),
        val selectedGroup: ContactGroup? = null,
        val isGroupMenuExpanded: Boolean = false,
        /** true = no-repeat rotation per group, false = pure random. */
        val avoidRepeats: Boolean = true,
    ) : MainUiState
}

/** One-shot UI events emitted by [MainViewModel] - things the Route should do exactly once. */
sealed interface MainEvent {
    data class OpenContact(val contactId: Long) : MainEvent
}
