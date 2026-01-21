package network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import utils.Logger as AppLogger

/**
 * Android implementation of platform HTTP client.
 * Uses OkHttp engine with DoH DNS fallback for tier 3 countries.
 */
actual fun createPlatformHttpClient(
    config: HttpClientConfig,
    dohResolver: DoHResolver?
): HttpClient {
    return HttpClient(OkHttp) {
        engine {
            if (dohResolver != null) {
                val dohDns = OkHttpDoHDns(dohResolver)
                preconfigured = OkHttpClient.Builder()
                    .dns(dohDns)
                    .build()
                AppLogger.d("OkHttp configured with DoH DNS fallback", tag = "PlatformHttpClient")
            }
        }

        install(HttpTimeout) {
            requestTimeoutMillis = config.requestTimeoutMs
            connectTimeoutMillis = config.connectTimeoutMs
            socketTimeoutMillis = config.socketTimeoutMs
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    AppLogger.d(message = message, tag = "KtorClient")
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

        config.baseUrl?.let { baseUrl ->
            defaultRequest {
                url(baseUrl)
                contentType(ContentType.Application.Json)
            }
        }
    }
}
