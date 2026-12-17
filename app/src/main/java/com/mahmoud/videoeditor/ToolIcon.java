package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Bottom tool bar item: a drawn icon with an Arabic label. Unavailable tools are dimmed and marked soon. */
public class ToolIcon extends View {
 public static final int TRIM=0,CAPTIONS=1,TEXT=2,FILTER=3,MASK=4,BG=5,SPEED=6,AUDIO=7,EXPORT=8,FRAME=9,ALPHA=10,TEMPLATES=11,SLIDERS=12,CLIPS=13,KEYFRAME=14,TRANSITION=15,STICKERS=16,EFFECTS=17;
 public final int kind,panel; public final String label;
 private boolean selected; private boolean bare; private float bareScale=1.9f; public void setBare(boolean b){bare=b;requestLayout();invalidate();} public void setIconScale(float f){bareScale=f;requestLayout();invalidate();}
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final float d=getResources().getDisplayMetrics().density;
 public ToolIcon(Context c,int kind,String label,int panel){super(c);this.kind=kind;this.label=label;this.panel=panel;setContentDescription(available()?label:label+" قريبًا");}
 public boolean available(){return panel>=0;}
 public void setSelected2(boolean s){selected=s;invalidate();}
 private int glyphOverride=0;
 public void setGlyphColor(int c){glyphOverride=c;invalidate();}
 private boolean fill;public void setFill(boolean f){fill=f;requestLayout();}
 @Override protected void onMeasure(int w,int h){int mw=(fill&&MeasureSpec.getMode(w)==MeasureSpec.EXACTLY)?MeasureSpec.getSize(w):(int)(62*d);setMeasuredDimension(mw,(int)((bare?40:66)*d));}
 @Override protected void onDraw(Canvas c){
  int accent=0xff00D8F0;
  if(bare)c.save();if(bare)c.scale(bareScale,bareScale,getWidth()/2f,20*d);
  int color=glyphOverride!=0?glyphOverride:(bare?0xffFFFFFF:!available()?0xff5C6B7C:selected?accent:0xffC2D0E0);
  if(selected&&!bare){
   p.setStyle(Paint.Style.FILL);
   p.setShader(new LinearGradient(0,0,getWidth(),getHeight(),0x2E22D3EE,0x1A22D3EE,Shader.TileMode.CLAMP));
   c.drawRoundRect(4*d,3*d,getWidth()-4*d,getHeight()-3*d,12*d,12*d,p);
   p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.2f*d);p.setColor(0x9900D8F0);
   c.drawRoundRect(4*d,3*d,getWidth()-4*d,getHeight()-3*d,12*d,12*d,p);
  }
  p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2*d);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  float cx=getWidth()/2f,cy=20*d,r=10*d;
  switch(kind){
   case TRIM:c.drawCircle(cx-5*d,cy+6*d,3.5f*d,p);c.drawCircle(cx+5*d,cy+6*d,3.5f*d,p);c.drawLine(cx-3*d,cy+3*d,cx+6*d,cy-9*d,p);c.drawLine(cx+3*d,cy+3*d,cx-6*d,cy-9*d,p);break;
   case CAPTIONS:{RectF b=new RectF(cx-r-1*d,cy-r+2*d,cx+r+1*d,cy+r-2*d);c.drawRoundRect(b,3*d,3*d,p);p.setStyle(Paint.Style.FILL);p.setTextSize(9*d);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);c.drawText("CC",cx,cy+3.5f*d,p);break;}
   case TEXT:p.setStyle(Paint.Style.FILL);p.setTextSize(24*d);p.setTypeface(Typeface.SERIF);p.setTextAlign(Paint.Align.CENTER);c.drawText("T",cx,cy+8*d,p);break;
   case FILTER:{c.drawCircle(cx,cy,r,p);p.setStyle(Paint.Style.FILL);c.drawArc(new RectF(cx-r,cy-r,cx+r,cy+r),-90,180,true,p);p.setStyle(Paint.Style.STROKE);c.drawCircle(cx,cy,r,p);break;}
   case MASK:{RectF b=new RectF(cx-r,cy-r,cx+r,cy+r);p.setPathEffect(new DashPathEffect(new float[]{4*d,3*d},0));c.drawRoundRect(b,3*d,3*d,p);p.setPathEffect(null);c.drawCircle(cx,cy,5.5f*d,p);break;}
   case BG:c.drawCircle(cx,cy-4*d,4.5f*d,p);c.drawArc(new RectF(cx-9*d,cy+2*d,cx+9*d,cy+20*d),200,140,false,p);c.drawLine(cx-10*d,cy-10*d,cx+10*d,cy+10*d,p);break;
   case SPEED:c.drawArc(new RectF(cx-r,cy-r+3*d,cx+r,cy+r+3*d),180,180,false,p);c.drawLine(cx,cy+3*d,cx+6*d,cy-5*d,p);c.drawLine(cx-r,cy+3*d,cx+r,cy+3*d,p);break;
   case AUDIO:{Path q=new Path();q.moveTo(cx-9*d,cy-3*d);q.lineTo(cx-4*d,cy-3*d);q.lineTo(cx+1*d,cy-8*d);q.lineTo(cx+1*d,cy+8*d);q.lineTo(cx-4*d,cy+3*d);q.lineTo(cx-9*d,cy+3*d);q.close();c.drawPath(q,p);c.drawArc(new RectF(cx+1*d,cy-6*d,cx+11*d,cy+6*d),-50,100,false,p);break;}
   case SLIDERS:{for(int q=0;q<3;q++){float yy=cy-7*d+q*7*d;c.drawLine(cx-10*d,yy,cx+10*d,yy,p);float kx=cx+(q==1?-4:q==0?4:1)*d*1.5f;p.setStyle(Paint.Style.FILL);c.drawCircle(kx,yy,2.6f*d,p);p.setStyle(Paint.Style.STROKE);}break;}
   case FRAME:{c.drawRoundRect(new RectF(cx-6*d,cy-r,cx+6*d,cy+r),2*d,2*d,p);c.drawLine(cx-r,cy-4*d,cx-r,cy+4*d,p);c.drawLine(cx+r,cy-4*d,cx+r,cy+4*d,p);break;}
   case TEMPLATES:{float q=7*d;c.drawRoundRect(new RectF(cx-q-2*d,cy-q-2*d,cx-1*d,cy-1*d),2*d,2*d,p);c.drawRoundRect(new RectF(cx+1*d,cy-q-2*d,cx+q+2*d,cy-1*d),2*d,2*d,p);c.drawRoundRect(new RectF(cx-q-2*d,cy+1*d,cx-1*d,cy+q+2*d),2*d,2*d,p);c.drawRoundRect(new RectF(cx+1*d,cy+1*d,cx+q+2*d,cy+q+2*d),2*d,2*d,p);break;}
   case ALPHA:{RectF a=new RectF(cx-r,cy-r,cx+r,cy+r);p.setColor(color);p.setStyle(Paint.Style.STROKE);c.drawRoundRect(a,3*d,3*d,p);p.setStyle(Paint.Style.FILL);p.setAlpha(110);c.drawCircle(cx,cy+2*d,6*d,p);p.setAlpha(255);break;}
   case CLIPS:{for(int q=0;q<3;q++){float x0=cx-11*d+q*8*d;c.drawRoundRect(new RectF(x0,cy-9*d,x0+6*d,cy+9*d),1.5f*d,1.5f*d,p);}c.drawLine(cx-11*d,cy,cx+11*d,cy,p);break;}
   case STICKERS:{Path q=new Path();q.moveTo(cx,cy-r);q.lineTo(cx+r*0.9f,cy+r*0.75f);q.lineTo(cx-r*0.9f,cy+r*0.75f);q.close();c.drawPath(q,p);c.drawCircle(cx-6*d,cy+10*d,2.2f*d,p);c.drawCircle(cx+6*d,cy+11*d,1.7f*d,p);break;}
   case EFFECTS:{c.drawCircle(cx,cy,r,p);c.drawLine(cx-r,cy,cx+r,cy,p);c.drawLine(cx,cy-r,cx,cy+r,p);c.drawLine(cx-7*d,cy-7*d,cx+7*d,cy+7*d,p);break;}
   case KEYFRAME:{Path q=new Path();for(int i=0;i<10;i++){double ang=Math.PI*2*i/10-Math.PI/2;float rr=i%2==0?r:r*0.45f;float x=cx+(float)(Math.cos(ang)*rr),y=cy+(float)(Math.sin(ang)*rr);if(i==0)q.moveTo(x,y);else q.lineTo(x,y);}q.close();c.drawPath(q,p);break;}
   case TRANSITION:{c.drawRoundRect(new RectF(cx-11*d,cy-7*d,cx-3*d,cy+7*d),2*d,2*d,p);c.drawRoundRect(new RectF(cx+3*d,cy-7*d,cx+11*d,cy+7*d),2*d,2*d,p);c.drawLine(cx-3*d,cy,cx+3*d,cy,p);c.drawLine(cx+3*d,cy,cx,cy-3*d,p);break;}
   case EXPORT:c.drawLine(cx-r,cy+2*d,cx-r,cy+r,p);c.drawLine(cx-r,cy+r,cx+r,cy+r,p);c.drawLine(cx+r,cy+r,cx+r,cy+2*d,p);c.drawLine(cx,cy+4*d,cx,cy-r,p);c.drawLine(cx,cy-r,cx-5*d,cy-r+5*d,p);c.drawLine(cx,cy-r,cx+5*d,cy-r+5*d,p);break;
  }
  if(bare){c.restore();return;}
  p.setStyle(Paint.Style.FILL);p.setColor(color);p.setTypeface(selected?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setTextAlign(Paint.Align.CENTER);float ts=11*d;p.setTextSize(ts);float tw2=p.measureText(label);float maxW=getWidth()-7*d;if(tw2>maxW&&tw2>0){ts=Math.max(8*d,ts*maxW/tw2);p.setTextSize(ts);}
  c.drawText(label,cx,44*d,p);
  if(!available()){p.setTypeface(Typeface.DEFAULT);p.setTextSize(9*d);c.drawText("قريبًا",cx,56*d,p);}
  if(selected){p.setColor(accent);c.drawCircle(cx,getHeight()-6*d,1.8f*d,p);}
 }
}
