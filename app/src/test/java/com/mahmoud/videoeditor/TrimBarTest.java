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
  float ppm=36*3/1000f,cx=540; // playhead at 0 ms is at center; x(ms)=cx+ms*ppm
  b.setPlayhead(0);
  // start handle sits just left of x(0); drag it to 2000ms
  Assert.assertTrue(touch(b,MotionEvent.ACTION_DOWN,cx-20));touch(b,MotionEvent.ACTION_MOVE,cx+2000*ppm);touch(b,MotionEvent.ACTION_UP,cx+2000*ppm);
  Assert.assertEquals(2000,got[0],30);Assert.assertEquals(10000,got[1]);Assert.assertTrue(fin[0]);
  // scrubbing: drag on the strip middle moves the playhead, handles untouched
  final long[] sc={-1};b.setScrubListener(m->sc[0]=m);
  touch(b,MotionEvent.ACTION_DOWN,cx+5000*ppm);touch(b,MotionEvent.ACTION_MOVE,cx+5000*ppm-3000*ppm);touch(b,MotionEvent.ACTION_UP,cx+2000*ppm);
  Assert.assertEquals(3000,sc[0],40);Assert.assertEquals(2000,got[0],30);
  // end handle drag (playhead now 3000): end at x=cx+(10000-3000)*ppm; drag to 7000ms absolute
  float ex=cx+7000*ppm;touch(b,MotionEvent.ACTION_DOWN,cx+7000*ppm+20);touch(b,MotionEvent.ACTION_MOVE,cx+(7000-3000)*ppm);touch(b,MotionEvent.ACTION_UP,cx+(7000-3000)*ppm);
  Assert.assertEquals(7000,got[1],40);
  b.setPlayhead(4000);
  Bitmap bmp=Bitmap.createBitmap(1080,b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bmp);c.drawColor(0xff0f172a);b.draw(c);
  new File("/tmp/android-foundation/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/android-foundation/visual/trimbar.png")){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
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
