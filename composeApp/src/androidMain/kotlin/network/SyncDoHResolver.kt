package network

import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import utils.Logger
import java.util.concurrent.TimeUnit

/**
 * Synchronous DNS-over-HTTPS resolver using OkHttp.
 * Designed to be called from OkHttp DNS callback without runBlocking.
 *
 * Uses separate OkHttpClient with system DNS to avoid circular dependency.
 */
class SyncDoHResolver(
    private val okHttpClient: OkHttpClient = createDoHClient()
) {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Resolve hostname synchronously via DoH.
     * Tries Google first, then Cloudflare.
     *
     * @param hostname The hostname to resolve
     * @return List of resolved IP addresses, empty if resolution failed
     */
    fun resolve(hostname: String): List<String> {
        // Try Google DoH first
        resolveViaGoogle(hostname)?.let { return it }

        // Fallback to Cloudflare
        resolveViaCloudflare(hostname)?.let { return it }

        Logger.w("All DoH resolvers failed for $hostname", tag = TAG)
        return emptyList()
    }

    private fun resolveViaGoogle(hostname: String): List<String>? {
        return try {
            val url = GOOGLE_DOH_URL.toHttpUrl().newBuilder()
                .addQueryParameter("name", hostname)
                .addQueryParameter("type", "A")
                .build()

            val request = Request.Builder()
                .url(url)
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                Logger.w("Google DoH returned ${response.code}", tag = TAG)
                return null
            }

            val body = response.body?.string() ?: return null
            val dnsResponse = json.decodeFromString<GoogleDnsResponse>(body)

            dnsResponse.answer
                ?.filter { it.type == DNS_TYPE_A }
                ?.mapNotNull { it.data }
                ?.also { Logger.d("Google DoH resolved $hostname to: $it", tag = TAG) }
        } catch (e: Exception) {
            Logger.e("Google DoH failed for $hostname", tag = TAG, throwable = e)
            null
        }
    }

    private fun resolveViaCloudflare(hostname: String): List<String>? {
        return try {
            val url = CLOUDFLARE_DOH_URL.toHttpUrl().newBuilder()
                .addQueryParameter("name", hostname)
                .addQueryParameter("type", "A")
                .build()

            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/dns-json")
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                Logger.w("Cloudflare DoH returned ${response.code}", tag = TAG)
                return null
            }

            val body = response.body?.string() ?: return null
            val dnsResponse = json.decodeFromString<CloudflareDnsResponse>(body)

            dnsResponse.answer
                ?.filter { it.type == DNS_TYPE_A }
                ?.mapNotNull { it.data }
                ?.also { Logger.d("Cloudflare DoH resolved $hostname to: $it", tag = TAG) }
        } catch (e: Exception) {
            Logger.e("Cloudflare DoH failed for $hostname", tag = TAG, throwable = e)
            null
        }
    }

    companion object {
        private const val TAG = "SyncDoHResolver"
        private const val GOOGLE_DOH_URL = "https://dns.google/resolve"
        private const val CLOUDFLARE_DOH_URL = "https://1.1.1.1/dns-query"
        private const val DNS_TYPE_A = 1

        private fun createDoHClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                // Use system DNS for DoH client to avoid circular dependency
                .dns(okhttp3.Dns.SYSTEM)
                .build()
        }
    }
}
