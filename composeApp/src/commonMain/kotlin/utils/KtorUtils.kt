package utils

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json

fun getHttpClient() = HttpClient {
    install(Logging)
    install(ContentNegotiation) {
        json(contentType = ContentType.Text.Plain) // Remove when response header will contains application/json
    }
    defaultRequest {
        url("https://cambridge-dictionary-go-api.vercel.app/api/")
    }
}
