package app.mahmoud.downloader

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Design tokens taken verbatim from OpenTubeX's own theme file
 * (src/renderer/themes.css, .openTubeXDark block) so the two apps share one palette.
 */
object T {
  // surfaces
  val bg = Color.parseColor("#0F0F0F")          // --bg-color
  val card = Color.parseColor("#1F1F1F")        // --card-bg-color
  val card2 = Color.parseColor("#181818")       // --secondary-card-bg-color
  val sideNav = Color.parseColor("#121212")     // --side-nav-color
  val hover = Color.parseColor("#272727")       // --side-nav-hover-color
  val active = Color.parseColor("#3A3A3A")      // --side-nav-active-color
  val search = Color.parseColor("#181818")      // --search-bar-color
  val divider = Color.parseColor("#2A2A2A")

  // text
  val text = Color.parseColor("#EEEEEE")        // --primary-text-color
  val text2 = Color.parseColor("#DDDDDD")       // --secondary-text-color
  val text3 = Color.parseColor("#999999")       // --tertiary-text-color

  // accent
  val accent = Color.parseColor("#F34132")      // --signal-accent-color
  val primary = Color.parseColor("#C0453A")     // --primary-color (accent, lightness capped at 0.5)
  val primaryHover = Color.parseColor("#A93B31")
  val primaryActive = Color.parseColor("#8F322A")
  val primaryDim = Color.parseColor("#3D2320")  // accent tint on a card, used by chips and icon tiles
  val primaryDimText = Color.parseColor("#FFA79F")
  val ok = Color.parseColor("#55C86B")          // --members-only-color
  val fav = Color.parseColor("#6EAA73")         // --favorite-icon-color
}

/** Small builder helpers that mirror OpenTubeX's shapes, paddings and type scale. */
class Skin(val c: Context) {
  val d = c.resources.displayMetrics.density
  fun dp(v: Int) = (v * d).toInt()

  fun round(color: Int, radius: Int, stroke: Int = 0): GradientDrawable = GradientDrawable().apply {
    setColor(color)
    cornerRadius = dp(radius).toFloat()
    if (stroke != 0) setStroke(dp(1), stroke)
  }

  fun ripple(content: android.graphics.drawable.Drawable, maskRadius: Int = 0): RippleDrawable =
    RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), content,
      if (maskRadius > 0) round(Color.WHITE, maskRadius) else null)

  fun text(t: String, size: Float, color: Int = T.text, bold: Boolean = false, maxLines: Int = 0): TextView =
    TextView(c).apply {
      text = t
      textSize = size
      setTextColor(color)
      if (bold) setTypeface(Typeface.DEFAULT_BOLD)
      if (maxLines > 0) { this.maxLines = maxLines; ellipsize = android.text.TextUtils.TruncateAt.END }
      textDirection = View.TEXT_DIRECTION_ANY_RTL
      gravity = Gravity.START
      textAlignment = View.TEXT_ALIGNMENT_VIEW_START
    }

  fun icon(res: Int, tint: Int, size: Int = 24): ImageView = ImageView(c).apply {
    setImageResource(res)
    imageTintList = ColorStateList.valueOf(tint)
    layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
  }

  /** Circular icon button, like the top bar buttons in OpenTubeX. */
  fun iconButton(res: Int, tint: Int = T.text, size: Int = 40, iconSize: Int = 22, onClick: () -> Unit): View =
    android.widget.FrameLayout(c).apply {
      background = ripple(round(Color.TRANSPARENT, size / 2), size / 2)
      isClickable = true
      addView(icon(res, tint, iconSize), android.widget.FrameLayout.LayoutParams(dp(iconSize), dp(iconSize), Gravity.CENTER))
      setOnClickListener { onClick() }
      layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
    }

  /** Filter chip: selected uses the accent tint, unselected stays on the card surface. */
  fun chip(t: String, selected: Boolean, onClick: () -> Unit): TextView = TextView(c).apply {
    text = t
    textSize = 13.5f
    gravity = Gravity.CENTER
    setTypeface(Typeface.DEFAULT_BOLD)
    setTextColor(if (selected) T.primaryDimText else T.text2)
    setPadding(dp(16), dp(9), dp(16), dp(9))
    background = ripple(round(if (selected) T.primaryDim else T.card2, 20), 20)
    isClickable = true
    setOnClickListener { onClick() }
  }

  /** Filled accent button, the shape OpenTubeX uses for Subscribe and primary actions. */
  fun button(t: String, filled: Boolean = true, iconRes: Int = 0, onClick: () -> Unit): LinearLayout =
    LinearLayout(c).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER
      setPadding(dp(18), dp(10), dp(18), dp(10))
      background = ripple(round(if (filled) T.primary else T.card2, 22, if (filled) 0 else T.divider), 22)
      isClickable = true
      val fg = if (filled) Color.WHITE else T.text
      if (iconRes != 0) addView(icon(iconRes, fg, 18).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(8) })
      addView(text(t, 14f, fg, bold = true))
      setOnClickListener { onClick() }
    }

  /** Rounded card surface with OpenTubeX's 16dp corner and 1f elevation. */
  fun card(radius: Int = 16): LinearLayout = LinearLayout(c).apply {
    orientation = LinearLayout.VERTICAL
    background = round(T.card, radius)
  }

  /** Icon tile used on settings rows (dark red square with a rounded corner). */
  fun iconTile(res: Int, tint: Int = T.primaryDimText, size: Int = 40): android.widget.FrameLayout =
    android.widget.FrameLayout(c).apply {
      background = round(T.primaryDim, 12)
      addView(icon(res, tint, 20), android.widget.FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER))
      layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
    }

  /** Section header: coloured icon plus a bold title, as on OpenTubeX's settings page. */
  fun section(title: String, iconRes: Int): LinearLayout = LinearLayout(c).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    setPadding(dp(4), dp(14), dp(4), dp(10))
    addView(icon(iconRes, T.accent, 22).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(10) })
    addView(text(title, 19f, T.text, bold = true))
  }

  fun divider(): View = View(c).apply {
    setBackgroundColor(T.divider)
    layoutParams = LinearLayout.LayoutParams(-1, dp(1)).apply { topMargin = dp(2); bottomMargin = dp(2) }
  }


  /** Accent-tinted switch, matching OpenTubeX's toggle. */
  fun switch(on: Boolean, onChange: (Boolean) -> Unit): android.widget.Switch {
    val track = ColorStateList(arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()), intArrayOf(T.primary, T.active))
    val thumb = ColorStateList(arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()), intArrayOf(Color.WHITE, T.text3))
    return android.widget.Switch(c).apply {
      isChecked = on
      trackTintList = track
      thumbTintList = thumb
      setOnCheckedChangeListener { _, v -> onChange(v) }
    }
  }

  fun hscroll(): android.widget.HorizontalScrollView = android.widget.HorizontalScrollView(c).apply {
    isHorizontalScrollBarEnabled = false
    layoutParams = LinearLayout.LayoutParams(-1, -2)
  }
}

/** Minimal network image loader with an in-memory cache (thumbnails, avatars). */
object Img {
  private val cache = android.util.LruCache<String, android.graphics.Bitmap>(80)
  private val pool = java.util.concurrent.Executors.newFixedThreadPool(3)
  fun load(url: String, v: ImageView) {
    if (url.isBlank()) return
    v.tag = url
    cache.get(url)?.let { v.setImageBitmap(it); return }
    pool.execute {
      val bmp = try {
        val cn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        cn.connectTimeout = 12000
        cn.readTimeout = 12000
        cn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13)")
        val b = android.graphics.BitmapFactory.decodeStream(cn.inputStream)
        cn.disconnect(); b
      } catch (_: Throwable) { null }
      if (bmp != null) {
        cache.put(url, bmp)
        v.post { if (v.tag == url) v.setImageBitmap(bmp) }
      }
    }
  }
}
