package de.whitetom.luckyconnect.ui.main

import app.cash.turbine.test
import de.whitetom.luckyconnect.MainDispatcherRule
import de.whitetom.luckyconnect.data.model.ContactGroup
import de.whitetom.luckyconnect.data.model.PickableContact
import de.whitetom.luckyconnect.domain.ContactPicker
import de.whitetom.luckyconnect.testing.FakeContactsRepository
import de.whitetom.luckyconnect.testing.FakeFavoritesRepository
import de.whitetom.luckyconnect.testing.FakePickHistoryRepository
import de.whitetom.luckyconnect.testing.FakeUserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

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
        pickHistoryRepository: FakePickHistoryRepository = FakePickHistoryRepository(),
        userPreferencesRepository: FakeUserPreferencesRepository = FakeUserPreferencesRepository(),
    ) = MainViewModel(
        contactsRepository = contactsRepository,
        favoritesRepository = favoritesRepository,
        pickHistoryRepository = pickHistoryRepository,
        userPreferencesRepository = userPreferencesRepository,
        contactPicker = ContactPicker(Random(42)),
    )

    // Fixture for rotation tests: carol, dave and erin are in Family; carol is also in Friends.
    private val carol = PickableContact(id = 30L, groupIds = listOf(familyGroup.id, friendsGroup.id))
    private val dave = PickableContact(id = 40L, groupIds = listOf(familyGroup.id))
    private val erin = PickableContact(id = 50L, groupIds = listOf(familyGroup.id))

    private fun rotationContactsRepository() = FakeContactsRepository(
        contacts = listOf(carol, dave, erin, bob),
        groups = listOf(familyGroup, friendsGroup),
    )

    @Test
    fun `avoid repeats picks everyone in the group once, then resets without repeating the last`() = runTest {
        val history = FakePickHistoryRepository()
        val viewModel = createViewModel(
            contactsRepository = rotationContactsRepository(),
            pickHistoryRepository = history,
        )

        viewModel.events.test {
            viewModel.onGroupSelected(familyGroup)
            val firstRotation = List(3) {
                viewModel.pickRandomContact()
                (awaitItem() as MainEvent.OpenContact).contactId
            }
            assertEquals(setOf(carol.id, dave.id, erin.id), firstRotation.toSet())

            viewModel.pickRandomContact()
            val firstOfNextRotation = (awaitItem() as MainEvent.OpenContact).contactId
            assertNotEquals(firstRotation.last(), firstOfNextRotation)
            // The old rotation was cleared and the new one contains only this pick.
            assertEquals(listOf(firstOfNextRotation), history.picks(familyGroup.id))

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `rotation is tracked per group, not globally`() = runTest {
        val history = FakePickHistoryRepository()
        val viewModel = createViewModel(
            contactsRepository = rotationContactsRepository(),
            pickHistoryRepository = history,
        )

        viewModel.events.test {
            // Use up the whole Family rotation, which includes carol.
            repeat(3) {
                viewModel.pickRandomFromGroup(familyGroup)
                awaitItem()
            }
            assertEquals(3, history.picks(familyGroup.id).size)

            // Friends has its own rotation: carol (picked in Family) is still available there.
            assertTrue(history.picks(friendsGroup.id).isEmpty())
            val friendsPicks = List(2) {
                viewModel.pickRandomFromGroup(friendsGroup)
                (awaitItem() as MainEvent.OpenContact).contactId
            }
            assertEquals(setOf(carol.id, bob.id), friendsPicks.toSet())
            // ...and picking in Friends didn't touch the Family rotation.
            assertEquals(3, history.picks(familyGroup.id).size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `pure random mode does not record any picks`() = runTest {
        val history = FakePickHistoryRepository()
        val viewModel = createViewModel(
            contactsRepository = rotationContactsRepository(),
            pickHistoryRepository = history,
            userPreferencesRepository = FakeUserPreferencesRepository(initialAvoidRepeats = false),
        )

        viewModel.events.test {
            repeat(5) {
                viewModel.pickRandomFromGroup(familyGroup)
                val pick = awaitItem() as MainEvent.OpenContact
                assertTrue(pick.contactId in setOf(carol.id, dave.id, erin.id))
            }
            cancelAndIgnoreRemainingEvents()
        }
        assertTrue(history.picks(familyGroup.id).isEmpty())
    }

    @Test
    fun `setAvoidRepeats flows through to ui state`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertTrue((awaitItem() as MainUiState.Success).avoidRepeats)

            viewModel.setAvoidRepeats(false)
            assertFalse((awaitItem() as MainUiState.Success).avoidRepeats)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetRotation clears only the selected group's rotation`() = runTest {
        val history = FakePickHistoryRepository()
        val viewModel = createViewModel(
            contactsRepository = rotationContactsRepository(),
            pickHistoryRepository = history,
        )

        viewModel.events.test {
            viewModel.pickRandomFromGroup(familyGroup)
            awaitItem()
            viewModel.pickRandomFromGroup(friendsGroup)
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        viewModel.onGroupSelected(familyGroup)
        viewModel.resetRotation()

        assertTrue(history.picks(familyGroup.id).isEmpty())
        assertEquals(1, history.picks(friendsGroup.id).size)
    }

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
