package utils

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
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

object ApiConfig {
    const val PROD_BASE_URL = "https://cambridge-dictionary-go-api.vercel.app/api/"
    const val DEV_BASE_URL = "https://cambridge-dictionary-api.fly.dev/api/"//"https://cambridge-dictionary-go-ap-git-368727-andreys-projects-a972c346.vercel.app/api/"
    
    // Change this to switch between environments
    var isDevEnvironment = true
}

fun getApiBaseUrl(): String {
    return if (ApiConfig.isDevEnvironment) {
        ApiConfig.DEV_BASE_URL
    } else {
        ApiConfig.PROD_BASE_URL
    }
}

fun getHttpClient() = HttpClient {
    install(HttpTimeout) {
        requestTimeoutMillis = 60000
        connectTimeoutMillis = 60000
        socketTimeoutMillis = 60000
    }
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
        url(getApiBaseUrl())
        contentType(ContentType.Application.Json)
    }
    HttpResponseValidator {
        validateResponse { response ->
            if (!response.status.isSuccess()) {
                try {
                    val error: ErrorResponse = response.body()
                    Logger.e(
                        "HTTP Error Response: ${error.error.message}",
                        tag = "KtorClient",
                        context = mapOf(
                            "code" to error.error.code,
                            "message" to error.error.message
                        )
                    )
                    throw ErrorException(error.error.code, error.error.message, response.status.value)
                } catch (ignore: JsonConvertException) {
                    Logger.d("Ignored JSON conversion exception", tag = "KtorClient")
                }
            }
        }
    }
}

@Serializable
data class ErrorResponse(
    val error: ErrorDetails
)

@Serializable
data class ErrorDetails(
    val code: String = "999",
    val message: String
)

class ErrorException(
    val code: String,
    val customErrorMessage: String,
    val httpStatus: Int? = null,
) : Exception(customErrorMessage)
