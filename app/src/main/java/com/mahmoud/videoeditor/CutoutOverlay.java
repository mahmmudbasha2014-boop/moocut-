package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import androidx.media3.common.util.Size;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.effect.BitmapOverlay;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.segmentation.Segmentation;
import com.google.mlkit.vision.segmentation.SegmentationMask;
import com.google.mlkit.vision.segmentation.Segmenter;
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions;
import java.nio.ByteBuffer;

/**
 * Person cutout for export: on-device selfie segmentation runs on frames decoded from the source,
 * and the result is a black layer with the person left visible. Everything stays on the phone.
 * The mask is refreshed 10 times a second and scaled up, which keeps memory small on long clips.
 */
@UnstableApi
public final class CutoutOverlay extends BitmapOverlay {
  private static final long MASK_STEP_US = 100_000L;
  private static final int MAX_SIDE = 640;

  private final Context context;
  private final Uri source;
  private final long startMs;
  private final float speed;

  private Segmenter segmenter;
  private MediaMetadataRetriever retriever;
  private Bitmap lastMask;
  private long lastMaskKey = Long.MIN_VALUE;
  private int frameW = 16, frameH = 16;
  private volatile String problem;
  /** Diagnostics for the caller: how many frames were asked for, and how many had a person in them. */
  public int frames, personFrames;

  public CutoutOverlay(Context context, Uri source, long startMs, float speed) {
    this.context = context.getApplicationContext();
    this.source = source;
    this.startMs = Math.max(0, startMs);
    this.speed = speed <= 0f ? 1f : speed;
  }

  /** Non-null when the cutout could not run, so the caller can say why instead of pretending. */
  public String problem() {
    return problem;
  }

  @Override
  public void configure(Size size) {
    frameW = Math.max(16, size.getWidth());
    frameH = Math.max(16, size.getHeight());
    super.configure(size);
  }

  @Override
  public Bitmap getBitmap(long presentationTimeUs) {
    long key = presentationTimeUs / MASK_STEP_US;
    frames++;
    if (lastMask != null && key == lastMaskKey) return lastMask;
    Bitmap mask = null;
    try {
      if (segmenter == null) {
        SelfieSegmenterOptions options =
            new SelfieSegmenterOptions.Builder()
                .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
                .build();
        segmenter = Segmentation.getClient(options);
        retriever = new MediaMetadataRetriever();
        retriever.setDataSource(context, source);
      }
      long sourceUs = (startMs * 1000L) + Math.round(presentationTimeUs * speed);
      Bitmap frame = retriever.getFrameAtTime(sourceUs, MediaMetadataRetriever.OPTION_CLOSEST);
      if (frame != null) {
        mask = buildMask(frame);
        frame.recycle();
      }
    } catch (Exception e) {
      problem = e.getClass().getSimpleName() + ": " + e.getMessage();
    }
    if (mask == null) mask = blankOverlay();
    lastMask = mask;
    lastMaskKey = key;
    return mask;
  }

  /** Black everywhere except the person. */
  private Bitmap buildMask(Bitmap frame) throws Exception {
    float scale = Math.min(1f, (float) MAX_SIDE / Math.max(frame.getWidth(), frame.getHeight()));
    int w = Math.max(16, Math.round(frame.getWidth() * scale));
    int h = Math.max(16, Math.round(frame.getHeight() * scale));
    Bitmap small = Bitmap.createScaledBitmap(frame, w, h, true);

    SegmentationMask sm = Tasks.await(segmenter.process(InputImage.fromBitmap(small, 0)));
    small.recycle();
    int mw = sm.getWidth(), mh = sm.getHeight();
    ByteBuffer buf = sm.getBuffer();
    int[] alpha = new int[mw * mh];
    for (int i = 0; i < alpha.length; i++) {
      float conf = buf.getFloat();
      int a = (int) (Math.max(0f, Math.min(1f, (conf - 0.25f) / 0.5f)) * 255f);
      alpha[i] = (a << 24) | 0x00FFFFFF;
    }
    int lit = 0;
    for (int a : alpha) if ((a >>> 24) > 128) lit++;
    if (lit > mw * mh / 50) personFrames++;
    Bitmap person = Bitmap.createBitmap(mw, mh, Bitmap.Config.ARGB_8888);
    person.setPixels(alpha, 0, mw, 0, 0, mw, mh);

    Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(out);
    c.drawColor(Color.BLACK);
    Paint punch = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    punch.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    c.drawBitmap(person, null, new RectF(0, 0, w, h), punch);
    person.recycle();
    return out;
  }

  private Bitmap blankOverlay() {
    Bitmap out = Bitmap.createBitmap(Math.max(16, frameW / 2), Math.max(16, frameH / 2), Bitmap.Config.ARGB_8888);
    new Canvas(out).drawColor(Color.TRANSPARENT);
    return out;
  }

  /** Free the decoder and the model when the export ends. */
  public void release() {
    if (retriever != null) {
      try {
        retriever.release();
      } catch (Exception ignored) {
      }
      retriever = null;
    }
    if (segmenter != null) {
      try {
        segmenter.close();
      } catch (Exception ignored) {
      }
      segmenter = null;
    }
    lastMask = null;
    lastMaskKey = Long.MIN_VALUE;
  }
}
