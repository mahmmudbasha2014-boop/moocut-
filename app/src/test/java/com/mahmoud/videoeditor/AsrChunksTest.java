package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** A five-minute clip must be transcribed in windows and put back together without repeating itself. */
public class AsrChunksTest {

  @Test public void theWindowsCoverTheWholeClipAndOverlap() {
    List<long[]> w = AsrChunks.windows(90000);
    assertTrue("a 90 s clip needs more than one window", w.size() > 1);
    assertEquals("the first window starts at the beginning", 0, w.get(0)[0]);
    assertEquals("the last window ends at the end", 90000, w.get(w.size() - 1)[1]);
    for (int i = 1; i < w.size(); i++) {
      assertEquals("windows must follow each other", w.get(i - 1)[1], w.get(i)[0] + AsrChunks.OVERLAP_MS);
      assertTrue("a window longer than the recogniser's own limit", w.get(i)[1] - w.get(i)[0] <= AsrChunks.WINDOW_MS);
    }
  }

  @Test public void aShortClipIsOneWindow() {
    List<long[]> w = AsrChunks.windows(8000);
    assertEquals(1, w.size());
    assertEquals(0, w.get(0)[0]);
    assertEquals(8000, w.get(0)[1]);
  }

  @Test public void theWordHeardTwiceInTheOverlapIsKeptOnce() {
    // Window 0 covers 0..30000, window 1 starts at 28500, so the words after 28500 are heard twice.
    String first = "T\t0\t400\t بسم\nT\t29000\t29400\t الله\n";
    String second = "T\t500\t900\t الله\nT\t1500\t1900\t الرحمن\n";
    List<long[]> wins = Arrays.asList(new long[] {0, 30000}, new long[] {28500, 58500});
    String merged = AsrChunks.merge(Arrays.asList(first, second), wins);
    int count = 0;
    for (String line : merged.split("\n")) if (line.contains("الله")) count++;
    assertEquals("the word heard in both windows must appear once, got:\n" + merged, 1, count);
  }

  @Test public void theTimesAreTheClipsOwnClock() {
    String second = "T\t500\t900\t كلمة\n";
    List<long[]> wins = Arrays.asList(new long[] {0, 30000}, new long[] {28500, 58500});
    String merged = AsrChunks.merge(Arrays.asList("", second), wins);
    assertTrue("the second window's words must be moved to the clip's clock: " + merged, merged.contains("T\t29000\t29400\t"));
  }

  @Test public void aWordThatStartsBeforeTheLastOneEndedIsDropped() {
    String first = "T\t0\t400\t بسم\nT\t29000\t30000\t الله\n";
    String second = "T\t500\t700\t الرحمن\n";
    List<long[]> wins = Arrays.asList(new long[] {0, 30000}, new long[] {28500, 58500});
    String merged = AsrChunks.merge(Arrays.asList(first, second), wins);
    assertEquals("the second window's first word starts at 29000, before the first window's last word ended at 30000, so it is the same word heard twice: "+merged, 2, merged.split("\n").length);
  }
}
