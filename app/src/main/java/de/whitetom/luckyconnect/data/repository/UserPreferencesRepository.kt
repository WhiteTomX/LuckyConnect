package de.whitetom.luckyconnect.data.repository

import kotlinx.coroutines.flow.Flow

/** User-facing settings. */
interface UserPreferencesRepository {

    /**
     * true ("Avoid repeats", the default): picks rotate through a pool without repeating until
     * everyone in it has been picked once. false ("Pure random"): every pick is independent.
     */
    val avoidRepeats: Flow<Boolean>

    suspend fun setAvoidRepeats(avoidRepeats: Boolean)
}
