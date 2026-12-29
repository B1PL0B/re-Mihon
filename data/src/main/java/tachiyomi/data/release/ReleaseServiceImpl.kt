package tachiyomi.data.release

import android.os.Build
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.network.NetworkHelper
import eu.kanade.tachiyomi.network.await
import eu.kanade.tachiyomi.network.parseAs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.CacheControl
import okhttp3.Headers
import okhttp3.OkHttpClient
import tachiyomi.domain.release.interactor.GetApplicationRelease
import tachiyomi.domain.release.model.Release
import tachiyomi.domain.release.service.ReleaseService
import java.io.IOException

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class ReleaseServiceImpl(
    private val networkService: NetworkHelper,
    private val json: Json,
) : ReleaseService {

    @Volatile
    private var cachedRepo: String? = null

    @Volatile
    private var cachedEtag: String? = null

    @Volatile
    private var cachedRelease: GithubRelease? = null

    private val noRedirectClient: OkHttpClient by lazy {
        networkService.client.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    override suspend fun latest(arguments: GetApplicationRelease.Arguments): Release? {
        val release = withContext(Dispatchers.IO) {
            fetchViaRestApiOrFallback(arguments.repository)
        }

        val downloadLink = getDownloadLink(release = release, isFoss = arguments.isFoss) ?: return null

        return Release(
            version = release.version,
            info = release.info.substringBeforeLast("<!-->").replace(gitHubUsernameMentionRegex) { mention ->
                "[${mention.value}](https://github.com/${mention.value.substring(1)})"
            },
            releaseLink = release.releaseLink,
            downloadLink = downloadLink,
        )
    }

    /**
     * Tier 1: Query GitHub REST API with conditional ETag (`304 Not Modified` costs 0 quota).
     * Tier 2: On HTTP 403/429 (common on shared NAT/mobile IPs where the 60 req/hr quota is exhausted),
     *         fall back to GitHub's rate-limit-free web redirect + expanded_assets + releases.atom feed.
     */
    private suspend fun fetchViaRestApiOrFallback(repository: String): GithubRelease {
        val headersBuilder = Headers.Builder()
            .add("Accept", "application/vnd.github+json")
            .add("X-GitHub-Api-Version", "2022-11-28")

        val hasCachedForRepo = cachedRepo == repository && cachedRelease != null
        val etag = if (hasCachedForRepo) cachedEtag else null
        if (!etag.isNullOrBlank()) {
            headersBuilder.add("If-None-Match", etag)
        }

        val apiRequest = GET(
            url = "https://api.github.com/repos/$repository/releases/latest",
            headers = headersBuilder.build(),
            cache = CacheControl.FORCE_NETWORK,
        )

        val apiResult: GithubRelease? = try {
            val response = networkService.client.newCall(apiRequest).await()
            response.use { res ->
                when {
                    res.code == HTTP_NOT_MODIFIED && hasCachedForRepo -> cachedRelease
                    res.isSuccessful -> {
                        val parsed = with(json) { res.parseAs<GithubRelease>() }
                        cachedRepo = repository
                        cachedEtag = res.header("ETag")
                        cachedRelease = parsed
                        parsed
                    }
                    res.code == HTTP_FORBIDDEN || res.code == HTTP_TOO_MANY_REQUESTS -> null
                    else -> null
                }
            }
        } catch (_: IOException) {
            null
        }

        if (apiResult != null) return apiResult

        return fetchViaWebFallback(repository)
    }

    private suspend fun fetchViaWebFallback(repository: String): GithubRelease {
        val latestUrl = "https://github.com/$repository/releases/latest"
        val redirectResponse = noRedirectClient.newCall(
            GET(url = latestUrl, cache = CacheControl.FORCE_NETWORK),
        ).await()

        val tag = redirectResponse.use { res ->
            if (res.code !in 300..399) {
                throw IOException("Unable to check for updates (HTTP ${res.code}). Please try again later.")
            }
            val location = res.header("Location").orEmpty()
            val extractedTag = location.substringAfter("/releases/tag/", missingDelimiterValue = "")
                .substringBefore('?')
                .substringBefore('#')
                .trim()
            if (extractedTag.isEmpty()) {
                throw IOException("No published release found for $repository.")
            }
            extractedTag
        }

        val releaseLink = "https://github.com/$repository/releases/tag/$tag"
        val assetsUrl = "https://github.com/$repository/releases/expanded_assets/$tag"
        val assetsHtml = networkService.client.newCall(
            GET(url = assetsUrl, cache = CacheControl.FORCE_NETWORK),
        ).await().use { res ->
            if (!res.isSuccessful) {
                throw IOException("Unable to load release assets for $tag (HTTP ${res.code}).")
            }
            res.body.string()
        }

        val assets = apkHrefRegex.findAll(assetsHtml)
            .map { match ->
                val path = match.groupValues[1]
                val name = path.substringAfterLast('/')
                GitHubAsset(
                    name = name,
                    downloadLink = "https://github.com$path",
                )
            }
            .distinctBy { it.downloadLink }
            .toList()

        if (assets.isEmpty()) {
            throw IOException("Release $tag does not contain downloadable APK assets yet.")
        }

        val releaseNotes = fetchReleaseNotesFromAtom(repository, tag)
            ?: "Release **$tag** is available on GitHub."

        return GithubRelease(
            version = tag,
            info = releaseNotes,
            releaseLink = releaseLink,
            assets = assets,
        ).also { parsed ->
            cachedRepo = repository
            cachedRelease = parsed
        }
    }

    private suspend fun fetchReleaseNotesFromAtom(repository: String, tag: String): String? {
        return try {
            val atomUrl = "https://github.com/$repository/releases.atom"
            val xml = networkService.client.newCall(
                GET(url = atomUrl, cache = CacheControl.FORCE_NETWORK),
            ).await().use { res ->
                if (!res.isSuccessful) return null
                res.body.string()
            }

            val entries = atomEntryRegex.findAll(xml).map { it.value }.toList()
            val matchedEntry =
                entries.firstOrNull { "/releases/tag/$tag" in it } ?: entries.firstOrNull() ?: return null
            val rawHtml = atomContentRegex.find(matchedEntry)?.groupValues?.get(1) ?: return null
            htmlToMarkdown(decodeHtmlEntities(rawHtml)).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeHtmlEntities(input: String): String {
        return input
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace(numericEntityRegex) { match ->
                val code = match.groupValues[1].toIntOrNull()
                if (code != null && code in 1..0x10FFFF) {
                    String(Character.toChars(code))
                } else {
                    match.value
                }
            }
            .replace("&amp;", "&")
    }

    private fun htmlToMarkdown(html: String): String {
        return html
            .replace(svgBlockRegex, "")
            .replace(Regex("(?i)<br\\s*/?>"), "\n")
            .replace(Regex("(?i)<h[1-6][^>]*>"), "\n### ")
            .replace(Regex("(?i)</h[1-6]>"), "\n")
            .replace(Regex("(?i)<li[^>]*>"), "\n- ")
            .replace(Regex("(?i)</p>|</div>|</ul>|</ol>|</li>"), "\n")
            .replace(Regex("(?i)<strong[^>]*>|</strong>|<b[^>]*>|</b>"), "**")
            .replace(Regex("(?i)<code[^>]*>|</code>"), "`")
            .replace(htmlTagRegex, "")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun getDownloadLink(release: GithubRelease, isFoss: Boolean): String? {
        val map = release.assets.associate { asset ->
            BUILD_TYPES.find { "-$it" in asset.name } to asset.downloadLink
        }

        return if (!isFoss) {
            map[Build.SUPPORTED_ABIS[0]] ?: map[null]
        } else {
            map[FOSS]
        }
    }

    companion object {
        private const val FOSS = "foss"
        private const val HTTP_NOT_MODIFIED = 304
        private const val HTTP_FORBIDDEN = 403
        private const val HTTP_TOO_MANY_REQUESTS = 429

        private val BUILD_TYPES = listOf(FOSS, "arm64-v8a", "armeabi-v7a", "x86_64", "x86")

        private val apkHrefRegex = Regex("""href="(/[^"]+/releases/download/[^"]+\.apk)"""")
        private val atomEntryRegex = Regex("""(?s)<entry>.*?</entry>""")
        private val atomContentRegex = Regex("""(?s)<content[^>]*>(.*?)</content>""")
        private val svgBlockRegex = Regex("""(?is)<svg.*?</svg>""")
        private val htmlTagRegex = Regex("""<[^>]+>""")
        private val numericEntityRegex = Regex("""&#(\d+);""")

        /**
         * Regular expression that matches a mention to a valid GitHub username, like it's
         * done in GitHub Flavored Markdown. It follows these constraints:
         *
         * - Alphanumeric with single hyphens (no consecutive hyphens)
         * - Cannot begin or end with a hyphen
         * - Max length of 39 characters
         *
         * Reference: https://stackoverflow.com/a/30281147
         */
        private val gitHubUsernameMentionRegex = """\B@([a-z0-9](?:-(?=[a-z0-9])|[a-z0-9]){0,38}(?<=[a-z0-9]))"""
            .toRegex(RegexOption.IGNORE_CASE)
    }
}
