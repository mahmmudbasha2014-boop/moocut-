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
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/**
 * Person cutout for export. Every mask is computed on the phone before the export starts, so a
 * failure shows up as a message instead of a silently unchanged video. The overlay is black with
 * the person left visible.
 */
@UnstableApi
public final class CutoutOverlay extends BitmapOverlay {
  private static final int STEP_MS = 125; // eight masks a second
  private static final int MASK_WIDTH = 192;

  private final ArrayList<Bitmap> masks;
  private final long stepMs;
  private int frameW = 320, frameH = 240;
  private int lastIndex = -1;
  private Bitmap lastOverlay;

  /** Masks found for a clip, in clip order. */
  public final int maskCount;
  /** How many of those masks had a person in them. */
  public final int personCount;

  private CutoutOverlay(ArrayList<Bitmap> masks, long stepMs, int personCount) {
    this.masks = masks;
    this.stepMs = stepMs;
    this.maskCount = masks.size();
    this.personCount = personCount;
  }

  /** Segments the clip on the phone. Throws with a message the user can read when it cannot. */
  public static CutoutOverlay build(Context context, Uri source, long startMs, long endMs)
      throws Exception {
    ArrayList<Bitmap> masks = new ArrayList<>();
    Segmenter segmenter =
        Segmentation.getClient(
            new SelfieSegmenterOptions.Builder()
                .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
                .build());
    MediaMetadataRetriever retriever = new MediaMetadataRetriever();
    int person = 0;
    try {
      retriever.setDataSource(context, source);
      for (long t = Math.max(0, startMs); t < endMs; t += STEP_MS) {
        Bitmap frame = retriever.getFrameAtTime(t * 1000L, MediaMetadataRetriever.OPTION_CLOSEST);
        if (frame == null) break;
        int w = Math.min(MASK_WIDTH, Math.max(16, frame.getWidth()));
        int h = Math.max(12, Math.round(w * (float) frame.getHeight() / frame.getWidth()));
        Bitmap small = Bitmap.createScaledBitmap(frame, w, h, true);
        frame.recycle();
        SegmentationMask mask =
            Tasks.await(segmenter.process(InputImage.fromBitmap(small, 0)), 30, TimeUnit.SECONDS);
        small.recycle();
        int mw = mask.getWidth(), mh = mask.getHeight();
        ByteBuffer buffer = mask.getBuffer();
        byte[] alpha = new byte[mw * mh];
        int lit = 0;
        for (int i = 0; i < alpha.length; i++) {
          float confidence = buffer.getFloat();
          int value = Math.round(Math.max(0f, Math.min(1f, (confidence - 0.25f) / 0.5f)) * 255f);
          alpha[i] = (byte) value;
          if (value > 128) lit++;
        }
        if (lit > mw * mh / 50) person++;
        Bitmap bitmap = Bitmap.createBitmap(mw, mh, Bitmap.Config.ALPHA_8);
        bitmap.copyPixelsFromBuffer(ByteBuffer.wrap(alpha));
        masks.add(bitmap);
      }
    } finally {
      try {
        segmenter.close();
      } catch (Exception ignored) {
      }
      try {
        retriever.release();
      } catch (Exception ignored) {
      }
    }
    if (masks.isEmpty()) throw new Exception("مقدرتش أقرا فريمات الفيديو");
    if (person == 0) throw new Exception("مفيش شخص واضح في الفيديو ده");
    return new CutoutOverlay(masks, STEP_MS, person);
  }

  @Override
  public void configure(Size size) {
    frameW = Math.max(16, size.getWidth());
    frameH = Math.max(16, size.getHeight());
    super.configure(size);
  }

  @Override
  public Bitmap getBitmap(long presentationTimeUs) {
    if (masks.isEmpty()) return null;
    int index = (int) (presentationTimeUs / 1000L / stepMs);
    index = Math.max(0, Math.min(masks.size() - 1, index));
    if (lastOverlay == null || index != lastIndex) {
      lastOverlay = compose(masks.get(index));
      lastIndex = index;
    }
    return lastOverlay;
  }

  /** Black everywhere except the person. */
  private Bitmap compose(Bitmap mask) {
    Bitmap out = Bitmap.createBitmap(frameW, frameH, Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(out);
    canvas.drawColor(Color.BLACK);
    Paint punch = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    punch.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    canvas.drawBitmap(mask, null, new RectF(0, 0, frameW, frameH), punch);
    return out;
  }
}
