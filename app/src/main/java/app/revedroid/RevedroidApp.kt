package app.revedroid

import android.app.Application
import android.content.Context
import android.webkit.WebSettings
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.pdf.PdfLoader
import androidx.pdf.SandboxedPdfLoader
import app.revedroid.data.api.ApiCode
import app.revedroid.data.api.ApiException
import app.revedroid.data.api.CloudreveApi
import app.revedroid.data.api.CloudreveJson
import app.revedroid.data.net.AuthInterceptor
import app.revedroid.data.net.BypassInterceptor
import app.revedroid.data.net.ChallengeMonitor
import app.revedroid.data.net.CloudflareBypass
import app.revedroid.data.net.CloudflareInterceptor
import app.revedroid.data.net.ServerUrls
import app.revedroid.data.net.SessionManager
import app.revedroid.data.net.UserAgentInterceptor
import app.revedroid.data.net.WebViewCookieJar
import app.revedroid.data.repo.AuthRepository
import app.revedroid.data.repo.Downloader
import app.revedroid.data.repo.FileCache
import app.revedroid.data.repo.FileRepository
import app.revedroid.data.repo.ServerRepository
import app.revedroid.data.repo.ShareRepository
import app.revedroid.data.store.AppLock
import app.revedroid.data.store.AppStore
import app.revedroid.data.update.AppUpdater
import app.revedroid.data.upload.UploadManager
import app.revedroid.data.upload.UploadNotifications
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class RevedroidApp :
    Application(),
    SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        registerActivityLifecycleCallbacks(container.appLock)
        UploadNotifications.createChannel(this)
    }

    /** Coil shares the cookie jar and User-Agent so thumbnails get through Cloudflare too. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader
            .Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { container.coreClient })) }
            .crossfade(true)
            .build()
}

val Context.container: AppContainer get() = (applicationContext as RevedroidApp).container

/** Manual dependency graph; small enough that a DI framework isn't worth it. */
class AppContainer(
    val context: Context,
) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val store = AppStore(context)
    val cookieJar = WebViewCookieJar()
    val challengeMonitor = ChallengeMonitor()
    val sessions = SessionManager(store, appScope)
    val appLock = AppLock(store, appScope)
    val bypass = CloudflareBypass(store, appScope)

    /** Must equal the WebView's UA, since Cloudflare binds clearance cookies to it. */
    val userAgent: String =
        runCatching { WebSettings.getDefaultUserAgent(context) }
            .getOrElse { System.getProperty("http.agent") ?: "Revedroid" }

    /** Replaces [userAgent] for servers that only let Revedroid in through a Cloudflare rule. */
    val bypassUserAgent: String = CloudflareBypass.userAgent(BuildConfig.VERSION_NAME)

    @Volatile
    var serverUrl: String? = null
        private set

    /** Cookies, UA and the Cloudflare bypass. Used for ping, token refresh, images, and non-Cloudreve hosts. */
    val coreClient: OkHttpClient =
        OkHttpClient
            .Builder()
            .cookieJar(cookieJar)
            .addInterceptor(UserAgentInterceptor(userAgent))
            .addNetworkInterceptor(BypassInterceptor(bypassUserAgent, bypass::keyFor))
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

    /** Cloudreve API client: adds challenge detection and bearer auth. */
    val apiClient: OkHttpClient =
        coreClient
            .newBuilder()
            .addInterceptor(CloudflareInterceptor(challengeMonitor))
            .addInterceptor(AuthInterceptor(sessions) { serverUrl })
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                }
            }.build()

    val uploadClient: OkHttpClient =
        apiClient
            .newBuilder()
            .writeTimeout(5, TimeUnit.MINUTES)
            .readTimeout(5, TimeUnit.MINUTES)
            .build()

    private var api: CloudreveApi? = null

    val serverRepository = ServerRepository(coreClient)
    val authRepository = AuthRepository(this)
    val fileRepository = FileRepository(this, context.contentResolver)
    val shareRepository = ShareRepository(this)
    val uploads = UploadManager(context, fileRepository, appScope)
    val downloader = Downloader(context, cookieJar, userAgent, bypassUserAgent, bypass::keyFor)
    val fileCache = FileCache(context, coreClient, fileRepository)
    val updater = AppUpdater(context, coreClient)
    val pdfLoader: PdfLoader = SandboxedPdfLoader(context)

    init {
        sessions.refreshClient = coreClient
        sessions.load()
        bypass.load()
    }

    @Synchronized
    fun setServer(url: String) {
        if (url == serverUrl && api != null) return
        if (serverUrl != null) fileRepository.onServerChanged()
        serverUrl = url
        api =
            Retrofit
                .Builder()
                .baseUrl(ServerUrls.apiBase(url))
                .client(uploadClient)
                .addConverterFactory(CloudreveJson.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(CloudreveApi::class.java)
    }

    /** Streams through [coreClient] so playback shares the Cloudflare cookie and User-Agent. */
    @OptIn(UnstableApi::class)
    fun newMediaPlayer(): ExoPlayer =
        ExoPlayer
            .Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(OkHttpDataSource.Factory(coreClient)))
            .build()

    fun requireServer(): String = serverUrl ?: error("No server configured")

    @Synchronized
    fun api(): CloudreveApi = api ?: error("No server configured")

    /** Runs an authenticated call, signing out if the server says the session is gone. */
    suspend fun <T> authed(block: suspend CloudreveApi.() -> T): T {
        val server = serverUrl
        return try {
            api().block()
        } catch (e: ApiException) {
            // Only the account the request was made for can have expired.
            if (e.code == ApiCode.LOGIN_REQUIRED && server == sessions.session.value?.serverUrl) sessions.onUnauthorized()
            throw e
        }
    }
}
