package shot

import app.mahmoud.downloader.Sources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SourcesTest {
  @Test fun detectsEachSource() {
    assertEquals(Sources.YOUTUBE, Sources.detect("https://youtu.be/abc"))
    assertEquals(Sources.YOUTUBE, Sources.detect("https://www.youtube.com/watch?v=abc"))
    assertEquals(Sources.TWITCH, Sources.detect("https://www.twitch.tv/someone"))
    assertEquals(Sources.SOUNDCLOUD, Sources.detect("https://soundcloud.com/a/b"))
    assertEquals(Sources.PEERTUBE, Sources.detect("https://videos.example.org/videos/watch/123"))
  }

  @Test fun parsesRssEnclosures() {
    val xml = """<?xml version="1.0"?>
      <rss version="2.0"><channel><title>بودكاست تجريبي</title>
      <item><title>الحلقة الأولى</title><enclosure url="https://cdn.example/ep1.mp3" type="audio/mpeg"/>
        <pubDate>Mon, 14 Dec 2026 20:00:00 GMT</pubDate><itunes:duration>31:10</itunes:duration></item>
      <item><title>الحلقة التانية</title><link>https://cdn.example/ep2.mp3</link></item>
      </channel></rss>"""
    val (title, items) = Sources.parseFeed(xml)
    assertEquals("بودكاست تجريبي", title)
    assertEquals(2, items.size)
    assertEquals("https://cdn.example/ep1.mp3", items[0].url)
    assertEquals("الحلقة التانية", items[1].title)
    assertEquals("https://cdn.example/ep2.mp3", items[1].url)
  }

  @Test fun parsesAtomEntries() {
    val xml = """<?xml version="1.0"?><feed xmlns="http://www.w3.org/2005/Atom"><title>مدونة</title>
      <entry><title>مقال</title><link href="https://example.com/post"/><published>2026-12-14T10:00:00Z</published></entry>
      </feed>"""
    val (title, items) = Sources.parseFeed(xml)
    assertEquals("مدونة", title)
    assertTrue(items.isNotEmpty())
    assertEquals("https://example.com/post", items[0].url)
  }
}
