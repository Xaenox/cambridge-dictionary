package storage

import error.domain.HttpStatusError
import home.api.WordOfTheDayResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import search.api.SearchResponse
import word.api.WordDetailsResponse

class RemoteStorage(
    private val httpClient: HttpClient
) {

    suspend fun getWordOfTheDay(): WordOfTheDayResponse = httpClient.get("wordofday").body()

    suspend fun getWordDetails(word: String, lang: String = "en"): WordDetailsResponse =
        httpClient.get("dictionary/$lang/$word").bodyOrThrow()

    suspend fun search(query: String): SearchResponse = httpClient.get("autocomplete") {
        parameter("query", query)
    }.bodyOrThrow()

    /** Keeps the HTTP status so callers can tell 404 (not found) from 5xx (server error). */
    private suspend inline fun <reified T> HttpResponse.bodyOrThrow(): T {
        if (!status.isSuccess()) throw HttpStatusError(status.value)
        return body()
    }
}
