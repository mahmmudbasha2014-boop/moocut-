package shot
import android.graphics.*
import android.view.View
import androidx.test.core.app.ApplicationProvider
import app.mahmoud.downloader.Main
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-w393dp-h873dp-xxhdpi")
class ShotTest {
  @Test fun shots() {
    fun mk(t: String, st: String, pr: Float) = app.mahmoud.downloader.Item("i"+t.length+st, "https://x.com/"+st, 0, false).apply { title = t; state = st; progress = pr; eta = 42; size = "85.4MiB"; speed = "1.8MiB/s" }
    synchronized(app.mahmoud.downloader.Core) {
      app.mahmoud.downloader.Core.items.add(mk("فيديو تجريبي طويل جداً عشان نشوف السطرين ازاي بيظهروا في الكارت بتاع التحميل", "running", 63f))
      app.mahmoud.downloader.Core.items.add(mk("Some English Video Title - Official 4K", "done", 100f))
      app.mahmoud.downloader.Core.items.add(mk("Failed one", "failed", 0f))
      app.mahmoud.downloader.Core.items.add(mk("Queued thing", "queued", 0f))
      app.mahmoud.downloader.Core.items.add(mk("Paused playlist part 4 of 12", "paused", 0f).apply { sub = "4/12" })
    }
    val a = Robolectric.buildActivity(Main::class.java).setup().get()
    val m = Main::class.java.getDeclaredMethod("show", Int::class.java); m.isAccessible = true
    for ((i, n) in listOf(0 to "home", 1 to "subs", 2 to "downloads", 3 to "files", 4 to "more", 6 to "settings")) {
      m.invoke(a, i)
      val v = a.window.decorView
      v.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY))
      v.layout(0, 0, 1080, 2400)
      val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
      v.draw(Canvas(bmp))
      File("/tmp/shots").mkdirs()
      File("/tmp/shots/$n.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
  }

  @Test fun playerShot() {
    val i = android.content.Intent(ApplicationProvider.getApplicationContext(), app.mahmoud.downloader.Player::class.java)
      .putExtra("uri", "content://media/external/video/media/7").putExtra("title", "فيديو تجريبي لتجربة مشغل matube")
    val p = Robolectric.buildActivity(app.mahmoud.downloader.Player::class.java, i).setup().get()
    val v = p.window.decorView
    v.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY))
    v.layout(0, 0, 1080, 2400)
    val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
    v.draw(Canvas(bmp))
    File("/tmp/shots").mkdirs()
    File("/tmp/shots/player.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
  }

  @Test fun sheetShot() {
    val a = Robolectric.buildActivity(Main::class.java).setup().get()
    val m = Main::class.java.getDeclaredMethod("sheet", String::class.java, String::class.java)
    m.isAccessible = true
    m.invoke(a, "https://www.youtube.com/watch?v=abc123", "فيديو تجريبي من يوتيوب لشاشة الجودة")
    val d = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()
    if (d != null) {
      val v = d.window!!.decorView
      v.measure(View.MeasureSpec.makeMeasureSpec(900, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1600, View.MeasureSpec.AT_MOST))
      v.layout(0, 0, 900, v.measuredHeight)
      val bmp = Bitmap.createBitmap(900, v.measuredHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
      v.draw(Canvas(bmp))
      File("/tmp/shots").mkdirs()
      File("/tmp/shots/sheet.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
  }

  @Test fun resultsShot() {
    val a = Robolectric.buildActivity(Main::class.java).setup().get()
    val list = listOf(
      app.mahmoud.downloader.Entry("فيديو طويل جداً عن الاقتصاد المصري وقرار الفايدة ١٧ ديسمبر", "https://youtu.be/a", "", "12:04", "قناة الترندات", app.mahmoud.downloader.Sources.YOUTUBE),
      app.mahmoud.downloader.Entry("Nature Documentary 4K - Ocean", "https://youtu.be/b", "", "48:31", "BBC Earth", app.mahmoud.downloader.Sources.YOUTUBE),
      app.mahmoud.downloader.Entry("حلقة بودكاست عن البورصة", "https://youtu.be/c", "", "31:10", "بودكاست", app.mahmoud.downloader.Sources.YOUTUBE),
      app.mahmoud.downloader.Entry("Short clip", "https://youtu.be/d", "", "0:42", "ch", app.mahmoud.downloader.Sources.YOUTUBE)
    )
    val f = Main::class.java.getDeclaredField("results"); f.isAccessible = true; f.set(a, list)
    val m = Main::class.java.getDeclaredMethod("renderHome"); m.isAccessible = true; m.invoke(a)
    val v = a.window.decorView
    v.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY))
    v.layout(0, 0, 1080, 2400)
    val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
    v.draw(Canvas(bmp))
    File("/tmp/shots").mkdirs()
    File("/tmp/shots/results.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
  }
}
