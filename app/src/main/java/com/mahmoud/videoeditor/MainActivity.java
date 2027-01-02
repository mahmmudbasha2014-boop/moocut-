package com.mahmoud.videoeditor;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.Typeface;
import java.io.*;
import java.util.Locale;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.transformer.*;

@androidx.media3.common.util.UnstableApi
public class MainActivity extends Activity {
 private static final int PICK=10,SAVE=11,MODEL=12,MUSIC=13,OVERLAY=14;

 /** The installed version with Arabic-Indic digits, so the home label never drifts from the build. */
 private String arabicVersion(){
  String v="0.12.0";
  try{ String n=getPackageManager().getPackageInfo(getPackageName(),0).versionName; if(n!=null) v=n; }catch(Exception ignored){}
  StringBuilder b=new StringBuilder();
  // Version stays in Latin digits: with Arabic-Indic digits the dots nearly vanish on screen.
  b.append(v);
  return b.toString();
 }
 private final Handler handler=new Handler(Looper.getMainLooper());
 TrimBar bar; private boolean syncing=false; private LinearLayout editor; TexVideo video; TextView status,metadata; EditText start,end;
 private Button choose,preview,export,save,cancel; private ProgressBar progress;
 private Spinner filter,fontPicker;
 private Button transcribe,importModel; private TextView modelStatus; private ProgressBar modelProgress; private boolean importing=false; private Thread importThread;
 private EditText captionReview,titleText,titleStart,titleEnd; private Spinner titleSize,titleColor,titlePosition; private CheckBox titleBackground;
 private java.util.List<CaptionOverlay.Cue> cues=new java.util.ArrayList<>();
 private long captionStart=-1,captionEnd=-1;
 private volatile boolean transcribing=false;
 private Thread asrThread;
 private String[] fontFiles,fontLabels;
 private boolean combining; private Uri source; private long duration; long totalDurationMs(){return duration;} String statusText(){return status.getText().toString();} boolean isCombining(){return combining;} private Transformer transformer; private File output;
 private boolean exporting=false,previewing=false,saving=false; private boolean keyTitleDemo=false; private long exportExpectedMs=0; private long exportFrameMs=0; private int exportPieces=1;
 /** True while the export runs on segments that a speed pre-pass already sped up. */
 private boolean speedPrepassDone=false;
 /** The sped-up segments the final export composes, and the temp files behind them. */
 private java.util.ArrayList<Clips.Seg> prepassSegs=null;
 private final java.util.ArrayList<File> prepassTemps=new java.util.ArrayList<>();
 private Runnable speedPrepassNext; private TrimRange playingRange; private float pass2Speed=0; private File pass1Out;
 ImageView thumb,homeLogo; View videoFrame; private int waits=0; private final java.util.concurrent.atomic.AtomicLong frameSeq=new java.util.concurrent.atomic.AtomicLong(); private final java.util.concurrent.ExecutorService frameExec=java.util.concurrent.Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"frame");t.setDaemon(true);return t;}); private TextView homeHead,homeSub; private LinearLayout modelBox; private LinearLayout[] panels; private Spinner speedSpin,volSpin,ratioSpin,rotSpin,qualSpin,fpsSpin,qualLevelSpin; private Spinner asrLangSpin,asrQualitySpin; private LinearLayout exportSheet; private FrameLayout contentBox; private ToolIcon[] toolBtns; private Button play; TextView timecode; private TextView qualityChip; private int adjB=0,adjC=0,adjS=100; private final java.util.ArrayList<StickerOverlay> stickers=new java.util.ArrayList<>(); private int stickerPos=0; private float stickerSize=0.18f; private int fitPos=0; private Spinner fitSpin; private int transitionPos=0; private int transitionMs=500; private Spinner transitionSpin; private TextView transitionLabel; private TextView adjBLabel,adjCLabel,adjSLabel; private android.widget.SeekBar adjBBar,adjCBar,adjSBar;
 /** قاعدة محمود: أرقام لاتينية في كل حاجة. الدالة دي كانت بتحوّل الأرقام لعربية-هندية
  *  («0:01» و«4.000»)، وده اللي خلّى الشاشة فيها عربي-هندي جنب «1080p» لاتيني.
  *  pass-through بدل شيل النداءات: أي حد يستخدمها بعد كده يفضل لاتيني. */
 static String arDigits(String s){return s;}
 /** The clock, and how much of the clip is selected. The denominator is the whole clip, which a reader can
  *  take for the length of what will be saved; the selection is the number that decides the file's length. */
 /** The last line the clock showed. The device test reads it directly: same process, no main-thread trip. */
 static volatile String lastClockLine="";
 private String clockLine(long pos){return clockLine(pos,false);}
 /** While a handle is held the clock has to read the same second the selection reads. The clock floors to the
  * second (17960 ms -> 00:17) and the selection rounds to one decimal (17960 ms -> 18.0), so the same handle
  * printed two different numbers: run 52364381761 failed with "the clock says 17 s while the handle sits at 18 s"
  * and the log line "00:17 / 00:30 (مختار 18.0 ث)". Rounding both the same way is the fix; a tolerance in the
  * test would have kept the defect. */
 private String clockLine(long pos,boolean roundSec){
  String line=(roundSec?clockSel(pos):clock(pos))+" / "+clock(duration);
  long sel=bar==null?0:Math.max(0,bar.endMs()-bar.startMs());
  if(duration>0&&sel>0&&sel<duration-100)line+=" (مختار "+arDigits(selText(sel))+" ث)";
  lastClockLine=line;
  return line;
 }
 /* الساعة وقت سحب المقبض بتتقرا من نفس الرقم اللي المختار بيعرضه: نقرّب لعُشر الثانية الأول (نفس تقريب
    «مختار 18.0 ث») وبعدين ناخد الثانية الصح. لو قرّبنا للثانية على طول، 23.669 بتطلع 24 والمختار 23.7 —
    نفس التناقض اللي التست شافه على الجهاز. */
 static long selTenths(long ms){return Math.round(ms/100.0);}
 static String clockSel(long ms){long s=selTenths(ms)/10;return String.format(Locale.US,"%02d:%02d",s/60,s%60);}
 static String clock(long ms){long s=ms/1000;return String.format(Locale.US,"%02d:%02d",s/60,s%60);}
 /** The selected length as the clock line prints it: one decimal, rounded. Kept next to the clock so a test can
  *  prove the two formatters agree on the same millisecond value instead of trusting the comment above. */
 static String selText(long ms){long t=selTenths(ms);return (t/10)+"."+(t%10);}
 private String clockMs(long ms){long s=ms/1000;return String.format(Locale.US,"%02d:%02d.%03d",s/60,s%60,ms%1000);}
 private void loadStrip(final Uri u,final long dur){final int n=10;new Thread(()->{MediaMetadataRetriever r=new MediaMetadataRetriever();android.graphics.Bitmap[] t=new android.graphics.Bitmap[n];try{r.setDataSource(this,u);for(int i=0;i<n;i++){if(isDestroyed()||source!=u)return;android.graphics.Bitmap f=r.getFrameAtTime(dur*1000L*i/n,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);if(f!=null){int h=120,w=Math.max(1,f.getWidth()*h/Math.max(1,f.getHeight()));t[i]=android.graphics.Bitmap.createScaledBitmap(f,w,h,true);}}}catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}runOnUiThread(()->{if(!isDestroyed()&&source==u)bar.setThumbs(t);});},"strip").start();}
 /* True while a handle is held. The scrub callback also fires during a handle drag (the preview seek goes
    through it), and it used to write its own time into the clock: the line read 00:17 with 18.0 s selected. */
 private boolean handleDrag=false;
 long lastHeadMs=0; private long lastTickMs=-1000; private boolean playingShown=false; private MediaMetadataRetriever frameRet; private Uri frameRetUri;
 /** While a handle is dragged the frame is decoded at most every 140 ms, and only the newest
  *  position is decoded, so a fast drag cannot queue up work that then stalls the UI. */
 private long lastThumbAt=0; private long pendingThumbMs=-1; private boolean thumbPosted=false;
 /** A drag also seeks the preview player; that seek is coalesced the same way, so a fast drag
  *  does not push a dozen seeks into the player while the handle is still moving. */
 private long lastSeekAt=0; private long pendingSeekMs=-1; private boolean seekPosted=false;
 /** آخر فريم اتطلب مضبوط (بعد رفع الإصبع) والطريقة اللي اترسم بيها: التستات لازم تشوف
  *  المسار الحقيقي، مش تدخل من باب تاني بـexact=false وتقرا نتيجته على إنها الجواب. */
 public static volatile String lastExactUsed="";
 /** لما الفريم المضبوط يفشل، المؤشر بيتحرك لوقت الفريم اللي اترسم فعلًا (أقرب keyframe).
  *  الواجهة اللي بتقول الحقيقة مش محتاجة تحذير نصي: اللي على الشاشة هو اللي في الفيديو. */
 public static volatile long lastExactSyncMs=-1;
 /** آخر مرة المؤشر اتحرك لوقت الفريم اللي على الشاشة. الحقل ده مقروء من ثريد التست
  *  من غير ما يعدي على الـmain — عشان تعليق الواجهة يبان كعيب لوحده، مش كتست فاشل. */
 public static volatile long lastFallbackHeadMs=-1;
 /** للتست بس: بيخلّي طلب الفريم المضبوط يفشل عن قصد، عشان فرع «رجوع للـkeyframe»
  *  يتحقق في رن أخضر بدل ما يفضل مكتوب ومش متجرّب. */
 public static volatile boolean forceSyncFallback=false;
 private void seekPreviewThrottled(long ms){
  long now=android.os.SystemClock.uptimeMillis();
  if(now-lastSeekAt>=140){lastSeekAt=now;video.seekTo((int)ms);return;}
  pendingSeekMs=ms;
  if(seekPosted)return;
  seekPosted=true;
  handler.postDelayed(()->{seekPosted=false;long m=pendingSeekMs;pendingSeekMs=-1;if(m>=0&&!previewing){lastSeekAt=android.os.SystemClock.uptimeMillis();video.seekTo((int)m);}},Math.max(16,140-(now-lastSeekAt)));
 }
 private void showFrameThrottled(long ms){
  long now=android.os.SystemClock.uptimeMillis();
  if(now-lastThumbAt>=140){lastThumbAt=now;showFrame(ms);return;}
  pendingThumbMs=ms;
  if(thumbPosted)return;
  thumbPosted=true;
  handler.postDelayed(()->{thumbPosted=false;long m=pendingThumbMs;pendingThumbMs=-1;if(m>=0&&!previewing){lastThumbAt=android.os.SystemClock.uptimeMillis();showFrame(m);}},Math.max(16,140-(now-lastThumbAt)));
 }
 /** Applies the current brightness/contrast/saturation to the preview frame immediately. */
 private void applyPreviewColor(){
  if(thumb==null)return;
  if(ColorAdjust.isNeutral(adjB,adjC,adjS)){thumb.clearColorFilter();return;}
  float[] m=ColorAdjust.matrix(adjB,adjC,adjS);
  float[] cm=new float[20];
  for(int row=0;row<4;row++){
   for(int col=0;col<4;col++) cm[row*5+col]=m[col*4+row];
   cm[row*5+4]=0f;
  }
  cm[4]=m[12]*255f;cm[9]=m[13]*255f;cm[14]=m[14]*255f;cm[19]=0f;
  thumb.setColorFilter(new android.graphics.ColorMatrixColorFilter(new android.graphics.ColorMatrix(cm)));
 }
 /** The mask over a still frame, through {@link MaskOverlay} itself: the hole, the feather and the size are
  *  the export's, not a second copy of them. */
 private android.graphics.Bitmap maskOnStill(android.graphics.Bitmap src){
  int kind=maskSpin==null?0:maskSpin.getSelectedItemPosition();
  if(kind<=0)return src;
  try{
   MaskOverlay ov=new MaskOverlay(kind,featherPct,maskScaleNow());
   ov.configure(new androidx.media3.common.util.Size(src.getWidth(),src.getHeight()));
   android.graphics.Bitmap m=ov.getBitmap(0);
   if(m==null)return src;
   android.graphics.Bitmap out=src.copy(android.graphics.Bitmap.Config.ARGB_8888,true);
   android.graphics.Canvas c=new android.graphics.Canvas(out);
   if(m.getWidth()!=src.getWidth()||m.getHeight()!=src.getHeight())
    c.drawBitmap(android.graphics.Bitmap.createScaledBitmap(m,src.getWidth(),src.getHeight(),true),0,0,null);
   else c.drawBitmap(m,0,0,null);
   return out;
  }catch(Throwable t){return src;}
 }
 /** The still frame on the export's canvas: the rotation, the aspect the person picked and the fit, so the
  *  picture on screen is the picture the file gets (G3). The export does it with media3's
  *  ScaleAndRotateTransformation and then Presentation.createForAspectRatio: the docs say the rotation keeps
  *  every pixel and changes the frame's width and height, and the aspect layout crops the frame or adds black
  *  bars, while the quality step only changes resolution. So the shape here is rotation, then aspect, then
  *  fit, which is FrameFit's arithmetic and is measured on the host.
  *  The canvas keeps the frame's own pixels where it can, so the preview is not an upscaled blur: a 1280x720
  *  frame cropped to 9:16 comes out 405x720, one source pixel per canvas pixel. */
 private android.graphics.Bitmap fitToCanvas(android.graphics.Bitmap src){
  if(src==null)return null;
  int deg=Math.max(0,Math.min(3,rotSpin==null?0:rotSpin.getSelectedItemPosition()))*90;
  float[] ratios={0,9f/16f,1f,16f/9f};
  float aspect=ratios[Math.max(0,Math.min(3,ratioSpin==null?0:ratioSpin.getSelectedItemPosition()))];
  boolean crop=fitPos!=1; // the export's fit mode: 1 is LAYOUT_SCALE_TO_FIT, anything else crops
  int[] r=FrameFit.rotated(src.getWidth(),src.getHeight(),deg);
  int[] c=FrameFit.canvasForFrame(src.getWidth(),src.getHeight(),deg,aspect);
  if(c[1]>1080){c=FrameFit.canvas(r[0],r[1],aspect,1080);}
  if(c[0]<=0||c[1]<=0)return src;
  float[] p=FrameFit.placement(r[0],r[1],c[0],c[1],crop);
  try{
   android.graphics.Bitmap out=android.graphics.Bitmap.createBitmap(c[0],c[1],android.graphics.Bitmap.Config.ARGB_8888);
   android.graphics.Canvas cv=new android.graphics.Canvas(out);
   cv.drawColor(Color.BLACK);
   android.graphics.Matrix m=new android.graphics.Matrix();
   m.postRotate(deg);
   if(deg==90)m.postTranslate(r[0],0);else if(deg==180)m.postTranslate(r[0],r[1]);else if(deg==270)m.postTranslate(0,r[1]);
   float sx=p[6]/p[2],sy=p[7]/p[3];
   m.postScale(sx,sy);
   m.postTranslate(p[4]-p[0]*sx,p[5]-p[1]*sy);
   cv.drawBitmap(src,m,new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG));
   return out;
  }catch(Throwable t){return src;}
 }
 /** The still during a drag: the nearest keyframe, because decoding an exact frame on every move is what makes
  *  scrubbing stutter. The exact frame is fetched once, when the finger lifts. */
 /** The last scrub the bar reported and the last exact frame asked for. The device test reads these directly:
  *  same process, no main-thread round trip, no log parsing. */
 static volatile long lastScrubMs=-1,lastExactMs=-1;
 private void showFrame(long ms){showFrame(ms,false);}
 /** جدول أوقات الـkeyframes للفيديو الحالي. بيتحسب مرة على ثريد لوحده وقت أول طلب،
  *  فمسار الرسم ما بيفتحش ملف تاني وهو بيرسم — ده اللي علّق الإمولاتور 600 ثانية. */
 private volatile Uri keyTableUri; private volatile long[] keyTable=null; private volatile boolean keyTableBusy=false;
 private void buildKeyTable(final Uri u){
  if(u==null||u.equals(keyTableUri)||keyTableBusy)return;
  keyTableBusy=true;
  /* ⛔دايمون: ثريد جدول الـkeyframes بيشتغل في الخلفية، ولازم مايمنعش خروج العملية.
     الرن اللي علّق 600 ثانية كان السبب إن ثريد مش دايمون فضل حي بعد ما التست خلص. */
  Thread th=new Thread(()->{
   long[] t=null;android.media.MediaExtractor ex=new android.media.MediaExtractor();
   try{ex.setDataSource(MainActivity.this,u,(java.util.Map<String,String>)null);int ti=-1;
    for(int i=0;i<ex.getTrackCount();i++){String m=ex.getTrackFormat(i).getString(android.media.MediaFormat.KEY_MIME);if(m!=null&&m.startsWith("video/")){ti=i;break;}}
    if(ti>=0){ex.selectTrack(ti);java.util.ArrayList<Long> l=new java.util.ArrayList<>();
     while(true){long ts=ex.getSampleTime();if(ts<0)break;if((ex.getSampleFlags()&android.media.MediaExtractor.SAMPLE_FLAG_SYNC)!=0)l.add(ts/1000);if(!ex.advance())break;}
     if(!l.isEmpty()){t=new long[l.size()];for(int i=0;i<t.length;i++)t[i]=l.get(i);}}
   }catch(Exception ignored){}finally{try{ex.release();}catch(Exception ignored){}}
   if(u.equals(keyTableUri)||keyTableUri==null){keyTableUri=u;keyTable=t;}
   keyTableBusy=false;
  });
  th.setDaemon(true);
  th.start();
 }
 /** وقت أقرب keyframe قبل ms من الجدول المحسوب. لو الجدول لسه مش جاهز بنرجّع -1 وبنكمّل الحساب
  *  في الخلفية — مش بنستنى على ثريد الرسم. */
 private long syncTimeFor(Uri u,long ms){
  long[] t=keyTable;
  if(t==null||!u.equals(keyTableUri)){buildKeyTable(u);return -1;}
  int lo=0,hi=t.length-1,ans=-1;
  while(lo<=hi){int mid=(lo+hi)/2;if(t[mid]<=ms){ans=mid;lo=mid+1;}else hi=mid-1;}
  return ans<0?-1:t[ans];
 }
 /** للاختبارات: عمود المحرر نفسه — القياس على الشاشة كلها بيلاقي زرار بنفس الاسم في شاشة البيت. */
 android.view.ViewGroup editorView(){ return editor; }
 /** للاختبارات: شريط الأدوات السفلي نفسه — هو اللي لازم يبان كامل على الشاشة. */
 android.view.ViewGroup toolBarView(){ return toolBarWrap; }
 private void showFrame(long ms,final boolean exact){android.util.Log.i("MOOCUTMEASURE","PREVIEW frame at "+ms+" ms exact="+exact);if(exact){lastExactMs=ms;lastExactUsed="";lastExactSyncMs=-1;buildKeyTable(source);}final Uri u=source;if(u==null)return;final boolean keyOn=chromaOnNow();final float[] keyCol=chromaKeyNow();final float keyTol=chromaToleranceNow();final long seq=frameSeq.incrementAndGet();frameExec.execute(()->{if(seq!=frameSeq.get())return;android.graphics.Bitmap b=null;try{if(frameRet==null||!u.equals(frameRetUri)){if(frameRet!=null)try{frameRet.release();}catch(Exception ignored){}frameRet=new MediaMetadataRetriever();frameRetUri=u;frameRet.setDataSource(this,u);}String used=FramePick.NONE;if(exact&&!forceSyncFallback&&android.os.Build.VERSION.SDK_INT>=27){try{b=frameRet.getScaledFrameAtTime(Math.max(0,ms)*1000,MediaMetadataRetriever.OPTION_CLOSEST,640,360);if(b!=null)used=FramePick.label(1,exact,forceSyncFallback);}catch(Exception ig){}}if(b==null&&!forceSyncFallback){try{b=frameRet.getFrameAtTime(Math.max(0,ms)*1000,exact?MediaMetadataRetriever.OPTION_CLOSEST:MediaMetadataRetriever.OPTION_CLOSEST_SYNC);if(b!=null)used=FramePick.label(2,exact,forceSyncFallback);}catch(Exception ig2){}}if(b==null&&exact){try{b=frameRet.getFrameAtTime(Math.max(0,ms)*1000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);if(b!=null)used=FramePick.label(3,exact,forceSyncFallback);}catch(Exception ig3){}}if(b==null){try{b=frameRet.getFrameAtTime(Math.max(0,ms)*1000,MediaMetadataRetriever.OPTION_CLOSEST);if(b!=null)used=FramePick.CLOSEST_FALLBACK;}catch(Exception ig4){}}if(b==null){b=frameRet.getFrameAtTime();if(b!=null)used=FramePick.DEFAULT;}if(exact)lastExactUsed=used;if(exact&&FramePick.SYNC_FALLBACK.equals(used)){try{if(frameRet!=null)frameRet.release();}catch(Exception ignored){}frameRet=null;frameRetUri=null;final long sm=syncTimeFor(u,ms);if(sm>=0)runOnUiThread(()->{lastExactSyncMs=sm;lastHeadMs=sm;lastFallbackHeadMs=sm;bar.setPlayhead(sm);timecode.setText(clockLine(sm));});}android.util.Log.i("MOOCUTMEASURE","PREVIEW decoded at "+ms+" ms exact="+exact+" used="+used+" null="+(b==null));if(b!=null&&b.getWidth()>1280){b=android.graphics.Bitmap.createScaledBitmap(b,1280,Math.max(1,b.getHeight()*1280/b.getWidth()),true);}if(b!=null&&keyOn)b=ChromaKeyCpu.apply(b,keyCol,keyTol);
    // The mask is drawn by the same renderer the export uses, at the still frame's own size: a preview that
    // is built by a second implementation of the shape is a preview that can disagree with the file.
    if(b!=null)b=fitToCanvas(b);
    if(b!=null)b=maskOnStill(b);}catch(Exception e){frameRet=null;frameRetUri=null;}final android.graphics.Bitmap f=b;if(f==null&&seq==frameSeq.get()){runOnUiThread(()->{if(!isDestroyed()&&source==u&&!previewing)status.setText("مش قادر أجيب صورة من الفيديو ده على الموبايل. التايم لاين والقص ممكن ما يظهروش صح.");});}if(f==null||seq!=frameSeq.get())return;runOnUiThread(()->{if(!isDestroyed()&&source==u){previewFrame=f;thumb.setImageBitmap(f);applyPreviewColor();refreshCaptionPreview();refreshTitlePreview();refreshFilterCardFrames();}});});}
 void showEditorForTest(int i){android.graphics.Bitmap[] tb=new android.graphics.Bitmap[10];for(int k=0;k<10;k++){tb[k]=android.graphics.Bitmap.createBitmap(60,120,android.graphics.Bitmap.Config.ARGB_8888);tb[k].eraseColor(Color.rgb(40+k*18,90,160-k*10));}enterEditor();duration=32000;{float[] wv=new float[1600];for(int q=0;q<wv.length;q++)wv[q]=(float)(-52+46*Math.abs(Math.sin(q/9.0))*(0.35+0.65*Math.abs(Math.sin(q/57.0))));bar.setWave(wv,32000);lanes.clear();lanes.add(new VideoLanes.Lane("content://test/overlay",2500,6000,0));bar.setLanes(lanes,duration);}bar.setDuration(32000);bar.setRange(4000,24000);bar.setThumbs(tb);bar.setAudio("music.m4a",12000);bar.setPlayhead(8000);start.setText("4");end.setText("24");timecode.setText(clock(8000)+" / "+clock(32000));status.setText("اسحب المقبضين على الشريط لتحديد الجزء.");holes.clear();holes.add(new long[]{11000,14000});updateHoleUi();titleText.setText("");setReady(true);showPanel(i);}
 private final java.util.ArrayDeque<String[]> undoSt=new java.util.ArrayDeque<>(),redoSt=new java.util.ArrayDeque<>(); private String[] committed=new String[]{"0","0"}; private Button undoBtn,redoBtn;
 void resetHistory(){undoSt.clear();redoSt.clear();committed=new String[]{start.getText().toString(),end.getText().toString()};updateHistoryButtons();}
 void commitTrim(){String[] now=new String[]{start.getText().toString(),end.getText().toString()};if(now[0].equals(committed[0])&&now[1].equals(committed[1]))return;undoSt.push(committed);if(undoSt.size()>50)undoSt.removeLast();redoSt.clear();committed=now;updateHistoryButtons();}
 Spinner capPreset,tplPick; Runnable tplApply; TextView[] tplChips=new TextView[8],filterChips=new TextView[16];
 android.graphics.Bitmap previewFrame; java.util.ArrayList<View> filterCards=new java.util.ArrayList<>(); java.util.ArrayList<ImageView> filterCardIms=new java.util.ArrayList<>(); CaptionPreview capView,titleView;
 /* The title's animation, three lists of keys read at the same moments: place, size and opacity. Empty
    means no animation, and the title draws as it always did. */
 TextView keyLabel;
 final java.util.List<Keyframes.Key> titleKeys=new java.util.ArrayList<>(),titleScaleKeys=new java.util.ArrayList<>(),titleAlphaKeys=new java.util.ArrayList<>();
 final java.util.List<Keyframes.Key> maskFeatherKeys=new java.util.ArrayList<>(),maskScaleKeys=new java.util.ArrayList<>(); final java.util.List<Keyframes.Key> chromaTolKeys=new java.util.ArrayList<>(); final java.util.HashMap<String,Typeface> faces=new java.util.HashMap<>();
 static final Object[][] FILTERS={{"بدون",1f,1f,1f,0f,0f,0f,0,0},{"أبيض وأسود",1f,1f,1f,0f,0f,0f,1,0},{"دافئ",1.1f,1f,0.88f,0f,0f,0f,0,0},{"بارد",0.9f,1f,1.12f,0f,0f,0f,0,0},{"زاهي",1f,1f,1f,45f,0.1f,0f,0,0},{"ريترو",1.08f,1f,0.85f,-30f,-0.05f,0f,0,0},{"سينمائي",1.05f,1f,0.95f,-10f,0.25f,0f,0,0},{"مشرق",1f,1f,1f,10f,0f,0.12f,0,0},{"درامي",1f,1f,1f,-15f,0.35f,-0.08f,0,0},{"معكوس",1f,1f,1f,0f,0f,0f,0,1}};
 /** Cover art index per template, so the picture matches the template name. */
 static final int[] TEMPLATE_COVER={1,2,6,5,4,3};
 static final Object[][] TEMPLATES={{"ريلز",4,4,1},{"سينما",6,2,0},{"ستوري هادئ",2,6,1},{"ريترو",5,10,2},{"نظيف",0,0,0},{"نيون ليلي",8,5,1}}; // name, filter index, caption preset index, aspect index
 Typeface faceFor(String file){Typeface t=faces.get(file);if(t==null){try{t=Typeface.createFromAsset(getAssets(),"fonts/"+file);}catch(Exception e){t=Typeface.DEFAULT;}faces.put(file,t);}return t;}
 void applyTemplate(int n){filter.setSelection((Integer)TEMPLATES[n][1]);capPreset.setSelection((Integer)TEMPLATES[n][2]);ratioSpin.setSelection((Integer)TEMPLATES[n][3]);
  /* A template sets the frame through the spinner, and setSelection does not always deliver onItemSelected:
     without this the template changed the ratio everywhere except on the screen. */
  applyFrameShape();
  /* The filter goes through the same setSelection, so the template's colour has to be put on the preview too:
     the panel says the filter shows in the preview, and a line that promises it must be true. */
  applyFilterPreview();updateFilterCardSelection();
  status.setText("اتطبّق قالب «"+TEMPLATES[n][0]+"»: فلتر "+FILTERS[(Integer)TEMPLATES[n][1]][0]+"، نمط كابشن "+CaptionStyles.ALL[(Integer)TEMPLATES[n][2]].name+"، وأبعاد جديدة. الفلتر والكادر بيبانوا في المعاينة، والباقي في الملف المُصدَّر.");}
 /** Applies the preview colour matrix to the live video and to the still frame shown on top of it. */
 private void setPreviewMatrix(float[] a){if(video!=null)video.setColorMatrix(a);if(thumb!=null){if(a==null)thumb.clearColorFilter();else thumb.setColorFilter(new android.graphics.ColorMatrixColorFilter(a));}}
 /** Colour matrix for one filter preset; the preview thumbnails and the live frame share it. */
 android.graphics.ColorMatrix matrixForFilter(int f){
  android.graphics.ColorMatrix m=new android.graphics.ColorMatrix();
  if(f<=0)return m;
  Object[] o=FILTERS[f];
  if((Integer)o[8]==1)m.set(new float[]{-1,0,0,0,255,0,-1,0,0,255,0,0,-1,0,255,0,0,0,1,0});
  else{m.setSaturation((Integer)o[7]==1?0f:Math.max(0f,1f+(Float)o[4]/100f));android.graphics.ColorMatrix g=new android.graphics.ColorMatrix(new float[]{(Float)o[1],0,0,0,0,0,(Float)o[2],0,0,0,0,0,(Float)o[3],0,0,0,0,0,1,0});m.postConcat(g);float c=1f+(Float)o[5],b=(Float)o[6]*255f,tr=127.5f*(1f-c)+b;m.postConcat(new android.graphics.ColorMatrix(new float[]{c,0,0,0,tr,0,c,0,0,tr,0,0,c,0,tr,0,0,0,1,0}));}
  return m;}
 void applyFilterPreview(){if(video==null||filter==null)return;int f=filter.getSelectedItemPosition();float opa=Math.max(0,Math.min(100,opacityPct))/100f;
  if(f<=0&&opa>=1f){setPreviewMatrix(null);return;}
  android.graphics.ColorMatrix m=matrixForFilter(f);
  if(opa<1f){android.graphics.ColorMatrix sc=new android.graphics.ColorMatrix();sc.setScale(opa,opa,opa,1f);m.postConcat(sc);}
  setPreviewMatrix(m.getArray());}
 void refreshCaptionPreview(){if(capView==null||capPreset==null||fontPicker==null)return;CaptionStyles.Preset ps=CaptionStyles.ALL[Math.max(0,capPreset.getSelectedItemPosition())];int f=fontPicker.getSelectedItemPosition();Typeface tf=faceFor(f>0?fontFiles[f-1]:ps.font);String txt=null;int wi=-1;
  if(!cues.isEmpty()){long rel=lastHeadMs;for(CaptionOverlay.Cue c:cues)if(rel>=c.startMs&&rel<c.endMs){txt=c.text;if(ps.hi!=0)wi=CaptionStyles.activeWord(c.text,rel,c.startMs,c.endMs);break;}}
  if(txt==null&&panels!=null&&panels[1].getVisibility()==View.VISIBLE)txt=cues.isEmpty()?"هذا مثال لشكل الكابشن":null;
  capView.set(txt,wi,video.videoW(),video.videoH(),ps,tf);}
 /** The heading over the video at the playhead, drawn with the export's own renderer and style.
  *  With no keys it is the plain title; once a key exists the values come from the keys at this moment,
  *  so what the person sees while dragging the playhead is what the export will draw there. */
 void refreshTitlePreview(){
  if(titleView==null||titleText==null||titleSize==null||titleColor==null||titlePosition==null||titleBackground==null)return;
  String txt=titleText.getText().toString().trim();
  TrimRange tr=null;
  try{if(!txt.isEmpty())tr=TrimRange.parse(titleStart.getText().toString(),titleEnd.getText().toString().trim().isEmpty()?seconds(Math.max(0,compositionMs>0?compositionMs:(bar==null?0:bar.endMs()-bar.startMs()))):titleEnd.getText().toString(),Math.max(0,bar==null?0:bar.endMs()-bar.startMs()));}catch(Exception ignored){}
  if(txt.isEmpty()||tr==null||lastHeadMs<tr.startMs||lastHeadMs>=tr.endMs){titleView.setTransformed("",0,0,titlePreset(),android.graphics.Typeface.DEFAULT,0f,1f,0f);return;}
  android.graphics.Typeface tf=android.graphics.Typeface.DEFAULT;int f=fontPicker==null?0:fontPicker.getSelectedItemPosition();if(f>0)tf=faceFor(fontFiles[f-1]);
  float place=titlePlaceNow(),size=titleSizeNow(),alpha=1f;
  long rel=lastHeadMs-tr.startMs;
  if(!titleKeys.isEmpty()){
   /* With keys the place, the size and the opacity come from the keys, so the panel's own values are
      only the starting point of the next key. */
   place=Keyframes.valueAt(titleKeys,rel,Keyframes.Ease.IN_OUT);
   size=Keyframes.valueAt(titleScaleKeys,rel,Keyframes.Ease.IN_OUT);
   alpha=Keyframes.valueAt(titleAlphaKeys,rel,Keyframes.Ease.IN_OUT);
  }
  titleView.setTransformed(txt,video.videoW(),video.videoH(),titlePreset(place,size),tf,0f,1f,alpha);
 }
 /** The place and the size on screen right now, as the keys store them: the place as a fraction of the
  *  frame's height from its middle, the size as the multiplier the export uses. */
 private float titlePlaceNow(){float[] places={0.76f,0f,-0.76f};return places[Math.max(0,Math.min(2,titlePosition.getSelectedItemPosition()))];}
 private float titleSizeNow(){float[] sizes={0.8f,1.2f,1.7f};return sizes[Math.max(0,Math.min(2,titleSize.getSelectedItemPosition()))];}
 /** A key at the playhead holding what the panel shows now. Outside the title's range there is nothing to
  *  animate, so the button says so instead of storing a key that would never be read. */
 void addTitleKey(){
  TrimRange tr=titleRangeNow();
  if(tr==null||lastHeadMs<tr.startMs||lastHeadMs>tr.endMs){status.setText("حطّ رأس التشغيل جوّه مدة العنوان الأول.");return;}
  long rel=lastHeadMs-tr.startMs;
  Keyframes.add(titleKeys,rel,titlePlaceNow());
  Keyframes.add(titleScaleKeys,rel,titleSizeNow());
  Keyframes.add(titleAlphaKeys,rel,1f);
  updateKeyLabel();refreshTitlePreview();
  status.setText("مفتاح عند "+exportElapsedText(rel)+" — المجموع "+arabicNumber(titleKeys.size())+".");
  if(!exporting&&!saving)discardOutput();
 }
 /** Removes the key on the playhead, if there is one there. */
 void removeTitleKey(){
  TrimRange tr=titleRangeNow();
  if(tr==null){status.setText("مفيش عنوان.");return;}
  long rel=lastHeadMs-tr.startMs;
  if(Keyframes.isEmpty(titleKeys)||Keyframes.indexOf(titleKeys,rel)<0){status.setText("مفيش مفتاح عند اللحظة دي.");return;}
  Keyframes.remove(titleKeys,rel);Keyframes.remove(titleScaleKeys,rel);Keyframes.remove(titleAlphaKeys,rel);
  updateKeyLabel();refreshTitlePreview();
  status.setText("اتشال المفتاح — فاضل "+arabicNumber(titleKeys.size())+".");
  if(!exporting&&!saving)discardOutput();
 }
 /** Device-test hooks: the title's place and size are spinners, and their items are not views in the
  *  tree, so a test picks them the way the panel does. */
 /** Device-test hooks: the preview's still frame is what the person sees, so the test asks for it the way
  *  the app produces it and reads the bitmap that is actually on screen. */
 void showStillForTest(long ms){showFrame(ms);}
 android.graphics.Bitmap previewBitmapForTest(){if(thumb==null)return null;android.graphics.drawable.Drawable d=thumb.getDrawable();if(d instanceof android.graphics.drawable.BitmapDrawable)return ((android.graphics.drawable.BitmapDrawable)d).getBitmap();return null;}
 /** Device-test hooks: the background-removal and audio controls are private views, so the test sets them
  *  here and reads back exactly what the export reads. */
 void setBackgroundForTest(boolean on,int colorPos,int tol){if(bgSwitch!=null)bgSwitch.setChecked(on);if(bgColorSpin!=null)bgColorSpin.setSelection(colorPos);if(bgTolBar!=null)bgTolBar.setProgress(tol);if(bgTolLabel!=null)bgTolLabel.setText("قوة الإزالة: "+tol+"٪");}
 String backgroundForTest(){return (bgSwitch!=null&&bgSwitch.isChecked())+","+(bgColorSpin==null?0:bgColorSpin.getSelectedItemPosition())+","+(bgTolBar==null?0:bgTolBar.getProgress())+","+(bgPerson!=null&&bgPerson.isChecked());}
 void setAudioChoiceForTest(int volPos,int fadePos){if(musicVol!=null)musicVol.setSelection(volPos);if(fadeSpin!=null)fadeSpin.setSelection(fadePos);}
 String audioChoiceForTest(){return (musicVol==null?-1:musicVol.getSelectedItemPosition())+","+(fadeSpin==null?-1:fadeSpin.getSelectedItemPosition());}
 /** Device-test hook: the title's text and range are private views, so the test types them here. */
 void setTitleForTest(String text,String start,String end){titleText.setText(text);titleStart.setText(start);titleEnd.setText(end);}
 void setTitlePlaceForTest(int i){if(titlePosition!=null)titlePosition.setSelection(i);}
 void setTitleSizeForTest(int i){if(titleSize!=null)titleSize.setSelection(i);}
 void updateKeyLabel(){if(keyLabel!=null)keyLabel.setText("مفاتيح: "+arabicNumber(titleKeys.size()));}
 /** The title's range as the two fields describe it, or null when there is no title text. */
 TrimRange titleRangeNow(){
  if(titleText==null||titleStart==null||titleEnd==null)return null;
  String txt=titleText.getText().toString().trim();
  if(txt.isEmpty())return null;
  long span=Math.max(0,bar==null?0:bar.endMs()-bar.startMs());
  try{return TrimRange.parse(titleStart.getText().toString(),titleEnd.getText().toString().trim().isEmpty()?seconds(span):titleEnd.getText().toString(),span);}
  catch(Exception e){return null;}
 }
 private String exportElapsedText(long ms){return (ms/60000)+":"+String.format(java.util.Locale.US,"%02d",(ms/1000)%60);}
 /** The title's own style as a caption preset, so the preview and the export read one set of numbers. */
 CaptionStyles.Preset titlePreset(){return titlePreset(titlePlaceNow(),titleSizeNow());}
 CaptionStyles.Preset titlePreset(float place,float size){
  int[] colors={Color.WHITE,0xffffeb3b,0xff67e8f9};
  int c=colors[Math.max(0,Math.min(2,titleColor.getSelectedItemPosition()))];
  int bg=titleBackground.isChecked()?0x99000000:0;
  return new CaptionStyles.Preset("عنوان","",c,Color.WHITE,0f,bg,0,size,place,0);
 }
 /** The plain chip strip a spinner builds is hidden where a picture row replaces it. */
 private void hideChipStrip(TextView[] chips){if(chips==null||chips.length==0||chips[0]==null)return;android.view.ViewParent p=chips[0].getParent();if(p instanceof View)((View)p).setVisibility(View.GONE);}
 /** Template cards inside the filter panel, same picture cards as the home screen. */
 private void buildTemplateCoverRow(LinearLayout box){
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setPadding(0,dp(4),0,dp(8));
  final int cw=dp(104),chh=dp(138);
  for(int n=0;n<TEMPLATES.length;n++){final int tn=n;
   LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(cw,chh);cp.setMargins(dp(4),0,dp(4),0);
   row.addView(coverCard((String)TEMPLATES[tn][0],FILTERS[(Integer)TEMPLATES[tn][1]][0].toString(),TEMPLATE_COVER[tn]-1,cw,chh,"panel-template",()->{applyTemplate(tn);tplPick.setSelection(tn);}),cp);}
  hs.addView(row);box.addView(hs,new LinearLayout.LayoutParams(-1,-2));}
 /** One card per colour filter, each showing the current frame through that filter, like CapCut. */
 private void buildFilterPreviewRow(LinearLayout box){
  filterCards.clear();filterCardIms.clear();
  int avail=getResources().getDisplayMetrics().widthPixels-dp(28)-dp(16);
  final int cw=Math.max(dp(60),avail/4),chh=cw*4/3;
  LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);grid.setPadding(0,dp(4),0,dp(8));
  for(int i=0;i<FILTERS.length;i+=4){
   LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);
   for(int k=0;k<4&&i+k<FILTERS.length;k++){final int fi=i+k;
    FrameLayout card=new FrameLayout(this);card.setTag("filter-card-"+fi);
    android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(12));g.setColor(0xff1B2028);card.setBackground(g);card.setClipToOutline(true);
    ImageView iv=new ImageView(this);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    android.graphics.Bitmap base=previewFrame!=null?previewFrame:placeholderFrame();
    iv.setImageBitmap(base);iv.setColorFilter(new android.graphics.ColorMatrixColorFilter(matrixForFilter(fi)));
    card.addView(iv,new FrameLayout.LayoutParams(-1,-1));filterCardIms.add(iv);
    View scrim=new View(this);scrim.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,new int[]{0xD9000000,0x22000000}));card.addView(scrim,new FrameLayout.LayoutParams(-1,-1));
    TextView nm=text((String)FILTERS[fi][0],10,Color.WHITE);nm.setGravity(Gravity.CENTER);nm.setShadowLayer(dp(2),0,dp(1),0xCC000000);card.addView(nm,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
    card.setOnClickListener(v->{filter.setSelection(fi);applyFilterPreview();updateFilterCardSelection();if(!exporting&&!saving)discardOutput();status.setText("الفلتر: "+FILTERS[fi][0]+". المعاينة تقريبية والتصدير أدق.");});
    filterCards.add(card);
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(cw,chh);cp.setMargins(dp(2),dp(2),dp(2),dp(2));line.addView(card,cp);}
   grid.addView(line);}
  box.addView(grid,new LinearLayout.LayoutParams(-1,-2));updateFilterCardSelection();}
 /** A neutral frame for the filter cards before a video is picked. */
 private android.graphics.Bitmap placeholderFrame(){android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(96,128,android.graphics.Bitmap.Config.ARGB_8888);android.graphics.Canvas c=new android.graphics.Canvas(b);android.graphics.Paint p=new android.graphics.Paint();p.setShader(new android.graphics.LinearGradient(0,0,96,128,new int[]{0xff2A3A4A,0xff7C8CA0,0xffD7E3EE},null,android.graphics.Shader.TileMode.CLAMP));c.drawRect(0,0,96,128,p);return b;}
 /** Cyan outline on the chosen filter card. */
 void refreshFilterCardFrames(){if(previewFrame==null||filterCardIms.isEmpty())return;for(int i=0;i<filterCardIms.size();i++){ImageView iv=filterCardIms.get(i);iv.setImageBitmap(previewFrame);iv.setColorFilter(new android.graphics.ColorMatrixColorFilter(matrixForFilter(i)));}}
 void updateFilterCardSelection(){
  int sel=filter==null?0:filter.getSelectedItemPosition();
  for(int i=0;i<filterCards.size();i++){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(12));g.setColor(i==sel?0xff0E7490:0xff1B2028);if(i==sel)g.setStroke(dp(2),0xff00D8F0);filterCards.get(i).setBackground(g);}}
 private Spinner pickRow(LinearLayout box,String[] labels,Typeface[] faces,int[] colors,Runnable hook){final TextView[] chips=new TextView[labels.length];
  final Spinner sp=new Spinner(this){@Override public void setSelection(int pos){super.setSelection(pos);for(int k=0;k<chips.length;k++)if(chips[k]!=null){chips[k].setBackground(roundBg(k==pos?0xff0e7490:0xff334155));}hook.run();}};
  sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);hs.addView(row);
  for(int k=0;k<labels.length;k++){final int kk=k;TextView c=new TextView(this);c.setText(labels[k]);c.setTextSize(15);c.setGravity(Gravity.CENTER);c.setSingleLine(true);c.setPadding(dp(14),0,dp(14),0);c.setTextColor(colors!=null?colors[k]:Color.WHITE);if(faces!=null&&faces[k]!=null)c.setTypeface(faces[k]);c.setBackground(roundBg(k==0?0xff0e7490:0xff334155));chips[k]=c;c.setOnClickListener(v->sp.setSelection(kk));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(44));lp.setMargins(dp(3),dp(4),dp(3),dp(6));row.addView(c,lp);}
  if(box==panels[3]&&tplPick==null&&labels.length==TEMPLATES.length)System.arraycopy(chips,0,tplChips,0,chips.length);
  if(box==panels[3]&&filterChips!=null&&labels.length==FILTERS.length&&labels[0].equals(FILTERS[0][0]))System.arraycopy(chips,0,filterChips,0,chips.length);
  box.addView(hs);return sp;}
 private android.graphics.drawable.Drawable roundBg(int color){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setColor(color);g.setCornerRadius(dp(10));return g;}
 java.util.List<VideoLanes.Lane> currentLanes(){return lanes;}
 /** The strip draws the same list the export reads, so a move on screen is a move in the file. */
 private void syncLanes(){if(bar!=null)bar.setLanes(lanes,duration);}
 Spinner fadeSpin; TextView overlayInfo; Uri music; private android.media.MediaPlayer previewMusic; String musicName=""; final java.util.ArrayList<VideoLanes.Lane> lanes=new java.util.ArrayList<>(); int laneSel=0; long musicStartMs=0; Spinner musicVol; TextView musicInfo;
 final java.util.ArrayList<Long> order=new java.util.ArrayList<>(); int curClip=-1; TextView clipInfo;
 // ---- the project is a list of clips; each clip is a range of its own file ----
 final java.util.ArrayList<Clips.Clip> clips=new java.util.ArrayList<>(); int clipSel=0;
 LinearLayout clipsBox; TextView clipsTotal; int playClipIdx=-1; Spinner clipVolSpin; boolean syncingClipVol;
 /** Clips in play order: range minus holes, cut at splits, then moved per the user's order list. */
 java.util.List<long[]> clipList(){TrimRange r;try{r=TrimRange.parse(start.getText().toString(),end.getText().toString(),duration);}catch(Exception e){return new java.util.ArrayList<>();}
  java.util.List<long[]> base=new java.util.ArrayList<>();for(long[] sg:Segments.keep(r.startMs,r.endMs,holes)){long a=sg[0];for(long sp:splits)if(sp>a+99&&sp<sg[1]-99){base.add(new long[]{a,sp});a=sp;}base.add(new long[]{a,sg[1]});}
  java.util.List<long[]> out=new java.util.ArrayList<>();for(Long o:order)for(long[] c:base)if(c[0]==o&&!out.contains(c)){out.add(c);break;}for(long[] c:base)if(!out.contains(c))out.add(c);return out;}
 boolean reordered(){java.util.List<long[]> l=clipList();for(int i=1;i<l.size();i++)if(l.get(i)[0]<l.get(i-1)[0])return true;return false;}
 int clipIndexAt(java.util.List<long[]> l,long pos){for(int i=0;i<l.size();i++)if(pos>=l.get(i)[0]&&pos<l.get(i)[1])return i;return -1;}
 void moveClip(int dir){java.util.List<long[]> l=clipList();int i=clipIndexAt(l,lastHeadMs);if(i<0){status.setText("حرّك المؤشر على الجزء اللي عايز تنقله.");return;}int j=i+dir;if(j<0||j>=l.size()){status.setText(dir<0?"الجزء ده أول جزء بالفعل.":"الجزء ده آخر جزء بالفعل.");return;}java.util.Collections.swap(l,i,j);order.clear();for(long[] c:l)order.add(c[0]);saveSelClip();discardOutput();updateClipInfo();status.setText("اتنقل الجزء لمكان "+(j+1)+" من "+l.size()+". المعاينة والتصدير بالترتيب الجديد.");}
 void updateClipInfo(){if(clipInfo==null)return;java.util.List<long[]> l=clipList();String pre=clips.size()>1?("المقطع "+(clipSel+1)+" من "+clips.size()+" • "):"";if(l.size()<2){clipInfo.setText(pre);return;}StringBuilder b=new StringBuilder(pre+"ترتيب الأجزاء: ");for(int i=0;i<l.size();i++){if(i>0)b.append("  ←  ");b.append(clock(l.get(i)[0]));}clipInfo.setText(b.toString());}
 // ================= clips: a project is a list of clips, not one joined file =================
 Clips.Clip selClip(){return clipSel>=0&&clipSel<clips.size()?clips.get(clipSel):null;}
 /** Labels for the per-clip volume control. */
 static final String[] CLIP_VOLS={"كتم","50٪","100٪","150٪"};
 /** What the preview player can really play: mute and half are honest, 150٪ is export-only. */
 static float previewVol(int idx){return idx<=0?0f:(idx==1?0.5f:1f);}
 /** Points the per-clip volume control at the open clip without firing its listener. */
 void syncClipVol(){if(clipVolSpin==null)return;Clips.Clip c=selClip();syncingClipVol=true;clipVolSpin.setSelection(c==null?2:Math.max(0,Math.min(3,c.vol)));syncingClipVol=false;}
 /** Sets the open clip's own volume. The control, the tests and the project save all go through here. */
 void setClipVolume(int pos){Clips.Clip c=selClip();if(c==null)return;c.vol=Math.max(0,Math.min(3,pos));syncClipVol();discardOutput();}
 int clipVolumeOf(int i){return i>=0&&i<clips.size()?clips.get(i).vol:2;}
 void openClipForTest(int i){openClip(i);}
 /** Test hook: holds the frame at atMs of the open clip and writes the still the export draws. */
 public boolean freezeAtForTest(long atMs,long holdMs){
  if(clips.isEmpty())return false;
  Clips.Clip c=clips.get(Math.max(0,Math.min(clipSel,clips.size()-1)));
  java.io.File dest=new java.io.File(getCacheDir(),"freeze-"+System.currentTimeMillis()+".jpg");
  java.io.File still=Freeze.still(this,c.uri,atMs,dest);
  if(still==null){status.setText("مش قادر أقرا الفريم ده");return false;}
  if(!Clips.freezeAt(c,atMs,holdMs,still.getAbsolutePath())){still.delete();status.setText("مش ممكن تجميد هنا");return false;}
  return true;
 }
 public long projectMsForTest(){return Clips.totalHoldMs(clips);}
 /** Test hook: turns the open clip round, or refuses with the same words the editor shows. */
 public boolean reverseForTest(){
  if(clips.isEmpty())return false;
  Clips.Clip c=clips.get(Math.max(0,Math.min(clipSel,clips.size()-1)));
  String why=Clips.reverseRefusal(c,fpsOf(source));
  if(why!=null){status.setText(why);return false;}
  c.reversed=!c.reversed;revReady=false;revFrames=new java.util.ArrayList<>();
  return c.reversed;
 }
 public String reverseRefusalForTest(){
  if(clips.isEmpty())return "مفيش مقطع";
  return Clips.reverseRefusal(clips.get(Math.max(0,Math.min(clipSel,clips.size()-1))),fpsOf(source));
 }
 /** Writes the edits of the clip that is open back into the clip list. */
 void saveSelClip(){Clips.Clip c=selClip();if(c==null||duration<=0)return;try{TrimRange r=TrimRange.parse(start.getText().toString(),end.getText().toString(),c.sourceDurationMs);c.inMs=r.startMs;c.outMs=r.endMs;}catch(Exception ignored){}c.splits.clear();c.splits.addAll(splits);c.holes.clear();for(long[] h:holes)c.holes.add(new long[]{h[0],h[1]});c.order.clear();c.order.addAll(order);}
 /** Every piece of the finished video, in order, each with its own file. */
 /** The last real frame boundary at or before ms. The source's reported duration is an estimate, not a
   frame: a 60-frame 15 fps file reports 4017 ms while its last frame starts at 4000, and clipping at 4017
   makes the encoder repeat the last frame to fill the difference (run 51084006744: 61 frames instead of 60). */
 long snapDownToFrame(long ms){float f=fpsOf(source);if(f<=0f)return ms;long idx=(long)Math.floor(ms*f/1000.0);return Math.round(idx*1000.0/f);}
 long snapUpToFrame(long ms){float f=fpsOf(source);if(f<=0f)return ms;long idx=(long)Math.ceil(ms*f/1000.0);return Math.round(idx*1000.0/f);}
 java.util.List<Clips.Seg> projectSegs(){saveSelClip();java.util.ArrayList<Clips.Seg> out=new java.util.ArrayList<>();segClip.clear();for(int ci=0;ci<clips.size();ci++){Clips.Clip c=clips.get(ci);for(long[] s:c.segments()){long a=snapUpToFrame(s[0]),b=snapDownToFrame(s[1]);if(b>a){out.add(new Clips.Seg(c.uri,a,b,c.vol,c.reversed));segClip.add(ci);}}}
  StringBuilder sb=new StringBuilder();for(Clips.Seg g:out)sb.append(g.a).append('-').append(g.b).append(' ');
  Clips.Clip sc=selClip();
  android.util.Log.i("MOOCUTORDER","segs="+out.size()+" ["+sb.toString().trim()+"] liveOrder="+order+" clipOrder="+(sc==null?"none":sc.order.toString())+" splits="+splits);
  return out;}
 long projectMs(){saveSelClip();return Clips.total(clips);}
 int clipCount(){return clips.size();}
 /** Opens one clip in the editor: its own file, its own trim range, its own cuts. */
 void openClip(int i){
  if(i<0||i>=clips.size())return;
  if(clipSel!=i&&clipSel>=0&&clipSel<clips.size()&&source!=null&&source.equals(clips.get(clipSel).uri))saveSelClip();
  clipSel=i;Clips.Clip c=clips.get(i);
  video.pause();previewing=false;playClipIdx=-1;
  splits.clear();splits.addAll(c.splits);holes.clear();for(long[] h:c.holes)holes.add(new long[]{h[0],h[1]});order.clear();order.addAll(c.order);holeStart=-1;
  source=c.uri;duration=c.sourceDurationMs;
  enterEditor();
  bar.setDuration(duration);bar.setRange(c.inMs,c.outMs);bar.setPlayhead(c.inMs);lastHeadMs=c.inMs;
  scanWave(c.uri,duration);if(bar!=null)bar.setLanes(currentLanes(),duration);
  start.setText(seconds(c.inMs));end.setText(seconds(c.outMs));
  video.onError=()->{previewing=false;thumb.setVisibility(View.VISIBLE);status.setText("المعاينة المباشرة مش شغالة على الفيديو ده، لكن الإطار ظاهر ممكن تقص بيه. لو التصدير فشل جرّب فيديو MP4 تاني.");};
  video.onPrepared=()->{video.setVolume(previewVol(c.vol));};
  video.setVideoURI(c.uri);
  thumb.setVisibility(View.VISIBLE);thumb.setImageDrawable(null);showFrame(c.inMs);loadStrip(c.uri,duration);
  timecode.setText(clockLine(0));
  refreshSegment();updateTrimInfo();updateTitleSpan();resetHistory();discardOutput();setReady(true);
  updateClipInfo();renderClipsPanel();syncClipVol();
 }
 void deleteProjectClip(int i){
  saveSelClip();
  if(clips.size()<=1){status.setText("لازم يفضل مقطع واحد على الأقل. عايز تبدأ من جديد؟ اضغط «تغيير» واختار فيديوهات تانية.");return;}
  if(i<0||i>=clips.size())return;
  Clips.Clip gone=clips.remove(i);
  if(gone.uri.getPath()!=null)new File(gone.uri.getPath()).delete();
  if(clipSel>=clips.size())clipSel=clips.size()-1;
  discardOutput();
  openClip(clipSel);
  status.setText("اتشال المقطع. فاضل "+clips.size()+" مقاطع، ومدة المشروع بقت "+clock((int)projectMs())+".");
 }
 void moveProjectClip(int i,int dir){
  if(i<0||i>=clips.size())return;
  saveSelClip();int j=i+dir;
  if(j<0||j>=clips.size()){status.setText(dir<0?"ده أول مقطع بالفعل.":"ده آخر مقطع بالفعل.");return;}
  java.util.Collections.swap(clips,i,j);
  if(clipSel==i)clipSel=j;else if(clipSel==j)clipSel=i;
  discardOutput();renderClipsPanel();updateClipInfo();
  status.setText("اتنقل المقطع لمكان "+(j+1)+" من "+clips.size()+". التصدير بيمشي بالترتيب ده من فوق لتحت.");
 }
 void renderClipsPanel(){
  if(clipsBox==null)return;
  clipsBox.removeAllViews();
  if(clipsTotal!=null)clipsTotal.setText(clips.size()<2?"مقطع واحد. الملف المُصدَّر بنفس ترتيب المقاطع من فوق لتحت.":("مدة المشروع "+clock((int)projectMs())+" • "+clips.size()+" مقاطع بالترتيب من فوق لتحت."));
  for(int i=0;i<clips.size();i++){
   final int ci=i;Clips.Clip c=clips.get(i);
   LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);
   android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(10));g.setColor(i==clipSel?0xff12313A:0xff1B2531);row.setBackground(g);
   TextView num=text(String.valueOf(i+1),15,i==clipSel?0xff00D8F0:0xffcbd5e1);num.setPadding(dp(10),0,dp(4),0);row.addView(num);
   TextView info=text(seconds(c.lengthMs())+" ث"+(c.vol==2?"":" • صوت: "+CLIP_VOLS[Math.max(0,Math.min(3,c.vol))]),12,c.vol==2?0xff94a3b8:0xff67e8f9);row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
   Button up=flatBtn("▲",13,"تقديم المقطع "+(i+1));up.setOnClickListener(v->moveProjectClip(ci,-1));row.addView(up,new LinearLayout.LayoutParams(dp(36),dp(44)));
   Button dn=flatBtn("▼",13,"تأخير المقطع "+(i+1));dn.setOnClickListener(v->moveProjectClip(ci,1));row.addView(dn,new LinearLayout.LayoutParams(dp(36),dp(44)));
   Button del=flatBtn("✕",14,"حذف المقطع "+(i+1));del.setTextColor(0xffff8a80);del.setOnClickListener(v->deleteProjectClip(ci));row.addView(del,new LinearLayout.LayoutParams(dp(36),dp(44)));
   row.setOnClickListener(v->openClip(ci));
   LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(46));rp.setMargins(0,dp(3),0,dp(3));clipsBox.addView(row,rp);
  }
 }
 void updateMusicInfo(){if(musicInfo!=null)musicInfo.setText(music==null?"مفيش ملف صوت مضاف.":"ملف الصوت: "+musicName);
  if(bar!=null){if(music==null)bar.setAudio("",0);else{
   // The music file's duration is read off the main thread: opening a file is I/O, and this runs when a
   // track is added or its start is dragged. The bar gets the number when it is ready.
   final Uri mu=music;
   new Thread(()->{long md=0;try{android.media.MediaMetadataRetriever mr=new android.media.MediaMetadataRetriever();mr.setDataSource(this,mu);md=Long.parseLong(mr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION));mr.release();}catch(Exception ignored){}
    final long fmd=md;runOnUiThread(()->{if(isDestroyed()||bar==null||!mu.equals(music))return;bar.setAudio(musicName,fmd,musicStartMs);});},"music-duration").start();}}}
 TextView trimInfo,splitUndo; final java.util.ArrayList<Long> splits=new java.util.ArrayList<>();
 void refreshSegment(){if(bar==null)return;updateClipInfo();bar.setSplits(splits);long[] sg=segAt(lastHeadMs);bar.setSegment(splits.isEmpty()?-1:sg[0],splits.isEmpty()?-1:sg[1]);if(splitUndo!=null){splitUndo.setText(splits.isEmpty()?"":"↶ تراجع عن آخر قسم ("+splits.size()+" قسم)");}}
 long[] segAt(long pos){long a=bar.startMs(),b=bar.endMs();for(long s:splits){if(s<=pos&&s>a)a=s;if(s>pos&&s<b)b=s;}return new long[]{a,b};}
 /** The nearest frame boundary of the source. A cut cannot land between two frames: the encoder starts a
    segment on a frame, so a split at an off-grid time loses up to one frame per piece (a 15 fps source split
    at 2100 ms exported 133 ms short, run 51063690865). Snapping the split keeps every frame. */
long snapToFrame(long ms){float f=fpsOf(source);if(f<=0f)return ms;long idx=Math.round(ms*f/1000.0);long snapped=Math.round(idx*1000.0/f);return Math.max(0,Math.min(duration,snapped));}
void splitHere(){if(duration<=0||source==null)return;long pos=snapToFrame(lastHeadMs);if(pos<=bar.startMs()+100||pos>=bar.endMs()-100){status.setText("حرّك المؤشر (الخط الأبيض) لمكان جوه الفيديو، بعيد عن البداية والنهاية، وبعدين اضغط قسّم.");return;}for(long s:splits)if(Math.abs(s-pos)<100){status.setText("فيه قسم هنا بالفعل.");return;}splits.add(pos);java.util.Collections.sort(splits);refreshSegment();status.setText("اتقسم الفيديو عند "+clock(pos)+" ("+(splits.size()+1)+" أجزاء). الجزء اللي عليه المؤشر عليه إطار أزرق. اضغط «احذف الجزء ده» لو عايز تشيله.");}
 void deleteSegment(){if(duration<=0||source==null)return;if(splits.isEmpty()){status.setText("قسّم الفيديو الأول (اضغط ✂ قسّم هنا)، وبعدين اختار الجزء واحذفه.");return;}long[] sg=segAt(lastHeadMs);if(sg[1]-sg[0]<100)return;for(long[] h:holes)if(h[0]<=sg[0]&&h[1]>=sg[1]){status.setText("الجزء ده محذوف بالفعل.");return;}holes.add(new long[]{sg[0],sg[1]});discardOutput();updateHoleUi();updateTitleSpan();status.setText("اتحذف الجزء من "+clock(sg[0])+" لـ "+clock(sg[1])+". المعاينة بتتخطّاه والتصدير بيشيله. «رجّع آخر حذف» تحت لو غيرت رأيك.");} Spinner maskSpin; MaskView maskView; Runnable settingHook;
 /** The preview draws the mask the export will draw, at the moment the playhead is on: with keys on, the
  *  soft edge and the size come from the keys, not from the sliders. */
 void refreshMask(){
  if(maskView==null||maskSpin==null)return;
  float f=featherPct,s=maskScaleNow();
  if(!maskFeatherKeys.isEmpty()){
   f=Keyframes.valueAt(maskFeatherKeys,lastHeadMs,Keyframes.Ease.IN_OUT);
   s=Keyframes.valueAt(maskScaleKeys,lastHeadMs,Keyframes.Ease.IN_OUT);
  }
  maskView.set(maskSpin.getSelectedItemPosition(),Math.round(f),s,video.videoW(),video.videoH());
 }
 /** The colour the removal takes out, how far from it still counts, and whether it is on: one place, read by
  *  the preview and by the export, so the two cannot disagree about the numbers. */
 float[] chromaKeyNow(){float[][] bgKeys={{0.129f,0.722f,0.2f},{0.1f,0.35f,0.85f},{0.95f,0.95f,0.95f},{0.03f,0.03f,0.03f}};int bk=Math.max(0,Math.min(3,bgColorSpin==null?0:bgColorSpin.getSelectedItemPosition()));return bgKeys[bk];}
 float chromaToleranceNow(){
  if(!chromaTolKeys.isEmpty())return Math.max(0.02f,Math.min(1f,Keyframes.valueAt(chromaTolKeys,lastHeadMs,Keyframes.Ease.IN_OUT)));
  return Math.max(2,bgTolBar==null?35:bgTolBar.getProgress())/100f;
 }
 /** A strength key at the playhead, holding the slider's value. The removal covers the whole clip, so the
  *  moment is the composition's own clock. */
 void addChromaKey(){
  if(!chromaOnNow()){status.setText("شغّل «شيل لون الخلفية» الأول، وبعدين حط المفتاح.");return;}
  if(duration>0&&lastHeadMs>duration){status.setText("حطّ رأس التشغيل جوّه المقطع الأول.");return;}
  long rel=Math.max(0,lastHeadMs);
  Keyframes.add(chromaTolKeys,rel,Math.max(2,bgTolBar==null?35:bgTolBar.getProgress())/100f);
  updateChromaKeyLabel();showFrameThrottled(lastHeadMs);
  status.setText("مفتاح إزالة عند "+exportElapsedText(rel)+" — المجموع "+arabicNumber(chromaTolKeys.size())+".");
  if(!exporting&&!saving)discardOutput();
 }
 void removeChromaKey(){
  long rel=Math.max(0,lastHeadMs);
  if(Keyframes.isEmpty(chromaTolKeys)||Keyframes.indexOf(chromaTolKeys,rel)<0){status.setText("مفيش مفتاح إزالة عند اللحظة دي.");return;}
  Keyframes.remove(chromaTolKeys,rel);
  updateChromaKeyLabel();showFrameThrottled(lastHeadMs);
  status.setText("اتشال مفتاح الإزالة — فاضل "+arabicNumber(chromaTolKeys.size())+".");
  if(!exporting&&!saving)discardOutput();
 }
 void updateChromaKeyLabel(){if(chromaKeyLabel!=null)chromaKeyLabel.setText("مفاتيح: "+arabicNumber(chromaTolKeys.size()));}
 boolean chromaOnNow(){return bgSwitch!=null&&bgSwitch.isChecked();}
 /** The mask size the panel shows now, as the multiplier the export uses: 1 is the size the mask always had. */
 float maskScaleNow(){return Math.max(0.3f,Math.min(1.5f,maskScalePct/100f));}
 /** Keeps the size slider and its label in step, and redraws the preview with the new size. */
 void applyMaskScale(int pct){maskScalePct=Math.max(30,Math.min(150,pct));if(maskSizeBar!=null)maskSizeBar.setProgress(maskScalePct-30);if(maskSizeLabel!=null)maskSizeLabel.setText("حجم الماسك: "+maskScalePct+"٪");refreshMask();}
 /** A mask key at the playhead, holding the soft edge and the size the panel shows now. The mask covers the
  *  whole clip, so the moment is the composition's own clock, not a range's. */
 void addMaskKey(){
  if(maskSpin==null||maskSpin.getSelectedItemPosition()<=0){status.setText("اختار شكل الماسك الأول، وبعدين حط المفتاح.");return;}
  if(duration>0&&lastHeadMs>duration){status.setText("حطّ رأس التشغيل جوّه المقطع الأول.");return;}
  long rel=Math.max(0,lastHeadMs);
  Keyframes.add(maskFeatherKeys,rel,featherPct);
  Keyframes.add(maskScaleKeys,rel,maskScaleNow());
  updateMaskKeyLabel();refreshMask();
  status.setText("مفتاح ماسك عند "+exportElapsedText(rel)+" — المجموع "+arabicNumber(maskFeatherKeys.size())+".");
  if(!exporting&&!saving)discardOutput();
 }
 /** Removes the mask key on the playhead, if there is one there. */
 void removeMaskKey(){
  long rel=Math.max(0,lastHeadMs);
  if(Keyframes.isEmpty(maskFeatherKeys)||Keyframes.indexOf(maskFeatherKeys,rel)<0){status.setText("مفيش مفتاح ماسك عند اللحظة دي.");return;}
  Keyframes.remove(maskFeatherKeys,rel);Keyframes.remove(maskScaleKeys,rel);
  updateMaskKeyLabel();refreshMask();
  status.setText("اتشال مفتاح الماسك — فاضل "+arabicNumber(maskFeatherKeys.size())+".");
  if(!exporting&&!saving)discardOutput();
 }
 void updateMaskKeyLabel(){if(maskKeyLabel!=null)maskKeyLabel.setText("مفاتيح: "+arabicNumber(maskFeatherKeys.size()));}
 /** Soft edge width for the mask, 0 (hard) to 100 (very soft). Keeps the slider and label in sync when a project is restored. */
 /** Device-test hook: pick the mask shape from the real spinner (its items are not views in the tree). */
 void setMaskShapeForTest(int i){if(maskSpin!=null)maskSpin.setSelection(i);}
 /** The canvas the preview draws on: the aspect, the rotation and the fit the export will use. */
 private static final float[] SPEEDS={0.5f,1f,1.5f,2f};
 /** The preview plays at the project's speed, so a 2× project feels 2× before anything is exported. */
 void applySpeedToPreview(){
  if(video==null||speedSpin==null)return;
  int i=Math.max(0,Math.min(SPEEDS.length-1,speedSpin.getSelectedItemPosition()));
  video.setSpeed(SPEEDS[i]);
 }

 /** The preview draws the project's frame: the chosen aspect and rotation, cropped or fitted like the export. */
 void applyFrameShape(){
  if(video==null||ratioSpin==null||rotSpin==null)return;
  int[] degs={0,90,180,270};
  int dp=Math.max(0,Math.min(3,rotSpin.getSelectedItemPosition()));
  float[] ratios={0,9f/16f,1f,16f/9f};
  float aspect=ratios[Math.max(0,Math.min(3,ratioSpin.getSelectedItemPosition()))];
  boolean crop=fitSpin==null||fitSpin.getSelectedItemPosition()==0;
  if(aspect<=0&&video.videoW()>0&&video.videoH()>0)aspect=video.videoW()/(float)video.videoH();
  video.setCanvas(degs[dp],aspect,crop);
 }

 /** Test hooks that hand back the spinner so a test can fire the platform callback a tap would fire. */
 android.widget.Spinner ratioSpinnerForTest(){return ratioSpin;}
 android.widget.Spinner rotSpinnerForTest(){return rotSpin;}
 /** Test hooks for the two overlay fields that had no measurement: a sticker and the transition. */
 void addStickerForTest(int shape,int color,int position,float size,long fromMs,long toMs){stickers.add(new StickerOverlay(shape,color,position,size,fromMs,toMs));discardOutput();}
 int stickerCountForTest(){return stickers.size();}
 void setTransitionForTest(int pos,int ms){transitionPos=pos;transitionMs=ms;if(transitionSpin!=null)transitionSpin.setSelection(pos);}
 void pressPlayForTest(){if(play!=null)play.performClick();}
 void setSpeedForTest(int pos){if(speedSpin!=null)speedSpin.setSelection(pos);}
 /** Test hook: on a device setSelection does not always deliver onItemSelected, so the frame is applied here.
  *  The listener wiring itself is covered by PreviewMatchesExportTest. */
 void setFrameShapeForTest(int ratioPos,int rotPos,int fitPos){if(ratioSpin!=null)ratioSpin.setSelection(ratioPos);if(rotSpin!=null)rotSpin.setSelection(rotPos);if(fitSpin!=null)fitSpin.setSelection(fitPos);applyFrameShape();}
  void applyMaskFeather(int pct){featherPct=Math.max(0,Math.min(100,pct));if(featherBar!=null)featherBar.setProgress(featherPct);if(featherLabel!=null)featherLabel.setText("نعومة الحواف: "+featherPct+"٪");refreshMask();}
 void updateTrimInfo(){if(trimInfo==null)return;try{TrimRange r=TrimRange.parse(start.getText().toString(),end.getText().toString(),duration);trimInfo.setText("الجزء المختار: من "+seconds(r.startMs)+" إلى "+seconds(r.endMs)+" ثانية ("+seconds(r.endMs-r.startMs)+" ثانية)");}catch(Exception e){trimInfo.setText("");}}
 private void applyTrim(String[] v){syncing=true;start.setText(v[0]);end.setText(v[1]);syncing=false;try{TrimRange r=TrimRange.parse(v[0],v[1],duration);bar.setRange(r.startMs,r.endMs);bar.setPlayhead(r.startMs);lastHeadMs=r.startMs;showFrame(r.startMs);}catch(Exception ignored){}updateTrimInfo();discardOutput();}
 void undoTrim(){if(undoSt.isEmpty())return;redoSt.push(committed);committed=undoSt.pop();applyTrim(committed);updateHistoryButtons();}
 void redoTrim(){if(redoSt.isEmpty())return;undoSt.push(committed);committed=redoSt.pop();applyTrim(committed);updateHistoryButtons();}
 private void updateHistoryButtons(){if(undoBtn!=null){undoBtn.setEnabled(!undoSt.isEmpty());undoBtn.setAlpha(undoSt.isEmpty()?0.35f:1f);}if(redoBtn!=null){redoBtn.setEnabled(!redoSt.isEmpty());redoBtn.setAlpha(redoSt.isEmpty()?0.35f:1f);}}
 final java.util.ArrayList<long[]> holes=new java.util.ArrayList<>(); private long holeStart=-1; private Button holeBtn,holeUndo; private TextView holeInfo; Spinner silenceSpin; Button silenceBtn; TextView silenceInfo;
 private void updateHoleUi(){if(bar!=null)bar.setHoles(holes);if(holeBtn==null)return;holeBtn.setText(holeStart>=0?"انتهي الحذف هنا ("+clock(holeStart)+")":"احذف جزء من الوسط: ابدأ من هنا");holeUndo.setVisibility(holes.isEmpty()&&holeStart<0?View.GONE:View.VISIBLE);holeUndo.setText(holeStart>=0?"إلغاء الحذف":"رجّع آخر حذف");long rem=0;for(long[] h:holes)rem+=h[1]-h[0];holeInfo.setText(holes.isEmpty()?"الأجزاء المحذوفة بتتخطّاها المعاينة وبتتشال من التصدير.":"محذوف "+holes.size()+" جزء ("+seconds(rem)+" ثانية). المعاينة بتتخطّاه والتصدير بيشيله.");}
 private void holeClick(){if(duration<=0)return;if(holeStart<0){holeStart=lastHeadMs;updateHoleUi();status.setText("حرّك المؤشر لنهاية الجزء المحذوف واضغط تاني.");return;}long a=Math.min(holeStart,lastHeadMs),b=Math.max(holeStart,lastHeadMs);holeStart=-1;if(b-a<100){status.setText("الجزء المحذوف لازم يكون 0.1 ثانية على الأقل.");updateHoleUi();return;}holes.add(new long[]{a,b});discardOutput();updateHoleUi();updateTitleSpan();status.setText("اتحدد حذف من "+clock(a)+" لـ "+clock(b)+". المعاينة بتتخطّاه والتصدير بيشيله.");}
 /** «حذف السكتات»: measure the open clip's audio, then add the pauses to the deleted parts. */
 void runSilenceCuts(){
  if(duration<=0||source==null){status.setText("افتح فيديو الأول.");return;}
  if(exporting||saving){status.setText("استنى التصدير يخلص الأول.");return;}
  final long a=bar.startMs(),b=bar.endMs();
  if(b-a<1000){status.setText("المقطع المفتوح قصير أوي — لازم ثانية على الأقل.");return;}
  final Uri u=source;
  final int sens=silenceSpin==null?1:silenceSpin.getSelectedItemPosition();
  if(silenceBtn!=null)silenceBtn.setEnabled(false);
  status.setText("بسمع الصوت وبحدد السكتات…");
  new Thread(()->{
   try{
    final java.util.List<long[]> cuts=AudioScan.cuts(this,u,a,b,sens);
    runOnUiThread(()->{
     if(silenceBtn!=null)silenceBtn.setEnabled(true);
     if(isFinishing())return;
     if(cuts.isEmpty()){status.setText("مفيش سكتات أطول من 0.4 ثانية في الجزء المفتوح.");return;}
     long gone=0;for(long[] c:cuts)gone+=c[1]-c[0];
     java.util.List<long[]> merged=Segments.merge(holes,cuts);
     holes.clear();holes.addAll(merged);
     discardOutput();updateHoleUi();updateTitleSpan();
     String msg="اتشال "+arabicNumber(cuts.size())+" سكتة ("+seconds(gone)+" ثانية). المعاينة بتتخطّاها والتصدير بيشيلها.";
     status.setText(msg);
     if(silenceInfo!=null)silenceInfo.setText(msg+" «رجّع آخر حذف» تحت لو غيرت رأيك.");
    });
   }catch(final Exception e){
    runOnUiThread(()->{
     if(silenceBtn!=null)silenceBtn.setEnabled(true);
     status.setText("مقدرتش أقرا صوت المقطع: "+(e.getMessage()==null?"خطأ غير معروف":e.getMessage()));
    });
   }
  },"silence-cuts").start();
 }
 private void holeUndoClick(){if(holeStart>=0)holeStart=-1;else if(!holes.isEmpty())holes.remove(holes.size()-1);discardOutput();updateHoleUi();updateTitleSpan();}
 /** Hands the caption cues to the timeline as blocks, so they can be seen and dragged. */
 void syncCueBlocks(){
  if(bar==null)return;
  if(cues.isEmpty()){bar.setCues(null,0);return;}
  long[][] spans=new long[cues.size()][2];
  for(int i=0;i<cues.size();i++){spans[i][0]=cues.get(i).startMs;spans[i][1]=cues.get(i).endMs;}
  bar.setCues(spans,0);
 }
 private void updateTitleSpan(){if(bar==null||titleText==null)return;try{if(holes.isEmpty()&&titleText.getText().toString().trim().length()>0&&duration>0){TrimRange t=TrimRange.parse(titleStart.getText().toString(),titleEnd.getText().toString().trim().isEmpty()?seconds(bar.endMs()-bar.startMs()):titleEnd.getText().toString(),Math.max(1,bar.endMs()-bar.startMs()));bar.setTitleSpan(bar.startMs()+t.startMs,bar.startMs()+t.endMs);}else bar.setTitleSpan(-1,-1);}catch(Exception e){bar.setTitleSpan(-1,-1);}}
 private int previewHeight(float frac){int h=getResources().getDisplayMetrics().heightPixels;return Math.max(dp(150),Math.min(dp(340),(int)(h*frac)));}
 private void showPanel(int i){syncCueBlocks();updateQualityChip();/* صف البداية/النهاية لازم يبان كامل من أول فتحة على أي مقاس شاشة: بنسحب عليه بعد التخطيط. */if(i==0&&panelScroll!=null&&trimHeadRow!=null){panelScroll.post(()->{try{panelScroll.scrollTo(0,Math.max(0,trimHeadRow.getTop()-dp(10)));}catch(Exception ignored){}});}if(panelSheet!=null)panelSheet.setVisibility(i<0?View.GONE:View.VISIBLE);if(status!=null)status.setText("");updateTitleSpan();refreshCaptionPreview();refreshTitlePreview();for(int n=0;n<panels.length;n++)panels[n].setVisibility(n==i?View.VISIBLE:View.GONE);for(ToolIcon t:toolBtns){t.setSelected2(t.panel==i);if(t.panel==i&&panelTitle!=null)panelTitle.setText(t.label);}}
 /** The music the project carries is heard while the preview plays, at its own level and from its own start. */
 /** The speed the panel is set to, as the number the preview and the export both use. */
 float currentSpeed(){
  int i=speedSpin==null?1:Math.max(0,Math.min(SPEEDS.length-1,speedSpin.getSelectedItemPosition()));
  return SPEEDS[i];
 }

 void startPreviewMusic(){
  stopPreviewMusic();
  if(music==null)return;
  try{
   android.media.MediaPlayer mp=new android.media.MediaPlayer();
   mp.setDataSource(this,music);
   mp.setLooping(true);
   float lvl=musicVol==null?0.5f:new float[]{0.25f,0.5f,1f}[Math.max(0,Math.min(2,musicVol.getSelectedItemPosition()))];
   mp.setVolume(lvl,lvl);
   mp.prepare();
   int at=(int)Math.max(0,musicStartMs);
   if(at>0&&at<mp.getDuration())mp.seekTo(at);
   /* The music runs at the project's speed too: a 2x project that plays its music at 1x sounds wrong the
      moment you hear it. */
   try{mp.setPlaybackParams(new android.media.PlaybackParams().setSpeed(currentSpeed()));}catch(Exception ignored){}
   mp.start();
   previewMusic=mp;
  }catch(Exception e){previewMusic=null;}
 }
 void stopPreviewMusic(){
  if(previewMusic==null)return;
  try{previewMusic.stop();}catch(Exception ignored){}
  try{previewMusic.release();}catch(Exception ignored){}
  previewMusic=null;
 }
 boolean previewMusicPlayingForTest(){return previewMusic!=null&&previewMusic.isPlaying();}

 private void togglePlay(){if(source==null)return;if(video.isPlaying()){video.pause();previewing=false;stopPreviewMusic();return;}if(clips.size()>1){startProjectPlayback();return;}TrimRange r=range();if(r==null)return;int p=video.getCurrentPosition();if(p<r.startMs||p>=r.endMs-100)video.seekTo((int)r.startMs);playingRange=r;previewing=true;video.start();startPreviewMusic();handler.removeCallbacks(previewTick);handler.postDelayed(previewTick,50);handler.removeCallbacks(playTick);handler.post(playTick);}
 private final Runnable playTick=new Runnable(){public void run(){if(clips.size()>1&&previewing){projectTick();return;}if(source==null)return;int p=video.getCurrentPosition();if(video.isPlaying()&&!order.isEmpty()&&reordered()){java.util.List<long[]> cl=clipList();if(curClip<0||curClip>=cl.size()||p<cl.get(curClip)[0]-300||p>cl.get(curClip)[1]+300)curClip=clipIndexAt(cl,p);if(curClip>=0&&p>=cl.get(curClip)[1]-60){if(curClip+1<cl.size()){curClip++;video.seekTo((int)cl.get(curClip)[0]);p=(int)cl.get(curClip)[0];}else{video.pause();previewing=false;}}}else if(video.isPlaying()&&!holes.isEmpty()){int q=(int)Segments.skip(p,holes);if(q!=p){video.seekTo(q);p=q;}}if(video.isPlaying()){lastHeadMs=p;refreshSegment();if(!cues.isEmpty())refreshCaptionPreview();refreshTitlePreview();}if(Math.abs(p-lastTickMs)>=40){lastTickMs=p;timecode.setText(clock(p)+" / "+clock(duration));}if(video.isPlaying()){waits=0;thumb.setVisibility(View.GONE);bar.setPlayhead(p);if(!playingShown){playingShown=true;play.setText("⏸");}handler.postDelayed(this,100);}else if(previewing&&++waits<30){handler.postDelayed(this,100);}else{waits=0;playingShown=false;play.setText("▶");thumb.setVisibility(View.VISIBLE);showFrame(p);}}};
 /** Plays the whole project in clip order. The preview jumps between files, so there may be a short gap at a cut; the exported file has no gap. */
 private void startProjectPlayback(){
  saveSelClip();
  playClipIdx=(clipSel>=0&&clipSel<clips.size())?clipSel:0;
  if(playClipIdx>=clips.size())return;
  Clips.Clip c=clips.get(playClipIdx);
  source=c.uri;duration=c.sourceDurationMs;
  video.setVideoURI(c.uri);video.setVolume(previewVol(c.vol));video.seekTo((int)c.inMs);video.start();
  previewing=true;play.setText("⏸");thumb.setVisibility(View.GONE);
  handler.removeCallbacks(playTick);handler.post(playTick);
  status.setText("معاينة المشروع من المقطع "+(playClipIdx+1)+" من "+clips.size()+". المعاينة بتقطع لحظة بين المقاطع، والملف المُصدَّر مالوش قطع.");
 }
 private void projectTick(){
  if(playClipIdx<0||playClipIdx>=clips.size()){previewing=false;play.setText("▶");return;}
  Clips.Clip c=clips.get(playClipIdx);
  int p=video.getCurrentPosition();
  long before=0;for(int i=0;i<playClipIdx;i++)before+=clips.get(i).lengthMs();
  long pos=before+Math.max(0,Math.min(c.lengthMs(),p-c.inMs));
  timecode.setText(clock((int)pos)+" / "+clock((int)projectMs()));
  if(video.isPlaying()&&p>=c.outMs-70){
   if(playClipIdx+1<clips.size()){
    playClipIdx++;Clips.Clip n=clips.get(playClipIdx);
    source=n.uri;duration=n.sourceDurationMs;
    video.setVideoURI(n.uri);video.setVolume(previewVol(n.vol));video.seekTo((int)n.inMs);video.start();
   }else{video.pause();previewing=false;stopPreviewMusic();play.setText("▶");thumb.setVisibility(View.VISIBLE);showFrame(video.getCurrentPosition());return;}
  }
  if(previewing)handler.postDelayed(this.playTick,100);
  else{play.setText("▶");thumb.setVisibility(View.VISIBLE);showFrame(video.getCurrentPosition());}
 }
 private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(6),0,dp(6));return t;}
 private Button button(String s,LinearLayout box){Button b=new Button(this);b.setText(s);b.setAllCaps(false);styleBtn(b,false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(50));lp.setMargins(0,dp(4),0,dp(4));box.addView(b,lp);return b;}
 private void styleBtn(Button b,boolean primary){android.graphics.drawable.StateListDrawable sl=new android.graphics.drawable.StateListDrawable();
  android.graphics.drawable.GradientDrawable dis=new android.graphics.drawable.GradientDrawable();dis.setCornerRadius(dp(12));dis.setColor(0xff161D26);
  android.graphics.drawable.GradientDrawable en=primary?new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xff22D3EE,0xff22D3EE}):new android.graphics.drawable.GradientDrawable();
  en.setCornerRadius(dp(12));if(!primary)en.setColor(0xff1E2733);
  sl.addState(new int[]{-android.R.attr.state_enabled},dis);sl.addState(new int[]{},en);b.setBackground(sl);
  b.setTextColor(new android.content.res.ColorStateList(new int[][]{{-android.R.attr.state_enabled},{}},new int[]{0xff5C6B7C,primary?0xff06121A:0xffE7EEF6}));b.setTextSize(15);if(primary)b.setTypeface(Typeface.DEFAULT_BOLD);}
 /** Filled logo-gradient button used for the primary action on each screen. */
 private void roundBgBtn(Button b,int color){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setShape(android.graphics.drawable.GradientDrawable.OVAL);g.setColor(color);b.setBackground(g);}
 /** The chip in the editor top bar shows the resolution the next export will use. */
 private void updateQualityChip(){if(qualityChip==null||qualSpin==null)return;String[] q={"480p","720p","1080p"};qualityChip.setText(q[Math.max(0,Math.min(2,qualSpin.getSelectedItemPosition()))]);}
 private void gradientBtn(Button b){b.setAllCaps(false);android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xff22D3EE,0xff22D3EE});g.setCornerRadius(dp(12));b.setBackground(g);b.setTextColor(0xff06121A);b.setTypeface(Typeface.DEFAULT_BOLD);}
 /** Bare icon button for the editor top bar (undo, redo, back). */
 private Button flatBtn(String glyph,int size,String desc){Button b=new Button(this);b.setAllCaps(false);b.setText(glyph);b.setTextSize(size);b.setTextColor(0xffE7EEF6);b.setBackgroundColor(Color.TRANSPARENT);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setContentDescription(desc);return b;}
 private void pickVideo(){projectId=null;projectName="";Intent i=new Intent(this,GalleryActivity.class);lastPickIntent=i;if(swallowPick)return;startActivityForResult(i,PICK);}
 static volatile Intent lastPickIntent; static volatile boolean swallowPick;
 private void showHome(){renderProjects();homeScreen.setVisibility(View.VISIBLE);status.setText("اختار فيديو من معرضك، والملف الأصلي مش هيتغير.");editor.setVisibility(View.GONE);toolBarWrap.setVisibility(View.GONE);}
 private void enterEditor(){homeScreen.setVisibility(View.GONE);editor.setVisibility(View.VISIBLE);toolBarWrap.setVisibility(View.VISIBLE);videoFrame.setVisibility(View.VISIBLE);topExport.setVisibility(View.VISIBLE);}
 /** Height of the bottom sheet that holds the open tool's controls, kept small on short screens. */
 /* 45٪ بدل 38٪: صف خانات البداية/النهاية كان بيتقسم على حد الشيت في أول فتحة، فكان يبان زي باج. */
 private int panelHeight(){int h=getResources().getDisplayMetrics().heightPixels;return Math.max(dp(170),Math.min(dp(360),(int)(h*0.45f)));}
 @Override protected void onResume(){super.onResume();if(homeScreen!=null&&homeScreen.getVisibility()==View.VISIBLE)renderProjects();}
 @Override public void onCreate(Bundle state){cleanOldCopies();
  super.onCreate(state);
  final int BG=0xff0A0E14,SURFACE=0xff141B24;
  getWindow().setStatusBarColor(BG);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().setNavigationBarColor(BG);
  FrameLayout root=new FrameLayout(this);root.setBackgroundColor(BG);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);setContentView(root);
  // Edge-to-edge insets on Android 15.
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  LinearLayout outer=new LinearLayout(this);outer.setOrientation(LinearLayout.VERTICAL);root.addView(outer,new FrameLayout.LayoutParams(-1,-1));
  status=text("اختار فيديو من معرضك، والملف الأصلي مش هيتغير.",12,0xff8FA3B8);status.setPadding(dp(16),dp(14),dp(16),dp(8));status.setBackgroundColor(0xff0F151D);status.setMaxLines(3);status.setIncludeFontPadding(true);outer.addView(status,new LinearLayout.LayoutParams(-1,-2));
  FrameLayout content=new FrameLayout(this);contentBox=content;outer.addView(content,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout box;
  // ===== home =====
  homeScreen=new LinearLayout(this);homeScreen.setOrientation(LinearLayout.VERTICAL);homeScreen.setGravity(Gravity.CENTER_HORIZONTAL);content.addView(homeScreen,new FrameLayout.LayoutParams(-1,-1));
  homeScreen.setBackgroundColor(0xff0E0F13);
  LinearLayout hdr=new LinearLayout(this);hdr.setOrientation(LinearLayout.HORIZONTAL);hdr.setGravity(Gravity.CENTER_VERTICAL);hdr.setPadding(dp(16),dp(12),dp(16),dp(4));
  homeLogo=new ImageView(this);homeLogo.setImageResource(R.drawable.logo_home);homeLogo.setAdjustViewBounds(true);hdr.addView(homeLogo,new LinearLayout.LayoutParams(dp(40),dp(40)));
  LinearLayout ht=new LinearLayout(this);ht.setOrientation(LinearLayout.VERTICAL);ht.setPadding(dp(10),0,dp(10),0);
  homeHead=text("moocut",20,Color.WHITE);homeHead.setTypeface(Typeface.DEFAULT_BOLD);homeHead.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);ht.addView(homeHead,new LinearLayout.LayoutParams(-1,-2));
  homeSub=text("الإصدار "+arabicVersion(),11,0xff7C8CA0);homeSub.setGravity(Gravity.START);homeHead.setGravity(Gravity.START);homeSub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);ht.addView(homeSub,new LinearLayout.LayoutParams(-1,-2));
  hdr.addView(ht,new LinearLayout.LayoutParams(0,-2,1));
  Button hdrAdd=flatBtn("＋",20,"مشروع جديد");roundBgBtn(hdrAdd,0xff1B2129);hdrAdd.setTextColor(0xff2DD4E8);hdrAdd.setOnClickListener(v->pickVideo());
  hdr.addView(hdrAdd,new LinearLayout.LayoutParams(dp(38),dp(38)));
  homeScreen.addView(hdr,new LinearLayout.LayoutParams(-1,-2));
  FrameLayout paneHost=new FrameLayout(this);homeScreen.addView(paneHost,new LinearLayout.LayoutParams(-1,0,1));
  // --- tab 0: edit (new project, search, project grid)
  ScrollView editScroll=new ScrollView(this);editScroll.setFillViewport(true);paneHost.addView(editScroll,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout editPane=new LinearLayout(this);editPane.setOrientation(LinearLayout.VERTICAL);editPane.setPadding(0,0,0,dp(18));editScroll.addView(editPane,new ScrollView.LayoutParams(-1,-2));
  choose=new Button(this);choose.setAllCaps(false);choose.setText("＋   مشروع جديد");choose.setTextSize(17);choose.setTextColor(Color.WHITE);choose.setTypeface(Typeface.DEFAULT_BOLD);
  {android.graphics.drawable.GradientDrawable cg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xff1E3A42,0xff16171C});cg.setCornerRadius(dp(18));choose.setBackground(cg);choose.setStateListAnimator(null);}
  choose.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);choose.setPadding(dp(20),0,dp(16),0);
  choose.setOnClickListener(v->pickVideo());
  {LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-1,dp(78));clp.setMargins(dp(16),dp(12),dp(16),dp(8));editPane.addView(choose,clp);}
  // tools section: six working tools, three across
  {LinearLayout sh=new LinearLayout(this);sh.setOrientation(LinearLayout.HORIZONTAL);sh.setGravity(Gravity.CENTER_VERTICAL);sh.setPadding(dp(18),dp(10),dp(18),dp(4));
   TextView th=text("أدوات",13,0xffF2F3F5);th.setTypeface(Typeface.DEFAULT_BOLD);sh.addView(th,new LinearLayout.LayoutParams(0,-2,1));
   sh.addView(text("كل الأدوات",10,0xff7C8CA0));editPane.addView(sh);}
  final int cw3=(getResources().getDisplayMetrics().widthPixels-dp(14*2)-dp(8*2))/3;
  Object[][] homeTools={{"قص","",0xff0EA5E9,0xff1E3A8A,ToolIcon.TRIM,0},{"كابشن","",0xffEC4899,0xff7C3AED,ToolIcon.CAPTIONS,1},{"فلتر","",0xffF59E0B,0xff9A3412,ToolIcon.FILTER,3},{"ماسك","",0xff22D3EE,0xffD946EF,ToolIcon.MASK,8},{"سرعة","",0xff34D399,0xff065F46,ToolIcon.SPEED,5},{"صوت","",0xffA78BFA,0xff4C1D95,ToolIcon.AUDIO,7}};
  {HorizontalScrollView hsTools=new HorizontalScrollView(this);hsTools.setHorizontalScrollBarEnabled(false);
   LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setPadding(dp(10),0,dp(10),0);
   final int tw=dp(104);
   for(int k=0;k<homeTools.length;k++){final Object[] q=homeTools[k];
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(tw,-2);cp.setMargins(dp(5),dp(4),dp(5),dp(4));
    row.addView(tileCard((String)q[0],(String)q[1],new int[]{(Integer)q[2],(Integer)q[3]},tw,(Integer)q[4],()->{armTool((Integer)q[5]);pickVideo();}),cp);}
   hsTools.addView(row);editPane.addView(hsTools,new LinearLayout.LayoutParams(-1,-2));}
  buildRecentRow(editPane);
  buildTemplateStrip(editPane);
  searchBox=new EditText(this);searchBox.setHint("ابحث في مشاريعك");searchBox.setHintTextColor(0xff6B7686);searchBox.setTextColor(Color.WHITE);searchBox.setTextSize(13);searchBox.setSingleLine(true);searchBox.setPadding(dp(14),0,dp(14),0);searchBox.setBackground(roundBg(0xff171A21));
  searchBox.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence c,int a,int b,int d){}public void onTextChanged(CharSequence c,int a,int b,int d){renderProjects();}public void afterTextChanged(android.text.Editable e){}});
  projHead=text("مشاريعي",15,0xffE2E8F0);projHead.setTypeface(Typeface.DEFAULT_BOLD);{LinearLayout.LayoutParams ph=new LinearLayout.LayoutParams(-1,-2);ph.setMargins(dp(18),dp(10),dp(18),dp(4));editPane.addView(projHead,ph);}
  {LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(40));sp.setMargins(dp(16),dp(2),dp(16),dp(4));editPane.addView(searchBox,sp);}
  projectList=new LinearLayout(this);projectList.setOrientation(LinearLayout.VERTICAL);
  {LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(-1,-2);pl.setMargins(dp(14),0,dp(14),0);editPane.addView(projectList,pl);}
  // --- tab 1: ready templates (uniform cards)
  ScrollView tplPane=new ScrollView(this);tplPane.setVisibility(View.GONE);paneHost.addView(tplPane,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout tplCol=new LinearLayout(this);tplCol.setOrientation(LinearLayout.VERTICAL);tplCol.setPadding(dp(14),dp(8),dp(14),dp(8));tplPane.addView(tplCol);
  TextView tplHead=text("قوالب جاهزة",15,0xffE2E8F0);tplHead.setTypeface(Typeface.DEFAULT_BOLD);tplHead.setPadding(dp(4),dp(6),dp(4),dp(2));tplCol.addView(tplHead);
  tplCol.addView(text("اختار قالب، بعدها الفيديو، والقالب يظبّط الفلتر ونمط الكابشن والأبعاد.",11,0xff7C8CA0));
  int[][] tplColors={{0xffEC4899,0xff7C3AED},{0xff0EA5E9,0xff1E3A8A},{0xffF59E0B,0xff9A3412},{0xffA16207,0xff451A03},{0xff94A3B8,0xff334155},{0xff22D3EE,0xffD946EF}};
  int[] tplGlyphs={ToolIcon.SPEED,ToolIcon.FRAME,ToolIcon.TEXT,ToolIcon.FILTER,ToolIcon.MASK,ToolIcon.CAPTIONS};
  int tcw=(getResources().getDisplayMetrics().widthPixels-dp(14*2)-dp(6*4))/2;
  final int tch=(int)(tcw*1.25f);
  for(int i=0;i<TEMPLATES.length;i+=2){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
   for(int k=0;k<2&&i+k<TEMPLATES.length;k++){final int tn=i+k;
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(tcw,tch);cp.setMargins(dp(6),dp(6),dp(6),dp(6));
    row.addView(coverCard((String)TEMPLATES[tn][0],"فلتر: "+FILTERS[(Integer)TEMPLATES[tn][1]][0],TEMPLATE_COVER[tn]-1,tcw,tch,"template-card",()->{armTemplate(tn);pickVideo();}),cp);}
   tplCol.addView(row);}
  // --- tab 2: quick-start tools
  ScrollView toolPane=new ScrollView(this);toolPane.setVisibility(View.GONE);paneHost.addView(toolPane,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout toolCol=new LinearLayout(this);toolCol.setOrientation(LinearLayout.VERTICAL);toolCol.setPadding(dp(14),dp(8),dp(14),dp(8));toolPane.addView(toolCol);
  TextView toolHead=text("أدوات",15,0xffE2E8F0);toolHead.setTypeface(Typeface.DEFAULT_BOLD);toolHead.setPadding(dp(4),dp(6),dp(4),dp(2));toolCol.addView(toolHead);
  toolCol.addView(text("اختار أداة، بعدها الفيديو، وتفتح الأداة جاهزة.",11,0xff7C8CA0));
  Object[][] quick={{"مقاطع","ترتيب المقاطع وحذفها",12,0xff0EA5E9,0xff1E3A8A,ToolIcon.CLIPS},{"نص","عنوان وكابشن ثابت",2,0xffEC4899,0xff7C3AED,ToolIcon.TEXT},{"إزالة خلفية","كروما أو شيل الشخص",10,0xffF59E0B,0xff9A3412,ToolIcon.BG},{"شفافية","شفافية الفيديو",9,0xff22D3EE,0xffD946EF,ToolIcon.ALPHA},{"أبعاد","9:16 و16:9 وتدوير",6,0xff34D399,0xff065F46,ToolIcon.FRAME},{"قوالب","ست قوالب جاهزة",11,0xffA78BFA,0xff4C1D95,ToolIcon.TEMPLATES}};
  for(int i=0;i<quick.length;i+=2){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
   for(int k=0;k<2&&i+k<quick.length;k++){final Object[] q=quick[i+k];
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(tcw,-2);cp.setMargins(dp(6),dp(6),dp(6),dp(6));
    row.addView(quickCard((String)q[0],(String)q[1],new int[]{(Integer)q[3],(Integer)q[4]},tcw,"tool-card",(Integer)q[5],()->{armTool((Integer)q[2]);pickVideo();}),cp);}
   toolCol.addView(row);}
  // --- bottom tab bar
  LinearLayout tabBar=new LinearLayout(this);tabBar.setOrientation(LinearLayout.HORIZONTAL);tabBar.setBackgroundColor(0xff12151B);
  final View[] panesArr={editScroll,tplPane,toolPane};
  final int[] tabKinds={ToolIcon.TRIM,ToolIcon.TEMPLATES,ToolIcon.SLIDERS};String[] tabNames={"تحرير","قوالب","أدوات"};
  homeTabs=new ToolIcon[3];
  for(int n=0;n<3;n++){final int tn=n;ToolIcon t=new ToolIcon(this,tabKinds[n],tabNames[n],n);homeTabs[n]=t;t.setTag("home-tab-"+n);t.setContentDescription("تبويب "+tabNames[n]);t.setOnClickListener(v->{for(int q=0;q<3;q++){panesArr[q].setVisibility(q==tn?View.VISIBLE:View.GONE);homeTabs[q].setSelected2(q==tn);}});tabBar.addView(t,new LinearLayout.LayoutParams(0,dp(62),1));}
  homeTabs[0].setSelected2(true);
  homeScreen.addView(tabBar,new LinearLayout.LayoutParams(-1,-2));
  editor=new LinearLayout(this);editor.setOrientation(LinearLayout.VERTICAL);editor.setTag("editor");editor.setVisibility(View.GONE);content.addView(editor,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout topBar=new LinearLayout(this);topBar.setOrientation(LinearLayout.HORIZONTAL);topBar.setGravity(Gravity.CENTER_VERTICAL);topBar.setPadding(dp(8),0,dp(8),0);topBar.setBackgroundColor(0xff0E1014);editor.addView(topBar,new LinearLayout.LayoutParams(-1,dp(52)));
  closeBtn=flatBtn("✕",16,"رجوع");closeBtn.setTextColor(0xffE7EEF6);roundBgBtn(closeBtn,0xff1B2129);closeBtn.setOnClickListener(v->showHome());topBar.addView(closeBtn,new LinearLayout.LayoutParams(dp(36),dp(36)));
  qualityChip=text("1080p",11,0xffC2D0E0);qualityChip.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);qualityChip.setGravity(Gravity.CENTER);qualityChip.setBackground(roundBg(0xff1B2129));qualityChip.setContentDescription("دقة التصدير");
  {LinearLayout.LayoutParams qlp=new LinearLayout.LayoutParams(-2,dp(26));qlp.setMargins(dp(8),0,0,0);topBar.addView(qualityChip,qlp);}
  changeBtn=new Button(this);changeBtn.setAllCaps(false);changeBtn.setText("تغيير");changeBtn.setTextSize(11);changeBtn.setTextColor(0xffC2D0E0);changeBtn.setBackground(roundBg(0xff1B2129));changeBtn.setPadding(0,0,0,0);changeBtn.setMinHeight(0);changeBtn.setMinimumHeight(0);changeBtn.setMinWidth(0);changeBtn.setMinimumWidth(0);changeBtn.setStateListAnimator(null);changeBtn.setOnClickListener(v->pickVideo());
  {LinearLayout.LayoutParams cb=new LinearLayout.LayoutParams(dp(52),dp(26));cb.setMargins(dp(6),0,0,0);topBar.addView(changeBtn,cb);}
  topBar.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
  undoBtn=flatBtn("↶",18,"تراجع");undoBtn.setOnClickListener(v->undoTrim());topBar.addView(undoBtn,new LinearLayout.LayoutParams(dp(32),dp(34)));
  redoBtn=flatBtn("↷",18,"إعادة");redoBtn.setOnClickListener(v->redoTrim());topBar.addView(redoBtn,new LinearLayout.LayoutParams(dp(32),dp(34)));
  topExport=new Button(this);topExport.setAllCaps(false);topExport.setText("تصدير");gradientBtn(topExport);topExport.setTextSize(13);topExport.setPadding(0,0,0,0);topExport.setMinHeight(0);topExport.setMinimumHeight(0);topExport.setMinWidth(0);topExport.setMinimumWidth(0);topExport.setVisibility(View.GONE);topExport.setOnClickListener(v->showPanel(4));
  {LinearLayout.LayoutParams eb=new LinearLayout.LayoutParams(dp(82),dp(34));eb.setMargins(dp(6),0,0,0);topBar.addView(topExport,eb);}
  updateHistoryButtons();
  video=new TexVideo(this);video.setBackgroundColor(Color.BLACK);
  FrameLayout fl=new FrameLayout(this);fl.setBackgroundColor(0xff000000);
  {FrameLayout.LayoutParams vlp=new FrameLayout.LayoutParams(-1,-1);vlp.gravity=Gravity.CENTER;fl.addView(video,vlp);}
  thumb=new ImageView(this);thumb.setBackgroundColor(Color.BLACK);thumb.setScaleType(ImageView.ScaleType.FIT_CENTER);fl.addView(thumb,new FrameLayout.LayoutParams(-1,-1));
  maskView=new MaskView(this);fl.addView(maskView,new FrameLayout.LayoutParams(-1,-1));
  capView=new CaptionPreview(this);fl.addView(capView,new FrameLayout.LayoutParams(-1,-1));
  /* The title gets its own layer above the caption: until now the heading was only built inside the
     export, so a person set a title and saw it for the first time in the finished file. */
  titleView=new CaptionPreview(this);fl.addView(titleView,new FrameLayout.LayoutParams(-1,-1));
  video.onSize=()->runOnUiThread(()->{refreshMask();refreshCaptionPreview();refreshTitlePreview();});
  {LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,0,1);vp.setMargins(dp(6),dp(2),dp(6),dp(2));editor.addView(fl,vp);}
  /* المعاينة ليها حد أدنى، والشيت بتاخد اللي فاضل. قبل كده الشيت كان ارتفاعها ٤٥٪ من ارتفاع الشاشة
     الكامل (panelHeight) مش من المتاح، فلما الكيبورد يفتح المساحة بتقِل والشيت بتفضل بنفس الحجم
     والـweight بيضغط المعاينة لـ٦ بكسل (الرن 53106966212: "the title preview drew 0 pixels (view 308x6)"). */
  content.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,orr,ob)->{
   if(panelSheet==null)return;
   int avail=b-t;if(avail<=0)return;
   int gap=dp(34)+dp(84)+dp(4), previewMin=dp(150), sheetMin=dp(120);
   int room=Math.max(0,avail-gap);
   /* ٠٫٣٤ مش ٠٫٤٥: الشيت كانت بتاخد نص المساحة تقريبًا والمعاينة تفضل صغيرة — كاب كات بيدي
      المعاينة معظم الشاشة والشيت تفضل قد صف أو صفين. الحد الأدنى ١٧٠dp زي ما هو عشان الكيبورد. */
   int wantSheet=Math.max(dp(170),Math.min(dp(360),(int)(avail*0.34f)));
   android.view.ViewGroup.LayoutParams flp=fl.getLayoutParams();
   boolean tight=room-wantSheet<previewMin;
   /* مساحة ضيقة (كيبورد مفتوح): المعاينة بارتفاع ثابت previewMin والشيت تاخد الباقي.
      مساحة كافية: المعاينة weight والشيت ٤٥٪ زي الأصل. غير كده الـweight بيضغط المعاينة لصفر
      (الرن 53116294119: "the title preview drew 0 pixels (view 308x0)"). */
   int wantFlWeight=tight?0:1, wantFlH=tight?previewMin:0;
   if(flp instanceof LinearLayout.LayoutParams){
    LinearLayout.LayoutParams q=(LinearLayout.LayoutParams)flp;
    if(q.weight!=wantFlWeight||q.height!=wantFlH){q.weight=wantFlWeight;q.height=wantFlH;fl.setLayoutParams(q);}
   }
   int sheetH=tight?Math.max(sheetMin,room-previewMin):wantSheet;
   android.view.ViewGroup.LayoutParams lp=panelSheet.getLayoutParams();
   if(lp!=null&&lp.height!=sheetH){lp.height=sheetH;panelSheet.setLayoutParams(lp);}
  });
  videoFrame=fl;fl.setVisibility(View.GONE);
  LinearLayout playRow=new LinearLayout(this);playRow.setOrientation(LinearLayout.HORIZONTAL);playRow.setGravity(Gravity.CENTER_VERTICAL);playRow.setPadding(dp(10),0,dp(10),0);editor.addView(playRow,new LinearLayout.LayoutParams(-1,dp(34)));
  play=new Button(this);play.setAllCaps(false);play.setText("▶");play.setTextSize(13);android.graphics.drawable.GradientDrawable pg=new android.graphics.drawable.GradientDrawable();pg.setShape(android.graphics.drawable.GradientDrawable.OVAL);pg.setColor(0xff00D8F0);play.setBackground(pg);play.setTextColor(0xff06121A);play.setPadding(0,0,0,0);play.setMinWidth(0);play.setMinimumWidth(0);play.setOnClickListener(v->togglePlay());
  playRow.addView(play,new LinearLayout.LayoutParams(dp(30),dp(30)));
  timecode=text("00:00 / 00:00",13,0xffC9D6E4);timecode.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);timecode.setTextDirection(View.TEXT_DIRECTION_LTR);timecode.setGravity(Gravity.CENTER);timecode.setPadding(0,0,0,0);playRow.addView(timecode,new LinearLayout.LayoutParams(0,-2,1));
  metadata=text("",11,0xff7C8CA0);metadata.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);metadata.setPadding(0,0,0,0);playRow.addView(metadata);
  bar=new TrimBar(this);{LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,dp(84));blp.setMargins(dp(4),0,dp(4),0);editor.addView(bar,blp);
   bar.setCueMover((i,q)->{if(i>=0&&i<cues.size()){CaptionOverlay.Cue c=cues.get(i);long len=Math.max(100,c.endMs-c.startMs);cues.set(i,new CaptionOverlay.Cue(q,q+len,c.text));discardOutput();syncCueBlocks();status.setText("الكابشن بقى يبدأ عند "+clock(q)+".");}});
   bar.setTitleMover(s0->{long len=Math.max(100,bar.endMs()-bar.startMs());long block=Math.max(100,bar.titleEnd()-bar.titleStart());
     if(titleText==null||titleText.getText().toString().trim().isEmpty()){status.setText("مفيش نص على الشريط تتحرك. اكتب عنوان الأول.");return;}
     long rel=Math.max(0,Math.min(len-block,s0-bar.startMs()));
     titleStart.setText(seconds(rel));titleEnd.setText(seconds(Math.min(len,rel+block)));discardOutput();status.setText("النص بقى يبدأ عند "+clock(bar.startMs()+rel)+".");});
   bar.setAudioMover(s0->{musicStartMs=s0;discardOutput();updateMusicInfo();status.setText("الموسيقى بتبدأ عند "+clock(s0)+" — التصدير هيمشي على المكان ده.");});
   bar.setLaneMover((li,s0)->{if(li>=0&&li<lanes.size())lanes.set(li,lanes.get(li).movedTo(s0,duration));laneSel=li;discardOutput();updateOverlayInfo();status.setText("المسار "+TrimBar.ar(String.valueOf(li+1))+" بيبدأ عند "+clock(s0)+" — التصدير هيمشي على المكان ده.");});}
  panelSheet=new LinearLayout(this);panelSheet.setOrientation(LinearLayout.VERTICAL);panelSheet.setBackgroundColor(0xff0F151D);editor.addView(panelSheet,new LinearLayout.LayoutParams(-1,panelHeight()));
  {View handle=new View(this);android.graphics.drawable.GradientDrawable hg=new android.graphics.drawable.GradientDrawable();hg.setCornerRadius(dp(2));hg.setColor(0xff26313E);handle.setBackground(hg);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(dp(34),dp(3));hp.gravity=Gravity.CENTER_HORIZONTAL;hp.setMargins(0,dp(5),0,dp(4));panelSheet.addView(handle,hp);}
  {LinearLayout hr=new LinearLayout(this);hr.setOrientation(LinearLayout.HORIZONTAL);hr.setGravity(Gravity.CENTER_VERTICAL);hr.setPadding(dp(14),0,dp(8),0);
   panelTitle=new TextView(this);panelTitle.setTextColor(0xffE2E8F0);panelTitle.setTextSize(14);panelTitle.setTypeface(null,android.graphics.Typeface.BOLD);hr.addView(panelTitle,new LinearLayout.LayoutParams(0,-2,1));
   panelOk=new TextView(this);panelOk.setText("\u2713");panelOk.setTextColor(0xff00D8F0);panelOk.setTextSize(22);panelOk.setGravity(Gravity.CENTER);panelOk.setContentDescription("تأكيد");panelOk.setOnClickListener(v->showPanel(-1));hr.addView(panelOk,new LinearLayout.LayoutParams(dp(44),dp(36)));
   panelSheet.addView(hr,new LinearLayout.LayoutParams(-1,dp(36)));}
  ScrollView ps=new ScrollView(this);panelScroll=ps;panelSheet.addView(ps,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout host=new LinearLayout(this);host.setOrientation(LinearLayout.VERTICAL);host.setPadding(dp(12),0,dp(12),dp(26));ps.addView(host);panels=new LinearLayout[15];for(int n=0;n<15;n++){panels[n]=new LinearLayout(this);panels[n].setOrientation(LinearLayout.VERTICAL);host.addView(panels[n]);}
  // ===== bottom tool bar, pinned to the screen bottom =====
  toolBarWrap=new LinearLayout(this);toolBarWrap.setOrientation(LinearLayout.VERTICAL);toolBarWrap.setBackgroundColor(0xff10141A);toolBarWrap.setPadding(0,0,0,dp(4));toolBarWrap.setTag("toolbar");toolBarWrap.setVisibility(View.GONE);outer.addView(toolBarWrap,new LinearLayout.LayoutParams(-1,-2));
  {View hair=new View(this);hair.setBackgroundColor(0xff1E2733);toolBarWrap.addView(hair,new LinearLayout.LayoutParams(-1,dp(1)));}
  int[][] specs={{ToolIcon.TRIM,0},{ToolIcon.AUDIO,7},{ToolIcon.TEXT,2},{ToolIcon.STICKERS,13}};
  String[] names={"قص","صوت","نص","ملصقات"};
  int[][] specs2={{ToolIcon.EFFECTS,14},{ToolIcon.FILTER,3},{ToolIcon.FRAME,6},{ToolIcon.BG,10}};
  String[] names2={"تأثيرات","فلاتر","نسبة","خلفية"};
  java.util.ArrayList<ToolIcon> allToolBtns=new java.util.ArrayList<>();
  for(int row=0;row<1;row++){
   HorizontalScrollView toolScroll=new HorizontalScrollView(this);toolScroll.setHorizontalScrollBarEnabled(false);toolBarWrap.addView(toolScroll,new LinearLayout.LayoutParams(-1,-2));
   LinearLayout strip=new LinearLayout(this);strip.setOrientation(LinearLayout.HORIZONTAL);strip.setGravity(Gravity.CENTER_VERTICAL);strip.setPadding(dp(12),0,dp(12),0);toolScroll.addView(strip);
   int[][] sp=concat(specs,specs2);String[] nm=concatStr(names,names2);
   int toolW=Math.max(dp(34),(getResources().getDisplayMetrics().widthPixels-dp(24))/sp.length);
   for(int n=0;n<sp.length;n++){
    final ToolIcon t=new ToolIcon(this,sp[n][0],nm[n],sp[n][1]);allToolBtns.add(t);t.setFill(true);
    t.setOnClickListener(v->{if(t.available()){if(t.kind==ToolIcon.TRIM&&panels[0].getVisibility()==View.VISIBLE&&source!=null&&duration>0)splitHere();else showPanel(t.panel);}else status.setText(t.label+": لسه مش شغالة في moocut. هتتضاف بعدين، ومش هتظهر كأنها شغالة قبل كده.");});
    strip.addView(t,new LinearLayout.LayoutParams(toolW,-2));
   }
  }
  toolBtns=allToolBtns.toArray(new ToolIcon[0]);
 speedSpin=setting(panels[5],"سرعة المقطع (تظهر في الملف المُصدَّر)",new String[]{"0.5×","1×","1.5×","2×"});speedSpin.setSelection(1);panels[5].addView(text("السرعة بتطبق على المشروع كله والصوت بيتغير معاها. مع الكابشن أو العنوان التصدير بيتم على مرحلتين (أبطأ شوية). الفيديوهات أقل من 24 فريم في التانية مش مدعومة مع السرعة.",13,0xff94a3b8));
 volSpin=setting(panels[7],"مستوى الصوت",new String[]{"كتم","50٪","100٪","150٪"});volSpin.setSelection(2);panels[7].addView(text("بيتطبّق على الملف المُصدَّر. مفيش معاينة للصوت المعدّل.",13,0xff94a3b8));
 clipVolSpin=setting(panels[7],"صوت المقطع المفتوح",new String[]{"كتم","50٪","100٪","150٪"});clipVolSpin.setSelection(2);
 clipVolSpin.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){if(syncingClipVol)return;setClipVolume(pos);status.setText("صوت المقطع "+(clipSel+1)+" بقى «"+CLIP_VOLS[pos]+"». بيتطبق في الملف المُصدَّر، والمعاينة بتسمّعك الكتم والنص بس.");}});
 panels[7].addView(text("«صوت المقطع المفتوح» بيخص المقطع اللي فاتحه دلوقتي بس، واللي فوقه بيخص كل المشروع. المعاينة بتسمّعك الكتم والـ50٪، والـ150٪ بتتطبق في الملف المُصدَّر.",13,0xff94a3b8));
 panels[7].addView(text("موسيقى أو تعليق صوتي",15,0xffcbd5e1));
 {Button addMusic=button("+ ضيف ملف صوت من الموبايل",panels[7]);addMusic.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,MUSIC);});
  Button rmMusic=button("شيل ملف الصوت",panels[7]);rmMusic.setOnClickListener(v->{music=null;musicName="";musicStartMs=0;updateMusicInfo();discardOutput();});}
 /*  ===== the music that ships with the app: pick by mood, no file picking, no licence to clear ===== */
 panels[7].addView(text("مكتبة موسيقى",15,0xffcbd5e1));
 panels[7].addView(text("6 مقاطع · 35 ثانية · ملك عام (CC0)",13,0xff94a3b8));
 {LinearLayout lib=new LinearLayout(this);lib.setOrientation(LinearLayout.VERTICAL);panels[7].addView(lib);
  for(int n=0;n<MusicLibrary.NAMES.length;n++){
   final String track=MusicLibrary.NAMES[n];
   Button pick=button(MusicLibrary.label(track),lib);
   pick.setOnClickListener(v->useLibraryMusic(track));}}
 musicInfo=text("مفيش ملف صوت مضاف.",14,0xff67e8f9);panels[7].addView(musicInfo);
 musicVol=setting(panels[7],"مستوى الموسيقى",new String[]{"25٪","50٪","100٪"});musicVol.setSelection(1);
 panels[7].addView(text("الموسيقى بتبدأ مع أول الفيديو وبتتقص عند آخره، وبتتخلط مع صوت الفيديو. الملف بيفضل على الموبايل، مفيش رفع. مش بتظهر في المعاينة.",13,0xff94a3b8));
 /*  ===== sound effects: place at the playhead, see what is placed, take one off  =====
     The sound lives on its own track in the export (see exportProject), so the list here is the whole truth of
     what will be heard: a moment and a name, nothing hidden. */
 panels[7].addView(text("مؤثرات صوتية",15,0xffcbd5e1));
 panels[7].addView(text("المؤثر بيتحط عند الخط الأبيض في الشريط، وبيتسمع فوق الفيديو زي ما هو في الملف المُصدَّر. مفيش معاينة للصوت جوه التطبيق.",13,0xff94a3b8));
 /* Latin digits, like every other number on this screen: inside an Arabic run the font's own locale
    feature turns "2" into "٢", so the text is given the US locale explicitly. */
 /* The count is its own TextView holding nothing but " (2)": a string with no Arabic in it cannot be
    shaped by the Arabic font's locale feature, so the digit is a Latin 2 the way every other number here is. */
 sfxHead=text("المؤثرات المحطوطة",13,0xffcbd5e1);
 sfxCount=text("",13,0xffcbd5e1);sfxCount.setTextLocale(java.util.Locale.US);
 /* A Latin-only face for the digit: the Arabic-capable font drew even U+0032 with the regional hooked shape,
    so the codepoint was right and the glyph still read as «٢». */
 sfxCount.setTypeface(android.graphics.Typeface.MONOSPACE);
 {LinearLayout sfxHeadRow=new LinearLayout(this);sfxHeadRow.setOrientation(LinearLayout.HORIZONTAL);
  sfxHeadRow.addView(sfxHead);sfxHeadRow.addView(sfxCount);panels[7].addView(sfxHeadRow);}
 sfxItems=new LinearLayout(this);sfxItems.setOrientation(LinearLayout.VERTICAL);panels[7].addView(sfxItems);
 panels[7].addView(text("ضيف مؤثر",13,0xffcbd5e1));
 {LinearLayout sfxGrid=new LinearLayout(this);sfxGrid.setOrientation(LinearLayout.VERTICAL);panels[7].addView(sfxGrid);
  for(int n=0;n<SoundEffects.NAMES.length;n++){
   final String sfxName=SoundEffects.NAMES[n];
   Button add=button("+ "+SoundEffects.label(sfxName),sfxGrid);
   add.setOnClickListener(v->placeSfx(sfxName));}}
 refreshSfxList();
 ratioSpin=setting(panels[6],"أبعاد الفيديو",new String[]{"الأصلي","9:16","1:1","16:9"});rotSpin=setting(panels[6],"تدوير",new String[]{"بدون","90°","180°","270°"});panels[6].addView(text("بتظهر في الملف المُصدَّر مش في المعاينة. الدقة والفريمات وجودة الضغط في «إعدادات التصدير» جنب زرار التصدير.",13,0xff94a3b8));
 box=panels[8];maskSpin=setting(panels[8],"شكل الماسك",new String[]{"بدون","دائرة","مربع مدور","قلب"});settingHook=this::refreshMask;
  featherLabel=text("نعومة الحواف: 30٪",13,0xffcbd5e1);panels[8].addView(featherLabel);
  featherBar=new SeekBar(this);featherBar.setMax(100);featherBar.setProgress(featherPct);panels[8].addView(featherBar,new LinearLayout.LayoutParams(-1,dp(40)));
  featherBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(android.widget.SeekBar sb,int v,boolean fromUser){featherPct=Math.max(0,Math.min(100,v));if(featherLabel!=null)featherLabel.setText("نعومة الحواف: "+featherPct+"٪");refreshMask();if(fromUser&&!exporting&&!saving)discardOutput();}
   public void onStartTrackingTouch(android.widget.SeekBar sb){}
   public void onStopTrackingTouch(android.widget.SeekBar sb){}});
  maskSizeLabel=text("حجم الماسك: 100٪",13,0xffcbd5e1);panels[8].addView(maskSizeLabel);
  maskSizeBar=new SeekBar(this);maskSizeBar.setMax(120);maskSizeBar.setProgress(Math.max(0,maskScalePct-30));panels[8].addView(maskSizeBar,new LinearLayout.LayoutParams(-1,dp(40)));
  maskSizeBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(android.widget.SeekBar sb,int v,boolean fromUser){applyMaskScale(v+30);if(fromUser&&!exporting&&!saving)discardOutput();}
   public void onStartTrackingTouch(android.widget.SeekBar sb){}
   public void onStopTrackingTouch(android.widget.SeekBar sb){}});
  /* The keys a person can set on the mask: put the playhead where the shape should be small or soft, set the
     size and the edge, press the button. Two keys make the shape grow or the edge soften over time. */
  LinearLayout maskKeyRow=new LinearLayout(this);maskKeyRow.setOrientation(LinearLayout.HORIZONTAL);panels[8].addView(maskKeyRow);
  Button maskKeyAdd=new Button(this);maskKeyAdd.setAllCaps(false);styleBtn(maskKeyAdd,false);maskKeyAdd.setText("مفتاح هنا");maskKeyRow.addView(maskKeyAdd);
  maskKeyLabel=text("مفاتيح: 0",13,0xff9A9A9A);maskKeyLabel.setPadding(dp(8),0,dp(8),0);maskKeyRow.addView(maskKeyLabel);
  Button maskKeyDel=new Button(this);maskKeyDel.setAllCaps(false);styleBtn(maskKeyDel,false);maskKeyDel.setText("امسح المفتاح");maskKeyRow.addView(maskKeyDel);
  maskKeyAdd.setOnClickListener(v->addMaskKey());
  maskKeyDel.setOnClickListener(v->removeMaskKey());
  panels[8].addView(text("الفيديو بيظهر جوه الشكل والباقي أسود. نعومة الحواف بتخلّي الحد يدوب في الأسود بدل ما يبقى قاطع. «حجم الماسك» بيكبّر الشكل أو يصغّره. «مفتاح هنا» بيسجّل الحجم والنعومة عند رأس التشغيل، ومفتاحين بيعملوا حركة. كله بيظهر في المعاينة وفي الملف المُصدَّر.",13,0xff94a3b8));
 box=panels[9];
  opacityLabel=text("شفافية المقطع: 100٪",15,0xffcbd5e1);box.addView(opacityLabel);
  opacityBar=new SeekBar(this);opacityBar.setMax(100);opacityBar.setProgress(100);box.addView(opacityBar,new LinearLayout.LayoutParams(-1,dp(40)));
  opacityBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(android.widget.SeekBar sb,int v,boolean fromUser){opacityPct=Math.max(0,Math.min(100,v));opacityLabel.setText("شفافية المقطع: "+opacityPct+"٪");applyFilterPreview();if(fromUser&&!exporting&&!saving)discardOutput();}
   public void onStartTrackingTouch(android.widget.SeekBar sb){}
   public void onStopTrackingTouch(android.widget.SeekBar sb){}});
  box.addView(text("الشفافية بتخلط الفيديو مع خلفية سوداء: 100٪ = الفيديو زي ما هو، 50٪ = نص ظهور. بتظهر في المعاينة وفي الملف المُصدَّر.",13,0xff94a3b8));
 box=panels[10];
  bgPerson=new android.widget.Switch(this);bgPerson.setText("شيل الشخص (ذكاء اصطناعي على الموبايل)");bgPerson.setTextColor(0xffcbd5e1);bgPerson.setTextSize(15);bgPerson.setChecked(false);bgPerson.setPadding(0,dp(4),0,dp(4));bgPerson.setOnCheckedChangeListener((b,on)->{discardOutput();bgInfo();});box.addView(bgPerson);
  bgSwitch=new android.widget.Switch(this);bgSwitch.setText("شيل لون الخلفية");bgSwitch.setTextColor(0xffcbd5e1);bgSwitch.setTextSize(15);bgSwitch.setChecked(false);bgSwitch.setPadding(0,dp(4),0,dp(4));bgSwitch.setOnCheckedChangeListener((b,on)->{discardOutput();bgInfo();});box.addView(bgSwitch);
  bgColorSpin=setting(panels[10],"لون الخلفية",new String[]{"أخضر","أزرق","أبيض","أسود"});bgColorSpin.setSelection(0);
  fitSpin=setting(panels[10],"حشو الفيديو",new String[]{"ملء الإطار (قص الحواف)","احتفاظ بالأبعاد (شرايط)"});fitSpin.setSelection(0);
  fitSpin.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){fitPos=pos;if(!exporting&&!saving)discardOutput();}});
  panels[10].addView(text("«ملء الإطار» بيملا الشاشة ويقص الزيادة، و«احتفاظ بالأبعاد» بيسيب الفيديو كامل ويحط شرايط حواليه. بيظهر في الملف المُصدَّر.",12,0xff94a3b8));
  bgTolLabel=text("قوة الإزالة: 35٪",15,0xffcbd5e1);box.addView(bgTolLabel);
  bgTolBar=new SeekBar(this);bgTolBar.setMax(100);bgTolBar.setProgress(35);box.addView(bgTolBar,new LinearLayout.LayoutParams(-1,dp(40)));
  bgTolBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(android.widget.SeekBar sb,int v,boolean fromUser){if(bgTolLabel!=null)bgTolLabel.setText("قوة الإزالة: "+Math.max(2,v)+"٪");if(fromUser)discardOutput();}
   public void onStartTrackingTouch(android.widget.SeekBar sb){}
   public void onStopTrackingTouch(android.widget.SeekBar sb){}});
  LinearLayout chromaKeyRow=new LinearLayout(this);chromaKeyRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(chromaKeyRow);
  Button chromaKeyAdd=new Button(this);chromaKeyAdd.setAllCaps(false);styleBtn(chromaKeyAdd,false);chromaKeyAdd.setText("مفتاح هنا");chromaKeyRow.addView(chromaKeyAdd);
  chromaKeyLabel=text("مفاتيح: 0",13,0xff9A9A9A);chromaKeyLabel.setPadding(dp(8),0,dp(8),0);chromaKeyRow.addView(chromaKeyLabel);
  Button chromaKeyDel=new Button(this);chromaKeyDel.setAllCaps(false);styleBtn(chromaKeyDel,false);chromaKeyDel.setText("امسح المفتاح");chromaKeyRow.addView(chromaKeyDel);
  chromaKeyAdd.setOnClickListener(v->addChromaKey());
  chromaKeyDel.setOnClickListener(v->removeChromaKey());
  bgInfo=text("",13,0xff94a3b8);box.addView(bgInfo);bgInfo();
 box=panels[11];
  box.addView(text("قوالب جاهزة، كلها من جوّه التطبيق ومجانية. القالب بيظبّط الفلتر ونمط الكابشن وأبعاد الفيديو على المقطع اللي فاتحه.",12,0xff94a3b8));
  for(int n=0;n<TEMPLATES.length;n++){
   final int tn=n;
   LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.HORIZONTAL);card.setGravity(Gravity.CENTER_VERTICAL);
   android.graphics.drawable.GradientDrawable cg=new android.graphics.drawable.GradientDrawable();cg.setCornerRadius(dp(14));cg.setColor(0xff1B2531);card.setBackground(cg);
   LinearLayout tt=new LinearLayout(this);tt.setOrientation(LinearLayout.VERTICAL);
   TextView nm=text("قالب "+TEMPLATES[n][0],15,Color.WHITE);tt.addView(nm);
   String asp=new String[]{"الأصلي","9:16","1:1","16:9"}[Math.min(3,(Integer)TEMPLATES[n][3])];
   tt.addView(text("فلتر "+FILTERS[(Integer)TEMPLATES[n][1]][0]+" • كابشن "+CaptionStyles.ALL[(Integer)TEMPLATES[n][2]].name+" • "+asp,11,0xff94a3b8));
   tt.setPadding(dp(12),dp(9),dp(8),dp(9));card.addView(tt,new LinearLayout.LayoutParams(0,-2,1));
   TextView go=text("طبّق",13,0xff00D8F0);go.setPadding(dp(12),dp(10),dp(12),dp(10));card.addView(go);
   View.OnClickListener apply=v->applyTemplate(tn);card.setOnClickListener(apply);nm.setOnClickListener(apply);go.setOnClickListener(apply);for(int ci=0;ci<tt.getChildCount();ci++)tt.getChildAt(ci).setOnClickListener(apply);
   LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,dp(4),0,dp(4));box.addView(card,cp);
  }
 box=panels[12];
  box.addView(text("المقاطع بالترتيب اللي هيتصدّر بيه، من فوق لتحت. كل مقطع ملف لوحده، ليه قصّه الخاص، ومفيش دمج بيحصل في الأول.",12,0xff94a3b8));
  clipsTotal=text("",13,0xff67e8f9);box.addView(clipsTotal);
  clipsBox=new LinearLayout(this);clipsBox.setOrientation(LinearLayout.VERTICAL);box.addView(clipsBox);
  box.addView(text("اضغط على المقطع عشان تفتحه وتقصّه. ▲ و▼ بيرتّبوا، ✕ بيشيل المقطع خالص.",12,0xff94a3b8));
 box=panels[13];
  box.addView(text("ملصقات مرسومة جوّه التطبيق، بتظهر في الملف المُصدَّر. اضغط على الشكل عشان يتحط على الجزء المحدد.",12,0xff94a3b8));
  {LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);box.addView(grid);
   int[] colors={0xFFFFD54F,0xFFFF6B81,0xFF7DD3FC,0xFF6EE7B7,0xFFFFE082,0xFFE9D5FF,0xFF00D8F0,0xFFFF8A65};
   for(int r=0;r<2;r++){LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);
    for(int c=0;c<4;c++){final int shape=r*4+c;StickerChip chip=new StickerChip(this,shape,colors[shape]);chip.setBackground(roundBg(0xff1B2531));
     chip.setOnClickListener(v->addSticker(shape));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(52),1);lp.setMargins(dp(4),dp(4),dp(4),dp(4));line.addView(chip,lp);}
    grid.addView(line);}}
  {LinearLayout posRow=new LinearLayout(this);posRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(posRow);
   String[] posNames={"فوق","وسط","تحت"};
   for(int n=0;n<3;n++){final int p=n;TextView chip=text(posNames[n],12,n==stickerPos?0xff00D8F0:0xffC2D0E0);chip.setGravity(Gravity.CENTER);chip.setBackground(roundBg(n==stickerPos?0xff0E2A33:0xff1B2531));
    chip.setOnClickListener(v->{stickerPos=p;for(int q=0;q<posRow.getChildCount();q++){TextView t=(TextView)posRow.getChildAt(q);t.setTextColor(q==p?0xff00D8F0:0xffC2D0E0);t.setBackground(roundBg(q==p?0xff0E2A33:0xff1B2531));}});
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(32),1);lp.setMargins(dp(3),dp(6),dp(3),dp(2));posRow.addView(chip,lp);}}
  stickerCount=text("",12,0xff67e8f9);box.addView(stickerCount);
  TextView clear=text("امسح كل الملصقات",13,0xffff8a80);clear.setPadding(dp(4),dp(6),dp(4),dp(6));
  clear.setOnClickListener(v->{stickers.clear();discardOutput();updateStickerCount();status.setText("اتشالت كل الملصقات.");});box.addView(clear);
  box.addView(text("الملصق بيقعد على الجزء المحدد من التايم لاين. الشكل والمكان بيتحفظوا مع المشروع.",12,0xff94a3b8));
  updateStickerCount();
 box=panels[14];
  box.addView(text("انتقال بين المقاطع: الفيديو بيدوب في لون عند كل نقطة قطع، وبعدها يطلع تاني. بيظهر في الملف المُصدَّر.",12,0xff94a3b8));
  fadeSpin=pickRow(panels[14],new String[]{"بدون","بين الأجزاء","بين الأجزاء + البداية والنهاية"},null,null,()->{if(!exporting&&!saving)discardOutput();});
  transitionSpin=setting(panels[14],"لون الانتقال",new String[]{"أسود","أبيض"});transitionSpin.setSelection(0);
  transitionSpin.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){transitionPos=pos;if(!exporting&&!saving)discardOutput();}});
  transitionLabel=text("مدة الانتقال: 0.5 ثانية",13,0xffcbd5e1);box.addView(transitionLabel);
  android.widget.SeekBar tb=new android.widget.SeekBar(this);tb.setMax(8);tb.setProgress(5);box.addView(tb,new LinearLayout.LayoutParams(-1,dp(34)));
  tb.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(android.widget.SeekBar sb,int v,boolean fromUser){transitionMs=Math.max(1,v)*100;if(transitionLabel!=null)transitionLabel.setText("مدة الانتقال: "+arabicNumber(Math.max(1,v))+"00 مللي ثانية");if(fromUser&&!exporting&&!saving)discardOutput();}
   public void onStartTrackingTouch(android.widget.SeekBar sb){}
   public void onStopTrackingTouch(android.widget.SeekBar sb){}});
  box.addView(text("المدة من 100 لـ800 مللي ثانية. الانتقال بيحصل عند حدود الأجزاء، ولو مفيش تقسيم مش هيبان.",12,0xff94a3b8));
 box=panels[0];
  /* Second video lane: a clip that plays over the base one from wherever the playhead is. */
  box.addView(text("مسارات الفيديو — فيديو فوق الفيديو",15,0xffcbd5e1));
  {LinearLayout ovRow=new LinearLayout(this);ovRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(ovRow);
   Button addOv=new Button(this);addOv.setAllCaps(false);styleBtn(addOv,false);addOv.setText("+ ضيف طبقة فيديو");
   Button rmOv=new Button(this);rmOv.setAllCaps(false);styleBtn(rmOv,false);rmOv.setText("شيل الطبقة");
   LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(0,dp(44),1);op.setMargins(dp(4),0,dp(4),dp(4));
   ovRow.addView(addOv,op);ovRow.addView(rmOv,new LinearLayout.LayoutParams(op));
   addOv.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("video/*").addCategory(Intent.CATEGORY_OPENABLE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivityForResult(i,OVERLAY);});
   rmOv.setOnClickListener(v->{if(lanes.isEmpty()){status.setText("مفيش مسار يتشال.");return;}int ri=Math.max(0,Math.min(laneSel,lanes.size()-1));VideoLanes.remove(lanes,ri);laneSel=Math.max(0,Math.min(laneSel,lanes.size()-1));syncLanes();discardOutput();updateOverlayInfo();status.setText(lanes.isEmpty()?"اتشال المسار. التصدير هيرجع فيديو واحد.":"اتشال المسار. باقي "+TrimBar.ar(String.valueOf(lanes.size()))+".");});}
  overlayInfo=text("",13,0xff94a3b8);box.addView(overlayInfo);updateOverlayInfo();
  box.addView(text("كل مسار بيبدأ من مكان المؤشر على التايم لاين، وطوله بطول الفيديو اللي تختاره لحد آخر المقطع. اسحب بلوك أي مسار على الشريط لتغيير بدايته. الحد 3 مسارات",12,0xff94a3b8));
  {LinearLayout links=new LinearLayout(this);links.setOrientation(LinearLayout.HORIZONTAL);box.addView(links);
   int[] targets={12,8,9,5,11};String[] labels={"مقاطع","ماسك","شفافية","سرعة","قوالب"};
   for(int n=0;n<targets.length;n++){final int target=targets[n];TextView chip=text(labels[n],12,0xffC2D0E0);chip.setGravity(Gravity.CENTER);chip.setBackground(roundBg(0xff1B2531));chip.setPadding(0,dp(6),0,dp(6));
    chip.setOnClickListener(v->showPanel(target));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(34),1);lp.setMargins(dp(3),dp(2),dp(3),dp(6));links.addView(chip,lp);}}
  /* العناوين في صف لوحده فوق الخانتين، والـscroll بيقف عليه هو — قبل كده العنوان كان جوه خانة
      والتمرير بيقف على صف الخانات فيقصّه من فوق، فالمستخدم يشوف رقمين بلا عنوان. */
 LinearLayout fieldsHead=new LinearLayout(this);fieldsHead.setOrientation(LinearLayout.HORIZONTAL);box.addView(fieldsHead);
 {TextView hs=text("البداية",15,0xff8FA3B8);hs.setTypeface(null,android.graphics.Typeface.BOLD);fieldsHead.addView(hs,new LinearLayout.LayoutParams(0,-2,1));
  TextView he=text("النهاية",15,0xff8FA3B8);he.setTypeface(null,android.graphics.Typeface.BOLD);fieldsHead.addView(he,new LinearLayout.LayoutParams(0,-2,1));}
 LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);box.addView(row);trimStartRow=row;trimHeadRow=fieldsHead;
  LinearLayout splitRow=new LinearLayout(this);splitRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(splitRow);Button splitBtn=new Button(this);splitBtn.setAllCaps(false);styleBtn(splitBtn,true);splitBtn.setText("✂  قسّم هنا");splitBtn.setOnClickListener(v->splitHere());Button delSeg=new Button(this);delSeg.setAllCaps(false);styleBtn(delSeg,false);delSeg.setText("احذف الجزء ده");delSeg.setOnClickListener(v->deleteSegment());{LinearLayout.LayoutParams sp1=new LinearLayout.LayoutParams(0,dp(48),1);sp1.setMargins(dp(4),0,dp(4),dp(4));splitRow.addView(splitBtn,sp1);splitRow.addView(delSeg,new LinearLayout.LayoutParams(sp1));}splitUndo=text("",14,0xff67e8f9);splitUndo.setOnClickListener(v->{if(!splits.isEmpty()){splits.remove(splits.size()-1);refreshSegment();status.setText("اتشال آخر قسم.");}});box.addView(splitUndo);
  LinearLayout moveRow=new LinearLayout(this);moveRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(moveRow);Button mvA=new Button(this);mvA.setAllCaps(false);styleBtn(mvA,false);mvA.setText("قدّم الجزء ▶");mvA.setOnClickListener(v->moveClip(-1));Button mvB=new Button(this);mvB.setAllCaps(false);styleBtn(mvB,false);mvB.setText("◀ أخّر الجزء");mvB.setOnClickListener(v->moveClip(1));{LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(0,dp(44),1);mp.setMargins(dp(4),0,dp(4),dp(4));moveRow.addView(mvA,mp);moveRow.addView(mvB,new LinearLayout.LayoutParams(mp));}clipInfo=text("",13,0xff94a3b8);box.addView(clipInfo);
  LinearLayout setRow=new LinearLayout(this);setRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(setRow);holeBtn=button("",box);holeBtn.setOnClickListener(v->holeClick());holeUndo=button("",box);holeUndo.getLayoutParams().height=dp(40);holeUndo.setOnClickListener(v->holeUndoClick());holeBtn.getLayoutParams().height=dp(44);holeInfo=text("",13,0xff94a3b8);box.addView(holeInfo);updateHoleUi();
  silenceSpin=setting(box,"حذف السكتات — الحساسية",new String[]{"منخفضة","متوسطة","عالية"});silenceSpin.setSelection(1);
  silenceBtn=button("احذف السكتات",box);silenceBtn.setOnClickListener(v->runSilenceCuts());
  silenceInfo=text("بيدوّر على الوقفات الأطول من 0.4 ثانية في المقطع المفتوح ويشيلها. المعاينة بتتخطّاها والتصدير بيشيلها.",13,0xff94a3b8);box.addView(silenceInfo);
  Button setS=new Button(this);setS.setAllCaps(false);styleBtn(setS,false);setS.setText("قص البداية هنا");setS.setOnClickListener(v->{if(duration>0)start.setText(seconds(Math.min(lastHeadMs,Math.max(0,bar.endMs()-100))));commitTrim();updateTrimInfo();status.setText("تم: الفيديو هيبدأ من ثانية "+start.getText()+".");});
  Button setE=new Button(this);setE.setAllCaps(false);styleBtn(setE,false);setE.setText("قص النهاية هنا");setE.setOnClickListener(v->{if(duration>0)end.setText(seconds(Math.max(lastHeadMs,bar.startMs()+100)));commitTrim();updateTrimInfo();status.setText("تم: الفيديو هينتهي عند ثانية "+end.getText()+".");});
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(44),1);bp.setMargins(dp(4),0,dp(4),dp(4));setRow.addView(setS,bp);setRow.addView(setE,new LinearLayout.LayoutParams(bp));
  trimInfo=text("",15,0xff67e8f9);box.addView(trimInfo);box.addView(text("اسحب الشريط لحد المكان اللي عايزه (الخط الأبيض في النص)، وبعدين اضغط «قص البداية هنا» أو «قص النهاية هنا». أو اكتب الثواني:",13,0xff94a3b8));
  start=field("البداية بالثواني",row,false);end=field("النهاية بالثواني",row,false);
 box=panels[3];
  box.addView(text("فلاتر (أنماط الألوان)",14,0xffcbd5e1));
  { String[] fn=new String[FILTERS.length];for(int n=0;n<fn.length;n++)fn[n]=(String)FILTERS[n][0];filter=pickRow(box,fn,null,null,()->{applyFilterPreview();updateFilterCardSelection();if(!exporting&&!saving)discardOutput();}); }
  hideChipStrip(filterChips);buildFilterPreviewRow(box);
  box.addView(text("قوالب جاهزة (فلتر + نمط كابشن + أبعاد)",14,0xffcbd5e1));
  { String[] tn=new String[TEMPLATES.length];for(int n=0;n<tn.length;n++)tn[n]=(String)TEMPLATES[n][0];tplPick=pickRow(box,tn,null,null,()->{});
    tplApply=new Runnable(){public void run(){}}; }
  hideChipStrip(tplChips);buildTemplateCoverRow(box);
  for(int n=0;n<TEMPLATES.length;n++){final int tn=n;tplChips[n].setBackground(roundBg(0xff334155));tplChips[n].setOnClickListener(v->applyTemplate(tn));}
  box.addView(text("الفلتر بيظهر في المعاينة تقريبًا، وبيتطبّق بدقة في الملف المُصدَّر بالدقة اللي تختارها في إعدادات التصدير.",13,0xff94a3b8));
  box.addView(text("تعديل الصورة (بيتطبّق في الملف المُصدَّر)",14,0xffcbd5e1));
  adjBLabel=text("السطوع: 0",13,0xffcbd5e1);box.addView(adjBLabel);
  adjBBar=new android.widget.SeekBar(this);adjBBar.setMax(200);adjBBar.setProgress(100);box.addView(adjBBar,new LinearLayout.LayoutParams(-1,dp(34)));
  adjCLabel=text("التباين: 0",13,0xffcbd5e1);box.addView(adjCLabel);
  adjCBar=new android.widget.SeekBar(this);adjCBar.setMax(200);adjCBar.setProgress(100);box.addView(adjCBar,new LinearLayout.LayoutParams(-1,dp(34)));
  adjSLabel=text("التشبع: 100٪",13,0xffcbd5e1);box.addView(adjSLabel);
  adjSBar=new android.widget.SeekBar(this);adjSBar.setMax(200);adjSBar.setProgress(100);box.addView(adjSBar,new LinearLayout.LayoutParams(-1,dp(34)));
  android.widget.SeekBar.OnSeekBarChangeListener adjListener=new android.widget.SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(android.widget.SeekBar sb,int v,boolean fromUser){adjB=adjBBar.getProgress()-100;adjC=adjCBar.getProgress()-100;adjS=adjSBar.getProgress();applyPreviewColor();
    adjBLabel.setText("السطوع: "+arabicNumber(adjB));adjCLabel.setText("التباين: "+arabicNumber(adjC));adjSLabel.setText("التشبع: "+arabicNumber(adjS)+"٪");
    if(fromUser&&!exporting&&!saving)discardOutput();}
   public void onStartTrackingTouch(android.widget.SeekBar sb){}
   public void onStopTrackingTouch(android.widget.SeekBar sb){}};
  adjBBar.setOnSeekBarChangeListener(adjListener);adjCBar.setOnSeekBarChangeListener(adjListener);adjSBar.setOnSeekBarChangeListener(adjListener);applyPreviewColor();
  TextView adjReset=text("إرجاع التعديل للحالة الأصلية",13,0xff00D8F0);adjReset.setPadding(dp(4),dp(8),dp(4),dp(8));
  adjReset.setOnClickListener(v->{adjBBar.setProgress(100);adjCBar.setProgress(100);adjSBar.setProgress(100);discardOutput();status.setText("اتشال تعديل الصورة.");});box.addView(adjReset);
  box.addView(text("السطوع والتباين من -100 لـ100، والتشبع من 0 (أبيض وأسود) لـ200٪. القيم بتتحفظ مع المشروع وبتتطبق في التصدير.",12,0xff94a3b8));
 box=panels[1];
  fontFiles=CaptionStyles.FONT_FILES;fontLabels=new String[fontFiles.length+1];fontLabels[0]="حسب النمط";for(int n=0;n<fontFiles.length;n++)fontLabels[n+1]=CaptionStyles.FONT_NAMES[n];
  modelBox=new LinearLayout(this);modelBox.setOrientation(LinearLayout.VERTICAL);final LinearLayout capBox=box;box=modelBox;
  modelStatus=text(modelReadyText(),14,0xff67e8f9);box.addView(modelStatus);
  Button autoDl=button("تحميل ملف الكابشن — محتاج إنترنت مرة واحدة",box);autoDl.setOnClickListener(v->importSpeechModel(null));
  Button downloadModel=button("أو: فتح مصدر الملف في المتصفح",box);
  downloadModel.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin")));}catch(Exception e){modelStatus.setText("تعذر فتح المتصفح. افتح رابط الملف المرسل لك.");}});
  importModel=button("اختيار ملف ggml-tiny.bin من التنزيلات",box);
  importModel.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivityForResult(i,MODEL);});
  downloadModel.setVisibility(View.GONE);importModel.setVisibility(View.GONE);{Button more=button("طرق تانية للتحميل",box);more.setOnClickListener(v->{int vis=downloadModel.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE;downloadModel.setVisibility(vis);importModel.setVisibility(vis);});}
  modelProgress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);modelProgress.setMax(100);modelProgress.setVisibility(View.GONE);box.addView(modelProgress,new LinearLayout.LayoutParams(-1,dp(12)));
  box.addView(text("مفيش رفع للصوت. سيب الشاشة مفتوحة أثناء التحميل.",13,0xff94a3b8));
  box=capBox;box.addView(modelBox);modelBox.setVisibility(ModelStore.ready(getFilesDir(),ModelStore.chosen(this))?View.GONE:View.VISIBLE);
  // The recogniser used to be Arabic only, which turned any other language into gibberish. The user picks:
  // Arabic (the default, his content is Arabic), English, or auto, where the recogniser decides for itself.
  box.addView(text("لغة الكلام في الفيديو",15,0xffcbd5e1));
  asrLangSpin=setting(box,"لغة الكلام في الفيديو",new String[]{"عربي","إنجليزي","تلقائي"});
  asrLangSpin.setSelection(0);
  // small is the default since 26 Dec: base broke letters on a known recitation (9 of 15, run 51988380142).
  // Each size says its own size before it starts, so the download is never a surprise.
  asrQualitySpin=setting(box,"جودة الكابشن",new String[]{"عادي (148 ميجا)","أعلى (488 ميجا)"});
  asrQualitySpin.setSelection(getSharedPreferences("asr",0).getBoolean("highQuality",true)?1:0);
  asrQualitySpin.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(android.widget.AdapterView<?> p){}
   public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){
    boolean high=pos==1;if(getSharedPreferences("asr",0).getBoolean("highQuality",true)==high)return;
    getSharedPreferences("asr",0).edit().putBoolean("highQuality",high).apply();
    if(modelStatus!=null)modelStatus.setText(modelReadyText());
    if(modelBox!=null)modelBox.setVisibility(ModelStore.ready(getFilesDir(),ModelStore.chosen(MainActivity.this))?View.GONE:View.VISIBLE);
    setReady(source!=null);
   }});
  transcribe=button("1) ولّد الكابشن تلقائي",box);
  box.addView(text("بيشتغل على الموبايل بدون إنترنت، حتى 60 ثانية. راجع الكلام، خصوصًا القرآن والأسماء.",13,0xfffcd34d));
  captionReview=new EditText(this);captionReview.setTextColor(Color.WHITE);captionReview.setTextSize(16);captionReview.setGravity(Gravity.TOP);captionReview.setMinLines(2);captionReview.setMaxLines(6);captionReview.setHint("2) الكابشن هيظهر هنا. صحّح الكلام لو فيه غلط (سطر لكل جزء)");captionReview.setHintTextColor(0xff94a3b8);box.addView(captionReview);
  transcribe.setOnClickListener(v->transcribe());
  box.addView(text("3) اختار نمط الكابشن",15,0xffcbd5e1));
  { String[] pn=new String[CaptionStyles.ALL.length];Typeface[] pf=new Typeface[pn.length];int[] pc=new int[pn.length];for(int n=0;n<pn.length;n++){pn[n]=CaptionStyles.ALL[n].name;pf[n]=faceFor(CaptionStyles.ALL[n].font);pc[n]=CaptionStyles.ALL[n].color;}capPreset=pickRow(box,pn,pf,pc,()->{refreshCaptionPreview();refreshTitlePreview();if(!exporting&&!saving)discardOutput();}); }
  box.addView(text("4) الخط (العربي)",15,0xffcbd5e1));
  { Typeface[] ff=new Typeface[fontLabels.length];for(int n=1;n<ff.length;n++)ff[n]=faceFor(fontFiles[n-1]);fontPicker=pickRow(box,fontLabels,ff,null,()->{refreshCaptionPreview();refreshTitlePreview();if(!exporting&&!saving)discardOutput();}); }
  box.addView(text("الكابشن بيظهر على الفيديو في المعاينة بنفس النمط والخط. تظليل الكلمة الحالية تقديري (بيتوزع على وقت السطر).",13,0xff94a3b8));
 {Button modelToggle=button("إعداد ملف الكابشن (مرة واحدة)",box);modelToggle.setOnClickListener(v->modelBox.setVisibility(modelBox.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));}
 box=panels[2];
  {TextView cap=text("كابشن تلقائي (على الموبايل)",13,0xff00D8F0);cap.setPadding(dp(4),dp(8),dp(4),dp(8));cap.setOnClickListener(v->showPanel(1));box.addView(cap);}
  titleText=new EditText(this);titleText.setTextColor(Color.WHITE);titleText.setTextSize(18);titleText.setHint("اكتب العنوان هنا (يظهر في التصدير فقط)");titleText.setHintTextColor(0xff94a3b8);titleText.setMaxLines(3);titleText.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(180)});box.addView(titleText);
  box.addView(text("التوقيت بالثواني من بداية الجزء المقصوص. النهاية فاضية = لآخر الجزء.",13,0xff94a3b8));
  LinearLayout titleRow=new LinearLayout(this);titleRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(titleRow);titleStart=field("بداية العنوان",titleRow);titleEnd=field("نهاية العنوان",titleRow);titleStart.setText("0");
  inlineSettings=true;titleSize=setting(box,"حجم",new String[]{"صغير","متوسط","كبير"});titleSize.setSelection(1);
  titleColor=setting(box,"لون",new String[]{"أبيض","أصفر","سماوي"});
  titlePosition=setting(box,"مكان",new String[]{"أعلى","الوسط","أسفل"});inlineSettings=false;
  titleBackground=new CheckBox(this);titleBackground.setText("خلفية داكنة للعنوان");titleBackground.setTextColor(Color.WHITE);titleBackground.setChecked(true);box.addView(titleBackground);
  titleBackground.setOnCheckedChangeListener((b,checked)->{if(!exporting&&!saving)discardOutput();});
  /* The keys a person can actually set: put the playhead where the title should look a certain way, set
     the place and the size, press the button. Two keys make a movement; one key is a title that does not
     move, and no keys at all is the plain title. */
  LinearLayout keyRow=new LinearLayout(this);keyRow.setOrientation(LinearLayout.HORIZONTAL);box.addView(keyRow);
  Button keyAdd=new Button(this);keyAdd.setAllCaps(false);styleBtn(keyAdd,false);keyAdd.setText("مفتاح هنا");keyRow.addView(keyAdd);
  keyLabel=text("مفاتيح: 0",13,0xff9A9A9A);keyLabel.setPadding(dp(8),0,dp(8),0);keyRow.addView(keyLabel);
  Button keyDel=new Button(this);keyDel.setAllCaps(false);styleBtn(keyDel,false);keyDel.setText("امسح المفتاح");keyRow.addView(keyDel);
  keyAdd.setOnClickListener(v->{addTitleKey();});
  keyDel.setOnClickListener(v->{removeTitleKey();});
 box=panels[4];
  preview=button("معاينة الجزء المحدد",box);export=button("تصدير الفيديو",box);styleBtn(export,true);
  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);progress.setVisibility(View.GONE);box.addView(progress,new LinearLayout.LayoutParams(-1,dp(12)));
  /* The number goes next to the bar, not only in the banner: the eye waits on the bar, and the banner can be
     clipped by the status bar (it was, in the 20:00 screenshot). */
  progressLabel=text("",14,0xff67e8f9);progressLabel.setMaxLines(2);progressLabel.setVisibility(View.GONE);progressLabel.setTag("export-progress");box.addView(progressLabel);
  save=button("حفظ نسخة MP4",box);styleBtn(save,true);save.setVisibility(View.GONE);cancel=button("إلغاء التصدير",box);cancel.setVisibility(View.GONE);
  box.addView(text("البداية دي لفيديو واحد. الماسك وإزالة الخلفية والدمج لسه مش موجودين. الكابشن والفلتر محتاجين اختبار فعلي.",13,0xff94a3b8));
  preview.setOnClickListener(v->preview());export.setOnClickListener(v->export());
  buildExportSheet();save.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("video/mp4").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"edited-video.mp4");startActivityForResult(i,SAVE);});
  cancel.setOnClickListener(v->cancelExport());setReady(false);
 showPanel(0);
  status.setText("اختار فيديو من معرضك، والملف الأصلي مش هيتغير.");
  /* The moment the finger lifts the still must match the clock: during the drag the picture is the nearest
   keyframe, which on a long GOP sat 3 s behind the clock (00:23 on screen with the frame's own 20). */
  /* The throttled still scheduled during the drag fires after the finger is up and takes the sequence number,
     so the exact frame queued before it was dropped by the seq guard and the keyframe stayed on screen
     (run 52313765583: "frame at 23869 ms exact=true" logged, no "decoded ... exact=true"). Cancelling the
     pending one is what lets the exact frame win. */
  bar.setScrubEndListener(ms->{lastExactMs=ms;pendingThumbMs=-1;if(source==null||exporting)return;showFrame(ms,true);});
  bar.setScrubListener(ms->{android.util.Log.i("MOOCUTMEASURE","PREVIEW scrub ms="+ms);lastScrubMs=ms;lastHeadMs=ms;refreshSegment();refreshCaptionPreview();refreshTitlePreview();if(source==null||exporting)return;video.pause();previewing=false;seekPreviewThrottled(ms);thumb.setVisibility(View.VISIBLE);showFrameThrottled(ms);if(!handleDrag)timecode.setText(clockLine(ms));});
  bar.setListener((s0,e0,movedStart,fin)->{
   handleDrag=!fin;
   // the two time fields are only written when the drag ends: writing them on every move fired
   // several text watchers per frame, each one parsing the range again
   if(fin){syncing=true;start.setText(seconds(s0));end.setText(seconds(e0));syncing=false;}
   if(trimInfo!=null)trimInfo.setText("الجزء المختار: من "+seconds(s0)+" إلى "+seconds(e0)+" ثانية ("+seconds(e0-s0)+" ثانية)");
   /* أثناء السحب المشغل بيتحرك على وقت المقبض نفسه: الـ300 مللي اللي كان بيتساب قبل نهاية
      الاختيار كانت بتخلي شريحة الموضع على الشريط تقرا 0:19 والساعة 00:20 في نفس الصورة.
      الـ300 مللي بترجع وقت ما الإصبع يرفع بس (تحت). */
   seekPreviewThrottled(fin?(movedStart?s0:Math.max(s0,e0-300)):(movedStart?s0:Math.min(e0,Math.max(0,duration-1))));bar.setPlayhead(movedStart?s0:e0);
   /* While a handle is being dragged the clock has to show the handle's own time, and the moment the finger
      lifts it goes back to the playhead's. Both numbers come from one place now: the drag used to leave the
      clock on a value that disagreed with the handle it had just placed (00:17 against 18.0 s). */
   if(!fin)lastHeadMs=movedStart?s0:e0;
   if(!video.isPlaying()){thumb.setVisibility(View.VISIBLE);showFrameThrottled(movedStart?s0:Math.max(s0,e0-300));}
   /* الساعة والمختار لازم يقروا نفس الثانية بعد ما الإصبع يتشال كمان: كان بعد الرفع بيرجع للـfloor
      (00:23) والمختار بيقول 24.0 — نفس التناقض اللي التست شافه على الجهاز. */
   /* الساعة تفضل على وقت المقبض نفسه بعد رفع الإصبع كمان: كانت بترجع لـlastHeadMs (موضع المشغل)،
      والمشغل بيتأخر عن المقبض ١٠٠–٢٠٠٠ مللي بسبب الـthrottle، فالسطر كان يقول 00:15 والمختار 16.0.
      التلات تستات بتقارن الرقمين في نفس السطر، والحق معاهم. */
   timecode.setText(clockLine(movedStart?s0:e0,true));
   if(fin)commitTrim();});
  Button notices=button("الخطوط والمكتبات وتراخيصها",box);notices.setOnClickListener(v->showLicenses());
  android.text.TextWatcher invalidate=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){if(!exporting&&!saving)discardOutput();}public void afterTextChanged(android.text.Editable e){}};
  android.text.TextWatcher spanW=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}public void onTextChanged(CharSequence a,int b,int c,int d){}public void afterTextChanged(android.text.Editable e){updateTitleSpan();}};titleText.addTextChangedListener(spanW);titleStart.addTextChangedListener(spanW);titleEnd.addTextChangedListener(spanW);start.addTextChangedListener(spanW);end.addTextChangedListener(spanW);
  titleText.addTextChangedListener(invalidate);titleStart.addTextChangedListener(invalidate);titleEnd.addTextChangedListener(invalidate);
  start.addTextChangedListener(invalidate);end.addTextChangedListener(invalidate);
  android.text.TextWatcher toBar=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){}public void afterTextChanged(android.text.Editable e){if(syncing||duration<=0)return;try{TrimRange r=TrimRange.parse(start.getText().toString(),end.getText().toString(),duration);bar.setRange(r.startMs,r.endMs);}catch(Exception ignored){}updateTrimInfo();}};start.addTextChangedListener(toBar);end.addTextChangedListener(toBar);captionReview.addTextChangedListener(invalidate);
  android.widget.AdapterView.OnItemSelectedListener changed=new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){if(!exporting&&!saving)discardOutput();}};titleSize.setOnItemSelectedListener(changed);speedSpin.setOnItemSelectedListener(changed);speedSpin.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){if(!exporting&&!saving)discardOutput();applySpeedToPreview();}});volSpin.setOnItemSelectedListener(changed);ratioSpin.setOnItemSelectedListener(changed);rotSpin.setOnItemSelectedListener(changed);
 android.widget.AdapterView.OnItemSelectedListener frameChanged=new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){if(!exporting&&!saving)discardOutput();applyFrameShape();}};
 ratioSpin.setOnItemSelectedListener(frameChanged);rotSpin.setOnItemSelectedListener(frameChanged);qualSpin.setOnItemSelectedListener(changed);titleColor.setOnItemSelectedListener(changed);titlePosition.setOnItemSelectedListener(changed);filter.setOnItemSelectedListener(changed);fontPicker.setOnItemSelectedListener(changed);
  if(state!=null){titleText.setText(state.getString("title",""));titleStart.setText(state.getString("titleStart","0"));titleEnd.setText(state.getString("titleEnd",""));titleSize.setSelection(state.getInt("titleSize",1));titleColor.setSelection(state.getInt("titleColor",0));titlePosition.setSelection(state.getInt("titlePosition",0));titleBackground.setChecked(state.getBoolean("titleBg",true));}
  if(state!=null&&state.getString("source")!=null){load(Uri.parse(state.getString("source")),state.getString("start"),state.getString("end"));}
  if(state==null)handleOpenIntent(getIntent());
 }
 /** Opens a video handed over by another app (Gallery "open with"/share), so a clip can go straight into the editor. */
 private void handleOpenIntent(Intent it){if(it==null)return;String a=it.getAction();
  if(!Intent.ACTION_VIEW.equals(a)&&!Intent.ACTION_SEND.equals(a))return;
  Uri u=it.getData();
  if(u==null){Object ex=it.getParcelableExtra(Intent.EXTRA_STREAM);if(ex instanceof Uri)u=(Uri)ex;}
  if(u==null)return;
  try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Throwable ignored){}
  load(u,null,null);
  // debug builds only: a demo Arabic title so an automated screenshot can show the title on real footage
  final String demo=it.getStringExtra("mt_demo_title");
  if(demo!=null&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed()||titleText==null)return;titleText.setText(demo);final int te=it.getIntExtra("mt_demo_title_end",0);if(te>0){titleStart.setText("0");titleEnd.setText(String.valueOf(te));}updateTitleSpan();refreshCaptionPreview();refreshTitlePreview();showPanel(2);},5000);
  // debug builds only: pick a fade mode so an automated export can be checked for a real fade in the file
  final String demoOverlayUri=it.getStringExtra("mt_demo_overlay_uri");
  if(demoOverlayUri!=null&&!demoOverlayUri.isEmpty()&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed())return;lanes.clear();lanes.add(new VideoLanes.Lane(demoOverlayUri,it.getIntExtra("mt_demo_overlay_start",0),1500,0));laneSel=0;syncLanes();android.util.Log.i("MOOCUTLANE","overlay from uri "+demoOverlayUri);},8000);
  final String demoCues=it.getStringExtra("mt_demo_cues");
  if(demoCues!=null&&!demoCues.isEmpty()&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed())return;
    try{cues.clear();int n=0;for(String part:demoCues.split("\\|")){String[] ab=part.split(",");cues.add(new CaptionOverlay.Cue(Long.parseLong(ab[0].trim()),Long.parseLong(ab[1].trim()),"سطر "+(++n)));}captionStart=0;captionEnd=duration;syncCueBlocks();StringBuilder sb=new StringBuilder();for(CaptionOverlay.Cue c:cues){if(sb.length()>0)sb.append('\n');sb.append(c.text);}captionReview.setText(sb.toString());android.util.Log.i("MOOCUTCUES","blocks="+cues.size());}catch(Exception e){android.util.Log.e("MOOCUTCUES","parse",e);}},10000);
  final String demoMusic=it.getStringExtra("mt_demo_music_uri");
  if(demoMusic!=null&&!demoMusic.isEmpty()&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed())return;music=Uri.parse(demoMusic);musicName="نغمة تجربة";musicStartMs=it.getIntExtra("mt_demo_music_start",0);updateMusicInfo();android.util.Log.i("MOOCUTAUDIO","music from uri start="+musicStartMs);},9000);
  // debug builds only: a list of lanes "uri@startMs,lenMs;..." so an emulator run can fill the strip
  // and prove that one more than the cap is refused instead of replacing a lane that is already there
  final String demoLanes=it.getStringExtra("mt_demo_lanes");
  if(demoLanes!=null&&!demoLanes.isEmpty()&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed())return;
    lanes.clear();boolean refused=false;
    for(String part:demoLanes.split(";")){String[] laneParts=part.split("@");if(laneParts.length<2)continue;String[] sl=laneParts[1].split(",");if(sl.length<2)continue;
      try{VideoLanes.Lane l=new VideoLanes.Lane(laneParts[0].trim(),Long.parseLong(sl[0].trim()),Long.parseLong(sl[1].trim()),0);
        if(!VideoLanes.add(lanes,l)){refused=true;break;}}catch(Exception ignored){}}
    laneSel=0;syncLanes();updateOverlayInfo();
    status.setText(refused?VideoLanes.fullText()+" — شيل واحد الأول.":"المسارات: "+TrimBar.ar(String.valueOf(lanes.size()))+".");
    android.util.Log.i("MOOCUTLANE","demo lanes="+lanes.size()+" refused="+refused);},8000);
  if(it.getStringExtra("mt_key_title")!=null&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)keyTitleDemo=true;
  final int demoOverlay=it.getIntExtra("mt_demo_overlay",-1);
  if(demoOverlay>0&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed()||source==null)return;lanes.clear();lanes.add(new VideoLanes.Lane(source.toString(),0,demoOverlay,(long)(duration*0.6)));laneSel=0;syncLanes();android.util.Log.i("MOOCUTLANE","overlay set "+demoOverlay+"ms");},8000);
  final int demoSplit=it.getIntExtra("mt_demo_split",-1);
  if(demoSplit>0&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed()||bar==null)return;lastHeadMs=demoSplit;bar.setPlayhead(demoSplit);splitHere();},7000);
  final int demoFilter=it.getIntExtra("mt_demo_filter",-1);
  if(demoFilter>=0&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed()||filter==null)return;filter.setSelection(Math.max(0,Math.min(filter.getCount()-1,demoFilter)));},5500);
  final int demoFade=it.getIntExtra("mt_demo_fade",-1);
  if(demoFade>=0&&(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(isDestroyed()||fadeSpin==null)return;fadeSpin.setSelection(Math.min(2,demoFade));},6000);}
 private Button topExport; private boolean inlineSettings=false;
 private TextView panelTitle,panelOk; private LinearLayout homeScreen,toolBarWrap,panelSheet; android.widget.ScrollView panelScroll; android.view.View trimStartRow,trimHeadRow; private Button changeBtn,closeBtn;
 private SeekBar opacityBar; private TextView opacityLabel; private int opacityPct=100;
 private SeekBar featherBar; private TextView featherLabel; private int featherPct=30;
 private SeekBar maskSizeBar; private TextView maskSizeLabel,maskKeyLabel; private int maskScalePct=100;
 private android.widget.Switch bgSwitch; private Spinner bgColorSpin; private SeekBar bgTolBar; private TextView bgTolLabel,bgInfo;
 private android.widget.Switch bgPerson; private CutoutOverlay cutout; private TextView chromaKeyLabel;
 String lastExportError="";
 private final java.util.ArrayList<Integer> segClip=new java.util.ArrayList<>();
 /** Sound effects placed on the project: {atMs (Long), name (String)}. */
 private final java.util.ArrayList<Object[]> sfx=new java.util.ArrayList<>(); private LinearLayout sfxItems; private TextView sfxHead; private TextView sfxCount; private boolean revReady=false; private java.util.List<java.io.File[]> revFrames=new java.util.ArrayList<>(); private float revFps=30f; private int pendingTemplate=-1; private String projectId=null; private String projectName=""; private ProjectStore.Project pendingRestore; private LinearLayout projectList; private EditText searchBox; private ToolIcon[] homeTabs; private int pendingPanel=-1; private TextView projHead; private final java.util.HashMap<String,android.graphics.Bitmap> thumbCache=new java.util.HashMap<>(); private final java.util.concurrent.ExecutorService thumbExec=java.util.concurrent.Executors.newSingleThreadExecutor(); private final Runnable saveTask=()->saveProject();
 void bgInfo(){if(bgInfo==null)return;if(bgPerson!=null&&bgPerson.isChecked()){bgInfo.setText("بيحدد الشخص في الفيديو ويسيب الباقي أسود. بيشتغل على الموبايل من غير إنترنت ومن غير رفع. بيظهر في الملف المُصدَّر، ومش شغال مع تقسيم أو ترتيب أو تغيير سرعة لسه.");return;}boolean on=bgSwitch!=null&&bgSwitch.isChecked();bgInfo.setText(on?"الخلفية اللي بنفس اللون هتتحول لأسود في الملف المُصدَّر. لو اللون مش موحّد، زوّد «قوة الإزالة» شوية أو غيّر لون الخلفية. بتظهر على الصورة اللي واقف عليها في المعاينة، ومش أثناء التشغيل. «مفتاح هنا» بيسجّل قوة الإزالة عند رأس التشغيل، ومفتاحين بيخلّوا الإزالة تقوى أو تضعف مع الوقت.":"فعّل الخلفية لو عايز تشيل لون واحد منها وتخلي مكانه أسود. بيشتغل على الخلفية الموحّدة زي شاشة خضراء أو حيطة بلون واحد. تحديد الشخص بالذكاء الاصطناعي لسه مش موجود.");}
 private Spinner setting(LinearLayout box,String label,String[] values){final boolean inl=inlineSettings;if(!inl)box.addView(text(label,14,0xffcbd5e1));final TextView[] chips=new TextView[values.length];
  final Spinner sp=new Spinner(this){@Override public void setSelection(int pos){super.setSelection(pos);for(int k=0;k<chips.length;k++)if(chips[k]!=null)styleChip(chips[k],k==pos);if(settingHook!=null)settingHook.run();}};
  sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values));
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);if(inl){TextView lb=text(label,13,0xffcbd5e1);row.addView(lb,new LinearLayout.LayoutParams(dp(64),-2));}
  for(int k=0;k<values.length;k++){final int kk=k;TextView c=new TextView(this);c.setText(values[k]);c.setTextSize(14);c.setGravity(Gravity.CENTER);c.setSingleLine(true);c.setPadding(dp(4),0,dp(4),0);chips[k]=c;styleChip(c,k==0);c.setOnClickListener(v->sp.setSelection(kk));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(38),1);lp.setMargins(dp(3),dp(inl?2:4),dp(3),dp(inl?2:6));row.addView(c,lp);}
  box.addView(row,new LinearLayout.LayoutParams(-1,-2));return sp;}
 private void styleChip(TextView c,boolean on){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(20));g.setColor(on?0xff00D8F0:0xff1E2733);c.setBackground(g);c.setTextColor(on?0xff0f172a:Color.WHITE);}
 private EditText field(String label,LinearLayout parent){return field(label,parent,true);}
 private EditText field(String label,LinearLayout parent,boolean withLabel){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(4),0,dp(4),0);parent.addView(c,p);if(withLabel){TextView lab=text(label,15,0xff8FA3B8);lab.setTypeface(null,android.graphics.Typeface.BOLD);c.addView(lab);}EditText e=new EditText(this);e.setTextColor(Color.WHITE);e.setSingleLine(true);e.setInputType(8194);e.setTextDirection(View.TEXT_DIRECTION_LTR);e.setMinHeight(dp(40));c.addView(e);return e;}
 private void setReady(boolean yes){boolean editable=!exporting&&!transcribing&&!saving&&!importing&&!combining;for(View control:new View[]{titleText,titleStart,titleEnd,titleSize,titleColor,titlePosition,titleBackground})control.setEnabled(editable);preview.setEnabled(yes&&!exporting&&!transcribing&&!saving&&!importing);transcribe.setEnabled(yes&&ModelStore.ready(getFilesDir(),ModelStore.chosen(this))&&!exporting&&!transcribing&&!saving&&!importing);importModel.setEnabled(!exporting&&!transcribing&&!saving&&!importing);fontPicker.setEnabled(!exporting&&!transcribing&&!saving&&!importing);captionReview.setEnabled(!exporting&&!transcribing&&!saving&&!importing);export.setEnabled(yes&&!exporting&&!transcribing&&!saving&&!importing);bar.setEnabled(yes&&!exporting&&!transcribing&&!saving&&!importing);start.setEnabled(yes&&!exporting&&!transcribing&&!saving&&!importing);end.setEnabled(yes&&!exporting&&!transcribing&&!saving&&!importing);choose.setEnabled(!exporting&&!transcribing&&!saving&&!importing);filter.setEnabled(!exporting&&!transcribing&&!saving&&!importing);}
 /** Frames per second of a video file, or 0 when the container does not say. */
 private float fpsOf(Uri u){android.media.MediaExtractor ex=new android.media.MediaExtractor();try{ex.setDataSource(getApplicationContext(),u,null);for(int t=0;t<ex.getTrackCount();t++){android.media.MediaFormat f=ex.getTrackFormat(t);String mime=f.getString(android.media.MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("video/")&&f.containsKey(android.media.MediaFormat.KEY_FRAME_RATE))return f.getInteger(android.media.MediaFormat.KEY_FRAME_RATE);}return 0f;}catch(Exception e){return 0f;}finally{try{ex.release();}catch(Exception ignored){}}}
 private String seconds(long ms){return arDigits(String.format(Locale.US,"%.3f",ms/1000.0));}
 private int loadId=0; private Thread loadThread;
 /** Reads the clip's own audio in the background so its waveform can be drawn on the timeline. */
 void scanWave(final Uri u,final long dur){bar.setWave(null,0);bar.setNoAudio(false);if(u==null||dur<=0)return;new Thread(()->{try{probeAudioTrack(u);}catch(Exception ignored){}float[] lv=null;try{lv=AudioScan.levels(this,u,0,dur);}catch(Exception ignored){}final float[] f=lv;runOnUiThread(()->{if(isDestroyed()||source!=u||bar==null)return;if(f==null||f.length==0){bar.setNoAudio(true);return;}if(f!=null&&f.length>0){float mn=0f,mx=-200f;for(float z:f){if(z<mn)mn=z;if(z>mx)mx=z;}StringBuilder sb=new StringBuilder("n="+f.length+" min="+Math.round(mn)+" max="+Math.round(mx)+" first50:");for(int i=0;i<Math.min(50,f.length);i++)sb.append(' ').append(Math.round(f[i]));android.util.Log.i("MOOCUTWAVE",sb.toString());bar.setWave(f,dur);}});},"wave").start();}
 void load(Uri uri,String oldStart,String oldEnd){
  if(exporting||saving||transcribing||importing||combining){status.setText("استنى لحد ما العملية الحالية تخلص، وبعدها اختار الفيديو.");return;}
  final int id=++loadId;if(loadThread!=null)loadThread.interrupt();
  status.setText("جاري فتح الفيديو…");
  loadThread=new Thread(()->{
   MediaMetadataRetriever m=new MediaMetadataRetriever();long dur=0;String vw=null,vh=null;String err=null;
   try{m.setDataSource(this,uri);String d=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);if(d==null)err="الملف مفيهوش مدة فيديو واضحة. جرّب ملف MP4 تاني.";else{dur=Long.parseLong(d.trim());if(dur<100)err="الفيديو قصير جدًا أو مش مقروء.";}vw=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);vh=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);}
   catch(SecurityException e){err="مفيش صلاحية لقراءة الملف. اختاره تاني من «التنزيلات» أو «المعرض».";}
   catch(Exception e){err="مش قادر أفتح الفيديو ده. جرّب ملف MP4 قصير تاني.";}
   finally{try{m.release();}catch(Exception ignored){}}
   final long fd=dur;final String fw=vw,fh=vh,fe=err;
   runOnUiThread(()->{
    if(id!=loadId||isDestroyed())return;
    if(fe!=null){status.setText(fe+(source!=null?" الفيديو اللي قبله لسه مفتوح.":""));return;}
    if(source!=null){video.pause();previewing=false;}
    final long duration0=fd;final String vw0=fw,vh0=fh;duration=duration0;
    try{
   clips.clear();clips.add(new Clips.Clip(uri,duration0,""));clipSel=0;
   splits.clear();order.clear();holes.clear();holeStart=-1;cues.clear();captionReview.setText("");captionStart=-1;captionEnd=-1;
   openClip(0);
   start.setText(oldStart==null?seconds(0):oldStart);end.setText(oldEnd==null?seconds(duration):oldEnd);
   try{TrimRange r0=TrimRange.parse(start.getText().toString(),end.getText().toString(),duration);bar.setRange(r0.startMs,r0.endMs);bar.setPlayhead(r0.startMs);lastHeadMs=r0.startMs;}catch(Exception ignored){}
   metadata.setText("المدة "+clockMs(duration)+" • المقاس "+"\u2066"+(vw0==null?"?":vw0)+"×"+(vh0==null?"?":vh0)+"\u2069");
   /* The row's own line has the margin's width only: the short side and a "p" is what fits and it is the
      same word the export sheet uses. The full size stays on the metadata line above. */
   if(bar!=null&&vw0!=null&&vh0!=null){
    try{bar.setSourceSize(Math.min(Integer.parseInt(vw0.trim()),Integer.parseInt(vh0.trim()))+"p");}catch(Exception ignored){}
   }
   status.setText("اسحب المقبضين على الشريط لتحديد الجزء، وبعدها اضغط معاينة.");
   updateTrimInfo();discardOutput();setReady(true);resetHistory();updateHoleUi();
   if(pendingRestore!=null){ProjectStore.Project pr=pendingRestore;pendingRestore=null;applyRestore(pr);}
   if(pendingTemplate>=0){int pt=pendingTemplate;pendingTemplate=-1;applyTemplate(pt);}
   if(pendingPanel>=0){int pp=pendingPanel;pendingPanel=-1;showPanel(pp);}
    }catch(Exception e){status.setText("حصل خطأ أثناء فتح الفيديو. جرّب فيديو تاني.");}
   });
  },"load-video");loadThread.start();
 }
 private TrimRange range(){try{return TrimRange.parse(start.getText().toString(),end.getText().toString(),duration);}catch(Exception e){status.setText("راجع الوقت: البداية من صفر، والنهاية بعدها وفي حدود مدة الفيديو. أقل جزء 0.1 ثانية.");return null;}}
 private void preview(){TrimRange r=range();if(r==null)return;playingRange=r;previewing=true;video.seekTo((int)r.startMs);video.start();handler.removeCallbacks(playTick);handler.post(playTick);handler.removeCallbacks(previewTick);handler.postDelayed(previewTick,50);status.setText("معاينة الجزء المحدد. التصدير هو المرجع النهائي لتوقيت القص.");}
 private final Runnable previewTick=new Runnable(){public void run(){if(!previewing)return;bar.setPlayhead(video.getCurrentPosition());if(video.getCurrentPosition()>=playingRange.endMs){video.pause();previewing=false;}else handler.postDelayed(this,50);}};
 /** Current edit state as a project, or null when there is nothing worth saving yet. */
 /** Package-private for the device test: a test that filled the panel's lists itself would stay green while
  *  the file lost them, so the test has to run the app's own save. */
 ProjectStore.Project snap(){
  if(source==null||duration<=0||pendingRestore!=null)return null;
  saveSelClip();
  ProjectStore.Project p=new ProjectStore.Project();
  if(projectId==null)projectId=java.util.UUID.randomUUID().toString().substring(0,8);
  p.id=projectId;
  if(projectName==null||projectName.isEmpty())projectName=nextProjectName();p.name=projectName;
  p.uri=source.toString();
  p.musicUri=music==null?"":music.toString();p.musicStartMs=musicStartMs;
  p.lanes.clear();p.lanes.addAll(lanes);
  p.durationMs=duration;p.startMs=bar.startMs();p.endMs=bar.endMs();
  if(clips.size()>1||anyClipVolume())p.clipsJson=clipsJson();
  p.splits.addAll(splits);p.holes.addAll(holes);p.order.addAll(order);
  for(CaptionOverlay.Cue c:cues){p.cues.add(new long[]{c.startMs,c.endMs});p.cueText.add(c.text);}
  p.opacityPct=opacityPct;p.featherPct=featherPct;p.maskScalePct=maskScalePct;p.filterPos=filter.getSelectedItemPosition();p.adjB=adjB;p.adjC=adjC;p.adjS=adjS;p.fitPos=fitPos;p.transitionPos=transitionPos;p.transitionMs=transitionMs;p.stickersJson=stickersJson();p.maskPos=maskSpin.getSelectedItemPosition();
  p.asrLangPos=asrLangSpin==null?0:asrLangSpin.getSelectedItemPosition();
  p.speedPos=speedSpin.getSelectedItemPosition();p.volPos=volSpin.getSelectedItemPosition();
  p.ratioPos=ratioSpin.getSelectedItemPosition();p.rotPos=rotSpin.getSelectedItemPosition();p.qualPos=qualSpin.getSelectedItemPosition();p.fpsPos=fpsSpin==null?0:fpsSpin.getSelectedItemPosition();p.qualLevel=qualLevelSpin==null?0:qualLevelSpin.getSelectedItemPosition();
  p.titleText=titleText.getText().toString();p.titleStart=titleStart.getText().toString();p.titleEnd=titleEnd.getText().toString();
  p.titleSize=titleSize.getSelectedItemPosition();p.titleColor=titleColor.getSelectedItemPosition();p.titlePos=titlePosition.getSelectedItemPosition();p.titleBg=titleBackground.isChecked();
  p.bgOn=bgSwitch!=null&&bgSwitch.isChecked();p.bgColorPos=bgColorSpin==null?0:bgColorSpin.getSelectedItemPosition();p.bgTolPct=bgTolBar==null?35:bgTolBar.getProgress();p.bgPersonOn=bgPerson!=null&&bgPerson.isChecked();
  p.musicVolPos=musicVol==null?1:musicVol.getSelectedItemPosition();p.fadePos=fadeSpin==null?0:fadeSpin.getSelectedItemPosition();
  p.titlePlaceKeys=Keyframes.toText(titleKeys);p.titleScaleKeys=Keyframes.toText(titleScaleKeys);p.titleAlphaKeys=Keyframes.toText(titleAlphaKeys);p.maskFeatherKeys=Keyframes.toText(maskFeatherKeys);p.maskScaleKeys=Keyframes.toText(maskScaleKeys);p.chromaTolKeys=Keyframes.toText(chromaTolKeys);
  return p;
 }
 /** Put one of the drawn stickers on the selected part of the timeline. */
 void addSticker(int shape){
  TrimRange r=range();
  if(r==null||source==null){status.setText("افتح فيديو الأول، وبعدها حط الملصق.");return;}
  int[] colors={0xFFFFD54F,0xFFFF6B81,0xFF7DD3FC,0xFF6EE7B7,0xFFFFE082,0xFFE9D5FF,0xFF00D8F0,0xFFFF8A65};
  stickers.add(new StickerOverlay(shape,colors[Math.max(0,Math.min(colors.length-1,shape))],stickerPos,stickerSize,r.startMs,r.endMs));
  discardOutput();updateStickerCount();
  status.setText("اتحط ملصق «"+StickerShape.NAMES[shape]+"» على الجزء المحدد، وهيظهر في الملف المُصدَّر.");
 }
 private String stickersJson(){
  org.json.JSONArray arr=new org.json.JSONArray();
  for(StickerOverlay st:stickers){try{arr.put(new org.json.JSONObject().put("s",st.shape()).put("c",st.color()).put("p",st.position()).put("z",(double)st.sizeFraction()).put("a",st.startMs()).put("b",st.endMs()));}catch(Exception ignored){}}
  return arr.toString();
 }
 private void restoreStickers(String json){
  stickers.clear();
  if(json!=null&&!json.isEmpty()){
   try{org.json.JSONArray arr=new org.json.JSONArray(json);
    for(int i=0;i<arr.length();i++){org.json.JSONObject o=arr.getJSONObject(i);
     stickers.add(new StickerOverlay(o.optInt("s"),o.optInt("c",0xFFFFD54F),o.optInt("p"),(float)o.optDouble("z",0.18),o.optLong("a"),o.optLong("b")));}
   }catch(Exception ignored){}
  }
  updateStickerCount();
 }
 private void updateStickerCount(){if(stickerCount!=null)stickerCount.setText(stickers.isEmpty()?"مفيش ملصقات على المشروع.":"ملصقات على المشروع: "+stickers.size());}
 private TextView stickerCount;
 /** Arabic-Indic digits for the adjust labels. */
 /** أرقام لاتينية زي ما محمود طلب. كانت بتحوّل الرقم لعربي-هندي وبتكتب السالب بفاصلة
  *  عشرية عربية؛ بقت String.valueOf عادي. */
 private String arabicNumber(int n){return String.valueOf(n);}
 private void scheduleSave(){if(handler==null)return;handler.removeCallbacks(saveTask);handler.postDelayed(saveTask,800);}
 void saveProject(){ProjectStore.Project p=snap();if(p==null)return;ProjectStore.save(this,p);if(homeScreen.getVisibility()==View.VISIBLE)renderProjects();}
 /** The home screen list of saved projects. */
 void renderProjects(){
  if(projectList==null)return;
  projectList.removeAllViews();
  java.util.ArrayList<ProjectStore.Project> all=ProjectStore.list(this);
  String qs=searchBox==null?"":searchBox.getText().toString().trim().toLowerCase();if(!qs.isEmpty()){for(java.util.Iterator<ProjectStore.Project> it=all.iterator();it.hasNext();)if(!it.next().name.toLowerCase().contains(qs))it.remove();}
  if(projHead!=null)projHead.setText(all.isEmpty()?"مشاريعي":"مشاريعي ("+all.size()+")");
  if(all.isEmpty()&&!qs.isEmpty()){TextView t=text("مفيش مشروع بالاسم ده.",12,0xff7C8CA0);t.setGravity(Gravity.CENTER);t.setPadding(dp(8),dp(20),dp(8),dp(10));projectList.addView(t);return;}
  if(all.isEmpty()){LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER_HORIZONTAL);android.graphics.drawable.GradientDrawable cg2=new android.graphics.drawable.GradientDrawable();cg2.setCornerRadius(dp(16));cg2.setColor(0xff14181F);card.setBackground(cg2);card.setPadding(dp(18),dp(22),dp(18),dp(18));ToolIcon ni=new ToolIcon(this,ToolIcon.TRIM,"",0);ni.setBare(true);ni.setGlyphColor(0xff2B3947);ni.setIconScale(1.6f);ni.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);card.addView(ni,new LinearLayout.LayoutParams(dp(70),dp(56)));TextView t=text("لسه مفيش مشاريع",13,0xffC2D0E0);t.setTypeface(Typeface.DEFAULT_BOLD);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(6),0,0);card.addView(t);TextView t2=text("اضغط «مشروع جديد»، وأي تعديل بتعمله بيتحفظ لوحده.",11,0xff7C8CA0);t2.setGravity(Gravity.CENTER);t2.setPadding(0,dp(4),0,dp(12));card.addView(t2);Button go=button("مشروع جديد +",card);styleBtn(go,true);go.setOnClickListener(v->pickVideo());LinearLayout.LayoutParams cl=new LinearLayout.LayoutParams(-1,-2);cl.setMargins(dp(8),dp(10),dp(8),dp(30));projectList.addView(card,cl);return;}
  int cw=(getResources().getDisplayMetrics().widthPixels-dp(14*2)-dp(6*4))/2;
  for(int i=0;i<all.size();i+=2){
   LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
   for(int k=0;k<2;k++){
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(cw,-2);cp.setMargins(dp(6),dp(6),dp(6),dp(6));
    if(i+k>=all.size()){row.addView(new View(this),cp);continue;}
    row.addView(projectCard(all.get(i+k),cw),cp);
   }
   projectList.addView(row,new LinearLayout.LayoutParams(-1,-2));
  }
 }
 private String nextProjectName(){int mx=0;for(ProjectStore.Project q:ProjectStore.list(this)){String nm=q.name==null?"":q.name;if(nm.startsWith("مشروع ")){String d=nm.substring(6).trim();StringBuilder sb=new StringBuilder();for(char ch:d.toCharArray()){if(ch>='0'&&ch<='9')sb.append((char)('0'+(ch-'0')));else if(ch>='0'&&ch<='9')sb.append(ch);else{sb.setLength(0);break;}}if(sb.length()>0&&sb.length()<6)mx=Math.max(mx,Integer.parseInt(sb.toString()));}}StringBuilder out=new StringBuilder();for(char ch:String.valueOf(mx+1).toCharArray())out.append((char)('0'+(ch-'0')));return "مشروع "+out;}
 void armTemplate(int n){pendingTemplate=n;pendingPanel=-1;}
 void armTool(int panel){pendingPanel=panel;pendingTemplate=-1;}
 /** A small square card for the three-across tools grid on the home screen. */

 private static int[][] concat(int[][] a,int[][] b){int[][] r=new int[a.length+b.length][];System.arraycopy(a,0,r,0,a.length);System.arraycopy(b,0,r,a.length,b.length);return r;}
 private static String[] concatStr(String[] a,String[] b){String[] r=new String[a.length+b.length];System.arraycopy(a,0,r,0,a.length);System.arraycopy(b,0,r,a.length,b.length);return r;}
 /** Latest videos from the phone gallery, so a new project can start without leaving home. */
 private void buildRecentRow(LinearLayout parent){
  java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();
  java.util.ArrayList<android.graphics.Bitmap> thumbs=new java.util.ArrayList<>();
  try{
   android.database.Cursor cur=getContentResolver().query(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
     new String[]{android.provider.MediaStore.Video.Media._ID},null,null,
     android.provider.MediaStore.Video.Media.DATE_ADDED+" DESC");
   if(cur!=null){
    while(cur.moveToNext()&&uris.size()<10){
     long id=cur.getLong(0);
     Uri u=android.content.ContentUris.withAppendedId(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id);
     uris.add(u);
    }
    cur.close();
   }
  }catch(Throwable ignored){}
  if(uris.isEmpty())return;
  LinearLayout head=new LinearLayout(this);head.setOrientation(LinearLayout.HORIZONTAL);head.setGravity(Gravity.CENTER_VERTICAL);head.setPadding(dp(18),dp(12),dp(18),dp(4));
  TextView th=text("آخر فيديوهاتك من المعرض",13,0xffF2F3F5);th.setTypeface(Typeface.DEFAULT_BOLD);head.addView(th,new LinearLayout.LayoutParams(0,-2,1));
  parent.addView(head);
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
  LinearLayout strip=new LinearLayout(this);strip.setOrientation(LinearLayout.HORIZONTAL);strip.setPadding(dp(14),0,dp(14),dp(6));
  final int tw=dp(96),thh=dp(72);
  for(int k=0;k<uris.size();k++){
   final Uri u=uris.get(k);
   ImageView iv=new ImageView(this);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
   android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setCornerRadius(dp(10));bg.setColor(0xff1C1D21);iv.setBackground(bg);iv.setClipToOutline(true);
   try{
    android.graphics.Bitmap b=null;
    if(android.os.Build.VERSION.SDK_INT>=29)b=getContentResolver().loadThumbnail(u,new android.util.Size(240,240),null);
    if(b!=null)iv.setImageBitmap(b);
   }catch(Throwable ignored){}
   iv.setOnClickListener(v->load(u,null,null));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(tw,thh);lp.setMargins(dp(5),0,dp(5),0);
   strip.addView(iv,lp);
  }
  hs.addView(strip);parent.addView(hs,new LinearLayout.LayoutParams(-1,-2));
 }
 /** Mixes a tool accent into the dark tile so each tool keeps its own colour, like CapCut's tool row. */
 private int blend(int a,int b,float t){int ar=(a>>16)&255,ag=(a>>8)&255,ab=a&255,br=(b>>16)&255,bg=(b>>8)&255,bb=b&255;return 0xff000000|((int)(ar*t+br*(1-t))<<16)|((int)(ag*t+bg*(1-t))<<8)|(int)(ab*t+bb*(1-t));}
 /** Template card with a real cover image from assets/templates (generated gradients, no third-party photos). */
 private android.graphics.Bitmap coverBitmap(int idx){
  String n="templates/tpl_"+((idx%6)+1)+".jpg";
  try(java.io.InputStream in=getAssets().open(n)){android.graphics.Bitmap b=android.graphics.BitmapFactory.decodeStream(in);if(b!=null)return b;}catch(Throwable ignored){}
  return null;}
 private View coverCard(String title,String sub,int idx,int cw,int h,String tag,Runnable go){
  FrameLayout card=new FrameLayout(this);card.setTag(tag);
  android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(14));g.setColor(0xff171A21);card.setBackground(g);card.setClipToOutline(true);
  android.graphics.Bitmap b=coverBitmap(idx);
  if(b!=null){ImageView iv=new ImageView(this);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setImageBitmap(b);iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);card.addView(iv,new FrameLayout.LayoutParams(-1,-1));}
  View scrim=new View(this);android.graphics.drawable.GradientDrawable sg2=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,new int[]{0xE6000000,0x33000000});scrim.setBackground(sg2);card.addView(scrim,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout tx=new LinearLayout(this);tx.setOrientation(LinearLayout.VERTICAL);tx.setPadding(dp(10),dp(6),dp(10),dp(8));
  TextView n1=text(title,14,Color.WHITE);n1.setTypeface(Typeface.DEFAULT_BOLD);n1.setShadowLayer(dp(3),0,dp(1),0xCC000000);tx.addView(n1);
  TextView n2=text(sub,10,0xffE2E8F0);n2.setMaxLines(1);n2.setShadowLayer(dp(2),0,dp(1),0xCC000000);tx.addView(n2);
  FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);card.addView(tx,tp);
  card.setOnClickListener(v->go.run());return card;}
 /** Horizontal ready-template row on the home screen, so the page does not end in empty space. */
 private void buildTemplateStrip(LinearLayout parent){
  LinearLayout head=new LinearLayout(this);head.setOrientation(LinearLayout.HORIZONTAL);head.setGravity(Gravity.CENTER_VERTICAL);head.setPadding(dp(18),dp(12),dp(18),dp(4));
  TextView th=text("قوالب جاهزة",13,0xffF2F3F5);th.setTypeface(Typeface.DEFAULT_BOLD);head.addView(th,new LinearLayout.LayoutParams(0,-2,1));
  head.addView(text("تظبّط الفلتر والأبعاد",10,0xff7C8CA0));parent.addView(head);
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setPadding(dp(14),0,dp(14),dp(8));
  final int cw=dp(128),chh=dp(170);
  for(int n=0;n<TEMPLATES.length&&n<6;n++){final int tn=n;
   LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(cw,chh);cp.setMargins(dp(5),0,dp(5),0);
   row.addView(coverCard((String)TEMPLATES[tn][0],"فلتر: "+FILTERS[(Integer)TEMPLATES[tn][1]][0],TEMPLATE_COVER[tn]-1,cw,chh,"home-template",()->{armTemplate(tn);pickVideo();}),cp);}
  hs.addView(row);parent.addView(hs,new LinearLayout.LayoutParams(-1,-2));
 }
 private View tileCard(String title,String sub,int[] cols,int cw,int glyph,Runnable go){
  LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setTag("home-tool-card");
  android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(14));g.setColor(0xff1C1D21);card.setBackground(g);card.setClipToOutline(true);
  FrameLayout sw=new FrameLayout(this);android.graphics.drawable.GradientDrawable sg=new android.graphics.drawable.GradientDrawable();sg.setColor(0xff24262C);sw.setBackground(sg);
  ToolIcon gi=new ToolIcon(this,glyph,"",0);gi.setBare(true);gi.setGlyphColor(cols[0]);gi.setIconScale(0.95f);gi.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);sw.addView(gi,new FrameLayout.LayoutParams(dp(62),dp(40),Gravity.CENTER));sg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{blend(cols[0],0xff1C1D21,0.22f),0xff22242A});sw.setBackground(sg);
  card.addView(sw,new LinearLayout.LayoutParams(-1,(int)(cw*0.55f)));
  LinearLayout t=new LinearLayout(this);t.setOrientation(LinearLayout.VERTICAL);t.setPadding(dp(8),dp(5),dp(8),dp(7));
  TextView n=text(title,11,Color.WHITE);n.setTypeface(Typeface.DEFAULT_BOLD);n.setPadding(0,0,0,0);t.addView(n);
  if(sub!=null&&!sub.isEmpty()){TextView s2=text(sub,9,0xff8B95A5);s2.setPadding(0,0,0,0);s2.setMaxLines(1);t.addView(s2);}card.addView(t);
  card.setOnClickListener(v->go.run());return card;
 }
 private View quickCard(String title,String sub,int[] cols,int cw,String tag,int glyph,Runnable go){
  LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setTag(tag);
  android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(12));g.setColor(0xff171A21);card.setBackground(g);card.setClipToOutline(true);
  FrameLayout sw=new FrameLayout(this);android.graphics.drawable.GradientDrawable sg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,cols);sw.setBackground(sg);ToolIcon gi=new ToolIcon(this,glyph,"",0);gi.setBare(true);gi.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);sw.addView(gi,new FrameLayout.LayoutParams(dp(62),dp(40),Gravity.CENTER));card.addView(sw,new LinearLayout.LayoutParams(-1,(int)(cw*0.6f)));
  LinearLayout t=new LinearLayout(this);t.setOrientation(LinearLayout.VERTICAL);t.setPadding(dp(10),dp(6),dp(10),dp(8));
  TextView n=text(title,14,Color.WHITE);n.setTypeface(Typeface.DEFAULT_BOLD);t.addView(n);t.addView(text(sub,10,0xff8B95A5));card.addView(t);
  card.setOnClickListener(v->go.run());return card;
 }
 private View projectCard(final ProjectStore.Project p,int cw){
  LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setTag("project-card");
  android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setCornerRadius(dp(12));g.setColor(0xff171A21);card.setBackground(g);card.setClipToOutline(true);
  FrameLayout imgBox=new FrameLayout(this);card.addView(imgBox,new LinearLayout.LayoutParams(-1,(int)(cw*0.95f)));
  final ImageView img=new ImageView(this);img.setScaleType(ImageView.ScaleType.CENTER_CROP);img.setBackgroundColor(0xff1B2531);imgBox.addView(img,new FrameLayout.LayoutParams(-1,-1));
  long secs=Math.max(0,p.durationMs/1000);TextView badge=text(String.format(java.util.Locale.US,"%d:%02d",secs/60,secs%60),10,Color.WHITE);badge.setPadding(dp(6),dp(2),dp(6),dp(2));badge.setBackground(roundBg(0xaa000000));badge.setTag("duration-badge");
  FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);bp.setMargins(dp(6),dp(6),dp(6),dp(6));imgBox.addView(badge,bp);
  android.graphics.Bitmap cached=thumbCache.get(p.id);
  if(cached!=null)img.setImageBitmap(cached);else thumbExec.execute(()->{try{android.media.MediaMetadataRetriever mr=new android.media.MediaMetadataRetriever();mr.setDataSource(this,Uri.parse(p.uri));android.graphics.Bitmap bm=mr.getFrameAtTime(Math.max(0,p.startMs)*1000L,android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC);mr.release();if(bm!=null){final android.graphics.Bitmap sm=android.graphics.Bitmap.createScaledBitmap(bm,Math.max(2,cw/2),Math.max(2,(int)(cw*0.475f)),true);thumbCache.put(p.id,sm);runOnUiThread(()->img.setImageBitmap(sm));}}catch(Exception ignored){}});
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),dp(6),dp(2),0);
  TextView name=text(p.name,14,Color.WHITE);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);name.setTextSize(12);name.setTypeface(Typeface.DEFAULT_BOLD);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
  final View more=new View(this){final android.graphics.Paint pt=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(android.graphics.Canvas c){pt.setColor(0xffB6C0CE);float cx=getWidth()/2f,cy=getHeight()/2f,r=dp(1.6f);for(int k=-1;k<=1;k++)c.drawCircle(cx,cy+k*dp(5),r,pt);}};more.setContentDescription("خيارات المشروع");more.setTag("project-more");
  more.setOnClickListener(v->{android.widget.PopupMenu pm=new android.widget.PopupMenu(this,more);pm.getMenu().add("حذف المشروع");pm.setOnMenuItemClickListener(it->{ProjectStore.delete(this,p.id);thumbCache.remove(p.id);renderProjects();return true;});pm.show();});
  row.addView(more,new LinearLayout.LayoutParams(dp(30),dp(30)));card.addView(row);
  String when=new java.text.SimpleDateFormat("d/M HH:mm",java.util.Locale.US).format(new java.util.Date(p.updatedAt));
  TextView d=text(when,10,0xff7C8CA0);d.setPadding(dp(10),0,dp(10),dp(8));card.addView(d);
  card.setOnClickListener(v->openProject(p));
  return card;
 }
 /** Reopens a saved project: the video loads first, then its edits are put back. */
 void openProject(ProjectStore.Project p){
  if(exporting||saving||transcribing){status.setText("استنى لحد ما العملية الحالية تخلص.");return;}
  projectId=p.id;projectName=p.name;
  if(p.clipsJson!=null&&!p.clipsJson.isEmpty()&&openProjectClips(p))return;
  pendingRestore=p;
  load(Uri.parse(p.uri),seconds(p.startMs),seconds(p.endMs));
 }
 /** A saved project with more than one clip: put the clip list back, then the rest of the edits. */
 private boolean openProjectClips(ProjectStore.Project p){
  java.util.ArrayList<Clips.Clip> built=new java.util.ArrayList<>();
  try{
   org.json.JSONArray arr=new org.json.JSONArray(p.clipsJson);
   for(int i=0;i<arr.length();i++){
    org.json.JSONObject o=arr.getJSONObject(i);
    Uri u=Uri.parse(o.getString("u"));long d=o.getLong("dur");
    if(u.getPath()==null||!new File(u.getPath()).exists())return false;
    Clips.Clip c=new Clips.Clip(u,d,"مقطع "+(i+1));
    c.inMs=o.optLong("in",0);c.outMs=o.optLong("out",d);c.vol=Math.max(0,Math.min(3,o.optInt("vol",2)));
    org.json.JSONArray sp=o.optJSONArray("splits");if(sp!=null)for(int k=0;k<sp.length();k++)c.splits.add(sp.getLong(k));
    org.json.JSONArray ho=o.optJSONArray("holes");if(ho!=null)for(int k=0;k<ho.length();k++)c.holes.add(new long[]{ho.getJSONArray(k).getLong(0),ho.getJSONArray(k).getLong(1)});
    org.json.JSONArray or=o.optJSONArray("order");if(or!=null)for(int k=0;k<or.length();k++)c.order.add(or.getLong(k));
    built.add(c);
   }
  }catch(Exception e){return false;}
  if(built.isEmpty())return false;
  clips.clear();clips.addAll(built);clipSel=0;
  pendingRestore=null;
  openClip(0);
  applyRestore(p);
  renderClipsPanel();
  status.setText("فتحت المشروع: "+p.name+" • "+clips.size()+" مقاطع. التعديلات رجعت زي ما سيبتها.");
  return true;
 }
 /** The clip list as JSON, so a project with several clips reopens with its clips. */
 /** True when at least one clip has its own volume, so the clip list has to be saved even for one clip. */
 boolean anyClipVolume(){for(Clips.Clip c:clips)if(c.vol!=2)return true;return false;}
 String clipsJson(){
  saveSelClip();
  try{
   org.json.JSONArray arr=new org.json.JSONArray();
   for(Clips.Clip c:clips){
    org.json.JSONObject o=new org.json.JSONObject();
    o.put("u",c.uri.toString());o.put("dur",c.sourceDurationMs);o.put("in",c.inMs);o.put("out",c.outMs);o.put("vol",c.vol);
    org.json.JSONArray sp=new org.json.JSONArray();for(Long v:c.splits)sp.put(v.longValue());o.put("splits",sp);
    org.json.JSONArray ho=new org.json.JSONArray();for(long[] h:c.holes)ho.put(new org.json.JSONArray().put(h[0]).put(h[1]));o.put("holes",ho);
    org.json.JSONArray or=new org.json.JSONArray();for(Long v:c.order)or.put(v.longValue());o.put("order",or);
    arr.put(o);
   }
   return arr.toString();
  }catch(Exception e){return "";}
 }
 /** Puts the saved edits back after the video is loaded. */
 /** Package-private for the same reason: the restore the test runs is the restore a person gets. */
 void applyRestore(ProjectStore.Project p){
  try{
   splits.clear();splits.addAll(p.splits);order.clear();order.addAll(p.order);holes.clear();holes.addAll(p.holes);
   opacityPct=Math.max(0,Math.min(100,p.opacityPct));
   if(opacityBar!=null)opacityBar.setProgress(opacityPct);
   if(opacityLabel!=null)opacityLabel.setText("شفافية المقطع: "+opacityPct+"٪");
   filter.setSelection(p.filterPos);adjB=p.adjB;adjC=p.adjC;adjS=p.adjS;fitPos=p.fitPos;if(fitSpin!=null)fitSpin.setSelection(fitPos);transitionPos=p.transitionPos;transitionMs=p.transitionMs;if(transitionSpin!=null)transitionSpin.setSelection(transitionPos);restoreStickers(p.stickersJson);if(adjBBar!=null){adjBBar.setProgress(adjB+100);adjCBar.setProgress(adjC+100);adjSBar.setProgress(adjS);}maskSpin.setSelection(p.maskPos);applyMaskFeather(p.featherPct);applyMaskScale(p.maskScalePct);if(asrLangSpin!=null)asrLangSpin.setSelection(p.asrLangPos);speedSpin.setSelection(p.speedPos);volSpin.setSelection(p.volPos);
   ratioSpin.setSelection(p.ratioPos);rotSpin.setSelection(p.rotPos);applyFrameShape();applySpeedToPreview();qualSpin.setSelection(p.qualPos);if(fpsSpin!=null)fpsSpin.setSelection(p.fpsPos);if(qualLevelSpin!=null)qualLevelSpin.setSelection(p.qualLevel);
   titleText.setText(p.titleText);titleStart.setText(p.titleStart);titleEnd.setText(p.titleEnd);
   /* The keys come back with the text: a movement the person built is part of the project, not a thing
      that lives only until the screen closes. */
   titleKeys.clear();titleKeys.addAll(Keyframes.fromText(p.titlePlaceKeys));titleScaleKeys.clear();titleScaleKeys.addAll(Keyframes.fromText(p.titleScaleKeys));titleAlphaKeys.clear();titleAlphaKeys.addAll(Keyframes.fromText(p.titleAlphaKeys));maskFeatherKeys.clear();maskFeatherKeys.addAll(Keyframes.fromText(p.maskFeatherKeys));maskScaleKeys.clear();maskScaleKeys.addAll(Keyframes.fromText(p.maskScaleKeys));chromaTolKeys.clear();chromaTolKeys.addAll(Keyframes.fromText(p.chromaTolKeys));updateChromaKeyLabel();updateKeyLabel();updateMaskKeyLabel();refreshMask();refreshTitlePreview();
   titleSize.setSelection(p.titleSize);titleColor.setSelection(p.titleColor);titlePosition.setSelection(p.titlePos);titleBackground.setChecked(p.titleBg);
   /* The background removal and the audio choices go back with the rest: turning the colour removal on and
      finding it off after reopening means the export silently keeps the background the person removed. */
   if(bgPerson!=null)bgPerson.setChecked(p.bgPersonOn);
   if(bgSwitch!=null)bgSwitch.setChecked(p.bgOn);
   if(bgColorSpin!=null)bgColorSpin.setSelection(p.bgColorPos);
   if(bgTolBar!=null)bgTolBar.setProgress(p.bgTolPct);
   if(bgTolLabel!=null)bgTolLabel.setText("قوة الإزالة: "+p.bgTolPct+"٪");
   if(musicVol!=null)musicVol.setSelection(p.musicVolPos);
   if(fadeSpin!=null)fadeSpin.setSelection(p.fadePos);
   bgInfo();
   cues.clear();for(int i=0;i<p.cues.size();i++)cues.add(new CaptionOverlay.Cue(p.cues.get(i)[0],p.cues.get(i)[1],p.cueText.get(i)));
   captionStart=0;captionEnd=bar.endMs();
   if(!p.musicUri.isEmpty()){music=Uri.parse(p.musicUri);musicName="ملف محفوظ في المشروع";musicStartMs=p.musicStartMs;updateMusicInfo();}
   lanes.clear();lanes.addAll(p.lanes);laneSel=0;if(bar!=null)bar.setLanes(currentLanes(),duration);updateOverlayInfo();
   if(p.endMs>p.startMs){bar.setRange(p.startMs,p.endMs);bar.setPlayhead(p.startMs);lastHeadMs=p.startMs;}
   refreshSegment();updateHoleUi();updateTitleSpan();updateTrimInfo();applyFilterPreview();showFrame(lastHeadMs);
   status.setText("فتحت المشروع: "+p.name+". التعديلات رجعت زي ما سيبتها.");
  }catch(Exception ignored){}
 }
/** Entry point from the export button: the person cutout is computed first, then the export runs. */
 /** The export button opens the export settings first; the sheet's confirm button starts the export. */
 private void export(){
  if(source==null||exporting||saving||transcribing||importing)return;
  if(exportSheet!=null){exportSheet.setVisibility(View.VISIBLE);return;}
  exportNow();
 }
 private int exportFps=0;
 /** Frame dropping goes last so it sees the final frames, after every filter and overlay. */
 private java.util.List<androidx.media3.common.Effect> withFrameDrop(java.util.List<androidx.media3.common.Effect> list){java.util.List<androidx.media3.common.Effect> r=new java.util.ArrayList<>(list);if(exportFps>0)r.add(androidx.media3.effect.FrameDropEffect.createDefaultFrameDropEffect(exportFps));return r;}
 void setExportForTest(int res,int fps,int level){qualSpin.setSelection(res);fpsSpin.setSelection(fps);qualLevelSpin.setSelection(level);}
 String exportSettingsForTest(){return qualSpin.getSelectedItemPosition()+","+fpsSpin.getSelectedItemPosition()+","+qualLevelSpin.getSelectedItemPosition();}
 void showExportSheetForTest(){if(exportSheet!=null)exportSheet.setVisibility(View.VISIBLE);}
 void buildExportSheet(){
  exportSheet=new LinearLayout(this);exportSheet.setOrientation(LinearLayout.VERTICAL);exportSheet.setBackgroundColor(0xff0f172a);exportSheet.setPadding(dp(14),dp(14),dp(14),dp(14));
  exportSheet.addView(text("إعدادات التصدير",17,Color.WHITE));
  // 1080p is the default: the person this is built for does not open the export sheet, and a 720p
   // default means the first video he makes comes out soft without him knowing why.
   qualSpin=setting(exportSheet,"الدقة",new String[]{"480p","720p","1080p"});qualSpin.setSelection(2);
  // Frame rate and compression quality did not change the exported file in emulator tests, so they are not offered. The spinners stay at "original"/"auto" and are not shown.
  LinearLayout hiddenBox=new LinearLayout(this);
  fpsSpin=setting(hiddenBox,"الفريمات",new String[]{"الأصلي","24","25","30"});
  qualLevelSpin=setting(hiddenBox,"جودة الضغط",new String[]{"تلقائي","عالي","متوسط","منخفض"});
  exportSheet.addView(text("الصيغة: MP4 (H.264 + AAC) — ثابتة. الدقة العالية بتاخد وقت أطول. الفريمات وجودة الضغط لسه مش متاحين لأنهم ماتأكدوش.",12,0xff94a3b8));
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
  Button cancelBtn=button("إلغاء",row);cancelBtn.setOnClickListener(v->exportSheet.setVisibility(View.GONE));
  Button go=button("تجهيز الفيديو المقصوص",row);styleBtn(go,true);go.setOnClickListener(v->{exportSheet.setVisibility(View.GONE);exportNow();});
  LinearLayout.LayoutParams half=new LinearLayout.LayoutParams(0,dp(50),1f);half.setMargins(dp(3),dp(8),dp(3),0);
  cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(0,dp(50),1f));((LinearLayout.LayoutParams)cancelBtn.getLayoutParams()).setMargins(dp(3),dp(8),dp(3),0);
  go.setLayoutParams(new LinearLayout.LayoutParams(0,dp(50),1f));((LinearLayout.LayoutParams)go.getLayoutParams()).setMargins(dp(3),dp(8),dp(3),0);
  exportSheet.addView(row,new LinearLayout.LayoutParams(-1,-2));
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2);lp.gravity=Gravity.BOTTOM;
  contentBox.addView(exportSheet,lp);exportSheet.setVisibility(View.GONE);
 }
 private void exportNow(){
  if(bgPerson!=null&&bgPerson.isChecked()&&source!=null){
   if(!holes.isEmpty()||!splits.isEmpty()||reordered()){status.setText("إزالة الخلفية بالذكاء الاصطناعي مش شغالة مع تقسيم أو ترتيب لسه. رجّعهم الأول.");return;}
   if(bar.endMs()-bar.startMs()>60000){status.setText("إزالة الخلفية بالذكاء الاصطناعي محدودة بأول دقيقة من الفيديو.");return;}
   final long from=bar.startMs(),to=bar.endMs();
   status.setText("بحسب إزالة الخلفية على الموبايل... استنى شوية.");
   progress.setVisibility(View.VISIBLE);progress.setIndeterminate(true);setReady(false);
   new Thread(()->{
    try{
     final CutoutOverlay built=CutoutOverlay.build(getApplicationContext(),source,from,to);
     runOnUiThread(()->{progress.setVisibility(View.GONE);setReady(source!=null);cutout=built;startExportNow();});
    }catch(final Exception e){
     runOnUiThread(()->{progress.setVisibility(View.GONE);setReady(source!=null);status.setText("إزالة الخلفية بالذكاء الاصطناعي مشتغلتش ("+e.getMessage()+"). جرّب فيديو فيه شخص واضح، أو استخدم إزالة لون الخلفية.");});
    }
   }).start();
   return;
  }
  startExportNow();
 }
 static String sizeText(long b){return b>=1048576?String.format(java.util.Locale.US,"%.1f MB",b/1048576.0):Math.max(1,b/1024)+" KB";}
 /** The length of the project, in milliseconds of the exported file. */
 private long compositionMs;
 private void startExportNow(){
  TrimRange r=range();if(r==null||source==null)return;
  compositionMs=r.endMs-r.startMs;
  if(!cues.isEmpty()){String[] lines=captionReview.getText().toString().split("\\n",-1);if(lines.length!=cues.size()){status.setText("خلي نفس عدد سطور الكابشن. عدّل الكلام من غير إضافة أو حذف سطور.");return;}for(int i=0;i<lines.length;i++)cues.get(i).text=lines[i].trim();}
  TrimRange titleRange=null;String heading=titleText.getText().toString().trim();
  if(!heading.isEmpty()){try{titleRange=TrimRange.parse(titleStart.getText().toString(),titleEnd.getText().toString().trim().isEmpty()?seconds(r.endMs-r.startMs):titleEnd.getText().toString(),r.endMs-r.startMs);}catch(Exception e){status.setText("راجع توقيت العنوان: من صفر لحد مدة الجزء المقصوص، والنهاية بعد البداية.");return;}}
  video.pause();previewing=false;discardOutput();
  output=new File(getCacheDir(),"export-"+System.currentTimeMillis()+".mp4");
   float[] speeds={0.5f,1f,1.5f,2f};final float userSp=speedPrepassDone?1f:speeds[speedSpin.getSelectedItemPosition()];
   // media3's speed effect stalls the encoder (muxer error 7002) whenever an overlay shares the export. So a caption or title with a speed change is exported in two passes: pass 1 draws everything at 1x, pass 2 only changes the speed of that finished file.
   /* Two passes for every speed export was tried and did not help: with twoPass forced on, the same
      ten second window at 2x still ended in 7002 (run 51298246234, log "twoPass=true"), so the stall is
      inside the speed effect itself and not in what shares the composition. Until a speed route is found
      that finishes on this device, the two-pass cost is not paid for every speed export. */
   boolean anyReversed=false;for(Clips.Clip rc0:clips)if(rc0.reversed)anyReversed=true;
   if(userSp!=1f&&(Clips.totalHoldMs(clips)>0||anyReversed)){status.setText("التجميد أو العكس مع تغيير السرعة مش مدعومين لسه. رجّع السرعة ١× أو شيلهم.");setReady(true);return;}
   /* A reversed clip is rebuilt from frames, and grabbing them takes real time: it happens on its own thread
      with the reason on screen, then the export starts itself again. */
   boolean anyRev=false;for(Clips.Clip rc:clips)if(rc.reversed)anyRev=true;
   if(anyRev&&!revReady){startReversePrep();return;}
   final boolean twoPass=userSp!=1f&&(!cues.isEmpty()||titleRange!=null);
   final float sp=twoPass?1f:userSp;pass2Speed=twoPass?userSp:0f;pass1Out=null;
  try{
   MediaItem item=new MediaItem.Builder().setUri(source).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(r.startMs).setEndPositionMs(r.endMs).build()).build();
   Transformer.Builder tb=new Transformer.Builder(this).setVideoMimeType(MimeTypes.VIDEO_H264).setAudioMimeType(MimeTypes.AUDIO_AAC);
   try{tb.experimentalSetTrimOptimizationEnabled(false);}catch(Exception ignored){}
   int[] bitrates={0,12000000,8000000,4000000};
   int wanted=bitrates[Math.max(0,Math.min(3,qualLevelSpin==null?0:qualLevelSpin.getSelectedItemPosition()))];
   // Two-pass exports encode twice; pass 1 keeps a high bitrate so the final file does not inherit the loss.
   if(twoPass)wanted=12000000;
   if(wanted>0){try{tb.setEncoderFactory(new androidx.media3.transformer.DefaultEncoderFactory.Builder(this).setRequestedVideoEncoderSettings(new androidx.media3.transformer.VideoEncoderSettings.Builder().setBitrate(wanted).build()).build());}catch(Exception ignored){}}
   transformer=tb.addListener(new Transformer.Listener(){
    @Override public void onCompleted(Composition c,ExportResult result){if(pass2Speed>0){float s2=pass2Speed;pass2Speed=0;startSpeedPass(s2,this);return;}if(pass1Out!=null){pass1Out.delete();pass1Out=null;}clearPrepassTemps();speedPrepassDone=false;prepassSegs=null;cutout=null;exporting=false;transformer=null;progress.setVisibility(View.GONE);if(progressLabel!=null)progressLabel.setVisibility(View.GONE);cancel.setVisibility(View.GONE);setReady(true);save.setVisibility(View.VISIBLE);
    /* The finished file's length is read off the main thread. Same file, same retriever, same key as before:
       the gate has to see the identical number it always saw. If the read fails d stays -1 and the gate
       refuses the file - a failed read must never pass. */
    final java.io.File outFile=output;
    new Thread(()->{
      long len=-1;String err=null;
      try{len=ExportDuration.read(outFile);}catch(Exception e){err=String.valueOf(e);}
      final long dF=len;final String errF=err;
      runOnUiThread(()->{
        if(isDestroyed())return;
        String dur="";final long d=dF;
        if(errF!=null)android.util.Log.i("MOOCUTGATE","export length unreadable: "+errF);
        try{
     /* The export must be the length of the part that was selected. A file that comes out shorter
        is wrong, and a wrong file must never reach the save step. */
     if(!twoPass){long[] laneEnds=new long[lanes.size()];
      for(int li=0;li<lanes.size();li++)laneEnds[li]=lanes.get(li).span(duration)[1]-r.startMs;
      /* The expectation is the timeline that was actually exported, not the trim range: after a split
         and a delete the timeline is shorter than the range, and a 2x speed halves it again. The old
         expectation was the trim range, so a correct 0.580 s file was refused as "expected 4000"
         (run 51008709202) and every cut-and-delete test failed with the app's own gate message. */
      long expect=ExportGate.compositionMs(exportExpectedMs>0?exportExpectedMs:(r.endMs-r.startMs),laneEnds);
      android.util.Log.i("MOOCUTGATE","exportMs="+d+" compositionMs="+expect+" baseMs="+(r.endMs-r.startMs)+" laneEnds="+java.util.Arrays.toString(laneEnds)
        +" r="+r.startMs+".."+r.endMs+" srcDuration="+duration+" bytes="+output.length()+" lanes="+lanes.size()+" cues="+cues.size()+" music="+(music!=null)+" sp="+sp);
      if(!ExportGate.lengthOk(d,expect)){lastExportError="length "+d+" expected "+expect;output.delete();output=null;save.setVisibility(View.GONE);status.setText("الملف المصدَّر مدته "+seconds(d)+" ثانية والمطلوب "+seconds(expect)+" ثانية. اترفض ومش هيتحفظ — جرّب تاني.");return;}}
     dur=" مدة الملف الناتج: "+seconds(d)+" ثانية (الفيديو الأصلي "+seconds(duration)+"). حجم الملف: "+sizeText(output.length())+".";}catch(Exception ignored){}status.setText("التصدير خلص."+dur+" اضغط حفظ نسخة MP4 واختار مكانها. لسه متحفظتش في ملفاتك.");
      });
    },"export-length").start();
  }
    @Override public void onError(Composition c,ExportResult result,ExportException ex){pass2Speed=0;if(pass1Out!=null){pass1Out.delete();pass1Out=null;}clearPrepassTemps();speedPrepassDone=false;prepassSegs=null;lastExportError="onError "+ex.errorCode+" "+ex.getMessage();android.util.Log.e("MOOCUTEXPORT","code="+ex.errorCode+" msg="+ex.getMessage(),ex.getCause()!=null?ex.getCause():ex);cutout=null;exporting=false;transformer=null;discardOutput();progress.setVisibility(View.GONE);cancel.setVisibility(View.GONE);setReady(true);status.setText(ExportHints.message(ex.errorCode));}
   }).build();
   lastExportError="";exporting=true;setReady(true);progress.setProgress(0);progress.setVisibility(View.VISIBLE);cancel.setVisibility(View.VISIBLE);exportStartedMs=System.currentTimeMillis();status.setText("جاري التصدير…");
   if(progressLabel!=null){progressLabel.setVisibility(View.VISIBLE);progressLabel.setText("منقضي 0:00");}
   java.util.List<androidx.media3.common.Effect> effects=new java.util.ArrayList<>();
   int rot=rotSpin.getSelectedItemPosition();if(rot>0)effects.add(new androidx.media3.effect.ScaleAndRotateTransformation.Builder().setRotationDegrees(rot*90f).build());
   float[] ratios={0,9f/16f,1f,16f/9f};int ri=ratioSpin.getSelectedItemPosition();int fitMode=fitPos==1?androidx.media3.effect.Presentation.LAYOUT_SCALE_TO_FIT:androidx.media3.effect.Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP;if(ri>0)effects.add(androidx.media3.effect.Presentation.createForAspectRatio(ratios[ri],fitMode));
   int fpsTarget=new int[]{0,24,25,30}[Math.max(0,Math.min(3,fpsSpin==null?0:fpsSpin.getSelectedItemPosition()))];
   exportFps=fpsTarget;
   int[] heights={480,720,1080};effects.add(androidx.media3.effect.Presentation.createForHeight(heights[Math.max(0,Math.min(2,qualSpin.getSelectedItemPosition()))]));
   java.util.List<androidx.media3.common.audio.AudioProcessor> audio=new java.util.ArrayList<>();
   final boolean fadeAudio=fadeSpin!=null&&fadeSpin.getSelectedItemPosition()==2;
   if(fadeAudio)audio.add(new FadeAudio(r.endMs-r.startMs,Math.max(1,transitionMs)));
   if(userSp!=1f){
    // media3's speed effect stalls the video pipeline on low frame rate sources (15 fps): the export
    // dies with muxer error 7002 after one frame. Refuse with a clear message instead of hanging.
    java.util.LinkedHashSet<Uri> us=new java.util.LinkedHashSet<>();
    for(Clips.Seg sg:projectSegs())us.add(sg.uri);if(source!=null)us.add(source);
    for(Uri uu:us){float f=fpsOf(uu);if(f>0f&&f<24f){cancelExport();status.setText("الفيديو ده "+Math.round(f)+" فريم في التانية، والسرعة مش بتشتغل معاه (التصدير بيفشل). جرّب فيديو 24 فريم أو أكتر، أو صدّر من غير سرعة.");return;}}
   }
   // Pass 1 always renders at 30 fps when two passes are used: the speed effect in pass 2 needs a steady frame rate, and a 15 fps source stalls the pipeline the same way.
   if(twoPass)exportFps=30;
   /* A composition-wide speed effect stops the encoder (7002) once the timeline is long: the same 60 s
      cut exported at 40 s with no speed, and failed at 2x (run 51039269392 / 51039269343). A per-item
      speed effect fails the same way, which is why it was dropped on 6 Dec. So the speed is applied
      BEFORE the composition: every segment is exported on its own at the chosen speed, checked, and
      only then composed, with no speed effect left in the final timeline. */
   /* The speed effect retimes every frame, so a passthrough or a trim-only optimisation can never carry
      it: the file would keep the old timestamps. The re-encode is forced here and trim optimisation is
      switched off explicitly, so 7002 cannot be a "copy path" failure. */
   /* The speed pre-pass is switched off. It fails with 7002 on its own first segment even when that
      segment is two seconds long: emu-one run 51061124092, a 14 s source with a 2..4 s cut at 2x, failed
      inside the pre-pass ("7002 (مقطع 1)"). The size that matters is the length the speed effect runs on
      inside the pre-pass, not the exported length, so there is no length at which this path is safe yet.
      A broken new path must not stand in front of a working one: the export goes straight to the normal
      single/composition path as before. The pre-pass methods stay here for when the cause is found. */
   androidx.media3.common.audio.SpeedProvider prov=null;
   if(sp!=1f){
    prov=new androidx.media3.common.audio.SpeedProvider(){public float getSpeed(long t){return sp;}public long getNextSpeedChangeTimeUs(long t){return androidx.media3.common.C.TIME_UNSET;}};
    }
   int vi=volSpin.getSelectedItemPosition();float[] vols={0f,0.5f,1f,1.5f};
   Clips.Clip only=selClip();int cv0=only==null?2:Math.max(0,Math.min(3,only.vol));float eff0=vols[cv0]*vols[vi];
   if(eff0!=0f&&eff0!=1f){androidx.media3.common.audio.ChannelMixingAudioProcessor mix=new androidx.media3.common.audio.ChannelMixingAudioProcessor();for(int ch=1;ch<=2;ch++)mix.putChannelMixingMatrix(androidx.media3.common.audio.ChannelMixingMatrix.create(ch,ch).scaleBy(eff0));audio.add(mix);}
   {float ef=fpsOf(source!=null?source:projectSegs().isEmpty()?null:projectSegs().get(0).uri);exportFrameMs=ef>0f?(long)Math.ceil(1000f/ef):0;}
   android.util.Log.i("MOOCUTFILTER","export pos="+filter.getSelectedItemPosition()+" name="+FILTERS[Math.max(0,filter.getSelectedItemPosition())][0]+" twoPass="+twoPass);
   {Object[] fo=FILTERS[Math.max(0,filter.getSelectedItemPosition())];
    if((Integer)fo[7]==1)effects.add(androidx.media3.effect.RgbFilter.createGrayscaleFilter());
    else if((Integer)fo[8]==1)effects.add(androidx.media3.effect.RgbFilter.createInvertedFilter());
    else{
     if((Float)fo[1]!=1f||(Float)fo[2]!=1f||(Float)fo[3]!=1f)effects.add(new androidx.media3.effect.RgbAdjustment.Builder().setRedScale((Float)fo[1]).setGreenScale((Float)fo[2]).setBlueScale((Float)fo[3]).build());
     if((Float)fo[4]!=0f)effects.add(new androidx.media3.effect.HslAdjustment.Builder().adjustSaturation((Float)fo[4]).build());
     if((Float)fo[5]!=0f)effects.add(new androidx.media3.effect.Contrast((Float)fo[5]));
     if((Float)fo[6]!=0f)effects.add(new androidx.media3.effect.Brightness((Float)fo[6]));
    }}
   android.util.Log.i("MOOCUTFILTER","effects after filter="+effects.size());
   if(!ColorAdjust.isNeutral(adjB,adjC,adjS))effects.add(new AdjustEffect(adjB,adjC,adjS));
   if(opacityPct<100){float opa=Math.max(0,opacityPct)/100f;effects.add(new androidx.media3.effect.RgbAdjustment.Builder().setRedScale(opa).setGreenScale(opa).setBlueScale(opa).build());}
   if(chromaOnNow()){
    if(chromaTolKeys.isEmpty())effects.add(new ChromaKeyEffect(chromaKeyNow(),chromaToleranceNow()));
    else{effects.add(new KeyChromaEffect(chromaKeyNow(),chromaTolKeys));android.util.Log.i("MOOCUTKEYS","chroma keys from panel="+chromaTolKeys.size()+" strength "+chromaTolKeys.get(0).v+"->"+chromaTolKeys.get(chromaTolKeys.size()-1).v);}
   }
   android.graphics.Typeface face=android.graphics.Typeface.DEFAULT;int f=fontPicker.getSelectedItemPosition();if(f>0)face=android.graphics.Typeface.createFromAsset(getAssets(),"fonts/"+fontFiles[f-1]);CaptionStyles.Preset capStyle=CaptionStyles.ALL[Math.max(0,capPreset.getSelectedItemPosition())];android.graphics.Typeface capFace=f>0?face:faceFor(capStyle.font);
   final java.util.List<Clips.Seg> segs=speedPrepassDone&&prepassSegs!=null?prepassSegs:projectSegs();
   java.util.List<androidx.media3.effect.TextureOverlay> overlays=new java.util.ArrayList<>();
   if(cutout!=null)overlays.add(cutout);
   {int fm=fadeSpin==null?0:fadeSpin.getSelectedItemPosition();if(fm>0){java.util.List<Long> bl=new java.util.ArrayList<>();long cum=0;java.util.List<Clips.Seg> sgs=projectSegs();for(int q=0;q<sgs.size();q++){cum+=(long)(sgs.get(q).lengthMs()*1000L/sp);if(q<sgs.size()-1)bl.add(cum);}if(fm==2){bl.add(0L);bl.add(cum);}
     if(!bl.isEmpty()){long[] ba=new long[bl.size()];for(int q=0;q<ba.length;q++)ba[q]=bl.get(q);overlays.add(new FadeOverlay(ba,Math.max(1,transitionMs)*1000L/2,transitionPos==1?0xFFFFFFFF:0xFF000000));}}}
   if(maskSpin.getSelectedItemPosition()>0){
    if(!maskFeatherKeys.isEmpty()){
     overlays.add(new KeyMaskOverlay(maskSpin.getSelectedItemPosition(),maskFeatherKeys,maskScaleKeys));
     android.util.Log.i("MOOCUTKEYS","mask keys from panel="+maskFeatherKeys.size()+" feather "+maskFeatherKeys.get(0).v+"->"+maskFeatherKeys.get(maskFeatherKeys.size()-1).v+" size "+maskScaleKeys.get(0).v+"->"+maskScaleKeys.get(maskScaleKeys.size()-1).v);
    } else overlays.add(new MaskOverlay(maskSpin.getSelectedItemPosition(),featherPct,maskScaleNow()));
   }
   for(StickerOverlay st:stickers)overlays.add(st);
   if(!cues.isEmpty())overlays.add(new StyledCaptionOverlay(exportCues(),capFace,capStyle));
   if(titleRange!=null){int[] colors={Color.WHITE,0xffffeb3b,0xff67e8f9};float[] sizes={0.8f,1.2f,1.7f},places={0.76f,0,-0.76f};
    CaptionOverlay.Style style=new CaptionOverlay.Style(sizes[titleSize.getSelectedItemPosition()],colors[titleColor.getSelectedItemPosition()],titleBackground.isChecked(),places[titlePosition.getSelectedItemPosition()]);
    if(!titleKeys.isEmpty()){
     /* The keys the person set in the panel, read at every frame of the export by the same arithmetic
        the preview uses, so the movement seen on screen is the movement in the file. */
     overlays.add(new KeyTitleOverlay(heading,face,style,titleRange.startMs,titleRange.endMs,titleKeys,titleScaleKeys,titleAlphaKeys));
     android.util.Log.i("MOOCUTKEYS","title keys from panel="+titleKeys.size()+" span="+(titleRange.endMs-titleRange.startMs)+"ms");
    }else if(keyTitleDemo){
     long span=Math.max(1,titleRange.endMs-titleRange.startMs);
     java.util.List<Keyframes.Key> yk=new java.util.ArrayList<>(),sk=new java.util.ArrayList<>(),ak=new java.util.ArrayList<>();
     Keyframes.add(yk,0,0.60f);Keyframes.add(yk,span,-0.30f);
     Keyframes.add(sk,0,0.65f);Keyframes.add(sk,span,1.35f);
     Keyframes.add(ak,0,0f);Keyframes.add(ak,span*35/100,1f);Keyframes.add(ak,span,0.25f);
     overlays.add(new KeyTitleOverlay(heading,face,style,titleRange.startMs,titleRange.endMs,yk,sk,ak));
     android.util.Log.i("MOOCUTKEYS","title keyframes on: y 0.60->-0.30 scale 0.65->1.35 alpha 0->1->0.25 over "+span+"ms");
    }else{
     overlays.add(new CaptionOverlay(java.util.Collections.singletonList(new CaptionOverlay.Cue(titleRange.startMs,titleRange.endMs,heading)),face,style));
    }
   }
   if(!overlays.isEmpty())effects.add(new androidx.media3.effect.OverlayEffect(overlays));
    boolean anyHoles=false,reord=false;
    for(Clips.Clip cc:clips){if(!cc.holes.isEmpty())anyHoles=true;if(cc.reordered())reord=true;}
    if(segs.isEmpty()){cancelExport();status.setText("مفيش حاجة تتصدّر: المقاطع متشالة أو مقصوصة لصفر. رجّع مقطع أو وسّع القص.");return;}
    /* A project with video lanes must take the composition path even when the base clip is untouched: the
       lane sequences are only built there, so a plain clip with a lane exported the clip alone and dropped
       the lane (run 51269641404: the lane clip never appears in the file). */
    if(segs.size()>1||anyHoles||reord||music!=null||sp!=1f||!lanes.isEmpty()||Clips.totalHoldMs(clips)>0||anyRev||!sfx.isEmpty()){
     java.util.List<EditedMediaItem> items=new java.util.ArrayList<>();
     /* A held frame stops the picture and lets the sound run on: the video becomes its own sequence with the
        still inserted, and the sound keeps its own sequence untouched, so nothing that was said moves. */
     final java.util.List<Object[]> holds=Clips.freezesInExportOrder(clips);
     final boolean videoOnly=!holds.isEmpty()||anyRev;
     int holdIdx=0;long heldOutMs=0;
     java.util.List<EditedMediaItem> audioItems=new java.util.ArrayList<>();
     java.util.List<androidx.media3.effect.TextureOverlay> compOverlays=new java.util.ArrayList<>();
     java.util.List<androidx.media3.common.Effect> itemEffects=new java.util.ArrayList<>(effects);
     if(!overlays.isEmpty())itemEffects.remove(itemEffects.size()-1);
     compOverlays.addAll(overlays);
     for(int si=0;si<segs.size();si++){
      Clips.Seg sg=segs.get(si);
      int segClipIdx=si<segClip.size()?segClip.get(si):-1;
      if(segClipIdx>=0&&clips.get(segClipIdx).reversed){
       java.io.File[] fr=segClipIdx<revFrames.size()?revFrames.get(segClipIdx):null;
       if(fr==null){cancelExport();status.setText("فريمات العكس مش جاهزة. اضغط تصدير تاني.");return;}
       long each=Math.max(20L,(long)Math.round(1000f/revFps));
       for(java.io.File rf:fr){
        MediaItem im=new MediaItem.Builder().setUri(Uri.fromFile(rf)).build();
        items.add(new EditedMediaItem.Builder(im).setDurationUs(each*1000L).setFrameRate(Math.max(1,Math.round(revFps))).setRemoveAudio(true).setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),itemEffects)).build());
       }
       heldOutMs+=each*fr.length;
       android.util.Log.i("MOOCUTREVERSE","reversed clip "+segClipIdx+": "+fr.length+" frames at "+each+" ms");
       continue;
      }
      java.util.List<androidx.media3.common.audio.AudioProcessor> au=new java.util.ArrayList<>();
      int cv=Math.max(0,Math.min(3,sg.vol));float eff=vols[cv]*vols[vi];
      // A muted clip keeps its (silent) audio track: dropping the track makes media3 reject a sequence whose first item has no audio when a later one does ("The preceding MediaItem does not contain any track of type 1", export error 1001).
      float gain=eff==0f?0.0001f:eff;
      if(gain!=1f){androidx.media3.common.audio.ChannelMixingAudioProcessor mx=new androidx.media3.common.audio.ChannelMixingAudioProcessor();for(int ch=1;ch<=2;ch++)mx.putChannelMixingMatrix(androidx.media3.common.audio.ChannelMixingMatrix.create(ch,ch).scaleBy(gain));au.add(mx);}
      if(fadeAudio&&segs.size()>1){int idx=segs.indexOf(sg);boolean in=idx>0||(fadeSpin!=null&&fadeSpin.getSelectedItemPosition()==2);boolean out=idx<segs.size()-1||(fadeSpin!=null&&fadeSpin.getSelectedItemPosition()==2);au.add(new FadeAudio((long)(sg.lengthMs()/sp),Math.max(1,transitionMs),in,out));}
      if(!videoOnly){
       MediaItem mi=new MediaItem.Builder().setUri(sg.uri).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(sg.a).setEndPositionMs(sg.b).build()).build();
       items.add(new EditedMediaItem.Builder(mi).setRemoveAudio(false).setEffects(new Effects(au,itemEffects)).build());
       heldOutMs+=sg.lengthMs();
      }else{
       /* The picture is cut at every hold and the still goes in between: a hold in the middle of a piece has
          to split that piece, or the picture would stand still at the end of it instead of where it was asked. */
       long cur=sg.a;
       while(true){
        long nextAt=-1;int nextIdx=-1;
        for(int k=holdIdx;k<holds.size();k++){
         long off=(Long)holds.get(k)[0];
         if(off>heldOutMs&&off<heldOutMs+(sg.b-cur)){nextAt=cur+(off-heldOutMs);nextIdx=k;break;}
        }
        long partEnd=nextIdx<0?sg.b:nextAt;
        if(partEnd>cur){
         MediaItem mi=new MediaItem.Builder().setUri(sg.uri).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(cur).setEndPositionMs(partEnd).build()).build();
         items.add(new EditedMediaItem.Builder(mi).setRemoveAudio(true).setEffects(new Effects(au,itemEffects)).build());
         heldOutMs+=partEnd-cur;
         cur=partEnd;
        }
        if(nextIdx<0)break;
        Object[] h=holds.get(nextIdx);holdIdx=nextIdx+1;
        long holdMs=(Long)h[1];String still=(String)h[2];
        if(still==null){android.util.Log.w("MOOCUTFREEZE","hold without a still at "+h[0]);continue;}
        MediaItem fm=new MediaItem.Builder().setUri(Uri.fromFile(new java.io.File(still))).build();
        items.add(new EditedMediaItem.Builder(fm).setDurationUs(holdMs*1000L).setFrameRate(30).setRemoveAudio(true).build());
        heldOutMs+=holdMs;
        android.util.Log.i("MOOCUTFREEZE","still "+still+" hold="+holdMs+" at exportMs="+h[0]);
       }
       /* The sound of this piece, untouched, in its own sequence. A piece with no audio track at all is left
          out: a sequence cannot carry an item with no track where the others have one (1001). */
       if(hasAudioTrack(sg.uri)){
        MediaItem am=new MediaItem.Builder().setUri(sg.uri).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(sg.a).setEndPositionMs(sg.b).build()).build();
        audioItems.add(new EditedMediaItem.Builder(am).setRemoveVideo(true).setEffects(new Effects(au,new java.util.ArrayList<androidx.media3.common.Effect>())).build());
       }
      }
     }
     androidx.media3.transformer.EditedMediaItemSequence seq=new androidx.media3.transformer.EditedMediaItemSequence.Builder(items.toArray(new EditedMediaItem[0])).build();
     /* No sound at all (a reversed clip, or every clip muted): there is no audio sequence to build — an empty
        one throws when the export starts — and the composition is asked for a silent track instead. */
     androidx.media3.transformer.EditedMediaItemSequence audioSeq=(videoOnly&&!audioItems.isEmpty())?new androidx.media3.transformer.EditedMediaItemSequence.Builder(audioItems.toArray(new EditedMediaItem[0])).build():null;
     java.util.List<androidx.media3.common.Effect> compEffects=new java.util.ArrayList<>();
     java.util.List<androidx.media3.common.audio.AudioProcessor> compAudio=new java.util.ArrayList<>();
     /* A multi-clip export fades each junction: the end of every segment except the last, and the
        start of every segment except the first. The first and last ends fade only when the chosen
        mode also fades the clip itself. */
     if(fadeAudio){boolean whole=fadeSpin!=null&&fadeSpin.getSelectedItemPosition()==2;}
     // The overlay goes first and the speed change last: drawn in source time the captions land in the right
     // place, and a composition overlay placed after the speed effect makes the muxer fail (7002).
     if(!compOverlays.isEmpty())compEffects.add(new androidx.media3.effect.OverlayEffect(compOverlays));
     if(prov!=null){android.util.Pair<androidx.media3.common.audio.AudioProcessor,androidx.media3.common.Effect> cpr=Effects.createExperimentalSpeedChangingEffect(prov);compAudio.add(cpr.first);compEffects.add(cpr.second);}
     java.util.List<androidx.media3.transformer.EditedMediaItemSequence> seqs=new java.util.ArrayList<>();
     /* The first sequence of a Composition is the one drawn on top (measured in the single-clip path,
        probe 50787063730: base first, nothing in the corner, quadrant diff 4.85; base last, box visible,
        diff 39.23). So the lanes are added BEFORE the base clip here as well. With the base first the
        lane sequences were built and logged and the file still came out as the base alone (run
        51271475362: seqs=2, lane start=1000 end=2000, and no lane pixel anywhere in the export). */
     /* A transparent copy of the base clip, one item, first: the composition takes its length and its
        frame timeline from the first sequence, and a sequence with a single item has no join to lose
        frames at. The lanes and then the base follow; the base sits at the bottom, so a lane drawn
        above it wins, and if the alpha ever stopped working the spacer would draw exactly what the base
        already shows. */
     if(!lanes.isEmpty()){
      java.util.ArrayList<androidx.media3.common.Effect> clear=new java.util.ArrayList<>();
      clear.add(new androidx.media3.effect.AlphaScale(0f));
      MediaItem sp2=new MediaItem.Builder().setUri(source).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder()
        .setStartPositionMs(r.startMs).setEndPositionMs(r.endMs).build()).build();
      seqs.add(new androidx.media3.transformer.EditedMediaItemSequence.Builder(
        new EditedMediaItem.Builder(sp2).setRemoveAudio(true)
          .setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),clear)).build()).build());
     }
     for(int li:VideoLanes.composeOrder(lanes))seqs.add(overlayLane(lanes.get(li),r.startMs));
     seqs.add(seq);
     /* The sound comes after the picture in the list: the first sequence is the one drawn on top, and this
        one carries no video at all. It is the same pieces in the same order, so the sound never moves. */
     if(audioSeq!=null)seqs.add(audioSeq);
     /* Sound effects are their own sequence: an audio track has no gaps, so the space before each effect is
        filled with the silent file and the effect lands exactly on its moment. */
     if(!sfx.isEmpty()){
      java.util.ArrayList<EditedMediaItem> sItems=new java.util.ArrayList<>();
      java.io.File sil=assetToCache("sfx/silence.ogg","silence.ogg");
      if(sil!=null){
       java.util.List<Object[]> ordered=new java.util.ArrayList<>(sfx);
       ordered.sort((x,y)->Long.compare((Long)x[0],(Long)y[0]));
       long cursor=0;
       for(Object[] e:ordered){
        long at=(Long)e[0];String nm=(String)e[1];
        java.io.File clip=assetToCache("sfx/"+nm+".ogg",nm+".ogg");
        if(clip==null)continue;
        long gap=Math.max(0,at-cursor);
        while(gap>0){
         long take=Math.min(1000,gap);
         MediaItem sm=new MediaItem.Builder().setUri(Uri.fromFile(sil))
           .setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(0).setEndPositionMs(take).build()).build();
         sItems.add(new EditedMediaItem.Builder(sm).setRemoveVideo(true).build());
         gap-=take;cursor+=take;
        }
        MediaItem em2=new MediaItem.Builder().setUri(Uri.fromFile(clip)).build();
        sItems.add(new EditedMediaItem.Builder(em2).setRemoveVideo(true).build());
        cursor=at+800;
        android.util.Log.i("MOOCUTSFX","effect "+nm+" at "+at+" ms");
       }
       if(!sItems.isEmpty())seqs.add(new androidx.media3.transformer.EditedMediaItemSequence.Builder(sItems.toArray(new EditedMediaItem[0])).build());
      }
     }
     if(music!=null){long totalMs=0;for(Clips.Seg sg0:segs)totalMs+=sg0.lengthMs();long md=totalMs;try{android.media.MediaMetadataRetriever mr=new android.media.MediaMetadataRetriever();mr.setDataSource(this,music);md=Long.parseLong(mr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION));mr.release();}catch(Exception ignored){}
      long outMs=Math.max(200,(long)(totalMs/sp));
      /* The music block sits where the person put it. A sequence has no gap at the head, so the space
         before the block is filled with the same file muted: the join stays inside one file, and the
         block that is drawn on the bar is the block that gets mixed. */
      long mStart=Math.max(0,Math.min(musicStartMs,Math.max(0,totalMs-1)));
      long musicLen=Math.max(100,Math.min(md,totalMs-mStart));
      float[] mv={0.25f,0.5f,1f};java.util.List<androidx.media3.common.audio.AudioProcessor> mau=new java.util.ArrayList<>();
      if(mv[musicVol.getSelectedItemPosition()]!=1f){androidx.media3.common.audio.ChannelMixingAudioProcessor mm=new androidx.media3.common.audio.ChannelMixingAudioProcessor();for(int ch=1;ch<=2;ch++)mm.putChannelMixingMatrix(androidx.media3.common.audio.ChannelMixingMatrix.create(ch,ch).scaleBy(mv[musicVol.getSelectedItemPosition()]));mau.add(mm);}
      java.util.ArrayList<EditedMediaItem> mitems=new java.util.ArrayList<>();
      if(mStart>0){
        long pad=Math.min(mStart,md);
        androidx.media3.common.audio.ChannelMixingAudioProcessor mute=new androidx.media3.common.audio.ChannelMixingAudioProcessor();for(int ch=1;ch<=2;ch++)mute.putChannelMixingMatrix(androidx.media3.common.audio.ChannelMixingMatrix.create(ch,ch).scaleBy(0.0001f));
        MediaItem pm2=new MediaItem.Builder().setUri(music).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(0).setEndPositionMs(pad).build()).build();
        mitems.add(new EditedMediaItem.Builder(pm2).setRemoveVideo(true).setEffects(new Effects(java.util.Collections.singletonList((androidx.media3.common.audio.AudioProcessor)mute),new java.util.ArrayList<>())).build());
      }
      MediaItem mi2=new MediaItem.Builder().setUri(music).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(0).setEndPositionMs(musicLen).build()).build();
      mitems.add(new EditedMediaItem.Builder(mi2).setRemoveVideo(true).setEffects(new Effects(mau,new java.util.ArrayList<>())).build());
      /* A composition is as long as its SHORTEST sequence, so a music file shorter than the timeline used
         to cut the whole export: a 4 s cut with a 1.166 s track came out 0.580 s at 2x (run 50998033001,
         MOOCUTAUDIO music len=1166 against compositionMs=4000). The track is repeated until it covers the
         timeline. A track longer than the timeline is already cut at the timeline end above (musicLen is
         min(md, totalMs-mStart)), and that side must stay cut, not stretched. */
      long filled=mStart+musicLen;
      int guard=0;
      while(filled<totalMs-50&&md>100&&guard<64){
        long take=Math.min(md,totalMs-filled);
        if(take<50)break;
        MediaItem rep=new MediaItem.Builder().setUri(music).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(0).setEndPositionMs(take).build()).build();
        mitems.add(new EditedMediaItem.Builder(rep).setRemoveVideo(true).setEffects(new Effects(mau,new java.util.ArrayList<>())).build());
        filled+=take;
        guard++;
      }
      android.util.Log.i("MOOCUTAUDIO","music start="+mStart+" len="+musicLen+" md="+md+" filled="+filled+" totalMs="+totalMs+" items="+mitems.size());
      seqs.add(new androidx.media3.transformer.EditedMediaItemSequence.Builder(mitems).build());}
     long segTotal=0;for(Clips.Seg sg0:segs)segTotal+=sg0.lengthMs();
     /* The expected length is what the export was actually built from: held frames add, reversed clips are
        frame counts, and a speed change would scale it — but speed is refused with either of them. */
     exportExpectedMs=Math.max(1,sp==1f?heldOutMs:Math.round(heldOutMs/sp));
     exportPieces=Math.max(1,segs.size());
     android.util.Log.i("MOOCUTPATH","composition segs="+segs.size()+" seqs="+seqs.size()+" fadeAudio="+fadeAudio+" compAudio="+compAudio.size()
       +" segTotal="+segTotal+" sp="+sp+" expect="+exportExpectedMs);
     /* A timeline with no audio track at all still needs one in the composition: the export stops with
        7002 when the muxer has no audio to write (the same window finishes as soon as the source carries
        a silent track, run 51300958151). The item keeps its audio request - removing it was tried and
        did not help (run 51311084652) - and the composition is asked to supply a silent track instead. */
     boolean anyAudio=false;
     if(videoOnly)anyAudio=audioSeq!=null;else for(Clips.Seg sg0:segs)if(hasAudioTrack(sg0.uri)){anyAudio=true;break;}
     androidx.media3.transformer.Composition.Builder cb=new androidx.media3.transformer.Composition.Builder(seqs).setEffects(new Effects(compAudio,withFrameDrop(compEffects)));
     /* Only when the composition is a single sequence: a lane is its own sequence with no audio at
        all, and forcing an audio track onto a composition whose sequences do not line up is 1001
        ("the audio and music tracks do not match this video", run 51351187365: the lane test passed
        alone and failed in the full suite after this line was added). */
     if(!anyAudio&&seqs.size()==1)cb.experimentalSetForceAudioTrack(true);
     android.util.Log.i("MOOCUTSPEED","timeline audio="+anyAudio+" forceSilent="+(!anyAudio));
     transformer.start(cb.build(),output.getAbsolutePath());handler.post(progressTick);
    }else{
    exportExpectedMs=Math.max(1,r.endMs-r.startMs);
    exportPieces=1;
    android.util.Log.i("MOOCUTPATH","single fadeAudio="+fadeAudio+" audio="+audio.size()+" effects="+effects.size()+" expect="+exportExpectedMs);
    EditedMediaItem baseItem=new EditedMediaItem.Builder(item).setRemoveAudio(eff0==0f).setEffects(new Effects(audio,withFrameDrop(effects))).build();
    if(!lanes.isEmpty()){
      /* Every video lane as its own sequence, each one padded so a late clip still starts where it was
         dropped, and the base clip as the LAST sequence. The first sequence in a Composition is drawn
         on top: with the base first it covered every lane and the file came out as the base alone
         (probe run 50787063730: nothing in the corner, quadrant diff 4.85; base last: box visible,
         quadrant diff 39.23). So the lanes go first, newest on top, and the base sits at the bottom. */
      java.util.List<EditedMediaItemSequence> laneSeqs=new java.util.ArrayList<>();
      for(int li:VideoLanes.composeOrder(lanes))laneSeqs.add(overlayLane(lanes.get(li),r.startMs));
      laneSeqs.add(new EditedMediaItemSequence.Builder(baseItem).build());
      /* A Composition built without an Effects object drops every sequence but the first: the extra
         lane sequences were built and logged, and the exported file was the base clip alone. The
         multi-clip path always passes one; this path now does too, even when both lists are empty. */
      android.util.Log.i("MOOCUTCOMP","media3="+androidx.media3.common.MediaLibraryInfo.VERSION
        +" sequences="+laneSeqs.size()+" baseItems=1 baseClip="+r.startMs+".."+r.endMs+" lanes="+lanes.size());
      if(getIntent().getBooleanExtra("mt_demo_linear",false)){
        /* Debug only: the base and the lanes appended inside ONE sequence, one after the other.
           If this exports the lane clips, the sequential path works and the parallel composition
           is what drops them, which is a very different repair. */
        java.util.ArrayList<EditedMediaItem> linear=new java.util.ArrayList<>();
        linear.add(baseItem);
        /* Probe: the lane clips are muted, so a one-sequence file mixes an item with audio and an item
           without. If keeping the lane clip's own audio makes the export produce a file, the failure is
           in the audio mixing, not in the composition. */
        boolean keepAudio=getIntent().getBooleanExtra("mt_demo_linear_audio",false);
        for(int li:VideoLanes.exportOrder(lanes))for(EditedMediaItem it:laneItems(lanes.get(li),r.startMs,r.endMs-r.startMs))
          linear.add(keepAudio?it.buildUpon().setRemoveAudio(false).build():it);
        android.util.Log.i("MOOCUTCOMP","linear keepAudio="+keepAudio);
        android.util.Log.i("MOOCUTCOMP","linear items="+linear.size());
        java.util.List<EditedMediaItemSequence> oneSeq=new java.util.ArrayList<>();
        oneSeq.add(new EditedMediaItemSequence.Builder(linear).build());
        Composition linComp=new Composition.Builder(oneSeq).build();
        dumpComposition("linear",linComp);
        transformer.start(linComp,output.getAbsolutePath());handler.post(progressTick);
      }else{
      /* Probe (debug only): an explicit VideoCompositorSettings that draws every sequence except the
         base as a small box in the top-right corner, so one export answers whether the compositor runs
         at all. Nothing here is on the normal path. */
      final boolean pip=getIntent().getBooleanExtra("mt_demo_pip",false);
      java.util.List<EditedMediaItemSequence> compSeqs=new java.util.ArrayList<>(laneSeqs);
      Composition.Builder cb=new Composition.Builder(compSeqs)
        .setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),new java.util.ArrayList<androidx.media3.common.Effect>()));
      if(pip){
        final int baseIndex=compSeqs.size()-1;   // the base clip is the last sequence
        cb.setVideoCompositorSettings(new androidx.media3.effect.VideoCompositorSettings(){
          @Override public androidx.media3.common.util.Size getOutputSize(java.util.List<androidx.media3.common.util.Size> sizes){
            return sizes.get(baseIndex);
          }
          @Override public androidx.media3.effect.OverlaySettings getOverlaySettings(int inputId,long presentationTimeUs){
            if(inputId==baseIndex)return new androidx.media3.effect.OverlaySettings.Builder().build();
            return new androidx.media3.effect.OverlaySettings.Builder()
              .setScale(0.35f,0.35f)
              .setOverlayFrameAnchor(1f,1f)
              .setBackgroundFrameAnchor(0.5f,0.5f)
              .build();
          }
        });
        android.util.Log.i("MOOCUTCOMP","pip=true baseIndex="+baseIndex+" seqs="+compSeqs.size());
      }
      Composition parComp=cb.build();
      dumpComposition("parallel",parComp);
      transformer.start(parComp,output.getAbsolutePath());handler.post(progressTick);}
    }else{
    transformer.start(baseItem,output.getAbsolutePath());handler.post(progressTick);}}
  }catch(Exception e){lastExportError="start "+e;cancelExport();status.setText("تعذر بدء التصدير. جرّب ملف تاني.");}
 }
 /**
  * The second video lane as its own sequence: empty space up to where the clip starts, then the clip.
  * A sequence has no gap at the head, so the empty space is a transparent still of the right length;
  * without it a clip that starts late would be pulled back to 0 and cover the base footage.
  */
 /** The project canvas: the chosen export ratio, else the base clip's own shape. */
 private float canvasAspect(){
  float[] ratios={0,9f/16f,1f,16f/9f};
  int ri=ratioSpin==null?0:ratioSpin.getSelectedItemPosition();
  if(ri>0)return ratios[ri];
  int w=video==null?0:video.videoW(),h=video==null?0:video.videoH();
  return (w>0&&h>0)?(float)w/h:(16f/9f);
 }
 /** What the built Composition actually holds: sequences, items, each item's clip range and streams. */
 private void dumpComposition(String tag,Composition c){
  StringBuilder sb=new StringBuilder("MOOCUTCOMP "+tag+" media3="+androidx.media3.common.MediaLibraryInfo.VERSION
    +" sequences="+c.sequences.size()
    +" compositorSettings="+(c.videoCompositorSettings!=null)
    +" fxAudio="+c.effects.audioProcessors.size()+" fxVideo="+c.effects.videoEffects.size());
  for(int i=0;i<c.sequences.size();i++){
   EditedMediaItemSequence sq=c.sequences.get(i);
   sb.append(" | seq").append(i).append(" items=").append(sq.editedMediaItems.size()).append(" looping=").append(sq.isLooping);
   for(int j=0;j<sq.editedMediaItems.size();j++){
    EditedMediaItem it=sq.editedMediaItems.get(j);
    android.net.Uri u=it.mediaItem.localConfiguration!=null?it.mediaItem.localConfiguration.uri:null;
    sb.append(" [").append(j)
      .append(" src=").append(u==null?"-":u.getLastPathSegment())
      .append(" clipUs=").append(it.mediaItem.clippingConfiguration.startPositionMs*1000L).append("..").append(it.mediaItem.clippingConfiguration.endPositionMs*1000L)
      .append(" durUs=").append(it.durationUs)
      .append(" video=").append(!it.removeVideo).append(" audio=").append(!it.removeAudio).append("]");
   }
  }
  android.util.Log.i("MOOCUTCOMP",sb.toString());
 }
 private EditedMediaItemSequence overlayLane(VideoLanes.Lane lane,long baseInMs){
  return new EditedMediaItemSequence.Builder(laneItems(lane,baseInMs,baseInMs+compositionMs)).build();
 }
 /** Two frames at 15 fps: what a lane sequence loses at every item join. Measured on run 51281335520:
  *  with a 1000 ms pad the lane appeared at 0.867, 134 ms early. Each item's end carries this much extra
  *  and the tail pad is shortened by it, so the joins land on the frames the timeline asks for. */
 static final long JOIN_FILL_MS=134;
 /** One frame at 15 fps. Measured (run 51285901829): with the pad ending exactly at the lane's start the
  *  lane showed from 0.933, one frame early, so the pad carries one frame and the clip its full content. */
 static final long ONE_FRAME_MS=67;
 /** The lane's items: the empty space in front of a late clip, then the clip itself. */
 private java.util.List<EditedMediaItem> laneItems(VideoLanes.Lane lane,long baseInMs,long compositionMs){
  long[] sp=lane.span(duration);
  long ovIn=lane.inMs,ovLen=Math.max(1,Math.min(lane.lenMs,sp[1]-sp[0]));
  long pad=LaneGap.padMs(sp[0]);
  /* The clip's own content stops one join short of its end: the next item's first 134 ms show the frame
     before it, so the lane covers its window exactly (measured: with the full content the lane ran to
     2.267 where the timeline says 2.000). */
  long contentMs=Math.max(1,ovLen);
  MediaItem om=new MediaItem.Builder().setUri(Uri.parse(lane.uri)).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(ovIn).setEndPositionMs(ovIn+contentMs).build()).build();
  java.util.ArrayList<EditedMediaItem> items=new java.util.ArrayList<>();
  if(pad>0){
    /* The padding is the base clip itself, made transparent: same kind of item as the lane clip, so the
       join has no decoder flush (a still image left a two-frame flash of the base), and if the alpha
       ever stopped working it would draw exactly what the base already shows, so it stays invisible. */
    java.util.ArrayList<androidx.media3.common.Effect> pe=new java.util.ArrayList<>();
    pe.add(new androidx.media3.effect.AlphaScale(0f));
    MediaItem pm=new MediaItem.Builder().setUri(source).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder()
      .setStartPositionMs(baseInMs).setEndPositionMs(Math.min(baseInMs+pad+ONE_FRAME_MS,duration)).build()).build();
    items.add(new EditedMediaItem.Builder(pm).setRemoveAudio(true)
      .setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),pe)).build());
  }
  /* Fit the clip to the project canvas before it is composited: cover, centred, so a lane fills the
     frame instead of sitting in black bars. Same place the clip is drawn, not a later pass. */
  java.util.ArrayList<androidx.media3.common.Effect> fit=new java.util.ArrayList<>();
  fit.add(androidx.media3.effect.Presentation.createForAspectRatio(canvasAspect(),LaneFit.layoutFor(LaneFit.COVER)));
  EditedMediaItem laneItem=new EditedMediaItem.Builder(om).setRemoveAudio(true)
    .setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),fit)).build();
  if(getIntent().getBooleanExtra("mt_demo_pip",false)){
    /* inverted colours: if this ever shows up in the file, nobody can call it the base footage */
    fit.add(androidx.media3.effect.RgbFilter.createInvertedFilter());
    laneItem=new EditedMediaItem.Builder(om).setRemoveAudio(true)
      .setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),fit)).build();
  }
  items.add(laneItem);
  /* The file's length is the FIRST sequence's length, and the base clip is now the last sequence so the
     lanes can sit on top. So every lane sequence is padded at the tail to the whole composition: a
     lane that stops at 2 s in a 6 s project must still be 6 s long, or the export comes out 2 s
     (measured: exportMs=1917 against compositionMs=6000, run 50804666316). */
  /* The tail pad is still needed: without it the lane sequence ended at 2 s and its last frame held to
     the end of the file (run 51281335520: green at 2.2 and at 3.5, where the base should be). */
  long tail=LaneGap.tailPadMs(sp[1],compositionMs);
  if(tail>0){
    java.util.ArrayList<androidx.media3.common.Effect> te=new java.util.ArrayList<>();
    te.add(new androidx.media3.effect.AlphaScale(0f));
    long tStart=Math.max(0,Math.min(baseInMs+compositionMs-tail,duration-1));
    long tEnd=Math.max(tStart+1,Math.min(baseInMs+compositionMs,duration));
    MediaItem tm=new MediaItem.Builder().setUri(source).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder()
      .setStartPositionMs(tStart).setEndPositionMs(tEnd).build()).build();
    items.add(new EditedMediaItem.Builder(tm).setRemoveAudio(true)
      .setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),te)).build());
  }
  android.util.Log.i("MOOCUTLANE","lane start="+sp[0]+" end="+sp[1]+" pad="+pad+" tail="+tail+" composition="+compositionMs+" srcIn="+ovIn+" len="+ovLen+" items="+items.size());
  return items;
 }
 /** Whether this file carries an audio track at all. */
 /** The audio-track answer per file, filled on the waveform thread so the export never reads on the main
  *  thread for it. A miss still reads inline: correct, just not fast. */
 private final java.util.concurrent.ConcurrentHashMap<String,Boolean> audioTrackCache=new java.util.concurrent.ConcurrentHashMap<>();
 private boolean hasAudioTrack(Uri u){
  Boolean cached=audioTrackCache.get(u.toString());if(cached!=null)return cached;
  boolean answer=probeAudioTrack(u);audioTrackCache.put(u.toString(),answer);return answer;
 }
 private boolean probeAudioTrack(Uri u){
  android.media.MediaExtractor ex=new android.media.MediaExtractor();
  try(android.content.res.AssetFileDescriptor afd=getContentResolver().openAssetFileDescriptor(u,"r")){
   if(afd==null)return true;
   ex.setDataSource(afd.getFileDescriptor(),afd.getStartOffset(),afd.getLength());
   for(int t=0;t<ex.getTrackCount();t++){
    String m=ex.getTrackFormat(t).getString(android.media.MediaFormat.KEY_MIME);
    if(m!=null&&m.startsWith("audio/"))return true;
   }
   return false;
  }catch(Exception e){android.util.Log.i("MOOCUTSPEED","audio unknown "+e);return true;}
  finally{ex.release();}
 }
 /** One line under the lane buttons: where the second clip starts and stops on the timeline. */
 private void updateOverlayInfo(){
  if(overlayInfo==null)return;
  if(lanes.isEmpty()){overlayInfo.setText("مفيش مسار زيادة. الفيديو هيتصدّر مسار واحد.");return;}
  StringBuilder sb=new StringBuilder();
  for(int i=0;i<lanes.size();i++){long[] sp=lanes.get(i).span(duration);
    if(i>0)sb.append("\n");
    sb.append("مسار ").append(TrimBar.ar(String.valueOf(i+1))).append(": ").append(clock(sp[0])).append(" ← ").append(clock(sp[1]));}
  overlayInfo.setText(sb.toString());
 }
 /** A fully transparent 2x2 PNG, written once, used as the empty space in front of a late lane clip. */
 private Uri padStill(){
  try{
    java.io.File f=new java.io.File(getCacheDir(),"lane_pad.png");
    if(!f.exists()||f.length()==0){
      android.graphics.Bitmap bm=android.graphics.Bitmap.createBitmap(2,2,android.graphics.Bitmap.Config.ARGB_8888);
      bm.eraseColor(0x00000000);
      java.io.FileOutputStream fo=new java.io.FileOutputStream(f);
      bm.compress(android.graphics.Bitmap.CompressFormat.PNG,100,fo);
      fo.close();bm.recycle();
    }
    return Uri.fromFile(f);
  }catch(Exception e){lastExportError="pad "+e;return null;}
 }
 /** The open clip's captions, moved to where that clip lands in the exported file. */
 private java.util.List<CaptionOverlay.Cue> exportCues(){
  java.util.ArrayList<CaptionOverlay.Cue> out=new java.util.ArrayList<>();
  if(cues.isEmpty())return new java.util.ArrayList<>(cues);
  java.util.ArrayList<long[]> in=new java.util.ArrayList<>();
  for(CaptionOverlay.Cue c:cues)in.add(new long[]{c.startMs,c.endMs});
  for(long[] w:Clips.exportCueWindows(clips,clipSel,0,in))out.add(new CaptionOverlay.Cue(w[0],w[1],cues.get((int)w[2]).text));
  return out;
 }

 /** Speed, applied one segment at a time to a temp file, then composed with no speed effect left.
  *  Each temp file is checked for its length before it is used, and deleted as soon as the final export
  *  finishes or fails: the phone's cache is small and a long project makes several of them. */
 private void startSpeedPrepass(final float sp){
  final java.util.List<Clips.Seg> segs=projectSegs();
  if(segs.isEmpty()){cancelExport();status.setText("مفيش حاجة تتصدّر.");return;}
  clearPrepassTemps();
  speedPrepassDone=false;prepassSegs=null;
  exporting=true;setReady(true);progress.setIndeterminate(false);progress.setProgress(0);progress.setVisibility(View.VISIBLE);cancel.setVisibility(View.VISIBLE);
  status.setText("المرحلة الأولى: تجهيز السرعة للمقاطع… سيب الشاشة مفتوحة.");
  final int[] at={0};
  final java.util.ArrayList<Clips.Seg> done=new java.util.ArrayList<>();
  speedPrepassNext=new Runnable(){public void run(){
   if(at[0]>=segs.size()){
    prepassSegs=done;speedPrepassDone=true;
    android.util.Log.i("MOOCUTSPEED","prepass done segs="+done.size()+" temps="+prepassTemps.size());
    status.setText("المرحلة التانية: تجميع الفيديو… سيب الشاشة مفتوحة.");
    exportNow();
    return;
   }
   final Clips.Seg sg=segs.get(at[0]);
   final File out=new File(getCacheDir(),"speed-"+System.currentTimeMillis()+"-"+at[0]+".mp4");
   final long want=Math.max(1,Math.round(sg.lengthMs()/sp));
   try{
    androidx.media3.common.audio.SpeedProvider prov=new androidx.media3.common.audio.SpeedProvider(){public float getSpeed(long t){return sp;}public long getNextSpeedChangeTimeUs(long t){return androidx.media3.common.C.TIME_UNSET;}};
    android.util.Pair<androidx.media3.common.audio.AudioProcessor,androidx.media3.common.Effect> cpr=Effects.createExperimentalSpeedChangingEffect(prov);
    java.util.List<androidx.media3.common.audio.AudioProcessor> ca=new java.util.ArrayList<>();ca.add(cpr.first);
    java.util.List<androidx.media3.common.Effect> ce=new java.util.ArrayList<>();ce.add(cpr.second);
    int[] hs={480,720,1080};
    java.util.List<androidx.media3.common.Effect> ie=new java.util.ArrayList<>();
    ie.add(androidx.media3.effect.Presentation.createForHeight(hs[Math.max(0,Math.min(2,qualSpin.getSelectedItemPosition()))]));
    MediaItem mi=new MediaItem.Builder().setUri(sg.uri).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(sg.a).setEndPositionMs(sg.b).build()).build();
    EditedMediaItem em=new EditedMediaItem.Builder(mi).setRemoveAudio(false).setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),ie)).build();
    java.util.List<androidx.media3.transformer.EditedMediaItemSequence> sq=new java.util.ArrayList<>();
    sq.add(new androidx.media3.transformer.EditedMediaItemSequence.Builder(em).build());
    Transformer.Builder tb=new Transformer.Builder(MainActivity.this).setVideoMimeType(MimeTypes.VIDEO_H264).setAudioMimeType(MimeTypes.AUDIO_AAC);
    try{tb.experimentalSetTrimOptimizationEnabled(false);}catch(Exception ignored){}
    try{tb.setEncoderFactory(new androidx.media3.transformer.DefaultEncoderFactory.Builder(MainActivity.this).setRequestedVideoEncoderSettings(new androidx.media3.transformer.VideoEncoderSettings.Builder().setBitrate(12000000).build()).build());}catch(Exception ignored){}
    tb.addListener(new Transformer.Listener(){
     @Override public void onCompleted(Composition c,ExportResult r){
      /* The segment's length is read off the main thread. got stays -1 when the read fails, and the check
         below already refuses anything that is not positive - a failed read must never pass. */
      final java.io.File segOut=out;
      new Thread(()->{
       long g=-1;try{g=ExportDuration.read(segOut);}catch(Exception ignored){}
       final long got=g;
       runOnUiThread(()->{
        if(isDestroyed())return;
        long tol=Math.max(300,want/20);
        android.util.Log.i("MOOCUTSPEED","seg "+at[0]+" want="+want+" got="+got+" bytes="+out.length());
        if(got<=0||Math.abs(got-want)>tol){
         out.delete();speedPrepassFail("مقطع "+TrimBar.ar(String.valueOf(at[0]+1))+" طلع "+seconds(got)+" ثانية بدل "+seconds(want)+" بعد السرعة. وقفت التصدير بدل ما أجمّع ملف غلط.");
         return;
        }
        prepassTemps.add(out);done.add(new Clips.Seg(Uri.fromFile(out),0,got,sg.vol));
        progress.setProgress((int)(100L*(at[0]+1)/segs.size()));at[0]++;handler.post(speedPrepassNext);
       });
      },"speed-length").start();
     }
     @Override public void onError(Composition c,ExportResult r,ExportException ex){
      out.delete();speedPrepassFail(ExportHints.message(ex.errorCode)+" (مقطع "+TrimBar.ar(String.valueOf(at[0]+1))+")");
     }
    });
    transformer=tb.build();
    transformer.start(new Composition.Builder(sq).setEffects(new Effects(ca,withFrameDrop(ce))).build(),out.getAbsolutePath());
    handler.post(progressTick);
   }catch(Exception e){lastExportError="prepass "+e;speedPrepassFail("تعذر تجهيز السرعة.");}
  }};
  speedPrepassNext.run();
 }

 private void speedPrepassFail(String why){
  android.util.Log.e("MOOCUTSPEED","prepass failed: "+why);
  clearPrepassTemps();speedPrepassDone=false;prepassSegs=null;
  cancelExport();status.setText("التصدير وقف: "+why);
 }

 /** Temp files go as soon as they are not needed: a long project makes one per segment. */
 private void clearPrepassTemps(){
  for(File f:prepassTemps)if(f!=null&&f.exists())f.delete();
  prepassTemps.clear();
 }

 /** Second pass: only the speed change, applied to the finished pass-1 file. */
 private void startSpeedPass(final float s,Transformer.Listener l){
  try{
   File in=output;File out2=new File(getCacheDir(),"export2-"+System.currentTimeMillis()+".mp4");
   androidx.media3.common.audio.SpeedProvider prov=new androidx.media3.common.audio.SpeedProvider(){public float getSpeed(long t){return s;}public long getNextSpeedChangeTimeUs(long t){return androidx.media3.common.C.TIME_UNSET;}};
   android.util.Pair<androidx.media3.common.audio.AudioProcessor,androidx.media3.common.Effect> cpr=Effects.createExperimentalSpeedChangingEffect(prov);
   java.util.List<androidx.media3.common.audio.AudioProcessor> ca=new java.util.ArrayList<>();ca.add(cpr.first);
   java.util.List<androidx.media3.common.Effect> ce=new java.util.ArrayList<>();ce.add(cpr.second);
   // The speed effect needs a sized GL output (Presentation) in the pipeline; without it the video
   // pipeline stalls after one frame and the muxer fails (7002). This mirrors the normal speed export.
   int[] hs={480,720,1080};
   java.util.List<androidx.media3.common.Effect> ie=new java.util.ArrayList<>();
   ie.add(androidx.media3.effect.Presentation.createForHeight(hs[Math.max(0,Math.min(2,qualSpin.getSelectedItemPosition()))]));
   EditedMediaItem em=new EditedMediaItem.Builder(new MediaItem.Builder().setUri(Uri.fromFile(in)).build()).setRemoveAudio(false).setEffects(new Effects(new java.util.ArrayList<androidx.media3.common.audio.AudioProcessor>(),ie)).build();
   java.util.List<androidx.media3.transformer.EditedMediaItemSequence> sq=new java.util.ArrayList<>();sq.add(new androidx.media3.transformer.EditedMediaItemSequence.Builder(em).build());
   Transformer.Builder tb2=new Transformer.Builder(this).setVideoMimeType(MimeTypes.VIDEO_H264).setAudioMimeType(MimeTypes.AUDIO_AAC).addListener(l);
   try{tb2.setEncoderFactory(new androidx.media3.transformer.DefaultEncoderFactory.Builder(this).setRequestedVideoEncoderSettings(new androidx.media3.transformer.VideoEncoderSettings.Builder().setBitrate(12000000).build()).build());}catch(Exception ignored){}
   transformer=tb2.build();
   pass1Out=in;output=out2;
   status.setText("المرحلة التانية: تطبيق السرعة… سيب الشاشة مفتوحة.");progress.setProgress(0);
   transformer.start(new Composition.Builder(sq).setEffects(new Effects(ca,withFrameDrop(ce))).build(),out2.getAbsolutePath());handler.post(progressTick);
  }catch(Exception e){lastExportError="pass2 "+e;cancelExport();status.setText("تعذر تطبيق السرعة. جرّب من غير كابشن.");}
 }
 private long exportStartedMs=0; private TextView progressLabel;
/** Elapsed export time as m:ss, in the digits the app uses everywhere else. */
private String exportElapsed(){long e=Math.max(0,System.currentTimeMillis()-exportStartedMs);return TrimBar.ar((e/60000)+":"+String.format(java.util.Locale.US,"%02d",(e/1000)%60));}
/* The person watching an export needs a number that moves: the percentage when the transformer reports one,
   and the elapsed time always. A message that never changes reads as a frozen app even when the export is
   running fine (an eight minute export on the emulator takes over sixteen). */
private final Runnable progressTick=new Runnable(){public void run(){
  if(!exporting||transformer==null)return;
  ProgressHolder p=new ProgressHolder();
  int s=transformer.getProgress(p);
  boolean known=s==Transformer.PROGRESS_STATE_AVAILABLE;
  progress.setIndeterminate(!known);
  if(known)progress.setProgress(p.progress);
  /* Two lines, each starting with an Arabic word: a line that begins with digits and symbols gets its parts
     reordered by the text direction, and "منقضي" ended up in front of the percentage on screen. */
  String line=(known?"النسبة "+TrimBar.ar(String.valueOf(p.progress))+"٪\n":"")+"منقضي "+exportElapsed();
  if(progressLabel!=null)progressLabel.setText(line);
  status.setText("جاري التصدير…");
  handler.postDelayed(this,400);}};
 private void discardOutput(){if(save.getVisibility()!=View.GONE)save.setVisibility(View.GONE);if(output!=null){output.delete();output=null;}scheduleSave();}
 /** Grabs the frames of every reversed clip, then starts the export again with them ready. */
 /** Copies a bundled asset into the cache once and returns it as a file the export can read. */
 private java.io.File assetToCache(String asset,String name){
  try{
   java.io.File f=new java.io.File(getCacheDir(),name);
   if(f.exists()&&f.length()>100)return f;
   try(java.io.InputStream in=getAssets().open(asset);java.io.FileOutputStream out=new java.io.FileOutputStream(f)){
    byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);
   }
   return f;
  }catch(Exception e){android.util.Log.w("MOOCUTSFX","asset "+asset+" failed: "+e);return null;}
 }

 /** Uses one of the bundled CC0 tracks as the project's music, without opening a file picker. */
 void useLibraryMusic(String track){
  java.io.File f=assetToCache("music/"+track+".ogg",track+".ogg");
  if(f==null){status.setText("المقطع مش موجود في النسخة دي من التطبيق. جرّب ملف من الموبايل.");return;}
  music=android.net.Uri.fromFile(f);musicName=MusicLibrary.label(track);musicStartMs=0;
  updateMusicInfo();discardOutput();
  status.setText("«"+MusicLibrary.label(track)+"» بقى موسيقى المشروع (35 ثانية، ملك عام). هيتخلط مع الصوت في الملف المُصدَّر.");
 }

 /** Puts a sound effect at the playhead, or says why it cannot go there. */
 private void placeSfx(String name){
  long at=Math.max(0,lastHeadMs);
  long projectMs=Clips.totalWithFreezes(clips);
  java.util.ArrayList<Long> times=new java.util.ArrayList<>();
  for(Object[] e:sfx)times.add((Long)e[0]);
  if(!SoundEffects.canPlace(at,projectMs,times)){
   status.setText("مش هينفع تحط مؤثر عند "+clock((int)at)+": لازم يكون جوه المشروع، ومش فوق مؤثر تاني (بينهم "+SoundEffects.MIN_GAP_MS+" مللي على الأقل). حرّك الخط الأبيض وجرب تاني.");
   return;
  }
  sfx.add(new Object[]{at,name});discardOutput();refreshSfxList();saveProject();
  status.setText("«"+SoundEffects.label(name)+"» اتحط عند "+clock((int)at)+". بيتسمع في الملف المُصدَّر.");
 }

 /** What is placed, in order, each one removable in a single tap. */
 private void refreshSfxList(){
  if(sfxItems==null)return;
  sfxItems.removeAllViews();
  if(bar!=null){long[] ts=new long[sfx.size()];for(int n=0;n<sfx.size();n++)ts[n]=(Long)sfx.get(n)[0];bar.setSfx(ts);}
  if(sfxHead!=null)sfxHead.setText(sfx.isEmpty()?"المؤثرات المحطوطة":"المؤثرات المحطوطة");
  if(sfxCount!=null)sfxCount.setText(sfx.isEmpty()?"":" ("+String.format(java.util.Locale.US,"%d",sfx.size())+")");
  if(sfx.isEmpty()){sfxItems.addView(text("مفيش مؤثرات لسه. اضغط على واحد من اللي تحت وهو هيتحط عند الخط الأبيض.",14,0xff94a3b8));return;}
  java.util.ArrayList<Object[]> ordered=new java.util.ArrayList<>(sfx);
  java.util.Collections.sort(ordered,(a,b)->Long.compare((Long)a[0],(Long)b[0]));
  for(int n=0;n<ordered.size();n++){
   final long at=(Long)ordered.get(n)[0];final String nm=(String)ordered.get(n)[1];
   Button row=button("✕  "+clock((int)at)+"  ·  "+SoundEffects.label(nm),sfxItems);
   /* A placed effect is not an add button: it reads as a line you can take off, not something that adds. */
   android.graphics.drawable.GradientDrawable card=new android.graphics.drawable.GradientDrawable();
   card.setCornerRadius(dp(12));card.setColor(0xff2A1C20);card.setStroke(dp(1),0xff5A2A32);
   row.setBackground(card);row.setTextColor(0xffF3AAB4);
   row.setOnClickListener(v->{removeSfx(at,nm);});
  }
 }

 private void removeSfx(long at,String name){
  for(int n=0;n<sfx.size();n++){
   if(((Long)sfx.get(n)[0])==at&&name.equals(sfx.get(n)[1])){sfx.remove(n);break;}
  }
  discardOutput();refreshSfxList();saveProject();
  status.setText("اتشال المؤثر اللي عند "+clock((int)at)+".");
 }

 /** Test hook: puts a sound effect at a moment of the project, or refuses with the same rule the panel uses. */
 public boolean addSfxForTest(String name,long atMs){
  long projectMs=Clips.totalWithFreezes(clips);
  java.util.ArrayList<Long> times=new java.util.ArrayList<>();
  for(Object[] e:sfx)times.add((Long)e[0]);
  if(!SoundEffects.canPlace(atMs,projectMs,times))return false;
  sfx.add(new Object[]{atMs,name});
  return true;
 }

 private void startReversePrep(){
  final float fps=Math.max(1f,fpsOf(source));
  revFps=fps;
  status.setText("بجمع فريمات العكس… ده بياخد وقت على المقطع الطويل، سيبه شغال.");
  setReady(false);
  new Thread(()->{
   java.util.List<java.io.File[]> made=new java.util.ArrayList<>();
   boolean ok=true;
   for(Clips.Clip c:clips){
    if(!c.reversed){made.add(null);continue;}
    long[] times=Reverse.playbackOrder(Reverse.frameTimes(c.inMs,c.outMs,fps));
    java.io.File dir=new java.io.File(getCacheDir(),"rev-"+System.currentTimeMillis()+"-"+made.size());
    dir.mkdirs();
    java.io.File[] frames=times==null?null:Reverse.grab(MainActivity.this,c.uri,times,dir);
    if(frames==null){ok=false;break;}
    made.add(frames);
    android.util.Log.i("MOOCUTREVERSE","prepared "+frames.length+" frames for clip "+made.size());
   }
   final boolean okF=ok;final java.util.List<java.io.File[]> res=made;
   runOnUiThread(()->{
    if(isDestroyed())return;
    if(okF){revFrames=res;revReady=true;startExportNow();}
    else{status.setText("مش قادر أجهز فريمات العكس للمقطع ده. جرّب مقطع أقصر أو من غير تقسيم.");setReady(source!=null);}
   });
  },"revprep").start();
 }

 private void cancelExport(){clearPrepassTemps();speedPrepassDone=false;prepassSegs=null;pass2Speed=0;if(pass1Out!=null){pass1Out.delete();pass1Out=null;}boolean wasCombining=combining;combining=false;if(transformer!=null)transformer.cancel();transformer=null;exporting=false;handler.removeCallbacks(progressTick);discardOutput();progress.setVisibility(View.GONE);cancel.setVisibility(View.GONE);setReady(source!=null);status.setText(wasCombining?"تم إلغاء فتح المقاطع. مفيش مشروع جديد اتفتح.":"تم إلغاء التصدير. الفيديو الأصلي زي ما هو.");}
 private void showLicenses(){
  try{String[] files=getAssets().list("licenses");java.util.Arrays.sort(files);new AlertDialog.Builder(this).setTitle("تراخيص الخطوط والمكتبات").setItems(files,(dialog,which)->{try(InputStream in=getAssets().open("licenses/"+files[which])){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);TextView t=new TextView(this);t.setPadding(dp(16),dp(16),dp(16),dp(16));t.setText(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));t.setTextIsSelectable(true);ScrollView sc=new ScrollView(this);sc.addView(t);new AlertDialog.Builder(this).setTitle(files[which]).setView(sc).setPositiveButton("إغلاق",null).show();}catch(Exception e){status.setText("تعذر فتح الترخيص.");}}).setNegativeButton("إغلاق",null).show();}catch(Exception ignored){}
 }
 /** The language the recogniser is told to listen for: "ar", "en", or "" for its own choice. */
 private String asrLanguage(){
  int pos=asrLangSpin==null?0:asrLangSpin.getSelectedItemPosition();
  return pos==1?"en":(pos==2?"":"ar");
 }
 /** What the caption setup says about the model in use, with its real size. */
 private String modelReadyText(){
  ModelStore.Model m=ModelStore.chosen(this);
  long mb=Math.round(m.size/1048576.0);
  return ModelStore.ready(getFilesDir(),m)
    ?"ملف الكابشن جاهز • معالجة محلية ("+mb+" ميجا)"
    :"إعداد مرة واحدة: اضغط تحميل ("+mb+" ميجا). بعدها الكابشن يشتغل بدون إنترنت.";
 }
 private void transcribe(){
  TrimRange r=range();if(r==null||source==null)return;
  // The parts that survived the cuts are the parts the recogniser hears, so a cut clip can be captioned.
  final java.util.List<long[]> kept=Segments.keep(r.startMs,r.endMs,holes);
  long keptMs=Segments.total(kept);
  if(keptMs>LocalAsr.MAX_MS){status.setText("أطول جزء للكابشن "+arabicNumber((int)(LocalAsr.MAX_MS/60000))+" دقايق. قصّ الجزء أو اعمله على أكتر من مرة.");return;}
  discardOutput();Uri input=source;transcribing=true;setReady(true);video.pause();previewing=false;status.setText("جاري توليد الكابشن على الموبايل… ممكن ياخد وقت. سيب الشاشة مفتوحة.");
  asrThread=new Thread(()->{try{
   File model=LocalAsr.model(this);
   java.util.List<String> heard=new java.util.ArrayList<>();
   for(long[] part:kept){float[] audio=LocalAsr.decode(this,input,part[0],part[1]);heard.add(LocalAsr.transcribeLong(model,audio,asrLanguage()));}
   /* With the recogniser's own token times the caption is built from when each word was said; without them
      it falls back to the old even split of the sentence, which is what it was before. */
   java.util.List<CaptionOverlay.Cue> result=AsrRanges.cues(kept,heard);
   runOnUiThread(()->{transcribing=false;if(isDestroyed())return;setReady(true);cues=new java.util.ArrayList<>();for(CaptionOverlay.Cue c:result)cues.add(new CaptionOverlay.Cue(r.startMs+c.startMs,r.startMs+c.endMs,c.text));captionStart=r.startMs;captionEnd=r.endMs;StringBuilder t=new StringBuilder();for(CaptionOverlay.Cue c:cues){if(t.length()>0)t.append('\n');t.append(c.text);}captionReview.setText(t.toString());status.setText(cues.isEmpty()?"ملقيتش كلام واضح في الجزء ده.":"راجع الكابشن وصحّح الكلام قبل التصدير. نفس عدد السطور للحفاظ على التوقيت.");});
  }catch(Throwable ex){runOnUiThread(()->{transcribing=false;if(isDestroyed())return;setReady(true);status.setText("توليد الكابشن ماكملش. جرّب جزء أقصر وتأكد إن فيه صوت واضح.");});}},"offline-asr");asrThread.start();
 }
 private InputStream openModelUrl()throws IOException{java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL(ModelStore.chosen(this).url).openConnection();c.setConnectTimeout(20000);c.setReadTimeout(30000);c.setInstanceFollowRedirects(true);if(c.getResponseCode()!=200)throw new IOException("http "+c.getResponseCode());return c.getInputStream();}
 private void importSpeechModel(Uri uri){
  if(importing||transcribing||exporting||saving)return;
  importing=true;setReady(source!=null);modelProgress.setProgress(0);modelProgress.setVisibility(View.VISIBLE);modelStatus.setText("جاري نسخ ملف الكابشن وفحصه: 0٪");
  importThread=new Thread(()->{boolean ok=false;try(InputStream in=uri!=null?getContentResolver().openInputStream(uri):openModelUrl()){
   if(in==null)throw new IOException();ModelStore.importModel(in,getFilesDir(),ModelStore.chosen(this),percent->runOnUiThread(()->{if(!isDestroyed()){modelProgress.setProgress(percent);modelStatus.setText("جاري نسخ وفحص الملف: "+percent+"٪");}}));ok=true;
  }catch(Exception ignored){}boolean success=ok;
  runOnUiThread(()->{importing=false;if(isDestroyed())return;modelProgress.setVisibility(View.GONE);modelStatus.setText(success?"تم فحص الملف وحفظه. الكابشن جاهز بدون إنترنت.":"التحميل أو الاستيراد فشل. تأكد من الإنترنت والمساحة وجرب تاني، أو اختار ملف ggml-tiny.bin الأصلي كاملًا (78 ميجا)، وتأكد من وجود مساحة كافية. أي ملف سابق سليم لم يتغير.");setReady(source!=null);});
  },"model-import");importThread.start();
 }
 private File workCopy;
 private void cleanOldCopies(){File[] fs=getCacheDir().listFiles();if(fs!=null)for(File f:fs)if(f.getName().startsWith("work-")&&System.currentTimeMillis()-f.lastModified()>24L*3600*1000)f.delete();}
 /** Copies the picked video into the app's private cache and opens that copy, so providers that stream or block seeking cannot break preview or export. The original is never changed. */
 private void copyThenLoad(final Uri uri){
  if(exporting||saving||transcribing||importing){status.setText("استنى لحد ما العملية الحالية تخلص، وبعدها اختار الفيديو.");return;}
  status.setText("جاري نسخ الفيديو للتطبيق عشان نشتغل عليه…");
  final int id=++loadId;
  new Thread(()->{File f=new File(getCacheDir(),"work-"+System.currentTimeMillis()+".mp4");boolean ok=false;String err=null;
   /* A file the camera or the scanner is still writing copies as a fragment, and a fragment that opens at
      all looks like the app cut the video. VideoCopy takes it again while it is short and refuses it after
      that, so the person is told the file is not ready instead of getting half a video. */
   try{ok=VideoCopy.copy(this,uri,f)!=null;}
   catch(SecurityException e){err="مفيش صلاحية لقراءة الملف. اختاره تاني من «التنزيلات» أو «المعرض».";}
   catch(Exception e){err="النسخ فشل. اتأكد من المساحة الفاضية وجرّب تاني.";}
   if(!ok&&err==null)err="الملف لسه بيتسجّل أو ناقص. استنى ثانية وجرّب تاني.";
   final boolean fok=ok;final String fe=err;final File ff=f;
   runOnUiThread(()->{if(isDestroyed()||id!=loadId){ff.delete();return;}
    if(!fok){ff.delete();status.setText(fe!=null?fe:"الملف فاضي.");return;}
    workCopy=ff;load(Uri.fromFile(ff),null,null);});
  },"copy-video").start();
 }
 /** Several picked videos stay separate clips: every file is copied as it is, nothing is joined into one file. */
 private void copyThenLoad(final java.util.List<Uri> uris){
  if(uris==null||uris.isEmpty())return;
  if(uris.size()==1){copyThenLoad(uris.get(0));return;}
  if(exporting||saving||transcribing||importing||combining){status.setText("استنى لحد ما العملية الحالية تخلص، وبعدها اختار الفيديو.");return;}
  combining=true;final int id=++loadId;
  status.setText("بنسخ "+uris.size()+" مقاطع للتطبيق عشان نشتغل عليها… سيب الشاشة مفتوحة.");
  progress.setIndeterminate(true);progress.setVisibility(View.VISIBLE);cancel.setVisibility(View.VISIBLE);setReady(false);
  new Thread(()->{
   java.util.ArrayList<Clips.Clip> built=new java.util.ArrayList<>();
   String err=null;
   for(Uri u:uris){
    File f=new File(getCacheDir(),"work-"+System.currentTimeMillis()+"-"+(built.size()+1)+".mp4");
    try(InputStream in=getContentResolver().openInputStream(u);OutputStream out=new FileOutputStream(f)){if(in==null)throw new IOException();byte[] b=new byte[1<<16];int n;long total=0;while((n=in.read(b))!=-1){out.write(b,0,n);total+=n;}if(total<=0)throw new IOException();}
    catch(Exception e){err="النسخ فشل. اتأكد من المساحة الفاضية وجرّب تاني.";f.delete();break;}
    long d=0;
    try{MediaMetadataRetriever m=new MediaMetadataRetriever();m.setDataSource(this,Uri.fromFile(f));String ds=m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);m.release();if(ds!=null)d=Long.parseLong(ds.trim());}catch(Exception e){d=0;}
    if(d<100){err="فيه فيديو مش مقروء أو قصير جدًا. جرّب MP4 تاني.";f.delete();break;}
    built.add(new Clips.Clip(Uri.fromFile(f),d,"مقطع "+(built.size()+1)));
   }
   final java.util.ArrayList<Clips.Clip> fb=built;final String fe=err;
   runOnUiThread(()->{
    combining=false;progress.setVisibility(View.GONE);cancel.setVisibility(View.GONE);
    if(isDestroyed()||id!=loadId){for(Clips.Clip c:fb)if(c.uri.getPath()!=null)new File(c.uri.getPath()).delete();return;}
    if(fe!=null||fb.isEmpty()){for(Clips.Clip c:fb)if(c.uri.getPath()!=null)new File(c.uri.getPath()).delete();setReady(source!=null);status.setText(fe!=null?fe:"مفيش فيديو اتفتح.");return;}
    clips.clear();clips.addAll(fb);clipSel=0;projectId=null;projectName="";
    cues.clear();captionReview.setText("");captionStart=-1;captionEnd=-1;holes.clear();splits.clear();order.clear();holeStart=-1;
    openClip(0);
    status.setText("فتحنا "+clips.size()+" مقاطع منفصلة، مدة المشروع "+clock((int)projectMs())+". من أداة «مقاطع» ترتّبهم أو تحذف مقطع.");
    if(pendingTemplate>=0){int pt=pendingTemplate;pendingTemplate=-1;applyTemplate(pt);}
    if(pendingPanel>=0){int pp=pendingPanel;pendingPanel=-1;showPanel(pp);}
   });
  },"copy-clips").start();
 }
 @Override protected void onPause(){super.onPause();saveProject();}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}if(req==MODEL){importSpeechModel(uri);return;}if(req==MUSIC){try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}music=uri;musicName="";try(android.database.Cursor c=getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst())musicName=c.getString(0);}catch(Exception ignored){}if(musicName==null||musicName.isEmpty())musicName="ملف صوت";musicStartMs=0;updateMusicInfo();discardOutput();status.setText("اتضاف ملف الصوت. هيتخلط في الملف المُصدَّر.");return;}if(req==OVERLAY){
   /* The overlay's length is read off its file: on the main thread that is a file read in the middle of a
      screen change, so it happens on its own thread and the lane is added when the answer comes back. */
   final Uri overlayUri=uri;
   new Thread(()->{
    long len=0;try{android.media.MediaMetadataRetriever mr=new android.media.MediaMetadataRetriever();mr.setDataSource(this,overlayUri);len=Long.parseLong(mr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION));mr.release();}catch(Exception ignored){}
    final long lenF=len;
    runOnUiThread(()->{
     if(isDestroyed())return;
     if(lenF<=0){status.setText("مش عارف أقرا طول الفيديو ده. جرّب ملف تاني.");return;}
     long laneStart=LaneGap.clampStart(lastHeadMs,duration,lenF),laneLen=Math.min(lenF,Math.max(100,duration-laneStart));
     VideoLanes.Lane lane=new VideoLanes.Lane(overlayUri.toString(),laneStart,laneLen,0);
     if(!VideoLanes.add(lanes,lane)){status.setText(VideoLanes.fullText()+" — شيل واحد الأول.");return;}
     laneSel=lanes.size()-1;syncLanes();discardOutput();updateOverlayInfo();
     status.setText("اتضاف المسار "+TrimBar.ar(String.valueOf(lanes.size()))+": "+seconds(laneLen)+" ثانية من "+clock(laneStart)+".");
    });
   },"overlay-len").start();
   return;}
  if(req==PICK){java.util.ArrayList<Uri> picked=null;try{picked=data.getParcelableArrayListExtra(GalleryActivity.EXTRA_URIS);}catch(Exception ignored){}if(picked==null||picked.isEmpty()){picked=new java.util.ArrayList<>();picked.add(uri);}for(Uri u:picked){try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}}copyThenLoad(picked);}else if(req==SAVE&&output!=null){save.setEnabled(false);saving=true;setReady(false);status.setText("جاري حفظ النسخة…");File f=output;new Thread(()->{boolean ok=false;try(InputStream in=new FileInputStream(f);OutputStream out=getContentResolver().openOutputStream(uri,"w")){if(out==null)throw new IOException();byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);ok=true;}catch(Exception ignored){try{getContentResolver().delete(uri,null,null);}catch(Exception ignored2){}}boolean success=ok;runOnUiThread(()->{saving=false;if(isDestroyed())return;setReady(source!=null);save.setEnabled(true);status.setText(success?"تم حفظ نسخة MP4 في المكان اللي اخترته. افتحها وراجع الصورة والصوت.":"الحفظ ماكملش. جرّب مكان تاني واتأكد من المساحة المتاحة.");});}).start();}}
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("title",titleText.getText().toString());out.putString("titleStart",titleStart.getText().toString());out.putString("titleEnd",titleEnd.getText().toString());out.putInt("titleSize",titleSize.getSelectedItemPosition());out.putInt("titleColor",titleColor.getSelectedItemPosition());out.putInt("titlePosition",titlePosition.getSelectedItemPosition());out.putBoolean("titleBg",titleBackground.isChecked());if(source!=null){out.putString("source",source.toString());out.putString("start",start.getText().toString());out.putString("end",end.getText().toString());}}
 @Override protected void onStop(){super.onStop();video.pause();previewing=false;if(exporting)cancelExport();}
 @Override protected void onDestroy(){loadId++;if(loadThread!=null)loadThread.interrupt();frameSeq.incrementAndGet();frameExec.execute(()->{if(frameRet!=null)try{frameRet.release();}catch(Exception ignored){}frameRet=null;});frameExec.shutdown();handler.removeCallbacksAndMessages(null);if(asrThread!=null)asrThread.interrupt();if(importThread!=null)importThread.interrupt();if(transformer!=null)transformer.cancel();video.stopPlayback();super.onDestroy();}
}
