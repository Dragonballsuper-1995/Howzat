package com.howzat.cricket.data.api

import com.howzat.cricket.data.model.CricketMatch

/**
 * Clean abstraction for plugging in a real Cricket REST API (e.g., CricAPI / CricketData)
 * without changing UI, ViewModel, or Widget code.
 */
interface CricketApiAdapter {
    suspend fun fetchLiveMatches(apiKey: String): Result<List<CricketMatch>>
}

class PlaceholderCricketApiAdapter : CricketApiAdapter {
    override suspend fun fetchLiveMatches(apiKey: String): Result<List<CricketMatch>> {
        if (apiKey.isBlank()) {
            return Result.failure(IllegalStateException("No API key configured; using live simulator."))
        }
        // Hook ready for real HTTP/Ktor/Retrofit call with user's key.
        return Result.failure(UnsupportedOperationException("Connect your CricketData endpoint in PlaceholderCricketApiAdapter."))
    }
}
