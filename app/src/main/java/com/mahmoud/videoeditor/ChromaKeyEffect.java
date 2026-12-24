package com.mahmoud.videoeditor;

import android.content.Context;
import android.opengl.GLES20;
import androidx.media3.common.VideoFrameProcessingException;
import androidx.media3.common.util.Size;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.effect.BaseGlShaderProgram;
import androidx.media3.effect.GlEffect;
import androidx.media3.effect.GlShaderProgram;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Removes one background colour from the picture: every pixel close to the key colour turns black,
 * the rest is untouched. Runs on the GPU inside the export, so the file itself is changed.
 */
@UnstableApi
public final class ChromaKeyEffect implements GlEffect {
  private final float[] key;
  private final float tolerance;

  /** @param key rgb in 0..1 @param tolerance 0..1, bigger removes more shades of the key colour */
  public ChromaKeyEffect(float[] key, float tolerance) {
    this.key = key.clone();
    this.tolerance = Math.max(0.02f, Math.min(1f, tolerance));
  }

  @Override
  public GlShaderProgram toGlShaderProgram(Context context, boolean useHdr) {
    return new Program(key, new FixedTolerance(tolerance));
  }

  /** How wide the removal is at a given moment: one number for the slider, the keys for an animation.
   *  The shader reads it per frame, so the file gets the strength that belongs to that moment. */
  interface Tolerance {
    float at(long presentationTimeUs);
  }

  static final class FixedTolerance implements Tolerance {
    private final float v;
    FixedTolerance(float v) { this.v = v; }
    @Override public float at(long presentationTimeUs) { return v; }
  }

  static final class Program extends BaseGlShaderProgram {
    private static final String VERTEX =
        "attribute vec4 aFramePosition;\n"
            + "attribute vec2 aTexCoord;\n"
            + "varying vec2 vTexCoord;\n"
            + "void main() {\n"
            + "  gl_Position = aFramePosition;\n"
            + "  vTexCoord = aTexCoord;\n"
            + "}\n";
    private static final String FRAGMENT =
        "precision mediump float;\n"
            + "uniform sampler2D uTexSampler;\n"
            + "uniform vec3 uKey;\n"
            + "uniform float uTolerance;\n"
            + "varying vec2 vTexCoord;\n"
            + "void main() {\n"
            + "  vec4 c = texture2D(uTexSampler, vTexCoord);\n"
            + "  float d = distance(c.rgb, uKey);\n"
            + "  float keep = step(uTolerance, d);\n"
            + "  gl_FragColor = vec4(c.rgb * keep, 1.0);\n"
            + "}\n";

    private final float[] key;
    private final Tolerance tolerance;
    private final FloatBuffer quad;
    private int program;
    private int aFramePosition;
    private int aTexCoord;
    private int uTexSampler;
    private int uKey;
    private int uTolerance;

    Program(float[] key, Tolerance tolerance) {
      super(false, 1);
      this.key = key;
      this.tolerance = tolerance;
      float[] verts = {
        -1f, -1f, 0f, 0f,
        1f, -1f, 1f, 0f,
        -1f, 1f, 0f, 1f,
        1f, 1f, 1f, 1f
      };
      quad = ByteBuffer.allocateDirect(verts.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
      quad.put(verts).position(0);
    }

    @Override
    public Size configure(int inputWidth, int inputHeight) throws VideoFrameProcessingException {
      if (program == 0) {
        program = link(VERTEX, FRAGMENT);
        aFramePosition = GLES20.glGetAttribLocation(program, "aFramePosition");
        aTexCoord = GLES20.glGetAttribLocation(program, "aTexCoord");
        uTexSampler = GLES20.glGetUniformLocation(program, "uTexSampler");
        uKey = GLES20.glGetUniformLocation(program, "uKey");
        uTolerance = GLES20.glGetUniformLocation(program, "uTolerance");
      }
      return new Size(inputWidth, inputHeight);
    }

    private static int shader(int type, String source) throws VideoFrameProcessingException {
      int id = GLES20.glCreateShader(type);
      GLES20.glShaderSource(id, source);
      GLES20.glCompileShader(id);
      int[] ok = new int[1];
      GLES20.glGetShaderiv(id, GLES20.GL_COMPILE_STATUS, ok, 0);
      if (ok[0] == 0) {
        String log = GLES20.glGetShaderInfoLog(id);
        GLES20.glDeleteShader(id);
        throw new VideoFrameProcessingException("background removal shader failed: " + log);
      }
      return id;
    }

    private static int link(String vertex, String fragment) throws VideoFrameProcessingException {
      int v = shader(GLES20.GL_VERTEX_SHADER, vertex);
      int f = shader(GLES20.GL_FRAGMENT_SHADER, fragment);
      int p = GLES20.glCreateProgram();
      GLES20.glAttachShader(p, v);
      GLES20.glAttachShader(p, f);
      GLES20.glLinkProgram(p);
      int[] ok = new int[1];
      GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0);
      GLES20.glDeleteShader(v);
      GLES20.glDeleteShader(f);
      if (ok[0] == 0) {
        String log = GLES20.glGetProgramInfoLog(p);
        GLES20.glDeleteProgram(p);
        throw new VideoFrameProcessingException("background removal program failed: " + log);
      }
      return p;
    }

    private int framesDrawn = 0;

    @Override
    public void drawFrame(int inputTexId, long presentationTimeUs) throws VideoFrameProcessingException {
      // TEMPORARY, to find out what time the shader is handed: the strength keys did not move the file.
      // TEMPORARY: sampled at the start, the middle and the end, so a time that advances and then stops
      // cannot look like a time that never moved.
      if (framesDrawn < 2 || framesDrawn % 25 == 0) android.util.Log.i("MOOCUTKEYS", "chroma drawFrame frame=" + framesDrawn + " t=" + presentationTimeUs + " tol=" + tolerance.at(presentationTimeUs));
      framesDrawn++;
      GLES20.glUseProgram(program);
      GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
      GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, inputTexId);
      {
        GLES20.glUniform1i(uTexSampler, 0);
        GLES20.glUniform3f(uKey, key[0], key[1], key[2]);
        GLES20.glUniform1f(uTolerance, tolerance.at(presentationTimeUs));
        quad.position(0);
        GLES20.glVertexAttribPointer(aFramePosition, 2, GLES20.GL_FLOAT, false, 16, quad);
        GLES20.glEnableVertexAttribArray(aFramePosition);
        quad.position(2);
        GLES20.glVertexAttribPointer(aTexCoord, 2, GLES20.GL_FLOAT, false, 16, quad);
        GLES20.glEnableVertexAttribArray(aTexCoord);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
      }
    }

    @Override
    public void release() throws VideoFrameProcessingException {
      super.release();
      if (program != 0) {
        GLES20.glDeleteProgram(program);
        program = 0;
      }
    }
  }
}
