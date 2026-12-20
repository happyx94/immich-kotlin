package io.github.happyx94.immich

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response

/**
 * Entry point for the Immich API.
 *
 * ```
 * val immich = ImmichClient("https://immich.example.com", apiKey = "...")
 * val albums = immich.albums.getAllAlbums()
 * ```
 *
 * Each `immich.<name>` property returns the generated API class for that tag, sharing this client's base URL and
 * [httpClient]. Authentication is added by a network interceptor on [httpClient], only to requests for the
 * server's own scheme, host and port (so a redirect to another host never gets your key). Nothing is kept in the
 * generated code's global state, so several clients can talk to different servers at once.
 *
 * @param serverUrl the Immich server URL, with or without the trailing `/api`.
 * @param auth how requests authenticate, or null for public endpoints only.
 * @param okHttpClient base client to build on (timeouts, logging, proxies). It is not modified.
 */
public class ImmichClient(
    serverUrl: String,
    public val auth: ImmichAuth?,
    okHttpClient: OkHttpClient = OkHttpClient(),
) {
    /** Creates a client that sends [apiKey] in the `x-api-key` header. */
    public constructor(serverUrl: String, apiKey: String, okHttpClient: OkHttpClient = OkHttpClient()) :
        this(serverUrl, ImmichAuth.ApiKey(apiKey), okHttpClient)

    /** Base URL of the API, always ending in `/api`. */
    public val baseUrl: String = normalizeBaseUrl(serverUrl)

    /** The OkHttp client used for every request, with authentication applied. */
    public val httpClient: OkHttpClient =
        if (auth == null) {
            okHttpClient
        } else {
            okHttpClient.newBuilder().addNetworkInterceptor(AuthInterceptor(auth, baseUrl.toHttpUrl())).build()
        }

    override fun toString(): String = "ImmichClient(baseUrl=$baseUrl, auth=$auth)"

    internal companion object {
        internal fun normalizeBaseUrl(serverUrl: String): String {
            val trimmed = serverUrl.trim().trimEnd('/')
            require(trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                "serverUrl must start with http:// or https://"
            }
            return if (trimmed.endsWith("/api")) trimmed else "$trimmed/api"
        }
    }
}

/** How an [ImmichClient] authenticates. */
public sealed class ImmichAuth {
    /** An API key created under Account Settings > API Keys, sent as `x-api-key`. */
    public class ApiKey(internal val key: String) : ImmichAuth() {
        init {
            require(key.isNotBlank()) { "apiKey must not be blank" }
        }

        override fun toString(): String = "ApiKey(****)"
    }

    /** A session access token (for example from `authentication.login(...)`), sent as `Authorization: Bearer`. */
    public class AccessToken(internal val token: String) : ImmichAuth() {
        init {
            require(token.isNotBlank()) { "token must not be blank" }
        }

        override fun toString(): String = "AccessToken(****)"
    }
}

private class AuthInterceptor(private val auth: ImmichAuth, private val server: HttpUrl) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        if (url.scheme != server.scheme || url.host != server.host || url.port != server.port) {
            return chain.proceed(request)
        }
        val builder = request.newBuilder()
        when (auth) {
            is ImmichAuth.ApiKey ->
                if (request.header("x-api-key") == null) builder.header("x-api-key", auth.key)
            is ImmichAuth.AccessToken ->
                if (request.header("Authorization") == null) builder.header("Authorization", "Bearer ${auth.token}")
        }
        return chain.proceed(builder.build())
    }
}
