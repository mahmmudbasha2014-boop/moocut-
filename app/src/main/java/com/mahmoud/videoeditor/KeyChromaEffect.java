package com.mahmoud.videoeditor;

import android.content.Context;
import androidx.media3.effect.GlEffect;
import androidx.media3.effect.GlShaderProgram;
import java.util.List;

/**
 * The colour removal with a strength that changes over time: the same shader as {@link ChromaKeyEffect},
 * reading its tolerance from keyframes for every frame the exporter asks for. The preview's still frame
 * reads the same keys through the same arithmetic, so the moment on the playhead and the moment in the
 * file cannot disagree.
 */
@androidx.media3.common.util.UnstableApi
public final class KeyChromaEffect implements GlEffect {
  private final float[] key;
  private final List<Keyframes.Key> toleranceKeys;

  public KeyChromaEffect(float[] key, List<Keyframes.Key> toleranceKeys) {
    this.key = key.clone();
    this.toleranceKeys = toleranceKeys;
  }

  @Override
  public GlShaderProgram toGlShaderProgram(Context context, boolean useHdr) {
    return new ChromaKeyEffect.Program(key, timeUs ->
        Math.max(0.02f, Math.min(1f, Keyframes.valueAt(toleranceKeys, timeUs / 1000L, Keyframes.Ease.IN_OUT))));
  }
}
