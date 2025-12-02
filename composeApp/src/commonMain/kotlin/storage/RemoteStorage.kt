package storage

import home.api.WordOfTheDayResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import search.api.SearchResponse
import word.api.WordDetailsResponse

class RemoteStorage(
    private val httpClient: HttpClient
) {

    suspend fun getWordOfTheDay(): WordOfTheDayResponse = httpClient.get("wordofday").body()

    suspend fun getWordDetails(word: String, lang: String = "en"): WordDetailsResponse =
        httpClient.get("dictionary/$lang/$word").body()

    suspend fun search(query: String): SearchResponse = httpClient.get("autocomplete") {
        parameter("query", query)
    }.body()
}