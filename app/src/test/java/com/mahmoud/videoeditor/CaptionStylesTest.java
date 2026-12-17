package com.mahmoud.videoeditor;

import android.graphics.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.FileOutputStream;

/** Renders every caption preset (host only, computer render). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CaptionStylesTest {
  /** The fonts live in the module's assets; find them from wherever the build was started. */
  static String assets(){
    for(String c:new String[]{"app/src/main/assets/fonts","src/main/assets/fonts"}){if(new java.io.File(c).isDirectory())return c;}
    return "app/src/main/assets/fonts";
  }
 @Test public void rendersAllPresets()throws Exception{
  int n=CaptionStyles.ALL.length,w=540,h=180,cols=2,rows=(n+1)/2;
  Bitmap sheet=Bitmap.createBitmap(w*cols+10,(h+10)*rows,Bitmap.Config.ARGB_8888);Canvas sc=new Canvas(sheet);sc.drawColor(0xff0f172a);
  String text="الصبر مفتاح الفرج دائما";
  for(int i=0;i<n;i++){
   CaptionStyles.Preset p=CaptionStyles.ALL[i];
   Typeface tf=Typeface.createFromFile(assets()+"/"+p.font);
   Bitmap b=CaptionStyles.render(text,p.hi!=0?2:-1,w,h,p,tf);
   Bitmap bg=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bg);
   Paint pt=new Paint();pt.setShader(new LinearGradient(0,0,w,h,0xffb45309,0xff1d4ed8,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,pt);c.drawBitmap(b,0,0,null);
   sc.drawBitmap(bg,(i%cols)*(w+10),(i/cols)*(h+10),null);
   Assert.assertTrue("not blank "+p.name,hasInk(b));
  }
  new java.io.File("/tmp/proj/visual").mkdirs();
  try(FileOutputStream out=new FileOutputStream("/tmp/proj/visual/captions.png")){sheet.compress(Bitmap.CompressFormat.PNG,100,out);}
 }
 private static boolean hasInk(Bitmap b){for(int y=0;y<b.getHeight();y+=3)for(int x=0;x<b.getWidth();x+=3)if((b.getPixel(x,y)>>>24)>0)return true;return false;}
 @Test public void wordIndex(){
  Assert.assertEquals(0,CaptionStyles.activeWord("a b c d",0,0,4000));
  Assert.assertEquals(2,CaptionStyles.activeWord("a b c d",2500,0,4000));
  Assert.assertEquals(3,CaptionStyles.activeWord("a b c d",3999,0,4000));
  Assert.assertEquals(-1,CaptionStyles.activeWord("  ",100,0,4000));
 }
}
