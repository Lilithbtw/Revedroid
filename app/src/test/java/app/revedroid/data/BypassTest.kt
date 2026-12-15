package app.revedroid.data

import app.revedroid.data.net.BypassInterceptor
import app.revedroid.data.net.BypassKeys
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.security.SecureRandom

class BypassTest {
    @Test
    fun `keys are 12 to 24 digits and symbols, with at least one symbol`() {
        val random = SecureRandom()
        val keys = List(2_000) { BypassKeys.generate(random) }
        keys.forEach { key ->
            assertTrue(key, key.length in BypassKeys.MIN_LENGTH..BypassKeys.MAX_LENGTH)
            assertTrue(key, key.all { it in BypassKeys.ALPHABET })
            assertTrue(key, key.none { it.isLetter() })
            assertTrue(key, key.any { !it.isDigit() })
        }
        assertEquals(BypassKeys.MIN_LENGTH, keys.minOf { it.length })
        assertEquals(BypassKeys.MAX_LENGTH, keys.maxOf { it.length })
    }

    @Test
    fun `keys never need escaping in a header or a Cloudflare rule`() {
        val unsafe = "\"'\\`,; \t"
        assertTrue(BypassKeys.ALPHABET.none { it in unsafe })
    }

    @Test
    fun `rule expression matches the header and Revedroid's user agent`() {
        assertEquals(
            "(http.user_agent contains \"Revedroid\" and " +
                "any(http.request.headers[\"x-bypass-revedroid\"][*] eq \"12#\$4\"))",
            BypassKeys.ruleExpression("12#\$4"),
        )
        assertEquals("X-Bypass-Revedroid: 12#\$4", BypassKeys.headerLine("12#\$4"))
    }

    @Test
    fun `key is only used over https on the same origin`() {
        val keys = mapOf(BypassKeys.origin("https://cloud.example.com")!! to "k")
        assertEquals("k", BypassKeys.keyFor(keys, "https://cloud.example.com/api/v4/site/ping".toHttpUrl()))
        assertEquals("k", BypassKeys.keyFor(keys, "https://cloud.example.com:443/sub/path".toHttpUrl()))
        assertNull(BypassKeys.keyFor(keys, "http://cloud.example.com/api/v4/site/ping".toHttpUrl()))
        assertNull(BypassKeys.keyFor(keys, "https://cloud.example.com:8443/".toHttpUrl()))
        assertNull(BypassKeys.keyFor(keys, "https://other.example.com/".toHttpUrl()))
        assertNull(BypassKeys.keyFor(keys, "https://evil.cloud.example.com/".toHttpUrl()))
    }

    private lateinit var server: MockWebServer
    private lateinit var storage: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        storage = MockWebServer().apply { start() }
    }

    @After
    fun tearDown() {
        server.shutdown()
        storage.shutdown()
    }

    private fun client() =
        OkHttpClient
            .Builder()
            .addNetworkInterceptor(BypassInterceptor("Revedroid/1.2.3") { url -> if (url.port == server.port) "k3y!" else null })
            .build()

    @Test
    fun `matching requests get the header and Revedroid's user agent`() {
        server.enqueue(MockResponse().setBody("ok"))
        client()
            .newCall(
                Request
                    .Builder()
                    .url(server.url("/api/v4/site/ping"))
                    .header("User-Agent", "WebView")
                    .build(),
            ).execute()
            .close()
        val request = server.takeRequest()
        assertEquals("k3y!", request.getHeader(BypassKeys.HEADER))
        assertEquals("Revedroid/1.2.3", request.getHeader("User-Agent"))
    }

    @Test
    fun `the key is dropped when a redirect leaves the server`() {
        server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", storage.url("/blob").toString()))
        storage.enqueue(MockResponse().setBody("file"))
        client()
            .newCall(
                Request
                    .Builder()
                    .url(server.url("/api/v4/file/content"))
                    .header("User-Agent", "WebView")
                    .build(),
            ).execute()
            .close()
        assertEquals("k3y!", server.takeRequest().getHeader(BypassKeys.HEADER))
        val redirected = storage.takeRequest()
        assertNull(redirected.getHeader(BypassKeys.HEADER))
        assertEquals("WebView", redirected.getHeader("User-Agent"))
    }

    @Test
    fun `other hosts keep their user agent and get no header`() {
        storage.enqueue(MockResponse().setBody("ok"))
        client()
            .newCall(
                Request
                    .Builder()
                    .url(storage.url("/"))
                    .header("User-Agent", "WebView")
                    .build(),
            ).execute()
            .close()
        val request = storage.takeRequest()
        assertNull(request.getHeader(BypassKeys.HEADER))
        assertEquals("WebView", request.getHeader("User-Agent"))
    }
}
