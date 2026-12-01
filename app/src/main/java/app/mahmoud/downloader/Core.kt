package app.mahmoud.downloader

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors

class Item(val id: String, val url: String, val mode: Int, val playlist: Boolean) {
  var title: String = url
  var state = "queued" // queued running done failed canceled
  var progress = 0f
  var eta = 0L
  var uris = ArrayList<String>()
  var error = ""
  var time = System.currentTimeMillis()
  var size = ""
  var speed = ""
  fun json() = JSONObject().put("id", id).put("url", url).put("mode", mode).put("pl", playlist).put("title", title)
    .put("state", state).put("uris", JSONArray(uris)).put("error", error).put("time", time)
  companion object {
    fun from(j: JSONObject): Item {
      val i = Item(j.getString("id"), j.getString("url"), j.getInt("mode"), j.optBoolean("pl"))
      i.title = j.optString("title"); i.state = j.optString("state"); i.error = j.optString("error"); i.time = j.optLong("time")
      val a = j.optJSONArray("uris"); if (a != null) for (k in 0 until a.length()) i.uris.add(a.getString(k))
      return i
    }
  }
}

object Core {
  val items = ArrayList<Item>()

  /** Parses a yt-dlp progress line like "[download]  45.2% of ~50.00MiB at 1.50MiB/s ETA 00:30" into item.size / item.speed. */
  fun parseProgressLine(line: String?, it: Item) {
    if (line == null) return
    val sz = Regex("of\\s+~?([0-9.]+\\s*[KMGT]?i?B)").find(line)
    if (sz != null) it.size = sz.groupValues[1].replace(" ", "")
    val sp = Regex("at\\s+([0-9.]+\\s*[KMGT]?i?B/s)").find(line)
    if (sp != null) it.speed = sp.groupValues[1].replace(" ", "")
  }

  /** True when the wifi-only setting is on and the current network is mobile data (not wifi/ethernet/unmetered). */
  fun wifiBlocked(wifiOnly: Boolean, hasWifi: Boolean, hasEth: Boolean, unmetered: Boolean): Boolean {
    if (!wifiOnly) return false
    return !hasWifi && !hasEth && !unmetered
  }

  fun wifiOnlyBlocked(c: Context): Boolean {
    if (!prefs(c).getBoolean("wifionly", false)) return false
    return try {
      val cm = c.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
      val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
      wifiBlocked(true, caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI), caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET), !caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_NOT_METERED))
    } catch (_: Throwable) { false }
  }

  /** Splits off links that are already queued or downloading. Returns (new urls, skipped count). */
  fun filterNew(urls: List<String>): Pair<List<String>, Int> {
    val act = synchronized(this) { items.filter { it.state == "queued" || it.state == "running" }.map { it.url }.toSet() }
    val fresh = urls.filter { !act.contains(it) }
    return Pair(fresh, urls.size - fresh.size)
  }

  fun cancelAll() {
    val act = synchronized(this) { items.filter { it.state == "queued" || it.state == "running" } }
    act.forEach { cancel(it) }
  }
  @Volatile var listener: (() -> Unit)? = null
  @Volatile var engineStatus = "جاري تجهيز المحرك..."
  @Volatile var ready = false
  @Volatile var hasFfmpeg = false
  @Volatile var threads = 2
  @Volatile private var pool: java.util.concurrent.ExecutorService = Executors.newFixedThreadPool(2)
  private val initPool = Executors.newSingleThreadExecutor()
  private val main = Handler(Looper.getMainLooper())
  private lateinit var app: Application
  private var loaded = false
  private var lastNotify = 0L
  const val CH = "matube_dl"

  fun engineDir(c: Context) = File(c.noBackupFilesDir, "youtubedl-android/packages/ffmpeg/usr/lib")
  fun engineInstalled(c: Context): Boolean {
    if (!File(c.applicationInfo.nativeLibraryDir, "libffmpeg.so").exists()) return false
    return engineDir(c).listFiles()?.any { it.name.startsWith("libavcodec") } == true
  }

  /** Joins the engine parts (sorted by name) into one zip and unpacks it where the downloader engine expects ffmpeg. */
  fun importEngine(c: Context, uris: List<Uri>, onStep: (String) -> Unit): String? {
    try {
      val names = uris.map { u -> var n = u.lastPathSegment ?: ""; c.contentResolver.query(u, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cur -> if (cur.moveToFirst()) n = cur.getString(0) }; Pair(n, u) }
      val parts = names.filter { it.first.contains("matube-engine") }.sortedBy { it.first }
      if (parts.size != 2 || !parts[0].first.contains("engine-1") || !parts[1].first.contains("engine-2"))
        return "اختار الملفين matube-engine-1.bin و matube-engine-2.bin مع بعض."
      val zip = File(c.cacheDir, "engine.zip"); zip.delete()
      onStep("بدمج الملفين...")
      zip.outputStream().use { o -> parts.forEach { p -> c.contentResolver.openInputStream(p.second)!!.use { i -> i.copyTo(o) } } }
      if (zip.length() != 35624931L) { zip.delete(); return "حجم الملفات مش مظبوط. نزّلهم تاني من درايف (الاتنين كاملين)." }
      onStep("بفك الضغط (ممكن ياخد دقيقة)...")
      val dest = File(c.noBackupFilesDir, "youtubedl-android/packages/ffmpeg")
      dest.deleteRecursively(); dest.mkdirs()
      com.yausername.youtubedl_common.utils.ZipUtils.unzip(zip, dest)
      zip.delete()
      hasFfmpeg = engineInstalled(c)
      return if (hasFfmpeg) null else "فك الضغط خلص بس المحرك مش ظاهر. جرب تاني."
    } catch (e: Throwable) { return "فشل: " + (e.message ?: e.javaClass.simpleName) }
  }

  fun enginePackagesInstalled(c: Context): Boolean = try {
    c.packageManager.getApplicationInfo("app.mahmoud.matubeengine.a", 0); c.packageManager.getApplicationInfo("app.mahmoud.matubeengine.b", 0); true
  } catch (_: Throwable) { false }

  /** Reads the two engine parts out of the installed engine helper apps, joins and unpacks them. */
  fun importEngineFromPackages(c: Context, onStep: (String) -> Unit): String? {
    try {
      val zip = File(c.cacheDir, "engine.zip"); zip.delete()
      onStep("بقرا ملفات المحرك...")
      zip.outputStream().use { o ->
        listOf("app.mahmoud.matubeengine.a", "app.mahmoud.matubeengine.b").forEach { pkg ->
          val src = c.packageManager.getApplicationInfo(pkg, 0).sourceDir
          java.util.zip.ZipFile(src).use { z ->
            val e = z.getEntry("assets/part.bin") ?: return "تطبيق المحرك $pkg مش سليم. نزّله وثبّته تاني."
            z.getInputStream(e).use { i -> i.copyTo(o) }
          }
        }
      }
      if (zip.length() != 35624931L) { zip.delete(); return "حجم المحرك مش مظبوط. ثبّت تطبيقي المحرك تاني." }
      onStep("بفك الضغط (ممكن ياخد دقيقة)...")
      val dest = File(c.noBackupFilesDir, "youtubedl-android/packages/ffmpeg")
      dest.deleteRecursively(); dest.mkdirs()
      com.yausername.youtubedl_common.utils.ZipUtils.unzip(zip, dest)
      zip.delete()
      hasFfmpeg = engineInstalled(c)
      return if (hasFfmpeg) null else "فك الضغط خلص بس المحرك مش ظاهر. جرب تاني."
    } catch (e: Throwable) { return "فشل: " + (e.message ?: e.javaClass.simpleName) }
  }

  fun prefs(c: Context) = c.getSharedPreferences("matube", Context.MODE_PRIVATE)

  @Synchronized fun load(c: Context) {
    if (loaded) return
    app = c.applicationContext as Application
    loaded = true
    try {
      val t = prefs(c).getInt("threads", 2).coerceIn(1, 3)
      if (t != threads) { threads = t; pool = Executors.newFixedThreadPool(t) }
    } catch (_: Throwable) {}
    try {
      val a = JSONArray(prefs(c).getString("items", "[]"))
      for (k in 0 until a.length()) { val it = Item.from(a.getJSONObject(k)); if (it.state == "queued" || it.state == "running") { it.state = "failed"; it.error = "التطبيق اتقفل قبل ما التحميل يخلص" }; items.add(it) }
    } catch (_: Throwable) {}
    val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel(CH, "التحميلات", NotificationManager.IMPORTANCE_LOW))
    initEngine()
  }

  @Synchronized fun save() {
    val a = JSONArray(); items.filter { it.state != "queued" && it.state != "running" }.takeLast(300).forEach { a.put(it.json()) }
    prefs(app).edit().putString("items", a.toString()).apply()
  }

  private fun initEngine() {
    initPool.execute {
      try {
        YoutubeDL.getInstance().init(app)
        hasFfmpeg = engineInstalled(app)
        ready = true; engineStatus = "المحرك جاهز"; changed()
        val last = prefs(app).getLong("upd", 0)
        if (System.currentTimeMillis() - last > 24L * 3600 * 1000) {
          try {
            val r = YoutubeDL.getInstance().updateYoutubeDL(app, YoutubeDL.UpdateChannel.STABLE)
            prefs(app).edit().putLong("upd", System.currentTimeMillis()).apply()
            engineStatus = "المحرك جاهز (تحديث تلقائي: " + (if (r == YoutubeDL.UpdateStatus.DONE) "تم" else "آخر نسخة") + ")"
          } catch (e: Throwable) { engineStatus = "المحرك جاهز (التحديث التلقائي فشل، هيجرب تاني بعدين)" }
          changed()
        }
      } catch (e: Throwable) { engineStatus = "فشل تجهيز المحرك: " + (e.message ?: e.javaClass.simpleName) + ". اقفل التطبيق وافتحه تاني، ولو مستمرة اضغط «تحديث المحرك»."; changed() }
    }
  }

  fun updateNow() {
    engineStatus = "بحدّث المحرك..."; changed()
    initPool.execute {
      try {
        val r = YoutubeDL.getInstance().updateYoutubeDL(app, YoutubeDL.UpdateChannel.STABLE)
        prefs(app).edit().putLong("upd", System.currentTimeMillis()).apply()
        engineStatus = "تم التحديث: $r"
      } catch (e: Throwable) { engineStatus = "فشل التحديث: " + (e.message ?: e.javaClass.simpleName) }
      changed()
    }
  }

  fun changed() { val l = listener; if (l != null) main.post { l() } }

  /** Queues urls that are not already active. Returns how many were skipped as duplicates. */
  fun enqueue(c: Context, urls: List<String>, mode: Int, playlist: Boolean): Int {
    load(c)
    val ctx = c.applicationContext
    val (fresh, skipped) = filterNew(urls)
    if (fresh.isNotEmpty()) {
      synchronized(this) { fresh.forEach { u -> val it = Item("d" + System.nanoTime(), u, mode, playlist); items.add(0, it); pool.execute { run(it) } } }
      val i = Intent(ctx, DlService::class.java)
      if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
      changed()
    }
    return skipped
  }

  fun cancel(it: Item) {
    try { YoutubeDL.getInstance().destroyProcessById(it.id) } catch (_: Throwable) {}
    if (it.state == "queued" || it.state == "running") { it.state = "canceled" }
    changed()
  }

  fun delete(c: Context, it: Item, withFiles: Boolean) {
    if (withFiles) it.uris.forEach { u -> try { c.contentResolver.delete(Uri.parse(u), null, null) } catch (_: Throwable) {} }
    synchronized(this) { items.remove(it) }; save(); changed()
  }

  fun activeCount() = synchronized(this) { items.count { it.state == "queued" || it.state == "running" } }

  /** Changes how many downloads run at the same time (1-3). Ones already running finish on the old pool. */
  fun setConcurrency(c: Context, n: Int) {
    val v = n.coerceIn(1, 3)
    if (v == threads) return
    val old = pool
    threads = v
    pool = Executors.newFixedThreadPool(v)
    old.shutdown()
    prefs(c).edit().putInt("threads", v).apply()
    changed()
  }

  /** Free space where downloads land, in bytes. 0 when unknown. */
  fun freeBytes(): Long {
    return try {
      val d = app.getExternalFilesDir(null) ?: return 0L
      val st = android.os.StatFs(d.absolutePath)
      st.availableBlocksLong * st.blockSizeLong
    } catch (_: Throwable) { 0L }
  }

  /** Queues every failed or canceled download again. Returns how many were re-queued. */
  fun retryAll(c: Context): Int {
    val bad = synchronized(this) { items.filter { it.state == "failed" || it.state == "canceled" } }
    var n = 0
    bad.forEach { it ->
      val u = it.url; val m = it.mode; val p = it.playlist
      delete(c, it, false)
      if (enqueue(c, listOf(u), m, p) == 0) n++
    }
    return n
  }

  fun summary(): Pair<String, Int> {
    val act = synchronized(this) { items.filter { it.state == "queued" || it.state == "running" } }
    if (act.isEmpty()) return Pair("", -1)
    val r = act.firstOrNull { it.state == "running" }
    val t = if (r != null) r.title.take(40) else "في الانتظار"
    return Pair("${act.size} تحميل: $t", if (r != null) r.progress.toInt() else 0)
  }

  private fun run(it: Item) {
    if (it.state == "canceled") { return }
    var waited = 0
    while (!ready && waited < 120) { Thread.sleep(500); waited++ }
    if (it.state == "canceled") return
    if (!ready) { fail(it, "المحرك لسه مجهزش. اقفل التطبيق وافتحه تاني وجرب."); return }
    if (wifiOnlyBlocked(app)) { fail(it, "وضع «واي فاي فقط» شغال وانت على بيانات الموبايل. افتح الواي فاي أو طفّي الوضع من الإعدادات وبعدين اضغط إعادة."); return }
    val free = freeBytes()
    if (free in 1..(200L * 1024 * 1024)) { fail(it, "المساحة قربت تخلص (" + humanSize(free) + " فاضل). امسح شوية ملفات وجرب تاني."); return }
    it.state = "running"; changed()
    val dir = File(app.getExternalFilesDir(null), "tmp/${it.id}").apply { mkdirs() }
    try {
      var target = it.url
      if (target.contains("tiktok.com", true)) {
        val cands = tiktokCandidates(target)
        if (lastResolved.contains("/photo/") || target.contains("/photo/")) {
          if (tiktokPhoto(it, if (lastResolved.contains("/photo/")) lastResolved else target, dir)) {
            val got = (dir.listFiles() ?: emptyArray()).filter { f -> f.isFile && f.length() > 0 }.sortedBy { f -> f.name }
            if (got.isEmpty()) throw RuntimeException("فشل تحميل صور تيك توك")
            got.forEach { f -> val u = saveMedia(f); if (u != null) it.uris.add(u.toString()) }
            if (it.uris.isEmpty()) throw RuntimeException("فشل حفظ الملف في المعرض")
            it.progress = 100f; it.state = "done"; it.time = System.currentTimeMillis(); notifyDone(it, true); return
          }
        }
        var found = false; var lastErr: Throwable? = null; var updated = false
        var round = 0
        while (!found && round < 2) {
          for (cnd in cands) {
            try { val j = YoutubeDL.getInstance().getInfo(cnd); target = cnd; found = true; if (!j.title.isNullOrBlank()) { it.title = j.title!!; changed() }; break } catch (e: Throwable) { lastErr = e }
          }
          if (found) break
          val msg = (lastErr?.message ?: "").lowercase()
          if (round == 0 && (msg.contains("unsupported") || msg.contains("extract") || msg.contains("unable"))) {
            try { YoutubeDL.getInstance().updateYoutubeDL(app, YoutubeDL.UpdateChannel.STABLE); prefs(app).edit().putLong("upd", System.currentTimeMillis()).apply() } catch (_: Throwable) {}
          }
          round++
        }
        if (!found) throw RuntimeException((lastErr?.message ?: "فشل فتح رابط تيك توك") + (if ((lastErr?.message ?: "").lowercase().contains("unsupported")) " | TIKTOK_UNSUPPORTED" else ""))
      }
      if (!it.playlist && !target.contains("tiktok.com", true)) { try { val j = YoutubeDL.getInstance().getInfo(it.url); if (!j.title.isNullOrBlank()) { it.title = j.title!!; changed() } } catch (_: Throwable) {} }
      val req = YoutubeDLRequest(target)
      req.addOption("-o", dir.absolutePath + (if (it.playlist) "/%(playlist_index)s - %(title).70s.%(ext)s" else "/%(title).80s.%(ext)s"))
      req.addOption(if (it.playlist) "--yes-playlist" else "--no-playlist")
      req.addOption("--windows-filenames"); req.addOption("--retries", "5"); req.addOption("--socket-timeout", "30")
      req.addOption("--concurrent-fragments", "4")
      if (hasFfmpeg) {
        when (it.mode) {
          4 -> { req.addOption("-x"); req.addOption("--audio-format", "mp3"); req.addOption("-f", "bestaudio/best") }
          1 -> { req.addOption("-f", "bv*[height<=1080]+ba/b[height<=1080]/b"); req.addOption("--merge-output-format", "mp4") }
          2 -> { req.addOption("-f", "bv*[height<=720]+ba/b[height<=720]/b"); req.addOption("--merge-output-format", "mp4") }
          3 -> { req.addOption("-f", "bv*[height<=480]+ba/b[height<=480]/b"); req.addOption("--merge-output-format", "mp4") }
          else -> { req.addOption("-f", "bv*+ba/b"); req.addOption("--merge-output-format", "mp4") }
        }
      } else {
        when (it.mode) {
          4 -> req.addOption("-f", "bestaudio[ext=m4a]/bestaudio/b")
          1 -> req.addOption("-f", "b[height<=1080][ext=mp4]/b[height<=1080]/b[ext=mp4]/b")
          2 -> req.addOption("-f", "b[height<=720][ext=mp4]/b[height<=720]/b[ext=mp4]/b")
          3 -> req.addOption("-f", "b[height<=480][ext=mp4]/b[height<=480]/b[ext=mp4]/b")
          else -> req.addOption("-f", "b[ext=mp4]/b")
        }
      }
      YoutubeDL.getInstance().execute(req, it.id) { p, eta, line ->
        it.progress = if (p < 0) 0f else p; it.eta = eta
        parseProgressLine(line, it)
        val now = System.currentTimeMillis()
        if (now - lastNotify > 700) { lastNotify = now; changed() }
      }
      if (it.state == "canceled") return
      val exts = setOf("mp4", "mkv", "webm", "mp3", "m4a", "opus", "mov", "flv", "ogg", "wav", "aac", "3gp")
      val files = (dir.listFiles() ?: emptyArray()).filter { f -> f.isFile && exts.contains(f.extension.lowercase()) }.sortedBy { f -> f.name }
      if (files.isEmpty()) throw RuntimeException("مفيش ملف ناتج")
      files.forEach { f -> val u = saveMedia(f); if (u != null) it.uris.add(u.toString()) }
      if (it.uris.isEmpty()) throw RuntimeException("فشل حفظ الملف في المعرض")
      if (it.playlist || it.title == it.url) it.title = if (files.size > 1) "${files.size} ملفات" else files[0].nameWithoutExtension
      it.progress = 100f; it.state = "done"; it.time = System.currentTimeMillis()
      notifyDone(it, true)
    } catch (e: Throwable) {
      if (it.state != "canceled") { fail(it, explain(e.message ?: "")) }
    } finally { dir.deleteRecursively(); save(); changed() }
  }

  /** Clean TikTok links so the engine recognises them: resolve short links, host variants, /photo/ posts, tracking params. */
  @Volatile var lastResolved = ""
  fun tiktokCandidates(raw: String): List<String> {
    lastResolved = raw
    val out = LinkedHashSet<String>()
    try {
      var u = raw.trim().trimEnd('.', ',', ')', '،')
      val host = (java.net.URI(u).host ?: "").lowercase()
      if (!host.endsWith("tiktok.com")) return listOf(raw)
      // short links (vm./vt./tiktok.com/t/): follow redirects to the real URL
      if (host.startsWith("vm.") || host.startsWith("vt.") || java.net.URI(u).path.startsWith("/t/") || java.net.URI(u).path.startsWith("/v/") ) {
        try {
          var cur = u
          repeat(6) {
            val c = java.net.URL(cur).openConnection() as java.net.HttpURLConnection
            c.instanceFollowRedirects = false; c.connectTimeout = 10000; c.readTimeout = 10000
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13; Redmi Note 11) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36")
            val code = c.responseCode; val loc = c.getHeaderField("Location"); c.disconnect()
            if (code in 300..399 && loc != null) { cur = java.net.URL(java.net.URL(cur), loc).toString() } else return@repeat
          }
          if (cur != u) u = cur
          lastResolved = cur
        } catch (_: Throwable) {}
      }
      val uri = java.net.URI(u)
      val path = uri.path ?: ""
      val m = Regex("/(?:video|photo|v)/(\\d{8,})").find(path) ?: Regex("(?:item_id|share_item_id|aweme_id)=(\\d{8,})").find(uri.query ?: "")
      val id = m?.groupValues?.get(1)
      val user = Regex("/(@[\\w.\\-]+)/").find(path)?.groupValues?.get(1)
      if (id != null) {
        if (user != null) out.add("https://www.tiktok.com/$user/video/$id")
        out.add("https://www.tiktok.com/@/video/$id")
        out.add("https://www.tiktok.com/embed/v2/$id")
      }
      out.add(u.substringBefore('?').replace("//m.tiktok.com", "//www.tiktok.com").replace("//tiktok.com", "//www.tiktok.com"))
      out.add(raw)
    } catch (_: Throwable) { out.add(raw) }
    return out.toList()
  }

  /** TikTok photo slideshow: the engine has no extractor for these, so read the page data and save the pictures (+ the sound as MP3). */
  private fun tiktokPhoto(it: Item, pageUrl: String, dir: File): Boolean {
    val ua = "Mozilla/5.0 (Linux; Android 13; Redmi Note 11) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
    fun get(u: String): java.net.HttpURLConnection { val c = java.net.URL(u).openConnection() as java.net.HttpURLConnection; c.connectTimeout = 15000; c.readTimeout = 30000; c.setRequestProperty("User-Agent", ua); c.setRequestProperty("Referer", "https://www.tiktok.com/"); return c }
    val html = get(pageUrl.replace("//m.tiktok.com", "//www.tiktok.com")).inputStream.bufferedReader().readText()
    val mm = Regex("<script id=\"__UNIVERSAL_DATA_FOR_REHYDRATION__\"[^>]*>(.*?)</script>", RegexOption.DOT_MATCHES_ALL).find(html) ?: return false
    val root = org.json.JSONObject(mm.groupValues[1]).optJSONObject("__DEFAULT_SCOPE__") ?: return false
    fun find(o: Any?, k: String): Any? {
      if (o is org.json.JSONObject) { if (o.has(k)) return o.get(k); for (key in o.keys()) { val r = find(o.get(key), k); if (r != null) return r } }
      else if (o is org.json.JSONArray) { for (i in 0 until o.length()) { val r = find(o.get(i), k); if (r != null) return r } }
      return null
    }
    val post = find(root, "imagePost") as? org.json.JSONObject ?: return false
    val imgs = post.optJSONArray("images") ?: return false
    val desc = (find(root, "desc") as? String).orEmpty().replace(Regex("[\\\\/:*?\"<>|\\n\\r#]"), " ").trim().take(40).ifBlank { "tiktok" }
    if (desc.isNotBlank()) { it.title = desc; changed() }
    val total = imgs.length() + 1
    var n = 0
    fun grab(u: String, name: String) { val f = File(dir, name); get(u).inputStream.use { i -> f.outputStream().use { o -> i.copyTo(o) } }; n++; it.progress = n * 100f / total; changed() }
    for (i in 0 until imgs.length()) {
      val urls = imgs.getJSONObject(i).optJSONObject("imageURL")?.optJSONArray("urlList") ?: continue
      var ok = false
      for (k in 0 until urls.length()) { try { grab(urls.getString(k), "$desc ${i + 1}.jpg"); ok = true; break } catch (_: Throwable) {} }
      if (!ok) n++
    }
    try { val mu = (find(root, "music") as? org.json.JSONObject)?.optString("playUrl").orEmpty(); if (mu.isNotBlank()) grab(mu, "$desc.mp3") else n++ } catch (_: Throwable) {}
    return true
  }

  private fun fail(it: Item, msg: String) { it.state = "failed"; it.error = msg; save(); notifyDone(it, false); changed() }

  fun explain(raw: String): String {
    val m = raw.lowercase()
    return when {
      m.contains("sign in") || m.contains("log in") || m.contains("login") || m.contains("cookies") || m.contains("confirm you") -> "الموقع ده طالب تسجيل دخول أو بيشك إنه روبوت. الفيديوهات الخاصة أو المقيدة بالسن مش هتتحمل. جرب فيديو عام، أو اضغط «تحديث المحرك» وجرب تاني."
      m.contains("private") -> "الفيديو خاص ومينفعش يتحمل."
      m.contains("tiktok_unsupported") -> "تيك توك: الرابط ده مش معروف (ممكن يكون ألبوم صور أو بوست مش فيديو). جرب «تحديث المحرك» وبعدين افتح الفيديو من أيقونة TikTok جوه التطبيق وحمّله بالزر الأحمر."
      m.contains("unsupported url") -> "الرابط ده مش مدعوم أو مش رابط فيديو مباشر."
      m.contains("unable to resolve") || m.contains("timed out") || m.contains("network") || m.contains("connection") || m.contains("urlopen") -> "مشكلة في النت. اتأكد من الاتصال وجرب تاني."
      m.contains("429") || m.contains("too many requests") -> "الموقع حظر الطلبات مؤقتًا. استنى شوية وجرب تاني."
      m.contains("403") || m.contains("forbidden") -> "الموقع رفض التحميل (403). اضغط «تحديث المحرك» وجرب تاني."
      m.contains("not available") || m.contains("removed") || m.contains("unavailable") || m.contains("geo") || m.contains("country") -> "الفيديو مش متاح (اتحذف أو محجوب في بلدك)."
      m.contains("space") || m.contains("enospc") -> "مفيش مساحة كافية على التليفون."
      m.contains("ffmpeg") -> "حصلت مشكلة في دمج الصوت والفيديو. جرب جودة تانية."
      else -> "فشل التحميل: " + raw.take(220)
    }
  }

  private fun isImage(n: String) = setOf("jpg", "jpeg", "png", "webp").contains(n.substringAfterLast('.').lowercase())
  private fun isAudio(n: String) = setOf("mp3", "m4a", "opus", "ogg", "wav", "aac").contains(n.substringAfterLast('.').lowercase())
  private fun mime(n: String) = when (n.substringAfterLast('.').lowercase()) { "jpg", "jpeg" -> "image/jpeg"; "png" -> "image/png"; "webp" -> "image/webp"; "mp3" -> "audio/mpeg"; "m4a" -> "audio/mp4"; "aac" -> "audio/aac"; "ogg", "opus" -> "audio/ogg"; "wav" -> "audio/wav"; "mp4" -> "video/mp4"; "webm" -> "video/webm"; "mkv" -> "video/x-matroska"; "mov" -> "video/quicktime"; "3gp" -> "video/3gpp"; else -> "video/mp4" }

  private fun saveMedia(f: File): Uri? {
    val audio = isAudio(f.name); val img = isImage(f.name)
    if (Build.VERSION.SDK_INT >= 29) {
      val v = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, f.name); put(MediaStore.MediaColumns.MIME_TYPE, mime(f.name))
        put(MediaStore.MediaColumns.RELATIVE_PATH, (if (audio) Environment.DIRECTORY_MUSIC else if (img) Environment.DIRECTORY_PICTURES else Environment.DIRECTORY_MOVIES) + "/matube")
      }
      val coll = if (audio) MediaStore.Audio.Media.EXTERNAL_CONTENT_URI else if (img) MediaStore.Images.Media.EXTERNAL_CONTENT_URI else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
      val u = app.contentResolver.insert(coll, v) ?: return null
      app.contentResolver.openOutputStream(u)!!.use { o -> f.inputStream().use { i -> i.copyTo(o) } }
      return u
    } else {
      val d = File(Environment.getExternalStoragePublicDirectory(if (audio) Environment.DIRECTORY_MUSIC else if (img) Environment.DIRECTORY_PICTURES else Environment.DIRECTORY_MOVIES), "matube").apply { mkdirs() }
      val t = File(d, f.name); f.copyTo(t, true)
      MediaScannerConnection.scanFile(app, arrayOf(t.absolutePath), null, null)
      return Uri.fromFile(t)
    }
  }

  /** One downloaded media file shown in the files tab. kind: 0 video, 1 audio, 2 image. */
  class Media(val uri: Uri, val name: String, val size: Long, val kind: Int)

  const val SORT_NEW = 0
  const val SORT_OLD = 1
  const val SORT_BIG = 2
  const val SORT_NAME = 3

  /** Files tab: filter by kind (-1 all, 0 video, 1 audio, 2 image) and by name, then sort. Input is newest first. */
  fun filterMedia(all: List<Media>, query: String, kind: Int, sort: Int): List<Media> {
    val q = query.trim().lowercase()
    val picked = all.filter { (kind < 0 || it.kind == kind) && (q.isEmpty() || it.name.lowercase().contains(q)) }
    return when (sort) {
      SORT_OLD -> picked.reversed()
      SORT_BIG -> picked.sortedByDescending { it.size }
      SORT_NAME -> picked.sortedBy { it.name.lowercase() }
      else -> picked
    }
  }

  /** Human name of the site a link came from, for the download cards. */
  fun hostOf(url: String): String {
    val h = try { java.net.URI(url.trim()).host?.lowercase() ?: "" } catch (_: Throwable) { "" }
    val n = h.removePrefix("www.").removePrefix("m.").removePrefix("mobile.")
    return when {
      n.endsWith("youtube.com") || n == "youtu.be" -> "YouTube"
      n.endsWith("tiktok.com") -> "TikTok"
      n.endsWith("instagram.com") -> "Instagram"
      n.endsWith("facebook.com") || n == "fb.watch" -> "Facebook"
      n == "x.com" || n.endsWith("twitter.com") -> "X"
      n.endsWith("vimeo.com") -> "Vimeo"
      n.endsWith("dailymotion.com") -> "Dailymotion"
      n.endsWith("soundcloud.com") -> "SoundCloud"
      n.endsWith("snapchat.com") -> "Snapchat"
      n.endsWith("pinterest.com") -> "Pinterest"
      n.endsWith("twitch.tv") -> "Twitch"
      n.endsWith("reddit.com") -> "Reddit"
      n.isBlank() -> ""
      else -> n
    }
  }

  /** Short label for the quality the download was asked for. */
  fun modeLabel(mode: Int, full: Boolean): String = when (mode) {
    4 -> if (full) "MP3" else "صوت"
    1 -> "1080"
    2 -> "720"
    3 -> "480"
    else -> "أفضل جودة"
  }

  fun humanSize(b: Long): String {
    if (b <= 0) return ""
    val u = arrayOf("B", "KB", "MB", "GB")
    var v = b.toDouble(); var i = 0
    while (v >= 1024 && i < u.size - 1) { v /= 1024; i++ }
    return (if (v >= 100) "%.0f" else "%.1f").format(java.util.Locale.US, v) + " " + u[i]
  }

  /** All media matube has saved in the public matube folders, newest first. */
  fun gallery(c: Context): List<Media> {
    val out = ArrayList<Media>()
    if (Build.VERSION.SDK_INT >= 29) {
      val cols = arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.SIZE)
      val sel = MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?"
      val args = arrayOf("%matube%")
      listOf(Triple(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, 0, MediaStore.Video.Media.EXTERNAL_CONTENT_URI), Triple(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, 1, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI), Triple(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, 2, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)).forEach { (coll, kind, _) ->
        try {
          c.contentResolver.query(coll, cols, sel, args, MediaStore.MediaColumns.DATE_ADDED + " DESC")?.use { cur ->
            while (cur.moveToNext()) {
              val id = cur.getLong(0); val name = cur.getString(1) ?: ""; val size = cur.getLong(2)
              out.add(Media(android.content.ContentUris.withAppendedId(coll, id), name, size, kind))
            }
          }
        } catch (_: Throwable) {}
      }
    } else {
      listOf(Pair(Environment.DIRECTORY_MOVIES, 0), Pair(Environment.DIRECTORY_MUSIC, 1), Pair(Environment.DIRECTORY_PICTURES, 2)).forEach { (d, kind) ->
        try {
          File(Environment.getExternalStoragePublicDirectory(d), "matube").listFiles()?.sortedByDescending { it.lastModified() }?.forEach { f -> if (f.isFile) out.add(Media(Uri.fromFile(f), f.name, f.length(), kind)) }
        } catch (_: Throwable) {}
      }
    }
    return out
  }

  fun deleteMedia(c: Context, m: Media): Boolean = try { c.contentResolver.delete(m.uri, null, null) > 0 } catch (_: Throwable) { false }

  private fun notifyDone(it: Item, ok: Boolean) {
    val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val pi = android.app.PendingIntent.getActivity(app, 0, Intent(app, Main::class.java).putExtra("tab", 1), android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT)
    val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(app, CH) else Notification.Builder(app)
    b.setSmallIcon(if (ok) android.R.drawable.stat_sys_download_done else android.R.drawable.stat_notify_error)
      .setContentTitle(if (ok) "تم التحميل ✔" else "فشل التحميل").setContentText(if (ok) it.title else it.error.take(80)).setContentIntent(pi).setAutoCancel(true)
    if (ok && it.uris.isNotEmpty()) {
      try {
        val play = android.app.PendingIntent.getActivity(app, (it.id.hashCode() and 0x7fffff) + 1000,
          Intent(app, Player::class.java).putExtra("uri", it.uris[0]).putExtra("title", it.title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
          android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT)
        b.addAction(Notification.Action.Builder(null, "تشغيل", play).build())
      } catch (_: Throwable) {}
    }
    nm.notify((it.id.hashCode() and 0x7fffff) + 10, b.build())
  }
}
