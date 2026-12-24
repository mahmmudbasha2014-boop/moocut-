package com.mahmoud.videoeditor;
import android.graphics.*;
import android.text.*;
import androidx.media3.effect.BitmapOverlay;
import java.util.*;
/** Android's StaticLayout performs Arabic shaping and bidi. Output canvas is 720px wide. */
@androidx.media3.common.util.UnstableApi
public final class CaptionOverlay extends BitmapOverlay {
 public static final class Cue {public long startMs,endMs;public String text;public Cue(long s,long e,String t){startMs=s;endMs=e;text=t;}}
 private int width=680,height=220;
 public static final class Style {
  public final float scale,anchor;public final int color;public final boolean background;
  public Style(float scale,int color,boolean background,float anchor){if(scale<0.5f||scale>2||anchor < -0.76f||anchor>0.76f)throw new IllegalArgumentException("style");this.scale=scale;this.color=color;this.background=background;this.anchor=anchor;}
  public static Style defaults(){return new Style(1,Color.WHITE,true,-0.76f);}
 }
 private final Style style;
 private final List<Cue> cues;private final Typeface font;private int last=-2;private Bitmap bitmap;
 public CaptionOverlay(List<Cue> c,Typeface f){this(c,f,Style.defaults());}
 public CaptionOverlay(List<Cue> c,Typeface f,Style s){cues=c;font=f;style=s;}
 @Override public void configure(androidx.media3.common.util.Size size){width=Math.max(160,(int)(size.getWidth()*0.92));height=Math.max(100,(int)(size.getHeight()*0.35));last=-2;super.configure(size);}
 @Override public androidx.media3.effect.OverlaySettings getOverlaySettings(long timeUs){return new androidx.media3.effect.OverlaySettings.Builder().setBackgroundFrameAnchor(0,style.anchor).setOverlayFrameAnchor(0,style.anchor>0?1:(style.anchor<0?-1:0)).build();}
 @Override public Bitmap getBitmap(long timeUs){int active=-1;for(int i=0;i<cues.size();i++)if(timeUs/1000>=cues.get(i).startMs&&timeUs/1000<cues.get(i).endMs){active=i;break;}if(active==last&&bitmap!=null)return bitmap;
  last=active;bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);if(active<0)return bitmap;
  Canvas canvas=new Canvas(bitmap);TextPaint paint=new TextPaint(Paint.ANTI_ALIAS_FLAG);paint.setTypeface(font);paint.setColor(style.color);paint.setTextSize(width/20f*style.scale);paint.setShadowLayer(3,1,2,Color.BLACK);
  StaticLayout layout=StaticLayout.Builder.obtain(cues.get(active).text,0,cues.get(active).text.length(),paint,width-40).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL).setIncludePad(true).build();
  while(layout.getHeight()>height-28 && paint.getTextSize()>12){paint.setTextSize(paint.getTextSize()-2);layout=StaticLayout.Builder.obtain(cues.get(active).text,0,cues.get(active).text.length(),paint,width-40).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL).build();}
  Paint bg=new Paint(Paint.ANTI_ALIAS_FLAG);bg.setColor(0xb0000000);float top=style.anchor>0?4:(style.anchor==0?Math.max(4,(height-layout.getHeight()-24)/2f):Math.max(4,height-layout.getHeight()-28));if(style.background)canvas.drawRoundRect(8,top,width-8,Math.min(height-4,top+layout.getHeight()+24),14,14,bg);canvas.translate(20,top+12);layout.draw(canvas);return bitmap;
 }
 /** The segment lines of a transcript. A line may carry a leading tag ("S" for a segment, "T" for a
  *  token); only segments become cues here, and the token lines are read by {@link CaptionWords}. */
 public static List<Cue> parse(String transcript){List<Cue> result=new ArrayList<>();if(transcript==null)return result;for(String line:transcript.split("\n")){String[] p=line.split("\t",4);int o=p.length==4&&"S".equals(p[0])?1:(p.length==4&&"T".equals(p[0])?-1:0);if(o<0)continue;if(p.length-o>=3){try{long s=Long.parseLong(p[o].trim()),e=Long.parseLong(p[o+1].trim());String text=p[o+2].trim();if(e>s&&!text.isEmpty())result.add(new Cue(s,e,text));}catch(NumberFormatException ignored){}}}return result;}
}
