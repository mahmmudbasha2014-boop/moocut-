package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.view.MotionEvent;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Dragging a trim handle must move the playhead with the edge, so the clock and the «مختار» badge never show
 * two different moments. Run 53293419579 showed «00:00 / 00:30 (مختار 20.2 ث)»: the badge moved with the edge
 * and the clock stayed where it was.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class HandleDragTest {

  private static int seconds(String mmss) {
    String[] p = mmss.split(":");
    return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
  }

  private static void send(TrimBar bar, int action, float x, float y, long t) {
    MotionEvent e = MotionEvent.obtain(t, t, action, x, y, 0);
    bar.dispatchTouchEvent(e);
    e.recycle();
  }

  @Test public void draggingTheEndHandleTakesThePlayheadWithIt() {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    a.showEditorForTest(0);
    TrimBar bar = a.bar;
    bar.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY));
    bar.layout(0, 0, 1080, 400);
    assertTrue("the bar has no width", bar.getWidth() > 0);

    float d = a.getResources().getDisplayMetrics().density;
    float y = 30 * d;
    float x = bar.xForTest(bar.endMs()) + 14 * d;
    long t0 = 1000;
    send(bar, MotionEvent.ACTION_DOWN, x, y, t0);
    send(bar, MotionEvent.ACTION_MOVE, x - 40 * d, y, t0 + 20);
    send(bar, MotionEvent.ACTION_UP, x - 40 * d, y, t0 + 40);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();

    System.out.println("HANDLEDRAG end=" + bar.endMs() + " playhead=" + bar.playheadForTest()
        + " bubble=" + bar.bubbleText() + " clock=" + a.timecode.getText());
    assertEquals("the playhead sits on the edge being dragged", bar.endMs(), bar.playheadForTest());
    assertEquals("the clock shows the same moment the bubble does",
        seconds(bar.bubbleText()), seconds(a.timecode.getText().toString().split(" / ")[0]));
  }
}
