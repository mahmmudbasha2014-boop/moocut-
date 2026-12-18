package com.mahmoud.videoeditor;

import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.BaseAudioProcessor;
import java.nio.ByteBuffer;

/**
 * Ramps the clip's own sound up over the first {@code fadeMs} and down over the last {@code fadeMs}
 * of the exported part, so a fade that the preview draws also exists in the file.
 *
 * <p>The gain is computed from the sample position in the output, not from the buffer boundaries,
 * so it holds whichever way the decoder chops the stream into buffers.
 */
final class FadeAudio extends BaseAudioProcessor {
  private final long totalMs;
  private final long fadeMs;
  private long frame;
  private long fadeFrames;
  private long totalFrames;

  private final boolean fadeIn, fadeOut;

  FadeAudio(long totalMs, long fadeMs) {
    this(totalMs, fadeMs, true, true);
  }

  FadeAudio(long totalMs, long fadeMs, boolean fadeIn, boolean fadeOut) {
    this.totalMs = Math.max(0, totalMs);
    this.fadeMs = Math.max(0, fadeMs);
    this.fadeIn = fadeIn;
    this.fadeOut = fadeOut;
  }

  /** 0..1 gain for one frame, honouring which ends this instance fades. */
  float gainAt(long index, long total, long fade) {
    if (fade <= 0 || total <= 0) return 1f;
    if (index < fade) return fadeIn ? index / (float) fade : 1f;
    long tail = total - index;
    if (tail < fade) return fadeOut ? Math.max(0f, tail / (float) fade) : 1f;
    return 1f;
  }

  /** 0..1 gain for a frame at {@code index} of a clip of {@code total} frames with a {@code fade} ramp. */
  static float gain(long index, long total, long fade) {
    if (fade <= 0 || total <= 0) return 1f;
    if (index < fade) return index / (float) fade;
    long tail = total - index;
    if (tail < fade) return Math.max(0f, tail / (float) fade);
    return 1f;
  }

  @Override
  protected AudioFormat onConfigure(AudioFormat inputAudioFormat) {
    fadeFrames = Math.round(fadeMs * inputAudioFormat.sampleRate / 1000.0);
    totalFrames = Math.round(totalMs * inputAudioFormat.sampleRate / 1000.0);
    frame = 0;
    return inputAudioFormat;
  }

  @Override
  public boolean isActive() {
    return fadeMs > 0 && totalMs > 0 && (fadeIn || fadeOut);
  }

  @Override
  public void queueInput(ByteBuffer input) {
    int channels = inputAudioFormat.channelCount;
    int frames = input.remaining() / (2 * channels);
    ByteBuffer out = replaceOutputBuffer(input.remaining());
    for (int i = 0; i < frames; i++) {
      float g = gainAt(frame + i, totalFrames, fadeFrames);
      for (int ch = 0; ch < channels; ch++) {
        short s = input.getShort();
        int v = Math.round(s * g);
        out.putShort((short) Math.max(-32768, Math.min(32767, v)));
      }
    }
    out.flip();
    frame += frames;
  }

  @Override
  protected void onFlush() {
    frame = 0;
  }

  @Override
  protected void onReset() {
    frame = 0;
  }
}
