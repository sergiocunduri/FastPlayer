package com.sergiocunduri.fastplayer.feature.catalog.presentation.platforms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.Series
import com.sergiocunduri.fastplayer.domain.repository.CategoryRepository
import com.sergiocunduri.fastplayer.domain.repository.MovieRepository
import com.sergiocunduri.fastplayer.domain.repository.ProviderRepository
import com.sergiocunduri.fastplayer.domain.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class StreamingPlatform(
    val code: String,
    val displayName: String,
    private val matchers: List<Regex>,
) {
    PRIME_VIDEO(
        code = "PRM",
        displayName = "Prime Video",
        matchers = listOf(
            Regex("""\bprime\s*video\b""", RegexOption.IGNORE_CASE),
            Regex("""\bamazon\s*prime\b""", RegexOption.IGNORE_CASE),
            Regex("""\bamazon\b""", RegexOption.IGNORE_CASE),
            Regex("""\bamzn\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    DISNEY_PLUS(
        code = "D+",
        displayName = "Disney+",
        matchers = listOf(
            Regex("""\bdisney\s*\+""", RegexOption.IGNORE_CASE),
            Regex("""\bdisney\s*plus\b""", RegexOption.IGNORE_CASE),
            Regex("""\bdisney\b""", RegexOption.IGNORE_CASE),
            Regex("""\bstar\s*\+""", RegexOption.IGNORE_CASE),
            Regex("""\bstar\s*plus\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    NETFLIX(
        code = "NFX",
        displayName = "Netflix",
        matchers = listOf(
            Regex("""\bnetflix\b""", RegexOption.IGNORE_CASE),
            Regex("""\bnfx\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    APPLE_TV(
        code = "ATV",
        displayName = "Apple TV+",
        matchers = listOf(
            Regex("""\bapple\s*tv\+?""", RegexOption.IGNORE_CASE),
            Regex("""\bappletv\b""", RegexOption.IGNORE_CASE),
            Regex("""\bapple\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    PARAMOUNT_PLUS(
        code = "PMT",
        displayName = "Paramount+",
        matchers = listOf(
            Regex("""\bparamount\s*\+?""", RegexOption.IGNORE_CASE),
            Regex("""\bparamount\s*plus\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    HULU(
        code = "HLU",
        displayName = "Hulu",
        matchers = listOf(
            Regex("""\bhulu\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    MAX(
        code = "MAX",
        displayName = "Max",
        matchers = listOf(
            Regex("""\bhbo\s*max\b""", RegexOption.IGNORE_CASE),
            Regex("""\bhbomax\b""", RegexOption.IGNORE_CASE),
            Regex("""\bhbo\b""", RegexOption.IGNORE_CASE),
            Regex("""\bmax\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    PEACOCK(
        code = "PCK",
        displayName = "Peacock",
        matchers = listOf(
            Regex("""\bpeacock\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    CRUNCHYROLL(
        code = "CR",
        displayName = "Crunchyroll",
        matchers = listOf(
            Regex("""\bcrunchyroll\b""", RegexOption.IGNORE_CASE),
        ),
    ),
    VIX(
        code = "VIX",
        displayName = "ViX",
        matchers = listOf(
            Regex("""\bvix\+?""", RegexOption.IGNORE_CASE),
        ),
    );

    fun matches(text: String): Boolean = matchers.any { it.containsMatchIn(text) }
}

data class PlatformCatalogBucket(
    val platform: StreamingPlatform,
    val movies: List<Movie> = emptyList(),
    val series: List<Series> = emptyList(),
) {
    val totalCount: Int get() = movies.size + series.size
}

data class PlatformsUiState(
    val isLoading: Boolean = true,
    val hasProvider: Boolean = false,
    val buckets: List<PlatformCatalogBucket> = StreamingPlatform.entries.map { PlatformCatalogBucket(it) },
    val selectedPlatform: StreamingPlatform = StreamingPlatform.PRIME_VIDEO,
) {
    val selectedBucket: PlatformCatalogBucket
        get() = buckets.firstOrNull { it.platform == selectedPlatform }
            ?: PlatformCatalogBucket(selectedPlatform)
}

internal object PlatformCatalogClassifier {
    fun classify(
        movies: List<Movie>,
        series: List<Series>,
        movieCategoryNames: Map<Long, String>,
        seriesCategoryNames: Map<Long, String>,
    ): List<PlatformCatalogBucket> {
        val moviesByPlatform = StreamingPlatform.entries.associateWith { mutableListOf<Movie>() }
        val seriesByPlatform = StreamingPlatform.entries.associateWith { mutableListOf<Series>() }

        for (movie in movies) {
            if (movie.isAdult) continue
            val catName = movie.categoryName ?: movieCategoryNames[movie.categoryId].orEmpty()
            val platform = detectPlatform(catName, movie.name)
            if (platform != null) {
                moviesByPlatform.getValue(platform).add(movie)
            }
        }

        for (show in series) {
            if (show.isAdult) continue
            val catName = show.categoryName ?: seriesCategoryNames[show.categoryId].orEmpty()
            val platform = detectPlatform(catName, show.name)
            if (platform != null) {
                seriesByPlatform.getValue(platform).add(show)
            }
        }

        val rawBuckets = StreamingPlatform.entries.map { platform ->
            PlatformCatalogBucket(
                platform = platform,
                movies = moviesByPlatform.getValue(platform),
                series = seriesByPlatform.getValue(platform),
            )
        }
        // Keep populated platforms first (descending by total count), then empty platforms in canonical order
        return rawBuckets.sortedWith(
            compareByDescending<PlatformCatalogBucket> { it.totalCount > 0 }
                .thenByDescending { it.totalCount }
                .thenBy { it.platform.ordinal }
        )
    }

    private fun detectPlatform(categoryName: String, title: String): StreamingPlatform? {
        if (categoryName.isNotBlank()) {
            StreamingPlatform.entries.firstOrNull { it.matches(categoryName) }?.let { return it }
        }
        if (title.isNotBlank()) {
            StreamingPlatform.entries.firstOrNull { it.matches(title) }?.let { return it }
        }
        return null
    }
}

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class PlatformsViewModel @Inject constructor(
    private val providerRepository: ProviderRepository,
    private val movieRepository: MovieRepository,
    private val seriesRepository: SeriesRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlatformsUiState())
    val uiState: StateFlow<PlatformsUiState> = _uiState.asStateFlow()

    private var userSelectedPlatform = false

    init {
        viewModelScope.launch {
            providerRepository.getActiveProvider()
                .flatMapLatest { provider ->
                    if (provider == null) {
                        flowOf(null)
                    } else {
                        combine(
                            movieRepository.getMovies(provider.id),
                            seriesRepository.getSeries(provider.id),
                            categoryRepository.getCategories(provider.id),
                        ) { movies, series, categories ->
                            val movieCats = categories.filter { it.type == ContentType.MOVIE }.associate { it.id to it.name }
                            val seriesCats = categories.filter { it.type == ContentType.SERIES }.associate { it.id to it.name }
                            Triple(movies, series, movieCats to seriesCats)
                        }
                    }
                }
                .collect { payload ->
                    if (payload == null) {
                        _uiState.value = PlatformsUiState(isLoading = false, hasProvider = false)
                        return@collect
                    }
                    val (movies, series, categoryMaps) = payload
                    val buckets = withContext(Dispatchers.Default) {
                        PlatformCatalogClassifier.classify(
                            movies = movies,
                            series = series,
                            movieCategoryNames = categoryMaps.first,
                            seriesCategoryNames = categoryMaps.second,
                        )
                    }
                    val nextSelected = if (userSelectedPlatform) {
                        _uiState.value.selectedPlatform
                    } else {
                        buckets.firstOrNull { it.totalCount > 0 }?.platform ?: StreamingPlatform.PRIME_VIDEO
                    }
                    _uiState.value = PlatformsUiState(
                        isLoading = false,
                        hasProvider = true,
                        buckets = buckets,
                        selectedPlatform = nextSelected,
                    )
                }
        }
    }

    fun selectPlatform(platform: StreamingPlatform) {
        userSelectedPlatform = true
        _uiState.update { it.copy(selectedPlatform = platform) }
    }
}
