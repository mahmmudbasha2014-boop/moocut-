package shot

import app.mahmoud.downloader.TikTok
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Bare-bones HTTP server for the transfer tests (the JDK's own server is not on the Android test classpath). */
private class MiniServer(private val route: (path: String, range: String?) -> Resp) : java.io.Closeable {
  class Resp(val code: Int, val body: ByteArray?)
  val ranges: MutableList<String> = java.util.Collections.synchronizedList(ArrayList<String>())
  var chunked: ByteArray? = null
  var chunkDelayMs = 0L
  private val ss = java.net.ServerSocket(0, 50, java.net.InetAddress.getByName("127.0.0.1"))
  val port: Int get() = ss.localPort
  init {
    Thread {
      while (!ss.isClosed) {
        try { val s = ss.accept(); Thread { serve(s) }.apply { isDaemon = true; start() } } catch (_: Throwable) { break }
      }
    }.apply { isDaemon = true; start() }
  }
  private fun serve(s: java.net.Socket) {
    try {
      val inp = java.io.BufferedReader(java.io.InputStreamReader(s.getInputStream(), "ISO-8859-1"))
      val first = inp.readLine() ?: return
      val path = first.split(" ").getOrNull(1) ?: "/"
      var range: String? = null
      while (true) {
        val l = inp.readLine() ?: break
        if (l.isEmpty()) break
        if (l.lowercase().startsWith("range:")) range = l.substringAfter(":").trim()
      }
      ranges.add(range ?: "none")
      val out = s.getOutputStream()
      val slow = chunked
      if (slow != null) {
        out.write(("HTTP/1.1 200 OK\r\nContent-Length: " + slow.size + "\r\nConnection: close\r\n\r\n").toByteArray())
        var i = 0
        while (i < slow.size) {
          val n = minOf(25_000, slow.size - i)
          out.write(slow, i, n); out.flush(); i += n
          if (chunkDelayMs > 0) Thread.sleep(chunkDelayMs)
        }
        out.close(); return
      }
      val r = route(path, range)
      val body = r.body ?: ByteArray(0)
      out.write(("HTTP/1.1 " + r.code + " X\r\nContent-Length: " + body.size + "\r\nAccept-Ranges: bytes\r\nConnection: close\r\n\r\n").toByteArray())
      out.write(body); out.flush(); out.close()
    } catch (_: Throwable) {} finally { try { s.close() } catch (_: Throwable) {} }
  }
  override fun close() { try { ss.close() } catch (_: Throwable) {} }
}

/** TikTok reading and downloading, against the real page TikTok served and a local server for the transfer. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TikTokTest {

  private fun fixture(name: String): String =
    javaClass.classLoader!!.getResourceAsStream("tiktok/$name")!!.bufferedReader().readText()

  @Test fun linkShapes() {
    assertTrue(TikTok.isTikTok("https://www.tiktok.com/@nor.wa.hekma/video/7715506720528682248"))
    assertTrue(TikTok.isTikTok("https://vm.tiktok.com/ZMabc123/"))
    assertFalse(TikTok.isTikTok("https://www.youtube.com/watch?v=abc"))
    assertEquals("7715506720528682248", TikTok.idOf("https://www.tiktok.com/@nor.wa.hekma/video/7715506720528682248"))
    assertEquals("7715506720528682248", TikTok.idOf("https://www.tiktok.com/@x/photo/7715506720528682248?is_from_webapp=1"))
    assertEquals("7715506720528682248", TikTok.idOf("https://m.tiktok.com/v/7715506720528682248.html"))
    assertEquals("7715506720528682248", TikTok.idOf("https://www.tiktok.com/share/video/7715506720528682248?share_item_id=7715506720528682248"))
    assertNull(TikTok.idOf("https://www.tiktok.com/@someone"))
  }

  @Test fun titleIsUsableAsFileName() {
    val t = TikTok.cleanTitle("دعاء جميل تحفظه ☀️ #دعاء #اسلاميات https://basha71.gumroad.com/l/dzwfgo?utm_source=tiktok_nour", "1")
    assertFalse(t.contains("#"))
    assertFalse(t.contains("http"))
    assertTrue(t.startsWith("دعاء جميل"))
    assertFalse(t.contains("/") || t.contains("|") || t.contains("\n"))
    assertEquals("tiktok 9", TikTok.cleanTitle("   #a  #b ", "9"))
  }

  @Test fun readsRealPost() {
    val p = TikTok.parse(fixture("video.html"), "7715506720528682248")
    assertNotNull(p)
    p!!
    assertEquals("7715506720528682248", p.id)
    assertTrue(p.title.contains("دعاء"))
    assertEquals("nor.wa.hekma", p.author)
    assertTrue("expected a video link", p.streams.isNotEmpty())
    assertTrue(p.streams.all { it.url.startsWith("http") })
    assertTrue("expected the sound track", p.audio.startsWith("http"))
    assertTrue(p.images.isEmpty())
  }

  @Test fun readsPostWhenIdUnknown() {
    // links that come without the id (short links) still parse, using the post the page carries
    val p = TikTok.parse(fixture("video.html"), null)
    assertNotNull(p)
    assertTrue(p!!.streams.isNotEmpty())
  }

  @Test fun loginWallGivesNothing() {
    assertNull(TikTok.parse("<html><body>Please log in to continue</body></html>"))
    assertNull(TikTok.parse("<script id=\"__UNIVERSAL_DATA_FOR_REHYDRATION__\">not json</script>"))
    assertNull(TikTok.parse("<script id=\"__UNIVERSAL_DATA_FOR_REHYDRATION__\">{\"__DEFAULT_SCOPE__\":{}}</script>"))
  }

  @Test fun readsPhotoPost() {
    val json = """
      {"__DEFAULT_SCOPE__":{"webapp.video-detail":{"itemInfo":{"itemStruct":{
        "id":"7715506720528682249","desc":"بوست صور #test","author":{"uniqueId":"nor.wa.hekma"},
        "imagePost":{"images":[
          {"imageURL":{"urlList":["https://p16.tiktokcdn.com/a.jpeg","https://p16.tiktokcdn.com/a2.jpeg"]}},
          {"imageURL":{"urlList":["https://p16.tiktokcdn.com/b.jpeg"]}}]},
        "music":{"playUrl":"https://v16m.tiktokcdn.com/sound.mp3"}}}}}}
    """.trimIndent()
    val p = TikTok.parse("<script id=\"__UNIVERSAL_DATA_FOR_REHYDRATION__\">" + json + "</script>", "7715506720528682249")
    assertNotNull(p)
    assertEquals(listOf("https://p16.tiktokcdn.com/a.jpeg", "https://p16.tiktokcdn.com/b.jpeg"), p!!.images)
    assertEquals("https://v16m.tiktokcdn.com/sound.mp3", p.audio)
    assertTrue(p.streams.isEmpty())
  }

  @Test fun qualityChoice() {
    val p = TikTok.Post("1", "t", "a", listOf(
      TikTok.Stream("u480", 480, 1),
      TikTok.Stream("u720", 720, 2),
      TikTok.Stream("u1080", 1080, 3)
    ), "", emptyList())
    assertEquals("u1080", TikTok.pick(p, 0).first().url)
    assertEquals("u1080", TikTok.pick(p, 1).first().url)
    assertEquals("u720", TikTok.pick(p, 2).first().url)
    assertEquals("u480", TikTok.pick(p, 3).first().url)
    // every other stream stays as a fallback
    assertEquals(3, TikTok.pick(p, 3).size)
    // posts with no sizes keep the order TikTok gave
    val flat = TikTok.Post("2", "t", "a", listOf(TikTok.Stream("a", 0, 0), TikTok.Stream("b", 0, 0)), "", emptyList())
    assertEquals(listOf("a", "b"), TikTok.pick(flat, 2).map { it.url })
  }

  @Test fun downloadFallsToSecondLinkAndResumes() {
    val body = ByteArray(300_000) { (it % 251).toByte() }
    val server = MiniServer { path, range ->
      if (path.startsWith("/bad")) MiniServer.Resp(403, null)
      else {
        val from = (range ?: "").removePrefix("bytes=").removeSuffix("-").toLongOrNull() ?: 0L
        MiniServer.Resp(206, body.copyOfRange(from.toInt(), body.size))
      }
    }
    try {
      val base = "http://127.0.0.1:" + server.port
      val dest = File.createTempFile("tkx", ".mp4"); dest.delete()
      assertTrue(TikTok.download(listOf(base + "/bad", base + "/good"), dest, null, { false }) { _, _ -> })
      assertEquals(body.size.toLong(), dest.length())
      assertEquals(listOf("none", "none"), server.ranges.toList())

      // a half file must continue with a range request, not start over
      val dest2 = File.createTempFile("tkx2", ".mp4")
      dest2.writeBytes(body.copyOfRange(0, 120_000))
      server.ranges.clear()
      assertTrue(TikTok.download(listOf(base + "/good"), dest2, null, { false }) { _, _ -> })
      assertEquals(listOf("bytes=120000-"), server.ranges.toList())
      assertEquals(body.size.toLong(), dest2.length())
      assertArrayEquals(body, dest2.readBytes())
      dest.delete(); dest2.delete()
    } finally { server.close() }
  }

  @Test fun stopKeepsPartialFileForLater() {
    val server = MiniServer { _, _ -> MiniServer.Resp(200, ByteArray(0)) }
    server.chunked = ByteArray(5_000_000) { 7 }
    server.chunkDelayMs = 5
    try {
      val dest = File.createTempFile("tkx3", ".mp4"); dest.delete()
      var seen = 0L
      val ok = TikTok.download(listOf("http://127.0.0.1:" + server.port + "/big"), dest, null, { seen > 100_000 }) { d, _ -> seen = d }
      assertFalse(ok)
      assertTrue("partial file must stay for a resume", dest.exists() && dest.length() > 0)
      dest.delete()
    } finally { server.close() }
  }
}
