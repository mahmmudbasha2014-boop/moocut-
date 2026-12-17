package app.mahmoud.downloader

import android.content.Context
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.zip.GZIPInputStream

/** One row in a feed, a search result or a followed channel. */
data class Entry(
  val title: String,
  val url: String,
  val thumb: String = "",
  val duration: String = "",
  val channel: String = "",
  val source: String = Sources.YOUTUBE,
  val date: String = ""
)

/**
 * Multi-source layer: the same job OpenTubeX does for YouTube, Twitch, SoundCloud,
 * PeerTube, podcasts and RSS — no account anywhere.
 *
 * Search for YouTube and SoundCloud goes through the bundled yt-dlp engine, so it
 * uses the same extractor the downloads use. PeerTube, podcasts and RSS talk to
 * public HTTP APIs directly.
 */
object Sources {
  const val YOUTUBE = "youtube"
  const val TWITCH = "twitch"
  const val SOUNDCLOUD = "soundcloud"
  const val PEERTUBE = "peertube"
  const val PODCAST = "podcast"
  const val RSS = "rss"

  val order = listOf(YOUTUBE, TWITCH, SOUNDCLOUD, PEERTUBE, PODCAST, RSS)

  fun label(s: String): String = when (s) {
    YOUTUBE -> "يوتيوب"
    TWITCH -> "تويتش"
    SOUNDCLOUD -> "ساوند كلاود"
    PEERTUBE -> "PeerTube"
    PODCAST -> "بودكاست"
    else -> "RSS"
  }

  fun iconOf(s: String): Int = when (s) {
    YOUTUBE -> R.drawable.ic_youtube
    TWITCH -> R.drawable.ic_twitch
    SOUNDCLOUD -> R.drawable.ic_soundcloud
    PEERTUBE -> R.drawable.ic_peertube
    PODCAST -> R.drawable.ic_podcast
    else -> R.drawable.ic_rss
  }

  /** Which source a pasted link belongs to. */
  fun detect(url: String): String {
    val u = url.lowercase()
    return when {
      u.contains("youtube.com") || u.contains("youtu.be") -> YOUTUBE
      u.contains("twitch.tv") -> TWITCH
      u.contains("soundcloud.com") -> SOUNDCLOUD
      u.contains("/videos/watch/") || u.contains("/w/") || u.contains("peertube") -> PEERTUBE
      u.contains("podcasts.apple.com") || u.contains("feed") || u.contains(".xml") -> RSS
      else -> YOUTUBE
    }
  }

  private const val UA = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

  fun http(url: String, post: String? = null, headers: Map<String, String> = emptyMap()): String {
    val cn = URL(url).openConnection() as HttpURLConnection
    cn.connectTimeout = 15000
    cn.readTimeout = 20000
    cn.instanceFollowRedirects = true
    cn.setRequestProperty("User-Agent", UA)
    cn.setRequestProperty("Accept-Language", "ar,en;q=0.8")
    cn.setRequestProperty("Accept-Encoding", "gzip")
    headers.forEach { (k, v) -> cn.setRequestProperty(k, v) }
    if (post != null) {
      cn.requestMethod = "POST"
      cn.doOutput = true
      cn.setRequestProperty("Content-Type", "application/json")
      cn.outputStream.use { it.write(post.toByteArray()) }
    }
    val raw = cn.inputStream
    val stream = if (cn.contentEncoding?.contains("gzip") == true) GZIPInputStream(raw) else raw
    val body = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    cn.disconnect()
    return body
  }

  /** Search one source. Blocking: call it off the UI thread. */
  fun search(source: String, q: String): List<Entry> = try {
    when (source) {
      YOUTUBE -> ytdlpSearch("ytsearch25:$q", YOUTUBE)
      SOUNDCLOUD -> ytdlpSearch("scsearch25:$q", SOUNDCLOUD)
      TWITCH -> twitchSearch(q)
      PEERTUBE -> peerTubeSearch(q)
      PODCAST -> podcastSearch(q)
      else -> emptyList()
    }
  } catch (_: Throwable) { emptyList() }

  /** YouTube and SoundCloud search through the app's own yt-dlp engine. */
  private fun ytdlpSearch(query: String, source: String): List<Entry> {
    val req = YoutubeDLRequest(query)
    req.addOption("--flat-playlist")
    req.addOption("--no-warnings")
    req.addOption("-J")
    val res = YoutubeDL.getInstance().execute(req, null, null)
    val root = JSONObject(res.out)
    val arr = root.optJSONArray("entries") ?: return emptyList()
    val out = ArrayList<Entry>()
    for (i in 0 until arr.length()) {
      val e = arr.optJSONObject(i) ?: continue
      val link = e.optString("webpage_url").ifBlank { e.optString("url") }
      if (link.isBlank()) continue
      out.add(Entry(
        title = e.optString("title", link),
        url = link,
        thumb = bestThumb(e),
        duration = secs(e.optDouble("duration", 0.0)),
        channel = e.optString("uploader").ifBlank { e.optString("channel") },
        source = source
      ))
    }
    return out
  }

  private fun bestThumb(e: JSONObject): String {
    val t = e.optJSONArray("thumbnails") ?: return e.optString("thumbnail")
    var best = ""
    for (i in 0 until t.length()) {
      val o = t.optJSONObject(i) ?: continue
      val u = o.optString("url")
      if (u.isNotBlank()) best = u
    }
    return best
  }

  /** Twitch has no open search API for apps, but its web search endpoint answers a plain query. */
  private fun twitchSearch(q: String): List<Entry> {
    val body = """[{"operationName":"S","variables":{"query":${JSONObject.quote(q)}},"query":"query S(${'$'}query: String!){ searchFor(userQuery:${'$'}query, platform:\"web\", target:null, options:null){ channels { items { ... on User { login displayName } } } } }"}]"""
    val json = http("https://gql.twitch.tv/gql", body, mapOf("Client-ID" to "kimne78kx3ncx6brgo4mv6wki5h1ko"))
    val items = JSONArray(json).optJSONObject(0)?.optJSONObject("data")
      ?.optJSONObject("searchFor")?.optJSONObject("channels")?.optJSONArray("items") ?: return emptyList()
    val out = ArrayList<Entry>()
    for (i in 0 until items.length()) {
      val o = items.optJSONObject(i) ?: continue
      val login = o.optString("login")
      if (login.isBlank()) continue
      out.add(Entry(
        title = o.optString("displayName", login),
        url = "https://www.twitch.tv/$login",
        thumb = "https://static-cdn.jtvnw.net/jtv_user_pictures/$login-profile_image-300x300.png",
        channel = login,
        source = TWITCH
      ))
    }
    return out
  }

  /** Sepia Search indexes PeerTube instances; it needs no key. */
  private fun peerTubeSearch(q: String): List<Entry> {
    val json = http("https://sepiasearch.org/api/v1/search/videos?count=25&search=" + URLEncoder.encode(q, "UTF-8"))
    val data = JSONObject(json).optJSONArray("data") ?: return emptyList()
    val out = ArrayList<Entry>()
    for (i in 0 until data.length()) {
      val o = data.optJSONObject(i) ?: continue
      out.add(Entry(
        title = o.optString("name"),
        url = o.optString("url"),
        thumb = o.optString("thumbnailUrl"),
        duration = secs(o.optDouble("duration", 0.0)),
        channel = o.optJSONObject("channel")?.optString("displayName").orEmpty(),
        source = PEERTUBE
      ))
    }
    return out
  }

  /** Podcast search uses Apple's public directory; the feed it returns is played and downloaded directly. */
  private fun podcastSearch(q: String): List<Entry> {
    val json = http("https://itunes.apple.com/search?media=podcast&limit=25&term=" + URLEncoder.encode(q, "UTF-8"))
    val arr = JSONObject(json).optJSONArray("results") ?: return emptyList()
    val out = ArrayList<Entry>()
    for (i in 0 until arr.length()) {
      val o = arr.optJSONObject(i) ?: continue
      val feed = o.optString("feedUrl")
      if (feed.isBlank()) continue
      out.add(Entry(
        title = o.optString("collectionName", o.optString("trackName")),
        url = feed,
        thumb = o.optString("artworkUrl600").ifBlank { o.optString("artworkUrl100") },
        channel = o.optString("artistName"),
        source = PODCAST
      ))
    }
    return out
  }

  /** Reads an RSS or Atom feed into entries (audio enclosures first, then videos). */
  fun feed(url: String): Pair<String, List<Entry>> = parseFeed(http(url))

  /** Pure RSS/Atom parsing, split out so it can be tested without the network. */
  fun parseFeed(xml: String): Pair<String, List<Entry>> {
    val parser = android.util.Xml.newPullParser()
    try { parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_NAMESPACES, false) } catch (_: Throwable) {}
    parser.setInput(xml.reader())
    var feedTitle = ""
    var feedThumb = ""
    val out = ArrayList<Entry>()
    var inItem = false
    var eTitle = ""
    var eLink = ""
    var eDate = ""
    var eDur = ""
    var eEnclosure = ""
    var eThumb = ""
    var current = ""
    var ev = parser.eventType
    while (ev != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
      val raw = parser.name ?: ""
      val tag = raw.substringAfter(':').lowercase()
      when (ev) {
        org.xmlpull.v1.XmlPullParser.START_TAG -> {
          current = tag
          when (tag) {
            "item", "entry" -> { inItem = true; eTitle = ""; eLink = ""; eDate = ""; eDur = ""; eEnclosure = ""; eThumb = "" }
            "enclosure" -> if (eEnclosure.isBlank()) eEnclosure = parser.getAttributeValue(null, "url").orEmpty()
            "link" -> {
              val href = parser.getAttributeValue(null, "href")
              if (!href.isNullOrBlank() && eLink.isBlank()) eLink = href
            }
            "image" -> if (feedThumb.isBlank()) {
              feedThumb = parser.getAttributeValue(null, "href")
                ?: parser.getAttributeValue(null, "url").orEmpty()
            }
            "thumbnail" -> if (eThumb.isBlank()) eThumb = parser.getAttributeValue(null, "url").orEmpty()
          }
        }
        org.xmlpull.v1.XmlPullParser.TEXT -> {
          val t = parser.text?.trim().orEmpty()
          if (t.isNotEmpty()) {
            if (!inItem) {
              if (current == "title" && feedTitle.isBlank()) feedTitle = t
            } else when (current) {
              "title" -> if (eTitle.isBlank()) eTitle = t
              "pubdate", "published", "updated" -> if (eDate.isBlank()) eDate = t
              "duration" -> if (eDur.isBlank()) eDur = t
              "link" -> if (eLink.isBlank() && t.startsWith("http")) eLink = t
            }
          }
        }
        org.xmlpull.v1.XmlPullParser.END_TAG -> {
          if (tag == "item" || tag == "entry") {
            inItem = false
            val play = eEnclosure.ifBlank { eLink }
            if (play.isNotBlank()) {
              out.add(Entry(
                title = eTitle.ifBlank { "حلقة" },
                url = play,
                thumb = eThumb.ifBlank { feedThumb },
                duration = eDur,
                channel = feedTitle,
                source = RSS,
                date = eDate
              ))
            }
          }
          current = ""
        }
      }
      ev = parser.next()
    }
    return Pair(feedTitle.ifBlank { "فيد" }, out)
  }

  fun secs(d: Double): String {
    if (d <= 0) return ""
    val s = d.toLong()
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
  }


  /** What a source shows before the user types anything, so home is never empty. */
  fun discover(source: String): List<Entry> = try {
    when (source) {
      YOUTUBE -> ytdlpSearch("ytsearch20:trending today", YOUTUBE)
      SOUNDCLOUD -> ytdlpSearch("scsearch20:top hits", SOUNDCLOUD)
      TWITCH -> twitchTop()
      PEERTUBE -> peerTubeTrending()
      PODCAST -> podcastSearch("top podcasts")
      else -> emptyList<Entry>()
    }
  } catch (_: Throwable) { emptyList() }

  private fun twitchTop(): List<Entry> {
    val q = """[{"query":"{ streams(first:20){ edges{ node{ broadcaster{ login displayName } title viewersCount game{ name } previewImageURL(width:320,height:180) } } } }"}]"""
    val json = http("https://gql.twitch.tv/gql", q, mapOf("Client-ID" to "kimne78kx3ncx6brgo4mv6wki5h1ko"))
    val edges = JSONArray(json).optJSONObject(0)?.optJSONObject("data")?.optJSONObject("streams")?.optJSONArray("edges") ?: return emptyList()
    val out = ArrayList<Entry>()
    for (i in 0 until edges.length()) {
      val n = edges.optJSONObject(i)?.optJSONObject("node") ?: continue
      val login = n.optJSONObject("broadcaster")?.optString("login").orEmpty()
      if (login.isBlank()) continue
      val viewers = n.optLong("viewersCount")
      out.add(Entry(
        title = n.optString("title").ifBlank { login },
        url = "https://www.twitch.tv/$login",
        thumb = n.optString("previewImageURL"),
        channel = login + (if (viewers > 0) " • " + viewers / 1000 + "K" else ""),
        source = TWITCH
      ))
    }
    return out
  }

  private fun peerTubeTrending(): List<Entry> {
    val json = http("https://sepiasearch.org/api/v1/search/videos?count=20&sort=-trending")
    val data = JSONObject(json).optJSONArray("data") ?: return emptyList()
    val out = ArrayList<Entry>()
    for (i in 0 until data.length()) {
      val o = data.optJSONObject(i) ?: continue
      out.add(Entry(
        title = o.optString("name"),
        url = o.optString("url"),
        thumb = o.optString("thumbnailUrl"),
        duration = secs(o.optDouble("duration", 0.0)),
        channel = o.optJSONObject("channel")?.optString("displayName").orEmpty(),
        source = PEERTUBE
      ))
    }
    return out
  }

  // ---- local subscriptions (no account, exactly like OpenTubeX's local subs) ----

  fun subs(c: Context): MutableList<Entry> {
    val out = ArrayList<Entry>()
    val raw = Core.prefs(c).getString("subs", "[]") ?: "[]"
    try {
      val a = JSONArray(raw)
      for (i in 0 until a.length()) {
        val o = a.getJSONObject(i)
        out.add(Entry(
          title = o.optString("title"),
          url = o.optString("url"),
          thumb = o.optString("thumb"),
          channel = o.optString("channel"),
          source = o.optString("source", YOUTUBE)
        ))
      }
    } catch (_: Throwable) {}
    return out
  }

  private fun save(c: Context, list: List<Entry>) {
    val a = JSONArray()
    list.forEach {
      a.put(JSONObject().put("title", it.title).put("url", it.url).put("thumb", it.thumb)
        .put("channel", it.channel).put("source", it.source))
    }
    Core.prefs(c).edit().putString("subs", a.toString()).apply()
  }

  fun isSubbed(c: Context, url: String) = subs(c).any { it.url == url }

  /** Follows a channel or a feed; returns true when it was added. */
  fun toggleSub(c: Context, e: Entry): Boolean {
    val list = subs(c)
    val hit = list.firstOrNull { it.url == e.url }
    return if (hit != null) { list.remove(hit); save(c, list); false }
    else { list.add(0, e); save(c, list); true }
  }
}
