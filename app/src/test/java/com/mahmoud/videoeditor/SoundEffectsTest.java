package com.mahmoud.videoeditor;

import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Where a sound effect may go on the timeline, and how it comes off again. */
public class SoundEffectsTest {

  @Test public void aSoundGoesAnywhereInsideTheProject() {
    List<Long> at = new ArrayList<>();
    assertTrue(SoundEffects.place(at, 0, 10000));
    assertTrue(SoundEffects.place(at, 5000, 10000));
    assertTrue(SoundEffects.place(at, 9900, 10000));
    assertEquals(3, at.size());
  }

  @Test public void aSoundPastTheEndOrBeforeTheStartIsRefused() {
    List<Long> at = new ArrayList<>();
    assertFalse(SoundEffects.place(at, -1, 10000));
    assertFalse(SoundEffects.place(at, 10000, 10000));
    assertFalse(SoundEffects.place(at, 20000, 10000));
    assertFalse(SoundEffects.place(at, 0, 0));            // nothing to place it on
    assertEquals(0, at.size());
  }

  @Test public void twoSoundsCloserThanTheGapAreOneSoundNotTwo() {
    List<Long> at = new ArrayList<>();
    assertTrue(SoundEffects.place(at, 1000, 10000));
    assertFalse(SoundEffects.place(at, 1100, 10000));
    assertTrue(SoundEffects.place(at, 1200, 10000));
    assertEquals(2, at.size());
  }

  @Test public void removingOneTakesExactlyThatOne() {
    List<Long> at = new ArrayList<>();
    SoundEffects.place(at, 1000, 10000);
    SoundEffects.place(at, 4000, 10000);
    assertTrue(SoundEffects.remove(at, 4050));
    assertEquals(1, at.size());
    assertEquals(Long.valueOf(1000), at.get(0));
    assertFalse(SoundEffects.remove(at, 7000));
  }

  @Test public void everyShippedSoundHasAnArabicName() {
    for (String n : SoundEffects.NAMES) {
      assertNotNull(n);
      assertNotEquals(n, SoundEffects.label(n));   // a label, not the file name again
    }
  }
}
