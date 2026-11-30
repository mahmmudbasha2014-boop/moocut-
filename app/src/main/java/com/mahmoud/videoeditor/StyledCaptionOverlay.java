package com.mahmoud.videoeditor;

import android.graphics.Bitmap;
import android.graphics.Typeface;
import androidx.media3.common.util.Size;
import androidx.media3.effect.BitmapOverlay;
import androidx.media3.effect.OverlaySettings;
import java.util.List;

/** Export overlay for styled captions: same renderer as the on-screen preview, with optional fade or pop animation. */
@androidx.media3.common.util.UnstableApi
public final class StyledCaptionOverlay extends BitmapOverlay {
  private final List<CaptionOverlay.Cue> cues;
  private final Typeface font;
  private final CaptionStyles.Preset preset;
  private int width = 680, height = 220;
  private long lastKey = Long.MIN_VALUE;
  private Bitmap bitmap;

  public StyledCaptionOverlay(List<CaptionOverlay.Cue> cues, Typeface font, CaptionStyles.Preset preset) {
    this.cues = cues; this.font = font; this.preset = preset;
  }

  @Override public void configure(Size size) {
    width = Math.max(160, (int) (size.getWidth() * 0.92));
    height = Math.max(100, (int) (size.getHeight() * 0.35));
    lastKey = Long.MIN_VALUE;
    super.configure(size);
  }

  private int active(long ms) {
    for (int i = 0; i < cues.size(); i++) if (ms >= cues.get(i).startMs && ms < cues.get(i).endMs) return i;
    return -1;
  }

  @Override public OverlaySettings getOverlaySettings(long timeUs) {
    float a = preset.anchor;
    OverlaySettings.Builder b = new OverlaySettings.Builder().setBackgroundFrameAnchor(0, a).setOverlayFrameAnchor(0, a > 0 ? 1 : (a < 0 ? -1 : 0));
    int i = active(timeUs / 1000);
    if (i >= 0 && preset.anim != 0) {
      float t = Math.min(1f, (timeUs / 1000 - cues.get(i).startMs) / 250f);
      if (preset.anim == 1) b.setAlphaScale(t);
      else { float s = 0.8f + 0.2f * (1f - (1f - t) * (1f - t)); b.setScale(s, s); }
    }
    return b.build();
  }

  @Override public Bitmap getBitmap(long timeUs) {
    long ms = timeUs / 1000;
    int i = active(ms);
    int w = -1;
    if (i >= 0 && preset.hi != 0) w = CaptionStyles.activeWord(cues.get(i).text, ms, cues.get(i).startMs, cues.get(i).endMs);
    long key = i * 1000L + w + 1;
    if (key == lastKey && bitmap != null) return bitmap;
    lastKey = key;
    bitmap = CaptionStyles.render(i < 0 ? "" : cues.get(i).text, w, width, height, preset, font);
    return bitmap;
  }
}
