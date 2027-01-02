package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * The preview takes the project's frame and speed, so what a person sees is what the export writes: a 16:9
 * project shows a 16:9 canvas, a 90° rotation turns it, and 2× plays at 2×.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class PreviewMatchesExportTest {

  @Test public void thePreviewTakesTheChosenFrame() {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    a.showEditorForTest(0);
    a.setFrameShapeForTest(3, 0, 0);            // 16:9, no rotation
    ShadowLooper.idleMainLooper();
    assertEquals("the canvas is not 16:9", 16f / 9f, a.video.canvasAspectForTest(), 0.02f);

    a.setFrameShapeForTest(1, 1, 0);            // 9:16, turned 90°
    ShadowLooper.idleMainLooper();
    assertEquals("the canvas is not 9:16", 9f / 16f, a.video.canvasAspectForTest(), 0.02f);
    assertEquals("the canvas is not turned", 90, a.video.canvasDegreesForTest());
  }

  @Test public void thePreviewPlaysAtTheProjectSpeed() {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    a.showEditorForTest(0);
    assertEquals("the preview does not start at 1x", 1f, a.video.speed(), 0.001f);
    a.setSpeedForTest(3);                       // 2×
    ShadowLooper.idleMainLooper();
    assertEquals("2× in the panel is not 2× in the preview", 2f, a.video.speed(), 0.001f);
    a.setSpeedForTest(0);                       // 0.5×
    ShadowLooper.idleMainLooper();
    assertEquals("0.5× in the panel is not 0.5× in the preview", 0.5f, a.video.speed(), 0.001f);
  }
}
