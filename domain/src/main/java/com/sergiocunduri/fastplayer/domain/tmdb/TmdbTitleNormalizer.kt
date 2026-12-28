package com.sergiocunduri.fastplayer.domain.tmdb

data class NormalizedTmdbQuery(
    val title: String,
    val year: Int? = null,
)

/**
 * Normalizes noisy IPTV movie/series titles (stripping quality, audio, region tags and extracting
 * release years) so TMDB search produces accurate matches.
 */
object TmdbTitleNormalizer {

    private val COUNTRY_PREFIX_REGEX = Regex(
        """^\s*(?:[A-Z]{2,3}|LAT|ESP|ENG|USA|MX|AR|CO|CL|PE)\s*[:|\-–—]\s*""",
        RegexOption.IGNORE_CASE,
    )
    private val BRACKETED_TAG_REGEX = Regex("""[\[\{][^\]\}]*[\]\}]""")
    private val PAREN_YEAR_REGEX = Regex("""\((\b(?:19|20)\d{2}\b)\)""")
    private val TRAILING_YEAR_REGEX = Regex("""(?:^|\s)((?:19|20)\d{2})\s*$""")
    private val PAREN_NON_YEAR_REGEX = Regex("""\([^)]*\)""")
    private val SEASON_SUFFIX_REGEX = Regex(
        """\b(?:S\d{1,2}(?:E\d{1,3})?|Season\s*\d{1,2}|Temporada\s*\d{1,2}|Temp\.?\s*\d{1,2})\b""",
        RegexOption.IGNORE_CASE,
    )
    private val NOISE_TOKENS_REGEX = Regex(
        """\b(?:4K|UHD|FHD|HD|SD|2160p|1080p|720p|480p|HEVC|H\.?265|H\.?264|x265|x264|HDR10\+?|HDR|DV|Dolby\s*Vision|LAT|LATINO|CASTELLANO|ESP|ENG|VOSE|DUAL|SUB|SUBTITULADA|MULTI|WEB-?DL|WEBRip|BluRay|BDRip|BRRip|HDRip|DVDRip|CAM|HDCAM|TS|REMUX|AAC|AC3|DTS|ATMOS|EXTENDED|UNRATED|DIRECTORS?\s*CUT)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val SEPARATOR_CLEANUP_REGEX = Regex("""[._]+""")
    private val MULTI_SPACE_REGEX = Regex("""\s{2,}""")

    fun normalize(rawTitle: String): NormalizedTmdbQuery {
        var working = rawTitle.trim()
        if (working.isEmpty()) return NormalizedTmdbQuery(title = "")

        working = COUNTRY_PREFIX_REGEX.replace(working, "")
        working = BRACKETED_TAG_REGEX.replace(working, " ")

        var extractedYear: Int? = null
        val parenYearMatch = PAREN_YEAR_REGEX.findAll(working).lastOrNull()
        if (parenYearMatch != null) {
            extractedYear = parenYearMatch.groupValues[1].toIntOrNull()
            working = working.removeRange(parenYearMatch.range)
        }

        working = PAREN_NON_YEAR_REGEX.replace(working, " ")
        working = SEASON_SUFFIX_REGEX.replace(working, " ")
        working = NOISE_TOKENS_REGEX.replace(working, " ")
        working = SEPARATOR_CLEANUP_REGEX.replace(working, " ")
        working = MULTI_SPACE_REGEX.replace(working, " ").trim(' ', '-', '|', ':', '–', '—')

        if (extractedYear == null) {
            val trailingYear = TRAILING_YEAR_REGEX.find(working)
            if (trailingYear != null) {
                val candidate = trailingYear.groupValues[1].toIntOrNull()
                if (candidate != null && working.removeRange(trailingYear.range).trim().length >= 2) {
                    extractedYear = candidate
                    working = working.removeRange(trailingYear.range).trim(' ', '-', '|', ':', '–', '—')
                }
            }
        }

        val cleaned = MULTI_SPACE_REGEX.replace(working, " ").trim()
        return NormalizedTmdbQuery(
            title = cleaned.ifBlank { rawTitle.trim() },
            year = extractedYear,
        )
    }
}
