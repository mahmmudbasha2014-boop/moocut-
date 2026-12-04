package shot

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.mahmoud.downloader.Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The app was closed while a download was running: on the next start it must come back as paused, not lost. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RestartTest {
  @Test fun runningBecomesPaused() {
    val c = ApplicationProvider.getApplicationContext<Context>()
    Core.prefs(c).edit().putString("items",
      "[{\"id\":\"x1\",\"url\":\"https://x.com/a\",\"mode\":0,\"pl\":false,\"title\":\"t\",\"state\":\"running\",\"uris\":[],\"error\":\"\",\"time\":1}," +
      "{\"id\":\"x2\",\"url\":\"https://x.com/b\",\"mode\":4,\"pl\":true,\"title\":\"t2\",\"state\":\"queued\",\"uris\":[],\"error\":\"\",\"time\":2}," +
      "{\"id\":\"x3\",\"url\":\"https://x.com/c\",\"mode\":0,\"pl\":false,\"title\":\"t3\",\"state\":\"done\",\"uris\":[\"content://m/1\"],\"error\":\"\",\"time\":3}]")
      .putBoolean("autoresume", false).commit()
    Core.load(c)
    assertEquals(3, Core.items.size)
    assertEquals("paused", Core.items.first { it.id == "x1" }.state)
    assertEquals("paused", Core.items.first { it.id == "x2" }.state)
    assertEquals("done", Core.items.first { it.id == "x3" }.state)
    assertEquals(2, Core.pausedItems().size)
    assertEquals("content://m/1", Core.items.first { it.id == "x3" }.uris[0])
    assertTrue(Core.items.first { it.id == "x2" }.playlist)
    assertEquals(4, Core.items.first { it.id == "x2" }.mode)
  }
}
