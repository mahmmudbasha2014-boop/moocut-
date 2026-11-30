package com.mahmoud.videoeditor;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import androidx.media3.common.MediaItem;
import androidx.media3.transformer.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.*;
import java.util.concurrent.*;
import org.junit.*;
import org.junit.runner.RunWith;

/** Runs on a real Android runtime (CI emulator). Uses bundled fixtures only. */
@RunWith(AndroidJUnit4.class)
public class EditorDeviceTest {
 private File stage(String name) throws IOException {
  Context test=InstrumentationRegistry.getInstrumentation().getContext();
  Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  File out=new File(app.getCacheDir(),name);
  try(InputStream in=test.getAssets().open(name);OutputStream o=new FileOutputStream(out)){byte[] b=new byte[65536];int n;while((n=in.read(b))>0)o.write(b,0,n);}
  return out;
 }
 /** Real trim + export through media3 Transformer, same library the app uses. */
 @Test public void trimExportProducesShorterFile() throws Exception {
  Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  File in=stage("h264_aac.mp4");File out=new File(app.getCacheDir(),"trim_out.mp4");out.delete();
  MediaItem item=new MediaItem.Builder().setUri(Uri.fromFile(in)).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(1000).setEndPositionMs(3000).build()).build();
  CountDownLatch done=new CountDownLatch(1);final Exception[] err=new Exception[1];
  new Handler(Looper.getMainLooper()).post(()->{
   Transformer t=new Transformer.Builder(app).addListener(new Transformer.Listener(){
    @Override public void onCompleted(Composition c,ExportResult r){done.countDown();}
    @Override public void onError(Composition c,ExportResult r,ExportException e){err[0]=e;done.countDown();}
   }).build();
   t.start(new EditedMediaItem.Builder(item).build(),out.getAbsolutePath());
  });
  Assert.assertTrue("export timed out",done.await(120,TimeUnit.SECONDS));
  Assert.assertNull("export error "+err[0],err[0]);
  MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
  long d=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
  Assert.assertEquals("trimmed duration",2000,d,400);
 }
 /** Launches the real MainActivity and saves a real screenshot (pulled by CI). */
 @Test public void mainActivityLaunchesAndScreenshot() throws Exception {
  try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){
   Thread.sleep(2500);
   final boolean[] ok={false};
   s.onActivity((MainActivity a)->{ok[0]=!a.isFinishing();});
   Assert.assertTrue(ok[0]);
   Bitmap bm=InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
   Assert.assertNotNull(bm);
   Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
   File dir=app.getExternalFilesDir(null);File f=new File(dir,"home.png");
   try(OutputStream o=new FileOutputStream(f)){bm.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
 }
}
