package utils

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger as KtorLogger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

fun getHttpClient() = HttpClient {
    install(Logging) {
        logger = object : KtorLogger {
            override fun log(message: String) {
                Logger.d(message = message, tag = "KtorClient")
            }
        }
        level = LogLevel.ALL
    }
    install(ContentNegotiation) {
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
            if (!response.status.isSuccess()) {
                try {
                    val error: ErrorResponse = response.body()
                    Logger.e(
                        "HTTP Error Response: ${error.message}",
                        tag = "KtorClient",
                        context = mapOf(
                            "code" to error.code,
                            "message" to error.message
                        )
                    )
                    throw ErrorException(error.code, error.message)
                } catch (ignore: JsonConvertException) {
                    Logger.d("Ignored JSON conversion exception", tag = "KtorClient")
                }
            }
        }
    }
}

@Serializable
data class ErrorResponse(
    val code: String,
    val message: String
)

class ErrorException(
    val code: String,
    val customErrorMessage: String
) : Throwable(message = customErrorMessage)
