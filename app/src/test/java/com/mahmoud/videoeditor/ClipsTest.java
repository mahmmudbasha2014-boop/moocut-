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

 /** Every clip is a range of its own file; the project is their sum, in the order on screen. */
 @Test public void projectIsAListOfClipsNotOneFile(){
  Clips.Clip a=new Clips.Clip(android.net.Uri.parse("file:///a.mp4"),4000,"a");
  Clips.Clip b=new Clips.Clip(android.net.Uri.parse("file:///b.mp4"),3000,"b");
  b.inMs=500;b.outMs=2500;
  Assert.assertEquals(4000,a.lengthMs());
  Assert.assertEquals(2000,b.lengthMs());
  Assert.assertEquals(6000,Clips.total(java.util.Arrays.asList(a,b)));
  java.util.Collections.reverse(java.util.Arrays.asList(a,b));
  Assert.assertEquals(6000,Clips.total(java.util.Arrays.asList(b,a)));
 }
 /** A clip's captions move to wherever that clip lands in the exported file, and skip deleted middles. */
 @Test public void captionsMoveToTheirPlaceInTheExportedFile(){
  Clips.Clip a=new Clips.Clip(android.net.Uri.parse("file:///a.mp4"),4000,"a");
  Clips.Clip b=new Clips.Clip(android.net.Uri.parse("file:///b.mp4"),3000,"b");
  b.inMs=500;b.outMs=2500;
  java.util.List<Clips.Clip> clips=java.util.Arrays.asList(a,b);
  java.util.ArrayList<long[]> cues=new java.util.ArrayList<>();
  cues.add(new long[]{0,1000});
  java.util.List<long[]> w=Clips.exportCueWindows(clips,1,500,cues);
  Assert.assertEquals(1,w.size());
  Assert.assertEquals("the first clip is 4 s long, so the cue starts at 4 s in the exported file",4000,w.get(0)[0]);
  Assert.assertEquals(5000,w.get(0)[1]);
  Assert.assertEquals(0,w.get(0)[2]);
  // deleting a middle part of the caption clip splits the cue in two, each part where it plays.
  b.holes.add(new long[]{1200,1600});
  cues.clear();cues.add(new long[]{0,2000});
  w=Clips.exportCueWindows(clips,1,500,cues);
  Assert.assertEquals(2,w.size());
  Assert.assertEquals(4000,w.get(0)[0]);Assert.assertEquals(4700,w.get(0)[1]);
  Assert.assertEquals(4700,w.get(1)[0]);Assert.assertEquals(5600,w.get(1)[1]);
  // a cue that belongs to the other clip is not touched by the second clip's cut.
  w=Clips.exportCueWindows(clips,0,0,cues);
  Assert.assertEquals(1,w.size());Assert.assertEquals(0,w.get(0)[0]);Assert.assertEquals(2000,w.get(0)[1]);
 }

 /** At 2x the exported file is half as long, so a caption must move to half its time too. */
 @Test public void captionsFollowTheSpeedChange(){
  Clips.Clip a=new Clips.Clip(android.net.Uri.parse("file:///a.mp4"),4000,"a");
  Clips.Clip b=new Clips.Clip(android.net.Uri.parse("file:///b.mp4"),3000,"b");
  java.util.List<Clips.Clip> clips=java.util.Arrays.asList(a,b);
  java.util.ArrayList<long[]> cues=new java.util.ArrayList<>();
  cues.add(new long[]{2000,3000});
  java.util.List<long[]> w=Clips.exportCueWindows(clips,1,0,cues,2f);
  Assert.assertEquals(1,w.size());
  Assert.assertEquals("4 s of first clip at 2x = 2 s, then 1 s into the second clip",3000,w.get(0)[0]);
  Assert.assertEquals(3500,w.get(0)[1]);
  // half speed stretches everything instead of squeezing it
  w=Clips.exportCueWindows(clips,1,0,cues,0.5f);
  Assert.assertEquals(1,w.size());
  Assert.assertEquals("4 s at half speed = 8 s, then the cue 2 s into the second clip = 4 s more",12000,w.get(0)[0]);
  Assert.assertEquals(14000,w.get(0)[1]);
 }

 @Test public void segmentsFollowSplitsHolesAndOrder(){
  java.util.ArrayList<Long> splits=new java.util.ArrayList<>(java.util.Arrays.asList(10000L,18000L));
  java.util.ArrayList<long[]> holes=new java.util.ArrayList<>();holes.add(new long[]{13000,15000});
  java.util.ArrayList<Long> order=new java.util.ArrayList<>(java.util.Arrays.asList(18000L,4000L,10000L));
  List<long[]> l=Clips.segments(4000,24000,splits,holes,order);
  Assert.assertEquals(4,l.size());
  Assert.assertEquals(18000,l.get(0)[0]);Assert.assertEquals(24000,l.get(0)[1]);
  Assert.assertEquals(4000,l.get(1)[0]);Assert.assertEquals(10000,l.get(1)[1]);
  Assert.assertEquals(10000,l.get(2)[0]);Assert.assertEquals(13000,l.get(2)[1]);
  Assert.assertEquals(15000,l.get(3)[0]);Assert.assertEquals(18000,l.get(3)[1]);
 }
 /** Each piece of the project carries the volume of the clip it came from. */
 @Test public void piecesCarryTheirClipsVolume(){
  Clips.Clip a=new Clips.Clip(android.net.Uri.parse("file:///a.mp4"),4000,"a");
  Assert.assertEquals("a new clip is full volume",2,a.vol);
  a.vol=0;
  Assert.assertEquals("the old two-argument piece stays at full volume",2,new Clips.Seg(android.net.Uri.parse("file:///a.mp4"),0,1000).vol);
  Assert.assertEquals("a piece carries its clip volume",0,new Clips.Seg(android.net.Uri.parse("file:///a.mp4"),0,1000,a.vol).vol);
 }

 /** A clip with its own volume is saved with the project, even when it is the only clip. */
 @Test public void clipVolumeIsSavedWithTheProject(){
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  a.clips.clear();
  a.clips.add(new Clips.Clip(android.net.Uri.parse("file:///x.mp4"),8000,"a"));
  Assert.assertEquals(2,a.clipVolumeOf(0));
  Assert.assertFalse("full volume everywhere needs no saved clip list",a.anyClipVolume());
  a.setClipVolume(1);
  Assert.assertEquals(1,a.clipVolumeOf(0));
  Assert.assertTrue("a clip with its own volume must force the clip list to be saved",a.anyClipVolume());
  Assert.assertTrue("the saved clip list must hold the volume",a.clipsJson().contains("\"vol\":1"));
  a.setClipVolume(2);
  Assert.assertFalse("back to full volume",a.anyClipVolume());
 }
}
