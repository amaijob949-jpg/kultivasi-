package com.example.data.local

import com.example.data.GameCatalog
import com.example.model.SaveSnapshot
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SaveRepository(private val saveDao: SaveDao) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(SaveSnapshot::class.java)

    val allSlots: Flow<List<SaveSlotEntity>> = saveDao.observeAllSlots()

    suspend fun save(snapshot: SaveSnapshot): Unit = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val updated = snapshot.copy(lastSavedMillis = now)
        val realmName = GameCatalog.realmNames.getOrElse(updated.cultivation.realmIndex) { "Tempa Tubuh" }
        val json = adapter.toJson(updated)
        saveDao.upsertSlot(
            SaveSlotEntity(
                slotId = updated.slotId,
                characterName = updated.appearance.name.ifBlank { "Lin Feng" },
                realmLabel = "$realmName (${updated.cultivation.minorStage}/9)",
                regionTitle = updated.region.titleId,
                level = updated.level,
                updatedAt = now,
                payloadJson = json,
            )
        )
    }

    suspend fun load(slotId: Int): SaveSnapshot? = withContext(Dispatchers.IO) {
        val entity = saveDao.getSlot(slotId) ?: return@withContext null
        runCatching { adapter.fromJson(entity.payloadJson) }.getOrNull()
    }

    suspend fun loadLatest(): SaveSnapshot? = withContext(Dispatchers.IO) {
        val entity = saveDao.getLatestSlot() ?: return@withContext null
        runCatching { adapter.fromJson(entity.payloadJson) }.getOrNull()
    }

    suspend fun deleteSlot(slotId: Int): Unit = withContext(Dispatchers.IO) {
        saveDao.deleteSlot(slotId)
    }
}
