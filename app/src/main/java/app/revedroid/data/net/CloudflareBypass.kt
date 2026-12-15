package app.revedroid.data.net

import app.revedroid.data.store.AppStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import java.security.SecureRandom

/**
 * The fallback for servers whose Cloudflare setup won't let the app through:
 * a random key per server that the admin can allow with a Cloudflare rule.
 */
object BypassKeys {
    const val HEADER = "X-Bypass-Revedroid"
    const val MIN_LENGTH = 12
    const val MAX_LENGTH = 24

    /**
     * Digits and keyboard symbols, never letters. Quotes, backslash, backtick,
     * comma, semicolon and spaces are left out, so the key goes into an HTTP
     * header and a Cloudflare rule expression without escaping.
     */
    const val ALPHABET = "0123456789!#\$%&*+-./:=?@^_|~"

    private const val SYMBOLS = "!#\$%&*+-./:=?@^_|~"

    fun generate(random: SecureRandom = SecureRandom()): String {
        while (true) {
            val length = MIN_LENGTH + random.nextInt(MAX_LENGTH - MIN_LENGTH + 1)
            val key = String(CharArray(length) { ALPHABET[random.nextInt(ALPHABET.length)] })
            // An all-digit key is possible but would read as a PIN, not a key.
            if (key.any { it in SYMBOLS }) return key
        }
    }

    fun headerLine(key: String): String = "$HEADER: $key"

    /** A Cloudflare rule expression that matches only Revedroid sending this key. */
    fun ruleExpression(key: String): String =
        "(http.user_agent contains \"Revedroid\" and " +
            "any(http.request.headers[\"${HEADER.lowercase()}\"][*] eq \"$key\"))"

    /** Keys are tied to an origin, so they never reach another host, port or scheme. */
    fun origin(url: HttpUrl): String = "${url.scheme}://${url.host}:${url.port}"

    fun origin(server: String): String? = server.toHttpUrlOrNull()?.let(::origin)

    /** The key to send with a request to [url]: only over HTTPS, only to its own server. */
    fun keyFor(
        keys: Map<String, String>,
        url: HttpUrl,
    ): String? = if (url.isHttps) keys[origin(url)] else null
}

/** What the connect screen can offer when Cloudflare keeps the app out. */
sealed interface BypassOffer {
    data class Key(
        val key: String,
    ) : BypassOffer

    /** The bypass header is never sent over plain HTTP. */
    data object NeedsHttps : BypassOffer
}

/** Holds the bypass key of every server that needed one, encrypted at rest. */
class CloudflareBypass(
    private val store: AppStore,
    private val scope: CoroutineScope,
) {
    @Volatile
    private var keys: Map<String, String> = emptyMap()
    private val loaded = CompletableDeferred<Unit>()
    private val writes = Mutex()

    fun load() {
        scope.launch {
            keys = runCatching { store.bypassKeys() }.getOrDefault(emptyMap())
            loaded.complete(Unit)
        }
    }

    suspend fun awaitLoaded() = loaded.await()

    /** Called from OkHttp's threads; waits for the first read of the store if it hasn't finished. */
    fun keyFor(url: HttpUrl): String? {
        if (!loaded.isCompleted) runBlocking { loaded.await() }
        return BypassKeys.keyFor(keys, url)
    }

    fun keyFor(server: String): String? = server.toHttpUrlOrNull()?.let(::keyFor)

    /**
     * Turns the bypass on for [server] after the Cloudflare check failed, and
     * returns what to show the user. The key is made once and then reused.
     */
    suspend fun enable(server: String): BypassOffer {
        val url = server.toHttpUrlOrNull()
        if (url == null || !url.isHttps) return BypassOffer.NeedsHttps
        awaitLoaded()
        val origin = BypassKeys.origin(url)
        val key =
            writes.withLock {
                keys[origin] ?: BypassKeys.generate().also { created ->
                    keys = keys + (origin to created)
                    store.setBypassKeys(keys)
                }
            }
        return BypassOffer.Key(key)
    }

    companion object {
        /** Sent instead of the WebView's User-Agent once a server needs the bypass. */
        fun userAgent(versionName: String): String = "Revedroid/$versionName"
    }
}

/**
 * Adds the bypass header and Revedroid's User-Agent to requests for servers
 * that need them. It is a network interceptor, so it decides for every hop of
 * a redirect: the key is dropped if a redirect leaves the server or HTTPS.
 */
class BypassInterceptor(
    private val userAgent: String,
    private val keyFor: (HttpUrl) -> String?,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val key = keyFor(request.url)
        val builder = request.newBuilder().removeHeader(BypassKeys.HEADER)
        if (key != null) {
            builder.header(BypassKeys.HEADER, key).header("User-Agent", userAgent)
        }
        return chain.proceed(builder.build())
    }
}
