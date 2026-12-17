package shot

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import app.mahmoud.downloader.Core
import app.mahmoud.downloader.Main
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The download sheet was rebuilt on a plain Dialog; this proves the download button still enqueues. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SheetTest {
  private fun find(view: View, label: String): View? {
    if (view is TextView && view.text?.toString() == label) return view
    if (view is ViewGroup) for (i in 0 until view.childCount) find(view.getChildAt(i), label)?.let { return it }
    return null
  }

  @Test fun sheetDownloadButtonEnqueues() {
    synchronized(Core) { Core.items.clear() }
    val a = Robolectric.buildActivity(Main::class.java).setup().get()
    val m = Main::class.java.getDeclaredMethod("sheet", String::class.java, String::class.java)
    m.isAccessible = true
    m.invoke(a, "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "اختبار")
    val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
    assertTrue("sheet dialog did not open", d != null)
    val content = d.window!!.decorView
    var btn = find(content, "تحميل")
    assertTrue("download button not found in sheet", btn != null)
    // The label sits inside the pill; Android sends the tap to the clickable parent.
    while (btn != null && !btn.isClickable && btn.parent is View) btn = btn.parent as View
    assertTrue("download pill is not clickable", btn != null && btn.isClickable)
    btn!!.performClick()
    val queued = synchronized(Core) { Core.items.count { it.url.contains("dQw4w9WgXcQ") } }
    assertTrue("nothing was queued after pressing تحميل (queued=$queued)", queued >= 1)
  }
}
