package de.whitetom.luckyconnect.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** [UserPreferencesRepository] backed by Preferences DataStore. */
class DataStoreUserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

    override val avoidRepeats: Flow<Boolean> =
        dataStore.data.map { it[AVOID_REPEATS] ?: DEFAULT_AVOID_REPEATS }

    override suspend fun setAvoidRepeats(avoidRepeats: Boolean) {
        dataStore.edit { it[AVOID_REPEATS] = avoidRepeats }
    }

    private companion object {
        val AVOID_REPEATS = booleanPreferencesKey("avoid_repeats")
        const val DEFAULT_AVOID_REPEATS = true
    }
}
