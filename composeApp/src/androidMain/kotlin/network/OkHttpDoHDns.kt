package network

import kotlinx.coroutines.runBlocking
import okhttp3.Dns
import utils.Logger
import java.net.InetAddress
import java.net.UnknownHostException

/**
 * OkHttp DNS implementation that uses DoH (DNS over HTTPS) as fallback.
 *
 * Flow:
 * 1. Try system DNS first (fast path)
 * 2. If system DNS fails with UnknownHostException, try DoH
 * 3. DoH resolves hostname via Google/Cloudflare HTTPS API
 * 4. Convert resolved IPs to InetAddress
 *
 * This helps users in tier 3 countries where ISP DNS may be unreliable or blocked.
 */
class OkHttpDoHDns(
    private val dohResolver: DoHResolver
) : Dns {

    // Cache for resolved addresses to avoid repeated DoH calls
    private val cache = mutableMapOf<String, CacheEntry>()

    override fun lookup(hostname: String): List<InetAddress> {
        // Check cache first
        cache[hostname]?.let { entry ->
            if (!entry.isExpired()) {
                Logger.d("DoH cache hit for $hostname", tag = TAG)
                return entry.addresses
            } else {
                cache.remove(hostname)
            }
        }

        return try {
            // Try system DNS first (fast path)
            val systemResult = Dns.SYSTEM.lookup(hostname)
            Logger.d("System DNS resolved $hostname to ${systemResult.size} addresses", tag = TAG)
            systemResult
        } catch (e: UnknownHostException) {
            // System DNS failed, try DoH
            Logger.w("System DNS failed for $hostname, trying DoH", tag = TAG)
            resolveViaDoH(hostname, e)
        }
    }

    private fun resolveViaDoH(hostname: String, originalException: UnknownHostException): List<InetAddress> {
        return runBlocking {
            val ips = dohResolver.resolve(hostname)

            if (ips.isEmpty()) {
                Logger.e("DoH also failed for $hostname", tag = TAG)
                throw originalException
            }

            val addresses = ips.mapNotNull { ip ->
                try {
                    InetAddress.getByName(ip)
                } catch (e: Exception) {
                    Logger.e("Failed to parse IP: $ip", tag = TAG, throwable = e)
                    null
                }
            }

            if (addresses.isEmpty()) {
                throw originalException
            }

            // Cache the result
            cache[hostname] = CacheEntry(addresses, System.currentTimeMillis() + CACHE_TTL_MS)
            Logger.d("DoH resolved $hostname to ${addresses.size} addresses, cached", tag = TAG)

            addresses
        }
    }

    private data class CacheEntry(
        val addresses: List<InetAddress>,
        val expiresAt: Long
    ) {
        fun isExpired(): Boolean = System.currentTimeMillis() > expiresAt
    }

    companion object {
        private const val TAG = "OkHttpDoHDns"
        private const val CACHE_TTL_MS = 5 * 60 * 1000L // 5 minutes
    }
}
