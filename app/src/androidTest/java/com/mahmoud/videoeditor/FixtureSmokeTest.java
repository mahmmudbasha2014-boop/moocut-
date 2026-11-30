package com.mahmoud.videoeditor;

import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.io.*;
import org.junit.*;
import org.junit.runner.RunWith;

/**
 * Staged-media smoke test: copies bundled fixtures into the app cache and checks that this device's
 * MediaMetadataRetriever can read duration, size and decode a frame. It does NOT use the system file
 * picker, content:// import, VideoView playback, or export. Written to run on a real or virtual device;
 * compiled only so far, never run.
 */
@RunWith(AndroidJUnit4.class)
public class FixtureSmokeTest {
 private File stage(String name) throws IOException {
  Context test=InstrumentationRegistry.getInstrumentation().getContext();
  Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  File out=new File(app.getCacheDir(),name);
  try(InputStream in=test.getAssets().open(name);OutputStream o=new FileOutputStream(out)){byte[] b=new byte[65536];int n;while((n=in.read(b))>0)o.write(b,0,n);}
  return out;
 }
 private void check(String name,long expectMs,int w,int h) throws Exception {
  File f=stage(name);Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  MediaMetadataRetriever r=new MediaMetadataRetriever();
  try{r.setDataSource(app,Uri.fromFile(f));
   long d=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
   Assert.assertEquals(expectMs,d,300);
   Assert.assertEquals(w,Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)));
   Assert.assertEquals(h,Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)));
   Assert.assertNotNull("frame decode failed for "+name,r.getFrameAtTime(500_000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC));
  }finally{r.release();}
 }
 @Test public void h264Aac() throws Exception{check("h264_aac.mp4",4000,1280,720);}
 @Test public void portraitNoAudio() throws Exception{check("portrait_noaudio.mp4",3000,720,1280);}
 @Test public void oddDimensions() throws Exception{check("odd_dims.mp4",2000,642,362);}
}
