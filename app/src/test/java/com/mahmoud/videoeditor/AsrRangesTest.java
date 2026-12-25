package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** A clip with a middle part deleted must still be captionable, and the words must land where they were said. */
public class AsrRangesTest {

  private static String tokens(long t0, long t1, String word) {
    return "T\t" + t0 + "\t" + t1 + "\t " + word + "\n";
  }

  @Test public void aWordIsMovedToTheClipsOwnClock() {
    // The second kept part starts at 20 s in the clip, and the recogniser heard the word 1 s into it.
    List<long[]> kept = Arrays.asList(new long[] {0, 5000}, new long[] {20000, 25000});
    List<String> heard = Arrays.asList("", tokens(1000, 1500, "كلمة"));
    List<CaptionOverlay.Cue> cues = AsrRanges.cues(kept, heard);
    assertEquals(1, cues.size());
    assertEquals("the word must sit at 21 s in the clip", 21000, cues.get(0).startMs);
  }

  @Test public void aWordCannotOutliveThePartItWasHeardIn() {
    List<long[]> kept = Arrays.asList(new long[] {0, 3000});
    List<String> heard = Arrays.asList(tokens(2500, 9000, "طويلة"));
    List<CaptionOverlay.Cue> cues = AsrRanges.cues(kept, heard);
    assertEquals(1, cues.size());
    assertEquals("the cue must stop where the part stops", 3000, cues.get(0).endMs);
  }

  /** Measured on a device: the recogniser gave a word 6000-6001, one millisecond, and the exported file had a
   *  caption nobody could see. A short cue is stretched to the floor, and never past the cue after it. */
  @Test public void aCueShorterThanTheFloorIsStretchedButNotOverTheNextOne() {
    List<long[]> kept = Arrays.asList(new long[] {0, 20000});
    // In the order the recogniser gives them: time order. Two words far apart, the first one a millisecond.
    List<String> heard = Arrays.asList(tokens(6000, 6001, "في") + tokens(9000, 9500, "بعدين"));
    List<CaptionOverlay.Cue> cues = AsrRanges.cues(kept, heard);
    assertEquals("two words make two cues", 2, cues.size());
    CaptionOverlay.Cue shortCue = null, next = null;
    for (CaptionOverlay.Cue c : cues) { if (c.startMs == 6000) shortCue = c; if (c.startMs == 9000) next = c; }
    assertNotNull("the cue that starts at 6000 must be in the list", shortCue);
    assertNotNull("the cue that starts at 9000 must be in the list", next);
    assertEquals("a one millisecond cue must reach the floor", 6300, shortCue.endMs);
    assertTrue("the stretch must not run into the cue after it (" + shortCue.endMs + " against " + next.startMs + ")",
      shortCue.endMs <= next.startMs);
  }

  /** When the next cue starts inside the floor, the floor loses: a caption may not sit on top of the next one.
   *  The limit is written down here so nobody reads the rule as "always 300 ms". */
  @Test public void theFloorStopsAtTheNextCueWhenThatIsCloser() {
    List<long[]> kept = Arrays.asList(new long[] {0, 20000});
    List<String> heard = Arrays.asList(tokens(6000, 6001, "في") + tokens(6100, 7000, "تاني"));
    List<CaptionOverlay.Cue> cues = AsrRanges.cues(kept, heard);
    assertEquals(2, cues.size());
    CaptionOverlay.Cue shortCue = null;
    for (CaptionOverlay.Cue c : cues) if (c.startMs == 6000) shortCue = c;
    assertNotNull(shortCue);
    assertEquals("the cue must stop where the next one starts", 6100, shortCue.endMs);
  }

  /** The last cue has no neighbour to stop it, so it gets the floor after its own start. */
  @Test public void theLastCueAlsoGetsTheFloor() {
    List<long[]> kept = Arrays.asList(new long[] {0, 10000});
    List<String> heard = Arrays.asList(tokens(4000, 4001, "آخر"));
    List<CaptionOverlay.Cue> cues = AsrRanges.cues(kept, heard);
    assertEquals(1, cues.size());
    assertEquals(4300, cues.get(0).endMs);
  }

  @Test public void theOrderOfThePartsIsTheOrderOfTheWords() {
    List<long[]> kept = Arrays.asList(new long[] {0, 4000}, new long[] {10000, 14000});
    List<String> heard = Arrays.asList(tokens(100, 600, "أول"), tokens(100, 600, "تاني"));
    List<CaptionOverlay.Cue> cues = AsrRanges.cues(kept, heard);
    assertEquals(2, cues.size());
    assertEquals("أول", cues.get(0).text);
    assertEquals("تاني", cues.get(1).text);
    assertTrue("the second part's word is later in the clip", cues.get(1).startMs > cues.get(0).startMs);
  }

  @Test public void aPartTheRecogniserHeardNothingInAddsNoCue() {
    List<long[]> kept = new ArrayList<>(Arrays.asList(new long[] {0, 2000}, new long[] {5000, 8000}));
    List<String> heard = new ArrayList<>(Arrays.asList("", ""));
    assertEquals(0, AsrRanges.cues(kept, heard).size());
  }
}
