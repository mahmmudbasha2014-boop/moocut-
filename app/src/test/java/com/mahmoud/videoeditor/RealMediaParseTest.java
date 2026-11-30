package com.mahmoud.videoeditor;
import androidx.media3.common.C;
import androidx.media3.common.util.Util;
import androidx.media3.extractor.*;
import androidx.media3.extractor.mp4.Mp4Extractor;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import static org.junit.Assert.*;
/** Parses REAL mp4 files in /tmp/media with the same container parser Transformer uses.
 *  Verifies container/track parsing only. It does not decode, render or run on Android. */
@RunWith(RobolectricTestRunner.class) @Config(sdk=33)
public class RealMediaParseTest {
 static class Out implements ExtractorOutput, TrackOutput {
  int tracks; String mimes=""; long duration=-1;
  public TrackOutput track(int id,int type){tracks++;return this;}
  public void endTracks(){} public void seekMap(SeekMap m){duration=m.getDurationUs();}
  public void format(androidx.media3.common.Format f){mimes+=f.sampleMimeType+(f.rotationDegrees!=0?"(rot"+f.rotationDegrees+")":"")+" "+f.width+"x"+f.height+";";}
  public int sampleData(androidx.media3.common.DataReader r,int len,boolean b,int p)throws IOException{byte[] x=new byte[len];return r.read(x,0,len);}
  public void sampleData(androidx.media3.common.util.ParsableByteArray d,int len,int p){d.skipBytes(len);}
  public void sampleMetadata(long t,int f,int s,int o,TrackOutput.CryptoData c){}
 }
 static DefaultExtractorInput mk(RandomAccessFile raf,long pos,long len)throws IOException{raf.seek(pos);
  return new DefaultExtractorInput(new androidx.media3.common.DataReader(){public int read(byte[] b,int off,int l)throws IOException{return raf.read(b,off,l);}},pos,len);}
 @Test public void parseRealFiles()throws Exception{
  for(String n:new String[]{"h264.mp4","noaudio_rot.mp4"}){
   File f=new File("/tmp/media/"+n); if(!f.exists()){System.out.println("SKIP "+n);continue;}
   Out o=new Out(); Mp4Extractor ex=new Mp4Extractor(); ex.init(o);
   try(RandomAccessFile raf=new RandomAccessFile(f,"r")){
    long pos=0; int r=Extractor.RESULT_CONTINUE,guard=0; PositionHolder ph=new PositionHolder();
    DefaultExtractorInput ei=mk(raf,0,f.length());
    while(guard++<200000){
     r=ex.read(ei,ph);
     if(r==Extractor.RESULT_END_OF_INPUT)break;
     if(r==Extractor.RESULT_SEEK){ex.seek(ph.position,0);ei=mk(raf,ph.position,f.length());}
    }
   }
   System.out.println("REALMEDIA "+n+" tracks="+o.tracks+" durationUs="+o.duration+" "+o.mimes);
   assertTrue(o.tracks>=1); assertTrue(o.duration>0);
  }
 }
}
