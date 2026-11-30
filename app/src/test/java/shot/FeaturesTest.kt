package shot
import app.mahmoud.downloader.Core
import app.mahmoud.downloader.Item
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
}
