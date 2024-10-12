import home.api.WordOfTheDayResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class RemoteStorage(
    private val httpClient: HttpClient
) {

    suspend fun getWordOfTheDay(): WordOfTheDayResponse = httpClient.get("wordofday").body()

}