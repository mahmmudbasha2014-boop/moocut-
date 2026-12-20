package app.mahmoud.downloader

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.content.res.ColorStateList
import android.widget.*
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable

class Main : Activity() {
  // Palette and shapes come from Theme.kt, which copies OpenTubeX's own tokens.
  val sk by lazy { Skin(this) }
  private val red = T.accent
  private val dark = T.primary
  private val bg = T.bg
  private var src = Sources.YOUTUBE
  private var results: List<Entry> = emptyList()
  private var searching = false
  private val found = HashMap<String, List<Entry>>()
  private val inflight = HashSet<String>()
  private lateinit var homeBody: LinearLayout
  private lateinit var subsBody: LinearLayout
  private lateinit var moreBody: LinearLayout
  private lateinit var navSubs: LinearLayout
  private lateinit var navMore: LinearLayout
  private lateinit var navDlBadge: TextView
  private lateinit var topBar: LinearLayout
  private lateinit var searchRow: LinearLayout
  private val urlRe = Regex("https?://[^\\s]+")

  private lateinit var searchBox: EditText
  private lateinit var home: ScrollView
  private lateinit var browserPane: FrameLayout
  private lateinit var web: WebView
  private lateinit var webTitle: TextView
  private lateinit var dlPane: ScrollView
  private lateinit var dlList: LinearLayout
  private lateinit var setPane: ScrollView
  private lateinit var clipCard: LinearLayout
  private lateinit var clipText: TextView
  private lateinit var engCard: TextView
  private lateinit var engBtn: View
  private lateinit var engState: TextView
  private lateinit var navHome: LinearLayout
  private lateinit var navDl: LinearLayout
  private lateinit var navFiles: LinearLayout
  private lateinit var navSet: LinearLayout
  private lateinit var filesPane: ScrollView
  private lateinit var subsPane: ScrollView
  private lateinit var morePane: ScrollView
  private lateinit var filesGrid: LinearLayout
  private lateinit var filesHead: TextView
  private val thumbCache = HashMap<String, android.graphics.Bitmap>()
  private var clipUrlSeen = ""
  private var curClip: String? = null
  private var tab = 0
  private var dirty = false
  private lateinit var filesSearch: EditText
  private lateinit var filesPlaceholder: TextView
  private lateinit var filesChips: LinearLayout
  private var filesQuery = ""
  private var filesKind = -1
  private var filesSort = Core.SORT_NEW
  private var filesLimit = 60
  private lateinit var threadsTxt: TextView

  private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
  private fun grad(r: Int) = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(T.primaryHover, T.primary)).apply { cornerRadius = dp(r).toFloat() }
  private fun rip(content: android.graphics.drawable.Drawable, mask: Int = 22) = RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), content, round(Color.WHITE, mask))
  private fun ic(res: Int, tint: Int, size: Int = 20) = ImageView(this).apply { setImageResource(res); imageTintList = ColorStateList.valueOf(tint); layoutParams = LinearLayout.LayoutParams(dp(size), dp(size)) }
  /** Filled accent pill (OpenTubeX's Subscribe shape) or a quiet surface pill. */
  private fun pill(t: String, iconRes: Int, filled: Boolean = true, h: Int = 44, onClick: () -> Unit): LinearLayout {
    val fg = if (filled) Color.WHITE else T.text
    return LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; minimumHeight = dp(h); isClickable = true; isFocusable = true
      setPadding(dp(16), 0, dp(16), 0)
      background = rip(if (filled) round(T.primary, 22) else round(T.card2, 22, T.divider), 22)
      if (iconRes != 0) addView(ic(iconRes, fg, 18).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(6) })
      addView(TextView(this@Main).apply { text = t; textSize = 13f; setTextColor(fg); setTypeface(null, Typeface.BOLD); gravity = Gravity.CENTER })
      setOnClickListener { onClick() }
    }
  }
  private fun round(color: Int, r: Int, stroke: Int = 0) = GradientDrawable().apply { setColor(color); cornerRadius = dp(r).toFloat(); if (stroke != 0) setStroke(dp(1), stroke) }

  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    Core.migrateKeys(this)
    Core.load(this)
    window.statusBarColor = T.bg
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); layoutDirection = View.LAYOUT_DIRECTION_RTL; textDirection = View.TEXT_DIRECTION_RTL }

    // Top app bar: OpenTubeX's phone header layout — logo, dark search field, actions.
    val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(T.bg); setPadding(dp(14), dp(10), dp(6), dp(10)) }
    searchRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; background = round(T.search, 22); setPadding(dp(14), 0, dp(4), 0) }
    searchBox = EditText(this).apply {
      hint = "ابحث أو الصق رابط"; setSingleLine(true); background = null; setPadding(0, 0, 0, 0); textSize = 15f
      setTextColor(T.text); setHintTextColor(T.text3)
      textDirection = View.TEXT_DIRECTION_ANY_RTL; imeOptions = EditorInfo.IME_ACTION_SEARCH
      setOnEditorActionListener { _, a, e -> if (a == EditorInfo.IME_ACTION_SEARCH || (e != null && e.keyCode == KeyEvent.KEYCODE_ENTER)) { submitSearch(); true } else false }
    }
    searchRow.addView(searchBox, LinearLayout.LayoutParams(0, dp(44), 1f))
    searchRow.addView(sk.iconButton(R.drawable.ic_search, T.text, 38, 20) { submitSearch() })
    top.addView(searchRow, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(0, 0, dp(4), 0) })
    top.addView(sk.iconButton(R.drawable.ic_tune, T.text, 40, 22) { show(4) })
    topBar = top
    root.addView(top)

    val frame = FrameLayout(this)
    buildHome(); buildBrowser(); buildDownloads(); buildSettings(); buildFiles(); buildSubs(); buildMore()
    frame.addView(home); frame.addView(browserPane); frame.addView(dlPane); frame.addView(setPane); frame.addView(filesPane); frame.addView(subsPane); frame.addView(morePane)
    root.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f))

    val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(T.sideNav); setPadding(0, dp(6), 0, dp(8)); elevation = dp(8).toFloat() }
    fun navItem(t: String, icon: Int, i: Int): LinearLayout {
      val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; isClickable = true; background = rip(round(Color.TRANSPARENT, 18), 18); setOnClickListener { show(i) } }
      val pillBox = FrameLayout(this).apply { tag = "pill"; addView(ic(icon, T.text2, 22).apply { tag = "i" }, FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)) }
      l.addView(pillBox, LinearLayout.LayoutParams(dp(52), dp(30)))
      l.addView(TextView(this).apply { text = t; textSize = 11f; tag = "t"; gravity = Gravity.CENTER; setTextColor(T.text3); setPadding(0, dp(3), 0, 0) })
      return l
    }
    navHome = navItem("الرئيسية", R.drawable.ic_home, 0)
    navSubs = navItem("المتابعة", R.drawable.ic_subs, 1)
    navDl = navItem("التنزيلات", R.drawable.ic_download, 2)
    navFiles = navItem("ملفاتي", R.drawable.ic_folder, 3)
    navMore = navItem("المزيد", R.drawable.ic_more, 4)
    navDlBadge = navDl.findViewWithTag("t")
    nav.addView(navHome, LinearLayout.LayoutParams(0, -2, 1f)); nav.addView(navSubs, LinearLayout.LayoutParams(0, -2, 1f))
    nav.addView(navDl, LinearLayout.LayoutParams(0, -2, 1f)); nav.addView(navFiles, LinearLayout.LayoutParams(0, -2, 1f)); nav.addView(navMore, LinearLayout.LayoutParams(0, -2, 1f))
    root.addView(nav)
    setContentView(root)
    handleIntent(intent)
    show(if (intent.getIntExtra("tab", 0) == 1) 2 else 0)
    when (intent.getStringExtra("shortcut")) {
      "paste" -> window.decorView.post { pasteFromClipboard() }
      "files" -> show(3)
      "dl" -> show(2)
    }
  }

  // ---------- pages ----------
  private fun buildHome() {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    clipCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(T.primaryDim, 14); setPadding(dp(14), dp(10), dp(14), dp(10)); visibility = View.GONE }
    clipText = TextView(this).apply { text = "لقيت رابط منسوخ"; setTextColor(T.primaryDimText); setTypeface(null, Typeface.BOLD) }
    clipCard.addView(clipText)
    clipCard.addView(pill("تحميل الرابط ده", R.drawable.ic_download) { curClip?.let { u -> sheet(u, u) } }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(8) })
    col.addView(clipCard, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), dp(8), dp(14), 0) })
    homeBody = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(homeBody)
    home = ScrollView(this).apply { addView(col) }
    renderHome()
  }

  /** Home: source chips, then what that source has right now — OpenTubeX's phone home layout. */
  private val failed = HashSet<String>()
  private val asked = HashSet<String>()

  private fun renderHome() {
    if (!this::homeBody.isInitialized) return
    homeBody.removeAllViews()

    val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(16), dp(10), dp(16), dp(6)) }
    head.addView(sk.icon(Sources.iconOf(src), T.accent, 24).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(10) })
    head.addView(sk.text(if (results.isEmpty()) Sources.label(src) else "نتايج: " + searchBox.text.toString().trim(), 23f, T.text, bold = true), LinearLayout.LayoutParams(0, -2, 1f))
    head.addView(sk.iconButton(R.drawable.ic_refresh, T.text2, 36, 20) { asked.add(src); failed.remove(src); found.remove(src); results = emptyList(); renderHome() })
    homeBody.addView(head)

    // Source chips wrap three to a row, so the first and last are never cut off.
    val chipRows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(12), dp(6)) }
    Sources.order.chunked(3).forEach { group ->
      val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
      group.forEach { sc ->
        r.addView(sk.chip(Sources.label(sc), sc == src) { src = sc; results = emptyList(); renderHome() }, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) })
      }
      repeat(3 - group.size) { r.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f)) }
      chipRows.addView(r)
    }
    homeBody.addView(chipRows)

    val list: List<Entry> = when {
      results.isNotEmpty() -> results
      else -> found[src] ?: emptyList()
    }

    if (searching || (inflight.contains(src) && list.isEmpty())) {
      homeBody.addView(sk.text("بجيب اللي على " + Sources.label(src) + "…", 14f, T.text3).apply { setPadding(dp(18), dp(20), dp(18), 0) })
      return
    }

    if (list.isNotEmpty()) {
      if (results.isEmpty()) homeBody.addView(sk.text("مقترح على " + Sources.label(src), 13f, T.text3).apply { setPadding(dp(18), dp(2), dp(18), dp(8)) })
      homeBody.addView(grid(list))
    } else if (src == Sources.RSS) {
      val hint = sk.card(16).apply { setPadding(dp(16), dp(16), dp(16), dp(16)) }
      hint.addView(sk.text("فيدات RSS والبوكاست", 16f, T.text, bold = true))
      hint.addView(sk.text("ضيف فيد من صفحة المتابعة، وهتلاقي حلقاته هنا وفي المتابعة.", 13f, T.text3).apply { setPadding(0, dp(8), 0, dp(12)) })
      hint.addView(pill("افتح المتابعة", R.drawable.ic_subs, false) { show(1) }, LinearLayout.LayoutParams(-1, dp(44)))
      homeBody.addView(hint, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), dp(4), dp(14), dp(10)) })
    } else if (failed.contains(src) && asked.contains(src)) {
      val hint = sk.card(16).apply { setPadding(dp(16), dp(16), dp(16), dp(16)) }
      hint.addView(sk.text("مفيش نتايج من " + Sources.label(src), 16f, T.text, bold = true))
      hint.addView(sk.text("النت مش راجع حاليًا. تقدر تفتح الموقع جوه التطبيق أو تلصق رابط في شريط البحث فوق وتحمّله.", 13f, T.text3).apply { setPadding(0, dp(8), 0, dp(12)) })
      hint.addView(pill("فتح موقع " + Sources.label(src), 0, false) {
        val u = when (src) {
          Sources.YOUTUBE -> "https://m.youtube.com"
          Sources.TWITCH -> "https://m.twitch.tv"
          Sources.SOUNDCLOUD -> "https://m.soundcloud.com"
          Sources.PEERTUBE -> "https://sepiasearch.org"
          Sources.PODCAST -> "https://www.podcastindex.org"
          else -> "https://feeds.simplecast.com/54nAGcIl"
        }
        openBrowser(u)
      }, LinearLayout.LayoutParams(-1, dp(44)))
      homeBody.addView(hint, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), dp(4), dp(14), dp(10)) })
    } else {
      val hint = sk.card(16).apply { setPadding(dp(16), dp(16), dp(16), dp(16)) }
      hint.addView(sk.text("ابدأ من هنا", 17f, T.text, bold = true))
      hint.addView(sk.text("الصق لينك في شريط البحث فوق وتحمّله على طول، أو اختار مصدر من فوق وشوف اللي عليه.", 13f, T.text3).apply { setPadding(0, dp(8), 0, dp(12)) })
      hint.addView(pill("افتح موقع " + Sources.label(src), 0, false) {
        val u = when (src) {
          Sources.YOUTUBE -> "https://m.youtube.com"
          Sources.TWITCH -> "https://m.twitch.tv"
          Sources.SOUNDCLOUD -> "https://m.soundcloud.com"
          Sources.PEERTUBE -> "https://sepiasearch.org"
          Sources.PODCAST -> "https://www.podcastindex.org"
          else -> "https://feeds.simplecast.com/54nAGcIl"
        }
        openBrowser(u)
      }, LinearLayout.LayoutParams(-1, dp(44)))
      homeBody.addView(hint, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), dp(4), dp(14), dp(10)) })
    }

    // Always something from his own phone: what finished downloading lately.
    val done = synchronized(Core) { ArrayList(Core.items.filter { it.state == "done" }) }.takeLast(4).reversed()
    if (done.isNotEmpty() && results.isEmpty()) {
      homeBody.addView(sk.section("آخر تحميلاتك", R.drawable.ic_download))
      done.forEach { it2 ->
        homeBody.addView(recentRow(it2), LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), 0, dp(14), dp(6)) })
      }
    }

    val subs = Sources.subs(this)
    if (subs.isNotEmpty() && results.isEmpty()) {
      homeBody.addView(sk.section("متابعاتك", R.drawable.ic_subs))
      subs.take(4).forEach { e ->
        homeBody.addView(subRow(e), LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), 0, dp(14), dp(6)) })
      }
    }
    homeBody.addView(View(this), LinearLayout.LayoutParams(-1, dp(12)))

    if (results.isEmpty() && found[src] == null) discover(src)
  }

  /** Loads what the source shows by default, off the UI thread. */
  private fun discover(source: String) {
    if (inflight.contains(source) || found.containsKey(source)) return
    // only a source the person asked for may report a failure; the first open never does
    inflight.add(source)
    Thread {
      var ok = true
      val r = try { Sources.discover(source) } catch (_: Throwable) { ok = false; emptyList<Entry>() }
      runOnUiThread {
        inflight.remove(source)
        found[source] = r
        if (!ok) failed.add(source)
        if (src == source && results.isEmpty()) renderHome()
      }
    }.start()
  }

  private fun grid(list: List<Entry>): View {
    val g = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(2), dp(10), dp(8)) }
    list.chunked(2).forEach { pair ->
      val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
      pair.forEach { e -> row.addView(resultCard(e), LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(10)) }) }
      if (pair.size == 1) row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
      g.addView(row)
    }
    return g
  }

  /** A finished download, shown on home so the screen always has something real on it. */
  private fun recentRow(item: Item): View {
    val row = sk.card(14).apply { setPadding(dp(12), dp(10), dp(12), dp(10)) }
    val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    top.addView(sk.iconTile(R.drawable.ic_play, T.primaryDimText).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(12) })
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(sk.text(item.title, 14f, T.text, bold = true, maxLines = 1))
    col.addView(sk.text(Core.hostOf(item.url) + " • " + Core.humanSize(item.size.toLongOrNull() ?: 0L), 11.5f, T.text3, maxLines = 1))
    top.addView(col, LinearLayout.LayoutParams(0, -2, 1f))
    top.addView(sk.iconButton(R.drawable.ic_play, T.text, 36, 20) { play(item) })
    row.addView(top)
    row.setOnClickListener { play(item) }
    return row
  }

  private fun resultCard(e: Entry): View {
    val c = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val thumbBox = FrameLayout(this)
    val th = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP; background = round(T.card2, 12) }
    thumbBox.addView(th, FrameLayout.LayoutParams(-1, dp(96)))
    Img.load(e.thumb, th)
    if (e.duration.isNotEmpty()) {
      thumbBox.addView(TextView(this).apply {
        text = e.duration; textSize = 11f; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD)
        setPadding(dp(6), dp(2), dp(6), dp(2)); background = round(Color.parseColor("#CC000000"), 6)
      }, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, dp(6), dp(6)) })
    }
    c.addView(thumbBox)
    c.addView(sk.text(e.title, 14f, T.text, maxLines = 2).apply { setPadding(0, dp(8), 0, 0) })
    val sub = (if (e.channel.isNotEmpty()) e.channel + " • " else "") + Sources.label(e.source)
    c.addView(sk.text(sub, 12f, T.text3, maxLines = 1).apply { setPadding(0, dp(3), 0, 0) })
    val acts = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(6), 0, 0) }
    acts.addView(pill("تحميل", R.drawable.ic_download, false, 32) { sheet(e.url, e.title) }, LinearLayout.LayoutParams(-2, dp(34)).apply { marginEnd = dp(6) })
    acts.addView(sk.iconButton(if (Sources.isSubbed(this, e.url)) R.drawable.ic_subs else R.drawable.ic_subs, if (Sources.isSubbed(this, e.url)) T.accent else T.text3, 34, 18) {
      val on = Sources.toggleSub(this, e)
      Toast.makeText(this, if (on) "اتضاف للمتابعة" else "اتشال من المتابعة", Toast.LENGTH_SHORT).show()
      renderHome()
    })
    c.addView(acts)
    c.setOnClickListener { sheet(e.url, e.title) }
    return c
  }

  // ---------- subscriptions ----------
  private fun buildSubs() {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    subsBody = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(subsBody)
    subsPane = ScrollView(this).apply { addView(col); visibility = View.GONE }
    renderSubs()
  }

  private fun renderSubs() {
    if (!this::subsBody.isInitialized) return
    subsBody.removeAllViews()
    val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(14), dp(10), dp(14), dp(6)) }
    head.addView(sk.icon(R.drawable.ic_subs, T.accent, 24).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(10) })
    head.addView(sk.text("المتابعة", 24f, T.text, bold = true), LinearLayout.LayoutParams(0, -2, 1f))
    head.addView(sk.iconButton(R.drawable.ic_search, T.text2, 36, 20) { show(0) })
    subsBody.addView(head)
    val list = Sources.subs(this)
    subsBody.addView(sk.text("متابعاتك محفوظة على تليفونك بس — مفيش حساب ولا تسجيل دخول.", 12.5f, T.text3).apply { setPadding(dp(16), 0, dp(16), dp(10)) })
    if (list.isEmpty()) {
      val hint = sk.card(16).apply { setPadding(dp(16), dp(16), dp(16), dp(16)) }
      hint.addView(sk.text("لسه مش متابع حاجة", 16f, T.text, bold = true))
      hint.addView(sk.text("من نتيجة بحث، اضغط أيقونة الجرس عشان تتابع القناة أو الفيد. أو ضيف فيد RSS أو بودكاست بالرابط.", 13f, T.text3).apply { setPadding(0, dp(8), 0, 0) })
      subsBody.addView(hint, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), 0, dp(14), 0) })
      return
    }
    list.forEach { e -> subsBody.addView(subRow(e), LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), 0, dp(14), dp(8)) }) }
  }

  /** One followed channel or feed. */
  private fun subRow(e: Entry): View {
    val row = sk.card(14).apply { setPadding(dp(12), dp(12), dp(12), dp(12)) }
    val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    val th = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP; background = round(T.card2, 10) }
    Img.load(e.thumb, th)
    top.addView(th, LinearLayout.LayoutParams(dp(44), dp(44)).apply { marginEnd = dp(12) })
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(sk.text(e.title, 15f, T.text, bold = true, maxLines = 2))
    col.addView(sk.text(Sources.label(e.source) + (if (e.channel.isNotEmpty()) " • " + e.channel else ""), 12f, T.text3, maxLines = 1))
    top.addView(col, LinearLayout.LayoutParams(0, -2, 1f))
    row.addView(top)
    val acts = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(10), 0, 0) }
    acts.addView(pill("فتح الحلقات", R.drawable.ic_playlist, false, 34) { openFeed(e) }, LinearLayout.LayoutParams(-2, dp(36)).apply { marginEnd = dp(8) })
    acts.addView(pill("فتح الرابط", 0, false, 34) { openBrowser(e.url) }, LinearLayout.LayoutParams(-2, dp(36)).apply { marginEnd = dp(8) })
    acts.addView(pill("إلغاء المتابعة", 0, false, 34) {
      Sources.toggleSub(this, e); renderSubs(); renderHome()
    }, LinearLayout.LayoutParams(-2, dp(36)))
    row.addView(acts)
    return row
  }

  /** Opens a followed feed: an RSS/podcast feed lists its episodes, a channel opens its page. */
  private fun openFeed(e: Entry) {
    if (e.source != Sources.RSS && e.source != Sources.PODCAST) { openBrowser(e.url); return }
    Toast.makeText(this, "بجيب الحلقات…", Toast.LENGTH_SHORT).show()
    Thread {
      val (title, items) = try { Sources.feed(e.url) } catch (_: Throwable) { Pair("", emptyList<Entry>()) }
      runOnUiThread {
        if (items.isEmpty()) { Toast.makeText(this, "الفيد مش راجع حلقات. جرّب تفتحه في المتصفح.", Toast.LENGTH_LONG).show(); return@runOnUiThread }
        results = items.map { it.copy(source = e.source, channel = title.ifBlank { e.title }) }
        src = e.source
        show(0); renderHome()
      }
    }.start()
  }

  /** Search one source on a background thread and fill the home grid. */
  private fun search(source: String, q: String) {
    if (q.isBlank()) { Toast.makeText(this, "اكتب كلمة للبحث", Toast.LENGTH_SHORT).show(); return }
    searching = true; results = emptyList(); src = source; show(0); renderHome()
    Thread {
      val r = Sources.search(source, q)
      runOnUiThread {
        searching = false; results = r; renderHome()
        asked.add(source)
        if (r.isEmpty()) Toast.makeText(this, "مفيش نتايج في " + Sources.label(source) + ". جرّب كلمة تانية أو افتح الموقع.", Toast.LENGTH_LONG).show()
      }
    }.start()
  }

  @android.annotation.SuppressLint("SetJavaScriptEnabled")
  private fun buildBrowser() {
    browserPane = FrameLayout(this).apply { visibility = View.GONE; setBackgroundColor(T.bg) }
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(T.bg); setPadding(dp(8), dp(4), dp(8), dp(4)) }
    bar.addView(FrameLayout(this).apply { background = rip(round(Color.TRANSPARENT, 20), 20); isClickable = true; addView(ic(R.drawable.ic_close, red, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)); setOnClickListener { closeBrowser() } }, LinearLayout.LayoutParams(dp(40), dp(40)))
    webTitle = TextView(this).apply { maxLines = 1; textSize = 13f; setTextColor(T.text2); textDirection = View.TEXT_DIRECTION_LTR }
    bar.addView(webTitle, LinearLayout.LayoutParams(0, -2, 1f))
    bar.addView(FrameLayout(this).apply { background = rip(round(Color.TRANSPARENT, 20), 20); isClickable = true; addView(ic(R.drawable.ic_refresh, red, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)); setOnClickListener { web.reload() } }, LinearLayout.LayoutParams(dp(40), dp(40)))
    col.addView(bar)
    web = WebView(this)
    web.settings.javaScriptEnabled = true; web.settings.domStorageEnabled = true; web.settings.mediaPlaybackRequiresUserGesture = true
    CookieManager.getInstance().setAcceptCookie(true)
    web.settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
    web.settings.loadWithOverviewMode = true; web.settings.useWideViewPort = true; web.settings.setSupportZoom(true); web.settings.builtInZoomControls = true; web.settings.displayZoomControls = false
    web.settings.userAgentString = "Mozilla/5.0 (Linux; Android 13; Redmi Note 11) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
    CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
    web.webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(v: WebView, r: android.webkit.WebResourceRequest): Boolean {
        val sc = r.url.scheme ?: return false
        if (sc == "http" || sc == "https" || sc == "about" || sc == "data" || sc == "blob") return false
        // app deep links (intent://, fb://, vnd.youtube:) are ignored: stay inside matube
        if (sc == "intent") { try { val i = android.content.Intent.parseUri(r.url.toString(), android.content.Intent.URI_INTENT_SCHEME); i.getStringExtra("browser_fallback_url")?.let { v.loadUrl(it) } } catch (_: Exception) {} }
        return true
      }
      override fun onPageFinished(v: WebView, u: String?) { webTitle.text = u ?: "" }
      override fun onReceivedError(v: WebView, r: android.webkit.WebResourceRequest, e: android.webkit.WebResourceError) {
        if (r.isForMainFrame) {
          val u = r.url.toString().replace("<", "").replace("\"", "")
          v.loadDataWithBaseURL(null, "<html dir=rtl><body style='font-family:sans-serif;text-align:center;padding:40px;color:#444'><h2 style='color:#E53935'>الصفحة ماتفتحتش</h2><p>اتأكد من النت وجرب تاني.</p><p style='font-size:12px;color:#999;direction:ltr'>" + u + "<br>" + e.description + "</p><p><a href=\"" + u + "\" style='color:#E53935;font-size:18px'>إعادة المحاولة</a></p></body></html>", "text/html", "utf-8", null)
        }
      }
      override fun onReceivedSslError(v: WebView, h: android.webkit.SslErrorHandler, e: android.net.http.SslError) { h.cancel() }
    }
    web.webChromeClient = WebChromeClient()
    col.addView(web, LinearLayout.LayoutParams(-1, -1))
    browserPane.addView(col)
    val fab = FrameLayout(this).apply { background = rip(grad(30).apply { shape = GradientDrawable.OVAL; gradientType = GradientDrawable.LINEAR_GRADIENT }, 30); elevation = dp(8).toFloat(); isClickable = true
      addView(ic(R.drawable.ic_download, Color.WHITE, 28), FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER))
      setOnClickListener { val u = web.url ?: return@setOnClickListener; sheet(u, web.title ?: u) } }
    browserPane.addView(fab, FrameLayout.LayoutParams(dp(60), dp(60), Gravity.BOTTOM or Gravity.START).apply { setMargins(dp(18), 0, 0, dp(22)) })
  }

  private fun buildDownloads() {
    dlList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(10), dp(10), dp(10)) }
    dlPane = ScrollView(this).apply { addView(dlList); visibility = View.GONE }
  }

  // ---------- files tab ----------
  private fun buildFiles() {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(10), dp(10), dp(10)) }
    filesSearch = EditText(this).apply {
      setSingleLine(true); textSize = 14f; setTextColor(T.text); setHintTextColor(T.text3); background = round(T.search, 18); setPadding(dp(12), 0, dp(14), 0)
      val icon = resources.getDrawable(R.drawable.ic_search, null).mutate()
      icon.setTint(Color.parseColor("#AAAAAA")); icon.setBounds(0, 0, dp(18), dp(18))
      setCompoundDrawablesRelative(icon, null, null, null); compoundDrawablePadding = dp(8)
      addTextChangedListener(object : android.text.TextWatcher {
        override fun afterTextChanged(s: android.text.Editable?) {
          filesQuery = s?.toString().orEmpty(); filesLimit = 60
          if (this@Main::filesPlaceholder.isInitialized) filesPlaceholder.visibility = if (filesQuery.isEmpty()) View.VISIBLE else View.GONE
          renderFiles()
        }
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
      })
    }
    val searchWrap = FrameLayout(this)
    searchWrap.addView(filesSearch, FrameLayout.LayoutParams(-1, dp(42)))
    filesPlaceholder = TextView(this).apply {
      text = "ابحث باسم الملف"; textSize = 14f; setTextColor(Color.parseColor("#999999")); gravity = Gravity.CENTER_VERTICAL
      setPaddingRelative(dp(44), 0, dp(14), 0); isClickable = false
    }
    searchWrap.addView(filesPlaceholder, FrameLayout.LayoutParams(-1, dp(42)))
    col.addView(searchWrap, LinearLayout.LayoutParams(-1, dp(42)))
    filesChips = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(8), 0, dp(4)) }
    col.addView(filesChips)
    filesHead = TextView(this).apply { setPadding(dp(6), dp(4), dp(6), dp(8)); setTextColor(T.text2); textSize = 13f }
    col.addView(filesHead)
    filesGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(filesGrid)
    filesPane = ScrollView(this).apply { addView(col); visibility = View.GONE }
  }

  private fun sortName() = when (filesSort) {
    Core.SORT_OLD -> "الأقدم"
    Core.SORT_BIG -> "الأكبر"
    Core.SORT_NAME -> "الاسم"
    else -> "الأحدث"
  }

  private fun renderChips() {
    filesChips.removeAllViews()
    val types = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    listOf("الكل" to -1, "فيديو" to 0, "صوت" to 1, "صور" to 2).forEach { (n, k) ->
      types.addView(pill(n, 0, filesKind == k, 32) { filesKind = k; filesLimit = 60; renderFiles() }, LinearLayout.LayoutParams(0, dp(34), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
    }
    filesChips.addView(types, LinearLayout.LayoutParams(-1, -2))
    val sortRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    sortRow.addView(pill("الترتيب: " + sortName(), R.drawable.ic_tune, false, 32) { pickSort() }, LinearLayout.LayoutParams(dp(150), dp(34)).apply { setMargins(dp(2), dp(6), dp(2), 0) })
    filesChips.addView(sortRow, LinearLayout.LayoutParams(-1, -2))
  }

  private fun pickSort() {
    val opts = arrayOf("الأحدث", "الأقدم", "الأكبر حجمًا", "الاسم")
    AlertDialog.Builder(this).setTitle("ترتيب الملفات").setSingleChoiceItems(opts, filesSort) { d, i ->
      filesSort = i; filesLimit = 60; d.dismiss(); renderFiles()
    }.show()
  }

  private fun mediaCell(m: Core.Media, w: Int): View {
    val cell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(3), dp(3), dp(3), dp(3)); isClickable = true }
    val th = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP; background = round(if (m.kind == 1) Color.parseColor("#FCE4EC") else Color.parseColor("#E3F2FD"), 12) }
    val key = m.uri.toString()
    val cached = thumbCache[key]
    if (cached != null) th.setImageBitmap(cached) else {
      if (m.kind == 1) { th.setImageResource(R.drawable.ic_play); th.imageTintList = ColorStateList.valueOf(red); th.scaleType = ImageView.ScaleType.CENTER; th.setPadding(dp(24), dp(24), dp(24), dp(24)) }
      else if (Build.VERSION.SDK_INT >= 29) {
        th.tag = key
        Thread {
          val bmp = try { contentResolver.loadThumbnail(m.uri, android.util.Size(240, 240), null) } catch (_: Throwable) { null }
          if (bmp != null) { thumbCache[key] = bmp; th.post { if (th.tag == key) th.setImageBitmap(bmp) } }
        }.start()
      }
    }
    cell.addView(th, LinearLayout.LayoutParams(-1, w))
    cell.addView(TextView(this).apply { text = m.name; maxLines = 1; textSize = 10f; setPadding(dp(2), dp(3), dp(2), 0); setTextColor(T.text) })
    cell.addView(TextView(this).apply { text = Core.humanSize(m.size); textSize = 10f; setPadding(dp(2), 0, dp(2), 0); setTextColor(T.text3) })
    cell.setOnClickListener { openMedia(m) }
    cell.setOnLongClickListener { mediaActions(m); true }
    return cell
  }

  private fun renderFiles() {
    renderChips()
    val all = Core.gallery(this)
    val shown = Core.filterMedia(all, filesQuery, filesKind, filesSort)
    val total = shown.sumOf { it.size }
    val free = Core.freeBytes()
    filesHead.text = when {
      all.isEmpty() -> "مفيش ملفات لسه. اللي تحمّله هيظهر هنا."
      shown.isEmpty() -> "مفيش نتايج للبحث أو الفلتر ده."
      else -> "${shown.size} ملف • ${Core.humanSize(total)}" + (if (free > 0) " • فاضي على التليفون ${Core.humanSize(free)}" else "") + " • اضغط مطولًا على أي ملف للمشاركة أو المسح"
    }
    filesGrid.removeAllViews()
    if (shown.isEmpty()) return
    val w = (resources.displayMetrics.widthPixels - dp(20)) / 3
    val page = shown.take(filesLimit)
    page.chunked(3).forEach { rowItems ->
      val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
      rowItems.forEach { m -> r.addView(mediaCell(m, w), LinearLayout.LayoutParams(0, -2, 1f)) }
      repeat(3 - rowItems.size) { r.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f)) }
      filesGrid.addView(r)
    }
    if (shown.size > page.size) {
      filesGrid.addView(pill("عرض المزيد (${shown.size - page.size})", R.drawable.ic_folder, false, 40) { filesLimit += 60; renderFiles() }, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(8) })
    }
  }

  private fun openMedia(m: Core.Media) {
    if (m.kind == 2) { try { startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(m.uri, "image/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) } catch (_: Exception) {} }
    else startActivity(Intent(this, Player::class.java).putExtra("uri", m.uri.toString()).putExtra("title", m.name))
  }

  private fun shareMedia(m: Core.Media) {
    try {
      val t = if (m.kind == 0) "video/*" else if (m.kind == 1) "audio/*" else "image/*"
      startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType(t).putExtra(Intent.EXTRA_STREAM, m.uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), "مشاركة"))
    } catch (_: Exception) { Toast.makeText(this, "مقدرتش أشارك الملف", Toast.LENGTH_SHORT).show() }
  }

  /** Turns a saved video into an audio file next to the original, fully offline. */
  private fun convert(m: Core.Media, format: String) {
    val dlg = ProgressDialog(this).apply { setMessage("بجهز التحويل..."); setCancelable(false); show() }
    Thread {
      val res = Core.convertToAudio(this, m, format) { step -> runOnUiThread { dlg.setMessage(step) } }
      runOnUiThread {
        dlg.dismiss()
        renderFiles()
        if (res.endsWith(".mp3") || res.endsWith(".m4a")) Toast.makeText(this, "تم: $res (اتحفظ في Music/matube)", Toast.LENGTH_LONG).show()
        else Toast.makeText(this, res, Toast.LENGTH_LONG).show()
      }
    }.start()
  }

  private fun convertItem(it: Item) {
    if (it.uris.isEmpty()) return
    AlertDialog.Builder(this).setTitle("استخراج الصوت من الفيديو").setItems(arrayOf("MP3", "M4A")) { _, i ->
      convert(Core.Media(Uri.parse(it.uris[0]), it.title.take(60) + ".mp4", 0, 0), if (i == 0) "mp3" else "m4a")
    }.show()
  }

  private fun mediaActions(m: Core.Media) {
    val labels = ArrayList<String>()
    val runs = ArrayList<() -> Unit>()
    labels.add(if (m.kind == 2) "فتح" else "تشغيل"); runs.add { openMedia(m) }
    labels.add("مشاركة"); runs.add { shareMedia(m) }
    if (m.kind == 0) {
      labels.add("تحويل لصوت MP3"); runs.add { convert(m, "mp3") }
      labels.add("تحويل لصوت M4A"); runs.add { convert(m, "m4a") }
    }
    labels.add("مسح من التليفون"); runs.add {
      if (Core.deleteMedia(this, m)) { thumbCache.remove(m.uri.toString()); renderFiles(); Toast.makeText(this, "اتمسح", Toast.LENGTH_SHORT).show() }
      else Toast.makeText(this, "مقدرتش أمسح الملف", Toast.LENGTH_SHORT).show()
    }
    AlertDialog.Builder(this).setTitle(m.name.take(50)).setItems(labels.toTypedArray()) { _, i -> runs[i]() }.show()
  }

  private fun buildSettings() {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(6), 0, dp(6), dp(16)) }
    val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8), dp(10), dp(8), dp(2)) }
    head.addView(sk.iconButton(R.drawable.ic_chevron, T.text, 36, 22) { show(4) })
    head.addView(sk.text("إعدادات التحميل", 22f, T.text, bold = true), LinearLayout.LayoutParams(0, -2, 1f))
    col.addView(head)

    // Engine
    col.addView(sk.section("محرك التحميل", R.drawable.ic_bolt))
    val eng = sk.card(16).apply { setPadding(dp(16), dp(14), dp(16), dp(14)) }
    engState = sk.text("", 13f, T.text2)
    eng.addView(engState)
    eng.addView(pill("تحديث المحرك", R.drawable.ic_refresh) { Core.updateNow(); refresh() }, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(10) })
    eng.addView(sk.text("المحرك بيتحدّث لوحده كل يوم. لو موقع رفض التحميل، حدّثه وجرب تاني.", 12f, T.text3).apply { setPadding(0, dp(8), 0, 0) })
    col.addView(eng, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    // Full engine (MP3 + 1080 merging)
    col.addView(sk.section("MP3 وجودة 1080", R.drawable.ic_play))
    val full = sk.card(16).apply { setPadding(dp(16), dp(14), dp(16), dp(14)) }
    engCard = sk.text("", 12.5f, T.text2)
    full.addView(engCard)
    engBtn = pill("تفعيل MP3 وجودة 1080", R.drawable.ic_bolt) { pickEngine() }
    full.addView(engBtn, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(10) })
    col.addView(full, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    // Download behaviour
    col.addView(sk.section("التحميل", R.drawable.ic_download))
    val dl = sk.card(16)
    dl.addView(switchRow("تحميل على الواي فاي بس", "ميحمّلش على بيانات الموبايل خالص", "wifionly", false))
    dl.addView(sk.divider())
    dl.addView(switchRow("استكمال التحميل تلقائيًا", "لو التطبيق اتقفل والتحميل ناقص، يكمّل لوحده", "autoresume", true))
    dl.addView(sk.divider())
    dl.addView(switchRow("تحميل الترجمة", "بينزّل ترجمة عربي/إنجليزي ويدمجها (بيحتاج المحرك الكامل)", "subsdl", false))
    dl.addView(sk.divider())
    val threads = sk.card(0).apply { setPadding(dp(14), dp(12), dp(14), dp(12)); background = round(Color.TRANSPARENT, 0) }
    threadsTxt = sk.text("", 12.5f, T.text3)
    threads.addView(sk.text("عدد التحميلات في نفس الوقت", 15f, T.text, bold = true))
    threads.addView(threadsTxt.apply { setPadding(0, dp(3), 0, dp(8)) })
    threads.addView(pill("تغيير العدد", R.drawable.ic_tune, false, 40) { pickThreads() }, LinearLayout.LayoutParams(-1, dp(42)))
    dl.addView(threads)
    col.addView(dl, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    // Background reliability on Xiaomi
    col.addView(sk.section("التحميل في الخلفية", R.drawable.ic_tune))
    val bgc = sk.card(16).apply { setPadding(dp(16), dp(14), dp(16), dp(14)) }
    bgc.addView(sk.text("على شاومي/ريدمي: فعّل «التشغيل التلقائي» لـ matube وخلي البطارية «بلا قيود» عشان التحميل ميقفش والشاشة مقفولة.", 12.5f, T.text3))
    bgc.addView(pill("فتح إعدادات التطبيق", R.drawable.ic_tune) {
      try { startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) } catch (_: Exception) {}
    }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(10) })
    bgc.addView(pill("إعدادات توفير البطارية", R.drawable.ic_bolt, false) {
      try { startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } catch (_: Exception) {}
    }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(8) })
    col.addView(bgc, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    val ver = try { packageManager.getPackageInfo(packageName, 0).versionName } catch (_: Exception) { "?" }
    col.addView(sk.text("matube $ver • للاستخدام الشخصي فقط • الملفات بتتحفظ في المعرض (Movies/matube و Music/matube و Pictures/matube)\nالمساحة الفاضلة على التليفون: " + Core.humanSize(Core.freeBytes()).ifEmpty { "غير معروفة" }, 12f, T.text3).apply { setPadding(dp(16), dp(12), dp(16), 0) })

    setPane = ScrollView(this).apply { addView(col); visibility = View.GONE }
  }

  /** Settings row: title, subtitle and a switch — the shape OpenTubeX uses in its settings page. */
  private fun switchRow(title: String, sub: String, key: String, def: Boolean): LinearLayout =
    LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      setPadding(dp(14), dp(12), dp(14), dp(12))
      val col = LinearLayout(this@Main).apply { orientation = LinearLayout.VERTICAL }
      col.addView(sk.text(title, 15f, T.text, bold = true))
      col.addView(sk.text(sub, 12.5f, T.text3).apply { setPadding(0, dp(3), 0, 0) })
      addView(col, LinearLayout.LayoutParams(0, -2, 1f))
      addView(sk.switch(Core.prefs(this@Main).getBoolean(key, def)) { on ->
        Core.prefs(this@Main).edit().putBoolean(key, on).apply()
      })
    }

  // ---------- more ----------
  private fun buildMore() {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(6), 0, dp(6), dp(16)) }
    val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8), dp(10), dp(8), dp(4)) }
    head.addView(sk.icon(R.drawable.ic_more, T.accent, 24).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(10) })
    head.addView(sk.text("المزيد", 24f, T.text, bold = true), LinearLayout.LayoutParams(0, -2, 1f))
    col.addView(head)

    col.addView(sk.section("المصادر", R.drawable.ic_playlist))
    val srcCard = sk.card(16)
    Sources.order.forEachIndexed { i, s ->
      srcCard.addView(moreRow(Sources.iconOf(s), Sources.label(s),
        when (s) {
          Sources.YOUTUBE -> "بحث وتحميل من غير حساب"
          Sources.TWITCH -> "قنوات وكليبات"
          Sources.SOUNDCLOUD -> "مقاطع صوتية"
          Sources.PEERTUBE -> "شبكة لامركزية مفتوحة"
          Sources.PODCAST -> "بحث في دليل البودكاست"
          else -> "أي فيد RSS"
        }) { src = s; results = emptyList(); show(0); renderHome() })
      if (i < Sources.order.size - 1) srcCard.addView(sk.divider())
    }
    col.addView(srcCard, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    col.addView(sk.section("المكتبة", R.drawable.ic_folder))
    val lib = sk.card(16)
    lib.addView(moreRow(R.drawable.ic_download, "التنزيلات", "الطابور واللي اتنزّل", { show(2) }))
    lib.addView(sk.divider())
    lib.addView(moreRow(R.drawable.ic_folder, "ملفاتي", "كل اللي محمّل على التليفون", { show(3) }))
    lib.addView(sk.divider())
    lib.addView(moreRow(R.drawable.ic_subs, "المتابعة", "قنوات وفيدات متابعها", { show(1) }))
    col.addView(lib, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    col.addView(sk.section("التحميل", R.drawable.ic_tune))
    val dl = sk.card(16)
    dl.addView(moreRow(R.drawable.ic_tune, "إعدادات التحميل والمحرك", "الجودة، الواي فاي، الترجمة، تحديث المحرك", { show(6) }))
    col.addView(dl, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    col.addView(sk.section("عن التطبيق", R.drawable.ic_bolt))
    val about = sk.card(16).apply { setPadding(dp(16), dp(14), dp(16), dp(14)) }
    val ver = try { packageManager.getPackageInfo(packageName, 0).versionName } catch (_: Exception) { "?" }
    about.addView(sk.text("matube $ver", 15f, T.text, bold = true))
    about.addView(sk.text("مشغّل ومحمّل متعدد المصادر: يوتيوب · تويتش · ساوند كلاود · PeerTube · بودكاست · RSS. من غير أي حساب.\nالشكل والتنقل على نمط OpenTubeX. للاستخدام الشخصي فقط.", 12.5f, T.text3).apply { setPadding(0, dp(8), 0, 0) })
    col.addView(about, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(8), 0, dp(8), dp(6)) })

    morePane = ScrollView(this).apply { addView(col); visibility = View.GONE }
    renderMore()
  }

  private fun renderMore() { }

  /** Settings row: rounded icon tile, title and subtitle, chevron — OpenTubeX's settings row. */
  private fun moreRow(iconRes: Int, title: String, sub: String, onClick: () -> Unit): LinearLayout =
    LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      setPadding(dp(14), dp(12), dp(14), dp(12))
      isClickable = true
      background = rip(round(Color.TRANSPARENT, 14), 14)
      addView(sk.iconTile(iconRes).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(14) })
      val col = LinearLayout(this@Main).apply { orientation = LinearLayout.VERTICAL }
      col.addView(sk.text(title, 15f, T.text, bold = true))
      col.addView(sk.text(sub, 12.5f, T.text3).apply { setPadding(0, dp(3), 0, 0) })
      addView(col, LinearLayout.LayoutParams(0, -2, 1f))
      addView(sk.icon(R.drawable.ic_chevron, T.text3, 20))
      setOnClickListener { onClick() }
    }

  // ---------- navigation ----------
  private fun show(i: Int) {
    tab = i
    home.visibility = if (i == 0) View.VISIBLE else View.GONE
    subsPane.visibility = if (i == 1) View.VISIBLE else View.GONE
    dlPane.visibility = if (i == 2) View.VISIBLE else View.GONE
    filesPane.visibility = if (i == 3) View.VISIBLE else View.GONE
    morePane.visibility = if (i == 4) View.VISIBLE else View.GONE
    browserPane.visibility = if (i == 5) View.VISIBLE else View.GONE
    setPane.visibility = if (i == 6) View.VISIBLE else View.GONE
    refresh()
  }
  private fun openBrowser(u: String) { show(5); try { web.loadUrl(u) } catch (e: Exception) { try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(u))) } catch (_: Exception) {} } }
  private fun closeBrowser() { show(0) }

  override fun onBackPressed() {
    if (tab == 5) { if (web.canGoBack()) web.goBack() else closeBrowser() }
    else if (tab != 0) show(0) else super.onBackPressed()
  }

  private fun submitSearch() {
    val t = searchBox.text.toString().trim()
    if (t.isEmpty()) return
    (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(searchBox.windowToken, 0)
    val us = urlRe.findAll(t).map { it.value }.toList()
    if (us.size > 1) { searchBox.setText(""); enqueueMany(us) }
    else if (us.size == 1) { sheet(us[0], us[0]); searchBox.setText("") }
    else search(src, t)
  }

  /** Queues several links at once using the saved quality settings. */
  private fun enqueueMany(us: List<String>) {
    if (Core.wifiOnlyBlocked(this)) { Toast.makeText(this, "وضع «واي فاي فقط» شغال وانت على بيانات الموبايل", Toast.LENGTH_LONG).show(); return }
    val p = Core.prefs(this)
    val skipped = Core.enqueue(this, us, p.getInt("mode", 0), p.getBoolean("pl", false))
    Toast.makeText(this, "اتضاف ${us.size - skipped} رابط للتحميل" + (if (skipped > 0) " ($skipped بيتحملوا أصلًا)" else ""), Toast.LENGTH_SHORT).show()
    show(2)
  }

  // ---------- download sheet ----------
  private fun sheet(url: String, title: String) {
    val p = Core.prefs(this)
    val full = Core.engineInstalled(this)
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(18), dp(20), dp(8)); layoutDirection = View.LAYOUT_DIRECTION_RTL; setBackgroundColor(T.card) }
    col.addView(sk.text(title, 16f, T.text, bold = true, maxLines = 2))

    col.addView(TextView(this).apply { text = "الجودة"; textSize = 12f; setTextColor(T.text3); setPadding(0, dp(10), 0, 0) })
    val group = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
    val opts = if (full) listOf("أفضل جودة", "1080", "720", "480", "صوت فقط") else listOf("أفضل جودة", "1080 (لو متاحة جاهزة)", "720", "480", "صوت فقط")
    val saved = p.getInt("mode", 0)
    opts.forEachIndexed { i, s -> group.addView(RadioButton(this).apply { text = s; id = 100 + i; isChecked = (i == saved); setTextColor(T.text); buttonTintList = ColorStateList.valueOf(T.accent) }) }
    col.addView(group)

    col.addView(TextView(this).apply { text = "صيغة الصوت (لما تختار «صوت فقط»)"; textSize = 12f; setTextColor(T.text3); setPadding(0, dp(8), 0, 0) })
    val fmt = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
    val afmtSaved = p.getString("afmt", "mp3") ?: "mp3"
    listOf("MP3" to "mp3", "M4A" to "m4a").forEachIndexed { i, pair ->
      fmt.addView(RadioButton(this).apply { text = pair.first; id = 200 + i; isChecked = (pair.second == afmtSaved); setTextColor(T.text); buttonTintList = ColorStateList.valueOf(T.accent) })
    }
    col.addView(fmt)

    val pl = CheckBox(this).apply { text = "قائمة تشغيل أو قناة (حمّل اللي فيها)"; isChecked = p.getBoolean("pl", false); setTextColor(T.text); buttonTintList = ColorStateList.valueOf(T.accent) }
    col.addView(pl)
    var plimit = p.getInt("plimit", 0)
    fun limitLabel(v: Int) = when (v) { 5 -> "أول 5 عناصر"; 10 -> "أول 10 عناصر"; 20 -> "أول 20 عنصر"; else -> "كل عناصر القائمة" }
    val lim = pill(limitLabel(plimit), 0, false, 40) {
      plimit = when (plimit) { 0 -> 5; 5 -> 10; 10 -> 20; else -> 0 }
      (col.getChildAt(col.childCount - 1) as? LinearLayout)?.let { l ->
        ((l.getChildAt(0) as? LinearLayout)?.getChildAt(1) as? TextView)?.text = limitLabel(plimit)
      }
    }
    lim.visibility = if (pl.isChecked) View.VISIBLE else View.GONE
    pl.setOnCheckedChangeListener { _, on -> lim.visibility = if (on) View.VISIBLE else View.GONE }
    col.addView(lim, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(6) })

    val subs = CheckBox(this).apply {
      text = if (full) "تحميل الترجمة إن وجدت (عربي/إنجليزي)" else "تحميل الترجمة (بيحتاج المحرك الكامل)"
      isChecked = p.getBoolean("subsdl", false); setTextColor(T.text); buttonTintList = ColorStateList.valueOf(T.accent)
    }
    col.addView(subs)

    val d = android.app.Dialog(this)
    // Own buttons instead of the platform's, so the whole sheet stays on the dark theme.
    val btnRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(20), dp(6), dp(20), dp(18)) }
    btnRow.addView(pill("تحميل", R.drawable.ic_download, true, 46) {
      if (Core.wifiOnlyBlocked(this)) {
        Toast.makeText(this, "وضع «واي فاي فقط» شغال وانت على بيانات الموبايل. افتح الواي فاي الأول أو طفّي الوضع من الإعدادات.", Toast.LENGTH_LONG).show()
        return@pill
      }
      val mode = (group.checkedRadioButtonId - 100).coerceIn(0, 4)
      val af = if (fmt.checkedRadioButtonId == 201) "m4a" else "mp3"
      p.edit().putInt("mode", mode).putBoolean("pl", pl.isChecked).putString("afmt", af).putInt("plimit", plimit).putBoolean("subsdl", subs.isChecked).apply()
      val skipped = Core.enqueue(this, listOf(url), mode, pl.isChecked)
      d.dismiss()
      Toast.makeText(this, if (skipped > 0) "الرابط ده بيتحمل أصلًا دلوقتي" else "اتضاف للتحميل", Toast.LENGTH_SHORT).show()
      show(2)
    }, LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginEnd = dp(8) })
    btnRow.addView(pill("إلغاء", 0, false, 46) { d.dismiss() }, LinearLayout.LayoutParams(0, dp(46), 1f))
    col.addView(btnRow, LinearLayout.LayoutParams(-1, -2))
    val sc = ScrollView(this).apply { addView(col) }
    sc.setBackgroundColor(T.card)
    d.setContentView(sc)
    d.window?.setBackgroundDrawable(round(T.card, 20))
    d.show()
  }

  // ---------- lifecycle / intents ----------
  override fun onResume() { super.onResume(); Core.listener = { schedule() }; refresh() }
  override fun onPause() { super.onPause(); Core.listener = null }
  override fun onNewIntent(i: Intent) {
    super.onNewIntent(i); handleIntent(i); if (i.getIntExtra("tab", 0) == 1) show(2)
    when (i.getStringExtra("shortcut")) { "paste" -> window.decorView.post { pasteFromClipboard() }; "files" -> show(3); "dl" -> show(2) }
  }

  override fun onWindowFocusChanged(has: Boolean) {
    super.onWindowFocusChanged(has)
    if (has) {
      val t = try { val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager; cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()?.let { s -> urlRe.find(s)?.value } } catch (_: Throwable) { null }
      curClip = t
      if (t != null && t != clipUrlSeen) { clipText.text = "لقيت رابط منسوخ:\n" + t.take(70); clipCard.visibility = View.VISIBLE } else clipCard.visibility = View.GONE
    }
  }

  private fun handleIntent(i: Intent?) {
    if (i == null) return
    var t: String? = null
    if (i.action == Intent.ACTION_SEND) t = i.getStringExtra(Intent.EXTRA_TEXT)
    if (i.action == Intent.ACTION_VIEW) t = i.dataString
    val us = t?.let { s -> urlRe.findAll(s).map { it.value }.toList() } ?: return
    if (us.isEmpty()) return
    clipUrlSeen = us[0]
    if (us.size > 1) { window.decorView.post { enqueueMany(us) }; return }
    window.decorView.post { sheet(us[0], us[0]) }
  }

  // ---------- engine import ----------
  private fun pickEngine() {
    if (Core.enginePackagesInstalled(this)) {
      val dlg = ProgressDialog(this).apply { setMessage("بجهز المحرك..."); setCancelable(false); show() }
      Thread {
        val err = Core.importEngineFromPackages(this) { m -> runOnUiThread { dlg.setMessage(m) } }
        runOnUiThread { dlg.dismiss(); refresh(); AlertDialog.Builder(this).setMessage(if (err == null) "تم تفعيل المحرك الكامل ✔ دلوقتي MP3 وجودة 1080 شغالين. تقدر تمسح تطبيقي «matube engine»." else err).setPositiveButton("تمام", null).show() }
      }.start()
      return
    }
    val i = Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
    startActivityForResult(i, 77)
  }

  override fun onActivityResult(req: Int, res: Int, data: Intent?) {
    super.onActivityResult(req, res, data)
    if (req != 77 || res != RESULT_OK || data == null) return
    val uris = ArrayList<Uri>()
    data.clipData?.let { cd -> for (k in 0 until cd.itemCount) uris.add(cd.getItemAt(k).uri) }
    if (uris.isEmpty()) data.data?.let { uris.add(it) }
    val dlg = ProgressDialog(this).apply { setMessage("بجهز المحرك..."); setCancelable(false); show() }
    Thread {
      val err = Core.importEngine(this, uris) { m -> runOnUiThread { dlg.setMessage(m) } }
      runOnUiThread { dlg.dismiss(); refresh(); AlertDialog.Builder(this).setMessage(if (err == null) "تم تفعيل المحرك الكامل ✔" else err).setPositiveButton("تمام", null).show() }
    }.start()
  }

  // ---------- rendering ----------
  private fun schedule() { if (!dirty) { dirty = true; window.decorView.postDelayed({ dirty = false; refresh() }, 400) } }

  private fun refresh() {
    val full = Core.engineInstalled(this)
    engState.text = Core.engineStatus
    if (this::threadsTxt.isInitialized) threadsTxt.text = "بيحمّل ${Core.threads} في نفس الوقت" + (if (Core.threads == 1) " • أهدى للنت" else if (Core.threads >= 3) " • أسرع بس بياخد نت أكتر" else " • متوازن")
    engCard.text = if (full) "المحرك الكامل مفعّل ✔ (MP3 وجودة 1080/720 بالدمج)" else "النسخة الأساسية شغالة. لتفعيل MP3 وجودة 1080 ثبّت التطبيقين «matube engine 1» و«matube engine 2» من درايف، وبعدين اضغط الزر."
    engBtn.visibility = if (full) View.GONE else View.VISIBLE
    val active = Core.activeCount()
    navDlBadge.text = "التنزيلات" + (if (active > 0) " ($active)" else "")
    // Bottom bar: the active item gets OpenTubeX's tinted pill behind its icon.
    listOf(navHome to 0, navSubs to 1, navDl to 2, navFiles to 3, navMore to 4).forEach { (v, i) ->
      val on = tab == i
      (v.findViewWithTag<View>("pill")).background = round(if (on) T.primaryDim else Color.TRANSPARENT, 15)
      v.findViewWithTag<ImageView>("i").imageTintList = ColorStateList.valueOf(if (on) T.accent else T.text2)
      v.findViewWithTag<TextView>("t").apply {
        setTextColor(if (on) T.text else T.text3)
        setTypeface(null, if (on) Typeface.BOLD else Typeface.NORMAL)
      }
    }
    if (tab == 3) { renderFiles(); return }
    if (tab != 2) return
    dlList.removeAllViews()
    val snap = synchronized(Core) { ArrayList(Core.items) }
    val bad = snap.count { it.state == "failed" || it.state == "canceled" }
    val pausedN = snap.count { it.state == "paused" }
    val liveN = snap.count { it.state == "queued" || it.state == "running" }
    val doneN = snap.count { it.state == "done" }
    if (pausedN > 0 || liveN > 0 || bad > 0 || doneN > 0) {
      data class Act(val label: String, val icon: Int, val filled: Boolean, val f: () -> Unit)
      val acts = ArrayList<Act>()
      if (pausedN > 0) acts.add(Act("استكمال ($pausedN)", R.drawable.ic_play, true) { Core.resumeAll(this) })
      if (liveN > 0) acts.add(Act("إيقاف مؤقت", R.drawable.ic_cancel, false) { Core.pauseAll() })
      if (bad > 0) acts.add(Act("إعادة الفاشل ($bad)", R.drawable.ic_retry, false) { Core.retryAll(this) })
      if (doneN > 0) acts.add(Act("مسح المنتهية", R.drawable.ic_delete, false) { Core.clearFinished() })
      val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
      acts.chunked(2).forEach { pair ->
        val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        pair.forEach { a -> r.addView(pill(a.label, a.icon, a.filled, 40, a.f), LinearLayout.LayoutParams(0, dp(42), 1f).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }) }
        if (pair.size == 1) r.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        wrap.addView(r)
      }
      dlList.addView(wrap, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
    }
    if (snap.isEmpty()) dlList.addView(TextView(this).apply { text = "مفيش تنزيلات لسه.\nافتح موقع أو الصق رابط وابدأ."; gravity = Gravity.CENTER; setPadding(dp(16), dp(60), dp(16), 0); setTextColor(T.text3) })
    snap.take(100).forEach { dlList.addView(card(it), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }) }
  }

  private fun btn(t: String, filled: Boolean, icon: Int = 0, f: () -> Unit) = pill(t, icon, filled, 38, f)

  private fun card(it: Item): View {
    val c = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); background = round(T.card, 14) }
    c.addView(sk.text(it.title, 14.5f, T.text, bold = true, maxLines = 2))
    val host = Core.hostOf(it.url)
    val afmt = Core.prefs(this).getString("afmt", "mp3") ?: "mp3"
    c.addView(TextView(this).apply {
      text = (if (host.isEmpty()) "" else host + " • ") + Core.modeLabel(it.mode, Core.engineInstalled(this@Main), afmt) +
        (if (it.playlist) " • قائمة" else "") + (if (it.sub.isNotEmpty()) " • " + it.sub else "")
      textSize = 11f; setTextColor(T.text3); setPadding(0, dp(2), 0, 0)
    })
    fun row(vararg bs: View) = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; bs.forEach { b -> addView(b, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), dp(8), dp(3), 0) }) } }
    when (it.state) {
      "queued" -> { c.addView(TextView(this).apply { text = "في الانتظار..."; setTextColor(T.text3) }); c.addView(row(btn("إلغاء", false, R.drawable.ic_cancel) { Core.cancel(it) })) }
      "paused" -> {
        c.addView(TextView(this).apply { text = "متوقف — تقدر تكمّل من حيث وقف من غير ما ينزل من الأول."; setTextColor(dark); textSize = 12f })
        c.addView(row(btn("استكمال", true, R.drawable.ic_play) { Core.resumeAll(this@Main) }, btn("حذف", false, R.drawable.ic_delete) { Core.delete(this@Main, it, false) }))
      }
      "running" -> {
        c.addView(ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { max = 100; progress = it.progress.toInt(); progressTintList = ColorStateList.valueOf(red) }, LinearLayout.LayoutParams(-1, dp(10)).apply { topMargin = dp(8) })
        c.addView(TextView(this).apply { text = "${it.progress.toInt()}%" + (if (it.size.isNotEmpty()) "  •  ${it.size}" else "") + (if (it.speed.isNotEmpty()) "  •  ${it.speed}" else "") + (if (it.eta > 0) "  •  متبقي ${it.eta} ث" else "") + (if (it.sub.isNotEmpty()) "  •  ${it.sub}" else ""); setTextColor(red); textSize = 12f })
        c.addView(row(btn("إلغاء", false, R.drawable.ic_cancel) { Core.cancel(it) }))
      }
      "done" -> {
        c.addView(TextView(this).apply { text = "تم ✔  " + java.text.SimpleDateFormat("d/M HH:mm", java.util.Locale.US).format(it.time); setTextColor(Color.parseColor("#2E7D32")); textSize = 12f })
        c.addView(row(btn("تشغيل", true, R.drawable.ic_play) { play(it) }, btn("مشاركة", false, R.drawable.ic_share) { share(it) }, btn("حذف", false, R.drawable.ic_delete) { confirmDelete(it) }))
        if (it.mode != 4 && it.uris.isNotEmpty()) c.addView(row(btn("استخراج الصوت", false, R.drawable.ic_bolt) { convertItem(it) }))
      }
      else -> {
        c.addView(TextView(this).apply { text = (if (it.state == "canceled") "اتلغى" else "فشل: " + it.error); setTextColor(dark); textSize = 12f })
        if (it.state != "canceled" && Core.needsEngineUpdate(it.error)) {
          c.addView(row(btn("تحديث المحرك", true, R.drawable.ic_refresh) { Core.updateNow(); refresh() }, btn("فتح الإعدادات", false, R.drawable.ic_tune) { show(6) }))
        }
        c.addView(row(btn("إعادة", true, R.drawable.ic_retry) { Core.delete(this@Main, it, false); Core.enqueue(this@Main, listOf(it.url), it.mode, it.playlist) }, btn("حذف", false, R.drawable.ic_delete) { Core.delete(this@Main, it, false) }))
      }
    }
    return c
  }

  private fun play(it: Item) {
    if (it.uris.isEmpty()) return
    val go = { u: String -> if (u.contains("/images/")) { try { startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(u), "image/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) } catch (_: Exception) {} } else startActivity(Intent(this, Player::class.java).putExtra("uri", u).putExtra("title", it.title)) }
    if (it.uris.size == 1) go(it.uris[0]) else {
      val names = it.uris.mapIndexed { i, _ -> "الملف ${i + 1}" }.toTypedArray()
      AlertDialog.Builder(this).setItems(names) { _, i -> go(it.uris[i]) }.show()
    }
  }

  private fun share(it: Item) {
    if (it.uris.isEmpty()) return
    try {
      val i = Intent(Intent.ACTION_SEND).setType("*/*").putExtra(Intent.EXTRA_STREAM, Uri.parse(it.uris[0])).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      startActivity(Intent.createChooser(i, "مشاركة"))
    } catch (e: Exception) { Toast.makeText(this, "مقدرتش أشارك الملف", Toast.LENGTH_SHORT).show() }
  }

  private fun pickThreads() {
    val opts = arrayOf("1 • أهدى للنت", "2 • متوازن (الافتراضي)", "3 • أسرع")
    AlertDialog.Builder(this).setTitle("عدد التحميلات في نفس الوقت").setSingleChoiceItems(opts, Core.threads - 1) { d, i ->
      Core.setConcurrency(this, i + 1); d.dismiss(); refresh()
    }.show()
  }

  /** Launcher shortcut: read the clipboard and open the download sheet for the link in it. */
  private fun pasteFromClipboard() {
    val t = try { (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() } catch (_: Throwable) { null }
    val us = t?.let { s -> urlRe.findAll(s).map { it.value }.toList() } ?: emptyList()
    if (us.isEmpty()) { Toast.makeText(this, "مفيش رابط في الحافظة. انسخ رابط الأول وجرب تاني.", Toast.LENGTH_SHORT).show(); return }
    clipUrlSeen = us[0]
    if (us.size > 1) enqueueMany(us) else sheet(us[0], us[0])
  }

  private fun confirmDelete(it: Item) {    AlertDialog.Builder(this).setMessage("تمسح الملف من التليفون كمان؟")
      .setPositiveButton("امسح الملف") { _, _ -> Core.delete(this, it, true) }
      .setNeutralButton("من القائمة بس") { _, _ -> Core.delete(this, it, false) }
      .setNegativeButton("إلغاء", null).show()
  }
}
