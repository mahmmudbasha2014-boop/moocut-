package shot
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebView
import app.mahmoud.downloader.Login
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Renders the sign-in page so its top bar and the Google-rejection hint can be eyeballed. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-w393dp-h873dp-xxhdpi")
class LoginShotTest {
  private fun shot(a: Login, name: String) {
    val v = a.window.decorView
    v.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY))
    v.layout(0, 0, 1080, 2400)
    val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
    v.draw(Canvas(bmp))
    File("/tmp/shots").mkdirs()
    File("/tmp/shots/$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
  }

  @Test fun loginShots() {
    val i = Intent(RuntimeEnvironment.getApplication(), Login::class.java).putExtra("site", "youtube")
    val a = Robolectric.buildActivity(Login::class.java, i).setup().get()
    shot(a, "login-1-open")
    val web = a.window.decorView.findViewWithTag<WebView>("none") ?: firstWeb(a.window.decorView)
    val client = shadowOf(web).webViewClient
    client.onPageFinished(web, "https://accounts.google.com/signin/rejected?rrk=1")
    shot(a, "login-2-rejected")
    CookieManager.getInstance().setCookie("https://www.youtube.com", "SAPISID=abc123; Path=/")
    client.onPageFinished(web, "https://m.youtube.com/")
    shot(a, "login-3-signed-in")
    CookieManager.getInstance().removeAllCookies(null)
  }

  private fun firstWeb(v: View): WebView {
    if (v is WebView) return v
    if (v is android.view.ViewGroup) for (k in 0 until v.childCount) { val r = runCatching { firstWeb(v.getChildAt(k)) }; if (r.isSuccess) return r.getOrThrow() }
    throw IllegalStateException("no webview")
  }
}
