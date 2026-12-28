package com.mahmoud.videoeditor;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** The strip draws one row per lane, and a touch on a row moves that lane and only that lane. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TrimBarLanesTest {

  private static TrimBar bar(long durationMs) {
    TrimBar b = new TrimBar(RuntimeEnvironment.getApplication());
    b.setDuration(durationMs);
    return b;
  }

  private static void layout(TrimBar b) {
    b.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
    b.layout(0, 0, 1080, b.getMeasuredHeight());
  }

  private static float density() {
    return RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
  }

  private static boolean touch(View v, int action, float x, float y) {
    long t = SystemClock.uptimeMillis();
    MotionEvent e = MotionEvent.obtain(t, t, action, x, y, 0);
    boolean r = v.dispatchTouchEvent(e);
    e.recycle();
    return r;
  }

  private static ArrayList<VideoLanes.Lane> twoLanes() {
    ArrayList<VideoLanes.Lane> l = new ArrayList<>();
    l.add(new VideoLanes.Lane("content://a", 2000, 2000, 0));
    l.add(new VideoLanes.Lane("content://b", 6000, 2000, 0));
    return l;
  }

  /** One row per lane: the bar is 126dp plus 19dp for each lane. */
  @Test public void theBarGrowsOneRowPerLane() {
    TrimBar none = bar(10000);
    none.setLanes(new ArrayList<>(), 10000);
    layout(none);
    assertEquals((int) (126 * density()), none.getHeight());

    TrimBar one = bar(10000);
    ArrayList<VideoLanes.Lane> l1 = twoLanes();
    l1.remove(1);
    one.setLanes(l1, 10000);
    layout(one);
    assertEquals((int) (145 * density()), one.getHeight());

    TrimBar two = bar(10000);
    two.setLanes(twoLanes(), 10000);
    layout(two);
    assertEquals((int) (164 * density()), two.getHeight());
  }

  /** Each row draws its own lane, at that lane's own place on the timeline. */
  @Test public void eachRowDrawsItsOwnLane() {
    TrimBar b = bar(10000);
    b.setLanes(twoLanes(), 10000);
    layout(b);
    Bitmap bmp = Bitmap.createBitmap(1080, b.getHeight(), Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(bmp);
    c.drawColor(0xff0f172a);
    b.draw(c);
    float d = density();
    float ppm = Math.min(400 * d / 1000f, (1080 - 2 * TrimBar.SIDE_INSET_DP * d) / 10000f), left = (1080 - 10000 * ppm) / 2f;
    float oTop = 20 * d + 40 * d + 3 * d + 16 * d + 3 * d + 18 * d + 3 * d;
    int row1 = (int) (oTop + 8 * d), row2 = (int) (oTop + 19 * d + 8 * d);
    int lane1OnRow1 = 0, lane2OnRow1 = 0, lane1OnRow2 = 0, lane2OnRow2 = 0;
    // a block is anything that is not the row's own background
    for (int x = (int) (left + 2100 * ppm); x < (int) (left + 3900 * ppm); x++) {
      if (bmp.getPixel(x, row1) != 0xff16202c) lane1OnRow1++;
      if (bmp.getPixel(x, row2) != 0xff16202c) lane1OnRow2++;
    }
    for (int x = (int) (left + 6100 * ppm); x < (int) (left + 7900 * ppm); x++) {
      if (bmp.getPixel(x, row1) != 0xff16202c) lane2OnRow1++;
      if (bmp.getPixel(x, row2) != 0xff16202c) lane2OnRow2++;
    }
    assertTrue("row 1 must show lane 1", lane1OnRow1 > 10);
    assertTrue("row 2 must show lane 2", lane2OnRow2 > 10);
    assertEquals("lane 2 must not be drawn on row 1", 0, lane2OnRow1);
    assertEquals("lane 1 must not be drawn on row 2", 0, lane1OnRow2);
  }

  /** A drag on the second row moves the second lane and leaves the first one exactly where it was. */
  @Test public void draggingARowMovesOnlyThatLane() {
    TrimBar b = bar(10000);
    ArrayList<VideoLanes.Lane> lanes = twoLanes();
    b.setLanes(lanes, 10000);
    layout(b);
    final int[] movedIndex = {-1};
    final long[] movedTo = {-1};
    b.setLaneMover((index, startMs) -> {
      movedIndex[0] = index;
      movedTo[0] = startMs;
    });
    float d = density();
    float ppm = Math.min(400 * d / 1000f, (1080 - 2 * TrimBar.SIDE_INSET_DP * d) / 10000f), left = (1080 - 10000 * ppm) / 2f;
    float oTop = 20 * d + 40 * d + 3 * d + 16 * d + 3 * d + 18 * d + 3 * d;
    float row2 = oTop + 19 * d + 8 * d;
    float from = left + 6500 * ppm, to = left + 7500 * ppm;
    assertTrue(touch(b, MotionEvent.ACTION_DOWN, from, row2));
    touch(b, MotionEvent.ACTION_MOVE, to, row2);
    touch(b, MotionEvent.ACTION_UP, to, row2);
    assertEquals("the second row must report lane 2", 1, movedIndex[0]);
    assertTrue("lane 2 must have moved right, was " + movedTo[0], movedTo[0] > 6500);
    assertEquals("lane 1 must not move", 2000L, b.laneStart(0));
    assertTrue("lane 2 must move", b.laneStart(1) > 6500);
  }

  private static void assertEquals(int a, int b) {
    org.junit.Assert.assertEquals(a, b);
  }

  private static void assertEquals(String why, long a, long b) {
    org.junit.Assert.assertEquals(why, a, b);
  }

  private static void assertEquals(String why, int a, int b) {
    org.junit.Assert.assertEquals(why, a, b);
  }

  private static void assertTrue(String why, boolean v) {
    org.junit.Assert.assertTrue(why, v);
  }

  private static void assertTrue(boolean v) {
    org.junit.Assert.assertTrue(v);
  }
}
