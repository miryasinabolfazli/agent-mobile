package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class LiveMarketResult(
    val gotOnline: Boolean,
    val btcUsd: Long? = null,
    val usdtIrtToman: Long? = null,
    val fxRates: Map<String, Double> = emptyMap(),
)

class MarketApiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .callTimeout(5, TimeUnit.SECONDS)
        .build()

    suspend fun fetchLiveQuotes(): LiveMarketResult = withContext(Dispatchers.IO) {
        coroutineScope {
            val btcDeferred = async { fetchBtcUsd() }
            val fxDeferred = async { fetchFxRates() }
            val nobDeferred = async { fetchNobitexUsdt() }

            val btc = btcDeferred.await()
            val fx = fxDeferred.await()
            val usdtToman = nobDeferred.await()

            val online = btc != null || fx.isNotEmpty() || (usdtToman != null && usdtToman > 10_000L)
            LiveMarketResult(
                gotOnline = online,
                btcUsd = btc,
                usdtIrtToman = usdtToman,
                fxRates = fx,
            )
        }
    }

    private fun fetchJson(url: String): JSONObject? = try {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { res ->
            if (!res.isSuccessful) null
            else res.body?.string()?.let { JSONObject(it) }
        }
    } catch (_: Throwable) {
        null
    }

    private fun fetchBtcUsd(): Long? {
        val obj = fetchJson("https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT") ?: return null
        val price = obj.optString("price").toDoubleOrNull() ?: return null
        return if (price > 1000.0) kotlin.math.round(price).toLong() else null
    }

    private fun fetchFxRates(): Map<String, Double> {
        val obj = fetchJson("https://open.er-api.com/v6/latest/USD") ?: return emptyMap()
        val ratesObj = obj.optJSONObject("rates") ?: return emptyMap()
        val out = mutableMapOf<String, Double>()
        listOf("EUR", "GBP", "AED", "TRY").forEach { code ->
            val v = ratesObj.optDouble(code, Double.NaN)
            if (!v.isNaN() && v > 0.0) out[code] = v
        }
        return out
    }

    private fun fetchNobitexUsdt(): Long? {
        val obj = fetchJson("https://api.nobitex.ir/v2/orderbook/USDTIRT") ?: return null
        val lastRial = obj.optString("lastTradePrice").toDoubleOrNull() ?: return null
        return if (lastRial > 100_000.0) kotlin.math.round(lastRial / 10.0).toLong() else null
    }
}
