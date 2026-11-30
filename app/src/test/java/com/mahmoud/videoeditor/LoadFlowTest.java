package com.mahmoud.videoeditor;

import android.graphics.*;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.view.View;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowMediaMetadataRetriever;
import org.robolectric.shadows.util.DataSource;
import java.io.FileOutputStream;

/** Exercises the real load() path with a shadowed retriever. Host only: no real decoding. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28, qualifiers="w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LoadFlowTest {
 @Test public void importShowsEditorFrameAndThumbnails()throws Exception{
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  Uri uri=Uri.parse("content://media/external/video/1");
  DataSource ds=DataSource.toDataSource(a,uri);
  ShadowMediaMetadataRetriever.addMetadata(ds,MediaMetadataRetriever.METADATA_KEY_DURATION,"32000");
  ShadowMediaMetadataRetriever.addMetadata(ds,MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH,"1280");
  ShadowMediaMetadataRetriever.addMetadata(ds,MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT,"720");
  for(long us=0;us<=32000000L;us+=100000L){Bitmap b=Bitmap.createBitmap(160,90,Bitmap.Config.ARGB_8888);b.eraseColor(Color.rgb((int)(us/150000),120,200));ShadowMediaMetadataRetriever.addFrame(ds,us,b);}
  a.load(uri,null,null);long w0=System.currentTimeMillis()+5000;while(System.currentTimeMillis()<w0&&a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility()!=View.VISIBLE){Thread.sleep(50);org.robolectric.shadows.ShadowLooper.idleMainLooper();}
  Assert.assertEquals(View.VISIBLE,a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility());
  Assert.assertEquals(View.VISIBLE,a.videoFrame.getVisibility());
  Assert.assertTrue(a.metadata.getText().toString().contains("1280"));
  Assert.assertFalse(a.status.getText().toString().contains("مش قادر"));
  long end=System.currentTimeMillis()+5000;
  while(System.currentTimeMillis()<end&&a.thumb.getDrawable()==null){Thread.sleep(50);org.robolectric.shadows.ShadowLooper.idleMainLooper();}
  Assert.assertNotNull("preview frame never appeared",a.thumb.getDrawable());
  View v=a.getWindow().getDecorView();v.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2400,View.MeasureSpec.EXACTLY));v.layout(0,0,1080,2400);
  Bitmap out=Bitmap.createBitmap(1080,2400,Bitmap.Config.ARGB_8888);v.draw(new Canvas(out));new java.io.File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/loadflow.png")){out.compress(Bitmap.CompressFormat.PNG,100,f);}
 }

 @Test public void unreadableVideoKeepsHomeAndShowsError()throws Exception{
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  a.load(Uri.parse("content://media/external/video/404"),null,null);
  long end=System.currentTimeMillis()+5000;while(System.currentTimeMillis()<end&&a.status.getText().toString().contains("جاري")){Thread.sleep(50);org.robolectric.shadows.ShadowLooper.idleMainLooper();}
  Assert.assertEquals(View.GONE,a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility());
  Assert.assertFalse(a.status.getText().toString().contains("جاري"));
 }
 @Test public void staleLoadIsIgnored()throws Exception{
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  Uri good=Uri.parse("content://media/external/video/7");DataSource ds=DataSource.toDataSource(a,good);
  ShadowMediaMetadataRetriever.addMetadata(ds,MediaMetadataRetriever.METADATA_KEY_DURATION,"5000");
  a.load(Uri.parse("content://media/external/video/404"),null,null);a.load(good,null,null);
  long end=System.currentTimeMillis()+5000;while(System.currentTimeMillis()<end&&a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility()!=View.VISIBLE){Thread.sleep(50);org.robolectric.shadows.ShadowLooper.idleMainLooper();}
  Assert.assertEquals(View.VISIBLE,a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility());
 }
}
