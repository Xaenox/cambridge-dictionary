package network

import io.ktor.client.HttpClient

/**
 * Creates a platform-specific HTTP client.
 * On Android, this uses OkHttp with DoH DNS fallback.
 * On iOS, this uses Darwin engine.
 */
expect fun createPlatformHttpClient(
    config: HttpClientConfig = HttpClientConfig(),
    dohResolver: DoHResolver? = null
): HttpClient

/**
 * Configuration for HTTP client
 */
data class HttpClientConfig(
    val requestTimeoutMs: Long = 60000,
    val connectTimeoutMs: Long = 60000,
    val socketTimeoutMs: Long = 60000,
    val baseUrl: String? = null
)
