package com.sergiocunduri.fastplayer.data.trakt

import com.google.gson.annotations.SerializedName
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoritePage
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteType
import com.sergiocunduri.fastplayer.domain.trakt.TraktUserProfile
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingPage
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingType
import com.sergiocunduri.fastplayer.domain.trakt.TraktCustomListItemIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktCustomListItemType
import com.sergiocunduri.fastplayer.domain.trakt.TraktCustomListItemsPage
import com.sergiocunduri.fastplayer.domain.trakt.TraktCustomListsPageResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktDiscoveryCategory
import com.sergiocunduri.fastplayer.domain.trakt.TraktDiscoveryPage
import java.net.URI

class TraktConfig(
    clientId: String,
    redirectUri: String,
    clientSecret: String = "",
) {
    @Volatile
    var clientId: String = clientId
    @Volatile
    var redirectUri: String = redirectUri
    @Volatile
    var clientSecret: String = clientSecret

    val browserSignInSupported: Boolean
        get() = clientId.isNotBlank() && isValidHttpsRedirectUri(redirectUri)

    val configured: Boolean
        get() = clientId.isNotBlank() && (
            redirectUri.trim() == OOB_REDIRECT_URI || isValidHttpsRedirectUri(redirectUri)
        )

    companion object {
        const val OOB_REDIRECT_URI = "urn:ietf:wg:oauth:2.0:oob"

        private fun isValidHttpsRedirectUri(redirectUri: String): Boolean = runCatching {
            val uri = URI(redirectUri)
            uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.host != "localhost" &&
                uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null &&
                uri.port == -1 && !uri.path.isNullOrBlank()
        }.getOrDefault(false)
    }
}

// Deliberately avoid data-class toString() on credential-bearing types.
class TraktTokens(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("created_at") val createdAt: Long,
    @SerializedName("expires_in") val expiresIn: Long,
) {
    fun usable(now: Long): Boolean = accessToken.isNotBlank() && refreshToken.isNotBlank() &&
        expiresIn > 0 && createdAt > 0 && now < createdAt + expiresIn - 60
}

class TraktPendingLogin(
    @SerializedName("verifier") val verifier: String,
    @SerializedName("state") val state: String,
    @SerializedName("created_at") val createdAt: Long,
)
class TraktStoredSession(
    @SerializedName("tokens") val tokens: TraktTokens? = null,
    @SerializedName("pending") val pending: TraktPendingLogin? = null,
    @SerializedName("device") val device: TraktPendingDevice? = null,
)

class TraktPendingDevice(val code: TraktDeviceCode, val expiresAt: Long, val nextPollAt: Long, val interval: Long)

interface TraktTokenStore {
    fun read(): TraktStoredSession
    /** Replace the entire record atomically, including both rotating tokens. */
    fun write(session: TraktStoredSession)
}

class TraktApiException(val status: Int, val oauthError: String? = null, val retryAfterSeconds: Long? = null) :
    Exception("Trakt request failed (HTTP $status)")

class TraktDeviceCode(
    @SerializedName("device_code") val deviceCode: String,
    @SerializedName("user_code") val userCode: String,
    @SerializedName("verification_url") val verificationUrl: String,
    @SerializedName("expires_in") val expiresIn: Long,
    @SerializedName("interval") val interval: Long,
)

interface TraktApi {
    suspend fun deviceCode(): TraktDeviceCode = error("Device authorization unavailable")
    suspend fun deviceToken(code: String): TraktTokens = error("Device authorization unavailable")
    suspend fun exchange(code: String, verifier: String): TraktTokens
    suspend fun refresh(refreshToken: String): TraktTokens
    suspend fun username(accessToken: String): String
    suspend fun profile(accessToken: String): TraktUserProfile = TraktUserProfile(username(accessToken))
}

interface TraktPlaybackApi {
    /** False means metadata did not resolve unambiguously; no scrobble was submitted. */
    suspend fun scrobble(accessToken: String, event: com.sergiocunduri.fastplayer.domain.trakt.TraktScrobbleEvent): Boolean
}

interface TraktHistoryApi {
    suspend fun history(accessToken: String, page: Int): com.sergiocunduri.fastplayer.domain.trakt.TraktHistoryPage
    suspend fun upload(accessToken: String,
        events: List<com.sergiocunduri.fastplayer.domain.trakt.TraktHistoryUpload>): com.sergiocunduri.fastplayer.domain.trakt.TraktHistoryUploadResult
}

interface TraktWatchlistApi {
    suspend fun watchlist(accessToken: String, type: com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistType,
        page: Int): com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistPage
    /** A successful response means Trakt processed the request; transport failures are not retried. */
    suspend fun setWatchlisted(accessToken: String,
        identity: com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistIdentity, watchlisted: Boolean)
}

interface TraktFavoritesApi {
    suspend fun favorites(accessToken: String, type: TraktFavoriteType, page: Int): TraktFavoritePage =
        TraktFavoritePage(emptyList(), page, hasMore = false)
    /** A successful response means Trakt processed the favorite add/remove request. */
    suspend fun setFavorited(accessToken: String, identity: TraktFavoriteIdentity, favorited: Boolean)
}

interface TraktRatingsApi {
    suspend fun ratings(accessToken: String, type: TraktRatingType, page: Int): TraktRatingPage
    /** A successful response means Trakt accepted or replaced the user's rating. */
    suspend fun setRating(accessToken: String, identity: TraktRatingIdentity, rating: Int)
}

interface TraktCustomListsApi {
    suspend fun lists(accessToken: String): List<com.sergiocunduri.fastplayer.domain.trakt.TraktCustomList>
    suspend fun items(
        accessToken: String,
        listId: Long,
        type: TraktCustomListItemType,
        page: Int,
    ): TraktCustomListItemsPage
    suspend fun createList(accessToken: String, name: String, description: String?): com.sergiocunduri.fastplayer.domain.trakt.TraktCustomList
    suspend fun deleteList(accessToken: String, listId: Long)
    suspend fun reorderLists(accessToken: String, listIds: List<Long>)
    suspend fun reorderItems(accessToken: String, listId: Long, listItemIds: List<Long>)
    suspend fun setItem(accessToken: String, listId: Long, identity: TraktCustomListItemIdentity, included: Boolean)
}

interface TraktPlaybackProgressApi {
    suspend fun playbackProgress(accessToken: String): List<com.sergiocunduri.fastplayer.domain.trakt.TraktPlaybackProgressEntry>
    suspend fun deletePlayback(accessToken: String, playbackId: Long) {}
}

interface TraktDiscoveryApi {
    /** Public endpoint: only the Trakt Client ID header is required. */
    suspend fun discover(category: TraktDiscoveryCategory, page: Int): TraktDiscoveryPage
}
