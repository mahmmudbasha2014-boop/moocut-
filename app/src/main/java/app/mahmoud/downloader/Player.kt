package app.mahmoud.downloader

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView

/** Plays a downloaded file with the app's own controls: seek, +/-10s and playback speed. */
class Player : Activity() {
  private val sk by lazy { Skin(this) }
  private var vv: VideoView? = null
  private var mp: android.media.MediaPlayer? = null
  private var bar: SeekBar? = null
  private var timeTxt: TextView? = null
  private var playBtn: TextView? = null
  private var speedBtn: TextView? = null
  private var si = 2
  private val speeds = floatArrayOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)
  private val h = Handler(Looper.getMainLooper())
  private var dragging = false
  private val tick = object : Runnable {
    override fun run() {
      sync()
      h.postDelayed(this, 400)
    }
  }

  private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

  private fun round(color: Int, r: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(r).toFloat() }

  private fun ctl(label: String, w: Int, onClick: () -> Unit): TextView = TextView(this).apply {
    text = label
    textSize = 15f
    setTextColor(Color.WHITE)
    gravity = Gravity.CENTER
    setTypeface(null, android.graphics.Typeface.BOLD)
    textDirection = View.TEXT_DIRECTION_LTR
    background = round(Color.parseColor("#33FFFFFF"), 12)
    isClickable = true
    setOnClickListener { onClick() }
    layoutParams = LinearLayout.LayoutParams(dp(w), dp(44)).apply { setMargins(dp(4), 0, dp(4), 0) }
  }


  private fun roundCtl(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
    text = label
    textSize = 14f
    setTextColor(T.text)
    gravity = Gravity.CENTER
    setTypeface(null, android.graphics.Typeface.BOLD)
    textDirection = View.TEXT_DIRECTION_LTR
    background = round(T.card2, 19)
    isClickable = true
    setOnClickListener { onClick() }
    layoutParams = LinearLayout.LayoutParams(dp(58), dp(38))
  }

  private fun fmt(ms: Int): String {
    val s = ms / 1000
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
  }

  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    window.statusBarColor = Color.BLACK
    setTheme(android.R.style.Theme_Material_NoActionBar)
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(T.bg) }

    // Video sits at the top like OpenTubeX's watch page, then everything else scrolls under it.
    val videoBox = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
    vv = VideoView(this)
    videoBox.addView(vv, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
    val bigPlay = TextView(this).apply {
      text = "▶"; textSize = 26f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
      background = round(Color.parseColor("#66000000"), 30)
      isClickable = true
      setOnClickListener { toggle() }
    }
    videoBox.addView(bigPlay, FrameLayout.LayoutParams(dp(60), dp(60), Gravity.CENTER))
    videoBox.setOnClickListener { toggle() }
    val videoH = (resources.displayMetrics.widthPixels * 9) / 16
    root.addView(videoBox, LinearLayout.LayoutParams(-1, videoH))

    val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(12)) }
    body.addView(sk.text(intent.getStringExtra("title") ?: "", 18f, T.text, bold = true, maxLines = 3))
    val metaRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(8), 0, dp(4)) }
    metaRow.addView(sk.icon(R.drawable.ic_play, T.text3, 15).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(5) })
    metaRow.addView(sk.text("تشغيل محلي • من غير إنترنت", 12.5f, T.text3))
    body.addView(metaRow)

    val timePill = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(10), 0, 0) }
    timeTxt = sk.text("0:00 / 0:00", 12f, T.text2)
    timePill.addView(TextView(this).apply {
      text = "0:00 / 0:00"; textSize = 12f; setTextColor(T.text)
      setPadding(dp(12), dp(6), dp(12), dp(6)); background = round(T.card2, 14)
    })
    timeTxt = timePill.getChildAt(0) as TextView
    body.addView(timePill)

    bar = SeekBar(this).apply {
      max = 1000
      progressTintList = ColorStateList.valueOf(T.accent)
      progressBackgroundTintList = ColorStateList.valueOf(T.active)
      thumbTintList = ColorStateList.valueOf(T.accent)
      setPadding(0, dp(6), 0, 0)
    }
    body.addView(bar, LinearLayout.LayoutParams(-1, -2))

    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, dp(14), 0, dp(6)) }
    row.addView(roundCtl("−10") { seekBy(-10000) })
    val pb = TextView(this).apply {
      text = "▶"; textSize = 20f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
      background = round(T.primary, 28); isClickable = true
      setOnClickListener { toggle() }
      layoutParams = LinearLayout.LayoutParams(dp(56), dp(56)).apply { setMargins(dp(10), 0, dp(10), 0) }
    }
    playBtn = pb
    row.addView(pb)
    row.addView(roundCtl("+10") { seekBy(10000) })
    val sb = TextView(this).apply {
      text = "×1"; textSize = 14f; setTextColor(T.text); gravity = Gravity.CENTER; setTypeface(null, android.graphics.Typeface.BOLD)
      background = round(T.card2, 18); isClickable = true
      setOnClickListener { cycleSpeed() }
      layoutParams = LinearLayout.LayoutParams(dp(52), dp(38)).apply { setMargins(dp(10), 0, 0, 0) }
    }
    speedBtn = sb
    row.addView(sb)
    row.addView(TextView(this).apply {
      text = "✕"; textSize = 16f; setTextColor(T.text2); gravity = Gravity.CENTER
      background = round(T.card2, 18); isClickable = true
      setOnClickListener { finish() }
      layoutParams = LinearLayout.LayoutParams(dp(52), dp(38)).apply { setMargins(dp(10), 0, 0, 0) }
    })
    body.addView(row)

    // Action row under the info, like OpenTubeX's watch page: quiet icon buttons on a card.
    val actions = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      background = round(T.card, 16)
      setPadding(dp(10), dp(6), dp(10), dp(6))
    }
    fun act(res: Int, label: String, f: () -> Unit) {
      val c = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; isClickable = true; setPadding(dp(10), dp(8), dp(10), dp(8))
        setOnClickListener { f() } }
      c.addView(sk.icon(res, T.text2, 20))
      c.addView(sk.text(label, 10.5f, T.text3).apply { setPadding(0, dp(4), 0, 0) })
      actions.addView(c, LinearLayout.LayoutParams(0, -2, 1f))
    }
    act(R.drawable.ic_share, "مشاركة") {
      try {
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("video/*")
          .putExtra(Intent.EXTRA_STREAM, Uri.parse(intent.getStringExtra("uri"))), "مشاركة"))
      } catch (_: Exception) {}
    }
    act(R.drawable.ic_play, "من الأول") { mp?.seekTo(0); vv?.start() }
    act(R.drawable.ic_refresh, "سرعة") { cycleSpeed() }
    act(R.drawable.ic_tune, "إغلاق") { finish() }
    body.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })

    root.addView(body, LinearLayout.LayoutParams(-1, 0, 1f))

    setContentView(root)

    bar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
      override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
        if (!fromUser) return
        val m = mp ?: return
        timeTxt?.text = fmt(m.currentPosition.coerceAtMost(m.duration * p / 1000)) + " / " + fmt(m.duration)
      }
      override fun onStartTrackingTouch(sb: SeekBar?) { dragging = true }
      override fun onStopTrackingTouch(sb: SeekBar?) {
        dragging = false
        val m = mp ?: return
        if (m.duration > 0) m.seekTo((m.duration.toLong() * (sb?.progress ?: 0) / 1000).toInt())
      }
    })

    val uri = intent.getStringExtra("uri") ?: run { finish(); return }
    vv?.setOnPreparedListener { m ->
      mp = m
      m.setOnCompletionListener { playBtn?.text = "▶" }
      applySpeed()
      vv?.start()
      playBtn?.text = "❚❚"
      h.post(tick)
    }
    vv?.setOnErrorListener { _, _, _ ->
      Toast.makeText(this, "الجهاز مقدرش يشغل الملف ده هنا. جرّب تفتحه من المعرض.", Toast.LENGTH_LONG).show()
      true
    }
    vv?.setVideoURI(Uri.parse(uri))
  }

  private fun sync() {
    val m = mp ?: return
    val d = m.duration
    if (d > 0) {
      if (!dragging) bar?.progress = (m.currentPosition.toLong() * 1000 / d).toInt()
      timeTxt?.text = fmt(m.currentPosition) + " / " + fmt(d)
    }
  }

  private fun seekBy(ms: Int) {
    val m = mp ?: return
    val p = (m.currentPosition + ms).coerceIn(0, if (m.duration > 0) m.duration else 0)
    m.seekTo(p)
    sync()
  }

  private fun toggle() {
    val v = vv ?: return
    if (v.isPlaying) { v.pause(); playBtn?.text = "▶" } else { applySpeed(); v.start(); playBtn?.text = "❚❚" }
  }

  private fun cycleSpeed() {
    si = (si + 1) % speeds.size
    applySpeed()
    speedBtn?.text = "×" + speeds[si].toString().removeSuffix(".0")
  }

  private fun applySpeed() {
    val m = mp ?: return
    try {
      val wasPlaying = m.isPlaying
      m.playbackParams = m.playbackParams.setSpeed(speeds[si])
      if (!wasPlaying) m.pause()
    } catch (_: Throwable) {
      Toast.makeText(this, "الجهاز مش بيدعم تغيير السرعة", Toast.LENGTH_SHORT).show()
    }
  }

  override fun onPause() { super.onPause(); h.removeCallbacks(tick); try { if (vv?.isPlaying == true) { vv?.pause(); playBtn?.text = "▶" } } catch (_: Throwable) {} }
  override fun onResume() { super.onResume(); h.post(tick) }
  override fun onDestroy() { super.onDestroy(); h.removeCallbacks(tick); try { mp?.release() } catch (_: Throwable) {} }
}
