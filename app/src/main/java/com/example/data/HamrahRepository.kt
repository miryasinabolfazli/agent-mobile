package com.example.data

import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class HamrahRepository(
    private val dao: AppStateDao,
    private val marketApi: MarketApiService = MarketApiService(),
) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(AppSnapshot::class.java)

    val snapshotFlow: Flow<AppSnapshot> = dao.observeState().map { entity ->
        if (entity == null) AppSnapshot()
        else decodeOrDefault(entity.json)
    }

    suspend fun loadOnce(): AppSnapshot = withContext(Dispatchers.IO) {
        val entity = dao.getStateOnce()
        if (entity == null) {
            val initial = AppSnapshot()
            save(initial)
            initial
        } else {
            decodeOrDefault(entity.json)
        }
    }

    suspend fun save(snapshot: AppSnapshot) = withContext(Dispatchers.IO) {
        val json = adapter.toJson(snapshot)
        dao.upsertState(AppStateEntity(id = 1, json = json, updatedAt = System.currentTimeMillis()))
    }

    suspend fun resetAll(): AppSnapshot = withContext(Dispatchers.IO) {
        dao.clear()
        val fresh = AppSnapshot()
        save(fresh)
        fresh
    }

    fun exportJson(snapshot: AppSnapshot): String = adapter.indent("  ").toJson(snapshot)

    fun importJson(json: String): AppSnapshot? = try {
        adapter.fromJson(json)
    } catch (_: Throwable) {
        null
    }

    suspend fun fetchLiveQuotes(): LiveMarketResult = marketApi.fetchLiveQuotes()

    private fun decodeOrDefault(json: String): AppSnapshot = try {
        adapter.fromJson(json) ?: AppSnapshot()
    } catch (_: Throwable) {
        AppSnapshot()
    }
}
