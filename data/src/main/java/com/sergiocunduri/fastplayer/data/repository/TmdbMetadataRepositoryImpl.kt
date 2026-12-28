package com.sergiocunduri.fastplayer.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sergiocunduri.fastplayer.data.local.dao.MovieDao
import com.sergiocunduri.fastplayer.data.local.dao.SeriesDao
import com.sergiocunduri.fastplayer.data.local.dao.TmdbMetadataCacheDao
import com.sergiocunduri.fastplayer.data.local.entity.TmdbMetadataCacheEntity
import com.sergiocunduri.fastplayer.data.remote.tmdb.TmdbApi
import com.sergiocunduri.fastplayer.data.remote.tmdb.TmdbEpisodeDto
import com.sergiocunduri.fastplayer.data.remote.tmdb.TmdbMovieDetailDto
import com.sergiocunduri.fastplayer.data.remote.tmdb.TmdbRateLimiter
import com.sergiocunduri.fastplayer.data.remote.tmdb.TmdbTvDetailDto
import com.sergiocunduri.fastplayer.domain.model.Episode
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.Series
import com.sergiocunduri.fastplayer.domain.repository.TmdbConnectionTestResult
import com.sergiocunduri.fastplayer.domain.repository.TmdbEnrichedMetadata
import com.sergiocunduri.fastplayer.domain.repository.TmdbMetadataRepository
import com.sergiocunduri.fastplayer.domain.settings.SettingsPreferences
import com.sergiocunduri.fastplayer.domain.tmdb.TmdbTitleNormalizer
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private const val TMDB_POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500"
private const val TMDB_BACKDROP_BASE_URL = "https://image.tmdb.org/t/p/w1280"
private const val MOVIE_CACHE_TTL_MS = 14L * 24 * 60 * 60 * 1_000L
private const val SERIES_CACHE_TTL_MS = 7L * 24 * 60 * 60 * 1_000L
private const val MISS_CACHE_TTL_MS = 3L * 24 * 60 * 60 * 1_000L

@Singleton
class TmdbMetadataRepositoryImpl @Inject constructor(
    private val tmdbApi: TmdbApi,
    private val rateLimiter: TmdbRateLimiter,
    private val cacheDao: TmdbMetadataCacheDao,
    private val movieDao: MovieDao,
    private val seriesDao: SeriesDao,
    private val settingsPreferences: SettingsPreferences,
    private val gson: Gson,
    @param:Named("defaultTmdbApiKey") private val defaultApiKey: String,
    @param:Named("allowBundledTmdbFallback") private val allowBundledFallback: Boolean = false,
) : TmdbMetadataRepository {

    private data class CachedEpisodeEntry(
        val episodeNumber: Int,
        val title: String?,
        val overview: String?,
        val stillUrl: String?,
        val airDate: String?,
        val runtimeMinutes: Int,
        val voteAverage: Float,
    )

    private val episodeListType = object : TypeToken<List<CachedEpisodeEntry>>() {}.type

    override suspend fun isConfigured(): Boolean = withContext(Dispatchers.IO) {
        resolveAuth() != null
    }

    override suspend fun testConnection(candidateKey: String?): TmdbConnectionTestResult =
        withContext(Dispatchers.IO) {
            val auth = resolveAuth(candidateKey) ?: return@withContext TmdbConnectionTestResult.MissingKey
            try {
                val response = rateLimiter.execute {
                    tmdbApi.getConfiguration(
                        apiKey = auth.apiKeyQuery,
                        bearerAuth = auth.bearerHeader,
                    )
                } ?: return@withContext TmdbConnectionTestResult.NetworkError(429)
                when {
                    response.isSuccessful -> TmdbConnectionTestResult.Success
                    response.code() == 401 || response.code() == 403 -> TmdbConnectionTestResult.InvalidKey
                    else -> TmdbConnectionTestResult.NetworkError(response.code())
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                TmdbConnectionTestResult.NetworkError()
            }
        }

    override suspend fun enrichMovie(movie: Movie): Movie = withContext(Dispatchers.IO) {
        try {
            val auth = resolveAuth() ?: return@withContext movie
            val language = resolveLanguage()
            val tmdbId = resolveMovieTmdbId(movie, auth, language) ?: return@withContext movie
            val cached = getOrFetchMovieDetail(tmdbId, auth, language) ?: return@withContext movie

            val enriched = movie.copy(
                tmdbId = tmdbId,
                posterUrl = movie.posterUrl?.takeIf { it.isNotBlank() } ?: cached.posterUrl,
                backdropUrl = movie.backdropUrl?.takeIf { it.isNotBlank() } ?: cached.backdropUrl,
                plot = cached.overview?.takeIf { it.isNotBlank() } ?: movie.plot,
                cast = cached.cast?.takeIf { it.isNotBlank() } ?: movie.cast,
                director = cached.director?.takeIf { it.isNotBlank() } ?: movie.director,
                genre = cached.genres?.takeIf { it.isNotBlank() } ?: movie.genre,
                releaseDate = cached.releaseDate?.takeIf { it.isNotBlank() } ?: movie.releaseDate,
                year = cached.year?.takeIf { it.isNotBlank() } ?: movie.year,
                durationSeconds = if (movie.durationSeconds > 0) movie.durationSeconds else cached.runtimeMinutes * 60,
                rating = if (cached.voteAverage in 0.1f..10f) cached.voteAverage else movie.rating,
            )

            if (movie.id > 0L) {
                runCatching {
                    movieDao.updateTmdbMetadata(
                        id = movie.id,
                        tmdbId = tmdbId,
                        posterUrl = enriched.posterUrl,
                        backdropUrl = enriched.backdropUrl,
                        plot = enriched.plot,
                        cast = enriched.cast,
                        director = enriched.director,
                        genre = enriched.genre,
                        releaseDate = enriched.releaseDate,
                        year = enriched.year,
                        durationSeconds = enriched.durationSeconds,
                        rating = enriched.rating,
                    )
                }
            }
            enriched
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            movie
        }
    }

    override suspend fun enrichSeries(series: Series): Series = withContext(Dispatchers.IO) {
        try {
            val auth = resolveAuth() ?: return@withContext series
            val language = resolveLanguage()
            val tmdbId = resolveSeriesTmdbId(series, auth, language) ?: return@withContext series
            val cached = getOrFetchTvDetail(tmdbId, auth, language) ?: return@withContext series

            val enriched = series.copy(
                tmdbId = tmdbId,
                posterUrl = series.posterUrl?.takeIf { it.isNotBlank() } ?: cached.posterUrl,
                backdropUrl = series.backdropUrl?.takeIf { it.isNotBlank() } ?: cached.backdropUrl,
                plot = cached.overview?.takeIf { it.isNotBlank() } ?: series.plot,
                cast = cached.cast?.takeIf { it.isNotBlank() } ?: series.cast,
                director = cached.director?.takeIf { it.isNotBlank() } ?: series.director,
                genre = cached.genres?.takeIf { it.isNotBlank() } ?: series.genre,
                releaseDate = cached.releaseDate?.takeIf { it.isNotBlank() } ?: series.releaseDate,
                rating = if (cached.voteAverage in 0.1f..10f) cached.voteAverage else series.rating,
            )

            if (series.id > 0L) {
                runCatching {
                    seriesDao.updateTmdbMetadata(
                        id = series.id,
                        tmdbId = tmdbId,
                        posterUrl = enriched.posterUrl,
                        backdropUrl = enriched.backdropUrl,
                        plot = enriched.plot,
                        cast = enriched.cast,
                        director = enriched.director,
                        genre = enriched.genre,
                        releaseDate = enriched.releaseDate,
                        rating = enriched.rating,
                    )
                }
            }
            enriched
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            series
        }
    }

    override suspend fun enrichSeasonEpisodes(
        seriesTmdbId: Long,
        seasonNumber: Int,
        episodes: List<Episode>,
    ): List<Episode> = withContext(Dispatchers.IO) {
        if (seriesTmdbId <= 0L || episodes.isEmpty()) return@withContext episodes
        try {
            val auth = resolveAuth() ?: return@withContext episodes
            val language = resolveLanguage()
            val seasonEpisodes = getOrFetchSeasonEpisodes(seriesTmdbId, seasonNumber, auth, language)
            if (seasonEpisodes.isEmpty()) return@withContext episodes
            val byNumber = seasonEpisodes.associateBy { it.episodeNumber }
            episodes.map { episode ->
                val match = byNumber[episode.episodeNumber] ?: return@map episode
                episode.copy(
                    title = match.title?.takeIf { it.isNotBlank() } ?: episode.title,
                    plot = match.overview?.takeIf { it.isNotBlank() } ?: episode.plot,
                    coverUrl = episode.coverUrl?.takeIf { it.isNotBlank() } ?: match.stillUrl,
                    releaseDate = match.airDate?.takeIf { it.isNotBlank() } ?: episode.releaseDate,
                    durationSeconds = if (episode.durationSeconds > 0) episode.durationSeconds else match.runtimeMinutes * 60,
                    rating = if (match.voteAverage in 0.1f..10f) match.voteAverage else episode.rating,
                )
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            episodes
        }
    }

    override suspend fun getMovieOverlayMetadata(movie: Movie): TmdbEnrichedMetadata? = withContext(Dispatchers.IO) {
        try {
            val language = resolveLanguage()
            val existingTmdbId = movie.tmdbId?.takeIf { it > 0L }
            if (existingTmdbId != null) {
                cacheDao.getByKey("movie:$existingTmdbId:$language")
                    ?.takeIf { it.expiresAt > System.currentTimeMillis() && it.tmdbId > 0L }
                    ?.let { return@withContext it.toEnrichedMetadata() }
            }
            val auth = resolveAuth() ?: return@withContext null
            val tmdbId = resolveMovieTmdbId(movie, auth, language) ?: return@withContext null
            getOrFetchMovieDetail(tmdbId, auth, language)?.toEnrichedMetadata()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun getEpisodeOverlayMetadata(
        seriesTmdbId: Long?,
        seriesName: String,
        seasonNumber: Int,
        episodeNumber: Int,
    ): TmdbEnrichedMetadata? = withContext(Dispatchers.IO) {
        try {
            val language = resolveLanguage()
            val auth = resolveAuth()
            val resolvedSeriesId = seriesTmdbId?.takeIf { it > 0L }
                ?: if (auth != null && seriesName.isNotBlank()) {
                    searchTvId(seriesName, auth, language)
                } else {
                    null
                }
                ?: return@withContext null

            val seriesCache = cacheDao.getByKey("tv:$resolvedSeriesId:$language")
                ?.takeIf { it.expiresAt > System.currentTimeMillis() && it.tmdbId > 0L }
                ?: if (auth != null) getOrFetchTvDetail(resolvedSeriesId, auth, language) else null

            val seasonEpisodes = if (seasonNumber >= 0) {
                val seasonCache = cacheDao.getByKey("tv_season:$resolvedSeriesId:$seasonNumber:$language")
                    ?.takeIf { it.expiresAt > System.currentTimeMillis() }
                if (seasonCache != null) {
                    parseCachedEpisodes(seasonCache.episodesJson)
                } else if (auth != null) {
                    getOrFetchSeasonEpisodes(resolvedSeriesId, seasonNumber, auth, language)
                } else {
                    emptyList()
                }
            } else {
                emptyList()
            }

            val ep = seasonEpisodes.firstOrNull { it.episodeNumber == episodeNumber }
            val base = seriesCache?.toEnrichedMetadata()
            if (base == null && ep == null) return@withContext null

            (base ?: TmdbEnrichedMetadata(tmdbId = resolvedSeriesId)).copy(
                episodeTitle = ep?.title,
                episodeOverview = ep?.overview,
                voteAverage = ep?.voteAverage?.takeIf { it > 0f } ?: base?.voteAverage ?: 0f,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun resolveMovieTmdbId(movie: Movie, auth: TmdbAuth, language: String): Long? {
        movie.tmdbId?.takeIf { it > 0L }?.let { return it }
        val normalized = TmdbTitleNormalizer.normalize(movie.name)
        if (normalized.title.isBlank()) return null
        val year = normalized.year ?: movie.year?.trim()?.take(4)?.toIntOrNull()
        val searchKey = "search:movie:${normalized.title.lowercase(Locale.ROOT)}:${year ?: 0}:$language"
        val now = System.currentTimeMillis()
        cacheDao.getByKey(searchKey)?.takeIf { it.expiresAt > now }?.let { cached ->
            return cached.tmdbId.takeIf { it > 0L }
        }
        val response = rateLimiter.execute {
            tmdbApi.searchMovie(
                query = normalized.title,
                year = year,
                language = language,
                apiKey = auth.apiKeyQuery,
                bearerAuth = auth.bearerHeader,
            )
        }
        val matchedId = response?.takeIf { it.isSuccessful }?.body()?.results?.firstOrNull()?.id
        cacheDao.upsert(
            TmdbMetadataCacheEntity(
                cacheKey = searchKey,
                mediaType = "search_movie",
                tmdbId = matchedId ?: 0L,
                language = language,
                updatedAt = now,
                expiresAt = now + if (matchedId != null) MOVIE_CACHE_TTL_MS else MISS_CACHE_TTL_MS,
            )
        )
        return matchedId
    }

    private suspend fun resolveSeriesTmdbId(series: Series, auth: TmdbAuth, language: String): Long? {
        series.tmdbId?.takeIf { it > 0L }?.let { return it }
        return searchTvId(series.name, auth, language)
    }

    private suspend fun searchTvId(rawTitle: String, auth: TmdbAuth, language: String): Long? {
        val normalized = TmdbTitleNormalizer.normalize(rawTitle)
        if (normalized.title.isBlank()) return null
        val searchKey = "search:tv:${normalized.title.lowercase(Locale.ROOT)}:${normalized.year ?: 0}:$language"
        val now = System.currentTimeMillis()
        cacheDao.getByKey(searchKey)?.takeIf { it.expiresAt > now }?.let { cached ->
            return cached.tmdbId.takeIf { it > 0L }
        }
        val response = rateLimiter.execute {
            tmdbApi.searchTv(
                query = normalized.title,
                firstAirDateYear = normalized.year,
                language = language,
                apiKey = auth.apiKeyQuery,
                bearerAuth = auth.bearerHeader,
            )
        }
        val matchedId = response?.takeIf { it.isSuccessful }?.body()?.results?.firstOrNull()?.id
        cacheDao.upsert(
            TmdbMetadataCacheEntity(
                cacheKey = searchKey,
                mediaType = "search_tv",
                tmdbId = matchedId ?: 0L,
                language = language,
                updatedAt = now,
                expiresAt = now + if (matchedId != null) SERIES_CACHE_TTL_MS else MISS_CACHE_TTL_MS,
            )
        )
        return matchedId
    }

    private suspend fun getOrFetchMovieDetail(
        tmdbId: Long,
        auth: TmdbAuth,
        language: String,
    ): TmdbMetadataCacheEntity? {
        val cacheKey = "movie:$tmdbId:$language"
        val now = System.currentTimeMillis()
        cacheDao.getByKey(cacheKey)?.takeIf { it.expiresAt > now }?.let { return it }

        val response = rateLimiter.execute {
            tmdbApi.getMovieDetails(
                movieId = tmdbId,
                language = language,
                apiKey = auth.apiKeyQuery,
                bearerAuth = auth.bearerHeader,
            )
        } ?: return null
        if (!response.isSuccessful) return null
        val dto = response.body() ?: return null
        val entity = dto.toCacheEntity(cacheKey, language, now)
        cacheDao.upsert(entity)
        return entity
    }

    private suspend fun getOrFetchTvDetail(
        tmdbId: Long,
        auth: TmdbAuth,
        language: String,
    ): TmdbMetadataCacheEntity? {
        val cacheKey = "tv:$tmdbId:$language"
        val now = System.currentTimeMillis()
        cacheDao.getByKey(cacheKey)?.takeIf { it.expiresAt > now }?.let { return it }

        val response = rateLimiter.execute {
            tmdbApi.getTvDetails(
                tvId = tmdbId,
                language = language,
                apiKey = auth.apiKeyQuery,
                bearerAuth = auth.bearerHeader,
            )
        } ?: return null
        if (!response.isSuccessful) return null
        val dto = response.body() ?: return null
        val entity = dto.toCacheEntity(cacheKey, language, now)
        cacheDao.upsert(entity)
        return entity
    }

    private suspend fun getOrFetchSeasonEpisodes(
        tmdbId: Long,
        seasonNumber: Int,
        auth: TmdbAuth,
        language: String,
    ): List<CachedEpisodeEntry> {
        val cacheKey = "tv_season:$tmdbId:$seasonNumber:$language"
        val now = System.currentTimeMillis()
        cacheDao.getByKey(cacheKey)?.takeIf { it.expiresAt > now }?.let { cached ->
            return parseCachedEpisodes(cached.episodesJson)
        }
        val response = rateLimiter.execute {
            tmdbApi.getTvSeason(
                tvId = tmdbId,
                seasonNumber = seasonNumber,
                language = language,
                apiKey = auth.apiKeyQuery,
                bearerAuth = auth.bearerHeader,
            )
        } ?: return emptyList()
        if (!response.isSuccessful) return emptyList()
        val dto = response.body() ?: return emptyList()
        val entries = dto.episodes.map { it.toCachedEntry() }
        cacheDao.upsert(
            TmdbMetadataCacheEntity(
                cacheKey = cacheKey,
                mediaType = "tv_season",
                tmdbId = tmdbId,
                seasonNumber = seasonNumber,
                language = language,
                title = dto.name,
                posterUrl = dto.posterPath?.let { TMDB_POSTER_BASE_URL + it },
                releaseDate = dto.airDate,
                episodesJson = gson.toJson(entries),
                updatedAt = now,
                expiresAt = now + MOVIE_CACHE_TTL_MS,
            )
        )
        return entries
    }

    private fun parseCachedEpisodes(json: String?): List<CachedEpisodeEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching { gson.fromJson<List<CachedEpisodeEntry>>(json, episodeListType) }
            .getOrDefault(emptyList())
    }

    private fun TmdbMovieDetailDto.toCacheEntity(
        cacheKey: String,
        language: String,
        now: Long,
    ): TmdbMetadataCacheEntity = TmdbMetadataCacheEntity(
        cacheKey = cacheKey,
        mediaType = "movie",
        tmdbId = id,
        language = language,
        title = title,
        originalTitle = originalTitle,
        overview = overview,
        posterUrl = posterPath?.let { TMDB_POSTER_BASE_URL + it },
        backdropUrl = backdropPath?.let { TMDB_BACKDROP_BASE_URL + it },
        voteAverage = voteAverage.coerceIn(0f, 10f),
        releaseDate = releaseDate,
        year = releaseDate?.take(4)?.takeIf { it.length == 4 },
        runtimeMinutes = (runtime ?: 0).coerceAtLeast(0),
        genres = genres.joinToString(", ") { it.name }.takeIf { it.isNotBlank() },
        cast = credits?.cast?.sortedBy { it.order }?.take(8)?.joinToString(", ") { it.name }?.takeIf { it.isNotBlank() },
        director = credits?.crew?.firstOrNull { it.job.equals("Director", ignoreCase = true) }?.name,
        updatedAt = now,
        expiresAt = now + MOVIE_CACHE_TTL_MS,
    )

    private fun TmdbTvDetailDto.toCacheEntity(
        cacheKey: String,
        language: String,
        now: Long,
    ): TmdbMetadataCacheEntity = TmdbMetadataCacheEntity(
        cacheKey = cacheKey,
        mediaType = "tv",
        tmdbId = id,
        language = language,
        title = name,
        originalTitle = originalName,
        overview = overview,
        posterUrl = posterPath?.let { TMDB_POSTER_BASE_URL + it },
        backdropUrl = backdropPath?.let { TMDB_BACKDROP_BASE_URL + it },
        voteAverage = voteAverage.coerceIn(0f, 10f),
        releaseDate = firstAirDate,
        year = firstAirDate?.take(4)?.takeIf { it.length == 4 },
        runtimeMinutes = episodeRunTime.firstOrNull()?.coerceAtLeast(0) ?: 0,
        genres = genres.joinToString(", ") { it.name }.takeIf { it.isNotBlank() },
        cast = credits?.cast?.sortedBy { it.order }?.take(8)?.joinToString(", ") { it.name }?.takeIf { it.isNotBlank() },
        director = credits?.crew?.firstOrNull { it.job.equals("Director", ignoreCase = true) }?.name,
        updatedAt = now,
        expiresAt = now + SERIES_CACHE_TTL_MS,
    )

    private fun TmdbEpisodeDto.toCachedEntry(): CachedEpisodeEntry = CachedEpisodeEntry(
        episodeNumber = episodeNumber,
        title = name,
        overview = overview,
        stillUrl = stillPath?.let { TMDB_POSTER_BASE_URL + it },
        airDate = airDate,
        runtimeMinutes = (runtime ?: 0).coerceAtLeast(0),
        voteAverage = voteAverage.coerceIn(0f, 10f),
    )

    private fun TmdbMetadataCacheEntity.toEnrichedMetadata(): TmdbEnrichedMetadata = TmdbEnrichedMetadata(
        tmdbId = tmdbId,
        title = title,
        overview = overview,
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        voteAverage = voteAverage,
        releaseDate = releaseDate,
        year = year,
        runtimeMinutes = runtimeMinutes,
        genres = genres,
        cast = cast,
        director = director,
    )

    private data class TmdbAuth(
        val apiKeyQuery: String? = null,
        val bearerHeader: String? = null,
    )

    private suspend fun resolveAuth(overrideKey: String? = null): TmdbAuth? {
        val effective = if (overrideKey != null) {
            overrideKey.trim()
        } else {
            val userKey = settingsPreferences.tmdbCustomApiKey.first().trim()
            if (userKey.isNotEmpty()) {
                userKey
            } else if (allowBundledFallback) {
                defaultApiKey.trim()
            } else {
                ""
            }
        }
        if (effective.isBlank()) return null
        return if (effective.startsWith("eyJ") || effective.length > 40) {
            TmdbAuth(bearerHeader = "Bearer $effective")
        } else {
            TmdbAuth(apiKeyQuery = effective)
        }
    }

    private suspend fun resolveLanguage(): String =
        settingsPreferences.tmdbLanguage.first().trim().ifBlank { "es-ES" }
}
