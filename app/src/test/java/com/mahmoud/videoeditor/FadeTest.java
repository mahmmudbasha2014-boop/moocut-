package com.mahmoud.videoeditor;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
public class FadeTest {
 @Test public void alphaShape(){
  long[] b={0L,10000000L};
  Assert.assertEquals(1f,FadeOverlay.alpha(0,b,500000L),0.001f);
  Assert.assertEquals(0.5f,FadeOverlay.alpha(250000L,b,500000L),0.001f);
  Assert.assertEquals(0f,FadeOverlay.alpha(5000000L,b,500000L),0.001f);
  Assert.assertEquals(1f,FadeOverlay.alpha(10000000L,b,500000L),0.001f);
  Assert.assertEquals(0.8f,FadeOverlay.alpha(9900000L,b,500000L),0.001f);
 }
}
