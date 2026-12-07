package shot
import app.mahmoud.downloader.Core
import app.mahmoud.downloader.Item
import android.net.Uri
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FeaturesTest {
  @Test fun parseLine() {
    val it = Item("a", "https://x.com/a", 0, false)
    Core.parseProgressLine("[download]  45.2% of ~50.00MiB at 1.50MiB/s ETA 00:30", it)
    assertEquals("50.00MiB", it.size)
    assertEquals("1.50MiB/s", it.speed)
    val it2 = Item("b", "https://x.com/b", 0, false)
    Core.parseProgressLine("[download]  12.0% of 3.21GiB at 850.00KiB/s", it2)
    assertEquals("3.21GiB", it2.size)
    assertEquals("850.00KiB/s", it2.speed)
    val it3 = Item("c", "https://x.com/c", 0, false)
    Core.parseProgressLine("[download] 100% of 5.00MiB in 00:04", it3)
    assertEquals("5.00MiB", it3.size)
    assertEquals("", it3.speed)
    Core.parseProgressLine(null, it3)
    assertEquals("5.00MiB", it3.size)
  }

  @Test fun wifiRule() {
    assertFalse(Core.wifiBlocked(false, hasWifi = false, hasEth = false, unmetered = false))
    assertTrue(Core.wifiBlocked(true, hasWifi = false, hasEth = false, unmetered = false))
    assertFalse(Core.wifiBlocked(true, hasWifi = true, hasEth = false, unmetered = false))
    assertFalse(Core.wifiBlocked(true, hasWifi = false, hasEth = true, unmetered = false))
    assertFalse(Core.wifiBlocked(true, hasWifi = false, hasEth = false, unmetered = true))
  }

  @Test fun dedupe() {
    synchronized(Core) {
      Core.items.clear()
      Core.items.add(Item("r1", "https://x.com/live", 0, false).apply { state = "running" })
      Core.items.add(Item("d1", "https://x.com/old", 0, false).apply { state = "done" })
    }
    val (fresh, skipped) = Core.filterNew(listOf("https://x.com/live", "https://x.com/old", "https://x.com/new"))
    assertEquals(1, skipped)
    assertEquals(listOf("https://x.com/old", "https://x.com/new"), fresh)
    synchronized(Core) { Core.items.clear() }
  }

  @Test fun sizes() {
    assertEquals("512 B", Core.humanSize(512))
    assertEquals("1.5 MB", Core.humanSize(1536 * 1024))
    assertEquals("2.0 GB", Core.humanSize(2L * 1024 * 1024 * 1024))
    assertEquals("", Core.humanSize(0))
  }

  @Test fun siteNames() {
    assertEquals("YouTube", Core.hostOf("https://www.youtube.com/watch?v=abc"))
    assertEquals("YouTube", Core.hostOf("https://youtu.be/abc"))
    assertEquals("YouTube", Core.hostOf("https://m.youtube.com/watch?v=abc"))
    assertEquals("TikTok", Core.hostOf("https://vm.tiktok.com/ZMabc/"))
    assertEquals("Instagram", Core.hostOf("https://www.instagram.com/reel/x/"))
    assertEquals("Facebook", Core.hostOf("https://fb.watch/abc/"))
    assertEquals("X", Core.hostOf("https://x.com/u/status/1"))
    assertEquals("X", Core.hostOf("https://mobile.twitter.com/u/status/1"))
    assertEquals("example.org", Core.hostOf("https://example.org/v/1"))
    assertEquals("", Core.hostOf("not a link"))
  }

  @Test fun qualityLabels() {
    assertEquals("أفضل جودة", Core.modeLabel(0, true))
    assertEquals("1080", Core.modeLabel(1, true))
    assertEquals("720", Core.modeLabel(2, false))
    assertEquals("480", Core.modeLabel(3, true))
    assertEquals("MP3", Core.modeLabel(4, true))
    assertEquals("صوت", Core.modeLabel(4, false))
  }

  @Test fun filesFilterAndSort() {
    fun m(n: String, k: Int, s: Long) = Core.Media(android.net.Uri.parse("content://x/" + n), n, s, k)
    val all = listOf(m("c.mp4", 0, 300), m("a.mp3", 1, 100), m("b.jpg", 2, 200))
    assertEquals(3, Core.filterMedia(all, "", -1, Core.SORT_NEW).size)
    assertEquals(listOf("a.mp3"), Core.filterMedia(all, "", 1, Core.SORT_NEW).map { it.name })
    assertEquals(listOf("b.jpg"), Core.filterMedia(all, "B.J", -1, Core.SORT_NEW).map { it.name })
    assertEquals(listOf("c.mp4", "b.jpg", "a.mp3"), Core.filterMedia(all, "", -1, Core.SORT_BIG).map { it.name })
    assertEquals(listOf("b.jpg", "a.mp3", "c.mp4"), Core.filterMedia(all, "", -1, Core.SORT_OLD).map { it.name })
    assertEquals(listOf("a.mp3", "b.jpg", "c.mp4"), Core.filterMedia(all, "", -1, Core.SORT_NAME).map { it.name })
    assertEquals(0, Core.filterMedia(all, "zzz", -1, Core.SORT_NEW).size)
  }

  @Test fun playlistCounter() {
    assertEquals("3/12", Core.itemCounter("[download] Downloading item 3 of 12"))
    assertEquals(null, Core.itemCounter("[download]  45.2% of 5MiB at 1MiB/s"))
    assertEquals(null, Core.itemCounter(null))
  }

  @Test fun cookiesFile() {
    val t = Core.cookieText("www.instagram.com", "csrftoken=abc; mid=xyz")
    val lines = t.trim().split("\n")
    assertEquals("# Netscape HTTP Cookie File", lines[0])
    assertEquals("www.instagram.com\tTRUE\t/\tFALSE\t0\tcsrftoken\tabc", lines[1])
    assertEquals("www.instagram.com\tTRUE\t/\tFALSE\t0\tmid\txyz", lines[2])
    assertEquals("", Core.cookieText("", "a=b"))
    assertEquals("", Core.cookieText("x.com", ""))
    assertEquals("", Core.cookieText("x.com", "novalue"))
  }

  @Test fun audioFormatLabel() {
    assertEquals("MP3", Core.modeLabel(4, true, "mp3"))
    assertEquals("M4A", Core.modeLabel(4, true, "m4a"))
    assertEquals("صوت", Core.modeLabel(4, false, "m4a"))
  }

  @Test fun youtubeGateMessage() {
    val gate = Core.explain("ERROR: [youtube] sV2ppGdJX4Q: Sign in to confirm you’re not a bot. This helps protect our community. Use --cookies-from-browser or --cookies for the authentication.")
    assertTrue(Core.needsCookies(gate))
    assertTrue(gate.contains("مقيدة بالسن"))
    // a generic site that asks for a login still gets the general message
    val generic = Core.explain("ERROR: [instagram] login required")
    assertTrue(Core.needsCookies(generic))
    assertTrue(generic.contains("تسجيل دخول"))
    // age gate wording YouTube also uses
    assertTrue(Core.explain("This video is age-restricted").contains("تسجيل الدخول"))
  }

  @Test fun cookieInfoWithoutFile() {
    val c = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    Core.clearCookies(c)
    assertTrue(Core.cookieInfo(c).contains("مفيش كوكيز"))
  }

  @Test fun cookieMergeKeepsBothSites() {
    val c = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    Core.clearCookies(c)
    fun put(name: String, body: String): Uri { val f = java.io.File(c.cacheDir, name); f.writeText(body); return Uri.fromFile(f) }
    assertNull(Core.saveCookies(c, put("yt.txt", "# Netscape HTTP Cookie File\n.youtube.com\tTRUE\t/\tTRUE\t0\tSID\tabc\n")))
    assertNull(Core.saveCookies(c, put("fb.txt", "# Netscape HTTP Cookie File\n.facebook.com\tTRUE\t/\tTRUE\t0\tc_user\t1\n.facebook.com\tTRUE\t/\tTRUE\t0\txs\t2\n")))
    val info = Core.cookieInfo(c)
    assertTrue(info, info.contains("3 كوكي") && info.contains("يوتيوب: 1") && info.contains("فيسبوك: 2"))
    // importing a newer youtube file replaces the same cookie, not duplicates it
    assertNull(Core.saveCookies(c, put("yt2.txt", ".youtube.com\tTRUE\t/\tTRUE\t0\tSID\tnew\n")))
    assertTrue(Core.cookieInfo(c).contains("3 كوكي"))
    assertNotNull(Core.saveCookies(c, put("bad.txt", "<html>login</html>")))
    Core.clearCookies(c)
  }

  @Test fun siteDetectionAndSessions() {
    assertEquals("youtube", app.mahmoud.downloader.Sites.siteOf("https://youtu.be/abc"))
    assertEquals("facebook", app.mahmoud.downloader.Sites.siteOf("https://www.facebook.com/share/1CwBfyGhFS"))
    assertNull(app.mahmoud.downloader.Sites.siteOf("https://www.tiktok.com/@a/video/1"))
    assertTrue(app.mahmoud.downloader.Sites.hasSession("a=b; c_user=123; xs=9", "facebook"))
    assertFalse(app.mahmoud.downloader.Sites.hasSession("a=b; datr=1", "facebook"))
    assertTrue(app.mahmoud.downloader.Sites.hasSession("X=1; SAPISID=zzz", "youtube"))
    assertFalse(app.mahmoud.downloader.Sites.hasSession(null, "youtube"))
  }
}
