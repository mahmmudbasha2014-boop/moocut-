package com.mahmoud.videoeditor;
import java.io.*;
import java.security.*;
/** The speech models the app can use, each hash-verified on import or one-time in-app download.
 *
 *  <p>Two sizes: small is the default since 26 Dec - it is downloaded once, on first use; base is
 *  the "higher quality" choice in the settings for anyone who wants it. A wrong or half file is refused here,
 *  with the size and the hash, before the recogniser ever sees it. */
final class ModelStore {
 static final class Model {
  final String file, url; final long size; final String hash;
  Model(String file,String url,long size,String hash){this.file=file;this.url=url;this.size=size;this.hash=hash;}
  @Override public String toString(){return file;}
 }
 /** Measured from the files themselves: 147,951,465 bytes, sha256 60ed5bc3... */
 static final Model BASE=new Model("ggml-base.bin",
   "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.bin",147951465L,
   "60ed5bc3dd14eea856493d334349b405782ddcaf0028d4b5df4088345fba2efe");
 /** Measured from the file itself: 487,601,967 bytes, sha256 1be3a9b2... */
 static final Model SMALL=new Model("ggml-small.bin",
   "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-small.bin",487601967L,
   "1be3a9b2063867b937e64e2ec7483364a79917e157fa98c5d94b5c1fffea987b");
 interface Progress { void update(int percent); }
 /** The model the user chose in the settings: base unless they asked for the higher quality one. It lives here,
  *  not in LocalAsr, because LocalAsr loads the native library in its static initialiser and every host test
  *  that touched it died with UnsatisfiedLinkError. */
 static Model chosen(android.content.Context c){
  // small is the default since 26 Dec: base heard the words but broke letters (9 of 15 on a known
  // recitation, run 51988380142), and a caption that misreads letters is worse than a bigger download.
  return c.getSharedPreferences("asr",0).getBoolean("highQuality",true)?SMALL:BASE;
 }
 static boolean ready(File dir){return ready(dir,BASE);}
 static boolean ready(File dir,Model m){File f=new File(dir,m.file);return f.isFile()&&f.length()==m.size;}
 static File get(File dir)throws IOException{return get(dir,BASE);}
 static File get(File dir,Model m)throws IOException {if(!ready(dir,m))throw new IOException("model not imported");return new File(dir,m.file);}
 static void importModel(InputStream in,File dir,Progress p)throws IOException{importModel(in,dir,BASE,p);}
 static void importModel(InputStream in,File dir,Model m,Progress p)throws IOException {
  File tmp=new File(dir,m.file+".importing"),dest=new File(dir,m.file);
  try {
   MessageDigest md=MessageDigest.getInstance("SHA-256");long total=0;int last=-1;
   try(FileOutputStream out=new FileOutputStream(tmp)) {byte[] b=new byte[65536];int n;
    while((n=in.read(b))!=-1){if(Thread.currentThread().isInterrupted())throw new IOException("interrupted");total+=n;if(total>m.size)throw new IOException("wrong size");out.write(b,0,n);md.update(b,0,n);int value=(int)(total*100/m.size);if(value!=last){p.update(value);last=value;}}
    out.getFD().sync();
   }
   StringBuilder hex=new StringBuilder();for(byte b:md.digest())hex.append(String.format(java.util.Locale.US,"%02x",b&255));
   if(total!=m.size||!m.hash.equals(hex.toString()))throw new IOException("wrong model or incomplete download");
   if(!tmp.renameTo(dest))throw new IOException("cannot store model");
  }catch(NoSuchAlgorithmException e){throw new IOException(e);}finally{tmp.delete();}
 }
 private ModelStore(){}
}
