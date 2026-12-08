package shot
import app.mahmoud.downloader.Core
import app.mahmoud.downloader.TikTok
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.HttpURLConnection
import java.net.URL

/** Nothing in the download path may need an account: no cookie file, and YouTube gets a multi-client fallback. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NoLoginTest {

  @Test fun youtubeGetsClientFallback() {
    val args = Core.extractorArgs("https://youtube.com/shorts/abc")
    assertNotNull(args)
    assertTrue(args!!.startsWith("youtube:player_client="))
    assertTrue(args.contains("android_vr"))
    assertTrue(args.contains("tv"))
    assertTrue(args.contains("ios"))
    assertFalse(args.contains("cookie"))
    assertEquals(args, Core.extractorArgs("https://www.youtube.com/watch?v=x"))
    assertEquals(args, Core.extractorArgs("https://youtu.be/x"))
  }

  @Test fun otherSitesGetNoSpecialArgs() {
    assertNull(Core.extractorArgs("https://www.tiktok.com/@a/video/1"))
    assertNull(Core.extractorArgs("https://www.facebook.com/watch/?v=1"))
    assertNull(Core.extractorArgs("https://www.instagram.com/reel/x/"))
  }

  @Test fun engineUpdateIsOfferedOnRejection() {
    assertTrue(Core.needsEngineUpdate("يوتيوب رفض الفيديو من غير حساب. جرّب «تحديث المحرك»"))
    assertFalse(Core.needsEngineUpdate("الفيديو خاص ومينفعش يتحمل."))
  }

  /** The anonymous page cookies TikTok sets must come back on the media request, with no account. */
  @Test fun tiktokJarKeepsPageCookies() {
    TikTok.Jar.install(); TikTok.Jar.clear()
    val ss = java.net.ServerSocket(0, 10, java.net.InetAddress.getByName("127.0.0.1"))
    val port = ss.localPort
    val worker = Thread {
      while (!ss.isClosed) {
        val sock = try { ss.accept() } catch (_: Throwable) { break }
        try {
          sock.use { c ->
            val reader = c.getInputStream().bufferedReader()
            val requestLine = reader.readLine() ?: return@use
            val headers = StringBuilder()
            while (true) { val h = reader.readLine() ?: break; if (h.isEmpty()) break; headers.append(h).append("\n") }
            val path = requestLine.split(" ").getOrNull(1) ?: "/"
            val allowed = path == "/page" || (headers.contains("Cookie:") && headers.contains("ttwid=anon123") && headers.contains("tt_chain_token=chain456"))
            val body = if (path == "/page") "ok" else "video"
            val setCookie = if (path == "/page") "Set-Cookie: ttwid=anon123; Path=/\r\nSet-Cookie: tt_chain_token=chain456; Path=/\r\n" else ""
            val head = "HTTP/1.1 " + (if (allowed) "200 OK" else "403 Forbidden") + "\r\n" + setCookie +
              "Content-Type: text/plain\r\nContent-Length: " + body.length + "\r\nConnection: close\r\n\r\n"
            c.getOutputStream().write((head + body).toByteArray()); c.getOutputStream().flush()
          }
        } catch (_: Throwable) {}
      }
    }
    worker.isDaemon = true; worker.start()
    try {
      val base = "http://127.0.0.1:" + port
      val page = java.net.URL(base + "/page").openConnection() as HttpURLConnection
      assertEquals(200, page.responseCode); page.inputStream.readBytes(); page.disconnect()
      val header = TikTok.Jar.header(base + "/media")
      assertNotNull("page cookies were not kept", header)
      assertTrue(header!!, header.contains("ttwid=anon123"))
      val media = TikTok.open(base + "/media", TikTok.Jar.header(base + "/media"), -1)
      assertEquals(200, media.responseCode)
      assertEquals("video", media.inputStream.bufferedReader().readText())
      media.disconnect()
      // with the jar empty the same request is refused
      TikTok.Jar.clear()
      val blocked = TikTok.open(base + "/media", null, -1)
      assertEquals(403, blocked.responseCode); blocked.disconnect()
      // and once the page has been read, the connection carries the cookies by itself (no header passed)
      val again = java.net.URL(base + "/page").openConnection() as HttpURLConnection
      assertEquals(200, again.responseCode); again.inputStream.readBytes(); again.disconnect()
      val auto = TikTok.open(base + "/media", null, -1)
      assertEquals(200, auto.responseCode)
      assertEquals("video", auto.inputStream.bufferedReader().readText()); auto.disconnect()
    } finally { ss.close(); TikTok.Jar.clear() }
  }
}
