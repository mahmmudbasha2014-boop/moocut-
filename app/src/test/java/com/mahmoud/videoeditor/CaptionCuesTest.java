package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Long speech-to-text lines must come out as captions that fit on screen. */
public class CaptionCuesTest {

  private static CaptionOverlay.Cue cue(long s, long e, String t) {
    return new CaptionOverlay.Cue(s, e, t);
  }

  @Test public void aLongLineIsCutIntoReadableChunks() {
    String line = "النهاردة هنعمل مونتاج لفيديو قصير عن رحلة البحر، ونشوف إزاي نقص الأجزاء الزيادة ونحط كابشن عربي واضح";
    List<CaptionOverlay.Cue> out = CaptionCues.tidy(java.util.Collections.singletonList(cue(0, 6000, line)));
    assertTrue("one caption for the whole line is what we are fixing", out.size() > 1);
    StringBuilder joined = new StringBuilder();
    for (CaptionOverlay.Cue c : out) {
      assertTrue("chunk too long: " + c.text, c.text.length() <= CaptionCues.MAX_CHARS);
      assertTrue("empty chunk", c.text.length() > 0);
      if (joined.length() > 0) joined.append(' ');
      joined.append(c.text);
    }
    assertEquals("no words may be lost or added", CaptionCues.clean(line), joined.toString());
  }

  @Test public void chunksFollowTheLineInOrderAndCoverItsTime() {
    String line = "هذا سطر طويل جدا من التعرف على الكلام يحتاج إلى تقسيم على أكثر من كابشن حتى يظهر بحجم مقروء على الشاشة";
    List<CaptionOverlay.Cue> out = CaptionCues.tidy(java.util.Collections.singletonList(cue(1000, 8000, line)));
    assertEquals(1000, out.get(0).startMs);
    assertEquals(8000, out.get(out.size() - 1).endMs);
    for (int i = 1; i < out.size(); i++) {
      assertEquals("cues must not overlap", out.get(i - 1).endMs, out.get(i).startMs);
      assertTrue("every chunk needs time", out.get(i).endMs > out.get(i).startMs);
    }
  }

  @Test public void aCutPrefersPunctuation() {
    List<String> parts = CaptionCues.split("كلام كتير عن الفيديو. وبعد كده نكمل حاجة تانية خالص في سطر جديد طويل");
    assertTrue(parts.size() >= 2);
    assertTrue("first chunk should stop on the full stop: " + parts.get(0), parts.get(0).endsWith("."));
  }

  @Test public void aFlashIsStretchedIntoTheSilenceAfterIt() {
    List<CaptionOverlay.Cue> raw = new ArrayList<>();
    raw.add(cue(0, 200, "أيوه"));
    raw.add(cue(3000, 4000, "تمام"));
    List<CaptionOverlay.Cue> out = CaptionCues.tidy(raw);
    assertTrue("a 200 ms cue cannot be read", out.get(0).endMs - out.get(0).startMs >= CaptionCues.MIN_MS);
    assertTrue("but it must not run into the next cue", out.get(0).endMs <= out.get(1).startMs);
  }

  @Test public void shortCueWithNoGapIsLeftAlone() {
    List<CaptionOverlay.Cue> raw = new ArrayList<>();
    raw.add(cue(0, 200, "أيوه"));
    raw.add(cue(200, 1200, "تمام"));
    List<CaptionOverlay.Cue> out = CaptionCues.tidy(raw);
    assertEquals(0, out.get(0).startMs);
    assertEquals("no room to stretch, and no overlap", 200, out.get(0).endMs);
  }

  @Test public void invisibleMarksAndEmptyLinesAreDropped() {
    assertEquals("كلام عربي", CaptionCues.clean("  كلام\u200f   عربي\u200b "));
    List<CaptionOverlay.Cue> out = CaptionCues.tidy(java.util.Collections.singletonList(cue(0, 1000, "\u200b  ")));
    assertTrue("a cue with no visible text is useless", out.isEmpty());
  }

  @Test public void aShortLineIsNotTouched() {
    List<CaptionOverlay.Cue> out = CaptionCues.tidy(java.util.Collections.singletonList(cue(500, 2500, "مرحبا بيك")));
    assertEquals(1, out.size());
    assertEquals(500, out.get(0).startMs);
    assertEquals(2500, out.get(0).endMs);
    assertEquals("مرحبا بيك", out.get(0).text);
    assertFalse(out.get(0).text.isEmpty());
  }
}
