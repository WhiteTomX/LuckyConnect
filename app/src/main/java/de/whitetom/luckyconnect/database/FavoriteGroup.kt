package de.whitetom.luckyconnect.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_groups")
data class FavoriteGroup(
    @PrimaryKey
    val groupId: Long
)
