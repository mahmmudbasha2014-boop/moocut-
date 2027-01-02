package com.mahmoud.videoeditor;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import java.io.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28, qualifiers="w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TrimBarTest {
 private static boolean touch(View v,int action,float x){long t=SystemClock.uptimeMillis();MotionEvent e=MotionEvent.obtain(t,t,action,x,40,0);boolean r=v.dispatchTouchEvent(e);e.recycle();return r;}
 @Test public void dragHandlesAndRender()throws Exception{
  TrimBar b=new TrimBar(RuntimeEnvironment.getApplication());
  final long[] got=new long[2];final int[] calls={0};final boolean[] fin={false};
  b.setListener((s,e,ms,f)->{got[0]=s;got[1]=e;calls[0]++;fin[0]=f;});
  b.setDuration(10000);b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));b.layout(0,0,1080,b.getMeasuredHeight());
  // same mapping the bar uses: the whole clip is fitted to the width, capped at 36 px per second
  float d3=3f,ppm=Math.min(400*d3/1000f,(1080-2*TrimBar.SIDE_INSET_DP*d3)/10000f),left=(1080-10000*ppm)/2f;
  java.util.function.LongFunction<Float> xOf=ms->left+ms*ppm;
  b.setPlayhead(0);
  // start handle sits just left of x(0); drag it to 2000ms
  float sx=xOf.apply(0L)-7*d3;
  Assert.assertTrue(touch(b,MotionEvent.ACTION_DOWN,sx));touch(b,MotionEvent.ACTION_MOVE,xOf.apply(2000L));touch(b,MotionEvent.ACTION_UP,xOf.apply(2000L));
  Assert.assertEquals(2000,got[0],30);Assert.assertEquals(10000,got[1]);Assert.assertTrue(fin[0]);
  // scrubbing: a touch puts the head under the finger, and a drag moves it by the drag distance from there.
  // The old expectation (a drag from the middle landing at 3000) was the defect: the head moved from wherever
  // it already was instead of from the finger.
  final long[] sc={-1};b.setScrubListener(m->sc[0]=m);
  touch(b,MotionEvent.ACTION_DOWN,xOf.apply(5000L));
  Assert.assertEquals("a touch must put the head under the finger",5000,sc[0],60);
  /* The time axis runs left to right, so a finger moving left must take the head to an earlier moment. This
     assertion used to expect the opposite (a leftward drag landing at 8000), which is the inverted sign that
     shipped: on the device a drag to the right sent the playhead to 0 (run 52281410930). Both directions are
     checked now, so a sign flip fails here instead of on a phone. */
  touch(b,MotionEvent.ACTION_MOVE,xOf.apply(5000L)-3000*ppm);touch(b,MotionEvent.ACTION_UP,xOf.apply(5000L)-3000*ppm);
  Assert.assertEquals("dragging 3000 ms left from 5000 lands at 2000",2000,sc[0],60);
  touch(b,MotionEvent.ACTION_DOWN,xOf.apply(5000L));touch(b,MotionEvent.ACTION_MOVE,xOf.apply(5000L)+3000*ppm);touch(b,MotionEvent.ACTION_UP,xOf.apply(5000L)+3000*ppm);
  Assert.assertEquals("dragging 3000 ms right from 5000 lands at 8000",8000,sc[0],60);
  Assert.assertEquals(2000,got[0],30);
  // end handle drag (playhead now 3000): grab the end handle at 10000 and pull it back to 7000
  touch(b,MotionEvent.ACTION_DOWN,xOf.apply(10000L)+7*d3);touch(b,MotionEvent.ACTION_MOVE,xOf.apply(7000L));touch(b,MotionEvent.ACTION_UP,xOf.apply(7000L));
  Assert.assertEquals(7000,got[1],40);
  b.setPlayhead(4000);
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  new File("/tmp/android-foundation/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/android-foundation/visual/trimbar.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 /** Five minutes is the length where a lane drawn by proportion can drift or vanish. */
 @Test public void laneBlockOnALongClip()throws Exception{
  TrimBar b=new TrimBar(RuntimeEnvironment.getApplication());
  final long[] moved={-1};b.setLaneMover((i,m)->moved[0]=m);
  long dur=300000;b.setDuration(dur);
  java.util.ArrayList<VideoLanes.Lane> ls=new java.util.ArrayList<>();
  ls.add(new VideoLanes.Lane("content://lane",120000,30000,0));
  b.setLanes(ls,dur);
  b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
  b.layout(0,0,1080,b.getMeasuredHeight());
  float d3=RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
  Assert.assertEquals((int)(145*d3),b.getHeight());
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  float ppm=Math.min(400*d3/1000f,(1080-2*TrimBar.SIDE_INSET_DP*d3)/dur),left=(1080-dur*ppm)/2f;
  float xa=left+120000*ppm,xb=left+150000*ppm;
  float oTop=(20*d3+40*d3+3*d3+16*d3+3*d3+18*d3+3*d3),y=oTop+8*d3;
  int inside=0,outside=0;
  for(int x=(int)xa+3;x<xb-3;x++){int p=bmp.getPixel(x,(int)y);if(p==0xff4c1d95)inside++;}
  for(int x=Math.max(0,(int)left+3);x<xa-6;x++){int p=bmp.getPixel(x,(int)y);if(p==0xff4c1d95)outside++;}
  System.out.println("LANEGEOM left="+left+" ppm="+ppm+" xa="+xa+" xb="+xb+" inside="+inside+" outside="+outside);
  Assert.assertTrue("block missing inside its span",inside>10);
  Assert.assertEquals("block leaked before its start",0,outside);
  // drag it right by 30 s
  long t=SystemClock.uptimeMillis();
  MotionEvent dn=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,xa+10,y,0);b.dispatchTouchEvent(dn);dn.recycle();
  MotionEvent mv=MotionEvent.obtain(t,t+10,MotionEvent.ACTION_MOVE,xa+10+30000*ppm,y,0);b.dispatchTouchEvent(mv);mv.recycle();
  MotionEvent up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,xa+10+30000*ppm,y,0);b.dispatchTouchEvent(up);up.recycle();
  Assert.assertEquals(150000,moved[0],600);
  new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/trimbar-lane-long.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
  // the clip must start and end exactly at the strip's edges, and the playhead must sit on the same scale
  Assert.assertEquals(TrimBar.SIDE_INSET_DP*d3,left,1f);
  Assert.assertEquals(1080-TrimBar.SIDE_INSET_DP*d3,left+dur*ppm,1f);
  java.lang.reflect.Method tk=TrimBar.class.getDeclaredMethod("tickMs");tk.setAccessible(true);
  Assert.assertEquals(30000L,tk.invoke(b));
  b.setDuration(20000);Assert.assertEquals(5000L,tk.invoke(b));
  b.setDuration(90000);Assert.assertEquals(15000L,tk.invoke(b));
  b.setDuration(120000);Assert.assertEquals(30000L,tk.invoke(b));
  b.setDuration(300000);Assert.assertEquals(30000L,tk.invoke(b));
  b.setDuration(900000);Assert.assertEquals(60000L,tk.invoke(b));
  // a shot with the playhead at the very start and the lane in place, back on the five minute clip
  b.setDuration(300000);
  java.util.ArrayList<VideoLanes.Lane> one=new java.util.ArrayList<>();
  one.add(new VideoLanes.Lane("content://lane",120000,30000,0));
  b.setLanes(one,300000);b.setPlayhead(0);
  b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
  b.layout(0,0,1080,b.getMeasuredHeight());
  Bitmap bmp2=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c2=new Canvas(bmp2);c2.drawColor(0xff0f172a);b.draw(c2);
  try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/trimbar-lane-long-head.png")){bmp2.compress(Bitmap.CompressFormat.PNG,100,f);}
  // the white playhead must be on the strip's left edge, not floating in the middle
  int whiteAtLeft=0;for(int yy=60;yy<b.getHeight()-6;yy++){if(bmp2.getPixel((int)left,yy)==0xffffffff)whiteAtLeft++;}
  Assert.assertTrue("playhead is not on the strip's left edge",whiteAtLeft>10);
 }
 /** The music block never leaves the clip: it stops at the start and at the end, and keeps its length. */
 @Test public void musicBlockStopsAtTheEdges()throws Exception{
  TrimBar b=new TrimBar(RuntimeEnvironment.getApplication());
  final long[] moved={-1};b.setAudioMover(m->moved[0]=m);
  long dur=60000;b.setDuration(dur);b.setAudio("music.m4a",20000,0);
  b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
  b.layout(0,0,1080,b.getMeasuredHeight());
  float d3=RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
  float ppm=Math.min(400*d3/1000f,(1080-2*TrimBar.SIDE_INSET_DP*d3)/dur),left=(1080-dur*ppm)/2f;
  float y=(20*d3+40*d3+3*d3+16*d3+3*d3)+9*d3;   // middle of the audio row
  long t=SystemClock.uptimeMillis();
  // drag far past the end: the block must stop with its tail on the last moment of the clip
  MotionEvent dn=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,left+10,y,0);b.dispatchTouchEvent(dn);dn.recycle();
  MotionEvent mv=MotionEvent.obtain(t,t+10,MotionEvent.ACTION_MOVE,left+10+50000*ppm,y,0);b.dispatchTouchEvent(mv);mv.recycle();
  MotionEvent up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,left+10+50000*ppm,y,0);b.dispatchTouchEvent(up);up.recycle();
  Assert.assertEquals(40000,moved[0],50);          // 60 s clip, 20 s block
  // and far before the start: it stops at zero
  t=SystemClock.uptimeMillis();
  dn=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,left+600*ppm,y,0);b.dispatchTouchEvent(dn);dn.recycle();
  mv=MotionEvent.obtain(t,t+10,MotionEvent.ACTION_MOVE,left+600*ppm-90000*ppm,y,0);b.dispatchTouchEvent(mv);mv.recycle();
  up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,left+600*ppm-90000*ppm,y,0);b.dispatchTouchEvent(up);up.recycle();
  System.out.println("MUSICDBG after second drag moved="+moved[0]+" start="+b.audioStartMs()+" left="+left+" ppm="+ppm+" y="+y);
  Assert.assertEquals(0,moved[0]);
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/trimbar-music-block.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 /** The selected badge must stay inside the screen even with the longest selection it can show. */
 @Test public void selectedBadgeStaysInsideTheScreen()throws Exception{
  TrimBar b=new TrimBar(RuntimeEnvironment.getApplication());
  long dur=3600000;b.setDuration(dur);b.setRange(0,dur-1000);b.setPlayhead(0);
  b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
  b.layout(0,0,1080,b.getMeasuredHeight());
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  float d3=RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
  int lightAtEdge=0;
  for(int x=1080-6;x<1080;x++)for(int y=(int)(1*d3);y<(int)(17*d3);y++){int p=bmp.getPixel(x,y);if(((p>>16)&0xff)>0xc0&&((p>>8)&0xff)>0xc0&&(p&0xff)>0xc0)lightAtEdge++;}
  Assert.assertEquals("badge text runs off the right edge",0,lightAtEdge);
  java.lang.reflect.Method ls=TrimBar.class.getDeclaredMethod("labelStep");ls.setAccessible(true);
  float ppm=Math.min(400*d3/1000f,(1080-2*TrimBar.SIDE_INSET_DP*d3)/dur);
  Assert.assertTrue("labels collide on a one hour clip",((Long)ls.invoke(b))*ppm>=30*d3);
  new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/trimbar-badge-long.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 /** The text block drags like the others and keeps its length inside the clip. */
 @Test public void textBlockDragsAndStopsAtTheEdges()throws Exception{
  TrimBar b=new TrimBar(RuntimeEnvironment.getApplication());
  final long[] moved={-1};b.setTitleMover(m->moved[0]=m);
  long dur=60000;b.setDuration(dur);b.setTitleSpan(10000,20000);
  b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
  b.layout(0,0,1080,b.getMeasuredHeight());
  float d3=RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
  float ppm=Math.min(400*d3/1000f,(1080-2*TrimBar.SIDE_INSET_DP*d3)/dur),left=(1080-dur*ppm)/2f;
  float y=(20*d3+40*d3+3*d3+16*d3+3*d3+18*d3+3*d3)+8*d3;   // inside the text row
  long t=SystemClock.uptimeMillis();
  MotionEvent dn=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,left+12000*ppm,y,0);b.dispatchTouchEvent(dn);dn.recycle();
  MotionEvent mv=MotionEvent.obtain(t,t+10,MotionEvent.ACTION_MOVE,left+12000*ppm+50000*ppm,y,0);b.dispatchTouchEvent(mv);mv.recycle();
  MotionEvent up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,left+12000*ppm+50000*ppm,y,0);b.dispatchTouchEvent(up);up.recycle();
  Assert.assertEquals(50000,moved[0],60);
  Assert.assertEquals(60000,b.titleEnd());
  // the title lives inside the selection, not the whole clip: a 10 s block in a 30 s selection stops at 20 s
  b.setRange(0,30000);b.setTitleSpan(10000,20000);
  t=SystemClock.uptimeMillis();
  dn=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,left+12000*ppm,y,0);b.dispatchTouchEvent(dn);dn.recycle();
  mv=MotionEvent.obtain(t,t+10,MotionEvent.ACTION_MOVE,left+12000*ppm+50000*ppm,y,0);b.dispatchTouchEvent(mv);mv.recycle();
  up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,left+12000*ppm+50000*ppm,y,0);b.dispatchTouchEvent(up);up.recycle();
  Assert.assertEquals("title block left the selection",20000,b.titleStart());
  Assert.assertEquals(30000,b.titleEnd());
  // the release point counts: a drop 3 s further than the last move must land there, not short
  b.setRange(0,30000);b.setTitleSpan(5000,10000);
  t=SystemClock.uptimeMillis();
  dn=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,left+6000*ppm,y,0);b.dispatchTouchEvent(dn);dn.recycle();
  mv=MotionEvent.obtain(t,t+10,MotionEvent.ACTION_MOVE,left+9000*ppm,y,0);b.dispatchTouchEvent(mv);mv.recycle();
  up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,left+12000*ppm,y,0);b.dispatchTouchEvent(up);up.recycle();
  Assert.assertEquals("drop point ignored",11000,b.titleStart(),60);
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/trimbar-text-block.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 /** Captions are blocks on the text lane, and they move by absolute position, not inside the selection. */
 @Test public void captionBlocksAreDrawnAndDragged()throws Exception{
  TrimBar b=new TrimBar(RuntimeEnvironment.getApplication());
  final int[] moved={-1};final long[] at={-1};b.setCueMover((i,q)->{moved[0]=i;at[0]=q;});
  long dur=20000;b.setDuration(dur);b.setCues(new long[][]{{0,2000},{6000,8000}},0);
  b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
  b.layout(0,0,1080,b.getMeasuredHeight());
  float d3=RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
  float ppm=Math.min(400*d3/1000f,(1080-2*TrimBar.SIDE_INSET_DP*d3)/dur),left=(1080-dur*ppm)/2f;
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  float y=(20*d3+40*d3+3*d3+16*d3+3*d3+18*d3+3*d3)+8*d3;
  /* The whole block, not a slice of it: the slice sat exactly where the word «كابشن» is drawn, so the count
     depended on how wide the strip happened to be. The block is what the test is about. */
  int hit=0;for(int x=(int)(left+150*ppm);x<(int)(left+1950*ppm);x++){if(bmp.getPixel(x,(int)y)==0xff8b5cf6)hit++;}
  int gap=0;for(int x=(int)(left+2600*ppm);x<(int)(left+5900*ppm);x++){if(bmp.getPixel(x,(int)y)==0xff8b5cf6)gap++;}
  Assert.assertTrue("first caption block missing",hit>20);
  Assert.assertEquals("caption blocks overlap the gap",0,gap);
  // drag the second caption 3 s to the right
  long t=SystemClock.uptimeMillis();
  MotionEvent dn=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,left+7000*ppm,y,0);b.dispatchTouchEvent(dn);dn.recycle();
  MotionEvent mv=MotionEvent.obtain(t,t+10,MotionEvent.ACTION_MOVE,left+10000*ppm,y,0);b.dispatchTouchEvent(mv);mv.recycle();
  MotionEvent up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,left+10000*ppm,y,0);b.dispatchTouchEvent(up);up.recycle();
  Assert.assertEquals(1,moved[0]);
  Assert.assertEquals(9000,at[0],80);
  new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/trimbar-captions.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 @Test public void homeHidesEditorUntilVideoLoaded(){
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  View e=a.findViewById(android.R.id.content).findViewWithTag("editor");Assert.assertNotNull(e);Assert.assertEquals(View.GONE,e.getVisibility());
 }
 @Test public void titleBarAndHolesRender()throws Exception{
  TrimBar b=new TrimBar(RuntimeEnvironment.getApplication());
  b.setDuration(32000);b.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));b.layout(0,0,1080,b.getMeasuredHeight());
  b.setRange(4000,28000);b.setPlayhead(8000);b.setTitleSpan(6000,14000);
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/trimbar-title.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
  Assert.assertTrue(b.getHeight()>0);
 }
}
