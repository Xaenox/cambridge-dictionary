package network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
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
import utils.Logger as AppLogger

/**
 * iOS implementation of platform HTTP client.
 * Uses Darwin engine. DoH resolver is ignored on iOS as custom DNS
 * configuration requires NetworkExtension entitlements.
 *
 * Note: For iOS users in tier 3 countries, the retry/failover mechanism
 * at the RemoteStorage level will help mitigate DNS issues.
 */
actual fun createPlatformHttpClient(
    config: HttpClientConfig,
    dohResolver: DoHResolver?
): HttpClient {
    // Note: DoH resolver is not used on iOS due to platform limitations
    // Darwin engine uses system DNS which we cannot override without
    // NetworkExtension entitlements
    if (dohResolver != null) {
        AppLogger.d("DoH resolver provided but not used on iOS (platform limitation)", tag = "PlatformHttpClient")
    }

    return HttpClient(Darwin) {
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
            // iOS: Always NONE in production (no BuildConfig available)
            level = LogLevel.NONE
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
