package storage

import error.domain.isRetryable
import home.api.WordOfTheDayResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import search.api.SearchResponse
import kotlin.coroutines.coroutineContext
import utils.Logger
import word.api.WordDetailsResponse

class RemoteStorage(
    private val httpClient: HttpClient
) {

    suspend fun getWordOfTheDay(): WordOfTheDayResponse = requestWithRetry {
        httpClient.get("wordofday").body()
    }

    suspend fun getWordDetails(word: String, lang: String = "en"): WordDetailsResponse =
        requestWithRetry {
            httpClient.get("dictionary/$lang/$word").body()
        }

    suspend fun search(query: String): SearchResponse = requestWithRetry {
        httpClient.get("autocomplete") {
            parameter("query", query)
        }.body()
    }

    /**
     * Execute request with retry and exponential backoff.
     *
     * Strategy:
     * 1. Try request up to MAX_RETRIES times
     * 2. On network/DNS failure, wait with exponential backoff
     * 3. Non-retryable errors are thrown immediately
     */
    private suspend fun <T> requestWithRetry(
        block: suspend () -> T
    ): T {
        var lastException: Exception? = null

        repeat(MAX_RETRIES) { attempt ->
            try {
                Logger.d("Request attempt ${attempt + 1}/$MAX_RETRIES", tag = TAG)
                return block()
            } catch (e: Exception) {
                lastException = e

                if (!e.isRetryable()) {
                    Logger.e("Non-retryable error, throwing immediately", tag = TAG, throwable = e)
                    throw e
                }

                Logger.w(
                    "Retryable error on attempt ${attempt + 1}: ${e.message}",
                    tag = TAG
                )

                // Exponential backoff: 1s, 2s, 4s
                if (attempt < MAX_RETRIES - 1) {
                    val delayMs = INITIAL_DELAY_MS * (1 shl attempt)
                    Logger.d("Waiting ${delayMs}ms before retry", tag = TAG)
                    delay(delayMs)
                    // Check if coroutine is still active after delay
                    coroutineContext.ensureActive()
                }
            }
        }

        Logger.e("All retries exhausted, throwing last exception", tag = TAG, throwable = lastException)
        throw lastException ?: Exception("Request failed after $MAX_RETRIES attempts")
    }

    companion object {
        private const val TAG = "RemoteStorage"
        private const val MAX_RETRIES = 3
        private const val INITIAL_DELAY_MS = 1000L
    }
}