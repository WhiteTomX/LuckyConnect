package de.whitetom.luckyconnect.testing

import de.whitetom.luckyconnect.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory test double for [UserPreferencesRepository]. */
class FakeUserPreferencesRepository(
    initialAvoidRepeats: Boolean = true,
) : UserPreferencesRepository {

    private val avoidRepeatsFlow = MutableStateFlow(initialAvoidRepeats)

    override val avoidRepeats: Flow<Boolean> = avoidRepeatsFlow

    override suspend fun setAvoidRepeats(avoidRepeats: Boolean) {
        avoidRepeatsFlow.value = avoidRepeats
    }
}
