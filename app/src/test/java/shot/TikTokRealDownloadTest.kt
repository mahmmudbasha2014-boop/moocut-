package shot
import app.mahmoud.downloader.TikTok
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Real network check: reads a public TikTok post with no account and downloads the file.
 * Skipped unless NET_TESTS=1, so the normal suite stays offline.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TikTokRealDownloadTest {
  @Test fun downloadsWithoutAccount() {
    assumeTrue("set NET_TESTS=1 to run", System.getenv("NET_TESTS") == "1")
    val url = System.getenv("TIKTOK_URL") ?: "https://www.tiktok.com/@nor.wa.hekma/video/7716932792139074836"
    val html = TikTok.page(url, null)
    assertNotNull("TikTok did not serve the page", html)
    val post = TikTok.parse(html!!, TikTok.idOf(url))
    assertNotNull("post not parsed", post)
    val streams = TikTok.pick(post!!, 0)
    assertTrue("no streams", streams.isNotEmpty())
    val dest = File.createTempFile("tiktok", ".mp4")
    val ok = TikTok.download(streams.map { it.url }, dest, null, { false }) { _, _ -> }
    assertTrue("download failed", ok)
    assertTrue("too small: " + dest.length(), dest.length() > 100_000)
    val head = dest.inputStream().use { it.readNBytes(12) }
    assertTrue("not an mp4", String(head).contains("ftyp"))
    println("TIKTOK_OK bytes=" + dest.length() + " title=" + post.title)
    dest.delete()
  }
}
