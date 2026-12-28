package com.mahmoud.videoeditor;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * The live preview: a real clip, played, paused, and seeked, with the position read from the player and the
 * frames pulled off the screen.
 *
 * The clip is a 6 s 720x1280 test pattern with the millisecond burned into the picture, so a frame carries its
 * own timestamp: if the picture did not change, the PNGs are identical, and no log can talk its way around that.
 */
@RunWith(AndroidJUnit4.class)
public class PreviewDeviceTest {

  private File stage(String name) throws Exception {
    Context test = InstrumentationRegistry.getInstrumentation().getContext();
    Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    File out = new File(app.getCacheDir(), name);
    try (InputStream in = test.getAssets().open(name); OutputStream o = new FileOutputStream(out)) {
      byte[] b = new byte[65536];
      int n;
      while ((n = in.read(b)) > 0) o.write(b, 0, n);
    }
    return out;
  }

  /** Screenshots go where the workflow pulls them from: the app's own files/frames directory. */
  private void shot(String name) throws Exception {
    Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    File dir = new File(app.getExternalFilesDir(null), "frames");
    dir.mkdirs();
    File f = new File(dir, name);
    try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(
        InstrumentationRegistry.getInstrumentation().getUiAutomation()
            .executeShellCommand("screencap -p " + f.getAbsolutePath()))) {
      while (in.read() >= 0) { }
    }
    Thread.sleep(600);
    log("wrote " + f.getAbsolutePath() + " " + f.length() + " bytes");
  }

  private void log(String s) {
    android.util.Log.i("MOOCUTMEASURE", "PREVIEW " + s);
  }


  /** Presses the app's own play/pause button, found by its glyph, so the app's tick runs. */
  private static void clickPlay(MainActivity a) {
    android.view.View b = byGlyph(a.getWindow().getDecorView());
    if (b != null) b.performClick();
  }

  private static android.view.View byGlyph(android.view.View v) {
    if (v instanceof android.widget.TextView) {
      CharSequence t = ((android.widget.TextView) v).getText();
      if (t != null && (t.toString().equals("\u25B6") || t.toString().equals("\u23F8"))) return v;
    }
    if (v instanceof android.view.ViewGroup) {
      android.view.ViewGroup g = (android.view.ViewGroup) v;
      for (int i = 0; i < g.getChildCount(); i++) {
        android.view.View r = byGlyph(g.getChildAt(i));
        if (r != null) return r;
      }
    }
    return null;
  }


  /** Longest the main thread went without running a posted runnable, in ms. A stall is the UI freezing. */
  private static final class Stall implements Runnable {
    volatile long worst = 0;
    volatile boolean run = true;
    private long last = android.os.SystemClock.uptimeMillis();

    @Override public void run() {
      long now = android.os.SystemClock.uptimeMillis();
      long gap = now - last;
      if (gap > worst) worst = gap;
      last = now;
      if (run) new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(this, 50);
    }
  }


  /** The user's own path: drag the head along the trim bar and see whether the picture and the clock follow. */
  @Test public void draggingTheTrimBarMovesTheFrameAndTheClock() throws Exception {
    final File clip = stage("clip30.mp4");
    try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
      Thread.sleep(1500);
      s.onActivity(a -> a.onActivityResult(10, android.app.Activity.RESULT_OK,
          new Intent().setData(Uri.fromFile(clip))));
      Thread.sleep(6000);

      final int[] barBox = new int[4];
      final String[] clockBefore = new String[1];
      s.onActivity(a -> {
        int[] loc = new int[2];
        a.bar.getLocationOnScreen(loc);
        barBox[0] = loc[0];
        barBox[1] = loc[1];
        barBox[2] = a.bar.getWidth();
        barBox[3] = a.bar.getHeight();
        clockBefore[0] = a.timecode.getText().toString();
      });
      log("trim bar at " + barBox[0] + "," + barBox[1] + " size " + barBox[2] + "x" + barBox[3]
          + " clock before=" + clockBefore[0]);
      shot("scrub_before.png");

      // one deterministic gesture: down, one move, up. `input swipe` spends a variable amount of time and the
      // emulator coalesces its moves, so the playhead ended mid-way (run 52283503127: 89 px of 529, 83 s spent
      // inside the swipe). `input motionevent` sends exactly the events asked for.
      int y = barBox[1] + barBox[3] / 2;
      int x1 = barBox[0] + barBox[2] / 4;
      int x2 = barBox[0] + barBox[2] * 3 / 4;
      log("gesture down " + x1 + "," + y + " move/up " + x2 + "," + y);
      long t0 = System.currentTimeMillis();
      exec("input motionevent DOWN " + x1 + " " + y);
      log("down sent after " + (System.currentTimeMillis() - t0) + " ms");
      exec("input motionevent MOVE " + x2 + " " + y);
      log("move sent after " + (System.currentTimeMillis() - t0) + " ms");
      exec("input motionevent UP " + x2 + " " + y);
      log("up sent after " + (System.currentTimeMillis() - t0) + " ms");
      // sample the main thread while it is busy: the read below answered after 11.1 s in run 52295726688, so the
      // stack has to be taken while the work is happening, not after it has finished
      final boolean[] sampling = {true};
      Thread sampler = new Thread(() -> {
        for (int i = 0; i < 20 && sampling[0]; i++) {
          for (java.util.Map.Entry<Thread, StackTraceElement[]> en : Thread.getAllStackTraces().entrySet()) {
            if (!"main".equals(en.getKey().getName())) continue;
            StackTraceElement[] st = en.getValue();
            StringBuilder b = new StringBuilder("sample " + i + " state=" + en.getKey().getState() + " frames=" + st.length);
            for (int k = 0; k < Math.min(4, st.length); k++) b.append(" | ").append(st[k]);
            log(b.toString());
          }
          try { Thread.sleep(400); } catch (InterruptedException ie) { return; }
        }
      }, "main-sampler");
      sampler.start();
      Thread.sleep(3000);
      sampling[0] = false;

      // read with a bound: run 52286973946 sent the gesture in 295 ms and then blocked inside onActivity for
      // the rest of the 600 s cap, so a hung main thread must show up as a line, not as a dead job.
      final String[] clockAfter = new String[1];
      final int[] pos = new int[1];
      final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
      log("about to read the clock and the position");
      new Thread(() -> {
        try { s.onActivity(a -> { clockAfter[0] = a.timecode.getText().toString(); pos[0] = a.video.getCurrentPosition(); }); }
        catch (Throwable t) { log("the read threw " + t); }
        latch.countDown();
      }, "read-after-drag").start();
      boolean answered = latch.await(30, java.util.concurrent.TimeUnit.SECONDS);
      log("main thread answered=" + answered + " clock=" + clockAfter[0] + " player position=" + pos[0]);
      if (!answered) {
        // ask the runtime for every thread's stack: SIGQUIT writes them to /data/anr, and the job dumps that
        // file, so the blocked frame is read instead of guessed
        // the runner lives inside the app's own process, so the main thread's stack is one call away: no root,
        // no /data/anr file, no guess (the SIGQUIT route wrote nothing the job could read: /data/anr was empty)
        for (java.util.Map.Entry<Thread, StackTraceElement[]> en : Thread.getAllStackTraces().entrySet()) {
          if (!"main".equals(en.getKey().getName())) continue;
          log("main thread state=" + en.getKey().getState());
          for (StackTraceElement el : en.getValue()) log("  at " + el);
        }
        shot("scrub_after.png");
        Assert.fail("the main thread did not answer within 30 s after the drag");
      }
      log("after the drag: clock=" + clockAfter[0] + " player position=" + pos[0]);
      shot("scrub_after.png");

      Assert.assertNotEquals("the clock did not move after the drag", clockBefore[0], clockAfter[0]);
      Assert.assertTrue("the player did not follow the drag: " + pos[0], pos[0] > 15000);
    }
  }

  private void exec(String shell) throws Exception {
    try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(
        InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(shell))) {
      while (in.read() >= 0) { }
    }
  }

  @Test public void theLivePreviewPlaysPausesAndSeeks() throws Exception {
    final File clip = stage("clip30.mp4");
    log("clip " + clip.getName() + " " + clip.length() + " bytes");
    try (ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class)) {
      Thread.sleep(1500);
      s.onActivity(a -> a.onActivityResult(10, android.app.Activity.RESULT_OK,
          new Intent().setData(Uri.fromFile(clip))));
      // wait for the editor to open
      for (int i = 0; i < 40; i++) {
        final boolean[] open = {false};
        s.onActivity(a -> open[0] = a.video != null);
        if (open[0]) break;
        Thread.sleep(500);
      }
      Thread.sleep(2500);

      // 1. play the way a person does: press the play button, so the app's own tick runs and hides the
      //    still-frame thumbnail. Calling video.start() directly leaves that thumbnail on top of the
      //    surface, and a screenshot then shows the thumbnail - which is not the same thing as the player.
      s.onActivity(a -> { a.video.seekTo(0); clickPlay(a); });
      Thread.sleep(2500);
      final int[] p1 = {0};
      final boolean[] playing = {false};
      final int[] size = {0, 0};
      s.onActivity(a -> { p1[0] = a.video.getCurrentPosition(); playing[0] = a.video.isPlaying(); size[0] = a.video.videoW(); size[1] = a.video.videoH(); });
      log("playing=" + playing[0] + " position=" + p1[0] + " size=" + size[0] + "x" + size[1]);
      final int[] beforeShot = {0};
      s.onActivity(a -> beforeShot[0] = a.video.getCurrentPosition());
      shot("preview_playing.png");
      final int[] afterShot = {0};
      final boolean[] stillOn = {false};
      s.onActivity(a -> { afterShot[0] = a.video.getCurrentPosition(); stillOn[0] = a.video.isPlaying(); });
      log("during the shot: " + beforeShot[0] + " -> " + afterShot[0] + " isPlaying=" + stillOn[0]);

      Thread.sleep(2000);
      final int[] p2 = {0};
      s.onActivity(a -> p2[0] = a.video.getCurrentPosition());
      log("position after 2s=" + p2[0]);
      Assert.assertTrue("the preview is not playing", playing[0]);
      Assert.assertTrue("the position did not advance: " + p1[0] + " -> " + p2[0], p2[0] > p1[0] + 800);

      // 2. pause: the position must stop
      s.onActivity(a -> { clickPlay(a); });
      Thread.sleep(400);
      final int[] p3 = {0};
      s.onActivity(a -> p3[0] = a.video.getCurrentPosition());
      Thread.sleep(1200);
      final int[] p4 = {0};
      final boolean[] stillPlaying = {false};
      s.onActivity(a -> { p4[0] = a.video.getCurrentPosition(); stillPlaying[0] = a.video.isPlaying(); });
      log("paused at " + p3[0] + ", 1.2s later " + p4[0] + ", isPlaying=" + stillPlaying[0]);
      Assert.assertFalse("the preview kept playing after pause", stillPlaying[0]);
      Assert.assertTrue("the position moved while paused: " + p3[0] + " -> " + p4[0], Math.abs(p4[0] - p3[0]) < 250);

      // 3. seek far away. A probe posted to the main looper every 50ms records the longest gap, so a frozen
      //    UI is a number here instead of a guess.
      final Stall probe = new Stall();
      new android.os.Handler(android.os.Looper.getMainLooper()).post(probe);
      s.onActivity(a -> a.video.seekTo(20000));
      Thread.sleep(1500);
      final int[] p5 = {0};
      s.onActivity(a -> p5[0] = a.video.getCurrentPosition());
      probe.run = false;
      log("main-thread worst gap around the seek: " + probe.worst + " ms");
      log("after seeking to 20000 the position is " + p5[0]);
      Assert.assertTrue("the seek did not land near 20000: " + p5[0], Math.abs(p5[0] - 20000) < 1500);
      // The picture at the seeked position, through the app's own frame path. No second click of the play
      // button: run 52276438533 hung there for the whole 420s cap after the seek was already logged, and the
      // frame at 20000 is what the seek has to show.
      Thread.sleep(4000);
      shot("preview_seeked.png");
    }
  }
}
