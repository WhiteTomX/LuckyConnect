package de.whitetom.luckyconnect.domain

import de.whitetom.luckyconnect.data.model.PickableContact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ContactPickerTest {

    private val contacts = (1L..5L).map { PickableContact(id = it, groupIds = emptyList()) }

    private fun picker(seed: Int = 42) = ContactPicker(Random(seed))

    @Test
    fun `pickRandom returns null for empty candidates`() {
        assertNull(picker().pickRandom(emptyList()))
    }

    @Test
    fun `pickRandom returns one of the candidates`() {
        val pick = picker().pickRandom(contacts)
        assertTrue(pick in contacts)
    }

    @Test
    fun `pickWithoutRepeats returns null for empty candidates`() {
        assertNull(picker().pickWithoutRepeats(emptyList(), emptySet(), null))
    }

    @Test
    fun `pickWithoutRepeats never returns an already picked contact`() {
        val alreadyPicked = setOf(1L, 2L, 4L)
        repeat(100) { seed ->
            val pick = picker(seed).pickWithoutRepeats(contacts, alreadyPicked, lastPickedId = 4L)!!
            assertTrue(pick.contact.id in setOf(3L, 5L))
            assertFalse(pick.rotationReset)
        }
    }

    @Test
    fun `a full rotation visits every contact exactly once`() {
        val picker = picker()
        val picked = mutableListOf<Long>()
        repeat(contacts.size) {
            val pick = picker.pickWithoutRepeats(contacts, picked.toSet(), picked.lastOrNull())!!
            assertFalse(pick.rotationReset)
            picked += pick.contact.id
        }
        assertEquals(contacts.map { it.id }.toSet(), picked.toSet())
        assertEquals(contacts.size, picked.size)
    }

    @Test
    fun `when everyone was picked the rotation resets without repeating the last contact`() {
        val allIds = contacts.map { it.id }.toSet()
        repeat(100) { seed ->
            val pick = picker(seed).pickWithoutRepeats(contacts, allIds, lastPickedId = 3L)!!
            assertTrue(pick.rotationReset)
            assertNotEquals(3L, pick.contact.id)
        }
    }

    @Test
    fun `single candidate pool resets and returns that candidate`() {
        val only = contacts.first()
        val pick = picker().pickWithoutRepeats(listOf(only), setOf(only.id), lastPickedId = only.id)!!
        assertTrue(pick.rotationReset)
        assertEquals(only, pick.contact)
    }

    @Test
    fun `stale picked ids that are no longer candidates are ignored`() {
        // 99 was picked earlier but has since left the pool; 1 and 2 are both still available.
        val candidates = contacts.take(2)
        val pick = picker().pickWithoutRepeats(candidates, setOf(99L), lastPickedId = 99L)!!
        assertFalse(pick.rotationReset)
        assertTrue(pick.contact in candidates)
    }

    @Test
    fun `reset with a last pick outside the pool still picks from the whole pool`() {
        val candidates = contacts.take(2)
        val pick = picker().pickWithoutRepeats(candidates, setOf(1L, 2L), lastPickedId = 99L)!!
        assertTrue(pick.rotationReset)
        assertTrue(pick.contact in candidates)
    }
}
