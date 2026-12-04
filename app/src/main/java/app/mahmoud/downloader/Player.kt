package app.mahmoud.downloader

import android.app.Activity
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

  private fun fmt(ms: Int): String {
    val s = ms / 1000
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
  }

  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    window.statusBarColor = Color.BLACK
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.BLACK) }

    val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), dp(10), dp(12), dp(6)) }
    top.addView(TextView(this).apply {
      text = intent.getStringExtra("title") ?: ""
      setTextColor(Color.WHITE)
      textSize = 14f
      maxLines = 2
      setPadding(0, 0, dp(10), 0)
    }, LinearLayout.LayoutParams(0, -2, 1f))
    top.addView(TextView(this).apply {
      text = "✕"; setTextColor(Color.WHITE); textSize = 18f; gravity = Gravity.CENTER
      isClickable = true
      setOnClickListener { finish() }
      layoutParams = LinearLayout.LayoutParams(dp(44), dp(40))
    })
    root.addView(top)

    val frame = FrameLayout(this)
    vv = VideoView(this)
    frame.addView(vv, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
    root.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f))

    val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(6), dp(10), dp(14)) }
    bar = SeekBar(this).apply { max = 1000; progressTintList = ColorStateList.valueOf(Color.parseColor("#FF5252")); thumbTintList = ColorStateList.valueOf(Color.parseColor("#FF5252")) }
    panel.addView(bar, LinearLayout.LayoutParams(-1, -2))
    timeTxt = TextView(this).apply { text = "0:00 / 0:00"; setTextColor(Color.parseColor("#CCCCCC")); textSize = 12f; gravity = Gravity.CENTER }
    panel.addView(timeTxt)
    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, dp(8), 0, 0) }
    row.addView(ctl("−10", 60) { seekBy(-10000) })
    val pb = ctl("▶", 70) { toggle() }
    playBtn = pb
    row.addView(pb)
    row.addView(ctl("+10", 60) { seekBy(10000) })
    val sb = ctl("×1", 70) { cycleSpeed() }
    speedBtn = sb
    row.addView(sb)
    panel.addView(row)
    root.addView(panel)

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
