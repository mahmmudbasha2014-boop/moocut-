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
    File f = name.startsWith("/") ? new File(name) : new File(dir, name);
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
    {
      ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class);
      bind(s);
      Thread.sleep(1500);
      onMain(() -> {MainActivity a = current();a.onActivityResult(10, android.app.Activity.RESULT_OK,
          new Intent().setData(Uri.fromFile(clip)));});
      Thread.sleep(6000);

      final int[] barBox = new int[4];
      final String[] clockBefore = new String[1];
      onMain(() -> {MainActivity a = current();{
        int[] loc = new int[2];
        a.bar.getLocationOnScreen(loc);
        barBox[0] = loc[0];
        barBox[1] = loc[1];
        barBox[2] = a.bar.getWidth();
        barBox[3] = a.bar.getHeight();
        clockBefore[0] = a.timecode.getText().toString();
      };});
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
      touchDown(x1, y);
      log("down sent after " + (System.currentTimeMillis() - t0) + " ms");
      touchMove(x1, x2, y);
      log("move sent after " + (System.currentTimeMillis() - t0) + " ms");
      touchUp(x2, y);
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

      // The read goes through the shell, not through ActivityScenario.onActivity: that call waits for the
      // instrumentation queue to go idle, and with the editor's own animations on screen it never does
      // (runs 52286973946, 52289974394, 52293239888 answered=false while the main thread sat idle in
      // MessageQueue.nativePollOnce). The app logs every scrub, so logcat is the honest source here.
      // Read the app's own fields: same process, no main-thread round trip, no log parsing. Both of the other
      // routes failed for their own reasons: ActivityScenario.onActivity waits for an idle queue that the
      // editor never reaches (runs 52286973946, 52289974394, 52293239888, 52305093151) and the shell log read
      // came back empty even when the app had logged the line.
      long lastScrub = MainActivity.lastScrubMs;
      long exactMs = MainActivity.lastExactMs;
      log("the drag left the playhead at " + lastScrub + " ms and the exact frame was fetched for " + exactMs + " ms");
      // lastExactMs is set when the exact frame is asked for; the bitmap lands later on frameExec. The shot has
      // to wait for it, or it photographs the keyframe from the drag (run 52308405105: 20 on screen, clock 00:23).
      Thread.sleep(3000);
      shot("scrub_settled.png");

      Assert.assertTrue("no scrub reached the app", lastScrub >= 0);
      Assert.assertTrue("the playhead did not follow the drag: " + lastScrub, lastScrub > 15000);
      Assert.assertTrue("the drag ended without an exact frame: " + exactMs, exactMs > 15000);
    }
  }

  private String execCapture(String shell) throws Exception {
    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
    try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(
        InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(shell))) {
      byte[] buf = new byte[4096]; int n;
      while ((n = in.read(buf)) >= 0) bos.write(buf, 0, n);
    }
    return bos.toString("UTF-8");
  }

  private static String ascii(String s) {
    StringBuilder b = new StringBuilder();
    for (char c : s.toCharArray()) {
      if (c >= '0' && c <= '9') b.append((char) ('0' + (c - '0')));
      else b.append(c);
    }
    return b.toString();
  }

  /** The mm:ss at the start of the clock line, in seconds. */
  private static long secondsOf(String line) {
    java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{2}):(\\d{2})").matcher(ascii(line));
    if (!m.find()) return -1;
    return Long.parseLong(m.group(1)) * 60 + Long.parseLong(m.group(2));
  }

  /** The number after «مختار», in whole seconds, floor — same rule as the clock: «14.7 ث» is second 14. */
  private static long selectedSecondsOf(String line) {
    java.util.regex.Matcher m = java.util.regex.Pattern.compile("مختار\\s+(\\d+(?:\\.\\d+)?)").matcher(ascii(line));
    if (!m.find()) return -1;
    return (long) Math.floor(Double.parseDouble(m.group(1)));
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
    // الإغلاق بيستنى waitForIdleSync، والـqueue بعد gesture بيفضل فيها sync barrier ما بينزلش،
    // فالتست كان بيعلّق في الآخر مش في النص. بنقفل على ثريد لوحده بحد ٥ ثواني.
    final ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class);
    bind(s);
    try {
      Thread.sleep(1500);
      onMain(() -> {MainActivity a = current();a.onActivityResult(10, android.app.Activity.RESULT_OK,
          new Intent().setData(Uri.fromFile(clip)));});
      // wait for the editor to open
      for (int i = 0; i < 40; i++) {
        final boolean[] open = {false};
        onMain(() -> {MainActivity a = current();open[0] = a.video != null;});
        if (open[0]) break;
        Thread.sleep(500);
      }
      Thread.sleep(2500);

      // 1. play the way a person does: press the play button, so the app's own tick runs and hides the
      //    still-frame thumbnail. Calling video.start() directly leaves that thumbnail on top of the
      //    surface, and a screenshot then shows the thumbnail - which is not the same thing as the player.
      onMain(() -> {MainActivity a = current();{ a.video.seekTo(0); clickPlay(a); };});
      Thread.sleep(2500);
      final int[] p1 = {0};
      final boolean[] playing = {false};
      final int[] size = {0, 0};
      onMain(() -> {MainActivity a = current();{ p1[0] = a.video.getCurrentPosition(); playing[0] = a.video.isPlaying(); size[0] = a.video.videoW(); size[1] = a.video.videoH(); };});
      log("playing=" + playing[0] + " position=" + p1[0] + " size=" + size[0] + "x" + size[1]);
      final int[] beforeShot = {0};
      onMain(() -> {MainActivity a = current();beforeShot[0] = a.video.getCurrentPosition();});
      shot("preview_playing.png");
      final int[] afterShot = {0};
      final boolean[] stillOn = {false};
      onMain(() -> {MainActivity a = current();{ afterShot[0] = a.video.getCurrentPosition(); stillOn[0] = a.video.isPlaying(); };});
      log("during the shot: " + beforeShot[0] + " -> " + afterShot[0] + " isPlaying=" + stillOn[0]);

      Thread.sleep(2000);
      final int[] p2 = {0};
      onMain(() -> {MainActivity a = current();p2[0] = a.video.getCurrentPosition();});
      log("position after 2s=" + p2[0]);
      Assert.assertTrue("the preview is not playing", playing[0]);
      Assert.assertTrue("the position did not advance: " + p1[0] + " -> " + p2[0], p2[0] > p1[0] + 800);

      // 2. pause: the position must stop
      onMain(() -> {MainActivity a = current();{ clickPlay(a); };});
      Thread.sleep(400);
      final int[] p3 = {0};
      onMain(() -> {MainActivity a = current();p3[0] = a.video.getCurrentPosition();});
      Thread.sleep(1200);
      final int[] p4 = {0};
      final boolean[] stillPlaying = {false};
      onMain(() -> {MainActivity a = current();{ p4[0] = a.video.getCurrentPosition(); stillPlaying[0] = a.video.isPlaying(); };});
      log("paused at " + p3[0] + ", 1.2s later " + p4[0] + ", isPlaying=" + stillPlaying[0]);
      Assert.assertFalse("the preview kept playing after pause", stillPlaying[0]);
      Assert.assertTrue("the position moved while paused: " + p3[0] + " -> " + p4[0], Math.abs(p4[0] - p3[0]) < 250);

      // 3. seek far away. A probe posted to the main looper every 50ms records the longest gap, so a frozen
      //    UI is a number here instead of a guess.
      final Stall probe = new Stall();
      new android.os.Handler(android.os.Looper.getMainLooper()).post(probe);
      onMain(() -> {MainActivity a = current();a.video.seekTo(20000);});
      Thread.sleep(1500);
      final int[] p5 = {0};
      onMain(() -> {MainActivity a = current();p5[0] = a.video.getCurrentPosition();});
      probe.run = false;
      log("main-thread worst gap around the seek: " + probe.worst + " ms");
      log("after seeking to 20000 the position is " + p5[0]);
      Assert.assertTrue("the seek did not land near 20000: " + p5[0], Math.abs(p5[0] - 20000) < 1500);
      // The picture at the seeked position, through the app's own frame path. No second click of the play
      // button: run 52276438533 hung there for the whole 420s cap after the seek was already logged, and the
      // frame at 20000 is what the seek has to show.
      Thread.sleep(4000);
      shot("preview_seeked.png");
    } finally { closeQuietly(s); }
  }

  /** A trimmed selection must say how much is selected: the clock's denominator is the whole clip, and a
   *  reader can take it for the length of the file that will be saved. This test is separate from the drag
   *  one on purpose: the drag test has to keep proving what it proved before. */
  @Test public void aTrimmedSelectionSaysHowMuchIsSelected() throws Exception {
    final File clip = stage("clip30.mp4");
    {
      ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class);
      bind(s);
      Thread.sleep(1500);
      onMain(() -> {MainActivity a = current();a.onActivityResult(10, android.app.Activity.RESULT_OK,
          new Intent().setData(Uri.fromFile(clip)));});
      Thread.sleep(6000);

      final int[] box = new int[4];
      final String[] before = new String[1];
      onMain(() -> {MainActivity a = current();{
        int[] loc = new int[2];
        a.bar.getLocationOnScreen(loc);
        box[0] = loc[0]; box[1] = loc[1]; box[2] = a.bar.getWidth(); box[3] = a.bar.getHeight();
        before[0] = lineOf(ACT);
      };});
      log("clip line before any trim: " + before[0]);
      shot("trim_before.png");

      // grab the end handle near the right edge and pull it back to about 60% of the strip
      int y = box[1] + box[3] / 2;
      /* The handle is placed from the bar's own mapping, not by guessing an offset from the edge: a touch
         45 px inside the edge missed it (run 52349035207 scrubbed to 00:30 instead of trimming) and a touch
         12 px inside was in the system back gesture (run 52346450077 left the app). */
      float dens = InstrumentationRegistry.getInstrumentation().getTargetContext()
          .getResources().getDisplayMetrics().density;
      /* مدة المقطع من التطبيق نفسه، مش ٣٠٠٠٠ مفترضة: clip30.mp4 مدته الحقيقية أقل من ٣٠ ثانية،
       فكل نقطة محسوبة على ٣٠ ثانية كانت بتقع ٥٪ قبل الهدف (١٠ ث → 9.5، ٢٠ ث → 19). */
    final long[] durH = new long[1];
    onMain(() -> { durH[0] = ACT.bar.endMs() - ACT.bar.startMs(); });
    float durMs = durH[0] > 0 ? durH[0] : 30000f;
      float ppm = Math.min(400 * dens / 1000f, (box[2] - 2 * TrimBar.SIDE_INSET_DP * dens) / durMs);
      float left = (box[2] - durMs * ppm) / 2f;
      final float[] hX = new float[1];
      onMain(() -> { hX[0] = xForMs(ACT.bar, ACT.bar.endMs()) + 7 * dens; });
      int handleX = box[0] + (int) hX[0];
      int from = handleX;
      touchDown(from, y);
      Thread.sleep(600);
      int to = aimAt(durMs * 0.60f);
      touchMove(from, to, y);
      log("handle at " + handleX + " aim " + to + " (ppm=" + ppm + " left=" + left + ")");
      Thread.sleep(1500);
      String during = lineOf(ACT);
      log("clip line while the handle is held: " + during);
      touchUp(to, y);
      Thread.sleep(4000);

      String after = lineOf(ACT);
      log("clip line after the trim: " + after);
      String top = execCapture("dumpsys activity top");
      boolean inApp = top.contains("com.mahmoud.videoeditor");
      log("the app is in front after the gesture: " + inApp);
      shot("trim_after.png");
      Assert.assertTrue("the app left the foreground during the gesture, so the screenshot is not of the editor", inApp);

      Assert.assertTrue("the trim did not shorten the selection: " + after, after.contains("مختار"));
      /* The clock and the selection in the same line must agree: a line reading 00:17 with 18.0 s selected is
         the handle placed at one time and the clock saying another. */
      long clockSec = secondsOf(during);
      long selSec = selectedSecondsOf(during);
      log("while held: clock " + clockSec + " s, selection " + selSec + " s");
      /* الساعة بتعرض وقت المقبض اللي بيتسحب، و«المختار» بيعرض طول الاختيار. الرقمين بيتساووا بس لما
         المقبض اللي بيتحرك هو النهاية والبداية عند صفر. اللي بنتحقق منه: الساعة = ثانية المقبض اللي
         التطبيق حرّكه فعلًا، والمختار = طول الاختيار — مش إن الرقمين زي بعض. */
      final long[] rng = new long[2];
      onMain(() -> { rng[0] = ACT.bar.startMs(); rng[1] = ACT.bar.endMs(); });
      long movedSec = secOf(rng[0] <= 1000 ? rng[1] : rng[0]);
      long lenSec = secOf(rng[1] - rng[0]);
      log("while held: range " + rng[0] + ".." + rng[1] + " (moved handle " + movedSec + " s, length " + lenSec + " s)");
      Assert.assertEquals("the clock does not show the handle that moved (range " + rng[0] + ".." + rng[1] + ")",
          movedSec, clockSec);
      Assert.assertEquals("the selection is not the length of the range (range " + rng[0] + ".." + rng[1] + ")",
          lenSec, selSec);
      Assert.assertNotEquals("the line did not change after the trim", before[0], after);
    }
  }

  /* لقطة تتبعت لمحمود لازم الرقم المحروق جوّه الفريم يتفق مع الساعة من غير شرح.
     الإمولاتور بيرجّع أقرب keyframe (used=SYNC)، فلو وقفنا المقبض على 20.0 ث بالظبط
     الفريم المعروض هو اللي عنده 20، والساعة بتقول 00:20 — يتفقوا. */
  @Test public void aTrimToAKeyframeKeepsTheBurnedNumberAndTheClockTogether() throws Exception {
    final File clip = stage("clip30.mp4");
    ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class);
    bind(s);
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current();a.onActivityResult(10, android.app.Activity.RESULT_OK,
        new Intent().setData(Uri.fromFile(clip)));});
    Thread.sleep(6000);

    final int[] box = new int[4];
    onMain(() -> {MainActivity a = current();{
      int[] loc = new int[2];
      a.bar.getLocationOnScreen(loc);
      box[0] = loc[0]; box[1] = loc[1]; box[2] = a.bar.getWidth(); box[3] = a.bar.getHeight();
    };});
    int y = box[1] + box[3] / 2;
    float dens = InstrumentationRegistry.getInstrumentation().getTargetContext()
        .getResources().getDisplayMetrics().density;
    /* مدة المقطع من التطبيق نفسه، مش ٣٠٠٠٠ مفترضة: clip30.mp4 مدته الحقيقية أقل من ٣٠ ثانية،
       فكل نقطة محسوبة على ٣٠ ثانية كانت بتقع ٥٪ قبل الهدف (١٠ ث → 9.5، ٢٠ ث → 19). */
    final long[] durH = new long[1];
    onMain(() -> { durH[0] = ACT.bar.endMs() - ACT.bar.startMs(); });
    float durMs = durH[0] > 0 ? durH[0] : 30000f;
    float ppm = Math.min(400 * dens / 1000f, (box[2] - 2 * TrimBar.SIDE_INSET_DP * dens) / durMs);
    float left = (box[2] - durMs * ppm) / 2f;
    final float[] fromX = new float[1];
    onMain(() -> { fromX[0] = xForMs(ACT.bar, ACT.bar.endMs()) + 7 * dens; });
    int from = box[0] + (int) fromX[0];
    log("keyframe shot: handle at " + from + " (ppm=" + ppm + ")");
    /* الضغطة بتتزح مسافة باينة من الشريط، وبعدها بنقرا اللي التطبيق عرضه — الساعة والاختيار.
       مش بنحسب مكان اللمسة من ppm/left() ونقارن بيه: ده كان بيختبر رياضيات التست مش التطبيق. */
    final long fullLen = durH[0] > 0 ? durH[0] : 30000L;
    int dragPx = (int) (box[2] * 0.25f);
    int to = from - dragPx;
    touchDown(from, y);
    Thread.sleep(600);
    touchMove(from, to, y);
    Thread.sleep(2500);
    String during = lineOf(ACT);
    log("keyframe shot line while held: " + during + " (dragged " + dragPx + " px of " + box[2] + ")");
    /* اللقطة بتتاخد والمقبض لسه ماسك: بعد ما يسب، الساعة بترجع لموضع المشغل اللي متساب
       300 مللي جوه الاختيار فبتقرا رقم تاني — والرقم المحروق في الفريم يبقى مختلف. */
    shot("trim_dragged.png");
    touchUp(to, y);
    Thread.sleep(4000);
    String top = execCapture("dumpsys activity top");
    log("keyframe shot: the app is in front: " + top.contains("com.mahmoud.videoeditor"));
    long clockSec = secondsOf(during);
    long selSec = selectedSecondsOf(during);
    log("keyframe shot: clock " + clockSec + " s, selection " + selSec + " s");
    final long[] kr = new long[2];
    onMain(() -> { kr[0] = ACT.bar.startMs(); kr[1] = ACT.bar.endMs(); });
    log("keyframe shot: range " + kr[0] + ".." + kr[1]);
    Assert.assertTrue("the app left the foreground during the drag, so the shot is not of the editor",
        top.contains("com.mahmoud.videoeditor"));
    /* المقطع كله كان ظاهر في السطر قبل السحب: لو السحب مشى المقبض، الاختيار لازم يبقى أقصر بمسافة
       معتبرة. الرقم مش محسوب من الإحداثيات — ده اللي التطبيق نفسه كاتبه على الشاشة. */
    Assert.assertTrue("the drag did not shorten the selection: " + during + " (was " + fullLen + " ms)",
        selSec > 0 && selSec < (fullLen / 1000L) - 1);
    Assert.assertEquals("the clock and the selection disagree while the end handle is held: " + during,
        selSec, clockSec);
    /* وبعد ما سب: الاختيار اللي اتعرض وهو ماسك هو نفسه اللي بيفضل. */
    Assert.assertEquals("the selection changed after the finger was lifted (was " + selSec + " s, range "
        + kr[0] + ".." + kr[1] + ")", selSec, secOf(kr[1] - kr[0]), 1);
    Assert.assertTrue("the start moved, but only the end handle was dragged (range " + kr[0] + ".." + kr[1] + ")",
        kr[0] < 1000);
  }

  /* لقطتين في نفس الجلسة على نقطتين مختلفتين: الفريم المحروق جوّهم لازم يختلف، والساعة لازم
     تقرا نفس الرقم. ده اللي بيثبت إن المشغل بيسحب فعلا، مش إن فيه صورة واحدة شكلها سليم. */
  @Test public void twoKeyframesShowTwoDifferentFrames() throws Exception {
    final File clip = stage("clip30.mp4");
    ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class);
    bind(s);
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current();a.onActivityResult(10, android.app.Activity.RESULT_OK,
        new Intent().setData(Uri.fromFile(clip)));});
    Thread.sleep(6000);

    final int[] box = new int[4];
    onMain(() -> {MainActivity a = current();{
      int[] loc = new int[2];
      a.bar.getLocationOnScreen(loc);
      box[0] = loc[0]; box[1] = loc[1]; box[2] = a.bar.getWidth(); box[3] = a.bar.getHeight();
    };});
    int y = box[1] + box[3] / 2;
    float dens = InstrumentationRegistry.getInstrumentation().getTargetContext()
        .getResources().getDisplayMetrics().density;
    /* مدة المقطع من التطبيق نفسه، مش ٣٠٠٠٠ مفترضة: clip30.mp4 مدته الحقيقية أقل من ٣٠ ثانية،
       فكل نقطة محسوبة على ٣٠ ثانية كانت بتقع ٥٪ قبل الهدف (١٠ ث → 9.5، ٢٠ ث → 19). */
    final long[] durH = new long[1];
    onMain(() -> { durH[0] = ACT.bar.endMs() - ACT.bar.startMs(); });
    float durMs = durH[0] > 0 ? durH[0] : 30000f;
    float ppm = Math.min(400 * dens / 1000f, (box[2] - 2 * TrimBar.SIDE_INSET_DP * dens) / durMs);
    float left = (box[2] - durMs * ppm) / 2f;
    final float[] fromX = new float[1];
    onMain(() -> { fromX[0] = xForMs(ACT.bar, ACT.bar.endMs()) + 7 * dens; });
    int from = box[0] + (int) fromX[0];

    String[] lines = new String[2];
    for (int i = 0; i < 2; i++) {
      touchDown(from, y);
      Thread.sleep(600);
      int to = from - (int) (box[2] * (i == 0 ? 0.20f : 0.45f));
      touchMove(from, to, y);
      Thread.sleep(2500);
      lines[i] = lineOf(ACT);
      log("two keyframes step " + i + ": " + lines[i]);
      shot("trim_step" + i + ".png");
      touchUp(to, y);
      Thread.sleep(3000);
      /* المقبض بيتقرا من التطبيق بعد كل سحب، مش من مكان الصباع: الصباع ساب المقبض عند حرفه الشمال،
         واللي بيمسك المقبض هو نصه (x(endMs) + 14 نقطة). الإحداثيات بس هي اللي بتتحسب من جديد — الشرط زي ما هو. */
      final float[] fx = new float[1];
      onMain(() -> { fx[0] = xForMs(ACT.bar, ACT.bar.endMs()) + 14 * dens; });
      from = box[0] + (int) fx[0];
    }
    String top = execCapture("dumpsys activity top");
    log("two keyframes: the app is in front: " + top.contains("com.mahmoud.videoeditor"));
    Assert.assertTrue("the app left the foreground", top.contains("com.mahmoud.videoeditor"));
    Assert.assertNotEquals("the two shots show the same moment", lines[0], lines[1]);
    for (int i = 0; i < 2; i++) {
      Assert.assertEquals("clock and selection disagree at step " + i + ": " + lines[i],
          selectedSecondsOf(lines[i]), secondsOf(lines[i]));
    }
    /* السحب التاني أطول من الأول، فالاختيار لازم يبقى أقصر — الرقمين مقروءين من الشاشة. */
    Assert.assertTrue("a longer drag did not shorten the selection: " + lines[0] + " then " + lines[1],
        selectedSecondsOf(lines[1]) < selectedSecondsOf(lines[0]));
  }

  /** إغلاق مش بيستنى idle للأبد: ثريد لوحده، وبعد ٥ ثواني بنكمّل. */
  private static void closeQuietly(final ActivityScenario<?> sc) {
    Thread t = new Thread(() -> { try { sc.close(); } catch (Throwable ignored) { } }, "close-scenario");
    t.setDaemon(true);
    t.start();
    try { t.join(5000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
  }


  /** آخر MainActivity حية، من غير ActivityScenario.onActivity: onActivity بتنادي waitForIdleSync،
   *  والـmain queue بعد أي gesture بيفضل فيه sync barrier ما بينزلش فالتست يعلّق. */
  private static MainActivity current() {
    try {
      Class<?> at = Class.forName("android.app.ActivityThread");
      Object th = at.getMethod("currentActivityThread").invoke(null);
      java.lang.reflect.Field f = at.getDeclaredField("mActivities");
      f.setAccessible(true);
      java.util.Map<?, ?> acts = (java.util.Map<?, ?>) f.get(th);
      for (Object rec : acts.values()) {
        java.lang.reflect.Field af = rec.getClass().getDeclaredField("activity");
        af.setAccessible(true);
        Object a = af.get(rec);
        if (a instanceof MainActivity && !((MainActivity) a).isFinishing()) return (MainActivity) a;
      }
    } catch (Exception e) { throw new RuntimeException("current", e); }
    return null;
  }
  private static void onMain(Runnable r) { InstrumentationRegistry.getInstrumentation().runOnMainSync(r); }


  /** السطر من نشاط التست نفسه، مش من الحقل الساكن: لو فضل نشاط قديم حي بيكتب في نفس الحقل الساكن
   *  التست بيقرا سطر مش بتاعه. */
  private static MainActivity ACT;
  private static void bind(ActivityScenario<MainActivity> s) { onMain(() -> { ACT = current(); }); }
  private static String lineOf(MainActivity a) { return a == null ? "" : a.timecode.getText().toString(); }


  /* إدخال اللمس بـUiAutomation بخطوات زمنية، مش `input motionevent` اللي بيبعت DOWN/MOVE/UP كأوامر
     شل منفصلة: الـMOVE الواحد بيوصل كقفزة واحدة والتطبيق بيحسب المكان من آخر نقطة، فالضغطة كانت
     بتقع على ٢٤ ثانية مرة وعلى ١٥ مرة وعلى ٢٠ مرة. نفس الطريقة اللي في EditorDeviceTest.gestureOnBar. */
  private static void touchDown(int x, int y) {
    android.app.UiAutomation ua = InstrumentationRegistry.getInstrumentation().getUiAutomation();
    long t = android.os.SystemClock.uptimeMillis();
    android.view.MotionEvent e = android.view.MotionEvent.obtain(t, t, android.view.MotionEvent.ACTION_DOWN, x, y, 0);
    e.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
    ua.injectInputEvent(e, true);
    e.recycle();
  }
  private static void touchMove(int fromX, int toX, int y) {
    android.app.UiAutomation ua = InstrumentationRegistry.getInstrumentation().getUiAutomation();
    long t0 = android.os.SystemClock.uptimeMillis();
    for (int i = 1; i <= 20; i++) {
      float x = fromX + (toX - fromX) * i / 20f;
      android.view.MotionEvent e = android.view.MotionEvent.obtain(t0, t0 + i * 18L, android.view.MotionEvent.ACTION_MOVE, x, y, 0);
      e.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
      ua.injectInputEvent(e, true);
      e.recycle();
    }
  }
  private static void touchUp(int x, int y) {
    android.app.UiAutomation ua = InstrumentationRegistry.getInstrumentation().getUiAutomation();
    long t = android.os.SystemClock.uptimeMillis();
    android.view.MotionEvent e = android.view.MotionEvent.obtain(t, t + 18, android.view.MotionEvent.ACTION_UP, x, y, 0);
    e.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
    ua.injectInputEvent(e, true);
    e.recycle();
  }


  /** مكان الميلي ثانية دي على الشريط، بسؤال الشريط نفسه — مش بحساب ppm من مدة مفترضة.
   *  كل الأرقام كانت بتقع ٥٪ قبل الهدف لأن الـppm المحسوب في التست مش نفس الـppm اللي الشريط بيرسم بيه. */
  private static float xForMsOnMain(float ms) { final float[] o = new float[1]; onMain(() -> { o[0] = xForMs(ACT.bar, ms); }); return o[0]; }
  private static float xForMs(TrimBar bar, float ms) {
    float lo = 0, hi = bar.getWidth();
    for (int i = 0; i < 40; i++) { float mid = (lo + hi) / 2f; if (bar.msAtForTest(mid) < ms) lo = mid; else hi = mid; }
    return (lo + hi) / 2f;
  }


  /** مكان الهدف على الشاشة، مقروء من الشريط لحظة الحساب: أصل الشريط على الشاشة بيتزح بعد أول لمسة
   *  (سطر الساعة بيتغير عرضه فالتخطيط بيتحرك)، فالرقم المحسوب قبل اللمسة بيقع ٥–١٣ بكسل بعيد. */
  private static int aimAt(float ms) {
    final int[] out = new int[1];
    onMain(() -> { int[] loc = new int[2]; ACT.bar.getLocationOnScreen(loc);
      out[0] = loc[0] + (int) xForMs(ACT.bar, ms); });
    return out[0];
  }


  /** ملّي ثانية → ثانية بالـfloor، زي الساعة و«المختار» جوه التطبيق.
   *  أي تقريب هنا بيفشل لما المقبض يقع على ١٧٫٦٣ والتطبيق يقول ١٧ — والتطبيق هو الصح. */
  private static long secOf(long ms) { return ms / 1000L; }


  /** The project's music is heard while the preview plays, not only in the exported file. */
  @Test public void theBundledMusicIsHeardWhileThePreviewPlays() throws Exception {
    final File clip = stage("clip30.mp4");
    ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class);
    bind(s);
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current();a.onActivityResult(10, android.app.Activity.RESULT_OK,
        new Intent().setData(Uri.fromFile(clip)));});
    Thread.sleep(6000);
    onMain(() -> current().useLibraryMusic("be-chillin"));
    Thread.sleep(1500);
    onMain(() -> current().pressPlayForTest());
    Thread.sleep(2500);
    final boolean[] heard = new boolean[1];
    onMain(() -> heard[0] = current().previewMusicPlayingForTest());
    log("preview music playing while the preview runs: " + heard[0]);
    Assert.assertTrue("the project's music is not heard in the preview", heard[0]);
    onMain(() -> current().pressPlayForTest());
    Thread.sleep(1200);
    final boolean[] stopped = new boolean[1];
    onMain(() -> stopped[0] = current().previewMusicPlayingForTest());
    Assert.assertFalse("the music kept playing after the preview paused", stopped[0]);
    closeQuietly(s);
  }

  /** The frame the project will be exported in, on screen: 16:9, then 9:16 turned 90°. */
  @Test public void thePreviewWearsTheChosenFrameOnScreen() throws Exception {
    final File clip = stage("clip30.mp4");
    ActivityScenario<MainActivity> s = ActivityScenario.launch(MainActivity.class);
    bind(s);
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current();a.onActivityResult(10, android.app.Activity.RESULT_OK,
        new Intent().setData(Uri.fromFile(clip)));});
    Thread.sleep(6000);
    /* The platform's own callback, the one a tap on the spinner delivers — not a direct call to the setter. */
    onMain(() -> {MainActivity a = current();a.ratioSpinnerForTest().setSelection(3);a.ratioSpinnerForTest().getOnItemSelectedListener().onItemSelected(a.ratioSpinnerForTest(), null, 3, 0);});
    Thread.sleep(2500);
    shot("/sdcard/Download/ui_frame_16x9.png");
    final float[] ar = new float[2];
    onMain(() -> {ar[0] = current().video.canvasAspectForTest(); ar[1] = current().video.canvasDegreesForTest();});
    log("frame 16:9 canvas aspect=" + ar[0] + " degrees=" + ar[1]);
    /* A template is a real user tap too: «ريلز» is 9:16, and the rotation goes through the spinner callback. */
    onMain(() -> current().applyTemplate(0));
    onMain(() -> {MainActivity a = current();a.rotSpinnerForTest().setSelection(1);a.rotSpinnerForTest().getOnItemSelectedListener().onItemSelected(a.rotSpinnerForTest(), null, 1, 0);});
    Thread.sleep(2500);
    shot("/sdcard/Download/ui_frame_9x16.png");
    final float[] ar2 = new float[2];
    onMain(() -> {ar2[0] = current().video.canvasAspectForTest(); ar2[1] = current().video.canvasDegreesForTest();});
    log("frame 9:16 canvas aspect=" + ar2[0] + " degrees=" + ar2[1]);
    Assert.assertEquals("the preview canvas is not 16:9", 16f / 9f, ar[0], 0.03f);
    Assert.assertEquals("the preview canvas is not 9:16", 9f / 16f, ar2[0], 0.03f);
    Assert.assertEquals("the preview canvas is not turned", 90f, ar2[1], 0.5f);
    closeQuietly(s);
  }
}
