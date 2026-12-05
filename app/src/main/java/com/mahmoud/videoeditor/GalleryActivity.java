package com.mahmoud.videoeditor;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Size;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** In-app video gallery: thumbnails of the phone's videos, newest first. Tapping one returns its uri. */
public class GalleryActivity extends Activity {
 private static final int PERM=21,FILES=22;
 private final Handler ui=new Handler(Looper.getMainLooper());
 private final ExecutorService thumbs=Executors.newFixedThreadPool(2);
 private LinearLayout grid; private TextView note; private volatile boolean dead;
 private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}

 private String perm(){return Build.VERSION.SDK_INT>=33?Manifest.permission.READ_MEDIA_VIDEO:Manifest.permission.READ_EXTERNAL_STORAGE;}

 @Override protected void onCreate(Bundle b){
  super.onCreate(b);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff0E0F13);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  root.setPadding(0,dp(24),0,0);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(14),dp(6),dp(14),dp(6));
  TextView back=text("✕",20,Color.WHITE);back.setGravity(Gravity.CENTER);back.setContentDescription("إغلاق المعرض");back.setOnClickListener(v->finish());
  bar.addView(back,new LinearLayout.LayoutParams(dp(40),dp(40)));
  TextView title=text("اختار فيديو",17,Color.WHITE);title.setTypeface(Typeface.DEFAULT_BOLD);title.setPadding(dp(8),0,dp(8),0);
  bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  TextView files=text("ملفات",13,0xff00D8F0);files.setGravity(Gravity.CENTER);files.setPadding(dp(12),dp(8),dp(12),dp(8));files.setContentDescription("اختيار من ملفات الموبايل");files.setOnClickListener(v->openFiles());
  bar.addView(files);
  root.addView(bar);
  note=text("",12,0xff7C8CA0);note.setGravity(Gravity.CENTER);note.setPadding(dp(16),dp(24),dp(16),dp(8));root.addView(note);
  ScrollView sv=new ScrollView(this);grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);grid.setPadding(dp(4),dp(4),dp(4),dp(4));sv.addView(grid);
  root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
  setContentView(root);
  if(checkSelfPermission(perm())==PackageManager.PERMISSION_GRANTED)load();
  else requestPermissions(new String[]{perm()},PERM);
 }

 @Override public void onRequestPermissionsResult(int req,String[] p,int[] r){
  if(req==PERM){if(r.length>0&&r[0]==PackageManager.PERMISSION_GRANTED)load();else note.setText("المعرض محتاج إذن الفيديوهات. تقدر تضغط «ملفات» فوق وتختار الفيديو من ملفات الموبايل.");}
 }

 private void openFiles(){
  Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("video/*").addCategory(Intent.CATEGORY_OPENABLE);
  i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
  startActivityForResult(i,FILES);
 }
 @Override protected void onActivityResult(int req,int res,Intent data){
  super.onActivityResult(req,res,data);
  if(req==FILES&&res==RESULT_OK&&data!=null&&data.getData()!=null)finishWith(data.getData());
 }
 private void finishWith(Uri u){setResult(RESULT_OK,new Intent().setData(u).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION));finish();}

 private static final class Item{long id;long dur;}

 private void load(){
  note.setText("بحمّل الفيديوهات...");
  new Thread(()->{
   final ArrayList<Item> items=new ArrayList<>();
   try(Cursor c=getContentResolver().query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,new String[]{MediaStore.Video.Media._ID,MediaStore.Video.Media.DURATION},null,null,MediaStore.Video.Media.DATE_ADDED+" DESC")){
    while(c!=null&&c.moveToNext()&&items.size()<300){Item it=new Item();it.id=c.getLong(0);it.dur=c.getLong(1);items.add(it);}
   }catch(Exception ignored){}
   ui.post(()->{if(!dead)show(items);});
  }).start();
 }

 private void show(ArrayList<Item> items){
  grid.removeAllViews();
  if(items.isEmpty()){note.setText("مفيش فيديوهات على الموبايل. اضغط «ملفات» لو الفيديو في مكان تاني.");return;}
  note.setText("");
  int cols=3;int cw=(getResources().getDisplayMetrics().widthPixels-dp(8)-dp(3*2*cols))/cols;
  for(int i=0;i<items.size();i+=cols){
   LinearLayout row=new LinearLayout(this);
   for(int k=0;k<cols;k++){
    if(i+k>=items.size()){row.addView(new View(this),new LinearLayout.LayoutParams(cw,cw));continue;}
    final Item it=items.get(i+k);
    FrameLayout cell=new FrameLayout(this);cell.setBackgroundColor(0xff1A1C23);cell.setTag("gallery-item");cell.setContentDescription("فيديو مدته "+fmt(it.dur));
    final ImageView iv=new ImageView(this);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);cell.addView(iv,new FrameLayout.LayoutParams(-1,-1));
    TextView badge=text(fmt(it.dur),10,Color.WHITE);badge.setBackgroundColor(0x99000000);badge.setPadding(dp(4),dp(1),dp(4),dp(1));
    FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.START);bp.setMargins(dp(4),0,0,dp(4));cell.addView(badge,bp);
    final Uri u=ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,it.id);
    cell.setOnClickListener(v->finishWith(u));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(cw,cw);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(cell,lp);
    thumbs.execute(()->{
     Bitmap bm=null;
     try{
      if(Build.VERSION.SDK_INT>=29)bm=getContentResolver().loadThumbnail(u,new Size(240,240),null);
      else bm=MediaStore.Video.Thumbnails.getThumbnail(getContentResolver(),it.id,MediaStore.Video.Thumbnails.MINI_KIND,null);
     }catch(Exception ignored){}
     final Bitmap fb=bm;
     if(fb!=null)ui.post(()->{if(!dead)iv.setImageBitmap(fb);});
    });
   }
   grid.addView(row);
  }
 }
 private static String fmt(long ms){long s=Math.max(0,ms/1000);return String.format(Locale.US,"%d:%02d",s/60,s%60);}

 @Override protected void onDestroy(){dead=true;thumbs.shutdownNow();ui.removeCallbacksAndMessages(null);super.onDestroy();}
}
