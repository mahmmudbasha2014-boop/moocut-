package app.mahmoud.downloader

import android.app.Activity
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class Player : Activity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
    val vv = VideoView(this)
    root.addView(vv, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER))
    val tv = TextView(this).apply { setTextColor(Color.WHITE); text = intent.getStringExtra("title") ?: ""; setPadding(24, 40, 24, 8); maxLines = 1 }
    root.addView(tv, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))
    setContentView(root)
    val mc = MediaController(this); mc.setAnchorView(vv); vv.setMediaController(mc)
    vv.setOnErrorListener { _, _, _ -> Toast.makeText(this, "الجهاز مقدرش يشغل الملف ده هنا. افتحه من المعرض.", Toast.LENGTH_LONG).show(); true }
    vv.setVideoURI(Uri.parse(intent.getStringExtra("uri")))
    vv.setOnPreparedListener { vv.start(); mc.show(0) }
  }
}
