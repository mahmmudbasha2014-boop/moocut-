package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** A template is one tap that changes the frame and the colour — both must land on the preview. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class TemplateTouchesThePreviewTest {

  @Test public void aTemplatePutsItsFrameAndFilterOnThePreview() {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    a.showEditorForTest(0);
    a.video.setColorMatrix(null);
    a.applyTemplate(3);                      // «ريترو»: 1:1, filter 5
    ShadowLooper.idleMainLooper();
    assertEquals("the template's frame is not on the preview", 1f, a.video.canvasAspectForTest(), 0.02f);
    assertTrue("the template's filter is not on the preview", a.video.hasColorMatrixForTest());

    a.video.setColorMatrix(null);
    a.applyTemplate(4);                      // «نظيف»: no filter
    ShadowLooper.idleMainLooper();
    assertTrue("a template without a filter left colour on the preview", !a.video.hasColorMatrixForTest());
  }
}
