package com.mahmoud.videoeditor;

import static org.junit.Assert.*;
import org.junit.Test;

/** The frame plan for a reversed clip: how many, which moments, and what it refuses. */
public class ReverseTest {

  @Test public void aShortClipGetsOneFramePerFrameRate() {
    assertEquals(90, Reverse.frameCount(3000, 30f));
    assertEquals(10, Reverse.maxSeconds());
    assertEquals(60, Reverse.frameCount(2000, 30f));
    assertEquals(72, Reverse.frameCount(3000, 24f));
  }

  @Test public void theFrameMomentsRunFromTheStartOnePerFrame() {
    long[] t = Reverse.frameTimes(1000, 2000, 10f);
    assertArrayEquals(new long[] {1000, 1100, 1200, 1300, 1400, 1500, 1600, 1700, 1800, 1900}, t);
  }

  @Test public void playbackIsTheLastFrameFirst() {
    long[] t = Reverse.frameTimes(0, 500, 10f);
    assertArrayEquals(new long[] {400, 300, 200, 100, 0}, Reverse.playbackOrder(t));
  }

  @Test public void aClipLongerThanTheLimitIsRefusedWithAReason() {
    assertNotNull(Reverse.refusal(Reverse.MAX_MS + 1000, 30f));
    assertTrue(Reverse.refusal(16000, 30f).contains("قسّم المقطع"));   // the way out, not just the reason
    assertTrue(Reverse.MUTED_NOTE.contains("الصوت مش معكوس"));
    assertEquals(0, Reverse.frameCount(Reverse.MAX_MS + 1000, 30f));
    assertNull(Reverse.frameTimes(0, Reverse.MAX_MS + 1000, 30f));
    assertNull(Reverse.refusal(Reverse.MAX_MS, 30f)); // the limit itself is allowed
    assertTrue(Reverse.refusal(Reverse.MAX_MS + 1000, 30f).contains(String.valueOf(Reverse.maxSeconds())));
    assertNotNull(Reverse.refusal(3000, 0f));         // unreadable frame rate
    assertNotNull(Reverse.refusal(0, 30f));           // nothing to reverse
  }
}
