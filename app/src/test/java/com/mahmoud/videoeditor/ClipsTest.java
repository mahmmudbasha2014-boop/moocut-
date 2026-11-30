package com.mahmoud.videoeditor;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.util.List;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28, qualifiers="w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ClipsTest {
 @Test public void splitDeleteMove(){
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  a.showEditorForTest(0);a.holes.clear();try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("source");f.setAccessible(true);f.set(a,android.net.Uri.parse("file:///x.mp4"));}catch(Exception e){throw new RuntimeException(e);}a.bar.setDuration(32000);a.bar.setRange(4000,24000);
  Assert.assertEquals(1,a.clipList().size());
  a.lastHeadMs=10000;a.splitHere();
  a.lastHeadMs=18000;a.splitHere();
  List<long[]> l=a.clipList();
  Assert.assertEquals(3,l.size());
  Assert.assertEquals(4000,l.get(0)[0]);Assert.assertEquals(10000,l.get(0)[1]);Assert.assertEquals(18000,l.get(2)[0]);Assert.assertEquals(24000,l.get(2)[1]);
  Assert.assertFalse(a.reordered());
  a.lastHeadMs=20000;a.moveClip(-1); // last clip moves before the middle one
  l=a.clipList();
  Assert.assertEquals(18000,l.get(1)[0]);Assert.assertEquals(10000,l.get(2)[0]);
  Assert.assertTrue(a.reordered());
  a.lastHeadMs=5000;a.deleteSegment(); // delete first clip
  l=a.clipList();
  Assert.assertEquals(2,l.size());Assert.assertEquals(18000,l.get(0)[0]);Assert.assertEquals(10000,l.get(1)[0]);
 }
}
