package network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import utils.Logger

/**
 * DNS over HTTPS resolver interface.
 * Used to bypass ISP DNS blocking in tier 3 countries.
 */
interface DoHResolver {
    /**
     * Resolve hostname to list of IP addresses using DoH
     * @param hostname The hostname to resolve (e.g., "cambridge-dictionary-api.fly.dev")
     * @return List of resolved IP addresses, empty if resolution failed
     */
    suspend fun resolve(hostname: String): List<String>
}

/**
 * Google DNS over HTTPS resolver.
 * Uses https://dns.google/resolve JSON API.
 */
class GoogleDoHResolver(
    private val httpClient: HttpClient
) : DoHResolver {

    override suspend fun resolve(hostname: String): List<String> {
        return try {
            Logger.d("Resolving $hostname via Google DoH", tag = TAG)
            val response: GoogleDnsResponse = httpClient.get(GOOGLE_DOH_URL) {
                parameter("name", hostname)
                parameter("type", "A")
            }.body()

            val ips = response.answer
                ?.filter { it.type == DNS_TYPE_A }
                ?.mapNotNull { it.data }
                ?: emptyList()

            Logger.d("Google DoH resolved $hostname to: $ips", tag = TAG)
            ips
        } catch (e: Exception) {
            Logger.e("Google DoH resolution failed for $hostname", tag = TAG, throwable = e)
            emptyList()
        }
    }

    companion object {
        private const val TAG = "GoogleDoHResolver"
        private const val GOOGLE_DOH_URL = "https://dns.google/resolve"
        private const val DNS_TYPE_A = 1
    }
}

/**
 * Cloudflare DNS over HTTPS resolver.
 * Uses https://1.1.1.1/dns-query JSON API.
 * Works well in China and other regions where Google might be blocked.
 */
class CloudflareDoHResolver(
    private val httpClient: HttpClient
) : DoHResolver {

    override suspend fun resolve(hostname: String): List<String> {
        return try {
            Logger.d("Resolving $hostname via Cloudflare DoH", tag = TAG)
            val response: CloudflareDnsResponse = httpClient.get(CLOUDFLARE_DOH_URL) {
                parameter("name", hostname)
                parameter("type", "A")
                header("Accept", "application/dns-json")
            }.body()

            val ips = response.answer
                ?.filter { it.type == DNS_TYPE_A }
                ?.mapNotNull { it.data }
                ?: emptyList()

            Logger.d("Cloudflare DoH resolved $hostname to: $ips", tag = TAG)
            ips
        } catch (e: Exception) {
            Logger.e("Cloudflare DoH resolution failed for $hostname", tag = TAG, throwable = e)
            emptyList()
        }
    }

    companion object {
        private const val TAG = "CloudflareDoHResolver"
        private const val CLOUDFLARE_DOH_URL = "https://1.1.1.1/dns-query"
        private const val DNS_TYPE_A = 1
    }
}

/**
 * Composite DoH resolver that tries multiple providers in order.
 * First tries Google, then falls back to Cloudflare.
 */
class CompositeDoHResolver(
    private val resolvers: List<DoHResolver>
) : DoHResolver {

    constructor(httpClient: HttpClient) : this(
        listOf(
            GoogleDoHResolver(httpClient),
            CloudflareDoHResolver(httpClient)
        )
    )

    override suspend fun resolve(hostname: String): List<String> {
        for (resolver in resolvers) {
            val result = resolver.resolve(hostname)
            if (result.isNotEmpty()) {
                return result
            }
        }
        Logger.w("All DoH resolvers failed for $hostname", tag = TAG)
        return emptyList()
    }

    companion object {
        private const val TAG = "CompositeDoHResolver"
    }
}

// Response models for Google DoH API
@Serializable
data class GoogleDnsResponse(
    @SerialName("Status") val status: Int = 0,
    @SerialName("TC") val truncated: Boolean = false,
    @SerialName("RD") val recursionDesired: Boolean = true,
    @SerialName("RA") val recursionAvailable: Boolean = true,
    @SerialName("AD") val authenticData: Boolean = false,
    @SerialName("CD") val checkingDisabled: Boolean = false,
    @SerialName("Question") val question: List<DnsQuestion>? = null,
    @SerialName("Answer") val answer: List<DnsAnswer>? = null
)

@Serializable
data class DnsQuestion(
    val name: String,
    val type: Int
)

@Serializable
data class DnsAnswer(
    val name: String,
    val type: Int,
    @SerialName("TTL") val ttl: Int,
    val data: String? = null
)

// Response models for Cloudflare DoH API (similar structure)
@Serializable
data class CloudflareDnsResponse(
    @SerialName("Status") val status: Int = 0,
    @SerialName("TC") val truncated: Boolean = false,
    @SerialName("RD") val recursionDesired: Boolean = true,
    @SerialName("RA") val recursionAvailable: Boolean = true,
    @SerialName("AD") val authenticData: Boolean = false,
    @SerialName("CD") val checkingDisabled: Boolean = false,
    @SerialName("Question") val question: List<DnsQuestion>? = null,
    @SerialName("Answer") val answer: List<DnsAnswer>? = null
)
