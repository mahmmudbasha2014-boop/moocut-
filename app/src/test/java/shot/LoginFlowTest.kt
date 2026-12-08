package shot

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.widget.Button
import android.widget.TextView
import app.mahmoud.downloader.Login
import app.mahmoud.downloader.Sites
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowWebView

/** The in-app sign-in page opens on the right URL and closes with «تم» or back. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LoginFlowTest {

  private fun launch(site: String): Login {
    val i = Intent(org.robolectric.RuntimeEnvironment.getApplication(), Login::class.java).putExtra("site", site)
    return Robolectric.buildActivity(Login::class.java, i).setup().get()
  }

  private fun walk(v: View, out: MutableList<View>) {
    out.add(v)
    if (v is ViewGroup) for (k in 0 until v.childCount) walk(v.getChildAt(k), out)
  }

  private fun all(a: Login): List<View> = mutableListOf<View>().also { walk(a.findViewById(android.R.id.content), it) }

  private fun web(a: Login) = all(a).filterIsInstance<WebView>().first()
  private fun closeButton(a: Login) = all(a).filterIsInstance<Button>().first { it.text.toString() == "تم" }
  private fun title(a: Login) = all(a).filterIsInstance<TextView>().first { it.text.contains("تسجيل الدخول") }

  @Test fun youtubePageOpens() {
    val a = launch("youtube")
    val url = shadowOf(web(a)).lastLoadedUrl
    assertNotNull(url)
    assertTrue(url, url!!.startsWith("https://accounts.google.com/ServiceLogin"))
    assertTrue(url.contains("service=youtube"))
    assertTrue(web(a).settings.javaScriptEnabled)
    assertEquals(Sites.LOGIN_UA, web(a).settings.userAgentString)
    assertTrue(title(a).text.contains("يوتيوب"))
    assertFalse(a.isFinishing)
  }

  @Test fun facebookPageOpens() {
    val a = launch("facebook")
    val url = shadowOf(web(a)).lastLoadedUrl
    assertNotNull(url)
    assertTrue(url, url!!.startsWith("https://m.facebook.com/login"))
    assertTrue(title(a).text.contains("فيسبوك"))
  }

  @Test fun unknownSiteFallsBackToYoutube() {
    val a = launch("nonsense")
    assertTrue(shadowOf(web(a)).lastLoadedUrl!!.contains("accounts.google.com"))
  }

  @Test fun closeButtonFinishes() {
    val a = launch("youtube")
    closeButton(a).performClick()
    assertTrue(a.isFinishing)
  }

  @Test fun backFinishes() {
    val a = launch("facebook")
    a.onBackPressed()
    assertTrue(a.isFinishing)
  }

  @Test fun pageFinishShowsTickWhenSessionPresent() {
    CookieManager.getInstance().setCookie("https://www.youtube.com", "SAPISID=abc123; Path=/")
    val a = launch("youtube")
    // the activity's WebViewClient reacts to onPageFinished
    val client = shadowOf(web(a)).webViewClient
    assertNotNull(client)
    client.onPageFinished(web(a), "https://m.youtube.com/")
    assertTrue(title(a).text.startsWith("✓"))
    CookieManager.getInstance().removeAllCookies(null)
  }

  @Test fun emptyCookieValueIsNotASession() {
    assertFalse(Sites.hasSession("c_user=; xs=1", "facebook"))
    assertFalse(Sites.hasSession("SAPISID=; __Secure-3PSID=; LOGIN_INFO=", "youtube"))
    assertTrue(Sites.hasSession("SAPISID=abc", "youtube"))
    assertTrue(Sites.hasSession("x=1; LOGIN_INFO=zzz", "youtube"))
    assertTrue(Sites.hasSession("c_user=12345", "facebook"))
  }

  @Test fun googleRejectionShowsHint() {
    val a = launch("youtube")
    val client = shadowOf(web(a)).webViewClient
    client.onPageFinished(web(a), "https://accounts.google.com/signin/rejected?rrk=1")
    val hint = all(a).filterIsInstance<TextView>().firstOrNull { it.text.contains("cookies.txt") }
    assertNotNull(hint)
    assertEquals(View.VISIBLE, hint!!.visibility)
    assertFalse(a.isFinishing)
  }

  @Test fun rejectionHintOnlyOnYoutube() {
    val a = launch("facebook")
    val client = shadowOf(web(a)).webViewClient
    client.onPageFinished(web(a), "https://accounts.google.com/signin/rejected")
    val shown = all(a).filterIsInstance<TextView>().filter { it.text.contains("cookies.txt") && it.visibility == View.VISIBLE }
    assertTrue(shown.isEmpty())
  }

  @Test fun logoutClearsSession() {
    CookieManager.getInstance().setCookie("https://www.facebook.com", "c_user=12345; Path=/")
    assertTrue(Sites.loggedIn("facebook"))
    Sites.logout("facebook")
    assertFalse(Sites.loggedIn("facebook"))
    CookieManager.getInstance().removeAllCookies(null)
  }
}
