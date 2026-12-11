package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

/** «حذف السكتات» must cut pauses, never words. */
public class SilenceCutsTest {

  /** Levels for a clip of [loud, quiet, loud] seconds. */
  private static float[] clip(int loudBefore, int quiet, int loudAfter, float loudDb, float quietDb) {
    int n = (loudBefore + quiet + loudAfter) * 1000 / SilenceCuts.WINDOW_MS;
    float[] out = new float[n];
    int quietFrom = loudBefore * 1000 / SilenceCuts.WINDOW_MS;
    int quietTo = quietFrom + quiet * 1000 / SilenceCuts.WINDOW_MS;
    for (int i = 0; i < n; i++) out[i] = i >= quietFrom && i < quietTo ? quietDb : loudDb;
    return out;
  }

  @Test public void aPauseBetweenWordsIsCut() {
    List<long[]> cuts = SilenceCuts.cuts(clip(2, 2, 2, -18f, -70f), 0, 1);
    assertEquals(1, cuts.size());
    long a = cuts.get(0)[0], b = cuts.get(0)[1];
    assertTrue("the pad must keep the word before the pause", a >= 2000 + SilenceCuts.PAD_MS);
    assertTrue("the pad must keep the word after the pause", b <= 4000 - SilenceCuts.PAD_MS);
    assertTrue("most of the 2 s pause should go", b - a >= 1500);
  }

  @Test public void aShortGapBetweenWordsIsLeftAlone() {
    assertTrue("a 300 ms gap is a breath, not a pause", SilenceCuts.cuts(clip(2, 0, 2, -18f, -70f), 0, 1).isEmpty());
  }

  @Test public void twoPausesGiveTwoCuts() {
    float[] a = clip(1, 1, 1, -18f, -70f);
    float[] b = clip(1, 1, 1, -18f, -70f);
    float[] both = new float[a.length + b.length];
    System.arraycopy(a, 0, both, 0, a.length);
    System.arraycopy(b, 0, both, a.length, b.length);
    assertEquals(2, SilenceCuts.cuts(both, 0, 1).size());
  }

  @Test public void leadingAndTrailingSilenceIsNotCut() {
    // Quiet from the first window to the last: nothing to remove, and the trim handles own the ends.
    assertTrue(SilenceCuts.cuts(clip(0, 4, 0, -18f, -70f), 0, 1).isEmpty());
  }

  @Test public void sensitivityChangesWhatCountsAsSilence() {
    float[] levels = clip(2, 2, 2, -18f, -38f);
    assertTrue("light sensitivity must not touch a -38 dB room tone", SilenceCuts.cuts(levels, 0, 0).isEmpty());
    assertEquals("strong sensitivity should", 1, SilenceCuts.cuts(levels, 0, 2).size());
  }

  @Test public void cutsCarryTheClipStart() {
    List<long[]> cuts = SilenceCuts.cuts(clip(2, 2, 2, -18f, -70f), 10000, 1);
    assertEquals(1, cuts.size());
    assertTrue("cut times must be relative to the whole clip", cuts.get(0)[0] >= 12000);
  }

  @Test public void levelsMeasureLoudAndQuietAudio() {
    int rate = 16000;
    float[] pcm = new float[rate]; // one second
    for (int i = 0; i < pcm.length; i++) pcm[i] = (float) (0.5 * Math.sin(2 * Math.PI * 440 * i / rate));
    float[] db = SilenceCuts.levels(pcm, rate);
    assertEquals(50, db.length);
    assertTrue("half amplitude is about -9 dBFS RMS, got " + db[0], db[0] > -10f && db[0] < -8f);
    float[] silence = new float[rate];
    assertEquals(-100f, SilenceCuts.levels(silence, rate)[0], 0.001f);
  }
}
