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

 @Test public void audioGainRampsBothEnds(){
  long total=1000,fade=100;
  Assert.assertEquals(0f,FadeAudio.gain(0,total,fade),0.001f);
  Assert.assertEquals(0.5f,FadeAudio.gain(50,total,fade),0.001f);
  Assert.assertEquals(1f,FadeAudio.gain(500,total,fade),0.001f);
  Assert.assertEquals(0.5f,FadeAudio.gain(950,total,fade),0.001f);
  Assert.assertEquals(0f,FadeAudio.gain(1000,total,fade),0.001f);
 }

 @Test public void eachEndFadesOnlyWhenAsked(){
  FadeAudio inOnly=new FadeAudio(1000,100,true,false);
  Assert.assertEquals(0f,inOnly.gainAt(0,1000,100),0.001f);
  Assert.assertEquals(1f,inOnly.gainAt(500,1000,100),0.001f);
  Assert.assertEquals(1f,inOnly.gainAt(950,1000,100),0.001f);
  FadeAudio outOnly=new FadeAudio(1000,100,false,true);
  Assert.assertEquals(1f,outOnly.gainAt(0,1000,100),0.001f);
  Assert.assertEquals(0.5f,outOnly.gainAt(950,1000,100),0.001f);
 }
}
