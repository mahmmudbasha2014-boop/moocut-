package shot
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.webkit.CookieManager
import app.mahmoud.downloader.Main
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Settings tab with both sites signed in, so the ✓ lines show next to the sign-in/sign-out buttons. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-w393dp-h873dp-xxhdpi")
class SettingsLoginShotTest {
  @Test fun settingsSignedIn() {
    CookieManager.getInstance().setCookie("https://www.youtube.com", "SAPISID=abc123; Path=/")
    CookieManager.getInstance().setCookie("https://www.facebook.com", "c_user=100012345; Path=/")
    val a = Robolectric.buildActivity(Main::class.java).setup().get()
    val m = Main::class.java.getDeclaredMethod("show", Int::class.java); m.isAccessible = true
    m.invoke(a, 3)
    val v = a.window.decorView
    v.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY))
    v.layout(0, 0, 1080, 2400)
    val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
    v.draw(Canvas(bmp))
    File("/tmp/shots").mkdirs()
    File("/tmp/shots/settings-signed-in.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    CookieManager.getInstance().removeAllCookies(null)
  }
}
