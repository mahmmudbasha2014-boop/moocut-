package com.mahmoud.videoeditor;
import android.content.Context;
import android.net.Uri;
import android.media.*;
import java.nio.*;
import java.util.*;
import java.io.*;
/** Experimental, offline Arabic ASR; bounded clip length protects memory. */
public final class LocalAsr {
 static { System.loadLibrary("editor_asr"); }
 public static native String transcribe(String modelPath,float[] pcm,String language);
 /** Transcribes the whole piece: a long clip goes through the recogniser in overlapping windows, and the
  *  words the overlap repeated are dropped by {@link AsrChunks}. */
 public static String transcribeLong(File model,float[] pcm,String language){
  long totalMs=pcm.length/16L;
  java.util.List<long[]> wins=AsrChunks.windows(totalMs);
  java.util.List<String> parts=new java.util.ArrayList<>();
  for(long[] w:wins){
   int from=(int)Math.min(pcm.length,w[0]*16L),to=(int)Math.min(pcm.length,w[1]*16L);
   if(to-from<1600)continue;
   parts.add(transcribe(model.getAbsolutePath(),java.util.Arrays.copyOfRange(pcm,from,to),language));
  }
  return AsrChunks.merge(parts,wins);
 }
 public static File model(Context c)throws IOException {
  return ModelStore.get(c.getFilesDir(),chosen(c));
 }
 /** The model the user chose in the settings: base unless they asked for the higher quality one. */
 public static ModelStore.Model chosen(Context c){
  return c.getSharedPreferences("asr",0).getBoolean("highQuality",false)?ModelStore.SMALL:ModelStore.BASE;
 }
 /** The longest piece decoded at once. Five minutes of speech at 16 kHz is 19 MB of floats; ten is 38 MB,
  *  which is where a low-end phone starts to hurt, so the ceiling is a refusal with a number in it. */
 public static final long MAX_MS=600000;
 public static float[] decode(Context context,Uri uri,long startMs,long endMs)throws Exception {
  if(endMs-startMs>MAX_MS)throw new IllegalArgumentException("the longest piece is "+MAX_MS/60000+" minutes");
  MediaExtractor ex=new MediaExtractor();MediaCodec codec=null;
  try {ex.setDataSource(context,uri,null);MediaFormat fmt=null;
   for(int i=0;i<ex.getTrackCount();i++){MediaFormat f=ex.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("audio/")){fmt=f;ex.selectTrack(i);break;}}
   if(fmt==null)throw new IOException("no audio");
   int rate=fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE),channels=fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT),encoding=AudioFormat.ENCODING_PCM_16BIT;
   codec=MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME));codec.configure(fmt,null,null,0);codec.start();ex.seekTo(startMs*1000,MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
   float[] samples=new float[(int)((endMs-startMs)*16)+32];int used=0;long nextUs=startMs*1000;boolean inputDone=false,done=false;long deadline=System.nanoTime()+120000000000L;MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
   while(!done){if(Thread.currentThread().isInterrupted()||System.nanoTime()>deadline)throw new IOException("decode timeout");
    if(!inputDone){int i=codec.dequeueInputBuffer(10000);if(i>=0){ByteBuffer b=codec.getInputBuffer(i);int n=ex.readSampleData(b,0);long t=ex.getSampleTime();if(n<0||t>endMs*1000){codec.queueInputBuffer(i,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inputDone=true;}else{codec.queueInputBuffer(i,0,n,t,0);ex.advance();}}}
    int o=codec.dequeueOutputBuffer(info,10000);
    if(o==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){MediaFormat f=codec.getOutputFormat();rate=f.getInteger(MediaFormat.KEY_SAMPLE_RATE);channels=f.getInteger(MediaFormat.KEY_CHANNEL_COUNT);if(f.containsKey(MediaFormat.KEY_PCM_ENCODING))encoding=f.getInteger(MediaFormat.KEY_PCM_ENCODING);if(encoding!=AudioFormat.ENCODING_PCM_16BIT&&encoding!=AudioFormat.ENCODING_PCM_FLOAT)throw new IOException("unsupported PCM");}
    else if(o>=0){ByteBuffer b=codec.getOutputBuffer(o).order(ByteOrder.LITTLE_ENDIAN);b.position(info.offset);b.limit(info.offset+info.size);int bytes=encoding==AudioFormat.ENCODING_PCM_FLOAT?4:2;int frames=info.size/(bytes*channels);
     for(int frame=0;frame<frames;frame++){float value=0;for(int c=0;c<channels;c++)value+=bytes==4?b.getFloat():b.getShort()/32768f;value/=channels;long t=info.presentationTimeUs+frame*1000000L/rate;
      while(t>=nextUs&&nextUs<endMs*1000&&used<samples.length){samples[used++]=value;nextUs=startMs*1000+(long)used*1000000/16000;}
     }
     done=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;codec.releaseOutputBuffer(o,false);
    }
   }
   if(used<1600)throw new IOException("empty audio");return Arrays.copyOf(samples,used);
  }finally{if(codec!=null){try{codec.stop();}catch(Exception ignored){}codec.release();}ex.release();}
 }
}
