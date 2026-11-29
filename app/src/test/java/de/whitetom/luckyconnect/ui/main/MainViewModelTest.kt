package de.whitetom.luckyconnect.ui.main

import app.cash.turbine.test
import de.whitetom.luckyconnect.MainDispatcherRule
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.data.model.PickableContact
import de.whitetom.luckyconnect.testing.FakeContactsRepository
import de.whitetom.luckyconnect.testing.FakeFavoritesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * [MainViewModel.uiState] is a `stateIn(..., SharingStarted.WhileSubscribed(5_000), ...)` flow:
 * its upstream `combine(...)` only starts running once something actually subscribes to it.
 * Reading `.value` cold (without ever collecting) leaves it pinned at the seed `Loading` value
 * forever. Every assertion below therefore subscribes first - either via turbine's `.test { }`
 * or via a one-shot `.first()` - before inspecting the state.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val familyGroup = ContactGroup(id = 1L, title = "Family")
    private val friendsGroup = ContactGroup(id = 2L, title = "Friends")

    // alice only belongs to Family, bob only belongs to Friends.
    private val alice = PickableContact(id = 10L, groupIds = listOf(familyGroup.id))
    private val bob = PickableContact(id = 20L, groupIds = listOf(friendsGroup.id))

    private fun createViewModel(
        contactsRepository: FakeContactsRepository = FakeContactsRepository(
            contacts = listOf(alice, bob),
            groups = listOf(familyGroup, friendsGroup),
        ),
        favoritesRepository: FakeFavoritesRepository = FakeFavoritesRepository(),
    ) = MainViewModel(contactsRepository, favoritesRepository)

    @Test
    fun `uiState becomes Success with loaded groups`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is MainUiState.Success)
            assertEquals(listOf(familyGroup, friendsGroup), (state as MainUiState.Success).groups)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onGroupSelected updates selectedGroup and closes the menu`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // initial Success once contacts/groups are loaded

            viewModel.onGroupMenuToggle(true)
            assertTrue((awaitItem() as MainUiState.Success).isGroupMenuExpanded)

            viewModel.onGroupSelected(familyGroup)
            val state = awaitItem() as MainUiState.Success
            assertEquals(familyGroup, state.selectedGroup)
            assertFalse(state.isGroupMenuExpanded)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggleFavorite flows through to favoriteGroupIds in ui state`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // initial Success

            viewModel.toggleFavorite(familyGroup)
            val afterAdd = awaitItem() as MainUiState.Success
            assertTrue(familyGroup.id in afterAdd.favoriteGroupIds)

            viewModel.toggleFavorite(familyGroup)
            val afterRemove = awaitItem() as MainUiState.Success
            assertFalse(familyGroup.id in afterRemove.favoriteGroupIds)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `picking a random contact never overwrites the master contact list`() = runTest {
        // Regression test: the original implementation did
        // `contacts.value = contacts.value.filter { ... }` when picking with a group selected,
        // which permanently destroyed the master contact list. After that, switching to a
        // different group (or back to "All Contacts") could never again reach contacts outside
        // the first filtered subset. This verifies the master list survives repeated, different
        // group filters.
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.onGroupSelected(familyGroup)
            viewModel.pickRandomContact()
            val firstPick = awaitItem() as MainEvent.OpenContact
            assertEquals(alice.id, firstPick.contactId)

            // Switching to a group that does NOT contain alice must still be able to find bob.
            // Under the old bug, the master list would have been destroyed down to just
            // [alice] after the first pick, making this impossible.
            viewModel.onGroupSelected(friendsGroup)
            viewModel.pickRandomContact()
            val secondPick = awaitItem() as MainEvent.OpenContact
            assertEquals(bob.id, secondPick.contactId)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `pickRandomFromGroup picks only from the given group without touching selection`() = runTest {
        val viewModel = createViewModel()

        viewModel.events.test {
            viewModel.pickRandomFromGroup(friendsGroup)
            val pick = awaitItem() as MainEvent.OpenContact
            assertEquals(bob.id, pick.contactId)
            cancelAndIgnoreRemainingEvents()
        }

        // selectedGroup should be untouched by the favorites shortcut.
        val state = viewModel.uiState.first() as MainUiState.Success
        assertNull(state.selectedGroup)
    }
}
