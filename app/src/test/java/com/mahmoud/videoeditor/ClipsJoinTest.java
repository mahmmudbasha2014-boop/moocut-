package com.mahmoud.videoeditor;

import static org.junit.Assert.*;
import android.net.Uri;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Merging: two pieces back into one, and two clips of one file back into one clip. */
@RunWith(RobolectricTestRunner.class)
public class ClipsJoinTest {

  private static Clips.Clip clip(String file, long dur, long in, long out) {
    Clips.Clip c = new Clips.Clip(Uri.parse(file), dur, "c");
    c.inMs = in;
    c.outMs = out;
    return c;
  }

  @Test public void joiningTwoPiecesOfOneClipRestoresTheWholeRange() {
    Clips.Clip c = clip("content://v/1", 30000, 2000, 12000);
    c.splits.add(7000L);
    assertEquals(2, c.segments().size());
    long before = c.lengthMs();
    assertTrue(Clips.canJoinPieces(c, 0));
    assertTrue(Clips.joinPieces(c, 0));
    assertEquals(1, c.segments().size());
    assertEquals(2000, c.segments().get(0)[0]);
    assertEquals(12000, c.segments().get(0)[1]);
    assertEquals(before, c.lengthMs());            // no frame lost, none added
    assertFalse(Clips.canJoinPieces(c, 0));        // nothing left to join
  }

  @Test public void aDeletedPartBetweenTwoPiecesRefusesTheJoin() {
    Clips.Clip c = clip("content://v/1", 30000, 0, 12000);
    c.splits.add(3000L);
    c.splits.add(8000L);
    c.holes.add(new long[] {5000, 6000});
    /* Pieces: [0,3000] [3000,5000] | hole | [6000,8000] [8000,12000]. Piece 1 ends at 5000 and piece 2
       starts at 6000: the deleted part is between them, so joining them would bring it back. */
    assertEquals(4, c.segments().size());
    assertFalse(Clips.canJoinPieces(c, 1));
    assertFalse(Clips.joinPieces(c, 1));
    assertTrue(Clips.canJoinPieces(c, 0));         // a plain cut, no hole, still joins
  }

  @Test public void twoTouchingClipsOfOneFileJoinIntoOne() {
    Clips.Clip a = clip("content://v/1", 30000, 2000, 8000);
    Clips.Clip b = clip("content://v/1", 30000, 8000, 15000);
    assertTrue(Clips.canJoin(a, b));
    Clips.Clip m = Clips.join(a, b);
    assertNotNull(m);
    assertEquals(2000, m.inMs);
    assertEquals(15000, m.outMs);                  // the first in and the second out
    assertEquals(a.lengthMs() + b.lengthMs(), m.lengthMs());
  }

  @Test public void aGapBetweenTwoClipsRefusesTheJoin() {
    Clips.Clip a = clip("content://v/1", 30000, 2000, 8000);
    Clips.Clip b = clip("content://v/1", 30000, 9000, 15000);
    assertFalse(Clips.canJoin(a, b));
    assertNull(Clips.join(a, b));
  }

  @Test public void differentFilesOrVolumesAreNotJoined() {
    Clips.Clip a = clip("content://v/1", 30000, 0, 5000);
    Clips.Clip other = clip("content://v/2", 30000, 5000, 9000);
    assertFalse(Clips.canJoin(a, other));
    Clips.Clip muted = clip("content://v/1", 30000, 5000, 9000);
    muted.vol = 0;
    assertFalse(Clips.canJoin(a, muted));           // joining would silently change the sound
  }

  @Test public void aCutInsideTheSecondClipSurvivesTheJoin() {
    Clips.Clip a = clip("content://v/1", 30000, 0, 5000);
    Clips.Clip b = clip("content://v/1", 30000, 5000, 9000);
    b.splits.add(7000L);
    Clips.Clip m = Clips.join(a, b);
    assertNotNull(m);
    List<long[]> segs = m.segments();
    assertEquals(2, segs.size());                  // the second clip's own cut is still a cut
    assertEquals(0, segs.get(0)[0]);               // and the clip boundary at 5000 is no longer one
    assertEquals(7000, segs.get(0)[1]);
    assertEquals(7000, segs.get(1)[0]);
    assertEquals(9000, segs.get(1)[1]);
  }
}
