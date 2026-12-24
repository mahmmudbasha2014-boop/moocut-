package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;

import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** The segment reader must keep working now that a transcript also carries token lines. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class CaptionParseTest {

  @Test public void tokenLinesAreNotReadAsSegments() {
    String raw = "S\t0\t3000\t بسم الله\nT\t0\t400\t بسم\nT\t400\t900\t الله\n";
    List<CaptionOverlay.Cue> cues = CaptionOverlay.parse(raw);
    assertEquals("one segment line, one cue", 1, cues.size());
    assertEquals(0, cues.get(0).startMs);
    assertEquals(3000, cues.get(0).endMs);
    assertEquals("بسم الله", cues.get(0).text);
  }

  @Test public void anOldTranscriptWithoutTagsStillReads() {
    List<CaptionOverlay.Cue> cues = CaptionOverlay.parse("0\t1000\tكلام\n1000\t2000\tتاني\n");
    assertEquals(2, cues.size());
    assertEquals("كلام", cues.get(0).text);
  }
}
