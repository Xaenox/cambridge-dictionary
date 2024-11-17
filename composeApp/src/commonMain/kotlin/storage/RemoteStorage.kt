package storage

import home.api.WordOfTheDayResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import search.api.SearchResponse
import word.api.WordDetailsRequest
import word.api.WordDetailsResponse

class RemoteStorage(
    private val httpClient: HttpClient
) {

    suspend fun getWordOfTheDay(): WordOfTheDayResponse = httpClient.get("wordofday").body()

    suspend fun getWordDetails(word: String, lang: String = "en"): WordDetailsResponse =
        httpClient.post("dictionary") {
            setBody(WordDetailsRequest(word, lang))
        }.body()

    suspend fun search(query: String): SearchResponse = httpClient.get("autocomplete") {
        parameter("query", query)
    }.body()
}