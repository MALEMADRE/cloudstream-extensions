package com.trmedya.fullhdfilmizlesene

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.nodes.Element
import java.net.URLEncoder

class FullHDFilmIzleseneProvider : MainAPI() {
    override var mainUrl = "https://www.fullhdfilmizlesene.now"
    override var name = "FullHDFilmIzlesene"
    override val hasMainPage = true
    override var lang = "tr"
    override val hasQuickSearch = false
    override val supportedTypes = setOf(TvType.Movie)

    override val mainPage = mainPageOf(
        "$mainUrl/en-cok-izlenen-filmler-izle-hd/" to "En Cok Izlenenler",
        "$mainUrl/filmizle/turkce-dublaj-filmler-izle/" to "Turkce Dublaj",
        "$mainUrl/filmizle/turkce-altyazili-filmler-izle/" to "Turkce Altyazili",
        "$mainUrl/filmizle/aksiyon-filmleri-hd-izle/" to "Aksiyon",
        "$mainUrl/filmizle/bilim-kurgu-filmleri-izle-1/" to "Bilim Kurgu",
        "$mainUrl/filmizle/imdb-puani-yuksek-filmler-izle/" to "IMDB Yuksek"
    )

    private fun buildPageUrl(base: String, page: Int): String {
        return when {
            page <= 1 && base.endsWith("/page/") -> base.removeSuffix("page/")
            base.endsWith("/page/") -> "$base$page/"
            base.endsWith("?page=") -> "$base$page"
            page <= 1 -> base
            base.contains("?") -> "$base&page=$page"
            else -> "${base.trimEnd('/')}/page/$page/"
        }
    }

    private fun Element.toSearchResult(): SearchResponse? {
        val anchor = if (this.tagName() == "a") this else this.selectFirst("a[href]") ?: return null
        val href = fixUrlNull(anchor.attr("href")) ?: return null
        val rawTitle = this.selectFirst("span.film-title, h2, h3, a.tt, a[title]")?.text()?.trim()
            ?: anchor.attr("title").trim().ifBlank { anchor.text().trim() }
        if (rawTitle.isBlank()) return null

        val img = this.selectFirst("img")
        val poster = fixUrlNull(
            img?.attr("data-src")?.ifBlank { img.attr("data-lazy-src") }?.ifBlank { img.attr("src") }
        )

        val isSeries = href.contains("/dizi/", ignoreCase = true) ||
            href.contains("sezon", ignoreCase = true) ||
            href.contains("bolum", ignoreCase = true) ||
            (supportedTypes.size == 1 && supportedTypes.contains(TvType.TvSeries))

        return if (isSeries) {
            newTvSeriesSearchResponse(rawTitle, href, TvType.TvSeries) {
                this.posterUrl = poster
            }
        } else {
            newMovieSearchResponse(rawTitle, href, TvType.Movie) {
                this.posterUrl = poster
            }
        }
    }

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val targetUrl = buildPageUrl(request.data, page)
        val doc = app.get(targetUrl, referer = "$mainUrl/").document
        val items = doc.select("li.film, div.film-box, article.film, div.poster")
            .mapNotNull { it.toSearchResult() }
            .distinctBy { it.url }
        return newHomePageResponse(request.name, items, hasNext = items.isNotEmpty())
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val searchUrl = "$mainUrl/arama/$encoded"
        val doc = app.get(searchUrl, referer = "$mainUrl/").document
        return doc.select("li.film, div.film-box, article.film, div.poster")
            .mapNotNull { it.toSearchResult() }
            .distinctBy { it.url }
    }

    override suspend fun load(url: String): LoadResponse? {
        val doc = app.get(url, referer = "$mainUrl/").document
        val title = doc.selectFirst("h1, .title h1, .film-title, .series-title")?.text()?.trim()
            ?: doc.selectFirst("meta[property=og:title]")?.attr("content")?.trim()
            ?: return null

        val poster = fixUrlNull(
            doc.selectFirst("meta[property=og:image]")?.attr("content")
                ?: doc.selectFirst(".poster img, .series-poster img, .film-poster img")?.let {
                    it.attr("data-src").ifBlank { it.attr("src") }
                }
        )

        val plot = doc.selectFirst(".story, .plot, .description, .synopsis, .film-info p, meta[property=og:description]")?.let {
            if (it.tagName() == "meta") it.attr("content") else it.text()
        }?.trim()

        val year = Regex("""\b(19\d{2}|20\d{2})\b""")
            .find(doc.select(".year, .date, .info, .meta").text())
            ?.groupValues?.getOrNull(1)?.toIntOrNull()

        val tags = doc.select(".genres a, .category a, .tur a, a[rel=category tag]")
            .map { it.text().trim() }
            .filter { it.isNotBlank() }
            .distinct()

        val episodeElements = doc.select("div.parts a, ul.episodes a")
            .filter { el ->
                val href = el.attr("href")
                href.isNotBlank() && !href.startsWith("#") && !href.startsWith("javascript")
            }
            .distinctBy { it.attr("href") }

        val isSeries = episodeElements.isNotEmpty() ||
            url.contains("/dizi/", ignoreCase = true) ||
            (supportedTypes.size == 1 && supportedTypes.contains(TvType.TvSeries))

        return if (isSeries && episodeElements.isNotEmpty()) {
            val episodes = episodeElements.mapIndexedNotNull { index, el ->
                val epUrl = fixUrlNull(el.attr("href")) ?: return@mapIndexedNotNull null
                val epText = el.text().trim().ifBlank { el.attr("title").trim() }
                val seasonNum = Regex("""(\d+)\s*\.?\s*sezon""", RegexOption.IGNORE_CASE)
                    .find(epText + " " + epUrl)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
                val epNum = Regex("""(\d+)\s*\.?\s*b[oö]l[uü]m""", RegexOption.IGNORE_CASE)
                    .find(epText + " " + epUrl)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: (index + 1)

                newEpisode(epUrl) {
                    this.name = epText.ifBlank { "$seasonNum. Sezon $epNum. Bolum" }
                    this.season = seasonNum
                    this.episode = epNum
                }
            }

            newTvSeriesLoadResponse(title, url, TvType.TvSeries, episodes) {
                this.posterUrl = poster
                this.plot = plot
                this.year = year
                this.tags = tags
            }
        } else {
            newMovieLoadResponse(title, url, TvType.Movie, url) {
                this.posterUrl = poster
                this.plot = plot
                this.year = year
                this.tags = tags
            }
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        return extractFromPageOrIframe(data, "$mainUrl/", subtitleCallback, callback)
    }

    private suspend fun extractFromPageOrIframe(
        pageUrl: String,
        referer: String,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        var found = false
        val doc = app.get(pageUrl, referer = referer).document

        // 1. Sayfadaki iframe ve alternatif player kaynaklarini topla
        val iframes = doc.select("iframe[src], iframe[data-src], iframe[data-lazy-src], [data-iframe], [data-embed]")
            .mapNotNull { el ->
                val raw = el.attr("src")
                    .ifBlank { el.attr("data-src") }
                    .ifBlank { el.attr("data-lazy-src") }
                    .ifBlank { el.attr("data-iframe") }
                    .ifBlank { el.attr("data-embed") }
                fixUrlNull(raw)
            }
            .filter {
                !it.contains("google") &&
                    !it.contains("facebook") &&
                    !it.contains("disqus") &&
                    !it.contains("youtube.com/embed")
            }
            .distinct()

        for (iframeUrl in iframes) {
            if (loadExtractor(iframeUrl, referer, subtitleCallback, callback)) {
                found = true
            } else {
                val iframeHtml = runCatching { app.get(iframeUrl, referer = pageUrl).text }.getOrNull() ?: continue
                if (extractDirectStreams(iframeHtml, iframeUrl, callback)) {
                    found = true
                }
                extractSubtitles(iframeHtml, subtitleCallback)
            }
        }

        // 2. Sayfa HTML'inde dogrudan m3u8 / mp4 ara
        val pageHtml = doc.html()
        if (extractDirectStreams(pageHtml, pageUrl, callback)) {
            found = true
        }

        // 3. Harici altyazi (.vtt / .srt) ara
        extractSubtitles(pageHtml, subtitleCallback)

        return found
    }

    private fun extractSubtitles(
        html: String,
        subtitleCallback: (SubtitleFile) -> Unit
    ) {
        Regex("""(https?://[^"'\s\\]+\.(?:vtt|srt))""")
            .findAll(html)
            .map { it.groupValues[1].replace("\\/", "/") }
            .distinct()
            .forEach { subUrl ->
                subtitleCallback.invoke(SubtitleFile("Turkce", subUrl))
            }
    }

    private suspend fun extractDirectStreams(
        html: String,
        referer: String,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        var found = false
        val m3u8Regex = Regex("""(https?://[^"'\s\\]+\.m3u8[^"'\s\\]*)""")
        m3u8Regex.findAll(html).map { it.groupValues[1].replace("\\/", "/") }.distinct().forEach { m3u8Url ->
            M3u8Helper.generateM3u8(this.name, m3u8Url, referer).forEach(callback)
            found = true
        }

        val mp4Regex = Regex("""(https?://[^"'\s\\]+\.mp4[^"'\s\\]*)""")
        mp4Regex.findAll(html).map { it.groupValues[1].replace("\\/", "/") }.distinct().forEach { mp4Url ->
            callback.invoke(
                newExtractorLink(
                    source = this.name,
                    name = "${this.name} MP4",
                    url = mp4Url
                ) {
                    this.referer = referer
                    this.quality = Qualities.Unknown.value
                }
            )
            found = true
        }
        return found
    }

}
