package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: Int,
    val characterName: String,
    val realmLabel: String,
    val regionTitle: String,
    val level: Int,
    val updatedAt: Long,
    val payloadJson: String,
)
