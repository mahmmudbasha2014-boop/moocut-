package app.mahmoud.downloader

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads TikTok posts without the Python engine.
 *
 * TikTok embeds the whole post as JSON in the page it serves (script id __UNIVERSAL_DATA_FOR_REHYDRATION__).
 * Reading that is far steadier than the engine's TikTok extractor, which stops working every time TikTok
 * changes its page, and it also gives the watermark-free file (downloadAddr) and the sound track.
 */
object TikTok {
  const val UA = "Mozilla/5.0 (Linux; Android 13; SM-A536B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
  const val REFERER = "https://www.tiktok.com/"
  const val DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

  /**
   * TikTok's page hands out anonymous cookies (ttwid, tt_chain_token) with no account at all, and the media CDN
   * wants them back on the file request. This keeps them for the follow-up request.
   */
  object Jar {
    private val cm = java.net.CookieManager(null, java.net.CookiePolicy.ACCEPT_ALL)
    @Volatile private var installed = false
    fun install() { if (!installed) synchronized(this) { if (!installed) { java.net.CookieHandler.setDefault(cm); installed = true } } }
    /** The Cookie header the jar holds for a url, or null. */
    fun header(url: String): String? = try {
      val got = cm.get(java.net.URI(url), emptyMap()).entries.filter { it.key.equals("Cookie", true) }.flatMap { it.value }
      if (got.isEmpty()) null else got.joinToString("; ")
    } catch (_: Throwable) { null }
    fun clear() { try { cm.cookieStore.removeAll() } catch (_: Throwable) {} }
  }

  /** One downloadable stream of a post. height 0 when TikTok did not say. */
  class Stream(val url: String, val height: Int, val size: Long)

  class Post(
    val id: String,
    val title: String,
    val author: String,
    val streams: List<Stream>,
    val audio: String,
    val images: List<String>
  )

  fun isTikTok(raw: String): Boolean {
    val h = hostOf(raw) ?: return false
    return h == "tiktok.com" || h.endsWith(".tiktok.com")
  }

  fun hostOf(raw: String): String? = try {
    (java.net.URI(raw.trim()).host ?: "").lowercase().ifBlank { null }
  } catch (_: Throwable) { null }

  /** The numeric post id in any of TikTok's link shapes (video, photo, /t/, /v/, share links, ?share_item_id=). */
  fun idOf(raw: String): String? {
    val u = raw.trim()
    Regex("/(?:video|photo|v|t)/(\\d{8,})").find(u)?.let { return it.groupValues[1] }
    Regex("[?&](?:share_item_id|aweme_id|item_id)=(\\d{8,})").find(u)?.let { return it.groupValues[1] }
    Regex("^\\s*(\\d{15,})\\s*$").find(u)?.let { return it.groupValues[1] }
    return null
  }

  /** File-name friendly title: tags and links dropped, bad characters replaced, kept short. */
  fun cleanTitle(desc: String, id: String): String {
    var t = desc
    t = t.replace(Regex("https?://\\S+"), " ")
    t = t.replace(Regex("#\\S+"), " ")
    t = t.replace(Regex("[\\\\/:*?\"<>|\\n\\r\\t]"), " ")
    t = t.replace(Regex("\\s+"), " ").trim()
    if (t.length > 60) t = t.substring(0, 60).trim()
    return t.ifBlank { "tiktok " + id }
  }

  /** Every object stored under [key], wherever it sits in the page data. */
  private fun collect(o: Any?, key: String, out: MutableList<JSONObject>) {
    when (o) {
      is JSONObject -> {
        val v = o.opt(key)
        if (v is JSONObject) out.add(v)
        val it = o.keys()
        while (it.hasNext()) collect(o.opt(it.next()), key, out)
      }
      is JSONArray -> for (i in 0 until o.length()) collect(o.opt(i), key, out)
    }
  }

  private fun strings(a: JSONArray?): List<String> {
    if (a == null) return emptyList()
    val out = ArrayList<String>(a.length())
    for (i in 0 until a.length()) {
      val s = a.optString(i, "")
      if (s.startsWith("http")) out.add(s)
    }
    return out
  }

  /** Parses the page TikTok served. Returns null when the page has no post in it (login wall, captcha, deleted video). */
  fun parse(html: String, wantId: String? = null): Post? {
    val m = Regex("<script[^>]*id=\"__UNIVERSAL_DATA_FOR_REHYDRATION__\"[^>]*>(.*?)</script>", RegexOption.DOT_MATCHES_ALL).find(html) ?: return null
    val root = try { JSONObject(m.groupValues[1]) } catch (_: Throwable) { return null }
    val items = ArrayList<JSONObject>()
    collect(root, "itemStruct", items)
    if (items.isEmpty()) collect(root, "itemInfo", items)
    val pick = items.firstOrNull { wantId != null && it.optString("id") == wantId }
      ?: items.firstOrNull { it.optJSONObject("video") != null || it.optJSONObject("imagePost") != null }
      ?: return null

    val id = pick.optString("id").ifBlank { wantId ?: "" }
    val desc = pick.optString("desc", "")
    val author = pick.optJSONObject("author")?.optString("uniqueId", "").orEmpty()

    val streams = ArrayList<Stream>()
    val video = pick.optJSONObject("video")
    if (video != null) {
      // downloadAddr is the file TikTok gives to its own "save video" button: no watermark.
      video.optString("downloadAddr", "").takeIf { it.startsWith("http") }?.let { streams.add(Stream(it, 0, 0)) }
      val bitrates = video.optJSONArray("bitrateInfo")
      if (bitrates != null) {
        val hd = ArrayList<Stream>()
        for (i in 0 until bitrates.length()) {
          val b = bitrates.optJSONObject(i) ?: continue
          val pa = b.optJSONObject("PlayAddr") ?: continue
          val h = pa.optInt("Height", 0)
          val size = pa.optLong("DataSize", 0)
          strings(pa.optJSONArray("UrlList")).forEach { hd.add(Stream(it, h, size)) }
        }
        hd.sortByDescending { it.height }
        streams.addAll(hd)
      }
      video.optString("playAddr", "").takeIf { it.startsWith("http") }?.let { streams.add(Stream(it, 0, 0)) }
    }
    val seen = HashSet<String>()
    val uniq = streams.filter { seen.add(it.url) }

    val audio = pick.optJSONObject("music")?.optString("playUrl", "").orEmpty().let { if (it.startsWith("http")) it else "" }

    val images = ArrayList<String>()
    val post = pick.optJSONObject("imagePost")
    if (post != null) {
      val arr = post.optJSONArray("images")
      if (arr != null) for (i in 0 until arr.length()) {
        val urls = arr.optJSONObject(i)?.optJSONObject("imageURL")?.optJSONArray("urlList")
        strings(urls).firstOrNull()?.let { images.add(it) }
      }
    }

    if (uniq.isEmpty() && images.isEmpty() && audio.isEmpty()) return null
    return Post(id, cleanTitle(desc, id), author, uniq, audio, images)
  }

  /** Best stream for a quality mode: 1 = 1080, 2 = 720, 3 = 480, anything else = best. */
  fun pick(p: Post, mode: Int): List<Stream> {
    if (p.streams.isEmpty()) return emptyList()
    val cap = when (mode) { 1 -> 1080; 2 -> 720; 3 -> 480; else -> 0 }
    val sized = p.streams.filter { it.height > 0 }
    val chosen: List<Stream> = when {
      cap == 0 -> if (sized.isEmpty()) p.streams else sized.sortedByDescending { it.height }
      sized.isEmpty() -> p.streams
      sized.any { it.height <= cap } -> sized.filter { it.height <= cap }.sortedByDescending { it.height }
      else -> sized.sortedBy { it.height }
    }
    // keep the remaining streams as fallbacks, the chosen ones first
    return chosen + p.streams.filter { s -> chosen.none { it.url == s.url } }
  }

  /** A connection with the headers TikTok's CDN and page expect. */
  fun open(url: String, cookie: String?, rangeFrom: Long = -1, ua: String = UA): java.net.HttpURLConnection {
    val c = java.net.URL(url).openConnection() as java.net.HttpURLConnection
    c.instanceFollowRedirects = true
    c.connectTimeout = 20000
    c.readTimeout = 30000
    c.setRequestProperty("User-Agent", ua)
    c.setRequestProperty("Accept", "*/*")
    c.setRequestProperty("Accept-Language", "ar,en;q=0.8")
    c.setRequestProperty("Referer", REFERER)
    if (!cookie.isNullOrBlank()) c.setRequestProperty("Cookie", cookie)
    if (rangeFrom >= 0) c.setRequestProperty("Range", "bytes=" + rangeFrom + "-")
    return c
  }

  /** Fetches the page. Tries the plain link first, then the mobile one, because TikTok serves the post data to both. */
  fun page(url: String, cookie: String?): String? {
    Jar.install()
    val mobile = url.replace("//www.tiktok.com", "//m.tiktok.com").replace("//tiktok.com", "//m.tiktok.com")
    val tries = listOf(url to UA, mobile to UA, url to DESKTOP_UA)
    for ((u, ua) in tries) {
      try {
        val c = open(u, cookie ?: Jar.header(u), -1, ua)
        val code = c.responseCode
        val body = if (code in 200..299) c.inputStream.bufferedReader().use { it.readText() } else ""
        c.disconnect()
        if (body.contains("__UNIVERSAL_DATA_FOR_REHYDRATION__") || body.contains("__FRONTITY_CONNECT_STATE__")) return body
        if (body.isNotBlank() && code in 200..299) return body
      } catch (_: Throwable) {}
    }
    return null
  }

  /**
   * Downloads the first url that answers into [dest], continuing a partial file with an HTTP range request.
   * Returns true once the file has bytes. [stop] is checked between chunks so pause and cancel stay quick.
   */
  fun download(urls: List<String>, dest: File, cookie: String?, stop: () -> Boolean, onBytes: (Long, Long) -> Unit): Boolean {
    if (urls.isEmpty()) return false
    dest.parentFile?.mkdirs()
    for (u in urls) {
      if (stop()) return false
      var have = if (dest.exists()) dest.length() else 0L
      try {
        var c = open(u, cookie ?: Jar.header(u), if (have > 0) have else -1)
        var code = c.responseCode
        if (code == 416 && have > 0) { c.disconnect(); dest.delete(); have = 0; c = open(u, cookie ?: Jar.header(u), -1); code = c.responseCode }
        if (code != 200 && code != 206) { c.disconnect(); continue }
        if (code == 200 && have > 0) { dest.delete(); have = 0 }
        val len = c.contentLengthLong
        val total = if (len > 0) have + len else 0L
        var done = have
        var stopped = false
        c.inputStream.use { i ->
          java.io.FileOutputStream(dest, true).use { o ->
            val buf = ByteArray(64 * 1024)
            while (!stopped) {
              if (stop()) { stopped = true; break }
              val n = i.read(buf)
              if (n <= 0) break
              o.write(buf, 0, n)
              done += n
              onBytes(done, total)
            }
          }
        }
        c.disconnect()
        if (stopped) return false
        if (dest.exists() && dest.length() > 0) {
          if (total > 0 && dest.length() < total) continue // short read, try the next link from here
          return true
        }
      } catch (_: Throwable) {}
    }
    return dest.exists() && dest.length() > 0
  }
}
