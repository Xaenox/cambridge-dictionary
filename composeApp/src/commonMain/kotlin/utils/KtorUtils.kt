package utils

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun getHttpClient() = HttpClient {
    install(Logging)
    install(ContentNegotiation) {
        json(contentType = ContentType.Text.Plain) // Remove when response header will contains application/json
        json(Json {
            encodeDefaults = true
            isLenient = true
            allowSpecialFloatingPointValues = true
            allowStructuredMapKeys = true
            prettyPrint = false
            useArrayPolymorphism = false
            ignoreUnknownKeys = true
        })
    }
    defaultRequest {
        url("https://cambridge-dictionary-go-api.vercel.app/api/")
        contentType(ContentType.Application.Json)
    }
    HttpResponseValidator {
        validateResponse { response ->
            val error: ErrorResponse = response.body()
            throw ErrorException(error.code, error.message)
        }
    }
}

data class ErrorResponse(
    val code: String,
    val message: String
)

class ErrorException(
    val code: String,
    val customErrorMessage: String
) : Exception(message = customErrorMessage)