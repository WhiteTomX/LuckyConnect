package de.whitetom.luckyconnect.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_groups")
data class FavoriteGroup(
    @PrimaryKey
    val groupId: Long
)
