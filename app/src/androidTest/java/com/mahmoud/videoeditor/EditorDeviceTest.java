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
   try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand("screencap -p /sdcard/Download/home.png"))){while(in.read()>=0){}}
   Thread.sleep(1000);
  }
 }

 private static android.view.View findDesc(android.view.View v,String d){
  if(d.contentEquals(v.getContentDescription()==null?"":v.getContentDescription()))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findDesc(g.getChildAt(i),d);if(r!=null)return r;}}
  return null;
 }
 private static android.view.View findType(android.view.View v,Class<?> k){
  if(k.isInstance(v))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findType(g.getChildAt(i),k);if(r!=null)return r;}}
  return null;
 }
 /** Walks the redesigned screens on the device and proves the bottom tool bar is fully on screen. */
 @Test public void uiRedesignScreens() throws Exception {
  final File in=stage("h264_aac.mp4");
  try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){
   Thread.sleep(2000);
   shot("ui_home.png");
   s.onActivity((MainActivity a)->{a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);s.onActivity((MainActivity a)->{exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor screen did not appear after picking a video",exp[0]);
   Thread.sleep(3000);shot("ui_editor.png");
   // layout proof: the tool bar sits fully on screen, below the timeline, not on top of it
   final int[] m={-1,-1,-1,-1,-1};
   s.onActivity((MainActivity a)->{
    android.view.View decor=a.getWindow().getDecorView();
    android.view.View trim=findType(decor,TrimBar.class);
    android.view.View cut=findDesc(decor,"قص");
    int[] loc=new int[2];int[] loc2=new int[2];
    if(trim!=null)trim.getLocationOnScreen(loc);
    if(cut!=null)cut.getLocationOnScreen(loc2);
    m[0]=loc[1]+(trim==null?0:trim.getHeight());
    m[1]=loc2[1];m[2]=loc2[1]+(cut==null?0:cut.getHeight());
    m[3]=a.getResources().getDisplayMetrics().heightPixels;
    m[4]=trim==null?0:trim.getHeight();
   });
   Assert.assertTrue("timeline bar not laid out",m[4]>0);
   Assert.assertTrue("timeline ("+m[0]+") overlaps the tool bar ("+m[1]+")",m[0]<=m[1]);
   Assert.assertTrue("tool bar runs off screen: bottom "+m[2]+" > screen "+m[3],m[2]<=m[3]);
   // each tool panel, opened by a real click on the real bottom-bar icon
   String[][] panels={{"كابشن","ui_captions.png"},{"فلتر","ui_filters.png"},{"نص","ui_text.png"},{"ماسك","ui_mask.png"}};
   for(String[] p:panels){
    final String d=p[0];
    s.onActivity((MainActivity a)->{android.view.View b=findDesc(a.getWindow().getDecorView(),d);Assert.assertNotNull("tool icon "+d,b);b.performClick();});
    Thread.sleep(1200);shot(p[1]);
   }
  }
 }
 private void shot(String name) throws Exception {
  try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand("screencap -p /sdcard/Download/"+name))){while(in.read()>=0){}}
  Thread.sleep(700);
 }
 private static android.view.View findText(android.view.View v,String t){
  if(v instanceof android.widget.TextView&&((android.widget.TextView)v).getText().toString().contains(t))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findText(g.getChildAt(i),t);if(r!=null)return r;}}
  return null;
 }
 /** Drives the real screens: deliver a picked video, wait for the editor, press the export button, wait for the save button. */
 @Test public void uiOpenAndExportThroughScreens() throws Exception {
  File in=stage("h264_aac.mp4");
  try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){
   Thread.sleep(1500);
   s.onActivity((MainActivity a)->{a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);s.onActivity((MainActivity a)->{exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor screen did not appear after picking a video",exp[0]);
   Thread.sleep(2500);shot("ui_editor.png");
   s.onActivity((MainActivity a)->{android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean saved=false;
   for(int i=0;i<180&&!saved;i++){Thread.sleep(500);final boolean[] vis={false};s.onActivity((MainActivity a)->{android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");vis[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});saved=vis[0];}
   shot("ui_after_export.png");
   Assert.assertTrue("export did not finish (save button never appeared)",saved);
  }
 }
}
