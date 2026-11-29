package de.whitetom.luckyconnect.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.data.model.PickableContact
import de.whitetom.luckyconnect.data.repository.ContactsRepository
import de.whitetom.luckyconnect.data.repository.FavoritesRepository
import de.whitetom.luckyconnect.data.repository.PickHistoryRepository
import de.whitetom.luckyconnect.data.repository.PickHistoryRepository.Companion.ALL_CONTACTS_POOL_ID
import de.whitetom.luckyconnect.data.repository.UserPreferencesRepository
import de.whitetom.luckyconnect.domain.ContactPicker
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val contactsRepository: ContactsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val pickHistoryRepository: PickHistoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val contactPicker: ContactPicker,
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

    // Serializes picks so rapid taps can't read the same rotation state and pick the same
    // contact twice before the first pick has been recorded.
    private val pickMutex = Mutex()

    private val eventChannel = Channel<MainEvent>(Channel.BUFFERED)
    val events: Flow<MainEvent> = eventChannel.receiveAsFlow()

    val uiState: StateFlow<MainUiState> = combine(
        groups,
        favoritesRepository.allFavoriteGroupIds(),
        groupSelection,
        userPreferencesRepository.avoidRepeats,
    ) { groups, favoriteGroupIds, groupSelection, avoidRepeats ->
        if (groups == null) {
            MainUiState.Loading
        } else {
            MainUiState.Success(
                groups = groups,
                favoriteGroupIds = favoriteGroupIds,
                selectedGroup = groupSelection.selectedGroup,
                isGroupMenuExpanded = groupSelection.isGroupMenuExpanded,
                avoidRepeats = avoidRepeats,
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
        if (group == null) {
            pickFrom(ALL_CONTACTS_POOL_ID, allContacts)
        } else {
            pickRandomFromGroup(group)
        }
    }

    /** Picks a random contact from [group] directly, e.g. from a favorites shortcut. */
    fun pickRandomFromGroup(group: ContactGroup) {
        pickFrom(group.id, allContacts.filter { group.id in it.groupIds })
    }

    fun toggleFavorite(group: ContactGroup) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(group.id)
        }
    }

    fun setAvoidRepeats(avoidRepeats: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setAvoidRepeats(avoidRepeats)
        }
    }

    /** Starts a fresh rotation for the currently selected group (or All Contacts) only. */
    fun resetRotation() {
        val poolId = groupSelection.value.selectedGroup?.id ?: ALL_CONTACTS_POOL_ID
        viewModelScope.launch {
            pickMutex.withLock { pickHistoryRepository.resetRotation(poolId) }
        }
    }

    /**
     * [poolId] identifies the rotation the pick belongs to. Each group (and All Contacts) has its
     * own independent rotation, so picks in one group never exclude contacts from another.
     */
    private fun pickFrom(poolId: Long, candidates: List<PickableContact>) {
        if (candidates.isEmpty()) return
        viewModelScope.launch {
            val selected = pickMutex.withLock {
                if (userPreferencesRepository.avoidRepeats.first()) {
                    pickWithoutRepeats(poolId, candidates)
                } else {
                    contactPicker.pickRandom(candidates)
                }
            } ?: return@launch
            eventChannel.trySend(MainEvent.OpenContact(selected.id))
        }
    }

    private suspend fun pickWithoutRepeats(
        poolId: Long,
        candidates: List<PickableContact>,
    ): PickableContact? {
        val pick = contactPicker.pickWithoutRepeats(
            candidates = candidates,
            alreadyPickedIds = pickHistoryRepository.pickedContactIds(poolId),
            lastPickedId = pickHistoryRepository.lastPickedContactId(poolId),
        ) ?: return null
        if (pick.rotationReset) pickHistoryRepository.resetRotation(poolId)
        pickHistoryRepository.recordPick(poolId, pick.contact.id)
        return pick.contact
    }
}
