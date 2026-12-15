package com.koledev.aircob.data

import android.content.Context
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Keyless publisher RSS aggregation plus Wikimedia search. Only publisher metadata is stored. */
data class DiscoveryArticle(
    val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val source: String,
    val category: String,
    val publishedAt: Long,
    val imageUrl: String? = null
)

data class WikipediaHit(val title: String, val snippet: String, val url: String)

data class FeedSource(val name: String, val category: String, val url: String)

object DiscoveryCategories {
    val all = listOf("For You", "Politics", "Culture", "Business", "Sports", "Science", "World", "Nigeria", "Technology", "Entertainment", "Lifestyle", "Retail", "Marketing", "Shopping", "Gaming")
}

class DiscoveryRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("aircob_discoveries_v1", Context.MODE_PRIVATE)

    // Publisher-provided feeds; no aggregator API key is embedded in the client.
    private val feeds = listOf(
        FeedSource("Punch", "Nigeria", "https://rss.punchng.com/v1/category/latest_news"),
        FeedSource("Premium Times", "Nigeria", "https://www.premiumtimesng.com/feed"),
        FeedSource("Channels Television", "Nigeria", "https://www.channelstv.com/feed/"),
        FeedSource("BusinessDay Nigeria", "Business", "https://businessday.ng/feed/"),
        FeedSource("Nairametrics", "Business", "https://nairametrics.com/feed/"),
        FeedSource("TechCabal", "Technology", "https://techcabal.com/feed/"),
        FeedSource("BBC World", "World", "https://feeds.bbci.co.uk/news/world/rss.xml"),
        FeedSource("BBC Politics", "Politics", "https://feeds.bbci.co.uk/news/politics/rss.xml"),
        FeedSource("The Guardian Politics", "Politics", "https://www.theguardian.com/politics/rss"),
        FeedSource("The Guardian Culture", "Culture", "https://www.theguardian.com/culture/rss"),
        FeedSource("The Guardian Lifestyle", "Lifestyle", "https://www.theguardian.com/lifeandstyle/rss"),
        FeedSource("Al Jazeera", "World", "https://www.aljazeera.com/xml/rss/all.xml"),
        FeedSource("The Guardian", "World", "https://www.theguardian.com/world/rss"),
        FeedSource("BBC Business", "Business", "https://feeds.bbci.co.uk/news/business/rss.xml"),
        FeedSource("Retail Dive", "Retail", "https://www.retaildive.com/feeds/news/"),
        FeedSource("Engadget", "Shopping", "https://www.engadget.com/rss.xml"),
        FeedSource("Marketing Dive", "Marketing", "https://www.marketingdive.com/feeds/news/"),
        FeedSource("TechCrunch", "Technology", "https://techcrunch.com/feed/"),
        FeedSource("The Verge", "Technology", "https://www.theverge.com/rss/index.xml"),
        FeedSource("BBC Technology", "Technology", "https://feeds.bbci.co.uk/news/technology/rss.xml"),
        FeedSource("NASA Science", "Science", "https://science.nasa.gov/feed/apod-basic/"),
        FeedSource("BBC Sport", "Sports", "https://feeds.bbci.co.uk/sport/rss.xml"),
        FeedSource("Polygon", "Gaming", "https://www.polygon.com/rss/index.xml"),
        FeedSource("IGN", "Gaming", "https://feeds.feedburner.com/ign/all"),
        FeedSource("Variety", "Entertainment", "https://variety.com/feed/"),
        FeedSource("BellaNaija", "Entertainment", "https://www.bellanaija.com/feed/")
    )

    suspend fun refresh(force: Boolean = false): List<DiscoveryArticle> = withContext(Dispatchers.IO) {
        val cachedAt = prefs.getLong(KEY_CACHE_TIME, 0L)
        if (!force && System.currentTimeMillis() - cachedAt < CACHE_TTL && prefs.contains(KEY_ARTICLES)) {
            return@withContext decodeArticles(prefs.getString(KEY_ARTICLES, "[]").orEmpty())
        }
        val merged = coroutineScope {
            val networkGate = Semaphore(4)
            feeds.map { feed -> async {
                networkGate.withPermit {
                    withContext(Dispatchers.IO) { runCatching { parseFeed(feed) }.getOrDefault(emptyList()) }
                }
            } }.awaitAll().flatten().toMutableList()
        }
        val result = merged.distinctBy { it.url.ifBlank { it.id } }
            .sortedByDescending { it.publishedAt }
            .take(180)
        if (result.isNotEmpty()) {
            prefs.edit().putString(KEY_ARTICLES, encodeArticles(result)).putLong(KEY_CACHE_TIME, System.currentTimeMillis()).apply()
            result
        } else {
            decodeArticles(prefs.getString(KEY_ARTICLES, "[]").orEmpty())
        }
    }

    suspend fun searchWikipedia(query: String): List<WikipediaHit> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val endpoint = "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&format=json&utf8=1&srlimit=10"
        val json = JSONObject(readUrl(endpoint))
        val results = json.optJSONObject("query")?.optJSONArray("search") ?: JSONArray()
        buildList {
            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val title = item.optString("title")
                if (title.isBlank()) continue
                val snippet = item.optString("snippet").replace(Regex("<[^>]*>"), " ").replace("&quot;", "\"").replace("&#039;", "'").replace("&amp;", "&").replace(Regex("\\s+"), " ").trim()
                add(WikipediaHit(title, snippet, "https://en.wikipedia.org/wiki/${title.replace(' ', '_')}"))
            }
        }
    }

    fun saved(): List<DiscoveryArticle> = decodeArticles(prefs.getString(KEY_SAVED_ARTICLES, "[]").orEmpty())

    fun isSaved(articleId: String): Boolean = saved().any { it.id == articleId }

    fun toggleSaved(article: DiscoveryArticle): Boolean {
        val items = saved().toMutableList()
        val existing = items.indexOfFirst { it.id == article.id }
        val nowSaved = if (existing >= 0) { items.removeAt(existing); false } else { items.add(0, article); true }
        prefs.edit().putString(KEY_SAVED_ARTICLES, encodeArticles(items.take(500))).apply()
        return nowSaved
    }

    private fun parseFeed(feed: FeedSource): List<DiscoveryArticle> {
        val connection = URL(feed.url).openConnection() as HttpURLConnection
        connection.connectTimeout = 9000
        connection.readTimeout = 11000
        connection.setRequestProperty("User-Agent", "Aircob/1.0 (Android; appId=com.koledev.aircob)")
        connection.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*")
        try {
            connection.connect()
            if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")
            val parser = Xml.newPullParser().apply { setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true); setInput(BufferedInputStream(connection.inputStream), null) }
            val articles = mutableListOf<DiscoveryArticle>()
            var insideItem = false
            var title = ""; var link = ""; var description = ""; var date = ""; var image: String? = null
            var depth = 0
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT && articles.size < 35) {
                when (event) {
                    XmlPullParser.START_TAG -> {
                        val tag = parser.name.lowercase(Locale.ROOT)
                        if (tag == "item" || tag == "entry") {
                            insideItem = true; depth = parser.depth
                            title = ""; link = ""; description = ""; date = ""; image = null
                        } else if (insideItem) {
                            when (tag) {
                                "title" -> title = parser.nextText().trim()
                                "link" -> {
                                    val href = parser.getAttributeValue(null, "href")
                                    link = (href ?: parser.nextText()).trim()
                                }
                                "description", "summary", "content:encoded", "encoded" -> description = parser.nextText().trim()
                                "pubdate", "published", "updated", "dc:date" -> date = parser.nextText().trim()
                                "thumbnail", "content", "enclosure" -> {
                                    image = parser.getAttributeValue("http://search.yahoo.com/mrss/", "url")
                                        ?: parser.getAttributeValue(null, "url")
                                        ?: parser.getAttributeValue(null, "href")
                                        ?: image
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> if (insideItem && parser.depth == depth && (parser.name.equals("item", true) || parser.name.equals("entry", true))) {
                        val cleanTitle = cleanText(title)
                        if (cleanTitle.isNotBlank() && link.startsWith("http")) {
                            val published = parseDate(date)
                            val cleanSummary = cleanText(description).take(1800)
                            val embeddedImage = Regex("""(?i)<img[^>]+src=[\"']([^\"']+)[\"']""")
                                .find(description)?.groupValues?.getOrNull(1)
                            val imageUrl = (image ?: embeddedImage)?.let { candidate ->
                                candidate.replace("&amp;", "&").takeIf { it.startsWith("https://") || it.startsWith("http://") }
                            }
                            val stableId = link.hashCode().toString()
                            articles += DiscoveryArticle(stableId, cleanTitle, cleanSummary, link, feed.name, feed.category, published, imageUrl)
                        }
                        insideItem = false
                    }
                }
                event = parser.next()
            }
            return articles
        } finally { connection.disconnect() }
    }

    private fun readUrl(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 9000; connection.readTimeout = 11000
        connection.setRequestProperty("User-Agent", "Aircob/1.0 (Android; appId=com.koledev.aircob; Wikipedia lookup)")
        return try {
            val status = connection.responseCode
            if (status == 429 || status == 503) {
                val retrySeconds = connection.getHeaderField("Retry-After")?.toLongOrNull()?.coerceIn(1L, 30L) ?: 5L
                Thread.sleep(retrySeconds * 1000L)
                error("Wikipedia requested a retry delay ($retrySeconds seconds)")
            }
            if (status !in 200..299) error("Wikipedia HTTP $status")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally { connection.disconnect() }
    }

    private fun cleanText(value: String): String = value.replace(Regex("<[^>]*>"), " ")
        .replace("&amp;", "&").replace("&nbsp;", " ").replace("&#8217;", "’").replace("&#8211;", "–")
        .replace(Regex("\\s+"), " ").trim()

    private fun parseDate(raw: String): Long {
        if (raw.isBlank()) return 0L
        val patterns = listOf("EEE, dd MMM yyyy HH:mm:ss Z", "EEE, d MMM yyyy HH:mm:ss Z", "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mm:ss'Z'")
        for (pattern in patterns) runCatching {
            val formatter = SimpleDateFormat(pattern, Locale.US)
            if (pattern.endsWith("'Z'")) formatter.timeZone = TimeZone.getTimeZone("UTC")
            return formatter.parse(raw)?.time ?: 0L
        }
        return 0L
    }

    private fun encodeArticles(items: List<DiscoveryArticle>): String = JSONArray().apply {
        items.forEach { a -> put(JSONObject().apply {
            put("id", a.id); put("title", a.title); put("summary", a.summary); put("url", a.url)
            put("source", a.source); put("category", a.category); put("publishedAt", a.publishedAt); put("imageUrl", a.imageUrl ?: JSONObject.NULL)
        }) }
    }.toString()

    private fun decodeArticles(raw: String): List<DiscoveryArticle> = runCatching {
        val array = JSONArray(raw)
        buildList { for (i in 0 until array.length()) {
            val a = array.getJSONObject(i)
            add(DiscoveryArticle(a.optString("id"), a.optString("title"), a.optString("summary"), a.optString("url"), a.optString("source"), a.optString("category"), a.optLong("publishedAt"), a.optString("imageUrl").takeIf { it.isNotBlank() && it != "null" }))
        } }
    }.getOrDefault(emptyList())

    companion object {
        private const val KEY_ARTICLES = "articles"
        private const val KEY_CACHE_TIME = "cache_time"
        private const val KEY_SAVED_ARTICLES = "saved_articles"
        private const val CACHE_TTL = 10 * 60 * 1000L
    }
}
