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
  var sub = ""
  fun json() = JSONObject().put("id", id).put("url", url).put("mode", mode).put("pl", playlist).put("title", title)
    .put("state", state).put("uris", JSONArray(uris)).put("error", error).put("time", time).put("sub", sub)
  companion object {
    fun from(j: JSONObject): Item {
      val i = Item(j.getString("id"), j.getString("url"), j.getInt("mode"), j.optBoolean("pl"))
      i.title = j.optString("title"); i.state = j.optString("state"); i.error = j.optString("error"); i.time = j.optLong("time"); i.sub = j.optString("sub")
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

  /** Reads "Downloading item 3 of 12" from a playlist progress line, as "3/12". */
  fun itemCounter(line: String?): String? = line?.let { Regex("Downloading item (\\d+) of (\\d+)").find(it)?.let { m -> m.groupValues[1] + "/" + m.groupValues[2] } }

  /** Builds a Netscape cookies file body from a Cookie header ("a=b; c=d"). Empty when there is nothing usable. */
  fun cookieText(host: String, header: String): String {
    if (host.isBlank() || header.isBlank()) return ""
    val sb = StringBuilder("# Netscape HTTP Cookie File\n")
    header.split(";").forEach { part ->
      val kv = part.trim()
      val i = kv.indexOf('=')
      if (i > 0) {
        val name = kv.substring(0, i).trim()
        val value = kv.substring(i + 1).trim()
        if (name.isNotEmpty()) sb.append(host).append("\tTRUE\t/\tFALSE\t0\t").append(name).append('\t').append(value).append('\n')
      }
    }
    return if (sb.lines().size > 2) sb.toString() else ""
  }

  /** Writes a cookies file for the engine: the in-app sign-ins (YouTube/Google, Facebook, the link's own site) plus any imported cookies.txt. Null when there is nothing. */
  private fun cookiesFor(c: Context, url: String): File? {
    return try {
      val cm = android.webkit.CookieManager.getInstance()
      val host = try { java.net.URI(url.trim()).host ?: "" } catch (_: Throwable) { "" }
      val bases = linkedSetOf(host.removePrefix("www.").removePrefix("m."), "youtube.com", "google.com", "facebook.com").filter { it.isNotBlank() }
      val sb = StringBuilder("# Netscape HTTP Cookie File\n")
      bases.forEach { d ->
        val h = cm.getCookie("https://www.$d") ?: cm.getCookie("https://$d")
        if (!h.isNullOrBlank()) sb.append(cookieText("." + d, h).lines().filter { it.contains("\t") }.joinToString("\n")).append("\n")
      }
      importedCookies(c)?.let { f -> sb.append(f.readLines().filter { it.contains("\t") }.joinToString("\n")).append("\n") }
      val text = sb.toString()
      if (text.lines().none { it.contains("\t") }) null else File(c.cacheDir, "cookies.txt").apply { writeText(text) }
    } catch (_: Throwable) { null }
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

  /** Where an imported cookies.txt lives. */
  private fun cookiePath(c: Context) = File(c.filesDir, "cookies.txt")

  /** Copies a picked cookies.txt into the app and points the engine at it. Returns null on success. */
  /** Merges a picked cookies.txt into the one the app keeps, so YouTube and Facebook files can both be imported. Returns null on success. */
  fun saveCookies(c: Context, uri: Uri): String? = try {
    val text = c.contentResolver.openInputStream(uri)!!.use { it.bufferedReader().readText() }
    if (!text.contains("\t")) "الملف ده مش ملف كوكيز. لازم يكون ملف cookies.txt (صيغة Netscape) مش صفحة ويب."
    else {
      val f = cookiePath(c)
      val old = if (f.exists()) f.readLines() else emptyList()
      val fresh = text.lines().filter { it.contains("\t") }
      val keyOf = { l: String -> l.split("\t").let { p -> if (p.size >= 7) p[0] + "|" + p[2] + "|" + p[5] else l } }
      val newKeys = fresh.map(keyOf).toSet()
      val kept = old.filter { it.contains("\t") && !newKeys.contains(keyOf(it)) }
      f.writeText("# Netscape HTTP Cookie File\n" + (kept + fresh).joinToString("\n") + "\n")
      prefs(c).edit().putString("cookiefile", f.absolutePath).apply()
      null
    }
  } catch (e: Throwable) { "فشل استيراد الملف: " + (e.message ?: e.javaClass.simpleName) }

  /** True when a failure message is about needing a signed-in session, so the card can offer the cookie settings. */
  fun needsCookies(msg: String) = msg.contains("تسجيل دخول") || msg.contains("تسجيل الدخول")

  fun clearCookies(c: Context) { cookiePath(c).delete(); prefs(c).edit().remove("cookiefile").apply() }

  /** The imported cookies file, when the user gave one. */
  fun importedCookies(c: Context): File? {
    val p = prefs(c).getString("cookiefile", null) ?: return null
    val f = File(p)
    return if (f.exists() && f.length() > 0) f else null
  }

  /** One line for the settings screen describing the imported cookies. */
  fun cookieInfo(c: Context): String {
    val f = cookiePath(c)
    if (!f.exists() || f.length() == 0L) return "مفيش كوكيز مستوردة. فيديوهات يوتيوب وفيسبوك اللي بتطلب تسجيل دخول محتاجة ملف cookies.txt من متصفح مسجل فيه."
    val lines = try { f.readLines() } catch (_: Throwable) { emptyList<String>() }
    val n = lines.count { it.contains("\t") && !it.startsWith("#") }
    val yt = lines.count { it.contains("youtube.com") }
    val fb = lines.count { it.contains("facebook.com") }
    return "الكوكيز المستوردة شغالة: $n كوكي • يوتيوب: " + (if (yt > 0) "$yt" else "مفيش") + " • فيسبوك: " + (if (fb > 0) "$fb" else "مفيش")
  }

  @Volatile var engineVersion = ""

  private fun refreshVersion() { try { engineVersion = YoutubeDL.getInstance().version(app) ?: "" } catch (_: Throwable) {} }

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
      for (k in 0 until a.length()) {
        val it = Item.from(a.getJSONObject(k))
        if (it.state == "queued" || it.state == "running") { it.state = "paused"; it.error = "" }
        items.add(it)
      }
    } catch (_: Throwable) {}
    val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel(CH, "التحميلات", NotificationManager.IMPORTANCE_LOW))
    initEngine()
  }

  @Synchronized fun save() {
    val a = JSONArray(); items.takeLast(300).forEach { a.put(it.json()) }
    prefs(app).edit().putString("items", a.toString()).apply()
  }

  private fun initEngine() {
    initPool.execute {
      try {
        YoutubeDL.getInstance().init(app)
        hasFfmpeg = engineInstalled(app)
        refreshVersion()
        ready = true; engineStatus = "المحرك جاهز" + (if (engineVersion.isNotBlank()) " • yt-dlp " + engineVersion else ""); changed()
        if (prefs(app).getBoolean("autoresume", true) && pausedItems().isNotEmpty()) main.post { resumeAll(app) }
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
    val before = engineVersion
    engineStatus = "بحدّث المحرك..." + (if (before.isNotBlank()) " (الحالي: $before)" else ""); changed()
    initPool.execute {
      try {
        val r = YoutubeDL.getInstance().updateYoutubeDL(app, YoutubeDL.UpdateChannel.STABLE)
        prefs(app).edit().putLong("upd", System.currentTimeMillis()).apply()
        refreshVersion()
        engineStatus = when {
          r == YoutubeDL.UpdateStatus.DONE && engineVersion.isNotBlank() -> "اتحدّث فعلاً: " + (if (before.isNotBlank()) before + " ← " else "") + engineVersion
          r == YoutubeDL.UpdateStatus.ALREADY_UP_TO_DATE -> "آخر نسخة بالفعل" + (if (engineVersion.isNotBlank()) ": $engineVersion" else "")
          engineVersion.isNotBlank() -> "نتيجة التحديث: $r • النسخة: $engineVersion"
          else -> "نتيجة التحديث: $r"
        }
      } catch (e: Throwable) {
        engineStatus = "فشل التحديث: " + (e.message ?: e.javaClass.simpleName) + " • النسخة الحالية: " + engineVersion.ifBlank { "غير معروفة" }
      }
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

  fun pausedItems() = synchronized(this) { items.filter { it.state == "paused" } }

  /** Continues every paused download from where it stopped (same temp folder, --continue). */
  fun resumeAll(c: Context): Int {
    load(c)
    val p = pausedItems()
    if (p.isEmpty()) return 0
    val ctx = c.applicationContext
    synchronized(this) { p.forEach { it -> it.state = "queued"; it.error = ""; pool.execute { run(it) } } }
    val i = Intent(ctx, DlService::class.java)
    if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
    changed()
    return p.size
  }

  /** Stops everything that is running but keeps it in the list so it can be continued later. */
  fun pauseAll() {
    val act = synchronized(this) { items.filter { it.state == "queued" || it.state == "running" } }
    act.forEach { it ->
      try { YoutubeDL.getInstance().destroyProcessById(it.id) } catch (_: Throwable) {}
      it.state = "paused"
    }
    save(); changed()
  }

  /** Removes finished, failed and canceled rows from the list (files on the phone are untouched). */
  fun clearFinished() {
    val gone = synchronized(this) { items.filter { it.state == "done" || it.state == "failed" || it.state == "canceled" } }
    synchronized(this) { items.removeAll(gone) }
    save(); changed()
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

  fun summary(): Triple<String, Int, String> {
    val act = synchronized(this) { items.filter { it.state == "queued" || it.state == "running" } }
    if (act.isEmpty()) return Triple("", -1, "")
    val r = act.firstOrNull { it.state == "running" }
    val t = if (r != null) r.title.take(40) else "في الانتظار"
    val parts = ArrayList<String>()
    if (r != null) {
      parts.add(r.progress.toInt().toString() + "%")
      if (r.speed.isNotEmpty()) parts.add(r.speed)
      if (r.eta > 0) parts.add("متبقي " + r.eta + "ث")
      if (r.sub.isNotEmpty()) parts.add(r.sub)
    }
    return Triple("${act.size} تحميل: $t", if (r != null) r.progress.toInt() else 0, parts.joinToString(" • "))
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
        // TikTok goes through the app's own reader first; the Python engine is only the fallback.
        if (tiktokNative(it, target, dir)) return
        if (it.state == "paused" || it.state == "canceled") return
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
        if (!found) throw RuntimeException("TIKTOK_FAIL " + (lastErr?.message ?: ""))
      }
      if (!it.playlist && !target.contains("tiktok.com", true)) { try { val j = YoutubeDL.getInstance().getInfo(it.url); if (!j.title.isNullOrBlank()) { it.title = j.title!!; changed() } } catch (_: Throwable) {} }
      val req = YoutubeDLRequest(target)
      req.addOption("-o", dir.absolutePath + (if (it.playlist) "/%(playlist_index)s - %(title).70s.%(ext)s" else "/%(title).80s.%(ext)s"))
      req.addOption(if (it.playlist) "--yes-playlist" else "--no-playlist")
      if (it.playlist) { val lim = prefs(app).getInt("plimit", 0); if (lim > 0) req.addOption("--playlist-items", "1-" + lim) }
      req.addOption("--windows-filenames"); req.addOption("--retries", "10"); req.addOption("--fragment-retries", "10"); req.addOption("--socket-timeout", "30")
      req.addOption("--concurrent-fragments", "4")
      req.addOption("--continue")
      if (prefs(app).getBoolean("usecookies", true)) { val cf = cookiesFor(app, target); if (cf != null) req.addOption("--cookies", cf.absolutePath) }
      else importedCookies(app)?.let { req.addOption("--cookies", it.absolutePath) }
      if (hasFfmpeg && prefs(app).getBoolean("subs", false)) {
        req.addOption("--write-subs"); req.addOption("--sub-langs", "ar.*,en.*"); req.addOption("--embed-subs")
      }
      val afmt = prefs(app).getString("afmt", "mp3") ?: "mp3"
      if (hasFfmpeg) {
        when (it.mode) {
          4 -> { req.addOption("-x"); req.addOption("--audio-format", afmt); req.addOption("-f", "bestaudio/best") }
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
        itemCounter(line)?.let { v -> it.sub = v }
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
      if (it.state != "canceled" && it.state != "paused") { fail(it, explain(e.message ?: "")) }
    } finally {
      // a paused download keeps its temp folder, so continuing it later picks up where it stopped
      if (it.state != "paused") dir.deleteRecursively()
      save(); changed()
    }
  }

  /** Reads a TikTok post straight from the page TikTok serves and downloads it. True when the file is saved. */
  private fun tiktokNative(it: Item, raw: String, dir: File): Boolean {
    val cookie = try { android.webkit.CookieManager.getInstance().getCookie("https://www.tiktok.com/") } catch (_: Throwable) { null }
    var post: TikTok.Post? = null
    for (c in tiktokCandidates(raw)) {
      if (it.state == "paused" || it.state == "canceled") return false
      val html = TikTok.page(c, cookie) ?: continue
      post = TikTok.parse(html, TikTok.idOf(raw))
      if (post != null) break
    }
    val p = post ?: return false
    it.title = p.title
    changed()
    if (p.images.isNotEmpty()) return tiktokImages(it, p, dir, cookie)
    if (it.mode == 4) return tiktokSound(it, p, dir, cookie)
    val stop = { it.state == "paused" || it.state == "canceled" }
    val dest = File(dir, "video.mp4")
    val ok = TikTok.download(TikTok.pick(p, it.mode).map { s -> s.url }, dest, cookie, stop) { done, total ->
      it.progress = if (total > 0) (done * 100f / total) else 0f
      if (total > 0) { it.size = humanSize(total); it.eta = 0 }
      val now = System.currentTimeMillis()
      if (now - lastNotify > 700) { lastNotify = now; changed() }
    }
    if (!ok) return false
    val name = p.title.take(60).trim().ifBlank { "tiktok " + p.id } + ".mp4"
    val uri = saveMedia(dest, name) ?: throw RuntimeException("فشل حفظ الملف في المعرض")
    it.uris.add(uri.toString())
    it.progress = 100f; it.state = "done"; it.time = System.currentTimeMillis()
    notifyDone(it, true)
    return true
  }

  /** Audio-only TikTok download: the post's own sound track, turned into MP3/M4A when the engine is installed. */
  private fun tiktokSound(it: Item, p: TikTok.Post, dir: File, cookie: String?): Boolean {
    if (p.audio.isEmpty()) return false
    val stop = { it.state == "paused" || it.state == "canceled" }
    val dest = File(dir, "sound.m4a")
    val ok = TikTok.download(listOf(p.audio), dest, cookie, stop) { done, total ->
      it.progress = if (total > 0) (done * 100f / total) else 0f
      val now = System.currentTimeMillis()
      if (now - lastNotify > 700) { lastNotify = now; changed() }
    }
    if (!ok) return false
    val afmt = prefs(app).getString("afmt", "mp3") ?: "mp3"
    val enc = if (hasFfmpeg) encodeAudio(app, dest, afmt) else null
    val out = enc ?: dest
    val ext = out.extension.lowercase().ifBlank { "m4a" }
    val name = p.title.take(60).trim().ifBlank { "tiktok " + p.id } + " (صوت)." + ext
    val uri = saveMedia(out, name) ?: throw RuntimeException("فشل حفظ الملف في المعرض")
    enc?.delete()
    it.uris.add(uri.toString())
    it.progress = 100f; it.state = "done"; it.time = System.currentTimeMillis()
    notifyDone(it, true)
    return true
  }

  /** TikTok photo posts: every picture, plus the sound when the post has one. */
  private fun tiktokImages(it: Item, p: TikTok.Post, dir: File, cookie: String?): Boolean {
    val stop = { it.state == "paused" || it.state == "canceled" }
    val total = p.images.size + (if (p.audio.isNotEmpty()) 1 else 0)
    var n = 0
    p.images.forEachIndexed { i, u ->
      if (stop()) return false
      val f = File(dir, "img" + i + ".jpg")
      if (TikTok.download(listOf(u), f, cookie, stop) { _, _ -> }) {
        saveMedia(f, p.title.take(50) + " " + (i + 1) + ".jpg")?.let { uri -> it.uris.add(uri.toString()) }
      }
      n++; it.progress = n * 100f / total; changed()
    }
    if (p.audio.isNotEmpty()) {
      val a = File(dir, "sound.m4a")
      if (TikTok.download(listOf(p.audio), a, cookie, stop) { _, _ -> }) {
        saveMedia(a, p.title.take(50) + ".m4a")?.let { uri -> it.uris.add(uri.toString()) }
      }
      n++
    }
    if (it.uris.isEmpty()) return false
    it.progress = 100f; it.state = "done"; it.time = System.currentTimeMillis()
    notifyDone(it, true)
    return true
  }

  /** Runs the bundled ffmpeg on an audio file and returns the encoded result in the cache folder, or null. */
  private fun encodeAudio(c: Context, input: File, format: String): File? {
    val ff = ffmpegBin(c) ?: return null
    val ext = if (format == "m4a") "m4a" else "mp3"
    val out = File(c.cacheDir, "conv-out." + ext)
    out.delete()
    return try {
      val cmd = if (ext == "mp3")
        arrayOf(ff.absolutePath, "-y", "-i", input.absolutePath, "-vn", "-acodec", "libmp3lame", "-q:a", "2", out.absolutePath)
      else
        arrayOf(ff.absolutePath, "-y", "-i", input.absolutePath, "-vn", "-c:a", "aac", "-b:a", "192k", out.absolutePath)
      val pr = ProcessBuilder(*cmd).redirectErrorStream(true).start()
      pr.inputStream.bufferedReader().readText()
      if (pr.waitFor() == 0 && out.exists() && out.length() > 0) out else null
    } catch (_: Throwable) { null }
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
      m.contains("sign in to confirm") || m.contains("login_required") || m.contains("confirm your age") || m.contains("age-restricted") || m.contains("age restricted") ->
        "يوتيوب رفض الفيديو من غير تسجيل دخول. ده بيحصل مع الفيديوهات المقيدة بالسن أو اللي يوتيوب بيرفع عليها تحقق، ومش عيب في التطبيق. الحل: اضغط «تسجيل الدخول» تحت، سجّل دخولك مرة واحدة وبعدين اضغط إعادة. باقي فيديوهات يوتيوب بتتحمل عادي."
      m.contains("sign in") || m.contains("log in") || m.contains("login") || m.contains("cookies") || m.contains("confirm you") ->
        "الفيديو ده محتاج تسجيل دخول (فيسبوك/إنستجرام وغيرهم بيطلبوه للفيديوهات اللي مش عامة أو لما بيشكوا إنك روبوت). الحل: اضغط «تسجيل الدخول» تحت، سجّل دخولك مرة واحدة، وبعدين اضغط إعادة. (أو الإعدادات ← «تسجيل الدخول للمواقع»)."
      m.contains("private") -> "الفيديو خاص ومينفعش يتحمل."
      m.contains("tiktok_fail") -> "تيك توك مردّش بالفيديو. اتأكد إن الفيديو عام (مش خاص) وإن الرابط مفتوح، وجرب تاني بعد شوية. لو بيفضل يفشل، افتح الفيديو من أيقونة TikTok جوه التطبيق وسجّل دخول مرة واحدة وبعدين حمّله."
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

  private fun saveMedia(f: File, name: String = f.name): Uri? {
    val audio = isAudio(name); val img = isImage(name)
    if (Build.VERSION.SDK_INT >= 29) {
      val v = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, name); put(MediaStore.MediaColumns.MIME_TYPE, mime(name))
        put(MediaStore.MediaColumns.RELATIVE_PATH, (if (audio) Environment.DIRECTORY_MUSIC else if (img) Environment.DIRECTORY_PICTURES else Environment.DIRECTORY_MOVIES) + "/matube")
      }
      val coll = if (audio) MediaStore.Audio.Media.EXTERNAL_CONTENT_URI else if (img) MediaStore.Images.Media.EXTERNAL_CONTENT_URI else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
      val u = app.contentResolver.insert(coll, v) ?: return null
      app.contentResolver.openOutputStream(u)!!.use { o -> f.inputStream().use { i -> i.copyTo(o) } }
      return u
    } else {
      val d = File(Environment.getExternalStoragePublicDirectory(if (audio) Environment.DIRECTORY_MUSIC else if (img) Environment.DIRECTORY_PICTURES else Environment.DIRECTORY_MOVIES), "matube").apply { mkdirs() }
      val t = File(d, name); f.copyTo(t, true)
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
  fun modeLabel(mode: Int, full: Boolean, afmt: String = "mp3"): String = when (mode) {
    4 -> if (full) afmt.uppercase() else "صوت"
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

  /** The ffmpeg binary that comes with the engine package, or null when the full engine is not installed. */
  fun ffmpegBin(c: Context): File? {
    val base = File(c.noBackupFilesDir, "youtubedl-android/packages/ffmpeg")
    val direct = File(base, "usr/bin/ffmpeg")
    if (direct.exists()) return direct
    return try {
      base.walkTopDown().firstOrNull { it.isFile && it.name == "ffmpeg" }
    } catch (_: Throwable) { null }
  }

  /** Pulls the sound out of a saved video into the music folder, without re-downloading anything. Returns the new file name, or an error message. */
  fun convertToAudio(c: Context, m: Media, format: String, onStep: (String) -> Unit): String {
    load(c)
    if (ffmpegBin(c) == null) return "التحويل محتاج المحرك الكامل. ثبّت «matube engine 1» و«matube engine 2» وفعّلهم من الإعدادات الأول."
    val ext = if (format == "m4a") "m4a" else "mp3"
    val tmpIn = File(c.cacheDir, "conv-in")
    val tmpOut = File(c.cacheDir, "conv-out." + ext)
    try {
      onStep("بقرا الملف...")
      val opened = c.contentResolver.openInputStream(m.uri)
      if (opened == null) return "مقدرتش أفتح الملف."
      opened.use { i -> tmpIn.outputStream().use { o -> i.copyTo(o) } }
      if (tmpIn.length() == 0L) return "الملف فاضي أو مش مقروء."
      onStep("بحوّل الصوت (ممكن ياخد شوية)...")
      val enc = encodeAudio(c, tmpIn, ext) ?: return "فشل التحويل. جرب جودة تانية أو اتأكد إن المحرك متثبت."
      onStep("بحفظ الملف...")
      val name = m.name.substringBeforeLast('.').take(70) + " (صوت)." + ext
      val named = File(c.cacheDir, name)
      enc.copyTo(named, true)
      enc.delete()
      val uri = saveMedia(named, name)
      named.delete()
      return if (uri == null) "مقدرتش أحفظ الملف في المعرض." else name
    } catch (e: Throwable) {
      return "فشل التحويل: " + (e.message ?: e.javaClass.simpleName)
    } finally { tmpIn.delete(); tmpOut.delete() }
  }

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
