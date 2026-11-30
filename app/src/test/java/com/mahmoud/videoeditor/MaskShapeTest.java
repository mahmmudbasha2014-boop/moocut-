package com.mahmoud.videoeditor;

import android.graphics.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.FileOutputStream;

/** Renders the three mask shapes over a test picture (host only). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MaskShapeTest {
 @Test public void rendersShapes()throws Exception{
  int w=360,h=640;Bitmap sheet=Bitmap.createBitmap(w*3+40,h,Bitmap.Config.ARGB_8888);Canvas sc=new Canvas(sheet);sc.drawColor(0xff334155);
  for(int k=1;k<=3;k++){
   Bitmap pic=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(pic);
   Paint p=new Paint();p.setShader(new LinearGradient(0,0,w,h,0xffff9800,0xff2196f3,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);
   MaskOverlay o=new MaskOverlay(k);o.configure(new androidx.media3.common.util.Size(w,h));Bitmap m=o.getBitmap(0);
   c.drawBitmap(m,0,0,null);
   sc.drawBitmap(pic,(k-1)*(w+20),0,null);
   Assert.assertEquals(0xff000000,m.getPixel(2,2));
   Assert.assertEquals(0,m.getPixel(w/2,h/2)>>>24);
  }
  try(FileOutputStream out=new FileOutputStream("/tmp/proj/visual/mask.png")){sheet.compress(Bitmap.CompressFormat.PNG,100,out);}
 }
}
