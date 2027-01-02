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
 /** Every test starts with no saved projects. The app process is shared between tests, and a project
  *  saved by one test was restored into the next one's editor: an export was refused with "check the
  *  time" in a test that never touched the trim, because the trim came from the previous test. */
 @org.junit.Before public void clearSavedProjects() {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  File d=new File(ctx.getFilesDir(),"projects");
  File[] all=d.listFiles();
  if(all!=null)for(File f:all)f.delete();
 }
 /** A video that was pushed to the device by name, found through MediaStore: on API 33 the app cannot open
  *  /sdcard/Download directly (measured as EACCES in run 51742583777), but it can read video media. */
 private static Uri mediaByName(android.content.Context c,String displayName){
  try(android.database.Cursor cur=c.getContentResolver().query(
      android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
      new String[]{android.provider.MediaStore.Video.Media._ID},
      android.provider.MediaStore.Video.Media.DISPLAY_NAME+"=?",new String[]{displayName},null)){
   if(cur!=null&&cur.moveToFirst())return android.content.ContentUris.withAppendedId(
     android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,cur.getLong(0));
  }catch(Exception ignored){}
  return null;
 }

 /** قاعدة محمود من أول يوم: أرقام لاتينية في كل حاجة. الجهاز عربي-هندي افتراضيًا، وكان
  *  في الشاشة الواحدة «٠:٠١» و«٤٫٠٠٠» جنب «1080p» و«1280×720». التست ده بيقرا النص الظاهر
  *  على الشاشة نفسها (مش الكود) ويفشل لو لقى أي رقم عربي-هندي أو فاصلة عشرية عربية. */
 @Test public void everyNumberOnScreenIsLatin() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   final MainActivity[] act={null};
   onMain(()->{MainActivity a=current(MainActivity.class);act[0]=a;});
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->act[0].onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in))));
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{exp[0]=findText(act[0].getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   final java.util.List<String> bad=new java.util.ArrayList<>();
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->scanArabicDigits(act[0].getWindow().getDecorView(),bad));
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View b=findDesc(act[0].getWindow().getDecorView(),"قص");if(b!=null)b.performClick();});
   Thread.sleep(1500);
   shot("ui_latin_digits.png");
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->scanArabicDigits(act[0].getWindow().getDecorView(),bad));
   final String[] bubble={""};
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->bubble[0]=act[0].bar.bubbleText());
   if(hasArabicDigits(bubble[0]))bad.add("شريحة التايم لاين: "+bubble[0]);
   Assert.assertTrue("أرقام عربية-هندية ظاهرة على الشاشة: "+bad,bad.isEmpty());
  }
 }

 private static boolean hasArabicDigits(String t){
  if(t==null)return false;
  for(int i=0;i<t.length();i++){char c=t.charAt(i);if((c>='\u0660'&&c<='\u0669')||(c>='\u06F0'&&c<='\u06F9')||c=='\u066B'||c=='\u066C')return true;}
  return false;
 }

 private static void scanArabicDigits(android.view.View v,java.util.List<String> bad){
  if(v==null)return;
  if(v instanceof android.widget.TextView){CharSequence cs=((android.widget.TextView)v).getText();if(cs!=null&&hasArabicDigits(cs.toString()))bad.add(cs.toString());}
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)scanArabicDigits(g.getChildAt(i),bad);}
 }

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
  Assert.assertEquals("trimmed duration is the trim\u2019s own length",2000,d,400);
 }
 /** Launches the real MainActivity and saves a real screenshot (pulled by CI). */
 @Test public void mainActivityLaunchesAndScreenshot() throws Exception {
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2500);
   final boolean[] ok={false};
   onMain(()->{MainActivity a=current(MainActivity.class);ok[0]=!a.isFinishing();});
   Assert.assertTrue(ok[0]);
   try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand("screencap -p /sdcard/Download/home.png"))){while(in.read()>=0){}}
   Thread.sleep(1000);
  }
 }

 /** Panel header shows the tool name and the tick closes the panel. */
 @Test public void panelConfirmTickClosesPanel() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(1500);
   openTool(s,"ماسك");
   Thread.sleep(700);
   onMain(()->{MainActivity a=current(MainActivity.class);Assert.assertNotNull("title shows tool name",findShownText(a.getWindow().getDecorView(),"ماسك"));Assert.assertNotNull("mask options shown",findShownText(a.getWindow().getDecorView(),"شكل الماسك"));});
   shot("ui_panel_tick.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findDesc(a.getWindow().getDecorView(),"تأكيد");Assert.assertNotNull("tick",b);b.performClick();});
   Thread.sleep(700);
   onMain(()->{MainActivity a=current(MainActivity.class);Assert.assertNull("panel closed",findShownText(a.getWindow().getDecorView(),"شكل الماسك"));Assert.assertNotNull("tool bar still there",findDesc(a.getWindow().getDecorView(),"قص"));});
   shot("ui_panel_closed.png");
  }
 }

 /** The circle mask must leave the corners black in the exported file. */
 @Test public void maskFeatherReachesExportedFile() throws Exception {
  // Circle mask with soft edges: the boundary must fade through many intermediate pixels instead of one hard step.
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"feather.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   openTool(s,"ماسك");
   Thread.sleep(900);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setMaskShapeForTest(1);});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);Assert.assertNotNull("feather label",findShownText(a.getWindow().getDecorView(),"نعومة الحواف: 30٪"));a.applyMaskFeather(60);});
   Thread.sleep(900);shot("ui_mask_feather.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   if(!ready){final String[] st={""};onMain(()->{MainActivity a=current(MainActivity.class);st[0]=a.statusText();});Assert.fail("export did not finish (app said: "+st[0]+")");}
   final String[] st={""};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sv=findText(a.getWindow().getDecorView(),"حجم الملف");st[0]=sv==null?"":((android.widget.TextView)sv).getText().toString();});
   Assert.assertTrue("status must show the real file size: "+st[0],st[0].contains("مدة الملف الناتج")&&(st[0].contains(" MB")||st[0].contains(" KB")));
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   Bitmap b=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("no frame in the feathered export",b);
   int w=b.getWidth(),h=b.getHeight();
   double centre=luma(b,w/2,h/2);
   double corner=luma(b,2,2);
   Assert.assertTrue("centre is black ("+centre+"), the mask ate the picture",centre>40);
   Assert.assertTrue("corner is not black ("+corner+")",corner<20);
   double lo=centre*0.15,hi=centre*0.85;
   int mid=0;
   for(int x=0;x<w;x++){double l=luma(b,x,h/2);if(l>lo&&l<hi)mid++;}
   b.recycle();
   android.util.Log.i("MOOCUTMEASURE","mask feather: corner="+corner+" centre="+centre+" fade px="+mid);
   Assert.assertTrue("the mask made no difference: corner "+corner+" and centre "+centre,centre>corner*3+20);
   Assert.assertTrue("edge is still a hard step: only "+mid+" gradual pixels across the boundary",mid>=8);
  }
 }
 /** Moves the playhead the way the app reads it: the bar alone is not enough, MainActivity keeps its own
  *  lastHeadMs and every key and every preview reads that. */
 private static void setHead(ActivityScenario<MainActivity> s,final long ms){
  onMain(()->{MainActivity a=current(MainActivity.class);a.bar.setPlayhead(ms);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,ms);}catch(Exception e){throw new RuntimeException(e);}a.refreshMask();});
 }
 /** The width of the picture visible through the mask on the middle row of a frame. */
 private static int visibleWidth(Bitmap b){
  int y=b.getHeight()/2,n=0;
  for(int x=0;x<b.getWidth();x++)if(luma(b,x,y)>25)n++;
  return n;
 }
 /** A mask key must change the file, not only the panel: the shape is set to its smallest at the first key
  *  and its biggest at the second, so the picture seen through it must be narrow early in the export and
  *  wide later. The corners stay black in both frames, which is what says the mask is still on. */
 @Test public void maskSizeKeysReachExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"maskkeys.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   openTool(s,"ماسك");
   Thread.sleep(900);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setMaskShapeForTest(1);});
   Thread.sleep(600);
   setHead(s,500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.applyMaskFeather(0);a.applyMaskScale(30);a.addMaskKey();});
   Thread.sleep(500);
   final String[] first={""};onMain(()->{MainActivity a=current(MainActivity.class);first[0]=a.statusText();});
   Assert.assertTrue("the first mask key was not stored (app said: "+first[0]+")",first[0].contains("مفتاح ماسك"));
   onMain(()->{MainActivity a=current(MainActivity.class);a.applyMaskScale(150);});
   setHead(s,3000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.addMaskKey();});
   Thread.sleep(500);
   final String[] second={""};onMain(()->{MainActivity a=current(MainActivity.class);second[0]=a.statusText();});
   Assert.assertTrue("the second mask key was not stored (app said: "+second[0]+")",second[0].contains("مفتاح ماسك")&&second[0].contains("2"));
   shot("ui_mask_keys.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   Bitmap early=r.getFrameAtTime(800000,MediaMetadataRetriever.OPTION_CLOSEST);
   Bitmap late=r.getFrameAtTime(3200000,MediaMetadataRetriever.OPTION_CLOSEST);r.release();
   Assert.assertNotNull("no early frame in the masked export",early);
   Assert.assertNotNull("no late frame in the masked export",late);
   int w=early.getWidth(),h=early.getHeight();
   double earlyCorner=(luma(early,2,2)+luma(early,w-3,2)+luma(early,2,h-3)+luma(early,w-3,h-3))/4.0;
   double lateCorner=(luma(late,2,2)+luma(late,w-3,2)+luma(late,2,h-3)+luma(late,w-3,h-3))/4.0;
   int small=visibleWidth(early),big=visibleWidth(late);
   early.recycle();late.recycle();
   Assert.assertTrue("the mask is not on at 0.8s (corner "+earlyCorner+")",earlyCorner<20);
   Assert.assertTrue("the mask is not on at 3.2s (corner "+lateCorner+")",lateCorner<20);
   Assert.assertTrue("nothing is visible through the small shape ("+small+" px): the measurement found no picture",small>0);
   android.util.Log.i("MOOCUTMEASURE","mask size keys: visible px 0.8s="+small+" 3.2s="+big+" corners="+earlyCorner+"/"+lateCorner);
   Assert.assertTrue("the shape shows no picture at all ("+small+" px): a dark frame passes the corner checks",small>20);
   Assert.assertTrue("the mask keys did not change the file: "+small+" px visible at 0.8s and "+big+" px at 3.2s",big>=small*2);
  }
 }
 /** A key the person set must still be there after the project is saved and opened again. The test runs
  *  the app's own snap(), its own save to disk and its own restore, because a test that filled the panel's
  *  lists itself would stay green while the file lost them. */
 @Test public void keysSurviveSaveAndRestore() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   openTool(s,"نص");
   onMain(()->{MainActivity a=current(MainActivity.class);a.setTitleForTest("عنوان","0","");});
   Thread.sleep(400);
   setHead(s,500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setTitlePlaceForTest(0);a.setTitleSizeForTest(1);a.addTitleKey();});
   Thread.sleep(400);
   setHead(s,3000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setTitlePlaceForTest(2);a.setTitleSizeForTest(2);a.addTitleKey();});
   Thread.sleep(400);
   openTool(s,"ماسك");
   Thread.sleep(700);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setMaskShapeForTest(1);a.applyMaskScale(60);});
   setHead(s,1000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.addMaskKey();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.saveProject();});
   Thread.sleep(900);
   final ProjectStore.Project[] saved={null};
   onMain(()->{MainActivity a=current(MainActivity.class);java.util.ArrayList<ProjectStore.Project> all=ProjectStore.list(a);saved[0]=all.isEmpty()?null:all.get(0);});
   Assert.assertNotNull("nothing was written to disk",saved[0]);
   Assert.assertEquals("the title's place keys did not reach the file: \""+saved[0].titlePlaceKeys+"\"",2,saved[0].titlePlaceKeys.split(";").length);
   Assert.assertEquals("the title's size keys did not reach the file: \""+saved[0].titleScaleKeys+"\"",2,saved[0].titleScaleKeys.split(";").length);
   Assert.assertEquals("the mask's keys did not reach the file: \""+saved[0].maskFeatherKeys+"\"",1,saved[0].maskFeatherKeys.split(";").length);
   onMain(()->{MainActivity a=current(MainActivity.class);a.applyRestore(saved[0]);});
   Thread.sleep(600);
   final int[] back={-1,-1};
   onMain(()->{MainActivity a=current(MainActivity.class);back[0]=a.titleKeys.size();back[1]=a.maskFeatherKeys.size();});
   Assert.assertEquals("the title keys did not come back",2,back[0]);
   Assert.assertEquals("the mask keys did not come back",1,back[1]);
   final String[] label={""};onMain(()->{MainActivity a=current(MainActivity.class);label[0]=a.statusText();});
   Assert.assertTrue("the app did not say it opened the project (said: "+label[0]+")",label[0].contains("فتحت المشروع"));
  }
 }
 /** The same cycle for the controls that were also lost on save: the background removal and the audio
  *  choices. Set them, save through the app, read the file, restore through the app, read the controls the
  *  export reads. A control that comes back different is a silent change in what the export does. */
 @Test public void panelStateSurvivesSaveAndRestore() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setBackgroundForTest(true,2,70);a.setAudioChoiceForTest(0,2);});
   Thread.sleep(400);
   onMain(()->{MainActivity a=current(MainActivity.class);a.saveProject();});
   Thread.sleep(900);
   final ProjectStore.Project[] saved={null};
   onMain(()->{MainActivity a=current(MainActivity.class);java.util.ArrayList<ProjectStore.Project> all=ProjectStore.list(a);saved[0]=all.isEmpty()?null:all.get(0);});
   Assert.assertNotNull("nothing was written to disk",saved[0]);
   Assert.assertTrue("the background removal did not reach the file",saved[0].bgOn&&saved[0].bgColorPos==2&&saved[0].bgTolPct==70);
   Assert.assertTrue("the audio choices did not reach the file",saved[0].musicVolPos==0&&saved[0].fadePos==2);
   // put the controls back to their defaults, so what comes back can only come from the file
   onMain(()->{MainActivity a=current(MainActivity.class);a.setBackgroundForTest(false,0,35);a.setAudioChoiceForTest(1,0);});
   Thread.sleep(400);
   final String[] cleared={""};onMain(()->{MainActivity a=current(MainActivity.class);cleared[0]=a.backgroundForTest();});
   Assert.assertEquals("the test could not clear the controls, so the restore proves nothing","false,0,35,false",cleared[0]);
   onMain(()->{MainActivity a=current(MainActivity.class);a.applyRestore(saved[0]);});
   Thread.sleep(600);
   final String[] back={""};final String[] audio={""};
   onMain(()->{MainActivity a=current(MainActivity.class);back[0]=a.backgroundForTest();audio[0]=a.audioChoiceForTest();});
   Assert.assertEquals("the background removal came back different: "+back[0],"true,2,70,false",back[0]);
   Assert.assertEquals("the audio choices came back different: "+audio[0],"0,2",audio[0]);
  }
 }
 /** The soft edge must follow its keys too: hard at the first key, very soft at the second. Measured where
  *  the mask's edge actually is - walking in from the black at the left of the middle row until the picture
  *  reaches full brightness - on a clip whose background is one flat colour, so the pixels counted are the
  *  fade and not the content of the video. */
 @Test public void maskFeatherKeysReachExportedFile() throws Exception {
  final File in=stage("green_bg.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"maskfeatherkeys.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setMaskShapeForTest(1);});
   Thread.sleep(500);
   setHead(s,500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.applyMaskScale(100);a.applyMaskFeather(0);a.addMaskKey();});
   Thread.sleep(400);
   onMain(()->{MainActivity a=current(MainActivity.class);a.applyMaskFeather(90);});
   setHead(s,2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.addMaskKey();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   Bitmap early=r.getFrameAtTime(700000,MediaMetadataRetriever.OPTION_CLOSEST);
   Bitmap late=r.getFrameAtTime(2500000,MediaMetadataRetriever.OPTION_CLOSEST);
   if(early==null)early=r.getFrameAtTime(700000,MediaMetadataRetriever.OPTION_CLOSEST);
   if(late==null)late=r.getFrameAtTime(2500000,MediaMetadataRetriever.OPTION_CLOSEST);
   r.release();
   Assert.assertNotNull("no early frame in the export",early);
   Assert.assertNotNull("no late frame in the export",late);
   int hard=edgeFade(early),soft=edgeFade(late);
   early.recycle();late.recycle();
   // Measured on the exported file itself: 18 px of fade at the first key's moment, 230 px at the second.
   Assert.assertTrue("the hard edge is already soft ("+hard+" px), so the keys prove nothing",hard<=40);
   android.util.Log.i("MOOCUTMEASURE","mask feather keys: fade px 0.7s="+hard+" 2.5s="+soft);
   Assert.assertTrue("the soft edge did not follow its key: "+hard+" px of fade at 0.7s and "+soft+" px at 2.5s",soft>=150&&soft>=hard*4);
  }
 }
 /** The width of the fade at the mask's left edge: from the last black pixel walking right, how many pixels
  *  it takes to reach the full brightness of the picture inside the shape. */
 private static int edgeFade(Bitmap b){
  int y=b.getHeight()/2,w=b.getWidth();
  int peak=0;
  for(int x=0;x<w;x++)peak=Math.max(peak,(int)luma(b,x,y));
  if(peak<=0)return 0;
  double full=peak*0.85;
  int x=0;
  while(x<w&&luma(b,x,y)<=12)x++;
  int start=x;
  while(x<w&&luma(b,x,y)<full)x++;
  return x-start;
 }
 /** How many pixels across the middle row are neither the picture nor the black: the width of the fade. */
 private static int fadeWidth(Bitmap b){
  int y=b.getHeight()/2,w=b.getWidth();
  double centre=luma(b,w/2,y);
  double lo=centre*0.15,hi=centre*0.85;
  int n=0;
  for(int x=0;x<w;x++){double l=luma(b,x,y);if(l>lo&&l<hi)n++;}
  return n;
 }
 /** The colour removal must be visible in the preview, and what the preview shows must be what the file
  *  gets - in more than the easiest case. Three cases on the same clip at the same moment: the key colour
  *  the background really is, a key colour that is not in the picture at all, and a tolerance so wide it
  *  takes the object too. Each case asserts what the picture must look like (so a hardcoded colour or a
  *  hardcoded threshold fails), then that the preview and the file agree: as a share of black, and as the
  *  average brightness difference between the two frames once they are the same size. */
 @Test public void colourKeyPreviewMatchesTheFile() throws Exception {
  final File in=stage("green_bg.mp4");
  final String[] names={"green key, tolerance 35","white key, tolerance 35","green key, tolerance 95"};
  final int[][] settings={{0,35},{2,35},{0,95}};
  final double[][] limits={{0.80,1.0},{0.0,0.05},{0.97,1.0}};
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   for(int c=0;c<3;c++){
    final int col=settings[c][0],tol=settings[c][1];
    onMain(()->{MainActivity a=current(MainActivity.class);a.setBackgroundForTest(true,col,tol);});
    setHead(s,1000);
    onMain(()->{MainActivity a=current(MainActivity.class);a.showStillForTest(1000);});
    Thread.sleep(1500);
    final Bitmap[] shot={null};onMain(()->{MainActivity a=current(MainActivity.class);shot[0]=a.previewBitmapForTest();});
    Assert.assertNotNull("the preview has no still frame in case "+names[c],shot[0]);
    final Bitmap previewBmp=shot[0].copy(Bitmap.Config.ARGB_8888,false);
    final int pw=previewBmp.getWidth(),ph=previewBmp.getHeight();
    double preview=blackShare(previewBmp);
    final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"chroma"+c+".mp4");out.delete();
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
    Thread.sleep(600);
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
    boolean ready=false;
    for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
    assertExportFinished(s,ready);
    onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
    long deadline=System.currentTimeMillis()+25000;
    while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
    Thread.sleep(1200);
    Assert.assertTrue("saved file is empty in case "+names[c],out.length()>2000);
    MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
    Bitmap f=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST);
    if(f==null)f=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST);
    r.release();
    Assert.assertNotNull("no frame in the exported file in case "+names[c],f);
    double file=blackShare(f);
    Bitmap same=Bitmap.createScaledBitmap(f,pw,ph,true);
    f.recycle();
    double diff=meanLumaDiff(same,previewBmp,pw,ph);
    same.recycle();previewBmp.recycle();
    Assert.assertTrue("case "+names[c]+": the file is "+file+" black, expected between "+limits[c][0]+" and "+limits[c][1]+" - the panel's numbers did not reach the file",file>=limits[c][0]&&file<=limits[c][1]);
    Assert.assertTrue("case "+names[c]+": the preview and the file disagree: "+preview+" black in the preview, "+file+" in the file",Math.abs(preview-file)<=0.08);
    android.util.Log.i("MOOCUTMEASURE","chroma case "+c+" ("+names[c]+"): preview_black="+preview+" file_black="+file+" mean_diff="+diff);
    Assert.assertTrue("case "+names[c]+": the preview and the file differ by "+diff+" levels on average",diff<=28);
   }
  }
 }
 /** The average distance in brightness between two frames of the same size: what a difference on an edge
  *  or in a colour shows up as, which a share of black cannot see. */
 private static double meanLumaDiff(Bitmap a,Bitmap b,int w,int h){
  double sum=0;int n=0;
  for(int y=0;y<h;y+=2)for(int x=0;x<w;x+=2){sum+=Math.abs(luma(a,x,y)-luma(b,x,y));n++;}
  return n==0?0:sum/n;
 }
 /** How much of a frame is black: the share the colour removal took out. */
 private static double blackShare(Bitmap b){
  int w=b.getWidth(),h=b.getHeight(),n=0;
  for(int y=0;y<h;y+=2)for(int x=0;x<w;x+=2){if(luma(b,x,y)<12)n++;}
  return n/(double)((h+1)/2*((w+1)/2));
 }
 /** The removal's strength must follow its keys in the file: weak at the first key, so the object stays,
  *  and so wide at the second that the object goes too. Measured as the share of the frame that is not
  *  black - the picture that survived - at two moments of the same exported file. */
 @Test public void colourToleranceKeysReachExportedFile() throws Exception {
  final File in=stage("green_bg.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"chromaKeys.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setBackgroundForTest(true,0,2);});
   setHead(s,500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.addChromaKey();});
   Thread.sleep(400);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setBackgroundForTest(true,0,95);});
   setHead(s,2500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.addChromaKey();});
   Thread.sleep(500);
   final String[] said={""};onMain(()->{MainActivity a=current(MainActivity.class);said[0]=a.statusText();});
   Assert.assertTrue("the second strength key was not stored (app said: "+said[0]+")",said[0].contains("مفتاح إزالة")&&said[0].contains("2"));
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   // The frame at the moment named, not the nearest keyframe: a keyframe read put a 1.5 s picture where
   // the test claimed 2.8 s and made a working feature look broken.
   Bitmap early=r.getFrameAtTime(700000,MediaMetadataRetriever.OPTION_CLOSEST);
   Bitmap late=r.getFrameAtTime(2800000,MediaMetadataRetriever.OPTION_CLOSEST);
   r.release();
   Assert.assertNotNull("no early frame in the export",early);
   Assert.assertNotNull("no late frame in the export",late);
   double keptEarly=1-blackShare(early),keptLate=1-blackShare(late);
   early.recycle();late.recycle();
   Assert.assertTrue("the object is gone at the weak key too ("+keptEarly+" of the frame survived), so the keys prove nothing",keptEarly>=0.06);
   android.util.Log.i("MOOCUTMEASURE","chroma strength keys: survived 0.7s="+keptEarly+" 2.8s="+keptLate);
   Assert.assertTrue("the strength did not follow its keys: "+keptEarly+" of the frame survived at 0.7s and "+keptLate+" at 2.8s",keptLate<=0.02);
  }
 }
 /** The resolution on the export sheet must be the resolution of the file. The option for 1080p has been
  *  in the sheet while nothing checked that the file came out 1080p, so a user could pick it and get the
  *  same 720p file with a different label. Each of the three is exported and measured on the frame. */
 @Test public void exportWritesTheResolutionTheSheetSays() throws Exception {
  final File in=stage("h264_aac.mp4");
  final int[] heights={480,720,1080};
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   for(int res=0;res<3;res++){
    final int r=res;
    final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"res"+r+".mp4");out.delete();
    onMain(()->{MainActivity a=current(MainActivity.class);a.setExportForTest(r,0,0);});
    final long started=System.currentTimeMillis();
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
    Thread.sleep(600);
    onMain(()->{MainActivity a=current(MainActivity.class);findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص").performClick();});
    boolean ready=false;
    for(int i=0;i<200&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
    assertExportFinished(s,ready);
    final long exportMs=System.currentTimeMillis()-started;
    onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
    long deadline=System.currentTimeMillis()+30000;
    while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
    Thread.sleep(1200);
    Assert.assertTrue("the "+heights[r]+"p export wrote no file",out.length()>2000);
    MediaMetadataRetriever m=new MediaMetadataRetriever();m.setDataSource(out.getAbsolutePath());
    Bitmap f=m.getFrameAtTime(500000,MediaMetadataRetriever.OPTION_CLOSEST);
    if(f==null)f=m.getFrameAtTime(0);
    String dur=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
    m.release();
    Assert.assertNotNull("no frame in the "+heights[r]+"p export",f);
    int w=f.getWidth(),h=f.getHeight();
    f.recycle();
    android.util.Log.i("MOOCUTMEASURE","export res="+heights[r]+"p file="+w+"x"+h+" dur="+dur+" exportMs="+exportMs+" factor="+String.format(java.util.Locale.US,"%.2f",exportMs/4000.0)+"x realtime (4 s clip, so the fixed overhead is inside it)");
    Assert.assertEquals("the sheet said "+heights[r]+"p and the file is "+h+"p",heights[r],h);
    int expected=Math.round(heights[r]*16f/9f);
    Assert.assertTrue("the "+heights[r]+"p file has an unexpected width: "+w+"x"+h+" (expected about "+expected+" wide)",Math.abs(w-expected)<=8);
   }
  }
 }
 /** How long a real export takes at 1080p: a minute of the long fixture, timed from the button to the
  *  finished file. A short clip hides the answer inside the fixed overhead, and a three-minute video is
  *  what the person actually exports. The number is the emulator's, which is slower than a phone. */
 @Test public void exportSpeedAt1080pOnAMinute() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=longFixture(ctx);
  Assert.assertTrue("no long fixture in this run: the workflow must push long_project.mp4 (got "+in.length()+" bytes)",in.length()>1000000);
  final File out=new File(ctx.getCacheDir(),"speed1080.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<60&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   // The trim fields are checked against the clip's own length, and the length is only known once the video
   // is loaded: setting them too early is refused with "راجع الوقت" and the export never starts.
   final long[] loaded={0};
   for(int i=0;i<60&&loaded[0]<=0;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);loaded[0]=a.totalDurationMs();});}
   Assert.assertTrue("the app never got a length for the clip, so the trim was refused: the fixture did not open (duration stayed "+loaded[0]+")",loaded[0]>5000);
   // The length measured is whatever the fixture holds: the full suite pushes 30 s and the single-test
   // workflow pushes 330 s, and a test that demands a length fails a fixture that is perfectly good.
   final long cutSec=Math.min(60,(loaded[0]-1000)/1000);
   Assert.assertTrue("the fixture is too short to measure an export",cutSec>=5);
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText("0");a.end.setText(String.valueOf(cutSec));a.commitTrim();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setExportForTest(2,0,0);});
   final long started=System.currentTimeMillis();
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص").performClick();});
   boolean ready=false;
   for(int i=0;i<900&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   final long exportMs=System.currentTimeMillis()-started;
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+40000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Assert.assertTrue("the 1080p minute export wrote no file",out.length()>2000);
   MediaMetadataRetriever m=new MediaMetadataRetriever();m.setDataSource(out.getAbsolutePath());
   String dur=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
   Bitmap f=m.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST);m.release();
   Assert.assertNotNull("no frame in the 1080p minute export",f);
   int w=f.getWidth(),h=f.getHeight();f.recycle();
   android.util.Log.i("MOOCUTMEASURE","1080p export of "+cutSec+"s: file="+w+"x"+h+" dur="+dur+" bytes="+out.length()+" exportMs="+exportMs+" factor="+String.format(java.util.Locale.US,"%.2f",exportMs/(cutSec*1000.0))+"x realtime on the emulator");
   Assert.assertEquals("the 1080p export of a minute is not 1080p",1080,h);
   Assert.assertTrue("the export lost length: "+dur+" ms for a "+cutSec+" s cut",dur!=null&&Math.abs(Long.parseLong(dur)-cutSec*1000)<1500);
  }
 }
 /** The question the person's phone asks: a five-minute video at 1080p. The one-minute run says 1.10x on the
  *  emulator, and this checks the number holds when the clip is five times longer instead of assuming it. */
 @Test public void exportSpeedAt1080pOnFiveMinutes() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=longFixture(ctx);
  Assert.assertTrue("no long fixture in this run: the workflow must push long_project.mp4 (got "+in.length()+" bytes)",in.length()>1000000);
  final File out=new File(ctx.getCacheDir(),"speed1080long.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<60&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   final long[] loaded={0};
   for(int i=0;i<60&&loaded[0]<=0;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);loaded[0]=a.totalDurationMs();});}
   Assert.assertTrue("the app never got a length for the clip, so the trim was refused: the fixture did not open (duration stayed "+loaded[0]+")",loaded[0]>5000);
   final long cutSec=Math.min(300,(loaded[0]-1000)/1000);
   Assert.assertTrue("the fixture is too short to measure an export",cutSec>=5);
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText("0");a.end.setText(String.valueOf(cutSec));a.commitTrim();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setExportForTest(2,0,0);});
   final long started=System.currentTimeMillis();
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص").performClick();});
   boolean ready=false;
   for(int i=0;i<2000&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   final long exportMs=System.currentTimeMillis()-started;
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+120000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Assert.assertTrue("the five-minute 1080p export wrote no file",out.length()>2000);
   // A 245 MB file is still being copied when the save dialog returns, and a reader that opens it half
   // written finds no track at all. Wait for the file to be a file, not for a byte count.
   long stableSince=System.currentTimeMillis();
   long lastSize=-1;
   while(System.currentTimeMillis()-stableSince<3000){
    Thread.sleep(500);
    if(out.length()!=lastSize){lastSize=out.length();stableSince=System.currentTimeMillis();}
   }
   // The size comes from the track header, not from decoding a frame: a five-minute 1080p file is 245 MB and
   // MediaMetadataRetriever returns nothing for a frame in the middle of it.
   MediaMetadataRetriever m=new MediaMetadataRetriever();m.setDataSource(out.getAbsolutePath());
   String dur=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);m.release();
   int w=0,h=0;
   android.media.MediaExtractor ex=new android.media.MediaExtractor();
   ex.setDataSource(out.getAbsolutePath());
   for(int i=0;i<ex.getTrackCount();i++){
    android.media.MediaFormat fmt=ex.getTrackFormat(i);
    String mime=fmt.getString(android.media.MediaFormat.KEY_MIME);
    if(mime!=null&&mime.startsWith("video/")){w=fmt.getInteger(android.media.MediaFormat.KEY_WIDTH);h=fmt.getInteger(android.media.MediaFormat.KEY_HEIGHT);break;}
   }
   ex.release();
   android.util.Log.i("MOOCUTMEASURE","1080p long export of "+cutSec+"s: file="+w+"x"+h+" dur="+dur+" bytes="+out.length()+" exportMs="+exportMs+" factor="+String.format(java.util.Locale.US,"%.2f",exportMs/(cutSec*1000.0))+"x realtime on the emulator");
   Assert.assertTrue("the file has no video track even after it stopped growing: the export wrote nothing readable",w>0&&h>0);
   Assert.assertEquals("the five-minute export is not 1080p",1080,h);
   Assert.assertTrue("the export lost length: "+dur+" ms for a "+cutSec+" s cut",dur!=null&&Math.abs(Long.parseLong(dur)-cutSec*1000)<3000);
  }
 }
 @Test public void maskReachesExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"masked.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   openTool(s,"ماسك");
   Thread.sleep(900);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setMaskShapeForTest(1);});
   Thread.sleep(900);shot("ui_mask_circle.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   Bitmap b=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("no frame in the masked export",b);
   int w=b.getWidth(),h=b.getHeight();
   double corner=(luma(b,2,2)+luma(b,w-3,2)+luma(b,2,h-3)+luma(b,w-3,h-3))/4.0;
   double centre=luma(b,w/2,h/2);
   android.util.Log.i("MOOCUTMEASURE","mask: corner="+corner+" centre="+centre+" ratio="+String.format(java.util.Locale.US,"%.1f",centre/Math.max(1.0,corner)));
   // The two measurements are each other's control: without the mask the corner and the centre are the
   // same picture, so a corner that is dark only because the whole frame is dark fails the contrast.
   Assert.assertTrue("the mask made no difference: corner "+corner+" and centre "+centre,centre>corner*3+20);
   Assert.assertTrue("corners are not black with a circle mask (corner "+corner+")",corner<20);
   Assert.assertTrue("centre is black too ("+centre+"), the mask ate the whole picture",centre>40);
  }
 }
 private static double luma(Bitmap b,int x,int y){int px=b.getPixel(Math.max(0,Math.min(b.getWidth()-1,x)),Math.max(0,Math.min(b.getHeight()-1,y)));return 0.299*((px>>16)&255)+0.587*((px>>8)&255)+0.114*(px&255);}
 /** Moving a split part forward must change which part the exported file starts with. */
 /** Each frame of frames15.mp4 carries its own index in six white blocks, so the exported file can be read
  * frame by frame: which frames it plays, in which order, how many, and whether any frame plays twice.
  * The order alone is not enough - a file with the right order and a repeated frame is the same defect
  * wearing a different shape. */
 private static int frameIndexOf(android.graphics.Bitmap f){
  int bits=0;
  // The export scales the frame (the default preset is 720p), so the blocks are found by ratio, not by pixel.
  float sx=f.getWidth()/320f,sy=f.getHeight()/240f;
  for(int k=0;k<6;k++){int px=f.getPixel(Math.min(f.getWidth()-1,(int)((10+k*40+16)*sx)),Math.min(f.getHeight()-1,(int)(26*sy)));int r=(px>>16)&255,g=(px>>8)&255,b=px&255;if(r>200&&g>200&&b>200)bits|=1<<k;}
  return bits;
 }

 /** بعد رفع الإصبع الصورة لازم تكون الفريم المضبوط، مش أقرب keyframe. المسار الحقيقي هو
  *  setScrubEndListener → showFrame(ms,true) → MediaMetadataRetriever بـOPTION_CLOSEST.
  *  التستات القديمة كانت بتدخل من showStillForTest (exact=false) فكانت بتقرا used=SYNC
  *  وتحسبه حكم على الإمولاتور — وهو كان جواب على سؤال تاني. ده التست اللي بيسأل السؤال الصح. */
 @Test public void fingerUpDrawsTheExactFrame() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   final int[] geo=new int[4];
   onMain(()->{MainActivity a=current(MainActivity.class);MainActivity.lastExactMs=-1;MainActivity.lastExactUsed="";int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
   android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   float px=geo[0]+geo[2]*0.5f, py=geo[1]+geo[3]/2f;
   long t1=android.os.SystemClock.uptimeMillis();
   android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
   dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
   for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px-90f*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
   android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px-90f,py,0);
   up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
   /* الإمولاتور بيرسم الفريم المضبوط بعد ~10 ثوان (لأنه بيفك من أقرب keyframe قبل الطلب المضبوط)،
    *  فالمهلة 45 ثانية: قياس النتيجة مش سباق مع المهلة. */
   long deadline=System.currentTimeMillis()+45000;
   while(System.currentTimeMillis()<deadline){
    final String[] u={""};
    onMain(()->{MainActivity a=current(MainActivity.class);u[0]=MainActivity.lastExactUsed;});
    if(!"".equals(u[0]))break;
    Thread.sleep(200);
   }
   final long[] ms={-1},sync={-1},head={-1}; final String[] u={""};
   onMain(()->{MainActivity a=current(MainActivity.class);ms[0]=MainActivity.lastExactMs;u[0]=MainActivity.lastExactUsed;
     sync[0]=MainActivity.lastExactSyncMs;head[0]=a.lastHeadMs;});
   android.util.Log.i("MOOCUTMEASURE","SCRUB-END frame ms="+ms[0]+" used="+u[0]+" sync="+sync[0]+" head="+head[0]);
   Assert.assertTrue("رفع الإصبع ماوصلش لمسار الفريم المضبوط خالص (lastExactMs="+ms[0]+")",ms[0]>=0);
   /* حالتين صح بس: الفريم المعروض هو المطلوب، أو المؤشر اتحرك لوقت الفريم المعروض.
      الدقة الكاذبة هي الغلط الوحيدة: مؤشر على 1530 وصورة عند 1200. */
   boolean drewTheAsked = u[0].startsWith("CLOSEST")||u[0].startsWith("SCALED_CLOSEST");
   boolean toldTheTruth = "SYNC(fallback)".equals(u[0]) && sync[0]>=0 && head[0]==sync[0];
   Assert.assertTrue("مؤشر على وقت وصورة على وقت تاني: used="+u[0]+" sync="+sync[0]+" head="+head[0],drewTheAsked||toldTheTruth);
  }
 }
 /** الفرع التاني: لما الفريم المضبوط مش متاح، اللي على الشاشة هو keyframe — فلازم المؤشر
  *  يقف على وقته هو، مش على الوقت اللي المستخدم اختاره. الفرع ده كان مكتوب ومش متحقق. */
 @Test public void whenTheExactFrameIsMissingTheCursorMovesToTheFrameOnScreen() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   try{
    Thread.sleep(1500);
    onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
    final android.view.View[] exp={null};
    for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
    Assert.assertNotNull("editor did not open",exp[0]);
    Thread.sleep(2500);
    final int[] geo=new int[4];
    android.util.Log.i("MOOCUTMEASURE","FB step=flag-on");
    onMain(()->{MainActivity a=current(MainActivity.class);MainActivity.forceSyncFallback=true;MainActivity.lastExactMs=-1;MainActivity.lastExactUsed="";MainActivity.lastExactSyncMs=-1;
      int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
    android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
    /* السحب جوه الشريط القابل للسحب نفسه، مش من نص العرض: على شريط ٣١٢ بكسل الهامش بياخد ~٧٠ بكسل من كل
       جنب، وسحب ٩٠ بكسل من النص كان بينتهي عند حد الشريط الشمال بالظبط فالوقت يتقصّر لصفر. الإحداثيات بس هي
       اللي اتغيّرت — الشرط زي ما هو: الفريم المعروض لازم يبقى قبل الوقت المطلوب. */
    final float[] stripW={0};
    onMain(()->{MainActivity a=current(MainActivity.class);stripW[0]=a.bar.stripWidthForTest();});
    float inset=(geo[2]-stripW[0])/2f;
    float px=geo[0]+inset+stripW[0]*0.70f, py=geo[1]+geo[3]/2f;
    float drag=stripW[0]*0.35f;
    android.util.Log.i("MOOCUTMEASURE","FB step=drag-start px="+px+" py="+py+" barW="+geo[2]);
    long t1=android.os.SystemClock.uptimeMillis();
    android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
    dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
    for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px-drag*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
    android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px-drag,py,0);
    up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
    android.util.Log.i("MOOCUTMEASURE","FB step=drag-end");
    long deadline=System.currentTimeMillis()+45000;
    int spins=0;
    while(System.currentTimeMillis()<deadline){
     /* قراءة مباشرة من الحقل الساكن: اللوب ده مكانه على ثريد التست، مش على الـmain.
        لو الاستعلام نفسه كان هو اللي بيعلّق، ده بيثبت إن السبب في onActivity مش في التطبيق. */
     final String[] u={MainActivity.lastExactUsed};
     if(spins%10==0)android.util.Log.i("MOOCUTMEASURE","FB step=loop spin="+spins+" used="+u[0]);
     spins++;
     if(!"".equals(u[0]))break;
     Thread.sleep(200);
    }
    android.util.Log.i("MOOCUTMEASURE","FB step=loop-exit spins="+spins);
    final long[] ms={MainActivity.lastExactMs},sync={MainActivity.lastExactSyncMs},head={MainActivity.lastFallbackHeadMs};
    final String[] u={MainActivity.lastExactUsed};
    android.util.Log.i("MOOCUTMEASURE","SCRUB-END-FALLBACK asked="+ms[0]+" used="+u[0]+" sync="+sync[0]+" head="+head[0]);
    Assert.assertEquals("the fallback branch did not run: used="+u[0],"SYNC(fallback)",u[0]);
    Assert.assertTrue("المؤشر مااتحركش لوقت الفريم اللي على الشاشة (sync="+sync[0]+" head="+head[0]+")",sync[0]>=0&&head[0]==sync[0]);
    Assert.assertTrue("وقت الفريم المعروض لازم يبقى قبل الوقت المطلوب: sync="+sync[0]+" asked="+ms[0],sync[0]<ms[0]);
    android.util.Log.i("MOOCUTMEASURE","FB step=before-close");
   }finally{
    MainActivity.forceSyncFallback=false;
   }
   android.util.Log.i("MOOCUTMEASURE","FB step=after-close");
  }
 }
 @Test public void reorderExportedFramesAreInOrder() throws Exception {
  final File in=stage("frames15.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"frames_out.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   /* الشريط بيتقاس بعد ما يتخطّط فعلاً: تحت حمل الـshard كان العرض بيتقري صفر، فالضغطة تقع على
      الحافة الشمال والسحب ما بيحركش المشغل، والقص يطلع ٦٣٨ مللي بدل ما يعدّي ٨٠٠ — والتست كان
      بيفشل قبل ما يوصل لحفظ المشروع أصلاً. */
   final int[] geo=new int[4];
   for(int i=0;i<40;i++){
     onMain(()->{MainActivity a=current(MainActivity.class);int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
     if(geo[2]>200&&geo[3]>40)break;
     Thread.sleep(250);
   }
   android.util.Log.i("MOOCUTMEASURE","STEP 3c bar geometry "+geo[0]+","+geo[1]+" "+geo[2]+"x"+geo[3]);
   Assert.assertTrue("the trim bar was never laid out ("+geo[2]+"x"+geo[3]+")",geo[2]>200&&geo[3]>40);
   android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   float px=geo[0]+geo[2]*0.5f, py=geo[1]+geo[3]/2f;
   long t1=android.os.SystemClock.uptimeMillis();
   android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
   dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
   for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px-90f*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
   android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px-90f,py,0);
   up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
   Thread.sleep(700);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findButton(a.getWindow().getDecorView(),"✂  قسّم هنا");Assert.assertNotNull("split button",b);b.performClick();});
   Thread.sleep(700);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findButton(a.getWindow().getDecorView(),"قدّم الجزء ▶");Assert.assertNotNull("move forward button",b);b.performClick();});
   Thread.sleep(700);
   // The pieces the export will build, straight from the app, in milliseconds.
   final String[] plan={""};
   onMain(()->{MainActivity a=current(MainActivity.class);StringBuilder b=new StringBuilder();for(Clips.Seg sg:a.projectSegs())b.append(sg.a).append('-').append(sg.b).append(' ');plan[0]=b.toString().trim();});
   exportTo(s,out);
   // The video track's own length, not the container's: the audio runs 17 ms past the picture (AAC pads to
   // its frame size), and reading to the container length counted the held last frame a second time.
   long dur=0;
   android.media.MediaExtractor ex=new android.media.MediaExtractor();ex.setDataSource(out.getAbsolutePath());
   for(int t=0;t<ex.getTrackCount();t++){android.media.MediaFormat mf=ex.getTrackFormat(t);String mime=mf.getString(android.media.MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("video/"))dur=mf.getLong(android.media.MediaFormat.KEY_DURATION)/1000L;}
   ex.release();
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   java.util.ArrayList<Integer> got=new java.util.ArrayList<>();
   /* آخر فريم بيتعرض لحد آخر المدة، فالقراءة عند +30ms بعد آخر فريم بترجّعه تاني —
      كانت بتقرا ٦٠ لقطة لـ٥٩ فريم ويفشل التست على تكرار وهمي. بنقرا لحد نص فريم قبل النهاية. */
   for(int i=0;i*1000/15<dur-20;i++){android.graphics.Bitmap f=r.getFrameAtTime(i*1000000L/15+30000,MediaMetadataRetriever.OPTION_CLOSEST);if(f==null)break;got.add(frameIndexOf(f));f.recycle();}
   r.release();
   // What the plan means in frames: 15 frames a second, so ms/66.67.
   java.util.ArrayList<Integer> want=new java.util.ArrayList<>();
   for(String piece:plan[0].split(" ")){if(piece.isEmpty())continue;String[] ab=piece.split("-");int from=Math.round(Long.parseLong(ab[0])*15f/1000f),to=Math.round(Long.parseLong(ab[1])*15f/1000f);for(int f=from;f<to;f++)want.add(f);}
   Assert.assertEquals("the plan was "+plan[0]+" but the file plays "+got,want,got);
   java.util.HashSet<Integer> seen=new java.util.HashSet<>();java.util.ArrayList<Integer> twice=new java.util.ArrayList<>();
   for(int f:got)if(!seen.add(f))twice.add(f);
   Assert.assertTrue("frames that play more than once: "+twice+" (file plays "+got+")",twice.isEmpty());
  }
 }


 /** One gesture on the timeline strip: press at (px,py), move by dx over 20 steps, release. dx=0 is a tap. */
 private void gestureOnBar(ActivityScenario<MainActivity> s,float px,float py,float dx) throws Exception {
  android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
  long t1=android.os.SystemClock.uptimeMillis();
  android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
  dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
  for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px+dx*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
  android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px+dx,py,0);
  up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
  Thread.sleep(600);
 }

 /** The strip's geometry on screen, and the editor open on the given file. */
 /** مكان الميلي ثانية دي على الشريط، بسؤال الشريط نفسه (bisect على msAtForTest) بدل افتراض إن
  *  نسبة من العرض = نسبة من المدة: الشريط ليه هامش ٤٨dp على كل ناحية. */
 private static float xForMs(TrimBar bar,float ms){
  float lo=0,hi=bar.getWidth();
  for(int i=0;i<40;i++){float mid=(lo+hi)/2f;if(bar.msAtForTest(mid)<ms)lo=mid;else hi=mid;}
  return (lo+hi)/2f;
 }

 private int[] openEditorAndMeasureBar(ActivityScenario<MainActivity> s,File in) throws Exception {
  Thread.sleep(1500);
  onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
  final android.view.View[] exp={null};
  for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
  Assert.assertNotNull("editor did not open",exp[0]);
  Thread.sleep(2500);
  final int[] geo=new int[4];
  onMain(()->{MainActivity a=current(MainActivity.class);int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
  return geo;
 }

 /** A touch on the strip has to put the playhead where the finger is. It used to move only by the distance
  *  of a drag, measured from wherever the head already was, so a tap at three seconds left it at zero. */
 @Test public void aTouchMovesThePlayheadToTheFinger() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   int[] geo=openEditorAndMeasureBar(s,in);
   /* ٧٥٪ من عرض الشريط مش ٧٥٪ من مدة المقطع: الشريط ليه هامش ٤٨dp على كل ناحية، فالضغط على ٠٫٧٥ من
      العرض بيقع عند ~٣٫٤ ثانية في مقطع ٤ ثواني (الرن 53094362517: 3444 بدل 3000). التست بيسأل الشريط
      نفسه فين ٣ ثواني وبيضغط هناك — اللي بيختبره إن اللمسة تحرّك المؤشر للمكان اللي الشريط بيحسبه. */
   final float[] target={0f};
   onMain(()->{MainActivity a=current(MainActivity.class);float lo=0,hi=a.bar.getWidth();
    for(int i=0;i<40;i++){float mid=(lo+hi)/2f;if(a.bar.msAtForTest(mid)<3000f)lo=mid;else hi=mid;}target[0]=(lo+hi)/2f;});
   gestureOnBar(s,geo[0]+target[0],geo[1]+geo[3]/2f,0f);
   final long[] head={-1};onMain(()->{MainActivity a=current(MainActivity.class);head[0]=a.lastHeadMs;});
   Assert.assertTrue("a touch where the strip says 3 s must put the playhead near 3000 ms, it is at "+head[0],head[0]>2800&&head[0]<3200);
  }
 }

 /** Dragging after a touch moves the head by the drag distance from the touch point, not from zero. */
 @Test public void aDragMovesThePlayheadFromTheTouchPoint() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   int[] geo=openEditorAndMeasureBar(s,in);
   /* وسط الشريط مش نص المدة: الهامش ٤٨dp على كل ناحية بيخلّي وسط العرض عند ~١٫٩ ثانية في مقطع ٤ ثواني،
      و١٠٪ من العرض = ~٥٢٠ مللي مش ٤٠٠. فالتست بيسأل الشريط عن مكان ٢٠٠٠ و١٦٠٠ ويسحب المسافة بينهم. */
   final float[] xs={0f,0f};
   onMain(()->{MainActivity a=current(MainActivity.class);xs[0]=xForMs(a.bar,2000f);xs[1]=xForMs(a.bar,1600f);});
   gestureOnBar(s,geo[0]+xs[0],geo[1]+geo[3]/2f,xs[1]-xs[0]);
   final long[] head={-1};onMain(()->{MainActivity a=current(MainActivity.class);head[0]=a.lastHeadMs;});
   Assert.assertTrue("a drag from where the strip says 2 s to where it says 1.6 s must land near 1600 ms, it is at "+head[0],head[0]>1500&&head[0]<1750);
  }
 }


 /** Pinching must keep the moment under the fingers under the fingers. If the zoom slid the head, every
  *  zoom would lose the place the person was working on. */
 @Test public void pinchKeepsTheMomentUnderTheFingers() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   int[] geo=openEditorAndMeasureBar(s,in);
   final float focus=geo[2]*0.5f;
   final long[] before={-1},after={-1};final float[] z={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);before[0]=a.bar.msAtForTest(focus);a.bar.zoomAround(focus,2f);after[0]=a.bar.msAtForTest(focus);z[0]=a.bar.zoomForTest();});
   Assert.assertEquals("pinching to 2x should leave the zoom at 2x",2f,z[0],0.05f);
   Assert.assertEquals("the moment under the fingers must not move while zooming",before[0],after[0],80);
  }
 }

 /** Zoomed in, the same finger distance covers less time - that is the whole point of zooming. */
 @Test public void zoomMakesAFingerDistanceCoverLessTime() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   int[] geo=openEditorAndMeasureBar(s,in);
   final float x0=geo[2]*0.3f,x1=geo[2]*0.4f;
   final long[] wide={-1},tight={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);wide[0]=a.bar.msAtForTest(x1)-a.bar.msAtForTest(x0);a.bar.zoomAround(geo[2]*0.5f,4f);tight[0]=a.bar.msAtForTest(x1)-a.bar.msAtForTest(x0);});
   Assert.assertTrue("zoomed 4x, the same distance must cover about a quarter of the time: "+wide[0]+" -> "+tight[0],wide[0]>0&&tight[0]>0&&tight[0]<wide[0]*0.4);
  }
 }

 /** Zoomed in, two fingers drag the strip to both ends of the clip. */
 @Test public void zoomedPanReachesBothEnds() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   int[] geo=openEditorAndMeasureBar(s,in);
   final long[] left={-1},right={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);
    a.bar.zoomAround(geo[2]*0.5f,8f);
    a.bar.panBy(20000f);left[0]=a.bar.msAtForTest(0f);
    a.bar.panBy(-40000f);right[0]=a.bar.msAtForTest(geo[2]);
   });
   Assert.assertEquals("dragging to the start must reach 0 ms",0,left[0],60);
   Assert.assertTrue("dragging to the end must reach the clip's end, got "+right[0],right[0]>3400);
  }
 }

 /** After zooming, one finger still moves the playhead - and to the moment under the finger, in the zoomed view. */
 @Test public void singleFingerStillSeeksAfterZoom() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   int[] geo=openEditorAndMeasureBar(s,in);
   final long[] want={-1},got={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);a.bar.zoomAround(geo[2]*0.5f,4f);want[0]=a.bar.msAtForTest(geo[2]*0.6f);});
   gestureOnBar(s,geo[0]+geo[2]*0.6f,geo[1]+geo[3]/2f,0f);
   onMain(()->{MainActivity a=current(MainActivity.class);got[0]=a.lastHeadMs;});
   Assert.assertEquals("a touch must land on the moment it points at, zoomed in",want[0],got[0],200);
  }
 }


 /** Tapping a clip in the list opens that clip. The row has had a click listener since the panel was
  *  written, but nothing tested it: the panel test only looked at the summary text. */
 @Test public void tappingAClipInTheListOpensIt() throws Exception {
  final File a=stage("h264_aac.mp4"),b=stage("green_bg.mp4"),c=stage("red_blue.mp4");
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));uris.add(Uri.fromFile(c));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   openClipsTool(s);
   final int[] rows={-1};onMain(()->{MainActivity x=current(MainActivity.class);rows[0]=x.clipsBox==null?-1:x.clipsBox.getChildCount();});
   Assert.assertEquals("three clips should make three rows",3,rows[0]);
   onMain(()->{MainActivity x=current(MainActivity.class);x.clipsBox.getChildAt(1).performClick();});
   Thread.sleep(2000);
   final int[] sel={-1};final long[] dur={0};
   onMain(()->{MainActivity x=current(MainActivity.class);sel[0]=x.clipSel;dur[0]=x.totalDurationMs();});
   Assert.assertEquals("tapping the second row must open the second clip",1,sel[0]);
   Assert.assertEquals("the open clip is the green one, so its own length",durationOf(b),dur[0],700);
  }
 }


 /** While an export runs the status has to move: a percentage, or at least the elapsed time. A message that
  *  never changes reads as a frozen app even when the export is fine. */
 @Test public void exportShowsProgressAndTime() throws Exception {
  final File a1=stage("h264_aac.mp4"),b1=stage("green_bg.mp4"),c1=stage("red_blue.mp4");
  final java.util.ArrayList<Uri> many=new java.util.ArrayList<>();many.add(Uri.fromFile(a1));many.add(Uri.fromFile(b1));many.add(Uri.fromFile(c1));
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"progress.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   // Three clips, so the export runs long enough to be watched: a single 4 s clip can finish between samples.
   pickClips(s,many);
   Thread.sleep(1500);
   // 1080p so the export lasts long enough to photograph two different moments of it.
   onMain(()->{MainActivity a=current(MainActivity.class);a.setExportForTest(2,0,0);});
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص").performClick();});
   java.util.ArrayList<String> samples=new java.util.ArrayList<>();
   int shots=0,firstPct=-1;
   for(int i=0;i<600;i++){
    // The number now lives beside the bar, not in the banner: read the label the app tags for it.
    final String[] st={""};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View v=findTag(a.getWindow().getDecorView(),"export-progress");st[0]=v==null?"":((android.widget.TextView)v).getText().toString();});
    if(samples.isEmpty()||!samples.get(samples.size()-1).equals(st[0]))samples.add(st[0]);
    // A picture of two different moments: a status line can contain a number and still never move.
    // Pictures only once there is something to see: one early in the run and one later, so the two frames
    // together show the number moving. A shot at 0% proves nothing.
    if(!st[0].isEmpty()&&shots<2){
     int pct=pctOf(st[0]);
     if(shots==0&&(pct>=0||st[0].contains("منقضي"))){firstPct=pct;shots++;shot("progress_"+shots+".png");}
     else if(shots==1&&pct>=0&&(firstPct<0||pct>=firstPct+5)){shots++;shot("progress_"+shots+".png");}
    }
    if(st[0].contains("التصدير خلص"))break;
    Thread.sleep(120);
   }
   boolean ran=false,showed=false;
   for(String x:samples){
    if(!x.isEmpty())ran=true;
    if(x.contains("٪")||x.contains("منقضي"))showed=true;
   }
   Assert.assertTrue("the export never showed an in-progress status; the samples were "+samples,ran);
   Assert.assertTrue("the export status never showed a number that moves; the samples were "+samples,showed);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+30000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Assert.assertTrue("the export never produced a file",out.length()>2000);
  }
 }


 /** The whole thing, the way a person uses it: three different clips, a cut, a zoom on the timeline, an
  *  export, and then the exported file opened on the device. The file playing is the only proof that counts. */
 @Test public void endToEndProjectExportsAPlayableFile() throws Exception {
  final File a1=stage("h264_aac.mp4"),b1=stage("green_bg.mp4"),c1=stage("red_blue.mp4");
  final java.util.ArrayList<Uri> many=new java.util.ArrayList<>();many.add(Uri.fromFile(a1));many.add(Uri.fromFile(b1));many.add(Uri.fromFile(c1));
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"endtoend.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,many);
   Thread.sleep(2500);
   // a cut on the open clip: drop its first second
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText("1");});
   Thread.sleep(800);
   // a zoom on the timeline, the way a thumb would
   final int[] geo=new int[4];
   onMain(()->{MainActivity a=current(MainActivity.class);int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
   final float[] z={0};
   onMain(()->{MainActivity a=current(MainActivity.class);a.bar.zoomAround(geo[2]*0.5f,3f);z[0]=a.bar.zoomForTest();});
   Assert.assertTrue("the timeline must zoom in",z[0]>2.5f);
   shot("endtoend_editor.png");
   exportTo(s,out);
   Assert.assertTrue("no file came out",out.length()>2000);
   // Open it the way a player would, on the device.
   android.media.MediaMetadataRetriever r=new android.media.MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long dur=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
   android.graphics.Bitmap frame=r.getFrameAtTime(dur*400,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
   r.release();
   Assert.assertNotNull("the exported file has no readable frame",frame);
   frame.recycle();
   final boolean[] played={false};
   android.media.MediaPlayer mp=new android.media.MediaPlayer();
   try{
    mp.setDataSource(out.getAbsolutePath());
    final java.util.concurrent.CountDownLatch latch=new java.util.concurrent.CountDownLatch(1);
    mp.setOnPreparedListener(m->{played[0]=true;latch.countDown();});
    mp.setOnErrorListener((m,w,x)->{latch.countDown();return true;});
    mp.prepareAsync();
    latch.await(20,java.util.concurrent.TimeUnit.SECONDS);
   }finally{try{mp.release();}catch(Exception ignored){}}
   Assert.assertTrue("the exported file did not open for playback",played[0]);
   // The three clips' own lengths, minus the one second the trim field drops.
   Assert.assertEquals("the finished file is the project minus the cut",durationOf(a1)+durationOf(b1)+durationOf(c1)-1000,dur,900);
  }
 }


 /** A video lane has to reach the exported file, at its own time. The model and the strip are tested, the
  *  export path is wired - but nothing yet proves a lane is in the finished video where it says it is. */
 @Test public void aVideoLaneAppearsInTheExportedFileAtItsTime() throws Exception {
  final File base=stage("red_blue.mp4"),lane=stage("green_bg.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(ctx.getCacheDir(),"lane_export.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(base)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   // one lane: green_bg from 1000 ms for 1000 ms, through the app's own lane list
   final int[] laneCount={0};
   onMain(()->{MainActivity a=current(MainActivity.class);a.currentLanes().clear();a.currentLanes().add(new VideoLanes.Lane(Uri.fromFile(lane).toString(),1000,1000,0));laneCount[0]=a.currentLanes().size();});
   Assert.assertEquals("the lane was not added",1,laneCount[0]);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   /* OPTION_CLOSEST, not CLOSEST_SYNC: this fixture is 15 fps with sparse key frames, and the sync
      option answered a request for 1.5 s with the 2.5 s frame (measured 33,60,206 - the base clip's
      blue half - on a file whose 1.5 s frame is red). */
   android.graphics.Bitmap before=r.getFrameAtTime(400000,MediaMetadataRetriever.OPTION_CLOSEST);
   android.graphics.Bitmap during=r.getFrameAtTime(1500000,MediaMetadataRetriever.OPTION_CLOSEST);
   r.release();
   Assert.assertNotNull("no frame before the lane",before);
   Assert.assertNotNull("no frame during the lane",during);
   /* Sample away from the centre: green_bg.mp4 is a green field with a red square in the middle, so the
      centre pixel is red in the lane clip too and the lane could never be told from the base there. */
   int sx=Math.max(1,before.getWidth()/8),sy=Math.max(1,before.getHeight()/8);
   int pb=before.getPixel(sx,sy);before.recycle();
   int pd=during.getPixel(sx,sy);during.recycle();
   int rb=(pb>>16)&255,gb=(pb>>8)&255,bb=pb&255;
   int rd=(pd>>16)&255,gd=(pd>>8)&255,bd=pd&255;
   Assert.assertTrue("before the lane the frame should be the base clip's red, got "+rb+","+gb+","+bb,rb>120&&gb<90&&bb<90);
   Assert.assertTrue("during the lane the frame should be the lane clip's green, got "+rd+","+gd+","+bd,gd>120&&rd<90);
  }
 }

 /** The title has to be on screen before the export, not only inside the finished file. Until now the
  *  heading was built inside startExportNow, so a person typed a title and saw it for the first time
  *  after exporting. This checks the preview layer itself: inside the title's range it draws something,
  *  outside it draws nothing. */
 @Test public void titleShowsInThePreviewBeforeExport() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View t=findDesc(a.getWindow().getDecorView(),"نص");Assert.assertNotNull("text tool",t);t.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.widget.EditText e=titleField(a.getWindow().getDecorView());Assert.assertNotNull("title field",e);e.setText("عنوان المعاينة");
    /* الكيبورد مفتوح زي ما بيبقى وقت الكتابة الحقيقية: قبل كده المعاينة كانت بتنضغط لـ٦ بكسل والتست
       كان بيقيس حاجة مش موجودة على الشاشة (view 308x6). */
    e.requestFocus();android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
    if(imm!=null)imm.showSoftInput(e,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);});
   Thread.sleep(1500);
   /* The range is set through the two fields, and the playhead through both the bar and the field the app
      reads, the way a real touch moves them. */
   final long[] inside={0},outside={0};
   onMain(()->{MainActivity a=current(MainActivity.class);
    try{
     java.lang.reflect.Field f1=MainActivity.class.getDeclaredField("titleStart");f1.setAccessible(true);
     java.lang.reflect.Field f2=MainActivity.class.getDeclaredField("titleEnd");f2.setAccessible(true);
     ((android.widget.EditText)f1.get(a)).setText("1");((android.widget.EditText)f2.get(a)).setText("2");
    }catch(Exception e){throw new RuntimeException(e);}
    a.bar.setPlayhead(1500);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,1500);}catch(Exception e){throw new RuntimeException(e);}
    a.refreshTitlePreview();inside[0]=1;});
   Thread.sleep(300);
   onMain(()->{MainActivity a=current(MainActivity.class);
    a.bar.setPlayhead(3000);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,3000);}catch(Exception e){throw new RuntimeException(e);}
    a.refreshTitlePreview();outside[0]=1;});
   Thread.sleep(300);
   final String[] shown={null, null};
   onMain(()->{MainActivity a=current(MainActivity.class);shown[0]=a.titleView.showing();});
   onMain(()->{MainActivity a=current(MainActivity.class);a.bar.setPlayhead(1500);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,1500);}catch(Exception e){throw new RuntimeException(e);}a.refreshTitlePreview();});
   Thread.sleep(300);
   onMain(()->{MainActivity a=current(MainActivity.class);shown[1]=a.titleView.showing();});
   Assert.assertEquals("at 1.5 s the title must be on screen","عنوان المعاينة",shown[1]);
   Assert.assertEquals("at 3 s, outside the 1-2 s range, the title must not be drawn","",shown[0]);
   /* And it must actually paint: a view holding the right string but drawing nothing is the kind of
      green that this project has been burned by. */
   final int[] painted={0};
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(Math.max(2,a.titleView.getWidth()),Math.max(2,a.titleView.getHeight()),android.graphics.Bitmap.Config.ARGB_8888);
    android.graphics.Canvas c=new android.graphics.Canvas(b);a.titleView.draw(c);
    int n=0;for(int y=0;y<b.getHeight();y+=3)for(int x=0;x<b.getWidth();x+=3)if((b.getPixel(x,y)>>>24)>8)n++;
    b.recycle();painted[0]=n;});
   final int[] size={0,0,0,0,0};
   onMain(()->{MainActivity a=current(MainActivity.class);size[0]=a.titleView.getWidth();size[1]=a.titleView.getHeight();size[2]=a.titleView.isLaidOut()?1:0;
    try{java.lang.reflect.Field fw=CaptionPreview.class.getDeclaredField("vw");fw.setAccessible(true);size[3]=fw.getInt(a.titleView);
        java.lang.reflect.Field fh=CaptionPreview.class.getDeclaredField("vh");fh.setAccessible(true);size[4]=fh.getInt(a.titleView);}catch(Exception ignored){}});
   Assert.assertTrue("the title preview drew "+painted[0]+" pixels; it must draw something (view "+size[0]+"x"+size[1]+" laidOut="+size[2]+" video "+size[3]+"x"+size[4]+")",painted[0]>20);
  }
 }

 /** Two keys set in the panel, and the exported file has to move the title between them. This is the
  *  whole point of the control: what the person sets on screen is what the file draws, read by the same
  *  arithmetic. The base clip is red, so a bright pixel in the export is the title and nothing else. */
 @Test public void titleKeysSetInThePanelMoveTheTitleInTheFile() throws Exception {
  final File in=stage("red_blue.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"keytitle.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View t=findDesc(a.getWindow().getDecorView(),"نص");Assert.assertNotNull("text tool",t);t.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.widget.EditText e=titleField(a.getWindow().getDecorView());Assert.assertNotNull("title field",e);e.setText("كي فريم");});
   Thread.sleep(300);
   /* Key one at 0.5 s with the title at the top, key two at 3.5 s with it at the bottom. */
   final int[] keys={0};
   onMain(()->{MainActivity a=current(MainActivity.class);a.setTitlePlaceForTest(0);a.setTitleSizeForTest(1);});
   onMain(()->{MainActivity a=current(MainActivity.class);a.bar.setPlayhead(500);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,500);}catch(Exception e){throw new RuntimeException(e);}a.addTitleKey();});
   Thread.sleep(300);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setTitlePlaceForTest(2);});
   onMain(()->{MainActivity a=current(MainActivity.class);a.bar.setPlayhead(3500);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,3500);}catch(Exception e){throw new RuntimeException(e);}a.addTitleKey();});
   Thread.sleep(300);
   onMain(()->{MainActivity a=current(MainActivity.class);keys[0]=a.titleKeys.size();});
   Assert.assertEquals("two keys must be stored",2,keys[0]);
   onMain(()->{MainActivity a=current(MainActivity.class);a.bar.setPlayhead(0);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,0);}catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(400);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap early=r.getFrameAtTime(700000,MediaMetadataRetriever.OPTION_CLOSEST);
   android.graphics.Bitmap late=r.getFrameAtTime(3300000,MediaMetadataRetriever.OPTION_CLOSEST);
   r.release();
   Assert.assertNotNull("no frame at 0.7 s",early);Assert.assertNotNull("no frame at 3.3 s",late);
   float ce=titleCentreY(early),cl=titleCentreY(late);
   early.recycle();late.recycle();
   Assert.assertTrue("the title must be drawn at 0.7 s (centre "+ce+")",ce>=0f);
   Assert.assertTrue("the title must be drawn at 3.3 s (centre "+cl+")",cl>=0f);
   Assert.assertTrue("the title must move down between the keys: 0.7 s centre "+ce+", 3.3 s centre "+cl,cl>ce+0.15f);
  }
 }

 /** Where the title's bright pixels sit vertically, 0 at the top of the frame and 1 at the bottom, or -1
  *  when the frame holds no bright pixels at all. */
 private static float titleCentreY(android.graphics.Bitmap f){
  int w=f.getWidth(),h=f.getHeight();long sum=0,n=0;
  for(int y=0;y<h;y+=2)for(int x=0;x<w;x+=2){int p=f.getPixel(x,y);
   int r=(p>>16)&255,g=(p>>8)&255,b=p&255;
   if(r>200&&g>200&&b>200){sum+=y;n++;}}
  return n<30?-1f:(float)sum/(float)n/(float)h;
 }

 /** Rotating 90 degrees must turn the exported file portrait. */
 @Export @Test public void aspectOnlyReachesExportedFile() throws Exception {
  // Landscape source, no rotation: only the ratio chip is changed, so a portrait result proves the ratio alone reaches the file.
  final File in=stage("red_blue.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"ratio.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   openTool(s,"نسبة");
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findShownText(a.getWindow().getDecorView(),"9:16");Assert.assertNotNull("9:16 chip",c);c.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f=r.getFrameAtTime(500000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("could not read a frame",f);
   int w=f.getWidth(),h=f.getHeight();f.recycle();
   Assert.assertTrue("9:16 ratio did not make a portrait file: "+w+"x"+h,h>w);
   double ar=(double)h/w;
   Assert.assertTrue("ratio is not close to 9:16, got "+w+"x"+h,(ar>1.55&&ar<1.95));
  }
 }
 /** Exports h264_aac.mp4 (1280x720, 30 fps, 4 s) with the given export settings and returns {videoSamples, fileBytes}. */
 private long[] exportWithSettings(String name,final int res,final int fps,final int level) throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),name);out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setExportForTest(res,fps,level);});
   Thread.sleep(400);
   final String[] got={""};onMain(()->{MainActivity a=current(MainActivity.class);got[0]=a.exportSettingsForTest();});
   Assert.assertEquals("export settings were not kept after setting them",res+","+fps+","+level,got[0]);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);got[0]=a.exportSettingsForTest();});
   Assert.assertEquals("export settings changed before export started",res+","+fps+","+level,got[0]);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<240&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1500);
  }
  Assert.assertTrue("saved file is empty",out.length()>2000);
  android.media.MediaExtractor ex=new android.media.MediaExtractor();ex.setDataSource(out.getAbsolutePath());
  int n=0;for(int i=0;i<ex.getTrackCount();i++){String m=ex.getTrackFormat(i).getString(android.media.MediaFormat.KEY_MIME);if(m!=null&&m.startsWith("video/")){ex.selectTrack(i);while(ex.getSampleTime()>=0){n++;if(!ex.advance())break;}}}
  ex.release();
  return new long[]{n,out.length()};
 }
 @Test public void rotationReachesExportedFile() throws Exception {
  final File in=stage("red_blue.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"rot.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   openTool(s,"نسبة");
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findShownText(a.getWindow().getDecorView(),"90°");Assert.assertNotNull("rotate 90 chip",c);c.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f=r.getFrameAtTime(500000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("could not read a frame",f);
   int w=f.getWidth(),h=f.getHeight();f.recycle();
   Assert.assertTrue("90 degree rotation did not make a portrait file: "+w+"x"+h,h>w);
  }
 }

 /** Adding a music file must give the exported video an audio track even when the clip had none. */
 @Test public void musicReachesExportedFile() throws Exception {
  final File in=stage("portrait_noaudio.mp4");
  final File music=stage("music.m4a");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"music.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View t=findDesc(a.getWindow().getDecorView(),"صوت");Assert.assertNotNull("audio tool",t);t.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(13,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(music)));});
   Thread.sleep(1500);
   final String[] said={""};
   onMain(()->{MainActivity a=current(MainActivity.class);said[0]=a.status.getText().toString();});
   shot("ui_music.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   String has=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO);r.release();
   Assert.assertEquals("the exported file has no audio track after adding music (app said: "+said[0]+")","yes",has);
  }
 }

 /** A music file shorter than the video must not shorten the export: a composition is as long as its
  *  shortest sequence, so a 1.166 s track used to cut a 7 s video down to 1.166 s (and to 0.580 s at 2x). */
 @Test public void shortMusicDoesNotShortenTheExport() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File music=stage("music.m4a");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"shortmusic.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View t=findDesc(a.getWindow().getDecorView(),"صوت");Assert.assertNotNull("audio tool",t);t.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(13,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(music)));});
   Thread.sleep(1500);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
   long src=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   Assert.assertTrue("the exported file is "+got+" ms; a short music track must not shorten the "+durationOf(in)+" ms video",Math.abs(got-durationOf(in))<600);
  }
 }

 /** Cutting the clip must give a file as long as the cut, not as long as the source. */
 @Test public void cutFourSecondsFromSevenExportsFour() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"cut47.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   // The window comes from the clip, not from a hardcoded 3..7: h264_aac.mp4 is 4 s, so asking for 7 was a
   // request outside the file and the trim gate refused it - a test error, not an app error.
   MediaMetadataRetriever sr=new MediaMetadataRetriever();sr.setDataSource(in.getAbsolutePath());
   long srcMs=Long.parseLong(sr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));sr.release();
   final long endSec=Math.max(1,srcMs/1000-1);
   final long startSec=Math.max(0,endSec-4);
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText(String.valueOf(startSec));a.end.setText(String.valueOf(endSec));});
   Thread.sleep(800);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   long want=(endSec-startSec)*1000;
   Assert.assertTrue("cut "+startSec+".."+endSec+" of a "+srcMs+" ms clip exported "+got+" ms, expected about "+want,Math.abs(got-want)<400);
  }
 }

 /** The long clip is pushed to the phone's Downloads by the CI script. The app cannot read that path
  *  directly on Android 13, so it is found through MediaStore and copied into the app's own cache.
  *
  *  <p>The copy is not trusted until it plays: a copy taken while the media scanner is still working comes
  *  out short, is bigger than a megabyte, and cannot be opened. Each attempt looks the row up again and
  *  copies again, and a failure names that, not the symptom the tests hit afterwards. */
 private File longFixture(android.content.Context ctx) throws Exception {
  final File out=new File(ctx.getCacheDir(),"long_project.mp4");
  /* الأرقام قبل أي قرار: من غيرها كل إصلاح بيبقى تخمين. */
  /* الصلاحية كانت denied وقت التست: connectedAndroidTest بيعيد تثبيت التطبيق بعد خطوة pm grant،
     فالإذن بيتمسح. بنمنحه من جوه التست نفسه (شل = uid shell) قبل ما نقرا. */
  try{
   if(ctx.checkSelfPermission(android.Manifest.permission.READ_MEDIA_VIDEO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
    android.os.ParcelFileDescriptor pfd=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand("pm grant com.mahmoud.videoeditor android.permission.READ_MEDIA_VIDEO");
    try{pfd.close();}catch(Exception ig){}
    Thread.sleep(500);
   }
  }catch(Exception e){android.util.Log.i("MOOCUTMEASURE","FIXTURE grant failed: "+e);}
  try{
   String p1=ctx.checkSelfPermission(android.Manifest.permission.READ_MEDIA_VIDEO)==android.content.pm.PackageManager.PERMISSION_GRANTED?"granted":"denied";
   String p2;
   try{p2=ctx.checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)==android.content.pm.PackageManager.PERMISSION_GRANTED?"granted":"denied";}catch(Exception e){p2="n/a";}
   int rows=0;long firstSize=-1;
   try(android.database.Cursor c=ctx.getContentResolver().query(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,new String[]{android.provider.MediaStore.Video.Media.DISPLAY_NAME,android.provider.MediaStore.Video.Media.SIZE},null,null,null)){
    while(c!=null&&c.moveToNext()){String nm=c.getString(0);if(nm!=null&&nm.startsWith("long_project")){rows++;if(firstSize<0)firstSize=c.getLong(1);}}
   }
   android.util.Log.i("MOOCUTMEASURE","FIXTURE perm readMediaVideo="+p1+" readExt="+p2+" rows="+rows+" firstSize="+firstSize);
  }catch(Exception e){android.util.Log.i("MOOCUTMEASURE","FIXTURE perm probe failed: "+e);}
  File internalProbe=new File(ctx.getFilesDir(),"long_project.mp4");
  android.util.Log.i("MOOCUTMEASURE","FIXTURE internal="+(internalProbe.isFile()?internalProbe.length():-1));
  if(internalProbe.isFile()&&internalProbe.length()>1000000){
   java.io.FileOutputStream os=new java.io.FileOutputStream(out);
   java.io.FileInputStream is=new java.io.FileInputStream(internalProbe);
   try{byte[] buf=new byte[1<<16];int n;while((n=is.read(buf))>0)os.write(buf,0,n);}finally{is.close();os.close();}
   if(out.length()>1000000&&fixturePlays(out)) return out;
  }
  File directProbe=new File(ctx.getExternalFilesDir(null),"long_project.mp4");
  android.util.Log.i("MOOCUTMEASURE","FIXTURE direct="+(directProbe.isFile()?directProbe.length():-1)+" cache="+out.length()+" dir="+ctx.getExternalFilesDir(null));
  if(out.length()>1000000&&fixturePlays(out)) return out;
  /* المسار المباشر الأول: الـci بيحط الملف في مجلد التطبيق نفسه. MediaStore كان بيوري
     صف بحجم صفر (الفحص ما خلّصش) والنسخة بتطلع فاضية، والتست بيفشل برسالة عن التطبيق. */
  try{
   File direct=new File(ctx.getExternalFilesDir(null),"long_project.mp4");
   if(direct.isFile()&&direct.length()>1000000){
    java.io.FileOutputStream os=new java.io.FileOutputStream(out);
    java.io.FileInputStream is=new java.io.FileInputStream(direct);
    try{byte[] buf=new byte[1<<16];int n;while((n=is.read(buf))>0)os.write(buf,0,n);}finally{is.close();os.close();}
    if(out.length()>1000000&&fixturePlays(out)) return out;
   }
  }catch(Exception ignored){}
  long lastSize=0;
  for(int attempt=0;attempt<5;attempt++){
   android.net.Uri found=null;
   try(android.database.Cursor c=ctx.getContentResolver().query(
       android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
       new String[]{android.provider.MediaStore.Video.Media._ID,android.provider.MediaStore.Video.Media.DISPLAY_NAME,android.provider.MediaStore.Video.Media.SIZE},
       null,null,null)){
    while(c!=null&&c.moveToNext()){
     String name=c.getString(1);
     /* الصف بيظهر في MediaStore قبل ما الفحص يخلص، وساعتها الحجم صفر — النسخة بتطلع فاضية
        والتست بيفشل برسالة عن التطبيق وهو مشكلة تجهيز. مش بناخد الصف غير لما الحجم يبقى صح. */
     long size=c.getLong(2);
     if(name!=null&&name.startsWith("long_project")&&size>1000000){found=android.content.ContentUris.withAppendedId(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,c.getLong(0));break;}
    }
   }
   if(found!=null){
    out.delete();
    try(java.io.InputStream is=ctx.getContentResolver().openInputStream(found);java.io.OutputStream os=new java.io.FileOutputStream(out)){
     byte[] buf=new byte[1<<16];int n;while((n=is.read(buf))>0)os.write(buf,0,n);
    }
    lastSize=out.length();
    android.util.Log.i("MOOCUTMEASURE","FIXTURE attempt "+(attempt+1)+" size="+lastSize);
    if(fixturePlays(out)) return out;
   }
   Thread.sleep(2500);
  }
  throw new IllegalStateException("the long fixture is not usable after 5 copies: the last copy was "+lastSize+" bytes and it does not play (the media scanner may still have been writing it)");
 }

 /** Waits until the app has the clip's own length. The editor is not ready to be driven before that, and a
  *  fixed sleep is a guess: three seconds was enough on an idle emulator and not on a loaded one, which is
  *  how a trim was set on a clip the app had not opened yet. */
 private static long waitForClip(ActivityScenario<MainActivity> s) throws Exception {
  final long[] ms={0};
  for(int i=0;i<240;i++){
   onMain(()->{MainActivity a=current(MainActivity.class);ms[0]=a.totalDurationMs();});
   if(ms[0]>0) return ms[0];
   Thread.sleep(250);
  }
  Assert.fail("the app never got a length for the clip in 60 s, so nothing that follows could be measured");
  return 0;
 }

 /** Whether the fixture can actually be opened as a video with a length: the only proof that the copy is
  *  whole. The length is not assumed: the full suite pushes a 30 s fixture and the single-test workflow
  *  pushes a 330 s one, and a check that demands a length fails a copy that is perfectly good. */
 private static boolean fixturePlays(File f){
  if(f.length()<=100000) return false;
  try{
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(f.getAbsolutePath());
   String d=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);r.release();
   if(d==null||Long.parseLong(d)<=0) return false;
  }catch(Exception bad){return false;}
  android.media.MediaExtractor ex=new android.media.MediaExtractor();
  try{
   ex.setDataSource(f.getAbsolutePath());
   for(int i=0;i<ex.getTrackCount();i++){
    String mime=ex.getTrackFormat(i).getString(android.media.MediaFormat.KEY_MIME);
    if(mime!=null&&mime.startsWith("video/")) return true;
   }
   return false;
  }catch(Exception bad){return false;}
  finally{ex.release();}
 }

 /** A real length, not a fixture: five minutes and forty seconds, cut, a hole deleted, and 2x speed.
  *  The short fixtures cannot show a relative error that grows with length, and that is what a person
  *  with a real video feels. The long source is pushed into the app's own cache by the CI script. */
 @Test public void longProjectCutDeleteAndSpeedKeepsItsLength() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=longFixture(ctx);
  // The long clip is pushed by the workflow before the tests. It used to be optional here, skipped with
  // Assume when it was missing: the run then reported green with four tests that never ran (run
  // 51153176831: "74/74 completed (4 skipped)"). A test that cannot run must fail and say why.
  Assert.assertTrue("no long fixture in this run: the workflow must push long_project.mp4 (got "+in.length()+" bytes)",in.length()>1000000);
  final File out=new File(ctx.getCacheDir(),"longcut.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<60&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   // cut the first ten seconds and the last ten
   MediaMetadataRetriever src=new MediaMetadataRetriever();src.setDataSource(in.getAbsolutePath());
   long srcMs=Long.parseLong(src.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));src.release();
   // The window has to stay inside the clip: asking for 20 s of a 14 s fixture is refused by the trim
   // gate and proves nothing about speed. A short fixture now gets a short cut instead of a bad request.
   final long endSec=Math.max(2,(srcMs-10000)/1000);
   final long startSec=Math.min(10,Math.max(0,endSec-2));
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText(String.valueOf(startSec));a.end.setText(String.valueOf(endSec));});
   Thread.sleep(1200);
   // move the playhead into the clip, split, and delete the middle part
   /* الشريط بيتقاس بعد ما يتخطّط فعلاً: تحت حمل الـshard كان العرض بيتقري صفر، فالضغطة تقع على
      الحافة الشمال والسحب ما بيحركش المشغل، والقص يطلع ٦٣٨ مللي بدل ما يعدّي ٨٠٠ — والتست كان
      بيفشل قبل ما يوصل لحفظ المشروع أصلاً. */
   final int[] geo=new int[4];
   for(int i=0;i<40;i++){
     onMain(()->{MainActivity a=current(MainActivity.class);int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
     if(geo[2]>200&&geo[3]>40)break;
     Thread.sleep(250);
   }
   android.util.Log.i("MOOCUTMEASURE","STEP 3c bar geometry "+geo[0]+","+geo[1]+" "+geo[2]+"x"+geo[3]);
   Assert.assertTrue("the trim bar was never laid out ("+geo[2]+"x"+geo[3]+")",geo[2]>200&&geo[3]>40);
   android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   float px=geo[0]+geo[2]*0.5f, py=geo[1]+geo[3]/2f;
   long t1=android.os.SystemClock.uptimeMillis();
   android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
   dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
   for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px-140f*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
   android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px-140f,py,0);
   up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
   Thread.sleep(1200);
   /* The drag above aims at a position the timeline may not accept, and the split then does nothing and
      the test reports "no part was deleted" without saying why (run 51313159641). The playhead is put
      inside the trimmed range through the bar's own setter, and the position it was actually at is
      printed, so a failure names the place instead of leaving the next person to guess. */
   final long[] head={-1};
   /* splitHere() reads MainActivity.lastHeadMs, not the bar's own playhead: moving the bar alone left
      the split looking at the old position and the test reported "no part was deleted after splitting
      at 15000 ms" (run 51324359743). Both are set, the way a touch sets both. */
   onMain(()->{MainActivity a=current(MainActivity.class);long st=a.bar.startMs(),en=a.bar.endMs();long want=st+(en-st)/2;
    a.bar.setPlayhead(want);head[0]=want;
    try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("lastHeadMs");f.setAccessible(true);f.setLong(a,want);}
    catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"قسّم هنا");Assert.assertNotNull("split button",b);b.performClick();});
   Thread.sleep(1200);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findButton(a.getWindow().getDecorView(),"احذف الجزء ده");Assert.assertNotNull("delete button",b);b.performClick();});
   Thread.sleep(1200);
   final long[] removed={0},trim={0};
   onMain(()->{MainActivity a=current(MainActivity.class);Assert.assertEquals("no part was deleted after splitting at "+head[0]+" ms (trim "+a.bar.startMs()+".."+a.bar.endMs()+")",1,a.holes.size());long[] h=a.holes.get(0);removed[0]=h[1]-h[0];trim[0]=a.bar.endMs()-a.bar.startMs();});
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"2×");Assert.assertNotNull("2x chip",c);c.performClick();});
   Thread.sleep(1000);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   long expect=(trim[0]-removed[0])/2;
   long tolerance=Math.max(500,expect/100);
   Assert.assertTrue("a "+trim[0]+" ms trim minus a "+removed[0]+" ms hole at 2x should be about "+expect+" ms, got "+got+" ms (tolerance "+tolerance+")",Math.abs(got-expect)<=tolerance);
  }
 }

 /** The same long project without the split-and-delete step: a cut and 2x speed only. The delete needs a
  *  playhead drag, and on a short fixture the drag lands somewhere the split cannot use, which stops the
  *  test before it ever reaches the export. This one asks the length question on its own. */
 @Test public void longCutAndSpeedKeepsItsLength() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=longFixture(ctx);
  // The long clip is pushed by the workflow before the tests. It used to be optional here, skipped with
  // Assume when it was missing: the run then reported green with four tests that never ran (run
  // 51153176831: "74/74 completed (4 skipped)"). A test that cannot run must fail and say why.
  Assert.assertTrue("no long fixture in this run: the workflow must push long_project.mp4 (got "+in.length()+" bytes)",in.length()>1000000);
  final File out=new File(ctx.getCacheDir(),"longcut_nosplit.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<60&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   MediaMetadataRetriever src=new MediaMetadataRetriever();src.setDataSource(in.getAbsolutePath());
   long srcMs=Long.parseLong(src.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));src.release();
   // Same clamp as above: a 14 s fixture cannot give a 20 s window, and a refused window says nothing
   // about the speed path.
   final long endSec=Math.max(2,(srcMs-10000)/1000);
   final long startSec=Math.min(10,Math.max(0,endSec-2));
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText(String.valueOf(startSec));a.end.setText(String.valueOf(endSec));});
   Thread.sleep(1200);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"2×");Assert.assertNotNull("2x chip",c);c.performClick();});
   Thread.sleep(1000);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   long expect=((endSec-startSec)*1000)/2;
   long tolerance=Math.max(500,expect/100);
   Assert.assertTrue("cut "+startSec+" s to "+endSec+" s at 2x should be about "+expect+" ms, got "+got+" ms",Math.abs(got-expect)<=tolerance);
  }
 }

 /** The same long cut with no speed change: it says whether 7002 comes from the length alone or from the
  *  2x speed effect over a long timeline. */
 @Test public void longCutWithoutSpeedKeepsItsLength() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=longFixture(ctx);
  // The long clip is pushed by the workflow before the tests. It used to be optional here, skipped with
  // Assume when it was missing: the run then reported green with four tests that never ran (run
  // 51153176831: "74/74 completed (4 skipped)"). A test that cannot run must fail and say why.
  Assert.assertTrue("no long fixture in this run: the workflow must push long_project.mp4 (got "+in.length()+" bytes)",in.length()>1000000);
  final File out=new File(ctx.getCacheDir(),"longcut_1x.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<60&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   MediaMetadataRetriever src=new MediaMetadataRetriever();src.setDataSource(in.getAbsolutePath());
   long srcMs=Long.parseLong(src.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));src.release();
   final long endSec=Math.max(20,(srcMs-10000)/1000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText("10");a.end.setText(String.valueOf(endSec));});
   Thread.sleep(1200);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   long expect=(endSec*1000)-10000;
   long tolerance=Math.max(500,expect/100);
   Assert.assertTrue("cut 10 s to "+endSec+" s at 1x should be about "+expect+" ms, got "+got+" ms",Math.abs(got-expect)<=tolerance);
  }
 }

 /** A project that mixes a clip with audio and a clip without. The speed export is the one place the
  *  two are not the same: a timeline with no audio at all stops with 7002, and a timeline that has some
  *  audio is the case that has not been measured. The fixture the workflow pushes decides which clip is
  *  silent, so this test says something about the mixture either way. */
 @Test public void speedOnATimelineWithOneSilentClip() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File talk=stage("h264_aac.mp4"),other=longFixture(ctx);
  Assert.assertTrue("no long fixture in this run (got "+other.length()+" bytes)",other.length()>1000000);
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(talk));uris.add(Uri.fromFile(other));
  final File out=new File(ctx.getCacheDir(),"mixed_speed.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   final long[] total={0};
   onMain(()->{MainActivity a=current(MainActivity.class);total[0]=a.projectMs();});
   Assert.assertTrue("the project should hold both clips, got "+total[0]+" ms",total[0]>30000);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"2×");Assert.assertNotNull("2x chip",c);c.performClick();});
   Thread.sleep(1000);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   long expect=total[0]/2;
   long tolerance=Math.max(700,expect/50);
   Assert.assertTrue("a "+total[0]+" ms project at 2x should be about "+expect+" ms, got "+got+" ms",Math.abs(got-expect)<=tolerance);
  }
 }

 /** The same speed change on a three second window of the same clip. longCutAndSpeedKeepsItsLength stops
  *  with 7002 on a ten second window; this one says whether the speed path fails on the frame rate of the
  *  source or on how much of it the effect has to run through. Nothing about the app changes for it. */
 @Test public void speedOnAShortWindowOfTheLongClip() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=longFixture(ctx);
  Assert.assertTrue("no long fixture in this run (got "+in.length()+" bytes)",in.length()>1000000);
  final File out=new File(ctx.getCacheDir(),"short_speed.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<60&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText("10");a.end.setText("13");});
   Thread.sleep(1200);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"2×");Assert.assertNotNull("2x chip",c);c.performClick();});
   Thread.sleep(1000);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   Assert.assertTrue("3 s at 2x should be about 1500 ms, got "+got+" ms",Math.abs(got-1500)<=500);
  }
 }

 /** The same long cut at 1.5x. Together with the 2x test it says whether the stop follows the output
  *  length or how long the speed effect runs. */
 @Test public void longCutAt15xKeepsItsLength() throws Exception {
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=longFixture(ctx);
  // The long clip is pushed by the workflow before the tests. It used to be optional here, skipped with
  // Assume when it was missing: the run then reported green with four tests that never ran (run
  // 51153176831: "74/74 completed (4 skipped)"). A test that cannot run must fail and say why.
  Assert.assertTrue("no long fixture in this run: the workflow must push long_project.mp4 (got "+in.length()+" bytes)",in.length()>1000000);
  final File out=new File(ctx.getCacheDir(),"longcut_15x.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<60&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   MediaMetadataRetriever src=new MediaMetadataRetriever();src.setDataSource(in.getAbsolutePath());
   long srcMs=Long.parseLong(src.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));src.release();
   final long endSec=Math.max(20,(srcMs-10000)/1000);
   onMain(()->{MainActivity a=current(MainActivity.class);a.start.setText("10");a.end.setText(String.valueOf(endSec));});
   Thread.sleep(1200);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"1.5×");Assert.assertNotNull("1.5x chip",c);c.performClick();});
   Thread.sleep(1000);
   exportTo(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long got=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   long expect=(long)(((endSec*1000)-10000)/1.5f);
   long tolerance=Math.max(600,expect/100);
   Assert.assertTrue("cut 10 s to "+endSec+" s at 1.5x should be about "+expect+" ms, got "+got+" ms",Math.abs(got-expect)<=tolerance);
  }
 }

 /** Presses the app's own export buttons and saves the finished file to the given path. */

/** The one place that reports "the export never finished". It names the test that called it and prints
  * the app's own status, so twenty copies of the same line can never again make a fix land in the wrong
  * test, and improving the message is one edit instead of twenty. */
 private void assertExportFinished(ActivityScenario<MainActivity> s,boolean ready) throws Exception {
  if(ready)return;
  final String[] said={""};
  onMain(()->{MainActivity a=current(MainActivity.class);said[0]=a.status.getText().toString();});
  Assert.fail("export did not finish in "+Thread.currentThread().getStackTrace()[2].getMethodName()+" (app said: "+said[0]+")");
 }

 /** How long to wait for an export, in 500 ms ticks. A short clip finishes in seconds; an eight minute
  *  project on the emulator's software encoder does not, and a fixed 100 s wait called a working export
  *  "did not finish" (run 51103717761, 480 s fixture). The wait follows the project length. */
 private int exportWaitTicks(ActivityScenario<MainActivity> s){
  final long[] project={0};
  onMain(()->{MainActivity a=current(MainActivity.class);project[0]=a.projectMs();});
  return (int)Math.max(200,(project[0]/1000L)*4);
 }


 /** The percentage the status line shows, or -1 when it shows no number yet. */
 private static int pctOf(String s){
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("([0-9]+)٪").matcher(s);
  if(!m.find())return -1;
  StringBuilder b=new StringBuilder();
  for(char ch:m.group(1).toCharArray())b.append((char)('0'+(ch-'0')));
  try{return Integer.parseInt(b.toString());}catch(Exception e){return -1;}
 }

 private void exportTo(ActivityScenario<MainActivity> s,final File out) throws Exception {
  onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
  Thread.sleep(600);
  onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
  boolean ready=false;
  // A five-minute source at 2x is a two-and-a-half-minute export at 1080p, and this emulator runs at about
  // 1.1x realtime: a hundred seconds of waiting was a timeout, not a measurement.
  for(int i=0;i<900&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
  final String[] said={""};
  onMain(()->{MainActivity a=current(MainActivity.class);said[0]=a.status.getText().toString();});
  Assert.assertTrue("export did not finish (app said: "+said[0]+")",ready);
  onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
  long deadline=System.currentTimeMillis()+25000;
  while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
  Thread.sleep(1200);
  Assert.assertTrue("saved file is empty",out.length()>2000);
 }

 /** A cut edit must be saved as a project and come back when the project is reopened. */
 /** حالة الواجهة بدون أي انتظار: ActivityScenario.getState() بيعلّق وقت الانتقال. */
 private static String uiState(MainActivity a){if(a==null)return "null";return (a.isFinishing()?"finishing":"live")+" focus="+a.hasWindowFocus()+" vis="+a.getWindow().getDecorView().getWindowVisibility();}
 @Test public void projectSavesAndReopens() throws Exception {
  android.util.Log.i("MOOCUTMEASURE","STEP 1 stage");
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   android.util.Log.i("MOOCUTMEASURE","STEP 2 pick video");
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   android.util.Log.i("MOOCUTMEASURE","STEP 3 editor open");
   final MainActivity[] act={null};
   onMain(()->{MainActivity a=current(MainActivity.class);act[0]=a;});
   android.util.Log.i("MOOCUTMEASURE","STEP 3b activity held="+(act[0]!=null));
   // move the playhead and cut the start there
   /* الشريط بيتقاس بعد ما يتخطّط فعلاً: تحت حمل الـshard كان العرض بيتقري صفر، فالضغطة تقع على
      الحافة الشمال والسحب ما بيحركش المشغل، والقص يطلع ٦٣٨ مللي بدل ما يعدّي ٨٠٠ — والتست كان
      بيفشل قبل ما يوصل لحفظ المشروع أصلاً. */
   final int[] geo=new int[4];
   for(int i=0;i<40;i++){
     onMain(()->{MainActivity a=current(MainActivity.class);int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
     if(geo[2]>200&&geo[3]>40)break;
     Thread.sleep(250);
   }
   android.util.Log.i("MOOCUTMEASURE","STEP 3c bar geometry "+geo[0]+","+geo[1]+" "+geo[2]+"x"+geo[3]);
   Assert.assertTrue("the trim bar was never laid out ("+geo[2]+"x"+geo[3]+")",geo[2]>200&&geo[3]>40);
   /* مدة المقطع من التطبيق، مش رقم مفترض: red_blue.mp4 مدته ٤ ثواني، و«٨٠٠ مللي» المكتوبة
      بالإيد كانت بتفشل لما السحب يقع على ٦٣٣ من ٤ ثواني — والقص كان حصل فعلاً. */
   final long[] dur={0};
   onMain(()->{dur[0]=act[0].bar.endMs();});
   android.util.Log.i("MOOCUTMEASURE","STEP 3d clip length "+dur[0]+" ms");
   android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   float px=geo[0]+geo[2]*0.5f, py=geo[1]+geo[3]/2f;
   android.util.Log.i("MOOCUTMEASURE","STEP 4 swipe the timeline");
   long t1=android.os.SystemClock.uptimeMillis();
   android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
   dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
   for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px-72f*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
   android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px-72f,py,0);
   up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
   Thread.sleep(700);
   final String[] head={""};
   onMain(()->{head[0]=act[0].timecode.getText().toString();});
   long headSec=0;
   { String first=head[0].split("/")[0].trim(); String[] hm=first.split(":");
     try{ headSec=Long.parseLong(hm[hm.length-1].trim())+(hm.length>1?60L*Long.parseLong(hm[hm.length-2].trim()):0L); }catch(Exception ignored){} }
   android.util.Log.i("MOOCUTMEASURE","STEP 4b clock after the swipe \""+head[0]+"\" = "+headSec+" s");
   /* السؤال الوحيد: البلوك بيوصل للمين ثريد ولا لأ؟ سطر قبله، وسطر جوّاه، وسطر بعده. */
   /* onActivity بيستنى الأكتيفيتي ترجع RESUMED، ووقت التجميد البلوك ما وصلش للمين ثريد أصلًا
      (STEP 5a طلع و5b ما طلعش). runOnMainSync بينفّذ على المين ثريد من غير الشرط ده. */
   android.util.Log.i("MOOCUTMEASURE","STEP 5a before runOnMainSync(click)");
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.util.Log.i("MOOCUTMEASURE","STEP 5b inside runOnMainSync(click)");android.view.View b=findButton(act[0].getWindow().getDecorView(),"قص البداية هنا");Assert.assertNotNull("cut start button",b);b.performClick();});
   android.util.Log.i("MOOCUTMEASURE","STEP 5c after runOnMainSync(click)");
   Thread.sleep(2000);
   final long[] cut={-1};
   /* الحالة اللي الأكتيفيتي وصلت لها بعد السحب: RESUMED ولا لأ؟ ده اللي بيجاوب إذا كانت
      إيماءة النظام سحبت الشاشة من تحت إيدنا. */
   android.util.Log.i("MOOCUTMEASURE","STATE after swipe="+uiState(act[0]));
   android.util.Log.i("MOOCUTMEASURE","STEP 5d before runOnMainSync(startMs)");
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.util.Log.i("MOOCUTMEASURE","STEP 5e inside runOnMainSync(startMs)");cut[0]=act[0].bar.startMs();});
   android.util.Log.i("MOOCUTMEASURE","STEP 5f after runOnMainSync(startMs) cut="+cut[0]);
   /* الحكم على اللي التطبيق عرضه: الساعة على الشاشة قبل الضغط هي المكان اللي المستخدم شايفه،
      والقص لازم يبقى هو هو. مش رقم ثابت مكتوب هنا. */
   /* الساعة بتعرض ثانية صحيحة بالـfloor، فمشغّل على ٦٣٣ مللي بيقرا 00:00 — «الساعة > ٠» مش دليل إن
      المؤشر اتحرك. الدليل هو موضع المؤشر نفسه، والساعة لازم تطابق ثانيته. */
   final long[] ph={-1};
   onMain(()->{ph[0]=act[0].lastHeadMs;});
   android.util.Log.i("MOOCUTMEASURE","STEP 5g playhead "+ph[0]+" ms, clock \""+head[0]+"\" = "+headSec+" s, clip "+dur[0]+" ms");
   Assert.assertTrue("the swipe did not move the playhead off zero (playhead "+ph[0]+" ms, clip "+dur[0]+" ms)",ph[0]>0);
   Assert.assertTrue("the playhead left the clip ("+ph[0]+" of "+dur[0]+" ms)",ph[0]<dur[0]);
   Assert.assertEquals("the clock on screen does not show the playhead's second (playhead "+ph[0]+" ms, clock \""+head[0]+"\")",ph[0]/1000,headSec);
   Assert.assertEquals("the cut is not where the playhead was (playhead "+ph[0]+" ms, start "+cut[0]+" ms)",ph[0],cut[0],60);
   Assert.assertTrue("the cut reached the end of the clip ("+cut[0]+" of "+dur[0]+" ms)",cut[0]<dur[0]-50);
   android.util.Log.i("MOOCUTMEASURE","STEP 6 cut done, go home");
   // go home: the project must be listed
   android.util.Log.i("MOOCUTMEASURE","STEP 6a before runOnMainSync(close) state="+uiState(act[0]));
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View b=findDesc(act[0].getWindow().getDecorView(),"رجوع");Assert.assertNotNull("close button",b);b.performClick();});
   android.util.Log.i("MOOCUTMEASURE","STEP 6b after runOnMainSync(close) state="+uiState(act[0]));
   Thread.sleep(1200);
   android.util.Log.i("MOOCUTMEASURE","STEP 7 home shown, screenshot");
   shot("ui_projects.png");
   final android.view.View[] open={null};
   for(int i=0;i<20&&open[0]==null;i++){Thread.sleep(300);onMain(()->{MainActivity a=current(MainActivity.class);open[0]=findTag(a.getWindow().getDecorView(),"project-card");});}
   Assert.assertNotNull("no saved project on the home screen",open[0]);
   android.util.Log.i("MOOCUTMEASURE","STEP 8 project card found, reopen");
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->open[0].performClick());
   final android.view.View[] again={null};
   for(int i=0;i<40&&again[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);again[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("the project did not reopen",again[0]);
   Thread.sleep(2500);
   final long[] back={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);back[0]=a.bar.startMs();});
   android.util.Log.i("MOOCUTMEASURE","STEP 9 reopened, screenshot");
   shot("ui_project_reopened.png");
   Assert.assertEquals("the saved cut did not come back",cut[0],back[0],60);
  }
 }

 /** A built-in template must change the export: the reels template must make a portrait file. */
 @Test public void templateReachesExportedFile() throws Exception {
  final File in=stage("red_blue.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"tpl.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   openTool(s,"قوالب");
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findShownText(a.getWindow().getDecorView(),"قالب ريلز");Assert.assertNotNull("reels template card on screen",c);c.performClick();});
   Thread.sleep(700);
   final String[] said={""};
   onMain(()->{MainActivity a=current(MainActivity.class);said[0]=a.status.getText().toString();});
   Assert.assertTrue("template was not applied: "+said[0],said[0].contains("ريلز"));
   shot("ui_templates.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f=r.getFrameAtTime(500000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("could not read a frame",f);
   int w=f.getWidth(),h=f.getHeight();f.recycle();
   Assert.assertTrue("the reels template did not make a portrait file: "+w+"x"+h,h>w);
  }
 }

 /** Typing a title must put bright text pixels on the exported frame. */
 @Export @Test public void titleReachesExportedFile() throws Exception {
  final File in=stage("red_blue.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"titled.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View t=findDesc(a.getWindow().getDecorView(),"نص");Assert.assertNotNull("text tool",t);t.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.widget.EditText e=titleField(a.getWindow().getDecorView());Assert.assertNotNull("title field",e);e.setText("اختبار العنوان");});
   Thread.sleep(400);
   shot("ui_title.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("could not read a frame",f);
   int w=f.getWidth(),h=f.getHeight(),bright=0;
   for(int y=0;y<h/3;y+=2)for(int x=0;x<w;x+=2){int p=f.getPixel(x,y);int l=(((p>>16)&255)*299+((p>>8)&255)*587+(p&255)*114)/1000;if(l>200)bright++;}
   f.recycle();
   Assert.assertTrue("no title text in the top of the exported frame (bright pixels: "+bright+")",bright>60);
  }
 }

 /** Caption cue with edited timing must show only inside its window in the exported file. Cues are injected (no ASR model on the emulator). */
 @Export @Test public void captionTimingReachesExportedFile() throws Exception {
  final File in=stage("red_blue.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"captioned.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   final CaptionOverlay.Cue[] cue={null};
   onMain(()->{MainActivity a=current(MainActivity.class);try{
    java.lang.reflect.Method rm=MainActivity.class.getDeclaredMethod("range");rm.setAccessible(true);Object r=rm.invoke(a);
    long st=r.getClass().getField("startMs").getLong(r),en=r.getClass().getField("endMs").getLong(r);
    java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);
    java.util.List<CaptionOverlay.Cue> l=new java.util.ArrayList<>();cue[0]=new CaptionOverlay.Cue(200,1200,"اختبار الكابشن");l.add(cue[0]);cf.set(a,l);
    java.lang.reflect.Field f1=MainActivity.class.getDeclaredField("captionStart");f1.setAccessible(true);f1.setLong(a,st);
    java.lang.reflect.Field f2=MainActivity.class.getDeclaredField("captionEnd");f2.setAccessible(true);f2.setLong(a,en);
    cue[0].startMs=2400;cue[0].endMs=3700;
    java.lang.reflect.Field rf=MainActivity.class.getDeclaredField("captionReview");rf.setAccessible(true);((android.widget.EditText)rf.get(a)).setText("اختبار الكابشن");
   }catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(400);
   openTool(s,"كابشن");
   Thread.sleep(600);shot("ui_caption_cue.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap early=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST);
   android.graphics.Bitmap inside=r.getFrameAtTime(3000000,MediaMetadataRetriever.OPTION_CLOSEST);r.release();
   Assert.assertNotNull(early);Assert.assertNotNull(inside);
   int be=brightCount(early),bi=brightCount(inside);
   android.util.Log.i("MOOCUTMEASURE","caption timing: bright outside="+be+" inside="+bi);
   // The frame outside the cue is the control: a bright frame everywhere would pass a margin of 60 and say
   // nothing about the caption.
   Assert.assertTrue("the caption did not change the frame by a margin: "+be+" outside, "+bi+" inside",bi>be+60&&bi>be*2);
  }
 }

 /** Pixels whose brightness moved between two frames of the same moment, counted twice: inside the
  *  band a caption is drawn in, and outside it. The outside count is the control: motion and encoding
  *  noise land there too, so a caption that is really there has to beat its own background. */
 private static int changedPixels(android.graphics.Bitmap a,android.graphics.Bitmap b,boolean band){
  int w=Math.min(a.getWidth(),b.getWidth()),h=Math.min(a.getHeight(),b.getHeight());
  int from=band?(int)(h*0.70):0,to=band?h:(int)(h*0.70),n=0;
  for(int y=from;y<to;y+=2)for(int x=0;x<w;x+=2){
   int p=a.getPixel(x,y),q=b.getPixel(x,y);
   int la=(((p>>16)&255)*299+((p>>8)&255)*587+(p&255)*114)/1000;
   int lb=(((q>>16)&255)*299+((q>>8)&255)*587+(q&255)*114)/1000;
   if(Math.abs(la-lb)>40)n++;
  }
  return n;
 }

 private static int brightCount(android.graphics.Bitmap f){int w=f.getWidth(),h=f.getHeight(),n=0;for(int y=0;y<h;y+=2)for(int x=0;x<w;x+=2){int p=f.getPixel(x,y);int l=(((p>>16)&255)*299+((p>>8)&255)*587+(p&255)*114)/1000;if(l>200)n++;}return n;}

 /** Home shows saved projects as a grid of cards with a real thumbnail from the video. */
 @Test public void homeShowsProjectGridWithThumbnails() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   onMain(()->{MainActivity a=current(MainActivity.class);a.saveProject();android.view.View b=findDesc(a.getWindow().getDecorView(),"رجوع");Assert.assertNotNull("back",b);b.performClick();});
   boolean thumb=false;
   for(int i=0;i<20&&!thumb;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findTag(a.getWindow().getDecorView(),"project-card");if(c!=null){android.widget.ImageView iv=firstImage(c);v[0]=iv!=null&&iv.getDrawable()!=null;}});thumb=v[0];}
   Assert.assertTrue("project card with a thumbnail not shown",thumb);
   shot("ui_home_grid.png");
  }
 }
 private static android.view.View findTag(android.view.View v,String t){
  if(t.equals(v.getTag()))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findTag(g.getChildAt(i),t);if(r!=null)return r;}}
  return null;
 }
 private static android.widget.ImageView firstImage(android.view.View v){
  if(v instanceof android.widget.ImageView)return (android.widget.ImageView)v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.widget.ImageView r=firstImage(g.getChildAt(i));if(r!=null)return r;}}
  return null;
 }

 /** Home tabs switch panes; template and tool cards exist and starting one opens the picker flow. */
 @Test public void homeTabsShowTemplatesAndTools() throws Exception {
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findTag(a.getWindow().getDecorView(),"home-tab-1");Assert.assertNotNull("templates tab",b);b.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findTag(a.getWindow().getDecorView(),"template-card");Assert.assertNotNull("template card",c);Assert.assertTrue("template card shown",c.isShown());});
   shot("ui_tab_templates.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findTag(a.getWindow().getDecorView(),"home-tab-2");Assert.assertNotNull("tools tab",b);b.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findTag(a.getWindow().getDecorView(),"tool-card");Assert.assertNotNull("tool card",c);Assert.assertTrue("tool card shown",c.isShown());});
   shot("ui_tab_tools.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findTag(a.getWindow().getDecorView(),"home-tab-0");b.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);Assert.assertNotNull("new project button shown",findShownText(a.getWindow().getDecorView(),"مشروع جديد"));});
  }
 }


 /** Tool-card flow: arm a tool, deliver a picked video, the tool panel must open on its own. */
 @Test public void toolCardFlowOpensPanelAfterPick() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.armTool(3);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   android.view.View[] f={null};
   for(int i=0;i<40&&f[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);f[0]=findShownText(a.getWindow().getDecorView(),"أبيض وأسود");});}
   Assert.assertNotNull("filter panel did not open after picking a video",f[0]);
   shot("ui_tool_flow.png");
  }
 }

 /** Template flow: arm a template, deliver a picked video, the editor opens with the template applied. */
 @Test public void templateCardFlowAppliesAfterPick() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.armTemplate(0);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   android.view.View[] f={null};
   for(int i=0;i<40&&f[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);f[0]=findShownText(a.getWindow().getDecorView(),"تصدير");});}
   Assert.assertNotNull("editor did not open",f[0]);
   Thread.sleep(2000);
   shot("ui_template_flow.png");
  }
 }


 /** Real card tap: tapping a tool card and a template card must request a video, then open the tool / apply the template. */
 @Test public void tappingCardsRequestsVideoThenOpens() throws Exception {
  final File in=stage("red_blue.mp4");
  MainActivity.swallowPick=true;
  try {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   MainActivity.lastPickIntent=null;
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findTag(a.getWindow().getDecorView(),"home-tool-card");Assert.assertNotNull("home tools grid",c);c.performClick();});
   Thread.sleep(500);
   Assert.assertNotNull("tool card tap did not request a video",MainActivity.lastPickIntent);
   Assert.assertEquals("tap opens the in-app gallery",GalleryActivity.class.getName(),MainActivity.lastPickIntent.getComponent().getClassName());
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   android.view.View[] f={null};
   for(int i=0;i<40&&f[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);f[0]=(a.trimStartRow!=null&&a.trimStartRow.isShown())?a.trimStartRow:null;});}
   Assert.assertNotNull("trim panel did not open after tool card tap + pick",f[0]);
   shot("ui_card_tap_tool.png");
  } finally {MainActivity.swallowPick=false;}
  MainActivity.swallowPick=true;
  try {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   MainActivity.lastPickIntent=null;
   onMain(()->{MainActivity a=current(MainActivity.class);findTag(a.getWindow().getDecorView(),"home-tab-1").performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findTag(a.getWindow().getDecorView(),"template-card");Assert.assertNotNull(c);c.performClick();});
   Thread.sleep(500);
   Assert.assertNotNull("template card tap did not request a video",MainActivity.lastPickIntent);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   android.view.View[] f={null};
   for(int i=0;i<40&&f[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);f[0]=findShownText(a.getWindow().getDecorView(),"تصدير");});}
   Assert.assertNotNull("editor did not open after template card tap + pick",f[0]);
   Thread.sleep(2000);
   shot("ui_card_tap_template.png");
  } finally {MainActivity.swallowPick=false;}
 }


 /** A fresh install has no projects: the home must say so instead of showing a blank area. */
 @Test public void emptyHomeShowsHint() throws Exception {
  android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  for(ProjectStore.Project q:ProjectStore.list(ctx))ProjectStore.delete(ctx,q.id);
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   android.view.View[] f={null};
   onMain(()->{MainActivity a=current(MainActivity.class);f[0]=findShownText(a.getWindow().getDecorView(),"لسه مفيش مشاريع");});
   shot("ui_home_empty.png");
   final String[] dbg={""};
   onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field pf=MainActivity.class.getDeclaredField("projectList");pf.setAccessible(true);android.widget.LinearLayout pl=(android.widget.LinearLayout)pf.get(a);dbg[0]="children="+pl.getChildCount()+" size="+pl.getWidth()+"x"+pl.getHeight()+" shown="+pl.isShown();if(pl.getChildCount()>0){android.view.View c=pl.getChildAt(0);dbg[0]+=" c0="+c.getClass().getSimpleName()+" "+c.getWidth()+"x"+c.getHeight()+" vis="+c.getVisibility()+" txt="+(c instanceof android.widget.TextView?((android.widget.TextView)c).getText():"");}}catch(Exception e){dbg[0]="refl "+e;}});
   Assert.assertNotNull("empty-state hint not visible: "+dbg[0],f[0]);
  }
 }


 /** Cold start with a saved project: the grid must already show it, without opening and closing the editor. */
 @Test public void coldStartShowsSavedProjects() throws Exception {
  final File in=stage("red_blue.mp4");
  android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  for(ProjectStore.Project q:ProjectStore.list(ctx))ProjectStore.delete(ctx,q.id);
  ProjectStore.Project p=new ProjectStore.Project();p.id="cold1";p.name="مشروع 7";p.uri=Uri.fromFile(in).toString();p.musicUri="";p.durationMs=4000;p.startMs=0;p.endMs=4000;
  ProjectStore.save(ctx,p);
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2500);
   android.view.View[] f={null};
   onMain(()->{MainActivity a=current(MainActivity.class);f[0]=findTag(a.getWindow().getDecorView(),"project-card");});
   shot("ui_home_cold_start.png");
   Assert.assertNotNull("saved project not shown on cold start",f[0]);
  }
  ProjectStore.delete(ctx,"cold1");
 }


 /** In-app gallery: a video in MediaStore shows as a thumbnail cell, and tapping it returns that video's uri. */
 @Test public void galleryShowsVideoAndReturnsIt() throws Exception {
  final File in=stage("red_blue.mp4");
  android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  InstrumentationRegistry.getInstrumentation().getUiAutomation().grantRuntimePermission(ctx.getPackageName(),android.os.Build.VERSION.SDK_INT>=33?"android.permission.READ_MEDIA_VIDEO":"android.permission.READ_EXTERNAL_STORAGE");
  android.content.ContentValues cv=new android.content.ContentValues();
  cv.put(android.provider.MediaStore.Video.Media.DISPLAY_NAME,"gallery_test_"+System.currentTimeMillis()+".mp4");
  cv.put(android.provider.MediaStore.Video.Media.MIME_TYPE,"video/mp4");
  cv.put(android.provider.MediaStore.Video.Media.RELATIVE_PATH,"Movies/moocut-test");
  Uri mu=ctx.getContentResolver().insert(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,cv);
  Assert.assertNotNull("could not insert test video into MediaStore",mu);
  try(java.io.OutputStream o=ctx.getContentResolver().openOutputStream(mu);java.io.InputStream is=new java.io.FileInputStream(in)){byte[] buf=new byte[65536];int n;while((n=is.read(buf))>0)o.write(buf,0,n);}
  try(ActivityScenario<GalleryActivity> s=ActivityScenario.launchActivityForResult(GalleryActivity.class)){
   android.view.View[] f={null};
   for(int i=0;i<30&&f[0]==null;i++){Thread.sleep(500);onMain(()->{GalleryActivity a=current(GalleryActivity.class);f[0]=findTag(a.getWindow().getDecorView(),"gallery-item");});}
   Assert.assertNotNull("gallery shows no video cell",f[0]);
   Thread.sleep(2500);
   shot("ui_gallery.png");
   onMain(()->{GalleryActivity a=current(GalleryActivity.class);findTag(a.getWindow().getDecorView(),"gallery-item").performClick();});
   Thread.sleep(400);
   onMain(()->{GalleryActivity a=current(GalleryActivity.class);android.view.View n=findTag(a.getWindow().getDecorView(),"gallery-next");Assert.assertNotNull("confirm button",n);n.performClick();});
   Thread.sleep(800);
   android.app.Instrumentation.ActivityResult r=s.getResult();
   Assert.assertEquals(Activity.RESULT_OK,r.getResultCode());
   Assert.assertNotNull("gallery returned no uri",r.getResultData().getData());
   Assert.assertTrue("returned uri is a MediaStore video",r.getResultData().getData().toString().contains("/media/"));
  } finally {ctx.getContentResolver().delete(mu,null,null);}
 }


 private static void collectTagged(android.view.View v,String tag,java.util.ArrayList<android.view.View> out){
  if(tag.equals(v.getTag()))out.add(v);
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)collectTagged(g.getChildAt(i),tag,out);}
 }

 /** Large library: 300 videos in the media library must list and get thumbnails within a few seconds. */
 @Test public void galleryHandles300VideosFast() throws Exception {
  final File in=stage("red_blue.mp4");
  android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  InstrumentationRegistry.getInstrumentation().getUiAutomation().grantRuntimePermission(ctx.getPackageName(),android.os.Build.VERSION.SDK_INT>=33?"android.permission.READ_MEDIA_VIDEO":"android.permission.READ_EXTERNAL_STORAGE");
  java.util.ArrayList<Uri> made=new java.util.ArrayList<>();
  byte[] data=java.nio.file.Files.readAllBytes(in.toPath());
  try{
   for(int i=0;i<300;i++){
    android.content.ContentValues cv=new android.content.ContentValues();
    cv.put(android.provider.MediaStore.Video.Media.DISPLAY_NAME,"perf_"+System.currentTimeMillis()+"_"+i+".mp4");
    cv.put(android.provider.MediaStore.Video.Media.MIME_TYPE,"video/mp4");
    cv.put(android.provider.MediaStore.Video.Media.RELATIVE_PATH,"Movies/moocut-perf");
    Uri mu=ctx.getContentResolver().insert(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,cv);
    Assert.assertNotNull(mu);made.add(mu);
    try(java.io.OutputStream o=ctx.getContentResolver().openOutputStream(mu)){o.write(data);}
   }
   long t0=System.currentTimeMillis();
   {ActivityScenario<GalleryActivity> s=trackLaunch(ActivityScenario.launch(GalleryActivity.class));
    long firstCells=-1,allThumbs=-1;int[] cnt={0,0};
    for(int i=0;i<120&&allThumbs<0;i++){
     Thread.sleep(250);
     onMain(()->{GalleryActivity a=current(GalleryActivity.class);java.util.ArrayList<android.view.View> cells=new java.util.ArrayList<>();collectTagged(a.getWindow().getDecorView(),"gallery-item",cells);cnt[0]=cells.size();int th=0;for(android.view.View c:cells){android.view.ViewGroup g=(android.view.ViewGroup)c;android.widget.ImageView iv=(android.widget.ImageView)g.getChildAt(0);if(iv.getDrawable()!=null)th++;}cnt[1]=th;});
     if(firstCells<0&&cnt[0]>0)firstCells=System.currentTimeMillis()-t0;
     if(cnt[0]>=300&&cnt[1]>=300)allThumbs=System.currentTimeMillis()-t0;
    }
    shot("ui_gallery_300.png");
    Assert.assertEquals("cells listed",300,cnt[0]);
    android.util.Log.i("moocut-perf","cells at "+firstCells+" ms, all thumbs at "+allThumbs+" ms, thumbs now "+cnt[1]);
    Assert.assertTrue("grid shows quickly: "+firstCells+" ms",firstCells>=0&&firstCells<4000);
    Assert.assertTrue("all 300 thumbnails within 30 s, got "+cnt[1]+" after "+allThumbs,allThumbs>=0);
    java.nio.file.Files.write(new File(ctx.getCacheDir(),"perf.txt").toPath(),("cells_ms="+firstCells+" thumbs_ms="+allThumbs).getBytes());
    InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand("sh -c 'echo cells_ms="+firstCells+" thumbs_ms="+allThumbs+" > /sdcard/Download/gallery_perf.txt'").close();
   }
  } finally {for(Uri u:made)try{ctx.getContentResolver().delete(u,null,null);}catch(Exception ignored){}}
 }


 private static long durOf(android.content.Context ctx,Uri u){
  try{MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(ctx,u);long d=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();return d;}catch(Exception e){return -1;}
 }

 /** Multi-select: two videos picked in a given order come back in that same order. */
 @Test public void galleryMultiSelectReturnsInOrder() throws Exception {
  final File a=stage("red_blue.mp4"),b=stage("green_bg.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  InstrumentationRegistry.getInstrumentation().getUiAutomation().grantRuntimePermission(ctx.getPackageName(),android.os.Build.VERSION.SDK_INT>=33?"android.permission.READ_MEDIA_VIDEO":"android.permission.READ_EXTERNAL_STORAGE");
  java.util.ArrayList<Uri> made=new java.util.ArrayList<>();
  for(File f:new File[]{a,b}){
   android.content.ContentValues cv=new android.content.ContentValues();
   cv.put(android.provider.MediaStore.Video.Media.DISPLAY_NAME,"multi_"+System.currentTimeMillis()+"_"+f.getName());
   cv.put(android.provider.MediaStore.Video.Media.MIME_TYPE,"video/mp4");
   cv.put(android.provider.MediaStore.Video.Media.RELATIVE_PATH,"Movies/moocut-test");
   Uri mu=ctx.getContentResolver().insert(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,cv);
   Assert.assertNotNull(mu);made.add(mu);
   try(java.io.OutputStream o=ctx.getContentResolver().openOutputStream(mu);java.io.InputStream is=new java.io.FileInputStream(f)){byte[] buf=new byte[65536];int n;while((n=is.read(buf))>0)o.write(buf,0,n);}
  }
  try{
   // Which file sits in which cell is not fixed - the grid sorts by date, and assuming the order made this
   // test report the wrong clip. The app is asked instead: pick the second cell alone and keep what it returns.
   Uri secondCellFile=null;
   try(ActivityScenario<GalleryActivity> s=ActivityScenario.launchActivityForResult(GalleryActivity.class)){
    final java.util.ArrayList<android.view.View> cells=new java.util.ArrayList<>();
    for(int i=0;i<30&&cells.size()<2;i++){Thread.sleep(500);cells.clear();onMain(()->{GalleryActivity x=current(GalleryActivity.class);collectTagged(x.getWindow().getDecorView(),"gallery-item",cells);});}
    Assert.assertTrue("need two cells, got "+cells.size(),cells.size()>=2);
    Thread.sleep(2500);
    onMain(()->{GalleryActivity x=current(GalleryActivity.class);cells.get(1).performClick();});
    Thread.sleep(500);
    onMain(()->{GalleryActivity x=current(GalleryActivity.class);findTag(x.getWindow().getDecorView(),"gallery-next").performClick();});
    Thread.sleep(800);
    android.app.Instrumentation.ActivityResult r=s.getResult();
    Assert.assertEquals(Activity.RESULT_OK,r.getResultCode());
    java.util.ArrayList<Uri> one=r.getResultData().getParcelableArrayListExtra(GalleryActivity.EXTRA_URIS);
    Assert.assertNotNull("no list came back",one);
    Assert.assertEquals("one tap should return one video",1,one.size());
    secondCellFile=one.get(0);
   }
   try(ActivityScenario<GalleryActivity> s=ActivityScenario.launchActivityForResult(GalleryActivity.class)){
    final java.util.ArrayList<android.view.View> cells=new java.util.ArrayList<>();
    for(int i=0;i<30&&cells.size()<2;i++){Thread.sleep(500);cells.clear();onMain(()->{GalleryActivity x=current(GalleryActivity.class);collectTagged(x.getWindow().getDecorView(),"gallery-item",cells);});}
    Assert.assertTrue("need two cells, got "+cells.size(),cells.size()>=2);
    Thread.sleep(2500);
    onMain(()->{GalleryActivity x=current(GalleryActivity.class);cells.get(1).performClick();});
    Thread.sleep(300);
    onMain(()->{GalleryActivity x=current(GalleryActivity.class);cells.get(0).performClick();});
    Thread.sleep(500);
    final String[] label={""};
    onMain(()->{GalleryActivity x=current(GalleryActivity.class);android.widget.TextView n=(android.widget.TextView)findTag(x.getWindow().getDecorView(),"gallery-next");label[0]=n.getText().toString();});
    shot("ui_gallery_multi.png");
    Assert.assertTrue("confirm button should say two were picked, said "+label[0],label[0].contains("2"));
    onMain(()->{GalleryActivity x=current(GalleryActivity.class);findTag(x.getWindow().getDecorView(),"gallery-next").performClick();});
    Thread.sleep(800);
    android.app.Instrumentation.ActivityResult r=s.getResult();
    Assert.assertEquals(Activity.RESULT_OK,r.getResultCode());
    java.util.ArrayList<Uri> back=r.getResultData().getParcelableArrayListExtra(GalleryActivity.EXTRA_URIS);
    Assert.assertNotNull("no list came back",back);
    Assert.assertEquals("two videos should come back",2,back.size());
    // The second cell was tapped first, so its file must be first in the list.
    Assert.assertEquals("the list must follow the tap order: the second cell was tapped first",secondCellFile,back.get(0));
    Assert.assertNotEquals("both entries are the same file",back.get(0),back.get(1));
   }
  } finally {for(Uri u:made)try{ctx.getContentResolver().delete(u,null,null);}catch(Exception ignored){}}
 }

 /** Several picked videos open as separate clips; nothing is joined into one file first. */
 @Test public void pickedVideosStaySeparateClips() throws Exception {
  final File a=stage("h264_aac.mp4"),b=stage("green_bg.mp4"),c=stage("red_blue.mp4");
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));uris.add(Uri.fromFile(c));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   final long[] total={0};final long[] first={0};
   onMain(()->{MainActivity x=current(MainActivity.class);total[0]=x.projectMs();first[0]=x.totalDurationMs();});
   Assert.assertEquals("project length = the three clips\u2019 own lengths",durationOf(a)+durationOf(b)+durationOf(c),total[0],1500);
   Assert.assertEquals("the editor opens on the first clip, not on a joined file",durationOf(a),first[0],700);
   openClipsTool(s);
   onMain(()->{MainActivity x=current(MainActivity.class);Assert.assertNotNull("clips panel summary",findShownText(x.getWindow().getDecorView(),"مدة المشروع"));});
   shot("ui_clips_panel.png");
  }
 }

 /** Deleting one clip removes exactly that clip from the exported file. */
 @Test public void deletingAClipShortensTheExportedFile() throws Exception {
  final File a=stage("h264_aac.mp4"),b=stage("green_bg.mp4"),c=stage("red_blue.mp4");
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"clips_deleted.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));uris.add(Uri.fromFile(c));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   openClipsTool(s);
   onMain(()->{MainActivity x=current(MainActivity.class);android.view.View d=findDesc(x.getWindow().getDecorView(),"حذف المقطع 2");Assert.assertNotNull("delete button for clip 2",d);d.performClick();});
   Thread.sleep(2000);
   final int[] n={0};final long[] total={0};
   onMain(()->{MainActivity x=current(MainActivity.class);n[0]=x.clipCount();total[0]=x.projectMs();});
   Assert.assertEquals("one clip should be gone",2,n[0]);
   Assert.assertEquals("remaining length = the two clips that were kept",durationOf(a)+durationOf(c),total[0],1200);
   shot("ui_clips_deleted.png");
   saveExport(s,out);
   Assert.assertEquals("exported file must lose the deleted clip",durationOf(a)+durationOf(c),durationOf(out),900);
  }
 }

 /** Reordering clips changes the order inside the exported file. */
 @Test public void reorderingClipsChangesTheExportedOrder() throws Exception {
  final File a=stage("red_blue.mp4"),b=stage("green_bg.mp4");
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"clips_reordered.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   openClipsTool(s);
   onMain(()->{MainActivity x=current(MainActivity.class);android.view.View u=findDesc(x.getWindow().getDecorView(),"تقديم المقطع 2");Assert.assertNotNull("move clip 2 up",u);u.performClick();});
   Thread.sleep(1500);
   shot("ui_clips_reordered.png");
   saveExport(s,out);
   Assert.assertEquals("reordering must not change the length",durationOf(a)+durationOf(b),durationOf(out),900);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   Bitmap f=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("no frame at 1 s in the reordered export",f);
   double red=0,green=0;int n=0;
   for(int x=f.getWidth()/10;x<f.getWidth();x+=Math.max(1,f.getWidth()/10))for(int y=f.getHeight()/10;y<f.getHeight();y+=Math.max(1,f.getHeight()/10)){int px=f.getPixel(x,y);red+=(px>>16)&255;green+=(px>>8)&255;n++;}
   red/=Math.max(1,n);green/=Math.max(1,n);
   Assert.assertTrue("the exported file must start with the green clip after the move (mean red "+red+", mean green "+green+")",green>red+40);
  }
 }

 /** Clips of different sizes and audio open as clips and export together in order. */
 @Test public void clipsWithDifferentSizesExport() throws Exception {
  final File a=stage("h264_aac.mp4"),b=stage("portrait_noaudio.mp4");
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"clips_mixed.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   shot("ui_clips_mixed.png");
   saveExport(s,out);
   Assert.assertEquals("two clips of different sizes keep both their lengths",durationOf(a)+durationOf(b),durationOf(out),900);
   android.media.MediaExtractor ex=new android.media.MediaExtractor();ex.setDataSource(out.getAbsolutePath());
   boolean hasAudio=false,hasVideo=false;
   for(int t=0;t<ex.getTrackCount();t++){String m=ex.getTrackFormat(t).getString(android.media.MediaFormat.KEY_MIME);if(m.startsWith("audio/"))hasAudio=true;if(m.startsWith("video/"))hasVideo=true;}
   ex.release();
   Assert.assertTrue("exported file has no video",hasVideo);
   Assert.assertTrue("exported file lost the audio of the first clip",hasAudio);
  }
 }

 /** Picks a list of videos through the real pick result and waits for the clips to open. */
 /** The open clip's own volume reaches the exported file: mute removes the sound. */
 @Test public void mutingTheOpenClipRemovesTheSoundFromTheExport() throws Exception {
  final File a=stage("h264_aac.mp4");
  Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"clip_muted.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   onMain(()->{MainActivity x=current(MainActivity.class);x.setClipVolume(0);Assert.assertEquals("clip volume must be mute",0,x.clipVolumeOf(0));});
   Thread.sleep(500);
   shot("ui_clip_volume_mute.png");
   saveExport(s,out);
   Assert.assertFalse("a muted clip must export with no audio track",hasAudio(out));
  }
 }

 /** Half volume keeps the audio track and does not break the export. */
 @Test public void halfVolumeClipStillExportsItsSound() throws Exception {
  final File a=stage("h264_aac.mp4");
  Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"clip_half.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   onMain(()->{MainActivity x=current(MainActivity.class);x.setClipVolume(1);Assert.assertEquals("clip volume must be half",1,x.clipVolumeOf(0));});
   Thread.sleep(500);
   saveExport(s,out);
   Assert.assertTrue("half volume must keep the audio track",hasAudio(out));
  }
 }

 /** Volume is per clip: muting the first clip must not silence the second one. */
 @Test public void mutingOneClipKeepsTheOtherClipsSound() throws Exception {
  final File a=stage("h264_aac.mp4"),b=stage("odd_dims.mp4");
  Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"clips_one_muted.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   onMain(()->{MainActivity x=current(MainActivity.class);x.openClipForTest(0);x.setClipVolume(0);Assert.assertEquals(0,x.clipVolumeOf(0));Assert.assertEquals("the other clip keeps its own volume",2,x.clipVolumeOf(1));});
   Thread.sleep(800);
   saveExport(s,out);
   Assert.assertTrue("the second clip's sound must survive muting the first one",hasAudio(out));
  }
 }

 /** A caption on the second clip must land on the second clip in the exported file, not at 0 s. */
 @Test public void captionsReachTheSecondClipOfAProject() throws Exception {
  final File a=stage("red_blue.mp4"),b=stage("green_bg.mp4");
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"clips_captioned.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   onMain(()->{MainActivity x=current(MainActivity.class);x.openClipForTest(1);});
   Thread.sleep(1500);
   onMain(()->{MainActivity x=current(MainActivity.class);try{
    java.lang.reflect.Method rm=MainActivity.class.getDeclaredMethod("range");rm.setAccessible(true);Object r=rm.invoke(x);
    long st=r.getClass().getField("startMs").getLong(r),en=r.getClass().getField("endMs").getLong(r);
    java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);
    java.util.List<CaptionOverlay.Cue> l=new java.util.ArrayList<>();l.add(new CaptionOverlay.Cue(500,1500,"اختبار الكابشن"));cf.set(x,l);
    java.lang.reflect.Field f1=MainActivity.class.getDeclaredField("captionStart");f1.setAccessible(true);f1.setLong(x,st);
    java.lang.reflect.Field f2=MainActivity.class.getDeclaredField("captionEnd");f2.setAccessible(true);f2.setLong(x,en);
    java.lang.reflect.Field rf=MainActivity.class.getDeclaredField("captionReview");rf.setAccessible(true);((android.widget.EditText)rf.get(x)).setText("اختبار الكابشن");
   }catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(400);
   saveExport(s,out);
   Assert.assertEquals("both clips must be in the file",durationOf(a)+durationOf(b),durationOf(out),900);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap before=r.getFrameAtTime(4200000,MediaMetadataRetriever.OPTION_CLOSEST);
   android.graphics.Bitmap inside=r.getFrameAtTime(5000000,MediaMetadataRetriever.OPTION_CLOSEST);r.release();
   Assert.assertNotNull(before);Assert.assertNotNull(inside);
   int bb=brightCount(before),bi=brightCount(inside);
   // A second export of the same project with the cues cleared: comparing 4.2 s with 5.0 s of one file
   // compares two different pictures, so the difference cannot be pinned on the caption.
   final File plain=new File(app.getCacheDir(),"secondclip_nocaption.mp4");plain.delete();
   onMain(()->{MainActivity x=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);((java.util.List)cf.get(x)).clear();}catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(400);
   saveExport(s,plain);
   MediaMetadataRetriever r2=new MediaMetadataRetriever();r2.setDataSource(plain.getAbsolutePath());
   android.graphics.Bitmap insidePlain=r2.getFrameAtTime(5000000,MediaMetadataRetriever.OPTION_CLOSEST);r2.release();
   Assert.assertNotNull("could not decode the second clip without a caption",insidePlain);
   int inBand=changedPixels(inside,insidePlain,true),outBand=changedPixels(inside,insidePlain,false);
   android.util.Log.i("MOOCUTMEASURE","second clip caption: bright 4.2s="+bb+" 5.0s="+bi+" bandDiff="+inBand+" outsideDiff="+outBand);
   // The second export is the same project at the same moment with the cues cleared, so the band has to
   // beat the rest of its own frame: measured 2893 against 0. The bright count across two different moments
   // of a moving match (0 and 986 here) cannot carry that claim.
   Assert.assertTrue("the caption must be in the band of the second clip (band "+inBand+", outside "+outBand+")",
     inBand>5*Math.max(1,outBand)+300);
  }
 }

 /** Captions must stay in step when the whole project is exported faster. */
 /** A 15 fps source cannot take a speed change (media3 stalls, muxer 7002): the app must say so instead of hanging. */
 @Test public void lowFrameRateRefusesSpeedWithAClearMessage() throws Exception {
  final File in=stage("red_blue.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);try{
    java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);
    java.util.List<CaptionOverlay.Cue> l=new java.util.ArrayList<>();l.add(new CaptionOverlay.Cue(2000,3000,"اختبار الكابشن"));cf.set(a,l);
    java.lang.reflect.Method rm=MainActivity.class.getDeclaredMethod("range");rm.setAccessible(true);Object r=rm.invoke(a);
    long st=r.getClass().getField("startMs").getLong(r),en=r.getClass().getField("endMs").getLong(r);
    java.lang.reflect.Field f1=MainActivity.class.getDeclaredField("captionStart");f1.setAccessible(true);f1.setLong(a,st);
    java.lang.reflect.Field f2=MainActivity.class.getDeclaredField("captionEnd");f2.setAccessible(true);f2.setLong(a,en);
    java.lang.reflect.Field rf=MainActivity.class.getDeclaredField("captionReview");rf.setAccessible(true);((android.widget.EditText)rf.get(a)).setText("اختبار الكابشن");
    java.lang.reflect.Field sf=MainActivity.class.getDeclaredField("speedSpin");sf.setAccessible(true);((android.widget.Spinner)sf.get(a)).setSelection(3);
   }catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(2500);
   final String[] st={"",""};
   onMain(()->{MainActivity a=current(MainActivity.class);st[0]=a.statusText();st[1]=a.lastExportError;});
   Assert.assertTrue("expected a clear frame-rate message, got: "+st[0]+" | "+st[1],st[0].contains("فريم في التانية"));
   Assert.assertTrue("no export should have started: "+st[1],st[1]==null||st[1].isEmpty());
  }
 }

 private void pickClips(ActivityScenario<MainActivity> s,final java.util.ArrayList<Uri> uris) throws Exception {
  Thread.sleep(1500);
  onMain(()->{MainActivity x=current(MainActivity.class);android.content.Intent i=new android.content.Intent().setData(uris.get(0)).putParcelableArrayListExtra(GalleryActivity.EXTRA_URIS,uris);x.onActivityResult(10,Activity.RESULT_OK,i);});
  long deadline=System.currentTimeMillis()+180000;
  final int[] n={0};final String[] st={""};
  while(System.currentTimeMillis()<deadline&&n[0]<uris.size()){
   Thread.sleep(700);
   onMain(()->{MainActivity x=current(MainActivity.class);n[0]=x.clipCount();st[0]=x.statusText();});
   if(st[0].contains("فشل")||st[0].contains("مش مقروء"))break;
  }
  Assert.assertEquals("picked videos should open as separate clips (status: "+st[0]+")",uris.size(),n[0]);
  Thread.sleep(1500);
 }
 private void openClipsTool(ActivityScenario<MainActivity> s) throws Exception {
  openTool(s,"مقاطع");
  Thread.sleep(1200);
 }
 /** Exports through the real buttons and saves the result to a file this test can inspect. */
 /** The frame at [ms] of [f]. Milliseconds, and the name says so: the old name took milliseconds and
  *  multiplied by 1000 inside, and a test asked it for 750000 meaning 0.75 s, got the last frame of a four
  *  second file, and passed on encoder noise. A time past the end of the file now fails loudly instead of
  *  quietly answering with the wrong frame. */
 private android.graphics.Bitmap frameAtMillis(File f,long ms) throws Exception {
  MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(f.getAbsolutePath());
  long dur=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
  Assert.assertTrue("asked for the frame at "+ms+" ms but "+f.getName()+" is only "+dur+" ms long",ms>=0&&ms<=dur);
  android.graphics.Bitmap b=r.getFrameAtTime(ms*1000,MediaMetadataRetriever.OPTION_CLOSEST);r.release();return b;}
 private void saveExport(ActivityScenario<MainActivity> s,File out) throws Exception {
  onMain(()->{MainActivity x=current(MainActivity.class);android.view.View b=findText(x.getWindow().getDecorView(),"تصدير");Assert.assertNotNull("export button",b);b.performClick();});
  Thread.sleep(800);
  onMain(()->{MainActivity x=current(MainActivity.class);android.view.View b=findText(x.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull("export confirm button",b);b.performClick();});
  boolean ready=false;final String[] why={"",""};
  for(int i=0;i<900&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity x=current(MainActivity.class);android.view.View b=findText(x.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;why[0]=x.statusText();why[1]=x.lastExportError;});ready=v[0];}
  Assert.assertTrue("export did not finish (status: "+why[0]+" | error: "+why[1]+")",ready);
  onMain(()->{MainActivity x=current(MainActivity.class);x.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
  long deadline=System.currentTimeMillis()+30000;
  while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
  Thread.sleep(1200);
  Assert.assertTrue("saved file is empty",out.length()>2000);
 }
 private static boolean hasAudio(File f) throws Exception {
  android.media.MediaExtractor ex=new android.media.MediaExtractor();
  ex.setDataSource(f.getAbsolutePath());
  boolean found=false;
  for(int i=0;i<ex.getTrackCount();i++){String m=ex.getTrackFormat(i).getString(android.media.MediaFormat.KEY_MIME);if(m!=null&&m.startsWith("audio/")){found=true;break;}}
  ex.release();return found;
 }
 private static long durationOf(File f) throws Exception {
  MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(f.getAbsolutePath());
  long d=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();return d;
 }

 /** The timeline shows the playhead time in a bubble and the selected length as text. */
 /** Same feature on a normal 30 fps source: captions and a speed change must export in one go. */
 @Test public void captionsAndSpeedOnThirtyFpsSource() throws Exception {
  final File in=stage("h264_aac.mp4");
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"fast_captioned30.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);try{
    java.lang.reflect.Method rm=MainActivity.class.getDeclaredMethod("range");rm.setAccessible(true);Object r=rm.invoke(a);
    long st=r.getClass().getField("startMs").getLong(r),en=r.getClass().getField("endMs").getLong(r);
    java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);
    java.util.List<CaptionOverlay.Cue> l=new java.util.ArrayList<>();l.add(new CaptionOverlay.Cue(st+1000,st+2000,"اختبار الكابشن"));cf.set(a,l);
    java.lang.reflect.Field f1=MainActivity.class.getDeclaredField("captionStart");f1.setAccessible(true);f1.setLong(a,st);
    java.lang.reflect.Field f2=MainActivity.class.getDeclaredField("captionEnd");f2.setAccessible(true);f2.setLong(a,en);
    java.lang.reflect.Field rf=MainActivity.class.getDeclaredField("captionReview");rf.setAccessible(true);((android.widget.EditText)rf.get(a)).setText("اختبار الكابشن");
    java.lang.reflect.Field sf=MainActivity.class.getDeclaredField("speedSpin");sf.setAccessible(true);((android.widget.Spinner)sf.get(a)).setSelection(3);
   }catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(600);
   final long[] rng={0};
   onMain(()->{MainActivity a=current(MainActivity.class);rng[0]=a.bar.endMs()-a.bar.startMs();});
   saveExport(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long d2=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   Assert.assertEquals("2x speed halves the trimmed range ("+rng[0]+" ms)",rng[0]/2,d2,800);
   MediaMetadataRetriever r2=new MediaMetadataRetriever();r2.setDataSource(out.getAbsolutePath());
   // Same project exported again with no captions: the frames must differ where the cue sits.
   final File plain=new File(app.getCacheDir(),"fast_nocaption30.mp4");plain.delete();
   onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);((java.util.List)cf.get(a)).clear();}catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(500);
   saveExport(s,plain);
   // 750 ms, not 750000: frameAt takes milliseconds, and 750000 asked for the frame at 750 seconds, which
   // no four second file has, so both retrievers answered with the last frame and the comparison below was
   // between two frames that never had a caption.
   android.graphics.Bitmap withCap=frameAtMillis(out,750),without=frameAtMillis(plain,750);
   Assert.assertNotNull(withCap);Assert.assertNotNull(without);
   int bc=brightCount(withCap),bn=brightCount(without);
   int inBand=changedPixels(withCap,without,true),outBand=changedPixels(withCap,without,false);
   android.util.Log.i("MOOCUTMEASURE","captions with speed: bright with="+bc+" without="+bn+" bandDiff="+inBand+" outsideDiff="+outBand);
   // Where does the caption actually land after the speed change? The cue is 1000-2000 ms of the project,
   // so at 2x it belongs at 500-1000 ms of the file. Walking the file says when it is really there instead
   // of assuming a moment: the frame before the cue is the second control, and it must stay clean.
   int earlyBand=-1;
   // The file is 1997 ms long at 2x, so asking for 2000 ms is past the end: the walk stops inside the file
   // instead of relying on the last step landing short of it.
   long fileMs=durationOf(out);
   for(long t=250;t<fileMs;t+=250){
    android.graphics.Bitmap wa=frameAtMillis(out,t),na=frameAtMillis(plain,t);
    if(wa==null||na==null){android.util.Log.i("MOOCUTMEASURE","speed caption probe t="+t+" no frame");continue;}
    int bd=changedPixels(wa,na,true),od=changedPixels(wa,na,false);
    if(t==250)earlyBand=bd;
    android.util.Log.i("MOOCUTMEASURE","speed caption probe t="+t+" bandDiff="+bd+" outsideDiff="+od);
   }
   // Measured at 2x: band 4616 and 4535 at 500 and 750 ms, 0 outside the band, 0 before the cue starts.
   // The caption has to beat the rest of its own frame by a wide margin, and the moment before the cue has
   // to stay clean - otherwise the "caption" is the picture moving.
   Assert.assertTrue("the caption must change the caption band at 0.75 s (band "+inBand+", outside "+outBand+")",
     inBand>5*Math.max(1,outBand)+300);
   Assert.assertTrue("the frame before the cue already differs (band "+earlyBand+"): the comparison is not the caption",
     earlyBand>=0&&earlyBand*5<inBand);
  }
 }

 /** The caption must keep its words on the picture at every speed, in both directions: 0.5x stretches the
  *  cue to twice its project time, 1.5x shortens it to two thirds. The moment the caption shows is measured
  *  against the same moment of the same project exported without cues, so the comparison is the caption and
  *  not the picture moving. */
 @Test public void captionTimingScalesWithSpeed() throws Exception {
  float[] speeds={0.5f,1.5f};
  int[] positions={0,2};
  for(int k=0;k<speeds.length;k++){
   final float speed=speeds[k];final int pos=positions[k];
   final File in=stage("h264_aac.mp4");
   android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
   final File out=new File(app.getCacheDir(),"scaled_caption_"+pos+".mp4");out.delete();
   final File plain=new File(app.getCacheDir(),"scaled_plain_"+pos+".mp4");plain.delete();
   {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
    Thread.sleep(1500);
    onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
    final android.view.View[] exp={null};
    for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
    Assert.assertNotNull("editor did not open at "+speed+"x",exp[0]);
    Thread.sleep(2500);
    onMain(()->{MainActivity a=current(MainActivity.class);try{
     java.lang.reflect.Method rm=MainActivity.class.getDeclaredMethod("range");rm.setAccessible(true);Object r=rm.invoke(a);
     long st=r.getClass().getField("startMs").getLong(r),en=r.getClass().getField("endMs").getLong(r);
     java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);
     java.util.List<CaptionOverlay.Cue> l=new java.util.ArrayList<>();l.add(new CaptionOverlay.Cue(st+1000,st+2000,"اختبار الكابشن"));cf.set(a,l);
     java.lang.reflect.Field f1=MainActivity.class.getDeclaredField("captionStart");f1.setAccessible(true);f1.setLong(a,st);
     java.lang.reflect.Field f2=MainActivity.class.getDeclaredField("captionEnd");f2.setAccessible(true);f2.setLong(a,en);
     java.lang.reflect.Field rf=MainActivity.class.getDeclaredField("captionReview");rf.setAccessible(true);((android.widget.EditText)rf.get(a)).setText("اختبار الكابشن");
     java.lang.reflect.Field sf=MainActivity.class.getDeclaredField("speedSpin");sf.setAccessible(true);((android.widget.Spinner)sf.get(a)).setSelection(pos);
    }catch(Exception e){throw new RuntimeException(e);}});
    Thread.sleep(600);
    saveExport(s,out);
    // The cue is 1000-2000 ms of the project; the file runs at [speed], so it belongs here:
    long cueFrom=Math.round(1000/speed), cueTo=Math.round(2000/speed), mid=(cueFrom+cueTo)/2;
    long before=Math.max(0,Math.round(500/speed));
    onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);((java.util.List)cf.get(a)).clear();}catch(Exception e){throw new RuntimeException(e);}});
    Thread.sleep(500);
    saveExport(s,plain);
    android.graphics.Bitmap cueFrame=frameAtMillis(out,mid),plainCue=frameAtMillis(plain,mid);
    android.graphics.Bitmap earlyFrame=frameAtMillis(out,before),plainEarly=frameAtMillis(plain,before);
    Assert.assertNotNull("no frame at "+mid+" ms of the "+speed+"x file",cueFrame);
    int inBand=changedPixels(cueFrame,plainCue,true),outBand=changedPixels(cueFrame,plainCue,false);
    int earlyBand=changedPixels(earlyFrame,plainEarly,true);
    android.util.Log.i("MOOCUTMEASURE","speed scale "+speed+"x: cue "+cueFrom+"-"+cueTo+" ms mid="+mid+" band="+inBand+" outside="+outBand+" before("+before+")="+earlyBand);
    Assert.assertTrue("the caption is not where "+speed+"x puts it: cue "+cueFrom+"-"+cueTo+" ms, band "+inBand+" against outside "+outBand,
      inBand>5*Math.max(1,outBand)+300);
    Assert.assertTrue("the caption is already there before it starts ("+before+" ms): band "+earlyBand+" against "+inBand,
      earlyBand*5<inBand);
   }
  }
 }

 /** The whole caption chain on one file: speech in, words with their times, cues, and the words burnt into
  *  the exported picture. The transcript is printed as it comes back, so the run says what the recogniser
  *  heard instead of assuming it heard the right thing. */
 @Test public void captionFromSpeechReachesTheExportedFile() throws Exception {
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  // A real recitation, the same one the known-words test uses: a caption that lands in the file has to come
  // from speech a person would record, not from a synthetic sample the recogniser barely hears.
  final File in=stage("speech_quran.mp4");
  final File out=new File(app.getCacheDir(),"speech_captioned.mp4");out.delete();
  final File plain=new File(app.getCacheDir(),"speech_plain.mp4");plain.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   // The model comes through the app's own download button: 77 MB cannot live in the repo, and this is the
   // path a person takes, size and hash check included.
   if(!ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app))){
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تحميل ملف الكابشن — محتاج إنترنت مرة واحدة");Assert.assertNotNull("model download button",b);b.performClick();});
    long dl=System.currentTimeMillis()+600000;
    while(System.currentTimeMillis()<dl&&!ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app)))Thread.sleep(2000);
   }
   Assert.assertTrue("the model never became ready on the device",ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app)));
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"1) ولّد الكابشن تلقائي");Assert.assertNotNull("caption button",b);b.performClick();});
   // the recogniser runs on the phone: wait for cues to appear rather than for a fixed number of seconds
   java.util.List<String> texts=new java.util.ArrayList<>();
   long deadline=System.currentTimeMillis()+300000;
   while(System.currentTimeMillis()<deadline){
    Thread.sleep(2000);
    final java.util.List<String>[] got=new java.util.List[]{null};
    onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);java.util.List<CaptionOverlay.Cue> l=(java.util.List<CaptionOverlay.Cue>)cf.get(a);if(!l.isEmpty()){java.util.List<String> t=new java.util.ArrayList<>();for(CaptionOverlay.Cue c:l)t.add(c.startMs+"-"+c.endMs+"|"+c.text);got[0]=t;}}catch(Exception e){throw new RuntimeException(e);}});
    if(got[0]!=null){texts=got[0];break;}
   }
   for(String t:texts)android.util.Log.i("MOOCUTMEASURE","speech cue "+t);
   Assert.assertTrue("the recogniser produced no cue from the speech fixture",!texts.isEmpty());
   int words=0;for(String t:texts)words+=t.split("\\|")[1].trim().split("\\s+").length;
   android.util.Log.i("MOOCUTMEASURE","speech caption: cues="+texts.size()+" words="+words);
   saveExport(s,out);
   onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);((java.util.List)cf.get(a)).clear();}catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(400);
   saveExport(s,plain);
   // the first cue's own middle: the words must be burnt in there, and nowhere outside the band
   long firstStart=Long.parseLong(texts.get(0).split("-")[0]),firstEnd=Long.parseLong(texts.get(0).split("-")[1].split("\\|")[0]);
   long mid=(firstStart+firstEnd)/2;
   android.graphics.Bitmap withCap=frameAtMillis(out,mid),withoutCap=frameAtMillis(plain,mid);
   int inBand=changedPixels(withCap,withoutCap,true),outBand=changedPixels(withCap,withoutCap,false);
   android.util.Log.i("MOOCUTMEASURE","speech caption band at "+mid+" ms: band="+inBand+" outside="+outBand);
   Assert.assertTrue("the recognised words are not in the exported picture at "+mid+" ms (band "+inBand+", outside "+outBand+")",
     inBand>5*Math.max(1,outBand)+300);
  }
 }

 /** The recogniser against words that were in the audio before the run: the fixture is espeak saying a known
  *  sentence, and the test asks whether those words came back. This is the check the other caption test cannot
  *  make - that one compares the transcript with itself, which proves consistency and not hearing. */
 @Test public void captionFromKnownSpeechUsesTheWordsItHeard() throws Exception {
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  // A real human recitation of a known ayah, committed as an 83 KB asset: espeak's synthetic Arabic came back
  // as 'أبيت تقاك لأسامك' (0 of 3 words), which measures the synthesiser and not the app.
  final File in=stage("speech_quran.mp4");
  final Uri known=Uri.fromFile(in);
  final java.util.List<String>[] got=new java.util.List[]{null};
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   // The model comes through the app's own download button: 77 MB cannot live in the repo, and this is the
   // path a person takes, hash and size check included.
   if(!ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app))){
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تحميل ملف الكابشن — محتاج إنترنت مرة واحدة");Assert.assertNotNull("model download button",b);b.performClick();});
    long dl=System.currentTimeMillis()+600000;
    while(System.currentTimeMillis()<dl&&!ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app)))Thread.sleep(2000);
   }
   Assert.assertTrue("the model never became ready on the device",ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app)));
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(known));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"1) ولّد الكابشن تلقائي");Assert.assertNotNull("caption button",b);b.performClick();});
   long deadline=System.currentTimeMillis()+300000;
   while(System.currentTimeMillis()<deadline&&got[0]==null){
    Thread.sleep(2000);
    onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);java.util.List<CaptionOverlay.Cue> l=(java.util.List<CaptionOverlay.Cue>)cf.get(a);if(!l.isEmpty()){java.util.List<String> t=new java.util.ArrayList<>();for(CaptionOverlay.Cue c:l)t.add(c.startMs+"-"+c.endMs+"|"+c.text);got[0]=t;}}catch(Exception e){throw new RuntimeException(e);}});
   }
  }
  Assert.assertNotNull("the recogniser produced no cue from the known sentence",got[0]);
  StringBuilder all=new StringBuilder();
  for(String t:got[0]){all.append(t.split("\\|")[1]).append(' ');android.util.Log.i("MOOCUTMEASURE","known speech cue "+t);}
  // The first ayah of Al-Fatiha: «بسم الله الرحمن الرحيم». The words are known before the run, so this asks
  // whether the recogniser heard the audio instead of whether it agrees with itself. Diacritics and the
  // alef forms are stripped before comparing, because the recogniser writes them its own way.
  String heard=all.toString().replaceAll("[\\u064B-\\u0652\\u0640]","")
      .replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ٱ','ا')
      .toLowerCase(java.util.Locale.ROOT);
  String[] expected={"بسم","الله","الرحمن","الرحيم"};
  int found=0;StringBuilder missing=new StringBuilder();
  for(String w:expected){if(heard.contains(w))found++;else missing.append(w).append(' ');}
  android.util.Log.i("MOOCUTMEASURE","known speech: heard \""+heard.trim()+"\" words="+found+"/"+expected.length+" missing="+missing.toString().trim());
  Assert.assertTrue("only "+found+" of the "+expected.length+" words in the Arabic sentence came back; missing: "+missing+" (heard: "+heard.trim()+")",found>=2);
 }

 /** Caption accuracy on a recitation whose words are known before the run: five ayahs of Al-Fatiha by Mishary
  *  Alafasy (27.9 s, committed as a 367 KB asset), 15 distinct words. The first fixture was one ayah of four
  *  words, which cannot answer "how many out of ten", so this one can. Logs words=N/15 and the heard text. */
 /** The same reduction the heard text gets, so a word and its own spelling compare equal. */
 private static String normWord(String w){
  return w.replaceAll("[\\u064B-\\u0652\\u0640]","")
      .replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ٱ','ا')
      .toLowerCase(java.util.Locale.ROOT);
 }

 @Test public void captionAccuracyOnKnownRecitation() throws Exception {
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File in=stage("speech_quran_long.mp4");
  final Uri known=Uri.fromFile(in);
  final java.util.List<String>[] got=new java.util.List[]{null};
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   if(!ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app))){
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تحميل ملف الكابشن — محتاج إنترنت مرة واحدة");Assert.assertNotNull("model download button",b);b.performClick();});
    long dl=System.currentTimeMillis()+600000;
    while(System.currentTimeMillis()<dl&&!ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app)))Thread.sleep(2000);
   }
   Assert.assertTrue("the model never became ready on the device",ModelStore.ready(app.getFilesDir(),ModelStore.chosen(app)));
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(known));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"1) ولّد الكابشن تلقائي");Assert.assertNotNull("caption button",b);b.performClick();});
   long deadline=System.currentTimeMillis()+420000;
   while(System.currentTimeMillis()<deadline&&got[0]==null){
    Thread.sleep(2000);
    onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);java.util.List<CaptionOverlay.Cue> l=(java.util.List<CaptionOverlay.Cue>)cf.get(a);if(!l.isEmpty()){java.util.List<String> t=new java.util.ArrayList<>();for(CaptionOverlay.Cue c:l)t.add(c.startMs+"-"+c.endMs+"|"+c.text);got[0]=t;}}catch(Exception e){throw new RuntimeException(e);}});
   }
  }
  Assert.assertNotNull("the recogniser produced no cue from the recitation",got[0]);
  StringBuilder all=new StringBuilder();
  for(String t:got[0])all.append(t.split("\\|")[1]).append(' ');
  String heard=all.toString().replaceAll("[\\u064B-\\u0652\\u0640]","")
      .replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ٱ','ا')
      .toLowerCase(java.util.Locale.ROOT);
  String[] expected={"الحمد","لله","رب","العالمين","الرحمن","الرحيم","مالك","يوم","الدين","إياك","نعبد","نستعين","اهدنا","الصراط","المستقيم"};
  int found=0;StringBuilder missing=new StringBuilder();
  // The expected word is normalised exactly like the heard text. Without this, «إياك» with a hamza was counted
  // missing against a heard «اياك» and the score came out lower than the truth (13/15 in run 51989795908).
  for(String w:expected){if(heard.contains(normWord(w)))found++;else missing.append(w).append(' ');}
  android.util.Log.i("MOOCUTMEASURE","known recitation: heard \""+heard.trim()+"\"");
  android.util.Log.i("MOOCUTMEASURE","known recitation words="+found+"/"+expected.length+" missing="+missing.toString().trim());
  // the count is the deliverable; the assert only fails when the run heard almost nothing at all
  Assert.assertTrue("only "+found+" of "+expected.length+" words came back; missing: "+missing,found>=5);
 }

 /** The mask must be visible before the export, not only in the file. The preview frame and a frame of the
  *  exported file are the same moment measured the same way: the share that is black, and the average
  *  brightness difference between the two. A preview that hides the mask shows the whole picture and the
  *  numbers disagree; a preview that draws its own shape disagrees on the edges. */
 @Test public void previewShowsTheMaskLikeTheFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"maskpreview.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   onMain(()->{MainActivity a=current(MainActivity.class);a.setMaskShapeForTest(1);});
   onMain(()->{MainActivity a=current(MainActivity.class);a.showStillForTest(1000);});
   Thread.sleep(1500);
   final Bitmap[] shot={null};onMain(()->{MainActivity a=current(MainActivity.class);shot[0]=a.previewBitmapForTest();});
   Assert.assertNotNull("the preview has no still frame",shot[0]);
   final Bitmap previewBmp=shot[0].copy(Bitmap.Config.ARGB_8888,false);
   final int pw=previewBmp.getWidth(),ph=previewBmp.getHeight();
   double preview=blackShare(previewBmp);
   saveExport(s,out);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   Bitmap f=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST);r.release();
   Assert.assertNotNull("no frame in the exported file",f);
   double file=blackShare(f);
   Bitmap same=Bitmap.createScaledBitmap(f,pw,ph,true);f.recycle();
   double diff=meanLumaDiff(same,previewBmp,pw,ph);same.recycle();previewBmp.recycle();
   android.util.Log.i("MOOCUTMEASURE","mask preview: preview_black="+preview+" file_black="+file+" mean_diff="+diff);
   // A circle mask leaves most of the frame black in both. Measured below is filled in from the run, not guessed.
   Assert.assertTrue("the preview does not show the mask: "+preview+" black against "+file+" in the file",
     Math.abs(preview-file)<=0.10);
   Assert.assertTrue("the preview and the file differ by "+diff+" levels on average",diff<=30);
  }
 }

 /** The still frame has to be on the canvas the export writes: the aspect the person picked and the turn
  *  they picked. This measures the still's own shape, so it does not need an export to fail loudly when the
  *  preview goes back to drawing the decoder's frame as it came out (G3). */
 @Test public void thePreviewShowsTheAspectAndTheTurnTheFileGets() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   // 9:16, no turn, crop: the still must be portrait whatever shape the source is.
   onMain(()->{MainActivity a=current(MainActivity.class);a.setFrameShapeForTest(1,0,0);});
   onMain(()->{MainActivity a=current(MainActivity.class);a.showStillForTest(1000);});
   Thread.sleep(1500);
   final Bitmap[] shot={null};onMain(()->{MainActivity a=current(MainActivity.class);shot[0]=a.previewBitmapForTest();});
   Assert.assertNotNull("the preview has no still frame",shot[0]);
   int pw=shot[0].getWidth(),ph=shot[0].getHeight();
   saveFrame(shot[0],"preview_9x16");
   double aspect=pw/(double)ph;
   android.util.Log.i("MOOCUTMEASURE","preview canvas 9:16 crop: "+pw+"x"+ph+" aspect="+aspect);
   Assert.assertTrue("the preview is not portrait: "+pw+"x"+ph,pw<ph);
   Assert.assertTrue("the preview aspect is "+aspect+", not 9:16",Math.abs(aspect-9.0/16.0)<=0.03);
   shot[0].recycle();
   // a quarter turn with the aspect left alone: the still must be portrait too, because the file is.
   onMain(()->{MainActivity a=current(MainActivity.class);a.setFrameShapeForTest(0,1,0);});
   onMain(()->{MainActivity a=current(MainActivity.class);a.showStillForTest(1000);});
   Thread.sleep(1500);
   final Bitmap[] turned={null};onMain(()->{MainActivity a=current(MainActivity.class);turned[0]=a.previewBitmapForTest();});
   Assert.assertNotNull("the preview has no still frame after the turn",turned[0]);
   saveFrame(turned[0],"preview_turned90");
   int tw=turned[0].getWidth(),th=turned[0].getHeight();
   android.util.Log.i("MOOCUTMEASURE","preview canvas turned 90: "+tw+"x"+th);
   Assert.assertTrue("the turned preview is still landscape: "+tw+"x"+th,tw<th);
   turned[0].recycle();
  }
 }

 /** The frame the person sees, written where adb can pull it: a test that only prints numbers leaves the
  *  one thing that matters — the picture — unseen. */
 private static void saveFrame(Bitmap b,String name){
  try{
   android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
   java.io.File dir=new java.io.File(app.getExternalFilesDir(null),"frames");dir.mkdirs();
   java.io.File out=new java.io.File(dir,name+".png");
   try(java.io.FileOutputStream o=new java.io.FileOutputStream(out)){b.compress(Bitmap.CompressFormat.PNG,100,o);}
   android.util.Log.i("MOOCUTMEASURE","frame written: "+out.getAbsolutePath()+" "+b.getWidth()+"x"+b.getHeight());
  }catch(Exception e){android.util.Log.e("MOOCUTMEASURE","could not write "+name,e);}
 }

 @Test public void timelineShowsPlayheadTime() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   final String[] b={""};
   onMain(()->{MainActivity a=current(MainActivity.class);b[0]=a.bar.bubbleText();});
   Assert.assertEquals("playhead bubble at the start","0:00",b[0]);
   onMain(()->{MainActivity a=current(MainActivity.class);a.bar.setPlayhead(2500);});
   Thread.sleep(400);
   onMain(()->{MainActivity a=current(MainActivity.class);b[0]=a.bar.bubbleText();});
   Assert.assertEquals("playhead bubble after moving","0:02",b[0]);
   shot("ui_timeline_bubble.png");
  }
 }

 /** A dark fade at the start must make the first exported frame darker than the middle. */
 @Test public void fadeReachesExportedFile() throws Exception {
  final File in=stage("red_blue.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"faded.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View t=findDesc(a.getWindow().getDecorView(),"تأثيرات");Assert.assertNotNull("effects tool",t);t.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"بين الأجزاء + البداية والنهاية");Assert.assertNotNull("fade chip",c);c.performClick();});
   Thread.sleep(400);
   shot("ui_fade.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f0=r.getFrameAtTime(60000,MediaMetadataRetriever.OPTION_CLOSEST);r.release();
   Assert.assertNotNull("could not read the first frame",f0);
   int w=f0.getWidth(),h=f0.getHeight();
   int p0=f0.getPixel(w/2,h/2);f0.recycle();
   int l0=(((p0>>16)&255)*299+((p0>>8)&255)*587+(p0&255)*114)/1000;
   MediaMetadataRetriever r2=new MediaMetadataRetriever();r2.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f1=r2.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST);r2.release();
   int p1=f1.getPixel(w/2,h/2);f1.recycle();
   int l1=(((p1>>16)&255)*299+((p1>>8)&255)*587+(p1&255)*114)/1000;
   Assert.assertTrue("start of the export is not faded (luma "+l0+" vs middle "+l1+")",l0*2<l1);
  }
 }

 /** Isolates the on-device segmenter: it must find a person in the fixture frame at all. */
 @Test public void cutoutSegmenterFindsPerson() throws Exception {
  final File in=stage("person.mp4");
  android.media.MediaMetadataRetriever r=new android.media.MediaMetadataRetriever();
  r.setDataSource(in.getAbsolutePath());
  Bitmap frame=r.getFrameAtTime(1000000,android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
  r.release();
  Assert.assertNotNull("could not decode the fixture frame",frame);
  int person=0,max=0,total=0;
  try{
   com.google.mlkit.vision.segmentation.Segmenter seg=com.google.mlkit.vision.segmentation.Segmentation.getClient(
     new com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions.Builder()
       .setDetectorMode(com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions.SINGLE_IMAGE_MODE).build());
   com.google.mlkit.vision.segmentation.SegmentationMask m=com.google.android.gms.tasks.Tasks.await(
     seg.process(com.google.mlkit.vision.common.InputImage.fromBitmap(frame,0)),60,java.util.concurrent.TimeUnit.SECONDS);
   int w=m.getWidth(),h=m.getHeight();total=w*h;
   java.nio.ByteBuffer b=m.getBuffer();
   for(int i=0;i<total;i++){float c=b.getFloat();if(c>0.5f)person++;if(c>max)max=Math.round(c*100);}
   seg.close();
  }catch(Throwable e){Assert.fail("segmenter threw "+e.getClass().getName()+": "+e.getMessage());}
  frame.recycle();
  Assert.assertTrue("segmenter found no person (max confidence "+max+"%, "+person+" of "+total+" pixels)",
    person>total/20);
 }

 /** The on-device person cutout must leave the person and black out the background in the exported file. */
 @Test public void personCutoutReachesExportedFile() throws Exception {
  final File in=stage("person.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"cutout.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   openTool(s,"خلفية");
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sw=findSwitch(a.getWindow().getDecorView(),"شيل الشخص");Assert.assertNotNull("person switch",sw);sw.performClick();});
   Thread.sleep(400);
   final boolean[] on={false};
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sw=findSwitch(a.getWindow().getDecorView(),"شيل الشخص");on[0]=sw instanceof android.widget.CompoundButton&&((android.widget.CompoundButton)sw).isChecked();});
   Assert.assertTrue("person cutout switch did not turn on",on[0]);
   shot("ui_cutout.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<240&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("could not read a frame from the export",f);
   int w=f.getWidth(),h=f.getHeight();
   int corner=f.getPixel(w/12,h/12),face=f.getPixel(w/2,Math.round(h*0.375f));
   f.recycle();
   int cr=(corner>>16)&255,cg=(corner>>8)&255,cb=corner&255;
   int fr=(face>>16)&255,fg=(face>>8)&255,fb=face&255;
   final String[] why={""};
   onMain(()->{MainActivity a=current(MainActivity.class);why[0]=a.status==null?"":a.status.getText().toString();});
   Assert.assertTrue("background corner was not cut out: "+cr+","+cg+","+cb+" | app said: "+why[0],cr<50&&cg<50&&cb<50);
   Assert.assertTrue("the person was cut out too: face "+fr+","+fg+","+fb,fr+fg+fb>120);
  }
 }

 /** Turning on background removal through the real control must turn the keyed colour black in the exported file. */
 @Test public void backgroundRemovalReachesExportedFile() throws Exception {
  final File in=stage("green_bg.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"nobg.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   openTool(s,"خلفية");
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sw=findText(a.getWindow().getDecorView(),"شيل لون الخلفية");Assert.assertNotNull("background switch",sw);sw.performClick();});
   Thread.sleep(400);
   final boolean[] on={false};
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sw=findText(a.getWindow().getDecorView(),"شيل لون الخلفية");on[0]=sw instanceof android.widget.CompoundButton&&((android.widget.CompoundButton)sw).isChecked();});
   Assert.assertTrue("background removal switch did not turn on",on[0]);
   shot("ui_bg_removal.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<160&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   android.graphics.Bitmap f=r.getFrameAtTime(500000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
   Assert.assertNotNull("could not read a frame from the export",f);
   int w=f.getWidth(),h=f.getHeight();
   int corner=f.getPixel(w/10,h/10),br=f.getPixel(w-w/10,h-h/10),mid=f.getPixel(w/2,h/2);
   f.recycle();
   int cr=(corner>>16)&255,cg=(corner>>8)&255,cb=corner&255;
   int mr=(mid>>16)&255,mg=(mid>>8)&255,mb=mid&255;
   Assert.assertTrue("top-left corner is not black: "+cr+","+cg+","+cb,cr<50&&cg<50&&cb<50);
   Assert.assertTrue("bottom-right corner is not black: "+(br&255),(br>>16&255)<50&&(br>>8&255)<50&&(br&255)<50);
   Assert.assertTrue("the subject got removed too: centre "+mr+","+mg+","+mb,mr>110&&mg<95);
  }
 }

 /** Picking 2x speed through the real spinner must halve the exported duration. */
 @Test public void speedReachesExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"fast.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   openTool(s,"سرعة");
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"2×");Assert.assertNotNull("2x chip",c);c.performClick();});
   Thread.sleep(500);
   shot("ui_speed.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<160&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long d2=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   Assert.assertEquals("2x speed halves the clip",durationOf(in)/2,d2,600);
  }
 }

 /** Speed must compose with cutting: 2x on a cut clip has to halve the exported length, with or without music. */
 private void speedWithCut(boolean withMusic,String outName) throws Exception {
  final File in=stage("h264_aac.mp4");
  final File music=stage("music.m4a");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),outName);out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   final MainActivity[] act={null};
   onMain(()->{MainActivity a=current(MainActivity.class);act[0]=a;});
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{act[0].onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{exp[0]=findText(act[0].getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   if(withMusic){
    InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View t=findDesc(act[0].getWindow().getDecorView(),"صوت");Assert.assertNotNull("audio tool",t);t.performClick();});
    Thread.sleep(600);
    InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{act[0].onActivityResult(13,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(music)));});
    Thread.sleep(1200);
   }
   final int[] geo=new int[4];
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{int[] loc=new int[2];act[0].bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=act[0].bar.getWidth();geo[3]=act[0].bar.getHeight();});
   android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   float px=geo[0]+geo[2]*0.5f, py=geo[1]+geo[3]/2f;
   long t1=android.os.SystemClock.uptimeMillis();
   android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
   dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
   for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px-72f*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
   android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px-72f,py,0);
   up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
   Thread.sleep(700);
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View b=findText(act[0].getWindow().getDecorView(),"قسّم هنا");Assert.assertNotNull("split button",b);b.performClick();});
   Thread.sleep(700);
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View b=findButton(act[0].getWindow().getDecorView(),"احذف الجزء ده");Assert.assertNotNull("delete button",b);b.performClick();});
   Thread.sleep(700);
   final long[] removed={-1};
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{Assert.assertEquals("no part was deleted",1,act[0].holes.size());long[] h=act[0].holes.get(0);removed[0]=h[1]-h[0];});
   openTool(s,"سرعة");
   Thread.sleep(600);
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View c=findText(act[0].getWindow().getDecorView(),"2×");Assert.assertNotNull("2x chip",c);c.performClick();});
   Thread.sleep(600);
   shot("ui_speed_with_cut.png");
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View b=findText(act[0].getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View b=findText(act[0].getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull("export button",b);b.performClick();});
   boolean ready=false;final String[] why={"", ""};
   for(int i=0;i<exportWaitTicks(s);i++){Thread.sleep(500);final boolean[] v={false};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{android.view.View b=findText(act[0].getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;why[0]=act[0].status.getText().toString();why[1]=act[0].lastExportError;});ready=v[0];}
   if(ready)shot("ui_export_done_"+outName.replace(".mp4","")+".png");
   Assert.assertTrue(outName+": export did not finish (status: "+why[0]+" | error: "+why[1]+")",ready);
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{act[0].onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue(outName+": saved file is empty",out.length()>2000);
   final long[] rng={0};
   InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{rng[0]=act[0].bar.endMs()-act[0].bar.startMs();});
   long expected=(rng[0]-removed[0])/2;
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long d2=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
   String has=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO);r.release();
   Assert.assertEquals(outName+": 2x on a cut clip: trim "+rng[0]+"ms minus deleted "+removed[0]+"ms, halved",expected,d2,900);
   Assert.assertEquals(outName+": audio track disappeared after the sped-up cut","yes",has);
   {android.media.MediaExtractor ex=new android.media.MediaExtractor();ex.setDataSource(out.getAbsolutePath());long av=-1,vv=-1;for(int t=0;t<ex.getTrackCount();t++){android.media.MediaFormat f=ex.getTrackFormat(t);String m=f.getString(android.media.MediaFormat.KEY_MIME);if(m.startsWith("audio/")&&f.containsKey(android.media.MediaFormat.KEY_DURATION))av=f.getLong(android.media.MediaFormat.KEY_DURATION)/1000;if(m.startsWith("video/")&&f.containsKey(android.media.MediaFormat.KEY_DURATION))vv=f.getLong(android.media.MediaFormat.KEY_DURATION)/1000;}ex.release();
   Assert.assertTrue(outName+": no audio track after the sped-up cut (audio "+av+")",av>0);Assert.assertEquals(outName+": audio and video drifted apart after the sped-up cut (audio "+av+"ms, video "+vv+"ms)",vv,av,500);}
  }
 }
 @Test public void speedWithSplitDeleteReachesExportedFile() throws Exception {speedWithCut(false,"fastcut_nomusic.mp4");}
 @Test public void speedWithSplitDeleteAndMusicReachesExportedFile() throws Exception {speedWithCut(true,"fastcut_music.mp4");}

 /** Muting the clip through the real control must leave the exported file with no audio track. */
 @Test public void muteReachesExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"silent.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View t=findDesc(a.getWindow().getDecorView(),"صوت");Assert.assertNotNull("audio tool",t);t.performClick();});
   Thread.sleep(500);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"كتم");Assert.assertNotNull("mute chip",c);c.performClick();});
   Thread.sleep(500);
   shot("ui_mute.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull(b);b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<160&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   String has=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO);r.release();
   Assert.assertTrue("exported file still has an audio track (has_audio="+has+")",has==null||"no".equals(has));
  }
 }

 /** Splitting and deleting a part through the real controls must shorten the exported file by that part. */
 @Test public void splitDeleteReachesExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"split.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   // drag the playhead leftwards on the timeline (the axis is centred on the playhead, so a left drag moves forward in time)
   /* الشريط بيتقاس بعد ما يتخطّط فعلاً: تحت حمل الـshard كان العرض بيتقري صفر، فالضغطة تقع على
      الحافة الشمال والسحب ما بيحركش المشغل، والقص يطلع ٦٣٨ مللي بدل ما يعدّي ٨٠٠ — والتست كان
      بيفشل قبل ما يوصل لحفظ المشروع أصلاً. */
   final int[] geo=new int[4];
   for(int i=0;i<40;i++){
     onMain(()->{MainActivity a=current(MainActivity.class);int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
     if(geo[2]>200&&geo[3]>40)break;
     Thread.sleep(250);
   }
   android.util.Log.i("MOOCUTMEASURE","STEP 3c bar geometry "+geo[0]+","+geo[1]+" "+geo[2]+"x"+geo[3]);
   Assert.assertTrue("the trim bar was never laid out ("+geo[2]+"x"+geo[3]+")",geo[2]>200&&geo[3]>40);
   android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   float px=geo[0]+geo[2]*0.5f, py=geo[1]+geo[3]/2f;
   long t0=android.os.SystemClock.uptimeMillis();
   // horizontal drag: down at 75% of the bar, move left 40px
   long t1=android.os.SystemClock.uptimeMillis();
   android.view.MotionEvent dn=android.view.MotionEvent.obtain(t1,t1,android.view.MotionEvent.ACTION_DOWN,px,py,0);
   dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
   for(int i=1;i<=20;i++){long tt=t1+i*18;float x=px-72f*i/20f;android.view.MotionEvent m=android.view.MotionEvent.obtain(t1,tt,android.view.MotionEvent.ACTION_MOVE,x,py,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
   android.view.MotionEvent up=android.view.MotionEvent.obtain(t1,t1+21*18,android.view.MotionEvent.ACTION_UP,px-72f,py,0);
   up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
   Thread.sleep(700);
   final long[] head={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);head[0]=a.lastHeadMs;});
   Assert.assertTrue("playhead did not move off the start ("+head[0]+")",head[0]>300&&head[0]<3600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"قسّم هنا");Assert.assertNotNull("split button",b);b.performClick();});
   Thread.sleep(700);
   final int[] nsplit={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);nsplit[0]=a.splits.size();});
   Assert.assertEquals("split button did not create a split",1,nsplit[0]);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findButton(a.getWindow().getDecorView(),"احذف الجزء ده");Assert.assertNotNull("delete button",b);b.performClick();});
   Thread.sleep(700);
   shot("ui_split_delete.png");
   final long[] removed={-1};
   onMain(()->{MainActivity a=current(MainActivity.class);Assert.assertEquals("no part was deleted",1,a.holes.size());long[] h=a.holes.get(0);removed[0]=h[1]-h[0];});
   Assert.assertTrue("deleted part is empty",removed[0]>300);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long d=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   final long[] rng={0};
   onMain(()->{MainActivity a=current(MainActivity.class);rng[0]=a.bar.endMs()-a.bar.startMs();});
   long expected=rng[0]-removed[0];
   Assert.assertEquals("exported length: trim range "+rng[0]+"ms minus deleted "+removed[0]+"ms",expected,d,700);
   {android.media.MediaExtractor ex=new android.media.MediaExtractor();ex.setDataSource(out.getAbsolutePath());long av=-1,vv=-1;for(int t=0;t<ex.getTrackCount();t++){android.media.MediaFormat f=ex.getTrackFormat(t);String m=f.getString(android.media.MediaFormat.KEY_MIME);if(m.startsWith("audio/")&&f.containsKey(android.media.MediaFormat.KEY_DURATION))av=f.getLong(android.media.MediaFormat.KEY_DURATION)/1000;if(m.startsWith("video/")&&f.containsKey(android.media.MediaFormat.KEY_DURATION))vv=f.getLong(android.media.MediaFormat.KEY_DURATION)/1000;}ex.release();
   Assert.assertTrue("exported file has no audio track after the cut",av>0);Assert.assertEquals("audio and video length differ after the cut (audio "+av+"ms, video "+vv+"ms)",vv,av,300);}
  }
 }
 /** Mean luma of a frame, 0-255. */
 private static float meanLuma(File f) throws Exception {
  MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(f.getAbsolutePath());
  Bitmap b=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
  Assert.assertNotNull("no frame decoded from "+f.getName(),b);
  int w=b.getWidth(),h=b.getHeight();double sum=0;int n=0;
  for(int y=h/6;y<h*5/6;y+=Math.max(1,h/24))for(int x=w/6;x<w*5/6;x+=Math.max(1,w/24)){int px=b.getPixel(x,y);sum+=0.299*((px>>16)&255)+0.587*((px>>8)&255)+0.114*(px&255);n++;}
  return n==0?0f:(float)(sum/n);
 }
 /** The opacity slider must halve the exported picture, not just move a control. */
 @Test public void opacityReachesExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"faded.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   openTool(s,"شفافية");
   Thread.sleep(900);
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.view.View bar=shownSeekBar(a.getWindow().getDecorView());
    Assert.assertNotNull("opacity slider",bar);
    ((android.widget.SeekBar)bar).setProgress(50);
   });
   Thread.sleep(900);shot("ui_opacity.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   float src=meanLuma(in),dst=meanLuma(out);
   float ratio=src<=1f?-1f:dst/src;
   Assert.assertTrue("source frame too dark to compare ("+src+")",src>40f);
   Assert.assertTrue("50% opacity should roughly halve the picture, got ratio "+ratio+" (source "+src+", exported "+dst+")",ratio>0.40f&&ratio<0.60f);
  }
 }
 /** The two trim fields in the UI must drive the length of the exported file. */
 @Test public void trimFieldsReachExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"trimmed.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   /* الخانتين بيتكتب فيهم من التطبيق نفسه (start/end) مش بالبحث عن نص العنوان: العنوان بقى صف
      لوحده فوق الخانتين، والبحث عن النص جوه الخانة كان بيثبت وجود حاجة مش هي اللي بيتكتب فيها. */
   onMain(()->{MainActivity a=current(MainActivity.class);
    Assert.assertNotNull("start field",a.start);
    Assert.assertNotNull("end field",a.end);
    a.start.setText("1");a.end.setText("3");
   });
   Thread.sleep(900);shot("ui_trim_fields.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");b.performClick();});
   Thread.sleep(600);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1200);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   long d=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));r.release();
   Assert.assertEquals("exported length for a 1s-3s trim",2000,d,450);
  }
 }
 /** Mean colour spread of a frame; near zero means the frame is grey. */
 private static float colourSpread(File f) throws Exception {
  MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(f.getAbsolutePath());
  Bitmap b=r.getFrameAtTime(1000000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);r.release();
  Assert.assertNotNull("no frame decoded from "+f.getName(),b);
  int w=b.getWidth(),h=b.getHeight();long sum=0;int n=0;
  for(int y=h/6;y<h*5/6;y+=Math.max(1,h/24))for(int x=w/6;x<w*5/6;x+=Math.max(1,w/24)){int px=b.getPixel(x,y);int rr=(px>>16)&255,gg=(px>>8)&255,bb=px&255;sum+=Math.abs(rr-gg)+Math.abs(gg-bb);n++;}
  return n==0?0f:(float)sum/n;
 }
 /** Picks the black-and-white filter through the real UI, exports, saves, and checks the file really lost its colour. */
 @Test public void filterReachesExportedFile() throws Exception {
  final File in=stage("h264_aac.mp4");
  final File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),"filtered.mp4");out.delete();
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   openTool(s,"فلاتر");
   Thread.sleep(900);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View c=findText(a.getWindow().getDecorView(),"أبيض وأسود");Assert.assertNotNull("black-and-white chip",c);c.performClick();});
   Thread.sleep(900);
   shot("ui_filter_mono.png");
   // the still frame in the preview must grey out too, not just the exported file
   final float[] prev={-1f};
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.view.View decor=a.getWindow().getDecorView();
    android.view.View frame=a.videoFrame;
    android.graphics.Bitmap bmp=android.graphics.Bitmap.createBitmap(decor.getWidth(),decor.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);
    decor.draw(new android.graphics.Canvas(bmp));
    Assert.assertNotNull("preview frame missing",frame);int[] loc=new int[2];frame.getLocationOnScreen(loc);
    long sum=0;int n=0;
    for(int y=loc[1]+frame.getHeight()/3;y<loc[1]+frame.getHeight()*2/3;y+=4)for(int x=loc[0]+frame.getWidth()/3;x<loc[0]+frame.getWidth()*2/3;x+=4){int px=bmp.getPixel(x,y);int rr=(px>>16)&255,gg=(px>>8)&255,bb=px&255;sum+=Math.abs(rr-gg)+Math.abs(gg-bb);n++;}
    prev[0]=n==0?-1f:(float)sum/n;
   });
   Assert.assertTrue("preview still colourful after picking black-and-white ("+prev[0]+")",prev[0]>=0f&&prev[0]<20f);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تصدير");Assert.assertNotNull("export tab",b);b.performClick();});
   Thread.sleep(700);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");Assert.assertNotNull(b);b.performClick();});
   boolean ready=false;
   for(int i=0;i<140&&!ready;i++){Thread.sleep(500);final boolean[] v={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");v[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});ready=v[0];}
   assertExportFinished(s,ready);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(11,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(out)));});
   long deadline=System.currentTimeMillis()+25000;
   while(System.currentTimeMillis()<deadline&&out.length()<2000)Thread.sleep(300);
   Thread.sleep(1500);
   Assert.assertTrue("saved file is empty",out.length()>2000);
   float src=colourSpread(in),dst=colourSpread(out);
   Assert.assertTrue("the test clip is not colourful ("+src+"), nothing could be proven",src>40f);
   Assert.assertTrue("exported video is still colourful ("+dst+"), the filter did not reach the file",dst<15f);
  }
 }
 /** One real finger swipe, with the touchscreen source set so the system accepts it. */
 private static void swipe(android.app.UiAutomation ua,long t0,float cx,float from,float to) throws Exception {
  android.view.MotionEvent d=android.view.MotionEvent.obtain(t0,t0,android.view.MotionEvent.ACTION_DOWN,cx,from,0);
  d.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(d,true);d.recycle();
  for(int i=1;i<=24;i++){
   long tt=t0+i*18;float y=from+(to-from)*i/24f;
   android.view.MotionEvent m=android.view.MotionEvent.obtain(t0,tt,android.view.MotionEvent.ACTION_MOVE,cx,y,0);
   m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();
  }
  long t1=t0+25*18;
  android.view.MotionEvent up=android.view.MotionEvent.obtain(t0,t1,android.view.MotionEvent.ACTION_UP,cx,to,0);
  up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
 }
 private static android.view.View findDesc(android.view.View v,String d){
  if(d.contentEquals(v.getContentDescription()==null?"":v.getContentDescription()))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findDesc(g.getChildAt(i),d);if(r!=null)return r;}}
  return null;
 }
 /** The title input, found by its hint so the start/end time fields are not touched. */
 private static android.widget.EditText titleField(android.view.View v){
  if(v instanceof android.widget.EditText&&String.valueOf(((android.widget.EditText)v).getHint()).contains("اكتب العنوان"))return (android.widget.EditText)v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.widget.EditText r=titleField(g.getChildAt(i));if(r!=null)return r;}}
  return null;
 }
 /** The ScrollView that is actually on screen, so a hidden home-screen list is never used. */
 private static android.widget.SeekBar shownSeekBar(android.view.View v){
  if(v instanceof android.widget.SeekBar&&v.isShown())return (android.widget.SeekBar)v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.widget.SeekBar r=shownSeekBar(g.getChildAt(i));if(r!=null)return r;}}
  return null;
 }
 private static android.widget.ScrollView shownScroll(android.view.View v){
  if(v instanceof android.widget.ScrollView&&v.isShown())return (android.widget.ScrollView)v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.widget.ScrollView r=shownScroll(g.getChildAt(i));if(r!=null)return r;}}
  return null;
 }
 /** Like findText, but only matches views the user can actually see right now. */
 private static android.view.View findShownText(android.view.View v,String t){
  if(v instanceof android.widget.TextView&&v.isShown()&&((android.widget.TextView)v).getText().toString().contains(t))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findShownText(g.getChildAt(i),t);if(r!=null)return r;}}
  return null;
 }
 /** A clickable Button whose label is exactly this text, so status sentences that quote the label do not match. */
 private static android.view.View findButton(android.view.View v,String t){
  if(v instanceof android.widget.Button&&((android.widget.Button)v).getText().toString().trim().equals(t))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findButton(g.getChildAt(i),t);if(r!=null)return r;}}
  return null;
 }
 /** The first Spinner that is actually on screen, so a test sets the control the user can see. */
 private static android.widget.Spinner shownSpinner(android.view.View v){
  if(v instanceof android.widget.Spinner&&v.isShown())return (android.widget.Spinner)v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.widget.Spinner r=shownSpinner(g.getChildAt(i));if(r!=null)return r;}}
  return null;
 }
 private static android.view.View findType(android.view.View v,Class<?> k){
  if(k.isInstance(v))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findType(g.getChildAt(i),k);if(r!=null)return r;}}
  return null;
 }
 /** Swipes the open tool sheet to its end with real finger events and proves the last control is reachable. */
 @Test public void panelScrollReachesLastControl() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   waitForClip(s);
   openTool(s,"فلاتر");
   Thread.sleep(1200);
   // real swipe gestures inside the sheet, bottom-up, like a finger would
   final int[] geo=new int[4];
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sv=shownScroll(a.getWindow().getDecorView());int[] loc=new int[2];sv.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=sv.getWidth();geo[3]=sv.getHeight();});
   Assert.assertTrue("tool sheet not found",geo[3]>0);
   android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   for(int k=0;k<16;k++){
    final boolean[] more={false};
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sv=shownScroll(a.getWindow().getDecorView());more[0]=sv.canScrollVertically(1);});
    if(!more[0])break;
    float cx=geo[0]+geo[2]/2f, from=geo[1]+geo[3]*0.88f, to=geo[1]+geo[3]*0.12f;
    long t0=android.os.SystemClock.uptimeMillis();
    swipe(ua,t0,cx,from,to);
    Thread.sleep(400);
   }
   shot("ui_filters_scrolled.png");
   final int[] m={-1,-1,-1,-1};
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.view.View sv=shownScroll(a.getWindow().getDecorView());
    android.view.ViewGroup host=(android.view.ViewGroup)((android.widget.ScrollView)sv).getChildAt(0);
    android.view.View last=null;
    for(int i=0;i<host.getChildCount();i++){android.view.View panel=host.getChildAt(i);if(panel.getVisibility()!=android.view.View.VISIBLE)continue;for(int j=0;j<((android.view.ViewGroup)panel).getChildCount();j++){android.view.View c=((android.view.ViewGroup)panel).getChildAt(j);if(c.getVisibility()==android.view.View.VISIBLE)last=c;}}
    int[] sl=new int[2];int[] ll=new int[2];sv.getLocationOnScreen(sl);
    if(last!=null)last.getLocationOnScreen(ll);
    m[0]=sl[1]+sv.getHeight();
    m[1]=last==null?-1:ll[1]+last.getHeight();
    m[2]=((android.widget.ScrollView)sv).canScrollVertically(1)?1:0;
    m[3]=((android.widget.ScrollView)sv).getScrollY();
   });
   Assert.assertTrue("no control found in the sheet",m[1]>0);
   Assert.assertEquals("sheet still has content below after swiping to the end (scrollY="+m[3]+")",0,m[2]);
   Assert.assertTrue("last control ("+m[1]+") is clipped by the sheet edge ("+m[0]+")",m[1]<=m[0]);
  }
 }
 /** Walks the redesigned screens on the device and proves the bottom tool bar is fully on screen. */
 @Test public void uiRedesignScreens() throws Exception {
  final File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(2000);
   shot("ui_home.png");
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor screen did not appear after picking a video",exp[0]);
   Thread.sleep(3000);shot("ui_editor.png");
   // layout proof: the tool bar sits fully on screen, below the timeline, not on top of it
   final int[] m={-1,-1,-1,-1,-1,-1};
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.view.View decor=a.getWindow().getDecorView();
    android.view.View trim=findType(decor,TrimBar.class);
    /* القياس جوه الـeditor نفسه: شاشة البيت فيها زرار اسمه «قص» برضه، ولو كانت مخفية
       إحداثياتها بتبقى قديمة — وده بيخلي القياس يقيس حاجة تانية خالص. */
    android.view.ViewGroup tb=a.toolBarView();
    int[] loc=new int[2];int[] loc2=new int[2];
    if(trim!=null)trim.getLocationOnScreen(loc);
    if(tb!=null)tb.getLocationOnScreen(loc2);
    m[0]=loc[1]+(trim==null?0:trim.getHeight());
    m[1]=loc2[1];m[2]=loc2[1]+(tb==null?0:tb.getHeight());
    /* الشاشة الحقيقية ناقص شريط التنقل هي الحد — heightPixels لوحدها بتستثني شريط التنقل
       والتطبيق بيرسم edge-to-edge، فالمقارنة بيها كانت بتكدب. */
    android.util.DisplayMetrics rm=new android.util.DisplayMetrics();
    a.getWindowManager().getDefaultDisplay().getRealMetrics(rm);
    int nav=0;
    android.view.WindowInsets wi=a.getWindow().getDecorView().getRootWindowInsets();
    if(wi!=null){nav=(android.os.Build.VERSION.SDK_INT>=30)?wi.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom:wi.getSystemWindowInsetBottom();}
    m[3]=rm.heightPixels-nav;
    m[4]=trim==null?0:trim.getHeight();
    android.util.Log.i("MOOCUTMEASURE","LIMIT real="+rm.heightPixels+" navInset="+nav+" heightPixels="+a.getResources().getDisplayMetrics().heightPixels+" limit="+m[3]);
    android.util.Log.i("MOOCUTMEASURE","BAR screen="+m[3]+" timelineBottom="+m[0]+" barTop="+m[1]+" barBottom="+m[2]+" barH="+(tb==null?-1:tb.getHeight())+" vis="+(tb==null?-1:tb.getVisibility()));
    /* آخر صف أزرار بيلمسه المستخدم هو اللي لازم يبان كامل فوق شريط التنقل. */
    int maxb=-1;
    if(tb!=null){for(int i=0;i<tb.getChildCount();i++){android.view.View c=tb.getChildAt(i);if(!(c instanceof android.view.ViewGroup))continue;android.view.ViewGroup g=(android.view.ViewGroup)c;
     for(int j=0;j<g.getChildCount();j++){android.view.View tc=g.getChildAt(j);if(tc.getVisibility()!=android.view.View.VISIBLE)continue;int[] tl=new int[2];tc.getLocationOnScreen(tl);int bb=tl[1]+tc.getHeight();if(bb>maxb)maxb=bb;}}}
    m[5]=maxb;
    android.util.Log.i("MOOCUTMEASURE","ICONS screen="+m[3]+" iconsBottom="+maxb+" padBottom="+(tb==null?-1:tb.getPaddingBottom()));
   });
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.view.View decor=a.getWindow().getDecorView();
    StringBuilder b=new StringBuilder();
    b.append("screen=").append(a.getResources().getDisplayMetrics().heightPixels);
    b.append(" density=").append(a.getResources().getDisplayMetrics().density);
    for(int i=0;i<a.editorView().getChildCount();i++){
     android.view.View c=a.editorView().getChildAt(i);
     int[] l=new int[2];c.getLocationOnScreen(l);
     b.append(" | ").append(i).append(":").append(c.getClass().getSimpleName()).append(" top=").append(l[1]).append(" h=").append(c.getHeight()).append(" vis=").append(c.getVisibility());
    }
    android.util.Log.i("MOOCUTMEASURE","LAYOUT "+b);
   });
   Assert.assertTrue("timeline bar not laid out",m[4]>0);
   Assert.assertTrue("tool bar not found on screen: top "+m[1]+" bottom "+m[2],m[1]>0&&m[2]>m[1]);
   Assert.assertTrue("timeline ("+m[0]+") overlaps the tool bar ("+m[1]+")",m[0]<=m[1]);
   Assert.assertTrue("the last row of tools is behind the navigation bar: bottom "+m[5]+" > screen "+m[3],m[5]>0&&m[5]<=m[3]);
   // each tool panel, opened by a real click on the real bottom-bar icon
   String[][] panels={{"نص","ui_text.png"},{"فلاتر","ui_filters.png"},{"تأثيرات","ui_effects.png"},{"ملصقات","ui_stickers.png"},{"ماسك","ui_mask.png"}};
   for(String[] p:panels){openTool(s,p[0]);Thread.sleep(1200);shot(p[1]);}
   /* آخر صف في الشيت (خانات البداية/النهاية) لازم يتسحب فوق شريط الأدوات، مش يفضل مدفون تحته. */
   openTool(s,"قص");Thread.sleep(1200);
   /* صف خانات البداية/النهاية لازم يبان كامل من غير أي سحب. */
   /* الصف بيتقاس من الشاشة نفسها (trimStartRow) مش بالبحث عن نص عنوان: العنوان اتشال من جوه
      الخانة وبقى صف لوحده، والتست كان بيقع لأنه بيدوّر على «البداية بالثواني» جوه الخانة. */
   final int[] s0={-1,-1};
   final int[] hd={-1,-1};
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.view.ViewGroup tb=a.toolBarView();int[] bl=new int[2];if(tb!=null)tb.getLocationOnScreen(bl);s0[0]=tb==null?-1:bl[1];
    int maxb=-1;
    if(a.trimStartRow instanceof android.view.ViewGroup){android.view.ViewGroup row=(android.view.ViewGroup)a.trimStartRow;
     for(int i=0;i<row.getChildCount();i++){android.view.View c=row.getChildAt(i);if(c.getVisibility()!=android.view.View.VISIBLE)continue;int[] cl=new int[2];c.getLocationOnScreen(cl);int bb=cl[1]+c.getHeight();if(bb>maxb)maxb=bb;}}
    s0[1]=maxb;
    android.view.View head=a.trimHeadRow;
    if(head!=null){int[] hl=new int[2];head.getLocationOnScreen(hl);hd[0]=hl[1];hd[1]=hl[1]+head.getHeight();
      boolean said=false;if(head instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)head;
        for(int i=0;i<g.getChildCount();i++){android.view.View c=g.getChildAt(i);if(c instanceof android.widget.TextView){CharSequence t=((android.widget.TextView)c).getText();if(t!=null&&t.toString().contains("البداية"))said=true;}}}
      hd[0]=said?hd[0]:-2;}
    android.util.Log.i("MOOCUTMEASURE","SHEET0 barTop="+s0[0]+" startRowBottom="+maxb+" headTop="+hd[0]+" headBottom="+hd[1]);
   });
   /* العنوان لازم يبقى فوق الخانتين ومقروء — الخانتين بلا عنوان معناها المستخدم بيخمّن. */
   Assert.assertTrue("the start/end fields have no visible label above them (headTop "+hd[0]+", rowBottom "+s0[1]+")",
       hd[0]>0&&hd[1]<=s0[1]);
   shot("ui_trim_open.png");
   Assert.assertTrue("the start/end row is not fully visible before any scrolling: bottom "+s0[1]+" > barTop "+s0[0],s0[1]>0&&s0[1]<=s0[0]);
   android.app.UiAutomation ua2=InstrumentationRegistry.getInstrumentation().getUiAutomation();
   /* لقطة وسط الشيت: صف «البداية/النهاية بالثواني» وخاناته الاتنين كاملين في النص. */
   {final int[] g={0,0,0,0};
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sv=shownScroll(a.getWindow().getDecorView());int[] l=new int[2];sv.getLocationOnScreen(l);g[0]=l[0];g[1]=l[1];g[2]=sv.getWidth();g[3]=sv.getHeight();});
    swipe(ua2,android.os.SystemClock.uptimeMillis(),g[0]+g[2]/2f,g[1]+g[3]*0.70f,g[1]+g[3]*0.35f);
    Thread.sleep(900);}
   shot("ui_trim_fields.png");
   for(int k=0;k<16;k++){
    final boolean[] more={false};
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sv=shownScroll(a.getWindow().getDecorView());more[0]=sv!=null&&sv.canScrollVertically(1);});
    if(!more[0])break;
    final int[] g={0,0,0,0};
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View sv=shownScroll(a.getWindow().getDecorView());int[] l=new int[2];sv.getLocationOnScreen(l);g[0]=l[0];g[1]=l[1];g[2]=sv.getWidth();g[3]=sv.getHeight();});
    swipe(ua2,android.os.SystemClock.uptimeMillis(),g[0]+g[2]/2f,g[1]+g[3]*0.85f,g[1]+g[3]*0.15f);
    Thread.sleep(400);
   }
   shot("ui_trim_end.png");
   final int[] sm={-1,-1,-1};
   onMain(()->{MainActivity a=current(MainActivity.class);
    android.view.ViewGroup tb=a.toolBarView();
    int[] bl=new int[2];if(tb!=null)tb.getLocationOnScreen(bl);
    sm[0]=tb==null?-1:bl[1];
    android.view.View sv=shownScroll(a.getWindow().getDecorView());
    if(sv!=null){
     int[] sl=new int[2];sv.getLocationOnScreen(sl);sm[2]=sl[1]+sv.getHeight();
     android.view.ViewGroup host=(android.view.ViewGroup)((android.widget.ScrollView)sv).getChildAt(0);
     int maxb=-1;
     for(int i=0;i<host.getChildCount();i++){android.view.View p=host.getChildAt(i);if(p.getVisibility()!=android.view.View.VISIBLE||!(p instanceof android.view.ViewGroup))continue;android.view.ViewGroup pg=(android.view.ViewGroup)p;
      for(int j=0;j<pg.getChildCount();j++){android.view.View c=pg.getChildAt(j);if(c.getVisibility()!=android.view.View.VISIBLE)continue;int[] cl=new int[2];c.getLocationOnScreen(cl);int bb=cl[1]+c.getHeight();if(bb>maxb)maxb=bb;}}
     sm[1]=maxb;
    }
    android.util.Log.i("MOOCUTMEASURE","SHEET barTop="+sm[0]+" lastControlBottom="+sm[1]+" scrollBottom="+sm[2]);
   });
   Assert.assertTrue("the sheet's last row is buried under the tool bar: bottom "+sm[1]+" > barTop "+sm[0],sm[1]>0&&sm[1]<=sm[0]);
  }
 }
 private void shot(String name) throws Exception {
  try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand("screencap -p /sdcard/Download/"+name))){while(in.read()>=0){}}
  Thread.sleep(700);
 }
 /** A check box or switch whose own label contains this text, so a heading with the same words is not clicked. */
 private static android.view.View findSwitch(android.view.View v,String t){
  if(v instanceof android.widget.CompoundButton&&((android.widget.CompoundButton)v).getText()!=null&&((android.widget.CompoundButton)v).getText().toString().contains(t))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findSwitch(g.getChildAt(i),t);if(r!=null)return r;}}
  return null;
 }
 /** Closes whichever panel is open, so the tool bar can be used again. */
 /** آخر MainActivity حية، من غير ActivityScenario.onActivity.
  *  السبب: onActivity بتنادي Instrumentation.waitForIdleSync الأول، واللي بيستنى الـmain queue تبقى
  *  idle. بعد أي gesture بيفضل في الـqueue sync barrier ما بينزلش، فالتست يعلّق للأبد (الستاك كان:
  *  Idler.waitForIdle ← waitForIdleSync ← ActivityScenario.onActivity). runOnMainSync بتنفّذ من غير
  *  ما تستنى idle، فبنجيب الـactivity من ActivityThread وبعدين نستخدمها. */
 private static MainActivity currentActivity(){
  try{
   Class<?> at=Class.forName("android.app.ActivityThread");
   Object th=at.getMethod("currentActivityThread").invoke(null);
   java.lang.reflect.Field f=at.getDeclaredField("mActivities");f.setAccessible(true);
   java.util.Map<?,?> acts=(java.util.Map<?,?>)f.get(th);
   for(Object rec:acts.values()){
    java.lang.reflect.Field af=rec.getClass().getDeclaredField("activity");af.setAccessible(true);
    Object a=af.get(rec);
    if(a instanceof MainActivity&&!((MainActivity)a).isFinishing())return (MainActivity)a;
   }
  }catch(Exception e){throw new RuntimeException("currentActivity",e);}
  return null;
 }
 private static <T extends android.app.Activity> T current(Class<T> type){
  T fallback=null;
  android.app.Activity cur=CURRENT_ACT;
  if(cur!=null&&type.isInstance(cur)&&!cur.isFinishing())return type.cast(cur);
  try{
   Class<?> at=Class.forName("android.app.ActivityThread");
   Object th=at.getMethod("currentActivityThread").invoke(null);
   java.lang.reflect.Field f=at.getDeclaredField("mActivities");f.setAccessible(true);
   java.util.Map<?,?> acts=(java.util.Map<?,?>)f.get(th);
   for(Object rec:acts.values()){
    java.lang.reflect.Field af=rec.getClass().getDeclaredField("activity");af.setAccessible(true);
    Object a=af.get(rec);
    if(type.isInstance(a)&&!((android.app.Activity)a).isFinishing()){
     if(((android.app.Activity)a).hasWindowFocus())return type.cast(a);
     if(fallback==null)fallback=type.cast(a);
    }
   }
  }catch(Exception e){throw new RuntimeException("current",e);}
  return fallback;
 }
 private static void onMain(Runnable r){InstrumentationRegistry.getInstrumentation().runOnMainSync(r);}

 /** الـscenario بيفضل مسجّل هنا، وبينقفل في @After على ثريد لوحده.
  *  close() بينادي waitForIdleSync، والـmain queue بعد أي gesture بيفضل فيه sync barrier ما بينزلش،
  *  فالإغلاق بيعلّق التست في آخره (الستاك: Idler.waitForIdle ← waitForIdleSync ← moveToState ← close).
  *  الإغلاق المتوازي ده بيخلّي التست يخلص حتى لو الإغلاق نفسه علّق. */
 private static final java.util.List<ActivityScenario<?>> OPEN=new java.util.ArrayList<>();
 private static volatile android.app.Activity CURRENT_ACT;
 private static <T extends android.app.Activity> ActivityScenario<T> trackLaunch(ActivityScenario<T> sc){
  OPEN.add(sc);
  /* بعد launch النشاط الجديد هو اللي عليه focus. بنسجّله هنا عشان current() ما ترجعش نشاط قديم
     لسه حي من تست سابق (ده اللي خلّى تست العنوان وتست الحفظ يفشلوا جوه الشظية ويعدّوا لوحدهم). */
  onMain(()->{for(android.app.Activity a:liveActivities())if(a.hasWindowFocus()){CURRENT_ACT=a;break;}});
  return sc;
 }
 private static void closeQuietly(final ActivityScenario<?> sc){
  Thread t=new Thread(()->{try{sc.close();}catch(Throwable ignored){}},"close-scenario");
  t.setDaemon(true);t.start();
  try{t.join(5000);}catch(InterruptedException e){Thread.currentThread().interrupt();}
  if(t.isAlive())android.util.Log.i("MOOCUTMEASURE","SCENARIO close did not return in 5s - left it running");
 }
 private static java.util.List<android.app.Activity> liveActivities(){
  java.util.List<android.app.Activity> out=new java.util.ArrayList<>();
  try{
   Class<?> at=Class.forName("android.app.ActivityThread");
   Object th=at.getMethod("currentActivityThread").invoke(null);
   java.lang.reflect.Field f=at.getDeclaredField("mActivities");f.setAccessible(true);
   java.util.Map<?,?> acts=(java.util.Map<?,?>)f.get(th);
   for(Object rec:acts.values()){
    java.lang.reflect.Field af=rec.getClass().getDeclaredField("activity");af.setAccessible(true);
    Object a=af.get(rec);
    if(a instanceof android.app.Activity&&!((android.app.Activity)a).isFinishing())out.add((android.app.Activity)a);
   }
  }catch(Exception e){throw new RuntimeException("liveActivities",e);}
  return out;
 }
 @org.junit.After public void closeScenarios(){
  for(ActivityScenario<?> sc:new java.util.ArrayList<>(OPEN))closeQuietly(sc);
  OPEN.clear();
  /* النشاط اللي فضل حي بيسيب المشغل والكوديك مفتوحين، والتست اللي بعده بياخد فيديو مش جاهز
     (vw/vh = 0) فالعنوان بيرسم صفر بكسل. بنقفله هنا صريح. */
  onMain(()->{for(android.app.Activity a:liveActivities()){try{a.finish();}catch(Throwable ignored){}}});
  CURRENT_ACT=null;
  try{Thread.sleep(300);}catch(InterruptedException e){Thread.currentThread().interrupt();}
 }

 private void closePanelIfOpen(ActivityScenario<MainActivity> s) throws Exception {
  final boolean[] open={false};
  onMain(()->{MainActivity x=currentActivity();android.view.View v=findText(x.getWindow().getDecorView(),"تأكيد");open[0]=v!=null&&v.isShown();if(open[0])v.performClick();});
  if(open[0])Thread.sleep(500);
 }
 /** Clicks a control inside one panel only, so a same-named home-screen tile is never hit instead. */
 private boolean clickInPanel(ActivityScenario<MainActivity> s,final int idx,final String label) throws Exception {
  final boolean[] hit={false};
  onMain(()->{try{
   MainActivity x=currentActivity();
   java.lang.reflect.Field f=MainActivity.class.getDeclaredField("panels");f.setAccessible(true);
   android.view.ViewGroup[] ps=(android.view.ViewGroup[])f.get(x);
   android.view.View v=ps[idx]==null?null:findText(ps[idx],label);
   if(v!=null){v.performClick();hit[0]=true;}
  }catch(Exception e){throw new RuntimeException(e);}});
  if(hit[0])Thread.sleep(700);
  return hit[0];
 }
 /** Opens a tool in the eight-tool bar. The older tools now live as chips inside «قص», and the
  *  auto-caption switch lives inside «نص», so this walks that path when the bar has no such icon. */
 private void openTool(ActivityScenario<MainActivity> s,String label) throws Exception {
  final boolean[] hit={false};
  onMain(()->{MainActivity x=currentActivity();android.view.View v=findDesc(x.getWindow().getDecorView(),label);if(v!=null){v.performClick();hit[0]=true;}});
  if(hit[0]){Thread.sleep(700);return;}
  closePanelIfOpen(s);
  onMain(()->{MainActivity x=currentActivity();android.view.View v=findDesc(x.getWindow().getDecorView(),"قص");Assert.assertNotNull("trim tool",v);v.performClick();});
  Thread.sleep(700);
  if(clickInPanel(s,0,label))return;
  closePanelIfOpen(s);
  onMain(()->{MainActivity x=currentActivity();android.view.View v=findDesc(x.getWindow().getDecorView(),"نص");Assert.assertNotNull("text tool",v);v.performClick();});
  Thread.sleep(700);
  Assert.assertTrue("no control named "+label,clickInPanel(s,2,label));
 }
 private static android.view.View findText(android.view.View v,String t){
  if(v instanceof android.widget.TextView&&((android.widget.TextView)v).getText().toString().contains(t))return v;
  if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.view.View r=findText(g.getChildAt(i),t);if(r!=null)return r;}}
  return null;
 }
 /** Drives the real screens: deliver a picked video, wait for the editor, press the export button, wait for the save button. */
 @Test public void uiOpenAndExportThroughScreens() throws Exception {
  File in=stage("h264_aac.mp4");
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor screen did not appear after picking a video",exp[0]);
   Thread.sleep(2500);shot("ui_editor.png");
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");b.performClick();});
   boolean saved=false;
   for(int i=0;i<180&&!saved;i++){Thread.sleep(500);final boolean[] vis={false};onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findText(a.getWindow().getDecorView(),"حفظ نسخة MP4");vis[0]=b!=null&&b.getVisibility()==android.view.View.VISIBLE;});saved=vis[0];}
   shot("ui_after_export.png");
   Assert.assertTrue("export did not finish (save button never appeared)",saved);
  }
 }
 /** The flow a person actually does end to end: two clips, a split, an Arabic caption, a filter,
  *  a 9:16 change and an export. The exported file is also copied to external storage so CI pulls
  *  it and a person can watch the real result, not just read an assertion. */
 @Test public void fullScenarioTwoClipsCaptionFilterRatio() throws Exception {
  final File a=stage("red_blue.mp4"),b=stage("green_bg.mp4");
  android.content.Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(app.getCacheDir(),"scenario.mp4");out.delete();
  final java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();uris.add(Uri.fromFile(a));uris.add(Uri.fromFile(b));
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   pickClips(s,uris);
   onMain(()->{MainActivity x=current(MainActivity.class);x.openClipForTest(0);});
   Thread.sleep(1200);
   onMain(()->{MainActivity x=current(MainActivity.class);x.lastHeadMs=1500;x.bar.setPlayhead(1500);});
   Thread.sleep(500);
   onMain(()->{MainActivity x=current(MainActivity.class);android.view.View v=findText(x.getWindow().getDecorView(),"قسّم هنا");Assert.assertNotNull("split button",v);v.performClick();});
   Thread.sleep(700);
   final int[] ns={-1};
   onMain(()->{MainActivity x=current(MainActivity.class);ns[0]=x.splits.size();});
   Assert.assertEquals("the split did not happen",1,ns[0]);
   onMain(()->{MainActivity x=current(MainActivity.class);try{
    java.lang.reflect.Method rm=MainActivity.class.getDeclaredMethod("range");rm.setAccessible(true);Object r=rm.invoke(x);
    long st=r.getClass().getField("startMs").getLong(r),en=r.getClass().getField("endMs").getLong(r);
    java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);
    java.util.List<CaptionOverlay.Cue> l=new java.util.ArrayList<>();l.add(new CaptionOverlay.Cue(300,Math.min(Math.max(600,en-st),1800),"مرحبا بيك في moocut"));cf.set(x,l);
    java.lang.reflect.Field f1=MainActivity.class.getDeclaredField("captionStart");f1.setAccessible(true);f1.setLong(x,st);
    java.lang.reflect.Field f2=MainActivity.class.getDeclaredField("captionEnd");f2.setAccessible(true);f2.setLong(x,en);
    java.lang.reflect.Field rf=MainActivity.class.getDeclaredField("captionReview");rf.setAccessible(true);((android.widget.EditText)rf.get(x)).setText("مرحبا بيك في moocut");
   }catch(Exception e){throw new RuntimeException(e);}});
   onMain(()->{MainActivity x=current(MainActivity.class);try{
    java.lang.reflect.Field ff=MainActivity.class.getDeclaredField("filter");ff.setAccessible(true);((android.widget.Spinner)ff.get(x)).setSelection(1);
    java.lang.reflect.Field rf=MainActivity.class.getDeclaredField("ratioSpin");rf.setAccessible(true);((android.widget.Spinner)rf.get(x)).setSelection(1);
   }catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(900);
   shot("ui_scenario_before_export.png");
   saveExport(s,out);
   // through MediaStore so the file lands in /sdcard/Download, which CI can pull and a person can watch
   android.content.ContentValues cv=new android.content.ContentValues();
   cv.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,"scenario_export.mp4");
   cv.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"video/mp4");
   cv.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,"Download");
   Uri pub=app.getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);
   Assert.assertNotNull("could not create the public copy",pub);
   try(InputStream in=new FileInputStream(out);OutputStream o=app.getContentResolver().openOutputStream(pub)){byte[] buf=new byte[65536];int n;while((n=in.read(buf))>0)o.write(buf,0,n);}
   Assert.assertEquals("both clips must be in the file",durationOf(a)+durationOf(b),durationOf(out),900);
   MediaMetadataRetriever r=new MediaMetadataRetriever();r.setDataSource(out.getAbsolutePath());
   int w=Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
   int h=Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
   String rotS=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
   android.graphics.Bitmap mid=r.getFrameAtTime(2500000,MediaMetadataRetriever.OPTION_CLOSEST);
   android.graphics.Bitmap cap=r.getFrameAtTime(900000,MediaMetadataRetriever.OPTION_CLOSEST);
   r.release();
   // a rotated file keeps its stored width/height, so read the rotation before judging the shape
   int rot=rotS==null?0:Integer.parseInt(rotS);
   int vw=(rot==90||rot==270)?h:w,vh=(rot==90||rot==270)?w:h;
   Assert.assertTrue("9:16 must give a portrait frame, got "+w+"x"+h+" rotation "+rot,vh>vw);
   Assert.assertNotNull("could not decode the middle frame",mid);
   int px=mid.getPixel(mid.getWidth()/2,mid.getHeight()/2);
   int rr=(px>>16)&255,gg=(px>>8)&255,bl=px&255;
   Assert.assertTrue("the black-and-white filter must flatten colour, got "+rr+"/"+gg+"/"+bl,
     Math.abs(rr-gg)<28&&Math.abs(gg-bl)<28);
   Assert.assertNotNull("could not decode the caption frame",cap);
   // the cue sits at 0.3-1.8 s and the middle frame has no caption, so the white text must add bright pixels
   int withCap=brightCount(cap),noCap=brightCount(mid);
   // 0.9 s and 2.5 s are two different pictures of a moving match, so their bright counts say nothing about
   // the caption. The same project is exported again with the cues cleared and compared at 0.9 s.
   final File noCueFile=new File(app.getCacheDir(),"scenario_nocaption.mp4");noCueFile.delete();
   onMain(()->{MainActivity x=current(MainActivity.class);try{java.lang.reflect.Field cf=MainActivity.class.getDeclaredField("cues");cf.setAccessible(true);((java.util.List)cf.get(x)).clear();}catch(Exception e){throw new RuntimeException(e);}});
   Thread.sleep(400);
   saveExport(s,noCueFile);
   android.graphics.Bitmap capPlain=frameAtMillis(noCueFile,900);
   Assert.assertNotNull("could not decode the caption moment without a caption",capPlain);
   int inBand=changedPixels(cap,capPlain,true),outBand=changedPixels(cap,capPlain,false);
   android.util.Log.i("MOOCUTMEASURE","scenario caption: bright with="+withCap+" without="+noCap+" bandDiff="+inBand+" outsideDiff="+outBand);
   Assert.assertTrue("the Arabic caption must show in the caption band (band "+inBand+", outside "+outBand+")",
     inBand>5*Math.max(1,outBand)+300);
   Assert.assertTrue("the exported file is too small: "+out.length(),out.length()>20000);
  }
 }

 /** Times what a person feels: opening the editor, and switching between the eight panels.
  *  Each switch is measured from the click to two frames later, so a repaint that never
  *  reaches the screen cannot look fast. The numbers go to /sdcard/Download/panel_perf.txt
  *  even when a step fails, so a failure still leaves the measurements behind. */
 @Test public void panelSwitchTimings() throws Exception {
  final File in=stage("h264_aac.mp4");
  final StringBuilder sb=new StringBuilder();
  sb.append("device ").append(android.os.Build.MODEL).append("\n");
  try{
   {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
    Thread.sleep(2000);
    final long t0=System.nanoTime();
    onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
    long open=-1;
    for(int i=0;i<120&&open<0;i++){
     Thread.sleep(50);
     final boolean[] ready={false};
     onMain(()->{MainActivity a=current(MainActivity.class);ready[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص")!=null;});
     if(ready[0])open=(System.nanoTime()-t0)/1000000;
    }
    sb.append("open_editor_ms=").append(open).append("\n");
    Thread.sleep(2000);
    // start from no panel open, otherwise tapping «قص» would split instead of opening the panel
    onMain(()->{MainActivity x=current(MainActivity.class);android.view.View v=findDesc(x.getWindow().getDecorView(),"تأكيد");if(v!=null)v.performClick();});
    Thread.sleep(500);
    String[] tools={"قص","صوت","نص","ملصقات","تأثيرات","فلاتر","نسبة","خلفية"};
    for(String tl:tools){
     final String label=tl;
     final java.util.concurrent.CountDownLatch latch=new java.util.concurrent.CountDownLatch(1);
     final long a0=System.nanoTime();
     onMain(()->{MainActivity x=current(MainActivity.class);android.view.View v=findDesc(x.getWindow().getDecorView(),label);Assert.assertNotNull("tool "+label,v);v.performClick();v.postOnAnimation(()->v.postOnAnimation(latch::countDown));});
     if(!latch.await(3,TimeUnit.SECONDS))sb.append("panel_").append(label).append("_ms=TIMEOUT\n");
     else sb.append("panel_").append(label).append("_ms=").append((System.nanoTime()-a0)/1000000).append("\n");
     final java.util.concurrent.CountDownLatch close=new java.util.concurrent.CountDownLatch(1);
     final long c0=System.nanoTime();
     final boolean[] hadTick={false};
     onMain(()->{MainActivity x=current(MainActivity.class);android.view.View v=findDesc(x.getWindow().getDecorView(),"تأكيد");hadTick[0]=v!=null;if(v!=null){v.performClick();v.postOnAnimation(()->v.postOnAnimation(close::countDown));}});
     if(!hadTick[0])sb.append("close_").append(label).append("_ms=NO_TICK\n");
     else if(close.await(3,TimeUnit.SECONDS))sb.append("close_").append(label).append("_ms=").append((System.nanoTime()-c0)/1000000).append("\n");
     else sb.append("close_").append(label).append("_ms=TIMEOUT\n");
    }
   }
  }finally{
   android.content.ContentValues cv=new android.content.ContentValues();
   cv.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,"panel_perf.txt");
   cv.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"text/plain");
   cv.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,"Download");
   android.net.Uri u=InstrumentationRegistry.getInstrumentation().getTargetContext().getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);
   try(OutputStream o=InstrumentationRegistry.getInstrumentation().getTargetContext().getContentResolver().openOutputStream(u)){o.write(sb.toString().getBytes("UTF-8"));}
   android.util.Log.i("moocut-perf",sb.toString());
  }
 }

 /** Counts real dropped frames while a person drags the timeline, scrolls a panel and plays the
  *  preview. A frame gap over 32 ms is a visible stutter on a 60 Hz screen. */
 @Test public void jankDuringDragScrollAndPlayback() throws Exception {
  final File in=stage("h264_aac.mp4");
  final StringBuilder sb=new StringBuilder();
  try{
   {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
    Thread.sleep(1500);
    onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
    final android.view.View[] ready={null};
    for(int i=0;i<60&&ready[0]==null;i++){Thread.sleep(100);onMain(()->{MainActivity a=current(MainActivity.class);ready[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
    Assert.assertNotNull("editor did not open",ready[0]);
    Thread.sleep(2500);
    // 1) drag the trim handle across the timeline, three times: one run on a shared emulator is too noisy
    final int[] geo=new int[4];
    onMain(()->{MainActivity a=current(MainActivity.class);int[] loc=new int[2];a.bar.getLocationOnScreen(loc);geo[0]=loc[0];geo[1]=loc[1];geo[2]=a.bar.getWidth();geo[3]=a.bar.getHeight();});
    android.app.UiAutomation ua=InstrumentationRegistry.getInstrumentation().getUiAutomation();
    java.util.ArrayList<Integer> dragMax=new java.util.ArrayList<>();
    for(int round=1;round<=3;round++){
     Frames fd=startFrames(s);
     injectDrag(ua,geo[0]+geo[2]*0.5f,geo[1]+geo[3]/2f,-140f);
     Thread.sleep(350);
     String line=stopFrames(s,fd,"drag_timeline_"+round);
     sb.append(line);
     int mg=Integer.parseInt(line.trim().replaceAll(".*_max_gap_ms=(\\d+).*","$1"));
     dragMax.add(mg);
    }
    java.util.Collections.sort(dragMax);
    sb.append("drag_timeline_median_max_gap_ms=").append(dragMax.get(1)).append("\n");
    // 2) scroll a long panel (effects)
    openTool(s,"تأثيرات");
    Thread.sleep(600);
    final int[] pg=new int[4];
    onMain(()->{MainActivity a=current(MainActivity.class);try{java.lang.reflect.Field f=MainActivity.class.getDeclaredField("panelSheet");f.setAccessible(true);android.view.View v=(android.view.View)f.get(a);int[] loc=new int[2];v.getLocationOnScreen(loc);pg[0]=loc[0];pg[1]=loc[1];pg[2]=v.getWidth();pg[3]=v.getHeight();}catch(Exception e){throw new RuntimeException(e);}});
    Frames f2=startFrames(s);
    float sx=pg[0]+pg[2]*0.5f,sy=pg[1]+pg[3]*0.75f;
    long t2=android.os.SystemClock.uptimeMillis();
    android.view.MotionEvent d2=android.view.MotionEvent.obtain(t2,t2,android.view.MotionEvent.ACTION_DOWN,sx,sy,0);d2.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(d2,true);d2.recycle();
    for(int i=1;i<=20;i++){android.view.MotionEvent m=android.view.MotionEvent.obtain(t2,t2+i*16,android.view.MotionEvent.ACTION_MOVE,sx,sy-120f*i/20f,0);m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();}
    android.view.MotionEvent u2=android.view.MotionEvent.obtain(t2,t2+21*16,android.view.MotionEvent.ACTION_UP,sx,sy-120f,0);u2.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(u2,true);u2.recycle();
    Thread.sleep(400);
    sb.append(stopFrames(s,f2,"scroll_effects"));
    // 3) play the preview for two seconds
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View v=findDesc(a.getWindow().getDecorView(),"تأكيد");if(v!=null)v.performClick();});
    Thread.sleep(500);
    Frames f3=startFrames(s);
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View p=findText(a.getWindow().getDecorView(),"▶");if(p!=null)p.performClick();});
    Thread.sleep(2000);
    onMain(()->{MainActivity a=current(MainActivity.class);android.view.View p=findText(a.getWindow().getDecorView(),"⏸");if(p!=null)p.performClick();});
    Thread.sleep(300);
    sb.append(stopFrames(s,f3,"play_preview"));
   }
  }finally{
   android.content.ContentValues cv=new android.content.ContentValues();
   cv.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,"feel_perf.txt");
   cv.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"text/plain");
   cv.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,"Download");
   android.net.Uri u=InstrumentationRegistry.getInstrumentation().getTargetContext().getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);
   try(OutputStream o=InstrumentationRegistry.getInstrumentation().getTargetContext().getContentResolver().openOutputStream(u)){o.write(sb.toString().getBytes("UTF-8"));}
   android.util.Log.i("moocut-jank",sb.toString());
  }
 }
 /** One horizontal drag of `dx` pixels, injected as real touch events. */
 private void injectDrag(android.app.UiAutomation ua,float px,float py,float dx) throws Exception {
  long t0=android.os.SystemClock.uptimeMillis();
  android.view.MotionEvent dn=android.view.MotionEvent.obtain(t0,t0,android.view.MotionEvent.ACTION_DOWN,px,py,0);
  dn.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(dn,true);dn.recycle();
  for(int i=1;i<=24;i++){
   android.view.MotionEvent m=android.view.MotionEvent.obtain(t0,t0+i*16,android.view.MotionEvent.ACTION_MOVE,px+dx*i/24f,py,0);
   m.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(m,true);m.recycle();
  }
  android.view.MotionEvent up=android.view.MotionEvent.obtain(t0,t0+25*16,android.view.MotionEvent.ACTION_UP,px+dx,py,0);
  up.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);ua.injectInputEvent(up,true);up.recycle();
 }
 private static final class Frames{final java.util.ArrayList<Long> ts=new java.util.ArrayList<>();volatile boolean on=false;}
 private Frames startFrames(ActivityScenario<MainActivity> s) throws Exception {
  final Frames f=new Frames();
  onMain(()->{MainActivity a=current(MainActivity.class);
   f.on=true;f.ts.clear();
   android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){
    public void doFrame(long ns){if(!f.on)return;f.ts.add(ns);android.view.Choreographer.getInstance().postFrameCallback(this);}
   });
  });
  Thread.sleep(120);
  return f;
 }
 private String stopFrames(ActivityScenario<MainActivity> s,final Frames f,final String name) throws Exception {
  onMain(()->{MainActivity a=current(MainActivity.class);f.on=false;});
  Thread.sleep(80);
  final String[] out={""};
  onMain(()->{MainActivity a=current(MainActivity.class);
   java.util.ArrayList<Long> ts=new java.util.ArrayList<>(f.ts);
   long max=0;int over32=0,over48=0;
   for(int i=1;i<ts.size();i++){long d=(ts.get(i)-ts.get(i-1))/1000000;if(d>max)max=d;if(d>32)over32++;if(d>48)over48++;}
   out[0]=name+"_frames="+ts.size()+"_max_gap_ms="+max+"_over32="+over32+"_over48="+over48+"\n";
  });
  return out[0];
 }

 /** «حذف السكتات» end to end: scan a real clip's audio, export, and measure the shorter file. */
 @Test public void silenceCutsShortenTheExportedFile() throws Exception {
  Context app=InstrumentationRegistry.getInstrumentation().getTargetContext();
  File in=stage("silence_gaps.mp4");
  long original=durationOf(in);
  Assert.assertEquals("fixture length",10000,original,500);
  java.util.List<long[]> cuts=AudioScan.cuts(app,Uri.fromFile(in),0,original,1);
  Assert.assertFalse("the fixture must contain pauses",cuts.isEmpty());
  long expected=0;for(long[] c:cuts)expected+=c[1]-c[0];
  Assert.assertTrue("expected at least 1.5 s of pauses, found "+expected,expected>=1500);
  {ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
   Thread.sleep(1500);
   onMain(()->{MainActivity a=current(MainActivity.class);a.onActivityResult(10,Activity.RESULT_OK,new android.content.Intent().setData(Uri.fromFile(in)));});
   final android.view.View[] exp={null};
   for(int i=0;i<40&&exp[0]==null;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);exp[0]=findText(a.getWindow().getDecorView(),"تجهيز الفيديو المقصوص");});}
   Assert.assertNotNull("editor did not open",exp[0]);
   Thread.sleep(2500);
   openTool(s,"قص");
   Thread.sleep(800);
   onMain(()->{MainActivity a=current(MainActivity.class);android.view.View b=findButton(a.getWindow().getDecorView(),"احذف السكتات");Assert.assertNotNull("silence button",b);b.performClick();});
   final long[] removed={-1};
   for(int i=0;i<60&&removed[0]<=0;i++){Thread.sleep(500);onMain(()->{MainActivity a=current(MainActivity.class);removed[0]=a.holes.isEmpty()?-1:Segments.total(a.holes);});}
   Assert.assertTrue("«احذف السكتات» added no deleted parts",removed[0]>0);
   File out=new File(app.getCacheDir(),"silence_out.mp4");out.delete();
   saveExport(s,out);
   long exported=durationOf(out);
   Assert.assertTrue("export should be shorter: "+exported+" ms vs "+original+" ms (cut "+removed[0]+" ms)",exported<=original-removed[0]/2);
   Assert.assertTrue("export dropped too much: "+exported+" ms vs "+original+" ms",exported>=original-removed[0]-800);
   Assert.assertTrue("export kept the audio track",hasAudio(out));
   String numbers="original="+original+"ms cut="+removed[0]+"ms exported="+exported+"ms expected_cut="+expected+"ms";
   android.util.Log.i("SilenceCutsNumbers",numbers);
   try{java.io.FileWriter w=new java.io.FileWriter(new java.io.File(app.getFilesDir(),"silence_numbers.txt"));w.write(numbers);w.close();}catch(Exception e){android.util.Log.i("SilenceCutsNumbers","write failed: "+e);}
  }
 }

 /** الفريم المتجمّد: الصورة تقف، الصوت يمشي، والملف بيطول بمقدار التجميد بالظبط. */
 @Test public void freezingAFrameHoldsThePictureAndLetsTheSoundRunOn() throws Exception {
  final File src=stage("h264_aac.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(ctx.getCacheDir(),"freeze.mp4");out.delete();
  ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
  final java.util.ArrayList<Uri> one=new java.util.ArrayList<>();one.add(Uri.fromFile(src));
  pickClips(s,one);
  Thread.sleep(1500);
  final long srcMs=durOf(ctx,Uri.fromFile(src));
  final long atMs=Math.max(800,srcMs/2),hold=3000;
  final boolean[] ok={false};
  onMain(()->{MainActivity a=current(MainActivity.class);ok[0]=a.freezeAtForTest(atMs,hold);});
  Assert.assertTrue("the app refused to hold the frame",ok[0]);
  exportTo(s,out);
  long outMs=durOf(ctx,Uri.fromFile(out));
  Assert.assertTrue("a 3 s hold must add 3 s: source "+srcMs+" ms, exported "+outMs+" ms",Math.abs((outMs-srcMs)-hold)<=150);
  Assert.assertTrue("the exported file lost its sound",hasAudio(out));
  android.graphics.Bitmap held1=frameAtMillis(out,atMs+150),held2=frameAtMillis(out,atMs+hold-150);
  Assert.assertTrue("the picture must stand still for the whole hold",changedPixels(held1,held2,false)<10);
  s.close();
 }

 /** مدة الستريم الصوتي نفسه، بالمللي، من الـtrack مش من الحاوية. */
 private static long audioTrackMs(File f) throws Exception {
  android.media.MediaExtractor ex=new android.media.MediaExtractor();
  try{
   ex.setDataSource(f.getAbsolutePath());
   for(int i=0;i<ex.getTrackCount();i++){
    android.media.MediaFormat mf=ex.getTrackFormat(i);
    String mime=mf.getString(android.media.MediaFormat.KEY_MIME);
    if(mime!=null&&mime.startsWith("audio/")){
     long us=mf.containsKey(android.media.MediaFormat.KEY_DURATION)?mf.getLong(android.media.MediaFormat.KEY_DURATION):-1;
     return us>0?us/1000:-1;
    }
   }
   return -1;
  }finally{ex.release();}
 }

 /** الصوت ما اتمسش: مدة الستريم الصوتي في المصدَّر = مدة الأصل. */
 @Test public void holdingAFrameLeavesTheSoundLengthAlone() throws Exception {
  final File src=stage("h264_aac.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(ctx.getCacheDir(),"freeze-sound.mp4");out.delete();
  ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
  final java.util.ArrayList<Uri> one=new java.util.ArrayList<>();one.add(Uri.fromFile(src));
  pickClips(s,one);
  Thread.sleep(1500);
  final long srcMs=durOf(ctx,Uri.fromFile(src));
  final long atMs=Math.max(800,srcMs/2);
  final boolean[] ok={false};
  onMain(()->{MainActivity a=current(MainActivity.class);ok[0]=a.freezeAtForTest(atMs,3000);});
  Assert.assertTrue("the app refused to hold the frame",ok[0]);
  exportTo(s,out);
  long srcAudio=audioTrackMs(src),outAudio=audioTrackMs(out);
  Assert.assertTrue("no audio track in the source to compare",srcAudio>0);
  Assert.assertTrue("the sound track must keep its length: source "+srcAudio+" ms, exported "+outAudio+" ms",Math.abs(outAudio-srcAudio)<=50);
  long outMs=durOf(ctx,Uri.fromFile(out));
  Assert.assertTrue("the picture must be 3 s longer: "+outMs,Math.abs((outMs-srcMs)-3000)<=150);
  s.close();
 }

 /** مقطع تاني بعد التجميد بيتأخر بمقدار التجميد بالظبط. */
 @Test public void aClipAfterAHoldStartsLaterByTheHold() throws Exception {
  final File first=stage("h264_aac.mp4"),second=stage("green_bg.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(ctx.getCacheDir(),"freeze-shift.mp4");out.delete();
  ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
  final java.util.ArrayList<Uri> two=new java.util.ArrayList<>();two.add(Uri.fromFile(first));two.add(Uri.fromFile(second));
  pickClips(s,two);
  Thread.sleep(1800);
  final long firstMs=durOf(ctx,Uri.fromFile(first)),secondMs=durOf(ctx,Uri.fromFile(second));
  final long atMs=Math.max(600,firstMs/2),hold=3000;
  final boolean[] ok={false};
  onMain(()->{MainActivity a=current(MainActivity.class);a.openClipForTest(0);ok[0]=a.freezeAtForTest(atMs,hold);});
  Assert.assertTrue("the app refused to hold the frame",ok[0]);
  exportTo(s,out);
  long outMs=durOf(ctx,Uri.fromFile(out));
  Assert.assertTrue("the two clips plus a 3 s hold must be 3 s longer: "+(firstMs+secondMs)+" -> "+outMs,Math.abs((outMs-(firstMs+secondMs))-hold)<=200);
  /* The second clip used to start at firstMs; with the hold it starts at firstMs + hold. So the end of the
     hold is still the held frame (two samples there look the same) and the moment after it is a different
     picture. Which colour the second clip is does not matter — that it changed does. */
  android.graphics.Bitmap stillA=frameAtMillis(out,firstMs+hold-500),stillB=frameAtMillis(out,firstMs+hold-150);
  android.graphics.Bitmap afterHold=frameAtMillis(out,firstMs+hold+250);
  Assert.assertTrue("the end of the hold must still be the held frame",changedPixels(stillA,stillB,false)<15);
  Assert.assertTrue("the second clip must start right after the hold, not earlier and not later",
    changedPixels(stillB,afterHold,false)>40);
  s.close();
 }

 /** تجميد في آخر المقطع: الطول بيزيد، والصوت ما بيتقطعش، والملف مش بيبقى أقصر من الصوت. */
 @Test public void aHoldAtTheEndLengthensTheFileWithoutCuttingTheSound() throws Exception {
  final File src=stage("h264_aac.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(ctx.getCacheDir(),"freeze-end.mp4");out.delete();
  ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
  final java.util.ArrayList<Uri> one=new java.util.ArrayList<>();one.add(Uri.fromFile(src));
  pickClips(s,one);
  Thread.sleep(1500);
  final long srcMs=durOf(ctx,Uri.fromFile(src));
  final boolean[] ok={false};
  onMain(()->{MainActivity a=current(MainActivity.class);ok[0]=a.freezeAtForTest(srcMs-300,3000);});
  Assert.assertTrue("the app refused to hold the frame at the end",ok[0]);
  exportTo(s,out);
  long outMs=durOf(ctx,Uri.fromFile(out)),outAudio=audioTrackMs(out);
  Assert.assertTrue("a hold at the end must still add 3 s: "+srcMs+" -> "+outMs,Math.abs((outMs-srcMs)-3000)<=200);
  Assert.assertTrue("the file must not end before its sound: video "+outMs+" audio "+outAudio,outMs>=outAudio-100);
  Assert.assertTrue("the sound must still be in the file",outAudio>0);
  s.close();
 }

 /** قياس سحب الفريمات على جهاز حقيقي — الرقم اللي بيحدد حد الـ١٥ ثانية، مقيس مش مفترض. */
 @Test public void reverseFrameGrabIsMeasuredOnTheDevice() throws Exception {
  final File src=stage("h264_aac.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final long ms=durOf(ctx,Uri.fromFile(src));
  final long[] times=Reverse.frameTimes(0,Math.min(3000,ms),30f);
  Assert.assertNotNull("the clip should be short enough to reverse",times);
  final java.io.File dir=new java.io.File(ctx.getCacheDir(),"revgrab");dir.mkdirs();
  long t0=System.currentTimeMillis();
  java.io.File[] frames=Reverse.grab(ctx,Uri.fromFile(src),times,dir);
  long took=System.currentTimeMillis()-t0;
  Assert.assertNotNull("frames could not be read",frames);
  Assert.assertEquals(times.length,frames.length);
  for(java.io.File f:frames)Assert.assertTrue("frame file is empty: "+f,f.length()>1000);
  double perFrame=took/(double)Math.max(1,frames.length);
  double worst=perFrame*Reverse.MAX_MS*30/1000.0;
  android.util.Log.i("MOOCUTREVERSE","grabbed "+frames.length+" frames in "+took+" ms ("+Math.round(perFrame)+" ms/frame); a full "+(Reverse.MAX_MS/1000)+" s clip would take "+Math.round(worst/1000)+" s");
  Assert.assertTrue("a full "+(Reverse.MAX_MS/1000)+" s clip would take "+Math.round(worst/1000)+" s to grab at "+Math.round(perFrame)+" ms/frame",worst<120000);
  for(java.io.File f:frames)f.delete();
 }

 private static android.graphics.Bitmap smallFrame(android.graphics.Bitmap b){
  return android.graphics.Bitmap.createScaledBitmap(b,160,90,true);
 }

 /** متوسط فرق الإضاءة بين صورتين بنفس المقاس — أدق من عدّ البكسلات اللي عدّت حد،
   * لأن التصغير بيمسح الفروق الصغيرة اللي العدّاد بيفوّتها. */
 private static double meanDiff(android.graphics.Bitmap a,android.graphics.Bitmap b){
  android.graphics.Bitmap x=smallFrame(a),y=smallFrame(b);
  int w=x.getWidth(),h=x.getHeight();double sum=0;long n=0;
  for(int yy=0;yy<h;yy++)for(int xx=0;xx<w;xx++){
   int p=x.getPixel(xx,yy),q=y.getPixel(xx,yy);
   int lp=(((p>>16)&255)*299+((p>>8)&255)*587+(p&255)*114)/1000;
   int lq=(((q>>16)&255)*299+((q>>8)&255)*587+(q&255)*114)/1000;
   sum+=Math.abs(lp-lq);n++;
  }
  return n==0?0:sum/n;
 }

 /** العكس: أول فريم في الملف المصدَّر لازم يبقى آخر فريم في الأصل، والطول يفضل زي ما هو. */
 @Test public void reversingAClipPlaysItsLastFrameFirst() throws Exception {
  final File src=stage("h264_aac.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(ctx.getCacheDir(),"reverse.mp4");out.delete();
  ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
  final java.util.ArrayList<Uri> one=new java.util.ArrayList<>();one.add(Uri.fromFile(src));
  pickClips(s,one);
  Thread.sleep(1500);
  final long ms=durOf(ctx,Uri.fromFile(src));
  Assert.assertTrue("the fixture must fit the reverse limit: "+ms+" ms",ms<=Reverse.MAX_MS);
  final boolean[] ok={false};final String[] why={""};
  onMain(()->{MainActivity a=current(MainActivity.class);why[0]=a.reverseRefusalForTest();ok[0]=a.reverseForTest();});
  Assert.assertTrue("the app refused to reverse: "+why[0],ok[0]);
  exportTo(s,out);
  long outMs=durOf(ctx,Uri.fromFile(out));
  Assert.assertTrue("a reversed clip keeps its length: source "+ms+" exported "+outMs,Math.abs(outMs-ms)<=400);
  android.graphics.Bitmap firstOut=frameAtMillis(out,200);
  android.graphics.Bitmap firstSrc=frameAtMillis(src,200);
  android.graphics.Bitmap lastSrc=frameAtMillis(src,Math.max(0,ms-150));
  double dFirst=meanDiff(firstOut,firstSrc),dLast=meanDiff(firstOut,lastSrc);
  android.util.Log.i("MOOCUTREVERSE","first frame of the file: mean diff to the source's first="+dFirst+" to the source's last="+dLast);
  Assert.assertTrue("the first frame must be the clip's last frame, not its first (diff to first="+dFirst+" to last="+dLast+")",dLast<dFirst-2);
  s.close();
 }

 /** المؤثر الصوتي: بيتحط في وقته، والتصدير بيمشي، والطول ما بيتغيرش. */
 @Test public void aSoundEffectIsPlacedAndExported() throws Exception {
  final File src=stage("h264_aac.mp4");
  final android.content.Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
  final File out=new File(ctx.getCacheDir(),"sfx.mp4");out.delete();
  ActivityScenario<MainActivity> s=trackLaunch(ActivityScenario.launch(MainActivity.class));
  final java.util.ArrayList<Uri> one=new java.util.ArrayList<>();one.add(Uri.fromFile(src));
  pickClips(s,one);
  Thread.sleep(1500);
  final long ms=durOf(ctx,Uri.fromFile(src));
  final boolean[] ok={false};
  onMain(()->{MainActivity a=current(MainActivity.class);ok[0]=a.addSfxForTest("whoosh-fast-soft",1000);});
  Assert.assertTrue("the app refused to place the sound effect",ok[0]);
  exportTo(s,out);
  long outMs=durOf(ctx,Uri.fromFile(out));
  Assert.assertTrue("a sound effect must not change the length: source "+ms+" exported "+outMs,Math.abs(outMs-ms)<=400);
  Assert.assertTrue("the exported file must still carry sound",hasAudio(out));
  s.close();
 }

  /** Exports once with the settings already on the screen and returns {width, height, durationMs} of the file. */
  private int[] exportOnce(ActivityScenario<MainActivity> s, File out, int res) throws Exception {
    out.delete();
    onMain(() -> {MainActivity a = current(MainActivity.class);a.setExportForTest(res, 0, 0);});
    onMain(() -> {MainActivity a = current(MainActivity.class);android.view.View b = findText(a.getWindow().getDecorView(), "تصدير");b.performClick();});
    Thread.sleep(600);
    onMain(() -> {MainActivity a = current(MainActivity.class);findText(a.getWindow().getDecorView(), "تجهيز الفيديو المقصوص").performClick();});
    boolean ready = false;
    for (int i = 0; i < 200 && !ready; i++) {
      Thread.sleep(500);
      final boolean[] v = {false};
      onMain(() -> {MainActivity a = current(MainActivity.class);android.view.View b = findText(a.getWindow().getDecorView(), "حفظ نسخة MP4");v[0] = b != null && b.getVisibility() == android.view.View.VISIBLE;});
      ready = v[0];
    }
    Assert.assertTrue("export did not finish", ready);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.onActivityResult(11, android.app.Activity.RESULT_OK, new android.content.Intent().setData(Uri.fromFile(out)));});
    long deadline = System.currentTimeMillis() + 30000;
    while (System.currentTimeMillis() < deadline && out.length() < 2000) Thread.sleep(300);
    Thread.sleep(1000);
    Assert.assertTrue("the export wrote no file", out.length() > 2000);
    MediaMetadataRetriever m = new MediaMetadataRetriever();
    m.setDataSource(out.getAbsolutePath());
    String dur = m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
    Bitmap f = m.getFrameAtTime(500000, MediaMetadataRetriever.OPTION_CLOSEST);
    if (f == null) f = m.getFrameAtTime(0);
    m.release();
    Assert.assertNotNull("no frame in the export", f);
    int w = f.getWidth(), h = f.getHeight();
    f.recycle();
    int durMs = dur == null ? 0 : Integer.parseInt(dur);
    android.util.Log.i("MOOCUTMEASURE", "EXPORTFRAME " + out.getName() + " " + w + "x" + h + " dur=" + durMs);
    return new int[]{w, h, durMs};
  }

  /** The frame a person picks is the frame in the file: 16:9 exports wide, 9:16 exports tall. */
  @Test public void exportedFrameFollowsTheChosenAspect() throws Exception {
    final File in = stage("h264_aac.mp4");
    ActivityScenario<MainActivity> s = trackLaunch(ActivityScenario.launch(MainActivity.class));
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.onActivityResult(10, android.app.Activity.RESULT_OK, new android.content.Intent().setData(Uri.fromFile(in)));});
    final android.view.View[] exp = {null};
    for (int i = 0; i < 40 && exp[0] == null; i++) {Thread.sleep(500);onMain(() -> {MainActivity a = current(MainActivity.class);exp[0] = findText(a.getWindow().getDecorView(), "تجهيز الفيديو المقصوص");});}
    Assert.assertNotNull("editor did not open", exp[0]);
    waitForClip(s);
    final Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();

    onMain(() -> {MainActivity a = current(MainActivity.class);a.setFrameShapeForTest(3, 0, 0);});   // 16:9
    int[] wide = exportOnce(s, new File(ctx.getCacheDir(), "aspect169.mp4"), 0);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.setFrameShapeForTest(1, 0, 0);});   // 9:16
    int[] tall = exportOnce(s, new File(ctx.getCacheDir(), "aspect916.mp4"), 0);

    Assert.assertTrue("the 16:9 export is not wider than tall: " + wide[0] + "x" + wide[1], wide[0] > wide[1]);
    Assert.assertTrue("the 9:16 export is not taller than wide: " + tall[0] + "x" + tall[1], tall[1] > tall[0]);
    Assert.assertNotEquals("both exports have the same shape", wide[0] + "x" + wide[1], tall[0] + "x" + tall[1]);
  }

  /** The speed a person picks is the length in the file: 2x exports in about half the time. */
  @Test public void theProjectSpeedChangesTheExportedLength() throws Exception {
    final File in = stage("h264_aac.mp4");
    ActivityScenario<MainActivity> s = trackLaunch(ActivityScenario.launch(MainActivity.class));
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.onActivityResult(10, android.app.Activity.RESULT_OK, new android.content.Intent().setData(Uri.fromFile(in)));});
    final android.view.View[] exp = {null};
    for (int i = 0; i < 40 && exp[0] == null; i++) {Thread.sleep(500);onMain(() -> {MainActivity a = current(MainActivity.class);exp[0] = findText(a.getWindow().getDecorView(), "تجهيز الفيديو المقصوص");});}
    Assert.assertNotNull("editor did not open", exp[0]);
    waitForClip(s);
    final Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();

    onMain(() -> {MainActivity a = current(MainActivity.class);a.setSpeedForTest(1);});   // 1x
    int[] normal = exportOnce(s, new File(ctx.getCacheDir(), "speed1x.mp4"), 0);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.setSpeedForTest(3);});   // 2x
    int[] fast = exportOnce(s, new File(ctx.getCacheDir(), "speed2x.mp4"), 0);

    Assert.assertTrue("the 1x export has no length", normal[2] > 1000);
    float ratio = fast[2] / (float) normal[2];
    android.util.Log.i("MOOCUTMEASURE", "EXPORTSPEED 1x=" + normal[2] + "ms 2x=" + fast[2] + "ms ratio=" + String.format(java.util.Locale.US, "%.2f", ratio));
    Assert.assertTrue("2x did not shorten the file: 1x=" + normal[2] + " 2x=" + fast[2], ratio > 0.35f && ratio < 0.65f);
  }

  /** A sticker has to be in the pixels of the exported file, at the size and place it was given. */
  @Test public void aStickerReachesTheExportedFile() throws Exception {
    final File in = stage("h264_aac.mp4");
    final Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
    final File plain = new File(ctx.getCacheDir(), "nosticker.mp4");
    final File withSticker = new File(ctx.getCacheDir(), "sticker.mp4");
    ActivityScenario<MainActivity> s = trackLaunch(ActivityScenario.launch(MainActivity.class));
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.onActivityResult(10, android.app.Activity.RESULT_OK, new android.content.Intent().setData(Uri.fromFile(in)));});
    final android.view.View[] exp = {null};
    for (int i = 0; i < 40 && exp[0] == null; i++) {Thread.sleep(500);onMain(() -> {MainActivity a = current(MainActivity.class);exp[0] = findText(a.getWindow().getDecorView(), "تجهيز الفيديو المقصوص");});}
    Assert.assertNotNull("editor did not open", exp[0]);
    waitForClip(s);

    int[] before = exportOnce(s, plain, 0);
    /* A big bright sticker over the whole middle of the frame: if it is not drawn, the middle pixel of the frame
       keeps the clip's own colour, and the two exports agree. */
    onMain(() -> {MainActivity a = current(MainActivity.class);a.addStickerForTest(0, 0xFFFF00FF, 0, 0.9f, 0, 60000);});
    Thread.sleep(800);
    int[] after = exportOnce(s, withSticker, 0);

    int c0 = middleColour(plain);
    int c1 = middleColour(withSticker);
    android.util.Log.i("MOOCUTMEASURE", "STICKER plain=" + Integer.toHexString(c0) + " sticker=" + Integer.toHexString(c1)
        + " size=" + before[0] + "x" + before[1] + " -> " + after[0] + "x" + after[1]);
    Assert.assertTrue("the sticker did not change the exported frame: " + Integer.toHexString(c0) + " vs " + Integer.toHexString(c1),
        colourDistance(c0, c1) > 60);
  }

  private int middleColour(File f) throws Exception {
    MediaMetadataRetriever r = new MediaMetadataRetriever();
    r.setDataSource(f.getAbsolutePath());
    Bitmap b = r.getFrameAtTime(1000000, MediaMetadataRetriever.OPTION_CLOSEST);
    if (b == null) b = r.getFrameAtTime(0);
    r.release();
    Assert.assertNotNull("no frame in " + f.getName(), b);
    int px = b.getPixel(b.getWidth() / 2, b.getHeight() / 2);
    b.recycle();
    return px;
  }

  private static int colourDistance(int a, int b) {
    int dr = ((a >> 16) & 255) - ((b >> 16) & 255), dg = ((a >> 8) & 255) - ((b >> 8) & 255), db = (a & 255) - (b & 255);
    return Math.abs(dr) + Math.abs(dg) + Math.abs(db);
  }

  /** The transition between two clips is in the file: the same moment looks different with it than without it. */
  @Test public void theTransitionBetweenTwoClipsReachesTheExportedFile() throws Exception {
    final File in = stage("red_blue.mp4");
    final Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
    final File plain = new File(ctx.getCacheDir(), "notransition.mp4");
    final File blended = new File(ctx.getCacheDir(), "transition.mp4");
    ActivityScenario<MainActivity> s = trackLaunch(ActivityScenario.launch(MainActivity.class));
    Thread.sleep(1500);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.onActivityResult(10, android.app.Activity.RESULT_OK, new android.content.Intent().setData(Uri.fromFile(in)));});
    final android.view.View[] exp = {null};
    for (int i = 0; i < 40 && exp[0] == null; i++) {Thread.sleep(500);onMain(() -> {MainActivity a = current(MainActivity.class);exp[0] = findText(a.getWindow().getDecorView(), "تجهيز الفيديو المقصوص");});}
    Assert.assertNotNull("editor did not open", exp[0]);
    waitForClip(s);

    onMain(() -> {MainActivity a = current(MainActivity.class);a.setTransitionForTest(0, 500);});   // no fade
    exportOnce(s, plain, 0);
    onMain(() -> {MainActivity a = current(MainActivity.class);a.setTransitionForTest(1, 500);});   // fade at the edges
    exportOnce(s, blended, 0);

    long plainEdge = edgeLuma(plain), blendedEdge = edgeLuma(blended);
    android.util.Log.i("MOOCUTMEASURE", "TRANSITION plainEdge=" + plainEdge + " blendedEdge=" + blendedEdge);
    Assert.assertTrue("the transition did not darken the first moment: " + plainEdge + " vs " + blendedEdge,
        blendedEdge * 4 < plainEdge * 3);
  }

  /** Luma of the first frame: a fade in starts dark. */
  private long edgeLuma(File f) throws Exception {
    MediaMetadataRetriever r = new MediaMetadataRetriever();
    r.setDataSource(f.getAbsolutePath());
    Bitmap b = r.getFrameAtTime(60000, MediaMetadataRetriever.OPTION_CLOSEST);
    r.release();
    Assert.assertNotNull("no first frame in " + f.getName(), b);
    int w = b.getWidth(), h = b.getHeight();
    long sum = 0; int n = 0;
    for (int y = 0; y < h; y += Math.max(1, h / 20)) for (int x = 0; x < w; x += Math.max(1, w / 20)) {
      int p = b.getPixel(x, y);
      sum += (((p >> 16) & 255) * 299 + ((p >> 8) & 255) * 587 + (p & 255) * 114) / 1000;
      n++;
    }
    b.recycle();
    return sum / Math.max(1, n);
  }
}
