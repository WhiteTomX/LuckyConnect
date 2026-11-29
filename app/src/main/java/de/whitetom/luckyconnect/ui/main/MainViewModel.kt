package de.whitetom.luckyconnect.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.data.model.PickableContact
import de.whitetom.luckyconnect.data.repository.ContactsRepository
import de.whitetom.luckyconnect.data.repository.FavoritesRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class MainViewModel @Inject constructor(
    private val contactsRepository: ContactsRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    // The master list of every device contact. This is only ever assigned a brand new list in
    // [refresh]; filtered "views" of it (e.g. contacts belonging to a selected group) are always
    // computed locally and must NEVER be written back here. Doing so previously destroyed the
    // "All Contacts" list permanently the first time a group filter was applied.
    private var allContacts: List<PickableContact> = emptyList()

    private val groups = MutableStateFlow<List<ContactGroup>?>(null)

    // selectedGroup and isGroupMenuExpanded are updated together atomically via one StateFlow so
    // that `onGroupSelected` can never cause `combine` below to emit the intermediate state of
    // "new group selected, menu still marked expanded" as a separate emission.
    private data class GroupSelectionState(
        val selectedGroup: ContactGroup? = null,
        val isGroupMenuExpanded: Boolean = false,
    )

    private val groupSelection = MutableStateFlow(GroupSelectionState())

    private val eventChannel = Channel<MainEvent>(Channel.BUFFERED)
    val events: Flow<MainEvent> = eventChannel.receiveAsFlow()

    val uiState: StateFlow<MainUiState> = combine(
        groups,
        favoritesRepository.allFavoriteGroupIds(),
        groupSelection,
    ) { groups, favoriteGroupIds, groupSelection ->
        if (groups == null) {
            MainUiState.Loading
        } else {
            MainUiState.Success(
                groups = groups,
                favoriteGroupIds = favoriteGroupIds,
                selectedGroup = groupSelection.selectedGroup,
                isGroupMenuExpanded = groupSelection.isGroupMenuExpanded,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState.Loading,
    )

    init {
        refresh()
    }

    private fun refresh() {
        viewModelScope.launch {
            allContacts = contactsRepository.getContacts()
            groups.value = contactsRepository.getGroups()
        }
    }

    fun onGroupSelected(group: ContactGroup) {
        groupSelection.update { it.copy(selectedGroup = group, isGroupMenuExpanded = false) }
    }

    fun onGroupMenuToggle(expanded: Boolean) {
        groupSelection.update { it.copy(isGroupMenuExpanded = expanded) }
    }

    /** Picks a random contact from the currently selected group, or all contacts if none is selected. */
    fun pickRandomContact() {
        val group = groupSelection.value.selectedGroup
        val candidates = if (group == null) {
            allContacts
        } else {
            allContacts.filter { group.id in it.groupIds }
        }
        pickFrom(candidates)
    }

    /** Picks a random contact from [group] directly, e.g. from a favorites shortcut. */
    fun pickRandomFromGroup(group: ContactGroup) {
        pickFrom(allContacts.filter { group.id in it.groupIds })
    }

    fun toggleFavorite(group: ContactGroup) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(group.id)
        }
    }

    private fun pickFrom(candidates: List<PickableContact>) {
        if (candidates.isEmpty()) return
        val selected = candidates[Random.nextInt(candidates.size)]
        eventChannel.trySend(MainEvent.OpenContact(selected.id))
    }
}
