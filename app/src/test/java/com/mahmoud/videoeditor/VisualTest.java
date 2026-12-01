package com.mahmoud.videoeditor;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.io.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28, qualifiers="w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class VisualTest {
 @Test public void renderArabicInterface()throws Exception{
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  View v=a.getWindow().getDecorView();v.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2400,View.MeasureSpec.EXACTLY));v.layout(0,0,1080,2400);
  Bitmap b=Bitmap.createBitmap(1080,2400,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/ui.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
  for(int pi=0;pi<8;pi++){a.showEditorForTest(pi);org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks();v.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2400,View.MeasureSpec.EXACTLY));v.layout(0,0,1080,2400);Bitmap pb=Bitmap.createBitmap(1080,2400,Bitmap.Config.ARGB_8888);v.draw(new Canvas(pb));try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/panel"+pi+".png")){pb.compress(Bitmap.CompressFormat.PNG,100,f);}}
  a.showEditorForTest(1);org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks();v.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2400,View.MeasureSpec.EXACTLY));v.layout(0,0,1080,2400);v.draw(new Canvas(b));try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/ui-editor-captions.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 @Test @Config(sdk=28,qualifiers="w320dp-h640dp-mdpi") public void renderAtEmulatorSize()throws Exception{
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  View v=a.getWindow().getDecorView();int W=320,H=640;
  new File("/tmp/proj/visual").mkdirs();
  v.measure(View.MeasureSpec.makeMeasureSpec(W,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));v.layout(0,0,W,H);
  Bitmap b=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
  try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/emu-home.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
  for(int pi:new int[]{0,1,3,4}){
   a.showEditorForTest(pi);org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
   v.measure(View.MeasureSpec.makeMeasureSpec(W,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));v.layout(0,0,W,H);
   Bitmap pb=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(pb));
   try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/emu-panel"+pi+".png")){pb.compress(Bitmap.CompressFormat.PNG,100,f);}
  }
 }
 @Test @Config(sdk=28,qualifiers="w320dp-h640dp-mdpi") public void renderExportSheet()throws Exception{
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();
  View v=a.getWindow().getDecorView();int W=320,H=640;
  a.showEditorForTest(0);org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
  a.showExportSheetForTest();org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
  v.measure(View.MeasureSpec.makeMeasureSpec(W,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(H,View.MeasureSpec.EXACTLY));v.layout(0,0,W,H);
  Bitmap b=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
  new File("/tmp/proj/visual").mkdirs();
  try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/export-sheet.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 @Test public void renderTitleStylesAndTiming()throws Exception{
  java.util.List<CaptionOverlay.Cue> cues=java.util.Collections.singletonList(new CaptionOverlay.Cue(1000,3000,"عنوان عربي تجريبي\nVideo title 123"));
  Bitmap frame=Bitmap.createBitmap(720,1280,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(frame);c.drawColor(0xff164e63);
  for(float anchor:new float[]{0.76f,0,-0.76f}){
   CaptionOverlay o=new CaptionOverlay(cues,Typeface.DEFAULT,new CaptionOverlay.Style(1.2f,0xffffeb3b,true,anchor));o.configure(new androidx.media3.common.util.Size(720,1280));
   Bitmap before=o.getBitmap(999000);int[] pixels=new int[before.getWidth()*before.getHeight()];before.getPixels(pixels,0,before.getWidth(),0,0,before.getWidth(),before.getHeight());for(int p:pixels)org.junit.Assert.assertEquals(0,Color.alpha(p));
   Bitmap b=o.getBitmap(1000000);int visible=0;b.getPixels(pixels,0,b.getWidth(),0,0,b.getWidth(),b.getHeight());for(int p:pixels)if(Color.alpha(p)>0)visible++;org.junit.Assert.assertTrue(visible>100);
   androidx.media3.effect.OverlaySettings st=o.getOverlaySettings(1000000);float y=(1-st.backgroundFrameAnchor.second)*1280/2f,x=360;c.drawBitmap(b,x-(1+st.overlayFrameAnchor.first)*b.getWidth()/2f,y-(1-st.overlayFrameAnchor.second)*b.getHeight()/2f,null);
   Bitmap after=o.getBitmap(3000000);after.getPixels(pixels,0,after.getWidth(),0,0,after.getWidth(),after.getHeight());for(int p:pixels)org.junit.Assert.assertEquals(0,Color.alpha(p));
  }
  try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/title-positions.png")){frame.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 @Test public void titleWithoutBackgroundHasTransparentMargin(){
  CaptionOverlay o=new CaptionOverlay(java.util.Collections.singletonList(new CaptionOverlay.Cue(0,1000,"نص بلا خلفية")),Typeface.DEFAULT,new CaptionOverlay.Style(1,Color.WHITE,false,0));o.configure(new androidx.media3.common.util.Size(720,1280));Bitmap b=o.getBitmap(0);org.junit.Assert.assertEquals(0,Color.alpha(b.getPixel(10,10)));org.junit.Assert.assertEquals(0,Color.alpha(b.getPixel(10,b.getHeight()/2)));
 }
 @Test public void renderTitleControls()throws Exception{
  MainActivity a=Robolectric.buildActivity(MainActivity.class).setup().get();View v=a.getWindow().getDecorView();v.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2400,View.MeasureSpec.EXACTLY));v.layout(0,0,1080,2400);
  a.showEditorForTest(2);v.measure(View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2400,View.MeasureSpec.EXACTLY));v.layout(0,0,1080,2400);
  Bitmap b=Bitmap.createBitmap(1080,2400,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/title-controls.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 @Test public void renderFonts()throws Exception{
  android.content.Context c=org.robolectric.RuntimeEnvironment.getApplication();String[] files=c.getAssets().list("fonts");int count=0;for(String f:files)if(f.endsWith(".ttf"))count++;
  Bitmap b=Bitmap.createBitmap(1000,count*100,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(b);cv.drawColor(Color.WHITE);int row=0;
  for(String f:files){if(!f.endsWith(".ttf"))continue;Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(Color.BLACK);p.setTextSize(20);cv.drawText(f,20,row*100+25,p);p.setTypeface(Typeface.createFromAsset(c.getAssets(),"fonts/"+f));p.setTextSize(36);cv.drawText("العربية جميلة • Video captions 123",40,row*100+76,p);row++;}
  try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/font-sheet.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 @Test public void renderArabicCaption()throws Exception{
  java.util.List<CaptionOverlay.Cue> cues=java.util.Collections.singletonList(new CaptionOverlay.Cue(0,5000,"اللغة العربية جميلة، تجربة كابشن تلقائي للفيديو"));
  CaptionOverlay o=new CaptionOverlay(cues,Typeface.DEFAULT);o.configure(new androidx.media3.common.util.Size(720,1280));Bitmap b=o.getBitmap(1000000);try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/caption.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
  Bitmap frame=Bitmap.createBitmap(720,1280,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(frame);c.drawColor(0xff164e63);Paint p=new Paint();p.setColor(0xff67e8f9);c.drawCircle(520,300,100,p);
  androidx.media3.effect.OverlaySettings settings=o.getOverlaySettings(1000000);float y=(1-settings.backgroundFrameAnchor.second)*1280/2f;float x=(1+settings.backgroundFrameAnchor.first)*720/2f;
  c.drawBitmap(b,x-(1+settings.overlayFrameAnchor.first)*b.getWidth()/2f,y-(1-settings.overlayFrameAnchor.second)*b.getHeight()/2f,null);
  try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/caption-placement.png")){frame.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
 @Test public void renderToolIcons()throws Exception{
  android.content.Context c=org.robolectric.RuntimeEnvironment.getApplication();
  int[] k={ToolIcon.TRIM,ToolIcon.CAPTIONS,ToolIcon.TEXT,ToolIcon.FILTER,ToolIcon.MASK,ToolIcon.BG,ToolIcon.SPEED,ToolIcon.AUDIO,ToolIcon.EXPORT};String[] n={"قص","كابشن","نص","فلتر","ماسك","إزالة خلفية","سرعة","صوت","تصدير"};
  android.widget.LinearLayout row=new android.widget.LinearLayout(c);row.setBackgroundColor(0xff0f172a);
  for(int i=0;i<k.length;i++){ToolIcon t=new ToolIcon(c,k[i],n[i],i<4?i:(i==8?4:-1));t.setSelected2(i==1);row.addView(t);}
  row.measure(View.MeasureSpec.UNSPECIFIED,View.MeasureSpec.UNSPECIFIED);row.layout(0,0,row.getMeasuredWidth(),row.getMeasuredHeight());
  Bitmap b=Bitmap.createBitmap(row.getMeasuredWidth(),row.getMeasuredHeight(),Bitmap.Config.ARGB_8888);row.draw(new Canvas(b));
  new File("/tmp/proj/visual").mkdirs();try(FileOutputStream f=new FileOutputStream("/tmp/proj/visual/tool-icons.png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
 }
}
