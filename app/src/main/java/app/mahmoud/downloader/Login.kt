package app.mahmoud.downloader

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.Gravity
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** In-app sign-in page for a site. The session cookies stay in the phone's WebView store and the downloader reads them from there. */
class Login : Activity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val site = intent.getStringExtra("site") ?: "youtube"
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
    val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(Color.parseColor("#B71C1C")); setPadding(24, 16, 24, 16) }
    val title = TextView(this).apply { text = "تسجيل الدخول: " + Sites.label(site); setTextColor(Color.WHITE); textSize = 16f }
    bar.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
    bar.addView(Button(this).apply { text = "تم"; setOnClickListener { finish() } })
    col.addView(bar)
    val hint = TextView(this).apply {
      textSize = 12f
      setTextColor(Color.parseColor("#B71C1C"))
      setPadding(24, 12, 24, 12)
      visibility = View.GONE
    }
    col.addView(hint)
    val web = WebView(this)
    web.settings.javaScriptEnabled = true; web.settings.domStorageEnabled = true
    web.settings.userAgentString = Sites.LOGIN_UA
    CookieManager.getInstance().setAcceptCookie(true)
    CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
    web.webViewClient = object : WebViewClient() {
      override fun onPageFinished(v: WebView, u: String?) {
        CookieManager.getInstance().flush()
        val page = u ?: ""
        if (site == "youtube" && (page.contains("deniedsigninrejected") || page.contains("signin/rejected") || page.contains("signin/v2/rejected"))) {
          hint.text = "جوجل رفضت تسجيل الدخول جوه التطبيق. اقفل الصفحة دي، وفي الإعدادات استورد ملف cookies.txt بدل تسجيل الدخول."
          hint.visibility = View.VISIBLE
        }
        if (Sites.loggedIn(site)) {
          title.text = "✓ تم تسجيل الدخول: " + Sites.label(site) + " (اضغط تم)"
          hint.visibility = View.GONE
        }
      }
    }
    col.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
    setContentView(col)
    web.loadUrl(Sites.loginUrl(site))
  }
}

/** Which sites the app can sign in to, and whether a session cookie is present. */
object Sites {
  const val LOGIN_UA = "Mozilla/5.0 (Linux; Android 13; Redmi Note 11) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
  fun label(site: String) = if (site == "facebook") "فيسبوك" else "يوتيوب"
  fun loginUrl(site: String) = if (site == "facebook") "https://m.facebook.com/login/" else "https://accounts.google.com/ServiceLogin?service=youtube&continue=https%3A%2F%2Fm.youtube.com%2F"
  /** "youtube" or "facebook" for a link, else null. */
  fun siteOf(url: String): String? {
    val h = try { java.net.URI(url.trim()).host?.lowercase() ?: "" } catch (_: Throwable) { "" }
    return when {
      h.endsWith("youtube.com") || h == "youtu.be" -> "youtube"
      h.endsWith("facebook.com") || h == "fb.watch" || h.endsWith("fb.com") -> "facebook"
      else -> null
    }
  }
  fun hasSession(header: String?, site: String): Boolean {
    if (header.isNullOrBlank()) return false
    val wanted = if (site == "facebook") listOf("c_user") else listOf("SAPISID", "__Secure-3PSID", "LOGIN_INFO")
    return header.split(";").any { part ->
      val kv = part.trim()
      val name = kv.substringBefore("=").trim()
      val value = if (kv.contains("=")) kv.substringAfter("=").trim() else ""
      value.isNotEmpty() && wanted.any { it.equals(name, true) }
    }
  }
  fun loggedIn(site: String): Boolean = try {
    val u = if (site == "facebook") "https://www.facebook.com" else "https://www.youtube.com"
    hasSession(CookieManager.getInstance().getCookie(u), site)
  } catch (_: Throwable) { false }
  /** Clears the site's cookies. Returns true when no session cookie is left. */
  fun logout(site: String): Boolean {
    val cm = CookieManager.getInstance()
    val urls = if (site == "facebook") listOf("https://www.facebook.com", "https://m.facebook.com") else listOf("https://www.youtube.com", "https://m.youtube.com", "https://accounts.google.com", "https://www.google.com")
    urls.forEach { u -> (cm.getCookie(u) ?: "").split(";").forEach { kv ->
      val n = kv.trim().substringBefore("=")
      if (n.isNotEmpty()) { val host = java.net.URI(u).host; listOf(host, "." + host.removePrefix("www.").removePrefix("m.").removePrefix("accounts.")).forEach { d -> cm.setCookie(u, "$n=; Max-Age=0; Domain=$d; Path=/") } }
    } }
    cm.flush()
    return !loggedIn(site)
  }
}
