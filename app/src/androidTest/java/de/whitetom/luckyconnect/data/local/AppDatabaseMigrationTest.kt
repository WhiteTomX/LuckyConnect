package de.whitetom.luckyconnect.data.local

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Verifies existing users keep their favorites when upgrading. Uses schemas in app/schemas. */
@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    private val testDbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
    )

    @Test
    fun migrate1To2_keepsFavoritesAndAddsPickedContacts() {
        helper.createDatabase(testDbName, 1).apply {
            execSQL("INSERT INTO favorite_groups (groupId) VALUES (42)")
            close()
        }

        // Validates the migrated schema against the exported v2 schema.
        helper.runMigrationsAndValidate(testDbName, 2, true, AppDatabase.MIGRATION_1_2).close()

        val database = Room.databaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
            testDbName,
        ).addMigrations(*AppDatabase.ALL_MIGRATIONS).build()
        try {
            runBlocking {
                assertEquals(listOf(42L), database.favoritesDao().getAllFavoriteGroupIds().first())
                assertTrue(database.pickedContactsDao().getPickedContactIds(42L).isEmpty())
            }
        } finally {
            database.close()
        }
    }
}
