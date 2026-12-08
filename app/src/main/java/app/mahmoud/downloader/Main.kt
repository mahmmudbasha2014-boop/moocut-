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
  private val red = Color.parseColor("#E53935")
  private val dark = Color.parseColor("#B71C1C")
  private val bg = Color.parseColor("#F4F4F6")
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
  private lateinit var cookieTxt: TextView
  private val loginViews = HashMap<String, TextView>()

  private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
  private val redHi = Color.parseColor("#FF5252")
  private fun grad(r: Int) = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(redHi, Color.parseColor("#D50000"))).apply { cornerRadius = dp(r).toFloat() }
  private fun rip(content: android.graphics.drawable.Drawable, mask: Int = 22) = RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33000000")), content, round(Color.WHITE, mask))
  private fun ic(res: Int, tint: Int, size: Int = 20) = ImageView(this).apply { setImageResource(res); imageTintList = ColorStateList.valueOf(tint); layoutParams = LinearLayout.LayoutParams(dp(size), dp(size)) }
  /** Pill button: gradient red when filled, white with red outline otherwise; ripple press state; optional icon. */
  private fun pill(t: String, iconRes: Int, filled: Boolean = true, h: Int = 44, onClick: () -> Unit): LinearLayout {
    val fg = if (filled) Color.WHITE else red
    return LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; minimumHeight = dp(h); isClickable = true; isFocusable = true
      setPadding(dp(14), 0, dp(14), 0)
      background = rip(if (filled) grad(22) else round(Color.WHITE, 22, red), 22)
      if (iconRes != 0) addView(ic(iconRes, fg, 18).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(6) })
      addView(TextView(this@Main).apply { text = t; textSize = 13f; setTextColor(fg); setTypeface(null, Typeface.BOLD); gravity = Gravity.CENTER })
      setOnClickListener { onClick() }
    }
  }
  private fun round(color: Int, r: Int, stroke: Int = 0) = GradientDrawable().apply { setColor(color); cornerRadius = dp(r).toFloat(); if (stroke != 0) setStroke(dp(1), stroke) }

  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    Core.load(this)
    window.statusBarColor = dark
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); layoutDirection = View.LAYOUT_DIRECTION_RTL; textDirection = View.TEXT_DIRECTION_RTL }

    // top bar: logo + search/paste box
    val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(red); setPadding(dp(12), dp(10), dp(12), dp(10)) }
    top.addView(ImageView(this).apply { setImageResource(R.drawable.logo); background = round(Color.BLACK, 10); setPadding(dp(2), dp(2), dp(2), dp(2)) }, LinearLayout.LayoutParams(dp(38), dp(38)))
    searchBox = EditText(this).apply {
      hint = "الصق رابط أو ابحث"; setSingleLine(true); background = round(Color.WHITE, 22); setPadding(dp(16), 0, dp(16), 0); textSize = 15f
      textDirection = View.TEXT_DIRECTION_ANY_RTL; imeOptions = EditorInfo.IME_ACTION_GO
      setOnEditorActionListener { _, a, e -> if (a == EditorInfo.IME_ACTION_GO || (e != null && e.keyCode == KeyEvent.KEYCODE_ENTER)) { submitSearch(); true } else false }
    }
    top.addView(searchBox, LinearLayout.LayoutParams(0, dp(42), 1f).apply { setMargins(dp(10), 0, dp(10), 0) })
    top.addView(FrameLayout(this).apply { background = rip(round(dark, 21), 21); isClickable = true; addView(ic(R.drawable.ic_search, Color.WHITE, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)); setOnClickListener { submitSearch() } }, LinearLayout.LayoutParams(dp(42), dp(42)))
    root.addView(top)

    val frame = FrameLayout(this)
    buildHome(); buildBrowser(); buildDownloads(); buildSettings(); buildFiles()
    frame.addView(home); frame.addView(browserPane); frame.addView(dlPane); frame.addView(setPane); frame.addView(filesPane)
    root.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f))

    val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(Color.WHITE); elevation = dp(8).toFloat() }
    fun navItem(t: String, icon: Int, i: Int): LinearLayout {
      val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(8)); isClickable = true; background = rip(round(Color.TRANSPARENT, 0), 24); setOnClickListener { show(i) } }
      l.addView(ic(icon, Color.GRAY, 24).apply { tag = "i" }); l.addView(TextView(this).apply { text = t; textSize = 11f; tag = "t"; gravity = Gravity.CENTER; setPadding(0, dp(2), 0, 0) })
      return l
    }
    navHome = navItem("الرئيسية", R.drawable.ic_home, 0); navDl = navItem("التنزيلات", R.drawable.ic_download, 2); navFiles = navItem("ملفاتي", R.drawable.ic_folder, 4); navSet = navItem("الإعدادات", R.drawable.ic_tune, 3)
    nav.addView(navHome, LinearLayout.LayoutParams(0, -2, 1f)); nav.addView(navDl, LinearLayout.LayoutParams(0, -2, 1f)); nav.addView(navFiles, LinearLayout.LayoutParams(0, -2, 1f)); nav.addView(navSet, LinearLayout.LayoutParams(0, -2, 1f))
    root.addView(nav)
    setContentView(root)
    handleIntent(intent)
    show(if (intent.getIntExtra("tab", 0) == 1) 2 else 0)
    when (intent.getStringExtra("shortcut")) {
      "paste" -> window.decorView.post { pasteFromClipboard() }
      "files" -> show(4)
      "dl" -> show(2)
    }
  }

  // ---------- pages ----------
  private fun buildHome() {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14)) }
    clipCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.parseColor("#FFEBEE"), 14, red); setPadding(dp(14), dp(10), dp(14), dp(10)); visibility = View.GONE }
    clipText = TextView(this).apply { text = "لقيت رابط منسوخ"; setTextColor(dark); setTypeface(null, Typeface.BOLD) }
    clipCard.addView(clipText)
    clipCard.addView(pill("تحميل الرابط ده", R.drawable.ic_download) { curClip?.let { u -> sheet(u, u) } }, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(8) })
    col.addView(clipCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
    col.addView(TextView(this).apply { text = "المواقع"; textSize = 16f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor("#222222")) })
    data class P(val n: String, val c: String, val l: String, val u: String)
    val ps = listOf(P("YouTube", "#E53935", "▶", "https://m.youtube.com"), P("Facebook", "#1877F2", "f", "https://m.facebook.com"), P("Instagram", "#C13584", "◎", "https://www.instagram.com"),
      P("TikTok", "#111111", "♪", "https://www.tiktok.com"), P("X", "#000000", "X", "https://x.com"), P("Vimeo", "#1AB7EA", "V", "https://vimeo.com"),
      P("Dailymotion", "#0066DC", "d", "https://www.dailymotion.com"), P("SoundCloud", "#FF5500", "☁", "https://m.soundcloud.com"))
    val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    ps.chunked(4).forEach { rowItems ->
      val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
      rowItems.forEach { p ->
        val cell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(0, dp(12), 0, dp(4)); isClickable = true; background = rip(round(Color.TRANSPARENT, 14), 14); setOnClickListener { openBrowser(p.u) } }
        val base = Color.parseColor(p.c)
        fun mix(a: Int, b: Int, f: Float) = Color.rgb((Color.red(a) * (1 - f) + Color.red(b) * f).toInt(), (Color.green(a) * (1 - f) + Color.green(b) * f).toInt(), (Color.blue(a) * (1 - f) + Color.blue(b) * f).toInt())
        val bodyD = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(mix(base, Color.WHITE, 0.30f), base, mix(base, Color.BLACK, 0.35f))).apply { cornerRadius = dp(18).toFloat(); setStroke(dp(1), mix(base, Color.WHITE, 0.45f)) }
        val gloss = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(Color.argb(110, 255, 255, 255), Color.argb(0, 255, 255, 255))).apply { cornerRadii = floatArrayOf(dp(17).toFloat(), dp(17).toFloat(), dp(17).toFloat(), dp(17).toFloat(), 0f, 0f, 0f, 0f) }
        val layers = android.graphics.drawable.LayerDrawable(arrayOf(bodyD, gloss)).apply { setLayerInset(1, dp(3), dp(3), dp(3), dp(28)) }
        cell.addView(TextView(this).apply { text = p.l; textSize = 27f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; typeface = Typeface.DEFAULT_BOLD; background = layers; elevation = dp(7).toFloat(); setShadowLayer(dp(3).toFloat(), 0f, dp(2).toFloat(), Color.argb(150, 0, 0, 0)) }, LinearLayout.LayoutParams(dp(60), dp(60)).apply { bottomMargin = dp(4) })
        cell.addView(TextView(this).apply { text = p.n; textSize = 11f; gravity = Gravity.CENTER; setTextColor(Color.parseColor("#333333")); maxLines = 1; setPadding(0, dp(4), 0, 0) })
        r.addView(cell, LinearLayout.LayoutParams(0, -2, 1f))
      }
      repeat(4 - rowItems.size) { r.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f)) }
      grid.addView(r)
    }
    col.addView(grid)
    col.addView(TextView(this).apply { text = "الصق أي رابط فيديو في الشريط اللي فوق، أو افتح موقع من الأيقونات، وافتح الفيديو واضغط الزر الأحمر للتحميل.\nللاستخدام الشخصي فقط."; textSize = 12f; setTextColor(Color.GRAY); setPadding(0, dp(18), 0, 0) })
    home = ScrollView(this).apply { addView(col) }
  }

  @android.annotation.SuppressLint("SetJavaScriptEnabled")
  private fun buildBrowser() {
    browserPane = FrameLayout(this).apply { visibility = View.GONE; setBackgroundColor(Color.WHITE) }
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(Color.WHITE); setPadding(dp(8), dp(4), dp(8), dp(4)) }
    bar.addView(FrameLayout(this).apply { background = rip(round(Color.TRANSPARENT, 20), 20); isClickable = true; addView(ic(R.drawable.ic_close, red, 22), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER)); setOnClickListener { closeBrowser() } }, LinearLayout.LayoutParams(dp(40), dp(40)))
    webTitle = TextView(this).apply { maxLines = 1; textSize = 13f; setTextColor(Color.DKGRAY); textDirection = View.TEXT_DIRECTION_LTR }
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
      setSingleLine(true); textSize = 14f; background = round(Color.WHITE, 18); setPadding(dp(12), 0, dp(14), 0)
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
    filesHead = TextView(this).apply { setPadding(dp(6), dp(4), dp(6), dp(8)); setTextColor(Color.DKGRAY); textSize = 13f }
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
    cell.addView(TextView(this).apply { text = m.name; maxLines = 1; textSize = 10f; setPadding(dp(2), dp(3), dp(2), 0); setTextColor(Color.parseColor("#333333")) })
    cell.addView(TextView(this).apply { text = Core.humanSize(m.size); textSize = 10f; setPadding(dp(2), 0, dp(2), 0); setTextColor(Color.GRAY) })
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
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14)) }
    val c1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    c1.addView(TextView(this).apply { text = "محرك التحميل"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    engState = TextView(this).apply { setPadding(0, dp(4), 0, dp(4)); setTextColor(Color.DKGRAY) }
    c1.addView(engState)
    c1.addView(pill("تحديث المحرك (بيجيب آخر نسخة)", R.drawable.ic_refresh) { Core.updateNow() }, LinearLayout.LayoutParams(-1, dp(46)))
    col.addView(c1)
    val lg = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    lg.addView(TextView(this).apply { text = "تسجيل الدخول للمواقع"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    lg.addView(TextView(this).apply { text = "سجّل دخولك مرة واحدة هنا وماتيوب يستخدم الجلسة تلقائيًا للفيديوهات اللي بتطلب دخول. كلمة السر بتتكتب في صفحة الموقع نفسها ومبتتخزنش في ماتيوب."; textSize = 12f; setTextColor(Color.DKGRAY); setPadding(0, dp(4), 0, dp(6)) })
    for (site in listOf("youtube", "facebook")) {
      val t = TextView(this).apply { textSize = 13f; setPadding(0, dp(8), 0, dp(4)) }
      loginViews[site] = t
      lg.addView(t)
      lg.addView(pill("تسجيل الدخول: " + Sites.label(site), R.drawable.ic_tune, true, 44) { startActivity(Intent(this@Main, Login::class.java).putExtra("site", site)) }, LinearLayout.LayoutParams(-1, dp(44)))
      lg.addView(pill("تسجيل الخروج: " + Sites.label(site), R.drawable.ic_delete, false, 44) { if (!Sites.logout(site)) Toast.makeText(this@Main, "مقدرتش أمسح الكوكيز، جرّب تاني", Toast.LENGTH_SHORT).show(); refresh() }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(6) })
    }
    col.addView(lg, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    val ck = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    ck.addView(TextView(this).apply { text = "ملف cookies.txt (اختياري)"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    cookieTxt = TextView(this).apply { setPadding(0, dp(4), 0, dp(6)); textSize = 12f; setTextColor(Color.DKGRAY) }
    ck.addView(cookieTxt)
    ck.addView(pill("استيراد ملف cookies.txt", R.drawable.ic_tune) { pickCookies() }, LinearLayout.LayoutParams(-1, dp(44)))
    ck.addView(pill("مسح الكوكيز المستوردة", R.drawable.ic_delete, false, 44) { Core.clearCookies(this@Main); refresh() }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(8) })
    col.addView(ck, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    val c2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    c2.addView(TextView(this).apply { text = "MP3 وجودة 1080"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    engCard = TextView(this).apply { setPadding(0, dp(4), 0, dp(6)); textSize = 13f; setTextColor(Color.DKGRAY) }
    c2.addView(engCard)
    engBtn = pill("تفعيل MP3 وجودة 1080", R.drawable.ic_bolt) { pickEngine() }
    c2.addView(engBtn, LinearLayout.LayoutParams(-1, dp(46)))
    col.addView(c2, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    val c3 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    val swRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    val swCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    swCol.addView(TextView(this).apply { text = "تحميل على الواي فاي بس"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    swCol.addView(TextView(this).apply { text = "ميحمّلش على بيانات الموبايل خالص"; textSize = 12f; setTextColor(Color.GRAY) })
    swRow.addView(swCol, LinearLayout.LayoutParams(0, -2, 1f))
    val sw = Switch(this).apply { isChecked = Core.prefs(this@Main).getBoolean("wifionly", false); setOnCheckedChangeListener { _, on -> Core.prefs(this@Main).edit().putBoolean("wifionly", on).apply() } }
    swRow.addView(sw)
    c3.addView(swRow)
    col.addView(c3, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    val c4 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    c4.addView(TextView(this).apply { text = "التحميل في الخلفية"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    c4.addView(TextView(this).apply { text = "على شاومي/ريدمي: فعّل «التشغيل التلقائي» (Autostart) لـ matube وخلي البطارية «بلا قيود» عشان التحميل ميقفش والشاشة مقفولة."; textSize = 12f; setTextColor(Color.DKGRAY); setPadding(0, dp(4), 0, dp(6)) })
    c4.addView(pill("فتح إعدادات التطبيق", R.drawable.ic_tune) { try { startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) } catch (_: Exception) {} }, LinearLayout.LayoutParams(-1, dp(44)))
    c4.addView(pill("إعدادات توفير البطارية", R.drawable.ic_bolt, false) { try { startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } catch (_: Exception) {} }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(8) })
    col.addView(c4, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    val c5 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    c5.addView(TextView(this).apply { text = "عدد التحميلات في نفس الوقت"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    threadsTxt = TextView(this).apply { textSize = 12f; setTextColor(Color.GRAY); setPadding(0, dp(4), 0, dp(6)) }
    c5.addView(threadsTxt)
    c5.addView(pill("تغيير عدد التحميلات المتزامنة", R.drawable.ic_tune, false, 44) { pickThreads() }, LinearLayout.LayoutParams(-1, dp(44)))
    col.addView(c5, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    val c6 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(Color.WHITE, 14); setPadding(dp(14), dp(12), dp(14), dp(12)) }
    c6.addView(TextView(this).apply { text = "خيارات التحميل"; setTypeface(null, Typeface.BOLD); textSize = 15f })
    fun switchRow(title: String, sub: String, key: String, def: Boolean) {
      val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(10), 0, 0) }
      val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
      texts.addView(TextView(this).apply { text = title; textSize = 14f; setTypeface(null, Typeface.BOLD) })
      texts.addView(TextView(this).apply { text = sub; textSize = 11f; setTextColor(Color.GRAY) })
      row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
      row.addView(Switch(this).apply {
        isChecked = Core.prefs(this@Main).getBoolean(key, def)
        setOnCheckedChangeListener { _, on -> Core.prefs(this@Main).edit().putBoolean(key, on).apply() }
      })
      c6.addView(row)
    }
    switchRow("استكمال التحميل تلقائيًا", "لو التطبيق اتقفل والتحميل ناقص، يكمّل لوحده لما تفتحه", "autoresume", true)
    switchRow("تسجيل الدخول من المتصفح", "بيساعد المواقع اللي بتطلب دخول (إنستجرام/فيسبوك). سجّل دخولك من المتصفح الداخلي الأول", "usecookies", true)
    switchRow("تحميل الترجمة", "بينزّل ترجمة عربي/إنجليزي ويدمجها في الفيديو (بيحتاج المحرك الكامل)", "subs", false)
    col.addView(c6, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
    val ver = try { packageManager.getPackageInfo(packageName, 0).versionName } catch (_: Exception) { "?" }
    col.addView(TextView(this).apply { text = "matube $ver • للاستخدام الشخصي فقط • الملفات بتتحفظ في المعرض (Movies/matube و Music/matube و Pictures/matube)"; textSize = 12f; setTextColor(Color.GRAY); setPadding(0, dp(16), 0, 0) })
    col.addView(TextView(this).apply { text = "المساحة الفاضلة على التليفون: " + Core.humanSize(Core.freeBytes()).ifEmpty { "غير معروفة" }; textSize = 12f; setTextColor(Color.GRAY); setPadding(0, dp(6), 0, 0) })
    setPane = ScrollView(this).apply { addView(col); visibility = View.GONE }
  }

  // ---------- navigation ----------
  private fun show(i: Int) {
    tab = i
    home.visibility = if (i == 0) View.VISIBLE else View.GONE
    browserPane.visibility = if (i == 1) View.VISIBLE else View.GONE
    dlPane.visibility = if (i == 2) View.VISIBLE else View.GONE
    setPane.visibility = if (i == 3) View.VISIBLE else View.GONE
    filesPane.visibility = if (i == 4) View.VISIBLE else View.GONE
    refresh()
  }
  private fun openBrowser(u: String) { show(1); try { web.loadUrl(u) } catch (e: Exception) { try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(u))) } catch (_: Exception) {} } }
  private fun closeBrowser() { show(0) }

  override fun onBackPressed() {
    if (tab == 1) { if (web.canGoBack()) web.goBack() else closeBrowser() }
    else if (tab != 0) show(0) else super.onBackPressed()
  }

  private fun submitSearch() {
    val t = searchBox.text.toString().trim()
    if (t.isEmpty()) return
    (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(searchBox.windowToken, 0)
    val us = urlRe.findAll(t).map { it.value }.toList()
    if (us.size > 1) { searchBox.setText(""); enqueueMany(us) }
    else if (us.size == 1) { sheet(us[0], us[0]); searchBox.setText("") }
    else openBrowser("https://m.youtube.com/results?search_query=" + Uri.encode(t))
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
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(16), dp(20), dp(8)); layoutDirection = View.LAYOUT_DIRECTION_RTL }
    col.addView(TextView(this).apply { text = title; maxLines = 2; setTypeface(null, Typeface.BOLD); textDirection = View.TEXT_DIRECTION_ANY_RTL })

    col.addView(TextView(this).apply { text = "الجودة"; textSize = 12f; setTextColor(Color.GRAY); setPadding(0, dp(10), 0, 0) })
    val group = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
    val opts = if (full) listOf("أفضل جودة", "1080", "720", "480", "صوت فقط") else listOf("أفضل جودة", "1080 (لو متاحة جاهزة)", "720", "480", "صوت فقط")
    val saved = p.getInt("mode", 0)
    opts.forEachIndexed { i, s -> group.addView(RadioButton(this).apply { text = s; id = 100 + i; isChecked = (i == saved); buttonTintList = ColorStateList.valueOf(red) }) }
    col.addView(group)

    col.addView(TextView(this).apply { text = "صيغة الصوت (لما تختار «صوت فقط»)"; textSize = 12f; setTextColor(Color.GRAY); setPadding(0, dp(8), 0, 0) })
    val fmt = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
    val afmtSaved = p.getString("afmt", "mp3") ?: "mp3"
    listOf("MP3" to "mp3", "M4A" to "m4a").forEachIndexed { i, pair ->
      fmt.addView(RadioButton(this).apply { text = pair.first; id = 200 + i; isChecked = (pair.second == afmtSaved); buttonTintList = ColorStateList.valueOf(red) })
    }
    col.addView(fmt)

    val pl = CheckBox(this).apply { text = "قائمة تشغيل أو قناة (حمّل اللي فيها)"; isChecked = p.getBoolean("pl", false); buttonTintList = ColorStateList.valueOf(red) }
    col.addView(pl)
    val lim = Spinner(this).apply {
      adapter = ArrayAdapter(this@Main, android.R.layout.simple_spinner_dropdown_item, listOf("كل عناصر القائمة", "أول 5 عناصر", "أول 10 عناصر", "أول 20 عنصر"))
      setSelection(when (p.getInt("plimit", 0)) { 5 -> 1; 10 -> 2; 20 -> 3; else -> 0 })
      visibility = if (pl.isChecked) View.VISIBLE else View.GONE
    }
    pl.setOnCheckedChangeListener { _, on -> lim.visibility = if (on) View.VISIBLE else View.GONE }
    col.addView(lim, LinearLayout.LayoutParams(-1, -2))

    val subs = CheckBox(this).apply {
      text = if (full) "تحميل الترجمة إن وجدت (عربي/إنجليزي)" else "تحميل الترجمة (بيحتاج المحرك الكامل)"
      isChecked = p.getBoolean("subs", false); buttonTintList = ColorStateList.valueOf(red)
    }
    col.addView(subs)

    val d = AlertDialog.Builder(this).setView(ScrollView(this).apply { addView(col) }).setPositiveButton("تحميل", null).setNegativeButton("إلغاء", null).create()
    d.setOnShowListener {
      d.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(red); d.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.GRAY)
      d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        if (Core.wifiOnlyBlocked(this)) { Toast.makeText(this, "وضع «واي فاي فقط» شغال وانت على بيانات الموبايل. افتح الواي فاي الأول أو طفّي الوضع من الإعدادات.", Toast.LENGTH_LONG).show(); return@setOnClickListener }
        val mode = (group.checkedRadioButtonId - 100).coerceIn(0, 4)
        val af = if (fmt.checkedRadioButtonId == 201) "m4a" else "mp3"
        val limV = when (lim.selectedItemPosition) { 1 -> 5; 2 -> 10; 3 -> 20; else -> 0 }
        p.edit().putInt("mode", mode).putBoolean("pl", pl.isChecked).putString("afmt", af).putInt("plimit", limV).putBoolean("subs", subs.isChecked).apply()
        val skipped = Core.enqueue(this, listOf(url), mode, pl.isChecked)
        d.dismiss(); Toast.makeText(this, if (skipped > 0) "الرابط ده بيتحمل أصلًا دلوقتي" else "اتضاف للتحميل", Toast.LENGTH_SHORT).show(); show(2)
      }
    }
    d.show()
  }

  // ---------- lifecycle / intents ----------
  override fun onResume() { super.onResume(); Core.listener = { schedule() }; refresh() }
  override fun onPause() { super.onPause(); Core.listener = null }
  override fun onNewIntent(i: Intent) {
    super.onNewIntent(i); handleIntent(i); if (i.getIntExtra("tab", 0) == 1) show(2)
    when (i.getStringExtra("shortcut")) { "paste" -> window.decorView.post { pasteFromClipboard() }; "files" -> show(4); "dl" -> show(2) }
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

  private fun pickCookies() {
    val i = Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE)
    startActivityForResult(i, 78)
  }

  override fun onActivityResult(req: Int, res: Int, data: Intent?) {
    super.onActivityResult(req, res, data)
    if (req == 78) {
      if (res != RESULT_OK || data?.data == null) return
      val err = Core.saveCookies(this, data.data!!)
      AlertDialog.Builder(this).setMessage(err ?: ("تم استيراد الكوكيز ✔ " + Core.cookieInfo(this))).setPositiveButton("تمام", null).show()
      refresh()
      return
    }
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
    if (this::cookieTxt.isInitialized) cookieTxt.text = Core.cookieInfo(this)
    loginViews.forEach { (site, t) -> val ok = Sites.loggedIn(site); t.text = (if (ok) "✓ مسجل دخول: " else "✗ مش مسجل دخول: ") + Sites.label(site); t.setTextColor(if (ok) Color.parseColor("#2E7D32") else Color.GRAY) }
    if (this::threadsTxt.isInitialized) threadsTxt.text = "بيحمّل ${Core.threads} في نفس الوقت" + (if (Core.threads == 1) " • أهدى للنت" else if (Core.threads >= 3) " • أسرع بس بياخد نت أكتر" else " • متوازن")
    engCard.text = if (full) "المحرك الكامل مفعّل ✔ (MP3 وجودة 1080/720 بالدمج)" else "النسخة الأساسية شغالة. لتفعيل MP3 وجودة 1080 ثبّت التطبيقين «matube engine 1» و«matube engine 2» من درايف، وبعدين اضغط الزر."
    engBtn.visibility = if (full) View.GONE else View.VISIBLE
    val active = Core.activeCount()
    (navDl.findViewWithTag<TextView>("t")).text = "التنزيلات" + (if (active > 0) " ($active)" else "")
    listOf(navHome to 0, navDl to 2, navFiles to 4, navSet to 3).forEach { (v, i) ->
      val c = if (tab == i || (tab == 1 && i == 0)) red else Color.parseColor("#888888")
      v.findViewWithTag<ImageView>("i").imageTintList = ColorStateList.valueOf(c)
      v.findViewWithTag<TextView>("t").apply { setTextColor(c); setTypeface(null, if (c == red) Typeface.BOLD else Typeface.NORMAL) }
    }
    if (tab == 4) { renderFiles(); return }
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
    if (snap.isEmpty()) dlList.addView(TextView(this).apply { text = "مفيش تنزيلات لسه.\nافتح موقع أو الصق رابط وابدأ."; gravity = Gravity.CENTER; setPadding(dp(16), dp(60), dp(16), 0); setTextColor(Color.GRAY) })
    snap.take(100).forEach { dlList.addView(card(it), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }) }
  }

  private fun btn(t: String, filled: Boolean, icon: Int = 0, f: () -> Unit) = pill(t, icon, filled, 38, f)

  private fun card(it: Item): View {
    val c = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); background = round(Color.WHITE, 14) }
    c.addView(TextView(this).apply { text = it.title; maxLines = 2; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor("#222222")) })
    val host = Core.hostOf(it.url)
    val afmt = Core.prefs(this).getString("afmt", "mp3") ?: "mp3"
    c.addView(TextView(this).apply {
      text = (if (host.isEmpty()) "" else host + " • ") + Core.modeLabel(it.mode, Core.engineInstalled(this@Main), afmt) +
        (if (it.playlist) " • قائمة" else "") + (if (it.sub.isNotEmpty()) " • " + it.sub else "")
      textSize = 11f; setTextColor(Color.GRAY); setPadding(0, dp(2), 0, 0)
    })
    fun row(vararg bs: View) = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; bs.forEach { b -> addView(b, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), dp(8), dp(3), 0) }) } }
    when (it.state) {
      "queued" -> { c.addView(TextView(this).apply { text = "في الانتظار..."; setTextColor(Color.GRAY) }); c.addView(row(btn("إلغاء", false, R.drawable.ic_cancel) { Core.cancel(it) })) }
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
        if (it.state != "canceled" && Core.needsCookies(it.error)) {
          val st = Sites.siteOf(it.url)
          if (st != null) c.addView(row(btn("تسجيل الدخول (" + Sites.label(st) + ")", true, R.drawable.ic_tune) { startActivity(Intent(this@Main, Login::class.java).putExtra("site", st)) }))
          c.addView(row(btn("فتح الإعدادات", false, R.drawable.ic_tune) { show(3) }))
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
