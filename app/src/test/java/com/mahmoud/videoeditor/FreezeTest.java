package com.mahmoud.videoeditor;

import static org.junit.Assert.*;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import java.io.File;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowMediaMetadataRetriever;
import org.robolectric.shadows.util.DataSource;

/** Freeze frames: where a hold is allowed, how long the clip becomes, and where the hold lands in the export. */
@RunWith(RobolectricTestRunner.class)
public class FreezeTest {

  private static Clips.Clip clip(long dur, long in, long out) {
    Clips.Clip c = new Clips.Clip(Uri.parse("content://v/1"), dur, "c");
    c.inMs = in;
    c.outMs = out;
    return c;
  }

  @Test public void aHoldInsideTheClipIsAcceptedAndAddsItsLength() {
    Clips.Clip c = clip(30000, 2000, 12000);
    assertTrue(Clips.freezeAt(c, 5000, 3000));
    assertEquals(1, c.freezes.size());
    assertEquals(10000 + 3000, Clips.lengthWithFreezes(c));
    assertEquals(10000, c.lengthMs());                 // the clip's own length is untouched
  }

  @Test public void aHoldInsideADeletedPartOrOutsideTheClipIsRefused() {
    Clips.Clip c = clip(30000, 0, 12000);
    c.holes.add(new long[] {5000, 6000});
    assertFalse(Clips.freezeAt(c, 5500, 3000));        // would bring back the deleted part
    assertFalse(Clips.freezeAt(c, 20000, 3000));       // past the end
    assertTrue(Clips.freezeAt(c, 4000, 3000));
    assertTrue(Clips.freezeAt(c, 6000, 3000));         // the far edge of the hole is kept
    assertEquals(2, c.freezes.size());
  }

  @Test public void theHoldLengthIsBoundedAndTwoHoldsCannotSitOnTopOfEachOther() {
    Clips.Clip c = clip(30000, 0, 12000);
    assertFalse(Clips.freezeAt(c, 4000, 100));         // too short
    assertFalse(Clips.freezeAt(c, 4000, 40000));       // too long
    assertTrue(Clips.freezeAt(c, 4000, 2000));
    assertFalse(Clips.freezeAt(c, 4100, 2000));        // 100 ms away from the first one
    assertTrue(Clips.freezeAt(c, 4300, 2000));
  }

  @Test public void undoingAHoldRemovesExactlyThatOne() {
    Clips.Clip c = clip(30000, 0, 12000);
    Clips.freezeAt(c, 4000, 2000);
    Clips.freezeAt(c, 8000, 3000);
    assertTrue(Clips.unfreeze(c, 4050));
    assertEquals(1, c.freezes.size());
    assertEquals(8000, c.freezes.get(0).atMs);
    assertFalse(Clips.unfreeze(c, 1000));
  }

  @Test public void aHoldLandsWhereTheCutsAndTheEarlierHoldsPutIt() {
    Clips.Clip c = clip(30000, 0, 12000);
    c.splits.add(5000L);
    Clips.Freeze first = new Clips.Freeze(3000, 2000);
    Clips.Freeze second = new Clips.Freeze(8000, 3000);
    c.freezes.add(first);
    c.freezes.add(second);
    assertEquals(3000, Clips.freezeExportMs(c, first));            // nothing cut before it
    assertEquals(8000 + 2000, Clips.freezeExportMs(c, second));    // the cut adds nothing, the first hold does
  }

  @Test public void aDeletedPartBeforeTheHoldPullsItEarlierInTheExport() {
    Clips.Clip c = clip(30000, 0, 12000);
    c.holes.add(new long[] {5000, 6000});
    Clips.Freeze f = new Clips.Freeze(8000, 2000);
    c.freezes.add(f);
    assertEquals(7000, Clips.freezeExportMs(c, f));                // the second of deleted video is gone
  }

  @Test public void theHeldFrameIsWrittenAsAJpeg() throws Exception {
    Uri uri = Uri.parse("content://media/external/video/9");
    DataSource ds = DataSource.toDataSource(RuntimeEnvironment.getApplication(), uri);
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_DURATION, "20000");
    Bitmap frame = Bitmap.createBitmap(320, 180, Bitmap.Config.ARGB_8888);
    Canvas bc = new Canvas(frame);
    bc.drawColor(Color.rgb(20, 120, 200));
    Paint p = new Paint();
    p.setColor(Color.WHITE);
    bc.drawRect(40, 40, 120, 120, p);
    ShadowMediaMetadataRetriever.addFrame(ds, 5000000L, frame);
    File dest = new File(RuntimeEnvironment.getApplication().getCacheDir(), "freeze-test.jpg");
    File out = Freeze.still(RuntimeEnvironment.getApplication(), uri, 5000, dest);
    assertNotNull(out);
    assertTrue(out.length() > 500);
    Bitmap read = android.graphics.BitmapFactory.decodeFile(out.getAbsolutePath());
    assertNotNull(read);
    assertEquals(320, read.getWidth());                            // the frame's own size, not a thumbnail
    assertEquals(180, read.getHeight());
  }
}
